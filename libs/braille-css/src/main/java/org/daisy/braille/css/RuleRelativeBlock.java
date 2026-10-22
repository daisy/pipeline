package org.daisy.braille.css;

import java.util.List;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RulePage;
import cz.vutbr.web.css.Selector;
import cz.vutbr.web.csskit.AbstractRuleBlock;

/**
 * A list of declarations and {@code @page} rules that apply to
 * (pseudo-)elements relative to the base element this style is
 * associated with (through a relative selector). For example:
 *
 *     &amp;::before {
 *       content: 'foo';
 *     }
 */
class RuleRelativeBlock extends AbstractRuleBlock<Rule<?>> {

	private final List<Selector> selector;

	RuleRelativeBlock(List<Selector> selector) {
		this.selector = selector;
	}

	RuleRelativeBlock(List<Selector> selector, List<Declaration> declarations) {
		this(selector);
		unlock();
		addAll(declarations);
	}

	public boolean add(Rule<?> r) {
		if (!(r instanceof Declaration || r instanceof RulePage))
			throw new IllegalArgumentException("Element must be either a Declaration or a RulePage, but got " + r);
		return super.add(r);
	}

	public List<Selector> getSelector() {
		return selector;
	}
}
