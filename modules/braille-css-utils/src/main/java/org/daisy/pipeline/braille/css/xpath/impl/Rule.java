package org.daisy.pipeline.braille.css.xpath.impl;

import java.util.Collections;
import java.util.Iterator;
import java.util.Optional;

import com.google.common.collect.Iterables;

import org.daisy.braille.css.InlineStyle;
import org.daisy.pipeline.braille.css.xpath.Style;

public class Rule extends Stylesheet {

	private final String selector;

	/**
	 * @param rule style with a single nested style
	 */
	public Rule(InlineStyle rule) {
		super(rule);
		if (rule == null || rule.getPropertyNames().iterator().hasNext())
			throw new IllegalArgumentException();
		this.selector = Iterables.getOnlyElement(rule.getSelectors());
	}

	@Override
	protected Iterable<String> keys() {
		return Collections.singleton(selector);
	}

	@Override
	protected Optional<String> property() {
		return Optional.empty();
	}

	@Override
	protected Optional<String> selector() {
		return Optional.of(selector);
	}

	@Override
	protected Optional<Style> get(String key) {
		if (selector.equals(key))
			return Optional.of(Stylesheet.of(style.getNestedStyle(key)));
		else
			return Optional.empty();
	}

	@Override
	protected Optional<Style> remove(Iterator<String> keys) {
		while (keys.hasNext())
			if (selector.equals(keys.next()))
				return Optional.empty();
		return Optional.of(this);
	}

	@Override
	protected Iterator<Object> iterate() {
		return Collections.<Object>singleton(this).iterator();
	}

	@Override
	public String toString() {
		return style.toString();
	}

	@Override
	protected String toString(Style parent) {
		return toString();
	}
}
