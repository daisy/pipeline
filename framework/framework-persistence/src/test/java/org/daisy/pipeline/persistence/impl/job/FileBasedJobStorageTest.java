package org.daisy.pipeline.persistence.impl.job;

import java.io.File;
import java.io.Writer;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Iterator;

import com.google.common.base.Optional;

import org.daisy.common.priority.Priority;
import org.daisy.common.xproc.XProcPortInfo;
import org.daisy.pipeline.clients.Client;
import org.daisy.pipeline.clients.ClientStorage;
import org.daisy.pipeline.clients.WebserviceStorage;
import org.daisy.pipeline.job.AbstractJob;
import org.daisy.pipeline.job.AbstractJobContext;
import org.daisy.pipeline.job.Job;
import org.daisy.pipeline.job.JobBatchId;
import org.daisy.pipeline.job.JobId;
import org.daisy.pipeline.job.JobIdFactory;
import org.daisy.pipeline.job.JobMonitor;
import org.daisy.pipeline.job.JobResultSet;
import org.daisy.pipeline.job.JobStorage;
import org.daisy.pipeline.job.StatusNotifier;
import org.daisy.pipeline.persistence.impl.webservice.FileBasedClientStorage;
import org.daisy.pipeline.script.Script;
import org.daisy.pipeline.script.ScriptRegistry;
import org.daisy.pipeline.script.ScriptService;
import org.daisy.pipeline.script.XProcPortMetadata;
import org.daisy.pipeline.script.XProcScript;

