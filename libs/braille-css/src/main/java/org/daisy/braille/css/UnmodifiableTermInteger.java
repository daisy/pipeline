package org.daisy.braille.css;

import cz.vutbr.web.css.TermInteger;
import cz.vutbr.web.css.TermNumeric;

public class UnmodifiableTermInteger extends UnmodifiableTerm<Float> implements TermInteger {

	private final TermInteger integer;

	public UnmodifiableTermInteger(TermInteger integer) {
		super(integer);
		this.integer = integer;
	}

	@Override
	public TermNumeric.Unit getUnit() {
		return null;
	}

	@Override
	public boolean isPercentage() {
		return false;
	}

	@Override
	public int getIntValue() {
		return integer.getIntValue();
	}

	@Override
	public TermInteger setValue(int value) {
		throw new UnsupportedOperationException("immutable object");
	}

	@Override
	public TermInteger setUnit(TermNumeric.Unit unit) {
		throw new UnsupportedOperationException("immutable object");
	}

	@Override
	public String toString() {
		return String.valueOf(getIntValue());
	}
}
