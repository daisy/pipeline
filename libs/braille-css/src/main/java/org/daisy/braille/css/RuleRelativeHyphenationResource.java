package org.daisy.braille.css;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.RuleBlock;

/**
 * A hyphenation resource style expressed relative to a base
 * {@code @hyphenation-resource} rule (through a relative selector,
 * which must be a {@code :lang} selector). For example:
 *
 *     &amp;:lang(en) {
         system: foo;
 *     }
 */
class RuleRelativeHyphenationResource extends ForwardingRuleBlock<Declaration> implements RuleBlock<Declaration> {

	private final RuleHyphenationResource hyphenationResource;

	RuleRelativeHyphenationResource(RuleHyphenationResource hyphenationResource) {
		super(hyphenationResource);
		this.hyphenationResource = hyphenationResource;
	}

	public RuleHyphenationResource asRuleHyphenationResource() {
		return hyphenationResource;
	}

	@Override
	public RuleRelativeHyphenationResource clone() {
		return new RuleRelativeHyphenationResource((RuleHyphenationResource)delegate.clone());
	}
}
