package org.daisy.pipeline.common;

import java.util.Locale;

// deprecated: use LanguageNormalizer
public class NormalizeLang {

	public static Locale normalize(Locale locale) {
		return LanguageNormalizer.normalizeWithoutMacrolanguageHandling(locale);
	}
}
