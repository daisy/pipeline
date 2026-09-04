import java.io.File;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import org.daisy.pipeline.audio.AudioClip;
import org.daisy.pipeline.audio.AudioEncoder;
import org.daisy.pipeline.audio.AudioEncoderService;
import org.daisy.pipeline.audio.AudioFileTypes;
import org.daisy.pipeline.audio.AudioUtils;

import org.osgi.service.component.annotations.Component;

/**
 * Audio encoder that outputs WAV as MP3.
 */
@Component(
	name = "mock-encoder",
	service = { AudioEncoderService.class }
)
public class MockEncoder implements AudioEncoderService {

	@Override
	public boolean supportsFileType(AudioFileFormat.Type fileType) {
		return AudioFileTypes.MP3.equals(fileType);
	}

	@Override
	public Optional<AudioEncoder> newEncoder(Map<String,String> params) {
		return Optional.of(
			new AudioEncoder() {
				@Override
				public AudioClip encode(AudioInputStream pcm, AudioFileFormat.Type outputFileType, File outputFile) throws Throwable {
					if (!AudioFileTypes.MP3.equals(outputFileType))
						throw new IllegalArgumentException();
					AudioSystem.write(pcm, AudioFileTypes.WAVE, outputFile);
					return new AudioClip(outputFile, Duration.ZERO, AudioUtils.getDuration(pcm));
				}
			}
		);
	}
}
