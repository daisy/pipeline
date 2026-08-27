package org.daisy.pipeline.tts.azure.impl;

import java.util.Map;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.SpeechRateProperty;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Component;

@Component(
	name = "azure-tts-service",
	service = { TTSService.class }
)
public class AzureCognitiveSpeechService extends AbstractTTSService {

	private static final Property AZURE_KEY = Properties.getProperty("org.daisy.pipeline.tts.azure.key",
	                                                                 Type.CLIENT,
	                                                                 "Access key for Azure cognitive speech engine",
	                                                                 true,
	                                                                 null);
	private static final Property AZURE_REGION = Properties.getProperty("org.daisy.pipeline.tts.azure.region",
	                                                                    Type.CLIENT,
	                                                                    "Region for Azure cognitive speech engine",
	                                                                    true,
	                                                                    null);
	private static final SpeechRateProperty SPEECH_RATE = new SpeechRateProperty();

	private static final int DEFAULT_PRIORITY = 15;
	private static final int DEFAULT_THREADS = 2;

	protected AzureCognitiveSpeechService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	@Override
	public String getName() {
		return "azure";
	}

	@Override
	public String getDisplayName() {
		return "Azure"; // "Microsoft Azure"
	}

	@Override
	public AzureCognitiveSpeechEngine newEngine(Map<String,String> properties) throws ServiceDisabledException, SynthesisException {
		String key = AZURE_KEY.getValue(properties);
		if (key == null || "".equals(key))
			throw new ServiceDisabledException("Property not set: " + AZURE_KEY.getName());
		String region = AZURE_REGION.getValue(properties);
		if (region == null || "".equals(region))
			throw new ServiceDisabledException("Property not set: " + AZURE_REGION.getName());
		float speechRate = SPEECH_RATE.getValue(properties);
		return new AzureCognitiveSpeechEngine(this, key, region, speechRate);
	}
}
