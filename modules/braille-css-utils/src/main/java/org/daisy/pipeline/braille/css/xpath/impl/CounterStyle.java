package org.daisy.pipeline.braille.css.xpath.impl;

import org.daisy.braille.css.InlineStyle;
import org.daisy.braille.css.RuleCounterStyle;

public class CounterStyle extends Stylesheet implements org.daisy.braille.css.CounterStyle {

	private final org.daisy.braille.css.CounterStyle counterStyle;

	public CounterStyle(InlineStyle style) {
		super(style);
		if (style.underlyingObject == null || !(style.underlyingObject instanceof org.daisy.braille.css.CounterStyle))
			throw new IllegalArgumentException();
		counterStyle = (org.daisy.braille.css.CounterStyle)style.underlyingObject;
	}

	@Override
	public String format(int counterValue) {
		return counterStyle.format(counterValue);
	}

	@Override
	public String format(int counterValue, boolean withPrefixAndSuffix) {
		return counterStyle.format(counterValue, withPrefixAndSuffix);
	}

	@Deprecated
	public String getTextTransform(int counterValue) {
		return counterStyle.getTextTransform(counterValue);
	}
}
