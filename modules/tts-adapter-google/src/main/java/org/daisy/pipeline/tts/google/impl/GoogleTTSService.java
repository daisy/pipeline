package org.daisy.pipeline.tts.google.impl;

import java.util.Map;

import javax.sound.sampled.AudioFormat;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.pipeline.tts.SpeechRateProperty;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSEngine;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Component;

/**
 * OSGI service to instantiate the Google Cloud Text-to-speech engine adapter
 *
 * @author Louis Caille @ braillenet.org
 */
@Component(
	name = "google-tts-service",
	service = { TTSService.class }
)
public class GoogleTTSService extends AbstractTTSService {

	private static final Property GOOGLE_APIKEY = Properties.getProperty("org.daisy.pipeline.tts.google.apikey",
	                                                                     Type.CLIENT,
	                                                                     "API key for Google cloud speech engine",
	                                                                     true,
	                                                                     null);
	private static final Property GOOGLE_SAMPLERATE = Properties.getProperty("org.daisy.pipeline.tts.google.samplerate",
	                                                                         Type.CLIENT,
	                                                                         "Audio sample rate of Google cloud voices (in Hz)",
	                                                                         false,
	                                                                         "22050");
	private static final Property GOOGLE_ADDRESS = Properties.getProperty("org.daisy.pipeline.tts.google.address",
	                                                                      Type.STATIC,
	                                                                      "Address of Google cloud speech engine server",
	                                                                      false,
	                                                                      "https://texttospeech.googleapis.com");
	private static final SpeechRateProperty SPEECH_RATE = new SpeechRateProperty();

	private static final int DEFAULT_PRIORITY = 15;

	protected GoogleTTSService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws ServiceDisabledException, SynthesisException {
		String serverAddress = GOOGLE_ADDRESS.getValue(properties); // this is a hidden parameter, it is meant to be used in tests only
		String apiKey = GOOGLE_APIKEY.getValue(properties);
		if (apiKey == null || "".equals(apiKey))
			throw new ServiceDisabledException("Property not set: " + GOOGLE_APIKEY.getName());
		int sampleRate = getPropertyAsInt(properties, GOOGLE_SAMPLERATE).get();
		float speechRate = SPEECH_RATE.getValue(properties);
		AudioFormat audioFormat = new AudioFormat((float) sampleRate, 16, 1, true, false);
		return new GoogleRestTTSEngine(this, serverAddress, apiKey, audioFormat, speechRate);
	}

	@Override
	public String getName() {
		return "google";
	}

	@Override
	public String getDisplayName() {
		return "Google"; // "Google Cloud"
	}
}
