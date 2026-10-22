package org.daisy.braille.css;

import java.util.List;

import com.google.common.collect.ForwardingList;

import cz.vutbr.web.css.MediaQueryList;
import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RuleBlock;
import cz.vutbr.web.css.StyleSheet.Origin;

abstract class ForwardingRuleBlock<E> extends ForwardingList<E> {

	protected final RuleBlock<E> delegate;

	ForwardingRuleBlock(RuleBlock<E> delegate) {
		this.delegate = delegate;
	}

	public List<E> delegate() {
		return delegate;
	}

	public Origin getOrigin() {
		return delegate.getOrigin();
	}

	public void setOrigin(Origin origin) {
		delegate.setOrigin(origin);
	}

	public MediaQueryList getMediaQueries() {
		return delegate.getMediaQueries();
	}

	public void setMediaQueries(MediaQueryList media) {
		delegate.setMediaQueries(media);
	}

	public List<E> asList() {
		return delegate.asList();
	}

	public Rule<E> replaceAll(List<E> replacement) {
		return delegate.replaceAll(replacement);
	}

	public Rule<E> unlock() {
		return delegate.unlock();
	}
}
