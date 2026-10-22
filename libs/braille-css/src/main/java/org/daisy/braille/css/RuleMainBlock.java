package org.daisy.braille.css;

import java.util.List;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.csskit.AbstractRuleBlock;

/**
 * The main declaration list of an inline style.
 */
class RuleMainBlock extends AbstractRuleBlock<Declaration> {

	RuleMainBlock() {
		super();
	}

	RuleMainBlock(List<Declaration> declarations) {
		this();
		replaceAll(declarations);
	}

	@Override
	public String toString() {
		return Declaration.serializeDeclarationList(this, "; ");
	}
}
