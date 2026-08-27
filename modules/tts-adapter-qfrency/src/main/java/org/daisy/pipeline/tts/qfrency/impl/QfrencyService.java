package org.daisy.pipeline.tts.qfrency.impl;

import java.io.File;
import java.util.Map;
import java.util.Optional;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.common.shell.BinaryFinder;
import org.daisy.common.spi.ActivationException;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSEngine;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

@Component(
	name = "qfrency-tts-service",
	service = { TTSService.class }
)
public class QfrencyService extends AbstractTTSService {

	private static final Property QFRENCY_PATH = Properties.getProperty("org.daisy.pipeline.tts.qfrency.path",
	                                                                    Type.STATIC,
	                                                                    "Path of `synth` client program for communicating with Qfrency server",
	                                                                    false,
	                                                                    null);
	private static Property QFRENCY_ADDRESS = null;

	private static final int DEFAULT_PRIORITY = 2;

	protected QfrencyService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	private String qfrencyPath;

	@Activate
	protected void activate() throws RuntimeException {
	    qfrencyPath = QFRENCY_PATH.getValue();
		if (qfrencyPath == null) {
			Optional<String> epath = BinaryFinder.find("synth");
			if (epath.isPresent())
				qfrencyPath = epath.get();
			else
				throw new ActivationException("Cannot find qfrency's binary and property '" + QFRENCY_PATH.getName() + "' is not set");
		}
		if (QFRENCY_ADDRESS == null)
			QFRENCY_ADDRESS = Properties.getProperty("org.daisy.pipeline.tts.qfrency.address",
			                                         Type.STATIC,
			                                         "Address if Qfrency speech engine server",
			                                         false,
			                                         "localhost");
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws Throwable {
		if (!new File(qfrencyPath).exists())
			throw new SynthesisException("No executable at " + qfrencyPath);
		String address = QFRENCY_ADDRESS.getValue(properties);
		return new QfrencyEngine(this, qfrencyPath, address);
	}

	@Override
	public String getName() {
		return "qfrency_cli";
	}

	@Override
	public String getDisplayName() {
		return "Qfrency";
	}
}
