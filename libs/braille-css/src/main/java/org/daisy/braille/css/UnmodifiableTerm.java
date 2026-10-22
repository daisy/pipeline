package org.daisy.braille.css;

import cz.vutbr.web.css.Term;

public class UnmodifiableTerm<T> implements Term<T> {

	private final Term<T> underlyingTerm;
	private final Operator operator;

	public UnmodifiableTerm() {
		underlyingTerm = null;
		operator = null;
	}

	public UnmodifiableTerm(Term<T> term) {
		underlyingTerm = term;
		operator = term.getOperator();
	}

	public UnmodifiableTerm(Term<T> term, Operator overrideOperator) {
		underlyingTerm = term;
		operator = overrideOperator;
	}

	@Override
	public T getValue() {
		if (underlyingTerm == null)
			throw new UnsupportedOperationException("not implemented");
		return underlyingTerm.getValue();
	}

	@Override
	public Operator getOperator() {
		if (underlyingTerm == null)
			throw new UnsupportedOperationException("not implemented");
		return operator;
	}

	@SuppressWarnings("unchecked")
	@Override
	public UnmodifiableTerm<T> shallowClone() {
		try {
			return (UnmodifiableTerm<T>)super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError("coding error");
		}
	}

	@Override
	public UnmodifiableTerm<T> clone() {
		return shallowClone();
	}

	@Override
	public String toString() {
		return underlyingTerm.toString();
	}

	@Override
	public UnmodifiableTerm<T> setValue(T value) {
		throw new UnsupportedOperationException("Unmodifiable");
	}

	@Override
	public UnmodifiableTerm<T> setOperator(Operator operator) {
		throw new UnsupportedOperationException("Unmodifiable");
	}
}
