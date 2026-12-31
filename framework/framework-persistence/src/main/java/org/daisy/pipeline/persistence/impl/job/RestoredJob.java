package org.daisy.pipeline.persistence.impl.job;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.daisy.common.messaging.Message;
import org.daisy.common.messaging.Message.Level;
import org.daisy.common.messaging.MessageAccessor;
import org.daisy.common.priority.Priority;
import org.daisy.pipeline.clients.Client;
import org.daisy.pipeline.job.AbstractJob;
import org.daisy.pipeline.job.AbstractJobContext;
import org.daisy.pipeline.job.Job;
import org.daisy.pipeline.job.JobBatchId;
import org.daisy.pipeline.job.JobId;
import org.daisy.pipeline.job.JobMonitor;
import org.daisy.pipeline.job.JobResultSet;
import org.daisy.pipeline.job.StatusNotifier;
import org.daisy.pipeline.script.Script;

/**
 * Read-only {@link AbstractJob} reconstructed from a persisted JSON file.
 *
 * <p>Restored jobs have a fixed terminal status and cannot be run. The monitor returns
 * empty messages (messages are not persisted); the log file is still available via
 * {@link #getLogFile}.</p>
 */
class RestoredJob extends AbstractJob {

	RestoredJob(JobId id, Job.Status status, Priority priority, String niceName,
	            Client client, Script script, JobBatchId batchId,
	            URI logFile, JobResultSet results) {
		super(new RestoredJobContext(id, niceName, client, script, batchId, logFile, results),
				priority, true);
		setStatus(status);
	}

	private static class RestoredJobContext extends AbstractJobContext {
		RestoredJobContext(JobId id, String niceName, Client client, Script script,
		                   JobBatchId batchId, URI logFile, JobResultSet results) {
			this.id = id;
			this.niceName = niceName != null ? niceName : "";
			this.client = client;
			this.script = script;
			this.batchId = batchId != null ? batchId : new JobBatchId("");
			this.logFile = logFile;
			this.results = results != null ? results : JobResultSet.EMPTY;
			this.monitor = NO_OP_MONITOR;
		}
	}

	private static final JobMonitor NO_OP_MONITOR = new JobMonitor() {

			@Override
			public MessageAccessor getMessageAccessor() {
				return EMPTY_MESSAGE_ACCESSOR;
			}
			
			@Override
			public StatusNotifier getStatusUpdates() {
				return EMPTY_STATUS_NOTIFIER;
			}
		};

	private static final MessageAccessor EMPTY_MESSAGE_ACCESSOR = new MessageAccessor() {

			@Override
			public List<Message> getAll() {
				return Collections.emptyList();
			}
			
			@Override
			public void listen(Consumer<Integer> callback) {
			}
			
			@Override
			public void unlisten(Consumer<Integer> callback) {
			}
			
			@Override
			public BigDecimal getProgress() {
				return BigDecimal.ONE;
			}
			
			@Override
			public MessageFilter createFilter() {
				return EMPTY_FILTER;
			}
		};

	private static final MessageAccessor.MessageFilter EMPTY_FILTER = new MessageAccessor.MessageFilter() {

			@Override
			public MessageAccessor.MessageFilter filterLevels(Set<Level> levels) {
				return this;
			}
			
			@Override
			public MessageAccessor.MessageFilter greaterThan(int sequence) {
				return this;
			}

			@Override
			public MessageAccessor.MessageFilter inRange(int start, int end) {
				return this;
			}
			
			@Override
			public List<Message> getMessages() {
				return Collections.emptyList();
			}
		};

	private static final StatusNotifier EMPTY_STATUS_NOTIFIER = new StatusNotifier() {

			@Override
			public void listen(Consumer<Job.Status> listener) {
			}
			
			@Override
			public void unlisten(Consumer<Job.Status> listener) {
			}
		};
}
