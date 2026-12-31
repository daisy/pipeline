package org.daisy.pipeline.persistence.impl.job;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.daisy.pipeline.job.AbstractJob;
import org.daisy.pipeline.job.Job;
import org.daisy.pipeline.job.JobResult;
import org.daisy.pipeline.job.JobResultSet;
import org.daisy.pipeline.job.impl.JobURIUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wraps a live {@link AbstractJob} to persist its results on completion.
 *
 * <p>When the job reaches a terminal status (SUCCESS, FAIL or ERROR), the job metadata is
 * written to {@code {jobId}.json} in the jobs directory. When results become available,
 * a {@code manifest.json} is written to the output directory. The context (input)
 * directory is deleted after the job has run.</p>
 */
class PersistentJob extends AbstractJob {

	private static final Logger logger = LoggerFactory.getLogger(PersistentJob.class);

	private final File jobsDir;

	PersistentJob(AbstractJob job, File jobsDir) {
		super(job);
		this.jobsDir = jobsDir;
	}

	@Override
	public void managedRun() {
		try {
			super.managedRun();
		} finally {
			logger.info("Deleting context files for job {}", getId());
			JobURIUtils.deleteJobContextDir(getId().toString());
		}
	}

	@Override
	protected void onStatusChanged() {
		Job.Status s = getStatus();
		if (s == Job.Status.SUCCESS || s == Job.Status.FAIL || s == Job.Status.ERROR)
			writeJobMetadata();
	}

	@Override
	protected void onResultsChanged() {
		writeManifest();
	}

	private void writeJobMetadata() {
		File jsonFile = new File(jobsDir, getId().toString() + ".json");
		try (Writer w = Files.newBufferedWriter(jsonFile.toPath(), StandardCharsets.UTF_8)) {
			String jobId = getId().toString();
			w.write("{\n");
			w.write("  \"version\": 1,\n");
			w.write("  \"status\": \"" + getStatus() + "\",\n");
			w.write("  \"script\": \"" + escape(getScript().getId()) + "\",\n");
			w.write("  \"client\": \"" + escape(getClient().getId()) + "\",\n");
			w.write("  \"niceName\": \"" + escape(getNiceName()) + "\",\n");
			w.write("  \"batchId\": \"" + escape(getBatchId().toString()) + "\",\n");
			w.write("  \"priority\": \"" + getPriority().toString().toLowerCase() + "\",\n");
			w.write("  \"results\": \"" + jobId + "/output\",\n");
			w.write("  \"log\": \"" + jobId + "/" + jobId + ".log\"\n");
			w.write("}\n");
		} catch (IOException e) {
			logger.error("Failed to write job metadata for {}", getId(), e);
		}
	}

	private void writeManifest() {
		JobResultSet results = getResults();
		if (results == null)
			return;
		File outputDir; {
			try {
				outputDir = JobURIUtils.getJobOutputDir(getId().toString());
			} catch (IOException e) {
				logger.error("Failed to get output dir for {}", getId(), e);
				return;
			}
		}
		File manifestFile = new File(outputDir, "manifest.json");
		try (Writer w = Files.newBufferedWriter(manifestFile.toPath(), StandardCharsets.UTF_8)) {
			w.write("{\n");
			boolean firstPort = true;
			for (String port : results.getPorts()) {
				if (!firstPort)
					w.write(",\n");
				firstPort = false;
				w.write("  \"" + escape(port) + "\": [\n");
				boolean firstResult = true;
				for (JobResult result : results.getResults(port)) {
					if (!firstResult)
						w.write(",\n");
					firstResult = false;
					URI path = result.getPath();
					w.write("    {\"path\": \"" + escape(path.toString()) + "\"");
					if (result.getMediaType().isPresent())
						w.write(", \"mediaType\": \"" + escape(result.getMediaType().get()) + "\"");
					w.write("}");
				}
				w.write("\n  ]");
			}
			w.write("\n}\n");
		} catch (IOException e) {
			logger.error("Failed to write manifest for {}", getId(), e);
		}
	}

	static String escape(String s) {
		if (s == null)
			return "";
		return s.replace("\\", "\\\\")
		        .replace("\"", "\\\"")
		        .replace("\n", "\\n")
		        .replace("\r", "\\r")
		        .replace("\t", "\\t");
	}
}
