package org.daisy.braille.css;

import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RuleBlock;

/**
 * A volume style expressed relative to a base {@code @page} rule
 * (through a relative selector, which must be a volume
 * pseudo-class). For example:
 *
 *     &amp;:first {
 *       max-length: 3;
 *     }
 */
class RuleRelativeVolume extends ForwardingRuleBlock<Rule<?>> implements RuleBlock<Rule<?>> {

	private final RuleVolume volume;

	RuleRelativeVolume(RuleVolume volume) {
		super(volume);
		if (volume.getPseudo() == null)
			throw new RuntimeException();
		this.volume = volume;
	}

	public RuleVolume asRuleVolume() {
		return volume;
	}

	@Override
	public RuleRelativeVolume clone() {
		return new RuleRelativeVolume((RuleVolume)delegate.clone());
	}
}
