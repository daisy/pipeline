package org.daisy.braille.css;

import java.net.URL;

import cz.vutbr.web.css.TermURI;

public class UnmodifiableTermURI extends UnmodifiableTerm<String> implements TermURI {

	private final TermURI uri;

	public UnmodifiableTermURI(TermURI uri) {
		super(uri);
		this.uri = uri;
	}

	@Override
	public Operator getOperator() {
		return null;
	}

	@Override
	public URL getBase() {
		return uri.getBase();
	}

	@Override
	public TermURI setBase(URL base) {
		throw new UnsupportedOperationException("Unmodifiable");
	}
}
