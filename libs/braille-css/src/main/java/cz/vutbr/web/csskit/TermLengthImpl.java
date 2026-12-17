package cz.vutbr.web.csskit;

import cz.vutbr.web.css.TermLength;

public class TermLengthImpl extends TermNumericImpl<Float> implements TermLength {

	protected TermLengthImpl() {
	}

	public boolean isPercentage() {
		return false;
	}

	@Override
	public String toString() {
		StringBuilder s = new StringBuilder();
		Double value = getValue().doubleValue();
		Unit unit = getUnit();
		if (value == Math.floor(value))
			s.append("" + value.intValue());
		else
			s.append("" + value);
		if (unit != null)
			s.append(unit.value());
		return s.toString();
	}
}
