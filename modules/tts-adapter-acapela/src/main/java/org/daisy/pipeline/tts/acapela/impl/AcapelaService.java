package org.daisy.pipeline.tts.acapela.impl;

import java.util.Map;

import javax.sound.sampled.AudioFormat;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.common.spi.ActivationException;
import org.daisy.common.spi.annotations.LoadWith;
import org.daisy.pipeline.tts.RoundRobinLoadBalancer;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSEngine;
import org.daisy.pipeline.tts.TTSService;

import com.sun.jna.Native;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

@Component(
	name = "acapela-tts-service",
	service = { TTSService.class }
)
@LoadWith(JNAClassLoader.class)
public class AcapelaService extends AbstractTTSService {

	private static Property ACAPELA_SAMPLERATE = null;
	private static Property ACAPELA_SERVERS = null;
	private static Property ACAPELA_SPEED = null;

	private static final int DEFAULT_PRIORITY = 15;
	private static final int DEFAULT_THREADS = 3;

	protected AcapelaService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	@Activate
	protected void activate() throws RuntimeException {
		if (System.getProperty("os.name").toLowerCase().indexOf("win") >= 0)
			throw new ActivationException("This version of Acapela doesn't run on Windows");
		try {
			Native.loadLibrary(NscubeLibrary.JNA_LIBRARY_NAME, NscubeLibrary.class);
		} catch (Throwable e) {
			throw new ActivationException("Unable to load 'nscube' library", e);
		}
		if (ACAPELA_SAMPLERATE == null)
			ACAPELA_SAMPLERATE = Properties.getProperty("org.daisy.pipeline.tts.acapela.samplerate",
			                                            Type.CLIENT,
			                                            "Audio sample rate of Acapela voices (in Hz)",
			                                            false,
			                                            "22050");
		if (ACAPELA_SERVERS == null)
			ACAPELA_SERVERS = Properties.getProperty("org.daisy.pipeline.tts.acapela.servers",
			                                         Type.STATIC,
			                                         "Addresses of Acapela speech engine servers",
			                                         false,
			                                         "localhost:0");
		if (ACAPELA_SPEED == null)
			ACAPELA_SPEED = Properties.getProperty("org.daisy.pipeline.tts.acapela.speed",
			                                       Type.STATIC,
			                                       "Expected ms per word for Acapela speech engine",
			                                       false,
			                                       "300");
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws Throwable {

		// settings
		int sampleRate = getPropertyAsInt(properties, ACAPELA_SAMPLERATE).get();
		int speed = getPropertyAsInt(properties, ACAPELA_SPEED).get();

		AudioFormat format = new AudioFormat((float) sampleRate, 16, 1, true, false);

		// load balancer
		String serverVal = ACAPELA_SERVERS.getValue(properties);
		RoundRobinLoadBalancer balancer;
		try {
			balancer = new RoundRobinLoadBalancer(serverVal, this);
		} catch (Exception e) {
			throw new SynthesisException("invalid value for property " + ACAPELA_SERVERS.getName());
		}
		return new AcapelaEngine(this, format, balancer, speed);
	}

	@Override
	public String getName() {
		return "acapela";
	}

	@Override
	public String getDisplayName() {
		return "Acapela";
	}
}
