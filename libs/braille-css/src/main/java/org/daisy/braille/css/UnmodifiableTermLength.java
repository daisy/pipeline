package org.daisy.braille.css;

import cz.vutbr.web.css.TermLength;
import cz.vutbr.web.css.TermNumeric;

public class UnmodifiableTermLength extends UnmodifiableTerm<Float> implements TermLength {

	private final TermLength length;

	public UnmodifiableTermLength(TermLength length) {
		super(length);
		this.length = length;
	}

	@Override
	public TermNumeric.Unit getUnit() {
		return length.getUnit();
	}

	@Override
	public boolean isPercentage() {
		return false;
	}

	@Override
	public TermLength setUnit(TermNumeric.Unit unit) {
		throw new UnsupportedOperationException("immutable object");
	}
}
