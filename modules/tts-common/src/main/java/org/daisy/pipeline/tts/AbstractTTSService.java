package org.daisy.pipeline.tts;

import java.util.Optional;
import java.util.Map;

import org.daisy.common.properties.Properties;
import org.daisy.common.properties.Properties.Property;
import org.daisy.common.properties.Properties.Type;

public abstract class AbstractTTSService implements TTSService {

	protected static final int DEFAULT_PRIORITY = 1;
	protected static final int DEFAULT_THREADS = 0;

	private final String name;
	private final int defaultOverallPriority;
	private final int defaultReservedThreadNum;

	private Property overallPriority = null;
	private Property reservedThreadNum = null;

	protected AbstractTTSService(String name, int defaultOverallPriority, int defaultReservedThreadNum) {
		this.name = name;
		this.defaultOverallPriority = defaultOverallPriority;
		this.defaultReservedThreadNum = defaultReservedThreadNum;
	}

	/**
	 * This method should be called when the service has been successfully activated.
	 */
	private void publishPriorityAndReservedThreadNumProperties() {
		this.overallPriority = Properties.getProperty("org.daisy.pipeline.tts." + name + ".priority",
		                                              Type.CLIENT,
		                                              "Priority of " + getDisplayName() + " voices relative to voices of other engines",
		                                              false,
		                                              "" + defaultOverallPriority);
		this.reservedThreadNum = Properties.getProperty("org.daisy.pipeline.tts." + name + ".threads",
		                                                Type.ADMIN,
		                                                "Number of reserved threads for " + getDisplayName(),
		                                                false,
		                                                "" + defaultReservedThreadNum,
		                                                // aliases
		                                                "org.daisy.pipeline.tts." + name + ".threads.reserved", // for backwards compatibility
		                                                "org.daisy.pipeline.tts.threads." + name // just because
		                                                );
	}

	@Override
	public final String getName() {
		// This is a hack: make use of the fact that TTSRegistry.addTTS() calls TTSService.getName(),
		// and that addTTS() is called immediately after the service has been successfully activated.
		// The reason why it is not done in AbstractTTSService() is because a service may raise an
		// exception during contruction/activation, and we only want to publish these properties for
		// successfully activated services.
		if (overallPriority == null)
			publishPriorityAndReservedThreadNumProperties();
		return name;
	}

	/**
	 * This method is called from {@link TTSEngine#new}.
	 */
	int getOverallPriority(Map<String,String> properties) throws SynthesisException {
		return getPropertyAsInt(properties, overallPriority).get();
	}

	int reservedThreadNum(Map<String, String> properties) throws SynthesisException {
		return getPropertyAsInt(properties, reservedThreadNum).get();
	}

	protected static Optional<Integer> getPropertyAsInt(Map<String,String> properties, Property prop)
			throws SynthesisException {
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

	protected static Optional<Boolean> getPropertyAsBoolean(Map<String,String> properties, Property prop) {
		String str = prop.getValue(properties);
		if (str != null)
			return Optional.of("true".equals(str.toLowerCase()) || "1".equals(str));
		return Optional.empty();
	}
}
