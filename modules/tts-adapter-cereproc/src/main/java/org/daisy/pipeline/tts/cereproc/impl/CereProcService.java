package org.daisy.pipeline.tts.cereproc.impl;

import java.io.File;
import java.util.Map;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.common.spi.ActivationException;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSEngine;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

public abstract class CereProcService extends AbstractTTSService {

	private final static Property CEREPROC_CLIENT = Properties.getProperty("org.daisy.pipeline.tts.cereproc.client",
	                                                                       Type.STATIC,
	                                                                       "Path of client program for communicating with CereProc server",
	                                                                       false,
	                                                                       "/usr/bin/cspeechclient");
	private static Property CEREPROC_SERVER = null;
	private static Property CEREPROC_PORT = null;
	private static Property CEREPROC_DNN_PORT = null;

	private File client;

	private static final int DEFAULT_PRIORITY = 15;

	protected CereProcService() {
		this("cereproc");
	}

	protected CereProcService(String name) {
		super(name, DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	protected void activate() throws RuntimeException {
	    client = new File(CEREPROC_CLIENT.getValue());
		if (!client.exists())
			throw new ActivationException("No CereProc client installed at " + client);
		if (CEREPROC_SERVER == null)
			CEREPROC_SERVER = Properties.getProperty("org.daisy.pipeline.tts.cereproc.server",
			                                         Type.STATIC,
			                                         "Address of CereProc speech engine server",
			                                         false,
			                                         "localhost");
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws Throwable {
		String server = CEREPROC_SERVER.getValue(properties);
		return newEngine(server, client, properties);
	}

	protected abstract CereProcEngine newEngine(String server, File client, Map<String,String> properties) throws Throwable;

	@Override
	public String getDisplayName() {
		return "CereProc (regular)";
	}

	@Component(
		name = "cereproc-tts-service",
		service = { TTSService.class }
	)
	public static class CereProcStandardService extends CereProcService {

		@Override
		@Activate
		protected void activate() throws RuntimeException {
			super.activate();
			if (CEREPROC_PORT == null)
				CEREPROC_PORT = Properties.getProperty("org.daisy.pipeline.tts.cereproc.port",
				                                       Type.STATIC,
				                                       "Port of CereProc speech engine server for regular voices",
				                                       false,
				                                       null);
		}

		@Override
		protected CereProcEngine newEngine(String server, File client, Map<String,String> properties) throws Throwable {
			int port; {
				String prop = CEREPROC_PORT.getValue(properties);
				if (prop != null) {
					try {
						port = Integer.valueOf(prop);
					} catch (NumberFormatException e) {
						throw new SynthesisException(CEREPROC_PORT.getName() + ": " + prop + "is not a valid number", e);
					}
				} else {
					throw new SynthesisException(CEREPROC_PORT.getName() + " property not set.");
				}
			}
			return new CereProcEngine(CereProcEngine.Variant.STANDARD,
			                          this,
			                          properties,
			                          server,
			                          port,
			                          client);
		}
	}

	@Component(
		name = "cereproc-dnn-tts-service",
		service = { TTSService.class }
	)
	public static class CereProcDNNService extends CereProcService {

		protected CereProcDNNService() {
			// The DNN version is given another name because:
			// a) currently engines with the same name will not fall back to each other
			// b) it is not possible to specify the version when selecting voices through configuration (including CSS)
			super("cereproc.dnn");
		}

		@Override
		public String getDisplayName() {
			return "CereProc (DNN)";
		}

		@Override
		@Activate
		protected void activate() throws RuntimeException {
			super.activate();
			if (CEREPROC_DNN_PORT == null)
				CEREPROC_DNN_PORT = Properties.getProperty("org.daisy.pipeline.tts.cereproc.dnn.port",
				                                           Type.STATIC,
				                                           "Port of CereProc speech engine server for DNN voices",
				                                           false,
				                                           null);
		}

		@Override
		protected CereProcEngine newEngine(String server, File client, Map<String,String> properties) throws Throwable {

			int port; {
				String prop = CEREPROC_DNN_PORT.getValue(properties);
				if (prop != null) {
					try {
						port = Integer.valueOf(prop);
					} catch (NumberFormatException e) {
						throw new SynthesisException(CEREPROC_DNN_PORT.getName() + ": " + prop + "is not a valid number", e);
					}
				} else {
					throw new SynthesisException(CEREPROC_DNN_PORT.getName() + " property not set.");
				}
			}
			return new CereProcEngine(CereProcEngine.Variant.DNN,
			                          this,
			                          properties,
			                          server,
			                          port,
			                          client);
		}
	}
}
