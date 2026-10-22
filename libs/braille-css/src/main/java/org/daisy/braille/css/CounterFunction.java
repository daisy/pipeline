package org.daisy.braille.css;

import java.util.Optional;

import cz.vutbr.web.css.Term;

/**
 * A {@code counter()} function. See <a
 * href="http://braillespecs.github.io/braille-css/#h4_printing-counters-the-counter-function">Printing
 * Counters</a> in the braille CSS specification.
 */
public interface CounterFunction extends Term<CounterFunction> {

	public String getCounter();

	public Optional<CounterStyle> getStyle();

}
