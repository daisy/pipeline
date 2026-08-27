package org.daisy.pipeline.tts;

import java.util.Optional;
import java.util.Map;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;

public abstract class AbstractTTSService implements TTSService {

	protected static final int DEFAULT_PRIORITY = 1;
	protected static final int DEFAULT_THREADS = 0;

	private final int defaultOverallPriority;
	private final int defaultReservedThreadNum;

	private Property overallPriority = null;
	private Property reservedThreadNum = null;

	protected AbstractTTSService(int defaultOverallPriority, int defaultReservedThreadNum) {
		this.defaultOverallPriority = defaultOverallPriority;
		this.defaultReservedThreadNum = defaultReservedThreadNum;
	}

	/**
	 * This method is called from {@link TTSRegistry#addTTS}, i.e. after the service has been successfully activated.
	 */
	void publishPriorityAndReservedThreadNumProperties() {
		this.overallPriority = Properties.getProperty("org.daisy.pipeline.tts." + getName() + ".priority",
		                                              Type.CLIENT,
		                                              "Priority of " + getDisplayName() + " voices relative to voices of other engines",
		                                              false,
		                                              "" + defaultOverallPriority);
		this.reservedThreadNum = Properties.getProperty("org.daisy.pipeline.tts." + getName() + ".threads",
		                                                Type.ADMIN,
		                                                "Number of reserved threads for " + getDisplayName(),
		                                                false,
		                                                "" + defaultReservedThreadNum,
		                                                // aliases
		                                                "org.daisy.pipeline.tts." + getName() + ".threads.reserved", // for backwards compatibility
		                                                "org.daisy.pipeline.tts.threads." + getName() // just because
		                                                );
	}

	/**
	 * This method is called from {@link TTSEngine#configureOverallPriorityAndReservedThreadNum}.
	 */
	int getOverallPriority(Map<String,String> properties) throws SynthesisException {
		return getPropertyAsInt(properties, overallPriority).get();
	}

	int reservedThreadNum(Map<String, String> properties) throws SynthesisException {
		return getPropertyAsInt(properties, reservedThreadNum).get();
	}

	protected static Optional<Integer> getPropertyAsInt(Map<String,String> properties, Property prop) throws SynthesisException {
		String str = prop.getValue(properties);
		if (str != null) {
			try {
				return Optional.of(Integer.valueOf(str));
			} catch (NumberFormatException e) {
				throw new SynthesisException(str + " is not a valid a value for property " + prop.getName());
			}
		}
		return Optional.empty();
	}
}
