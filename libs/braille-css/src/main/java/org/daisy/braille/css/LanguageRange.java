package org.daisy.braille.css;

import java.util.List;
import java.util.Locale;

import cz.vutbr.web.css.PrettyOutput;
import cz.vutbr.web.csskit.OutputUtil;

public interface LanguageRange extends PrettyOutput {

	public boolean matches(Locale language);

	public static String serializeLanguageRangeList(List<LanguageRange> languageRanges) {
		return OutputUtil.appendList(new StringBuilder(), languageRanges, OutputUtil.SELECTOR_DELIM).toString();
	}
}
