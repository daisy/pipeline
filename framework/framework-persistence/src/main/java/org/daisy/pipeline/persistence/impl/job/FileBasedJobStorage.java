package org.daisy.pipeline.persistence.impl.job;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.daisy.common.priority.Priority;
import org.daisy.common.properties.Properties;
import org.daisy.pipeline.clients.Client;
import org.daisy.pipeline.clients.ClientStorage;
import org.daisy.pipeline.clients.WebserviceStorage;
import org.daisy.pipeline.event.MessageStorage;
import org.daisy.pipeline.event.impl.VolatileMessageStorage;
import org.daisy.pipeline.job.AbstractJob;
import org.daisy.pipeline.job.Job;
import org.daisy.pipeline.job.JobBatchId;
import org.daisy.pipeline.job.JobId;
import org.daisy.pipeline.job.JobIdFactory;
import org.daisy.pipeline.job.JobResult;
import org.daisy.pipeline.job.JobResultSet;
import org.daisy.pipeline.job.JobStorage;
import org.daisy.pipeline.script.Script;
import org.daisy.pipeline.script.ScriptRegistry;
import org.daisy.pipeline.script.ScriptService;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * File-based {@link JobStorage} that persists completed jobs as JSON files.
 *
 * <p>Job metadata is stored in {@code ${org.daisy.pipeline.data}/jobs/{jobId}.json}.
 * Result port mappings are stored in {@code
 * ${org.daisy.pipeline.data}/jobs/{jobId}/output/manifest.json}.</p>
 *
 * <p>On activation, existing JSON files are scanned and jobs are reconstructed. Jobs whose
 * script is not currently installed are silently skipped.</p>
 *
 * <p>New jobs added through {@link #add} are wrapped in a {@link PersistentJob} that
 * writes the JSON files when the job reaches a terminal status.</p>
 */
@Component(
	name = "file-based-job-storage",
	service = { JobStorage.class }
)
public class FileBasedJobStorage implements JobStorage {

	private static final Logger logger = LoggerFactory.getLogger(FileBasedJobStorage.class);

	private final Map<JobId, AbstractJob> jobs = Collections.synchronizedMap(new HashMap<>());
	private final Predicate<AbstractJob> filter = Predicates.alwaysTrue();
	private final MessageStorage messageStorage = new VolatileMessageStorage();
	private File jobsDir;

	private ScriptRegistry scriptRegistry;
	private ClientStorage clientStorage;

	@Reference(
		name = "script-registry",
		unbind = "-",
		service = ScriptRegistry.class,
		cardinality = ReferenceCardinality.MANDATORY,
		policy = ReferencePolicy.STATIC
	)
	protected void setScriptRegistry(ScriptRegistry registry) {
		this.scriptRegistry = registry;
	}

	@Reference(
		name = "webservice-storage",
		unbind = "-",
		service = WebserviceStorage.class,
		cardinality = ReferenceCardinality.MANDATORY,
		policy = ReferencePolicy.STATIC
	)
	protected void setWebserviceStorage(WebserviceStorage storage) {
		this.clientStorage = storage.getClientStorage();
	}

	@Activate
	public void activate() {
		if ("false".equalsIgnoreCase(System.getProperty("org.daisy.pipeline.persistence")))
			throw new RuntimeException("Persistent job storage is disabled");
		String dataDir = Properties.getGlobalProperty("org.daisy.pipeline.data");
		if (dataDir == null)
			throw new IllegalStateException("'org.daisy.pipeline.data' property is not set");
		activate(new File(dataDir));
	}

	void activate(File dataDir) {
		jobsDir = new File(dataDir, "jobs");
		if (!jobsDir.exists())
			jobsDir.mkdirs();
		restoreJobs();
		logger.debug("FileBasedJobStorage activated with {} restored jobs", jobs.size());
	}

	@Override
	public Iterator<AbstractJob> iterator() {
		return Collections2.filter(this.jobs.values(), this.filter).iterator();
	}

	@Override
	public synchronized Optional<AbstractJob> add(AbstractJob job) {
		if (!jobs.containsKey(job.getId())) {
			job = new PersistentJob(job, jobsDir);
			jobs.put(job.getId(), job);
			return Optional.of(job);
		}
		return Optional.absent();
	}

	@Override
	public synchronized Optional<AbstractJob> remove(JobId jobId) {
		Optional<AbstractJob> job = this.get(jobId);
		if (job.isPresent()) {
			this.jobs.remove(jobId);
			// delete metadata file
			File jsonFile = new File(jobsDir, jobId.toString() + ".json");
			if (jsonFile.exists())
				jsonFile.delete();
		}
		messageStorage.remove(jobId.toString());
		return job;
	}

	@Override
	public synchronized Optional<AbstractJob> get(JobId jobId) {
		AbstractJob job = this.jobs.get(jobId);
		if (job == null)
			return Optional.absent();
		if (this.filter.apply(job))
			return Optional.fromNullable(job);
		return Optional.absent();
	}

	@Override
	public JobStorage filterBy(final JobBatchId batchId) {
		return new FilteredJobStorage(
			jobs, messageStorage, jobsDir,
			Predicates.and(
				this.filter,
				new Predicate<AbstractJob>() {
					@Override
					public boolean apply(AbstractJob job) {
						JobBatchId bId = job.getContext().getBatchId();
						return bId != null && bId.toString().equals(batchId.toString()); }}));
	}

	@Override
	public JobStorage filterBy(final Client client) {
		if (client.getRole().equals(Client.Role.ADMIN))
			return this;
		return new FilteredJobStorage(
			jobs, messageStorage, jobsDir,
			Predicates.and(
				this.filter,
				new Predicate<AbstractJob>() {
					@Override
					public boolean apply(AbstractJob job) {
						return job.getContext().getClient().getId().equals(client.getId()); }}));
	}

	@Override
	public MessageStorage getMessageStorage() {
		return messageStorage;
	}

	private void restoreJobs() {
		File[] jsonFiles = jobsDir.listFiles((dir, name) -> name.endsWith(".json"));
		if (jsonFiles == null)
			return;
		for (File jsonFile : jsonFiles)
			try {
				restoreJob(jsonFile);
			} catch (Exception e) {
				logger.warn("Failed to restore job from {}", jsonFile.getName(), e);
			}
	}

	private void restoreJob(File jsonFile) throws IOException {
		String fileName = jsonFile.getName();
		String jobIdStr = fileName.substring(0, fileName.length() - ".json".length());
		JsonObject json;
		try (Reader reader = Files.newBufferedReader(jsonFile.toPath(), StandardCharsets.UTF_8)) {
			json = JsonParser.parseReader(reader).getAsJsonObject();
		}

		String scriptId = getStringField(json, "script", null);
		if (scriptId == null) {
			logger.warn("Job {} has no script field, skipping", jobIdStr);
			return;
		}
		ScriptService<?> scriptService = scriptRegistry.getScript(scriptId);
		if (scriptService == null) {
			logger.info("Skipping job {}: script {} is not installed", jobIdStr, scriptId);
			return;
		}
		Script script = scriptService.load();
		String clientId = getStringField(json, "client", null);
		Client client = clientId != null
			? clientStorage.get(clientId).or(() -> clientStorage.defaultClient())
			: clientStorage.defaultClient();
		Job.Status status; {
			try {
				status = Job.Status.valueOf(getStringField(json, "status", "ERROR"));
			} catch (IllegalArgumentException e) {
				status = Job.Status.ERROR;
			}
		}
		Priority priority; {
			try {
				priority = Priority.valueOf(getStringField(json, "priority", "MEDIUM").toUpperCase());
			} catch (IllegalArgumentException e) {
				priority = Priority.MEDIUM;
			}
		}
		String niceName = getStringField(json, "niceName", "");
		String batchIdStr = getStringField(json, "batchId", "");
		JobBatchId batchId = new JobBatchId(batchIdStr);
		JobId jobId = JobIdFactory.newIdFromString(jobIdStr);
		URI logFile = new File(jobsDir, jobIdStr + "/" + jobIdStr + ".log").toURI();
		String resultsPath = getStringField(json, "results", null);
		JobResultSet results = JobResultSet.EMPTY;
		if (resultsPath != null) {
			File outputDir = new File(jobsDir, resultsPath);
			File manifestFile = new File(outputDir, "manifest.json");
			if (manifestFile.exists())
				results = readManifest(manifestFile, outputDir, script);
		}
		RestoredJob job = new RestoredJob(jobId, status, priority, niceName,
		                                  client, script, batchId, logFile, results);
		jobs.put(jobId, job);
		logger.debug("Restored job {} (status={}, script={})", jobIdStr, status, scriptId);
	}

	private JobResultSet readManifest(File manifestFile, File outputDir, Script script) throws IOException {
		JsonObject json; {
			try (Reader reader = Files.newBufferedReader(manifestFile.toPath(), StandardCharsets.UTF_8)) {
				json = JsonParser.parseReader(reader).getAsJsonObject();
			}
		}
		JobResultSet.Builder builder = new JobResultSet.Builder(script, outputDir);
		for (String port : json.keySet()) {
			JsonArray items = json.getAsJsonArray(port);
			if (items == null)
				continue;
			for (JsonElement item : items) {
				JsonObject obj = item.getAsJsonObject();
				String path = getStringField(obj, "path", null);
				if (path == null)
					continue;
				String mediaType = getStringField(obj, "mediaType", null);
				File file = new File(outputDir, path);
				builder.addResult(port, URI.create(path), file, mediaType);
			}
		}
		return builder.build();
	}

	private static String getStringField(JsonObject json, String field, String defaultValue) {
		JsonElement e = json.get(field);
		if (e == null || e.isJsonNull())
			return defaultValue;
		return e.getAsString();
	}

	/**
	 * Filtered view over the same backing map.
	 */
	private static class FilteredJobStorage implements JobStorage {

		private final Map<JobId, AbstractJob> jobs;
		private final MessageStorage messageStorage;
		private final File jobsDir;
		private final Predicate<AbstractJob> filter;

		FilteredJobStorage(Map<JobId, AbstractJob> jobs, MessageStorage messageStorage,
		                   File jobsDir, Predicate<AbstractJob> filter) {
			this.jobs = jobs;
			this.messageStorage = messageStorage;
			this.jobsDir = jobsDir;
			this.filter = filter;
		}

		@Override
		public Iterator<AbstractJob> iterator() {
			return Collections2.filter(this.jobs.values(), this.filter).iterator();
		}

		@Override
		public synchronized Optional<AbstractJob> add(AbstractJob job) {
			if (!jobs.containsKey(job.getId())) {
				job = new PersistentJob(job, jobsDir);
				jobs.put(job.getId(), job);
				return Optional.of(job);
			}
			return Optional.absent();
		}

		@Override
		public synchronized Optional<AbstractJob> remove(JobId jobId) {
			Optional<AbstractJob> job = this.get(jobId);
			if (job.isPresent()) {
				this.jobs.remove(jobId);
				File jsonFile = new File(jobsDir, jobId.toString() + ".json");
				if (jsonFile.exists())
					jsonFile.delete();
			}
			messageStorage.remove(jobId.toString());
			return job;
		}

		@Override
		public synchronized Optional<AbstractJob> get(JobId jobId) {
			AbstractJob job = this.jobs.get(jobId);
			if (job == null)
				return Optional.absent();
			if (this.filter.apply(job))
				return Optional.fromNullable(job);
			return Optional.absent();
		}

		@Override
		public JobStorage filterBy(final JobBatchId batchId) {
			return new FilteredJobStorage(
				jobs, messageStorage, jobsDir,
				Predicates.and(
					this.filter,
					new Predicate<AbstractJob>() {
						@Override
						public boolean apply(AbstractJob job) {
							JobBatchId bId = job.getContext().getBatchId();
							return bId != null && bId.toString().equals(batchId.toString()); }}));
		}

		@Override
		public JobStorage filterBy(final Client client) {
			if (client.getRole().equals(Client.Role.ADMIN))
				return this;
			return new FilteredJobStorage(
				jobs, messageStorage, jobsDir,
				Predicates.and(
					this.filter,
					new Predicate<AbstractJob>() {
						@Override
						public boolean apply(AbstractJob job) {
							return job.getContext().getClient().getId().equals(client.getId()); }}));
		}

		@Override
		public MessageStorage getMessageStorage() {
			return messageStorage;
		}
	}
}
