package org.daisy.pipeline.tts.osx.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.Map;

import com.sun.jna.NativeLibrary;

import org.daisy.common.file.URLs;
import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;
import org.daisy.common.spi.ActivationException;
import org.daisy.pipeline.tts.AbstractTTSService;
import org.daisy.pipeline.tts.TTSEngine;
import org.daisy.pipeline.tts.TTSService;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

@Component(
	name = "osx-tts-service",
	service = { TTSService.class }
)
public class OSXSpeechService extends AbstractTTSService {

	private static final Property OSXSPEECH_PATH = Properties.getProperty("org.daisy.pipeline.tts.osxspeech.path",
	                                                                      Type.STATIC,
	                                                                      "Path of macOS' command line program `say`",
	                                                                      false,
	                                                                      "/usr/bin/say");

	private static final int DEFAULT_PRIORITY = 2;

	protected OSXSpeechService() {
		super(DEFAULT_PRIORITY, DEFAULT_THREADS);
	}

	private String sayPath;

	@Activate
	protected void activate() throws RuntimeException {
		if (!System.getProperty("os.name").toLowerCase().startsWith("mac os x"))
			throw new ActivationException("osx-speech only works on macOS");
		sayPath = OSXSPEECH_PATH.getValue();
		// unpack dylib
		File dylibFile; {
			try {
				File tmpDirectory; {
					try {
						tmpDirectory = Files.createTempDirectory("pipeline-rococoa-").toFile();
					} catch (Exception e) {
						throw new RuntimeException("Could not create temporary directory", e);
					}
					tmpDirectory.deleteOnExit();
				}
				dylibFile = new File(tmpDirectory, "librococoa.dylib");
				dylibFile.createNewFile();
				dylibFile.deleteOnExit();
				URL dylibURL = URLs.getResourceFromJAR("/native/librococoa-0.10.0.dylib", OSXSpeechService.class);
				dylibURL.openConnection();
				try (FileOutputStream writer = new FileOutputStream(dylibFile);
				     InputStream reader = dylibURL.openStream()) {
					byte[] buffer = new byte[153600];
					int bytesRead = 0;
					while ((bytesRead = reader.read(buffer)) > 0) {
						writer.write(buffer, 0, bytesRead);
						buffer = new byte[153600]; }
				}
			} catch (Throwable e) {
				throw new RuntimeException(
					"Exception occured during unpacking of librococoa-0.10.0.dylib", e);
			}
		}
		NativeLibrary.addSearchPath("rococoa", dylibFile.getParentFile().getAbsolutePath());
	}

	@Override
	public TTSEngine newEngine(Map<String,String> properties) throws Throwable {
		return new OSXSpeechEngine(this, sayPath);
	}

	@Override
	public String getName() {
		return "osx-speech";
	}

	@Override
	public String getDisplayName() {
		return "macOS";
	}
}
