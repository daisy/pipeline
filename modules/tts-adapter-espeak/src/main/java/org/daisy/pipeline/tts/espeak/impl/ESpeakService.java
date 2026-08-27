package org.daisy.pipeline.tts.espeak.impl;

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
	name = "espeak-tts-service",
	service = { TTSService.class }
)
public class ESpeakService extends AbstractTTSService {

	private static final Property ESPEAK_PATH = Properties.getProperty("org.daisy.pipeline.tts.espeak.path",
	                                                                   Type.STATIC,
	                                                                   "Path of eSpeak executable",
	                                                                   false,
	                                                                   null);

	private static final int DEFAULT_PRIORITY = 2;

	protected ESpeakService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	private File eSpeakFile;

	@Activate
	protected void activate() throws RuntimeException {
		eSpeakFile = null; {
			String prop = ESPEAK_PATH.getValue();
			if (prop != null) {
				Optional<File> epath = BinaryFinder.get(prop);
				if (epath.isPresent())
					eSpeakFile = epath.get();
			}
			if (eSpeakFile == null) {
				Optional<String> epath = BinaryFinder.find("espeak");
				if (epath.isPresent())
					eSpeakFile = new File(epath.get());
			}
		}
		if (eSpeakFile == null)
			throw new ActivationException("Cannot find eSpeak's binary using system property " + ESPEAK_PATH.getName());
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws Throwable {
		return new ESpeakEngine(this, eSpeakFile);
	}

	@Override
	public String getName() {
		return "espeak";
	}

	@Override
	public String getDisplayName() {
		return "eSpeak";
	}
}
