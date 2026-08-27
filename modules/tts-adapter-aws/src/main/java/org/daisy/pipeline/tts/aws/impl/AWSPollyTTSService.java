package org.daisy.pipeline.tts.aws.impl;

import java.util.Map;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Component;

/**
 * @author mmartida - original author
 * @author Nicolas Pavie - update for pipeline-modules 1.15+
 */
@Component(
	name = "aws-tts-service",
	service = { TTSService.class }
)
public class AWSPollyTTSService extends AbstractTTSService {

	private static final Property AWS_ACCESS_KEY = Properties.getProperty(
		"org.daisy.pipeline.tts.aws.accesskey",
		Type.CLIENT,
		"Access key for Amazon Polly speech engine",
		true,
		null
	);

	private static final Property AWS_SECRET_KEY = Properties.getProperty(
		"org.daisy.pipeline.tts.aws.secretkey",
		Type.CLIENT,
		"Secret key for Amazon Polly speech engine",
		true,
		null);

	private static final Property AWS_REGION = Properties.getProperty(
		"org.daisy.pipeline.tts.aws.region",
		Type.CLIENT,
		"Region for Amazon Polly speech engine",
		true,
		null);

	private static final int DEFAULT_PRIORITY = 15;

	protected AWSPollyTTSService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	@Override
	public AWSPollyTTSEngine newEngine(Map<String,String> properties)
			throws ServiceDisabledException, SynthesisException {

		String accessKey = AWS_ACCESS_KEY.getValue(properties);
		if (accessKey == null || "".equals(accessKey))
			throw new ServiceDisabledException("Property not set: " + AWS_ACCESS_KEY.getName());
		String secretKey = AWS_SECRET_KEY.getValue(properties);
		if (secretKey == null || "".equals(secretKey))
			throw new ServiceDisabledException("Property not set: " + AWS_SECRET_KEY.getName());
		String region = AWS_REGION.getValue(properties);
		if (region == null || "".equals(region))
			throw new ServiceDisabledException("Property not set: " + AWS_REGION.getName());
		return new AWSPollyTTSEngine(this, accessKey, secretKey, region);
	}

	@Override
	public String getName() {
		return "aws";
	}

	@Override
	public String getDisplayName() {
		return "Amazon Polly";
	}
}
