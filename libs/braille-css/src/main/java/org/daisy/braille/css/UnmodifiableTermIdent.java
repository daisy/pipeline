package org.daisy.braille.css;

import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermIdent;

public class UnmodifiableTermIdent extends UnmodifiableTerm<String> implements TermIdent {

	public UnmodifiableTermIdent(Term<String> ident) {
		super(ident);
	}

	public UnmodifiableTermIdent(Term<String> ident, Operator overrideOperator) {
		super(ident, overrideOperator);
	}
}
