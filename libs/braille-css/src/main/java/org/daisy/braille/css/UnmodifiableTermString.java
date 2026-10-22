package org.daisy.braille.css;

import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermString;

public class UnmodifiableTermString extends UnmodifiableTerm<String> implements TermString {

	public UnmodifiableTermString(Term<String> string) {
		super(string);
	}

	public UnmodifiableTermString(Term<String> string, Operator overrideOperator) {
		super(string, overrideOperator);
	}
}
