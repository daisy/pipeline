package cz.vutbr.web.csskit;

import cz.vutbr.web.css.TermPercent;

/**
 * TermPercent
 * @author burgetr
 * @author Jan Svercl, VUT Brno, 2008
 * 			modified by Karel Piwko
 * @version 1.0 * Construction moved to parser
 * 				 * Rewritten toString() method
 */
public class TermPercentImpl extends TermNumericImpl<Float> implements TermPercent {

	protected TermPercentImpl() {
	}

	public boolean isPercentage() {
		return true;
	}

	@Override
	public String toString() {
		StringBuilder s = new StringBuilder();
		Double value = getValue().doubleValue();
		if (value == Math.floor(value))
			s.append(value.intValue());
		else
			s.append(value);
		s.append(OutputUtil.PERCENT_SIGN);
		return s.toString();
	}
}
