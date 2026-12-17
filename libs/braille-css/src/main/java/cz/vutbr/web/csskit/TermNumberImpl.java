package cz.vutbr.web.csskit;

import cz.vutbr.web.css.TermNumber;

/**
 * TermIdent
 * @author Jan Svercl, VUT Brno, 2008
 * 			modified by Karel Piwko
 */
public class TermNumberImpl extends TermNumericImpl<Float> implements TermNumber {

	protected TermNumberImpl() {
	}

	@Override
	public String toString() {
		StringBuilder s = new StringBuilder();
		Double value = getValue().doubleValue();
		if (value == Math.floor(value))
			s.append(value.intValue());
		else
			s.append(value);
		return s.toString();
	}
}
