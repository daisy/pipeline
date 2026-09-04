package org.daisy.pipeline.common;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class LanguageNormalizer {

	/**
	 * Mapping from three- to two-letter language tags
	 */
	private static Map<String,String> langMap = null;

	/**
	 * Subset of ISO 639-3 macrolanguage mappings (full table has ~62 macrolanguages)
	 */
	private static final Map<String,Set<String>> macroLanguageExpansions;
	static {
		Map<String,Set<String>> map = new HashMap<>();
		map.put("zh", setOf("cdo", "cjy", "cmn", "cnp", "cpx", "csp", "czh", "czo",
		                    "gan", "hak", "hsn", "lzh", "mnp", "nan", "wuu", "yue"));
		map.put("ar", setOf("aao", "abh", "abv", "acm", "acq", "acw", "acx", "acy",
		                    "adf", "aeb", "aec", "afb", "ajp", "apc", "apd", "arb",
		                    "arq", "ars", "ary", "arz", "auz", "avl", "ayh", "ayl",
		                    "ayn", "ayp", "bbz", "pga", "shu", "ssh"));
		map.put("no", setOf("nb", "nn"));
		macroLanguageExpansions = map;
	}

	/**
	 * Normalize a three-letter language subtag to the two-letter equivalent if possible.
	 *
	 * Note that because the input is {@link Locale} object, the language has already been
	 * canonicalized via Java's BCP 47 parser, e.g. extlang has been stripped.
	 */
	static Locale normalizeWithoutMacrolanguageHandling(Locale locale) {
		if (langMap == null) {
			String[] allLanguages = Locale.getISOLanguages(); // all two-letter language tags
			langMap = new HashMap<String,String>(allLanguages.length);
			for (String l : allLanguages)
				langMap.put(new Locale(l).getISO3Language(), l);
		}
		String twoLetterLang = langMap.get(locale.getLanguage()); // convert to two-letter
		if (twoLetterLang != null)
			return (new Locale.Builder()).setLocale(locale).setLanguage(twoLetterLang).build();
		return locale;
	}

	/**
	 * Normalize a three-letter language subtag to the two-letter equivalent if possible, and expand
	 * macrolanguages. Returns a set of {@link Locale}.
	 *
	 * Note that because the input is {@link Locale} object, the language has already been
	 * canonicalized via Java's BCP 47 parser, e.g. extlang has been stripped.
	 */
	public static Set<Locale> normalize(Locale locale) {
		Locale normalized = normalizeWithoutMacrolanguageHandling(locale);
		String lang = locale.getLanguage();
		if (lang.isEmpty())
			return Collections.emptySet();
		Set<String> expanded = macroLanguageExpansions.get(lang);
		if (expanded != null)
			return Collections.unmodifiableSet(
				expanded.stream()
				        .map(l -> new Locale.Builder()
				                            .setLocale(normalized)
				                            .setLanguage(l)
				                            .build())
				        .collect(Collectors.toSet()));
		return Collections.singleton(normalized);
	}

	private static Set<String> setOf(String... values) {
		return new HashSet<>(Arrays.asList(values));
	}
}
