package org.daisy.braille.css;

import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RuleBlock;
import cz.vutbr.web.css.RulePage;

/**
 * A page style expressed relative to a base {@code @page} rule
 * (through a relative selector, which can be a page pseudo-class or a
 * page type selector). For example:
 *
 *     &amp;:left {
 *       margin-top: 1ch;
 *     }
 */
class RuleRelativePage extends ForwardingRuleBlock<Rule<?>> implements RuleBlock<Rule<?>> {

	private final RulePage page;

	RuleRelativePage(RulePage page) {
		super(page);
		if (page.getName() != null || page.getPseudo() == null)
			throw new RuntimeException();
		this.page = page;
	}

	public RulePage asRulePage() {
		return page;
	}

	@Override
	public RuleRelativePage clone() {
		return new RuleRelativePage((RulePage)delegate.clone());
	}
}