import org.daisy.common.messaging.MessageAccessor;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FileBasedJobStorageTest {

	@Rule
	public TemporaryFolder tempDir = new TemporaryFolder();

	private File dataDir;
	private File jobsDir;
	private FileBasedJobStorage storage;
	private Script testScript;
	private ClientStorage clientStorage;

	@Before
	public void setUp() throws Exception {
		dataDir = tempDir.newFolder("data");
		jobsDir = new File(dataDir, "jobs");
		jobsDir.mkdirs();
		testScript = new XProcScript.Builder("test-script", "1.0", null, null, null, null, null)
		                            .withOutputPort(
		                                XProcPortInfo.newOutputPort("result", true, true),
		                                new XProcPortMetadata("Result", "", "application/xml"))
		                            .build();
		File clientsFile = new File(dataDir, "clients.conf");
		clientStorage = new FileBasedClientStorage(clientsFile);
		storage = createStorage();
	}

	private FileBasedJobStorage createStorage() {
		FileBasedJobStorage s = new FileBasedJobStorage();
		s.setScriptRegistry(new MockScriptRegistry(testScript));
		s.setWebserviceStorage(new MockWebserviceStorage(clientStorage));
		s.activate(dataDir);
		return s;
	}

	@Test
	public void addAndGet() {
		AbstractJob job = newMockJob();
		Optional<AbstractJob> added = storage.add(job);
		Assert.assertTrue(added.isPresent());
		Assert.assertTrue(storage.get(job.getId()).isPresent());
	}

	@Test
	public void addDuplicate() {
		AbstractJob job = newMockJob();
		storage.add(job);
		Assert.assertFalse(storage.add(job).isPresent());
	}

	@Test
	public void remove() {
		AbstractJob job = newMockJob();
		storage.add(job);
		Optional<AbstractJob> removed = storage.remove(job.getId());
		Assert.assertTrue(removed.isPresent());
		Assert.assertFalse(storage.get(job.getId()).isPresent());
	}

	@Test
	public void removeNonExisting() {
		JobId id = JobIdFactory.newId();
		Assert.assertFalse(storage.remove(id).isPresent());
	}

	@Test
	public void iterate() {
		AbstractJob j1 = newMockJob();
		AbstractJob j2 = newMockJob();
		storage.add(j1);
		storage.add(j2);
		int count = 0;
		for (AbstractJob _j : storage) count++;
		Assert.assertEquals(2, count);
	}

	@Test
	public void filterByClient() {
		Client admin = Client.DEFAULT_ADMIN;
		Optional<Client> c = clientStorage.addClient("user1", "s", Client.Role.CLIENTAPP, "");
		AbstractJob j1 = newMockJob(admin);
		AbstractJob j2 = newMockJob(c.get());
		storage.add(j1);
		storage.add(j2);
		JobStorage filtered = storage.filterBy(c.get());
		int count = 0;
		for (AbstractJob _j : filtered) count++;
		Assert.assertEquals(1, count);
		Assert.assertTrue(filtered.get(j2.getId()).isPresent());
		Assert.assertFalse(filtered.get(j1.getId()).isPresent());
	}

	@Test
	public void filterByAdminSeesAll() {
		Optional<Client> c = clientStorage.addClient("user1", "s", Client.Role.CLIENTAPP, "");
		storage.add(newMockJob(Client.DEFAULT_ADMIN));
		storage.add(newMockJob(c.get()));
		JobStorage filtered = storage.filterBy(Client.DEFAULT_ADMIN);
		int count = 0;
		for (AbstractJob _j : filtered) count++;
		Assert.assertEquals(2, count);
	}

	@Test
	public void filterByBatchId() {
		JobBatchId batch = new JobBatchId("batch-1");
		AbstractJob j1 = newMockJob(Client.DEFAULT_ADMIN, batch);
		AbstractJob j2 = newMockJob(Client.DEFAULT_ADMIN, new JobBatchId("batch-2"));
		storage.add(j1);
		storage.add(j2);
		JobStorage filtered = storage.filterBy(batch);
		int count = 0;
		for (AbstractJob _j : filtered) count++;
		Assert.assertEquals(1, count);
		Assert.assertTrue(filtered.get(j1.getId()).isPresent());
	}

	@Test
	public void restoreFromJsonFile() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440000";
		writeJobJson(jobId, "SUCCESS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "My job", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		Assert.assertEquals(Job.Status.SUCCESS, job.get().getStatus());
		Assert.assertEquals("My job", job.get().getNiceName());
		Assert.assertEquals("test-script", job.get().getScript().getId());
		Assert.assertEquals(Priority.MEDIUM, ((AbstractJob)job.get()).getPriority());
	}

	@Test
	public void restoreWithManifest() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440001";
		writeJobJson(jobId, "SUCCESS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "Book", "", "high");
		File outputDir = new File(jobsDir, jobId + "/output");
		outputDir.mkdirs();
		new File(outputDir, "result").mkdirs();
		File resultFile = new File(outputDir, "result/book.xml");
		resultFile.createNewFile();
		writeManifest(outputDir, "result", "result/book.xml", "application/xml");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		JobResultSet results = job.get().getResults();
		Assert.assertTrue(results.getPorts().contains("result"));
		Assert.assertEquals(1, results.getResults("result").size());
	}

	@Test
	public void restoreSkipsMissingScript() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440002";
		writeJobJson(jobId, "SUCCESS", "nonexistent-script", Client.DEFAULT_ADMIN.getId(),
		             "Name", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Assert.assertFalse(restored.get(JobIdFactory.newIdFromString(jobId)).isPresent());
	}

	@Test
	public void restoreMissingFieldsGetDefaults() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440003";
		File jsonFile = new File(jobsDir, jobId + ".json");
		try (Writer w = Files.newBufferedWriter(jsonFile.toPath(), StandardCharsets.UTF_8)) {
			w.write("{\n");
			w.write("  \"status\": \"ERROR\",\n");
			w.write("  \"script\": \"test-script\"\n");
			w.write("}\n");
		}
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		Assert.assertEquals(Job.Status.ERROR, job.get().getStatus());
		Assert.assertEquals("", job.get().getNiceName());
		Assert.assertEquals(Priority.MEDIUM, ((AbstractJob)job.get()).getPriority());
	}

	@Test
	public void restoreInvalidStatusDefaultsToError() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440004";
		writeJobJson(jobId, "BOGUS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		Assert.assertEquals(Job.Status.ERROR, job.get().getStatus());
	}

	@Test
	public void restoreUnknownClientFallsBackToDefault() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440005";
		writeJobJson(jobId, "SUCCESS", "test-script", "nonexistent-client",
		             "", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		Assert.assertEquals(Client.DEFAULT_ADMIN.getId(), job.get().getClient().getId());
	}

	@Test
	public void restoreIgnoresUnknownFields() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440006";
		File jsonFile = new File(jobsDir, jobId + ".json");
		try (Writer w = Files.newBufferedWriter(jsonFile.toPath(), StandardCharsets.UTF_8)) {
			w.write("{\n");
			w.write("  \"version\": 2,\n");
			w.write("  \"status\": \"SUCCESS\",\n");
			w.write("  \"script\": \"test-script\",\n");
			w.write("  \"futureField\": \"some value\",\n");
			w.write("  \"anotherNew\": 42\n");
			w.write("}\n");
		}
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		Assert.assertEquals(Job.Status.SUCCESS, job.get().getStatus());
	}

	@Test
	public void removeDeletesJsonFile() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440007";
		writeJobJson(jobId, "SUCCESS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "", "", "medium");
		FileBasedJobStorage restored = createStorage();
		JobId id = JobIdFactory.newIdFromString(jobId);
		Assert.assertTrue(restored.get(id).isPresent());
		restored.remove(id);
		Assert.assertFalse(new File(jobsDir, jobId + ".json").exists());
	}

	@Test
	public void restoredJobHasLogFile() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440008";
		writeJobJson(jobId, "SUCCESS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		URI logFile = job.get().getLogFile();
		Assert.assertNotNull(logFile);
		Assert.assertTrue(logFile.toString().contains(jobId + ".log"));
	}

	@Test
	public void restoredJobMonitorReturnsEmptyMessages() throws Exception {
		String jobId = "550e8400-e29b-41d4-a716-446655440009";
		writeJobJson(jobId, "SUCCESS", "test-script", Client.DEFAULT_ADMIN.getId(),
		             "", "", "medium");
		FileBasedJobStorage restored = createStorage();
		Optional<AbstractJob> job = restored.get(JobIdFactory.newIdFromString(jobId));
		Assert.assertTrue(job.isPresent());
		JobMonitor monitor = job.get().getMonitor();
		Assert.assertNotNull(monitor);
		Assert.assertNotNull(monitor.getMessageAccessor());
		Assert.assertTrue(monitor.getMessageAccessor().getAll().isEmpty());
	}

	@Test
	public void escapeSpecialCharacters() {
		Assert.assertEquals("hello", PersistentJob.escape("hello"));
		Assert.assertEquals("say \\\"hi\\\"", PersistentJob.escape("say \"hi\""));
		Assert.assertEquals("line1\\nline2", PersistentJob.escape("line1\nline2"));
		Assert.assertEquals("back\\\\slash", PersistentJob.escape("back\\slash"));
		Assert.assertEquals("", PersistentJob.escape(null));
	}

	private void writeJobJson(String jobId, String status, String script,
	                          String client, String niceName, String batchId,
	                          String priority) throws Exception {
		File jsonFile = new File(jobsDir, jobId + ".json");
		try (Writer w = Files.newBufferedWriter(jsonFile.toPath(), StandardCharsets.UTF_8)) {
			w.write("{\n");
			w.write("  \"version\": 1,\n");
			w.write("  \"status\": \"" + status + "\",\n");
			w.write("  \"script\": \"" + script + "\",\n");
			w.write("  \"client\": \"" + client + "\",\n");
			w.write("  \"niceName\": \"" + niceName + "\",\n");
			w.write("  \"batchId\": \"" + batchId + "\",\n");
			w.write("  \"priority\": \"" + priority + "\",\n");
			w.write("  \"results\": \"" + jobId + "/output\",\n");
			w.write("  \"log\": \"" + jobId + "/" + jobId + ".log\"\n");
			w.write("}\n");
		}
	}

	private void writeManifest(File outputDir, String port, String path,
	                           String mediaType) throws Exception {
		File manifestFile = new File(outputDir, "manifest.json");
		try (Writer w = Files.newBufferedWriter(manifestFile.toPath(), StandardCharsets.UTF_8)) {
			w.write("{\n");
			w.write("  \"" + port + "\": [\n");
			w.write("    {\"path\": \"" + path + "\"");
			if (mediaType != null)
				w.write(", \"mediaType\": \"" + mediaType + "\"");
			w.write("}\n");
			w.write("  ]\n");
			w.write("}\n");
		}
	}

	private AbstractJob newMockJob() {
		return newMockJob(Client.DEFAULT_ADMIN);
	}

	private AbstractJob newMockJob(Client theClient) {
		return newMockJob(theClient, new JobBatchId(""));
	}

	private AbstractJob newMockJob(Client theClient, JobBatchId theBatchId) {
		JobId theId = JobIdFactory.newId();
		return new AbstractJob(
			new AbstractJobContext() {{
				this.id = theId;
				this.client = theClient;
				this.batchId = theBatchId;
				this.niceName = "";
				this.script = testScript;
				this.monitor = new JobMonitor() {
					@Override
					public MessageAccessor getMessageAccessor() { return null; }
					@Override
					public StatusNotifier getStatusUpdates() { return null; }
				};
			}},
			Priority.MEDIUM, false
		) {};
	}

	/**
	 * Minimal ScriptRegistry that returns a single script.
	 */
	private static class MockScriptRegistry extends ScriptRegistry {

		private final Script script;

		MockScriptRegistry(Script script) {
			super(true);
			this.script = script;
		}

		@Override
		public ScriptService<?> getScript(String name) {
			if (script.getId().equals(name))
				return new ScriptService<Script>() {
					@Override public String getId() { return script.getId(); }
					@Override public String getVersion() { return script.getVersion(); }
					@Override public Script load(java.util.Map<String,String> properties) { return script; }
				};
			return null;
		}

		@Override
		protected Iterable<ScriptService<?>> getStaticScripts() {
			return java.util.Collections.emptyList();
		}

		@Override
		protected Iterable<org.daisy.pipeline.script.ScriptServiceProvider> getScriptProviders() {
			return java.util.Collections.emptyList();
		}
	}

	/**
	 * Wraps a ClientStorage in a WebserviceStorage.
	 */
	private static class MockWebserviceStorage implements WebserviceStorage {

		private final ClientStorage clientStorage;

		MockWebserviceStorage(ClientStorage clientStorage) {
			this.clientStorage = clientStorage;
		}

		@Override
		public ClientStorage getClientStorage() {
			return clientStorage;
		}

		@Override
		public org.daisy.pipeline.clients.RequestLog getRequestLog() {
			return null;
		}

		@Override
		public org.daisy.pipeline.clients.JobConfigurationStorage getJobConfigurationStorage() {
			return null;
		}
	}
}
