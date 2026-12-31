package org.daisy.pipeline.persistence.impl.webservice;

import java.io.File;

import org.daisy.common.properties.Properties;
import org.daisy.pipeline.clients.ClientStorage;
import org.daisy.pipeline.clients.JobConfigurationStorage;
import org.daisy.pipeline.clients.RequestLog;
import org.daisy.pipeline.clients.RequestLogEntry;
import org.daisy.pipeline.clients.WebserviceStorage;
import org.daisy.pipeline.job.JobId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

@Component(
	name = "webservice-storage",
	service = { WebserviceStorage.class }
)
public class FileBasedWebserviceStorage implements WebserviceStorage {

	private static final Logger logger = LoggerFactory.getLogger(FileBasedWebserviceStorage.class);

	private ClientStorage clientStorage;

	@Activate
	public void activate() {
		if ("false".equalsIgnoreCase(System.getProperty("org.daisy.pipeline.persistence")))
			throw new RuntimeException("Persistent storage is disabled");
		String dataDir = Properties.getGlobalProperty("org.daisy.pipeline.data");
		if (dataDir == null)
			throw new IllegalStateException("'org.daisy.pipeline.data' property is not set");
		File clientsFile = new File(dataDir, "clients.conf");
		this.clientStorage = new FileBasedClientStorage(clientsFile);
		logger.debug("Bringing FileBasedWebserviceStorage up");
	}

	@Override
	public ClientStorage getClientStorage() {
		return clientStorage;
	}

	/**
	 * @deprecated No-op implementation. Request logging is not persisted.
	 */
	@Deprecated
	@Override
	public RequestLog getRequestLog() {
		return NO_OP_REQUEST_LOG;
	}

	/**
	 * @deprecated No-op implementation. Job configurations are not persisted.
	 */
	@Deprecated
	@Override
	public JobConfigurationStorage getJobConfigurationStorage() {
		return NO_OP_JOB_CONFIGURATION_STORAGE;
	}

	private static final RequestLog NO_OP_REQUEST_LOG = new RequestLog() {
		@Override public boolean contains(RequestLogEntry entry) { return false; }
		@Override public void add(RequestLogEntry entry) {}
	};

	private static final JobConfigurationStorage NO_OP_JOB_CONFIGURATION_STORAGE = new JobConfigurationStorage() {
		@Override public boolean add(JobId id, String configuration) { return true; }
		@Override public String get(JobId id) { return ""; }
		@Override public boolean delete(JobId id) { return true; }
	};
}
