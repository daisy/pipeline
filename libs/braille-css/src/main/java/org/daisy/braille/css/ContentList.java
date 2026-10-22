package org.daisy.braille.css;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermFunction;
import cz.vutbr.web.css.TermIdent;
import cz.vutbr.web.css.TermInteger;
import cz.vutbr.web.css.TermLengthOrPercent;
import cz.vutbr.web.css.TermPercent;
import cz.vutbr.web.css.TermString;
import cz.vutbr.web.css.TermURI;
import cz.vutbr.web.csskit.OutputUtil;
import cz.vutbr.web.csskit.TermStringImpl;
import cz.vutbr.web.csskit.TermURIImpl;

import org.w3c.dom.Attr;
import org.w3c.dom.Element;

/**
 * This class is immutable except when <code>locked</code> is set to false in which case {@link
 * #evaluate()} may be called.
 */
public class ContentList extends AbstractList<Term<?>> implements Term<ContentList> {

	private List<Term<?>> list;
	private final SupportedBrailleCSS css;

	private ContentList(SupportedBrailleCSS css, List<Term<?>> list) {
		super();
		this.list = list;
		this.css = css;
	}

	/**
	 * @param css {@link SupportedBrailleCSS} responsible for creating the {@link ContentList} from
	 *            the declaration containing {@code list}
	 * @param list assumed to not change
	 */
	public static ContentList of(SupportedBrailleCSS css, List<Term<?>> list) {
		return of(css, null, list);
	}

	public static ContentList of(SupportedBrailleCSS css,
	                             Collection<BrailleCSSExtension> extensions,
	                             List<Term<?>> list) {
		List<Term<?>> items = new ArrayList<>();
		for (Term<?> t : list) {
			if (t instanceof UnmodifiableTermString ||
			    t instanceof AttrFunction ||
			    t instanceof ContentFunction ||
			    t instanceof StringFunction ||
			    t instanceof CounterFunction ||
			    t instanceof CountersFunction ||
			    t instanceof TextFunction ||
			    t instanceof LeaderFunction ||
			    t instanceof FlowFunction)
				items.add(t);
			else if (t instanceof TermString)
				items.add(new UnmodifiableTermString((TermString)t, null));
			else if (t instanceof TermFunction) {
				TermFunction func = (TermFunction)t;
				String funcname = func.getFunctionName();
				if ("attr".equals(funcname)) {
					AttrFunction f = AttrFunction.of(func);
					if (f != null && !f.asURL) items.add(f); }
				else if ("content".equals(funcname) || "target-content".equals(funcname)) {
					ContentFunction f = ContentFunction.of(func);
					if (f != null) items.add(f); }
				else if ("string".equals(funcname) || "target-string".equals(funcname)) {
					StringFunction f = StringFunction.of(func);
					if (f != null) items.add(f); }
				else if ("counter".equals(funcname) || "target-counter".equals(funcname)) {
					CounterFunction f = CounterFunction.of(func, extensions);
					if (f != null) items.add(f); }
				else if ("counters".equals(funcname)) {
					CountersFunction f = CountersFunction.of(func, extensions);
					if (f != null) items.add(f); }
				else if ("target-text".equals(funcname)) {
					TextFunction f = TextFunction.of(func);
					if (f != null) items.add(f); }
				else if ("leader".equals(funcname)) {
					LeaderFunction f = LeaderFunction.of(func);
					if (f != null) items.add(f); }
				else if ("flow".equals(funcname)) {
					FlowFunction f = FlowFunction.of(func);
					if (f != null) items.add(f); }
				else if (funcname.matches("-(\\p{L}|_)+-.*")) // vendor prefixed
					items.add(func);
				else
					throw new RuntimeException(funcname + "() function not supported in content list");
			} else
				throw new IllegalArgumentException("unexpected term in content list: " + t);
		}
		return new ContentList(css, items);
	}

	// object is always cloned before it is unlocked
	private boolean locked = true;

	public ContentList lock() {
		locked = true;
		return this;
	}

	@Override
	public Term<?> get(int index) {
		return list.get(index);
	}

	@Override
	public int size() {
		return list.size();
	}

	@Override
	public ContentList getValue() {
		return this;
	}

	@Override
	public Operator getOperator() {
		return null;
	}

	@Override
	public String toString() {
		return Term.serializeTermList(this);
	}

	@Override
	public ContentList shallowClone() {
		try {
			return (ContentList)super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError("coding error");
		}
	}

	@Override
	public ContentList clone() {
		ContentList clone = shallowClone();
		clone.list = new ArrayList<>(list);
		return clone;
	}

	public ContentList mutableClone() {
		ContentList clone = clone();
		clone.locked = false;
		return clone;
	}

	@Override
	public ContentList setValue(ContentList value) {
		throw new UnsupportedOperationException("Unmodifiable");
	}

	@Override
	public ContentList setOperator(Operator operator) {
		throw new UnsupportedOperationException("Unmodifiable");
	}

	/**
	 * {@link SupportedBrailleCSS} instance that was used to create this {@link ContentList}.
	 */
	public SupportedBrailleCSS getSupportedBrailleCSS() {
		return css;
	}

	/**
	 * Evaluate <code>attr()</code> and <code>content()</code> values.
	 *
	 * This method is mutating.
	 */
	public void evaluate(Element context) {
		for (int i = 0; i < list.size(); i++) {
			Term<?> t = list.get(i);
			Term<?> evaluated = t; {
				if (t instanceof AttrFunction)
					evaluated = ((AttrFunction)t).evaluate(context);
				if (t instanceof ContentFunction)
					evaluated = ((ContentFunction)t).evaluate(context);
				else if (t instanceof StringFunction)
					evaluated = ((StringFunction)t).evaluate(context);
				else if (t instanceof CounterFunction)
					evaluated = ((CounterFunction)t).evaluate(context);
				else if (t instanceof TextFunction)
					evaluated = ((TextFunction)t).evaluate(context);
			}
			if (evaluated == t)
				;
			else if (locked)
				throw new UnsupportedOperationException("Unmodifiable");
			else if (evaluated == null)
				list.remove(i--);
			else
				list.set(i, evaluated);
		}
	}

	/**
	 * This class is immutable
	 */
	public static class AttrFunction extends UnmodifiableTerm<AttrFunction> {

		private final TermIdent name;
		private final boolean asURL;

		public String getAttributeName() {
			return name.getValue();
		}

		private AttrFunction(TermIdent name, boolean asURL) {
			this.name = name;
			this.asURL = asURL;
		}

		/**
		 * @param fn assumed to not change
		 */
		private static AttrFunction of(TermFunction fn) {
			if (!"attr".equals(fn.getFunctionName()))
				return null;
			TermIdent name = null;
			boolean asURL = false;
			for (Term<?> arg : fn)
				if (name == null)
					if (arg instanceof TermIdent)
						name = (TermIdent)arg;
					else
						return null;
				else if (asURL == false)
					if (arg instanceof TermIdent)
						if ("url".equals(((TermIdent)arg).getValue()))
							asURL = true;
						else
							return null;
					else
						return null;
				else
					return null;
			if (name != null)
				return new AttrFunction(name, asURL);
			return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private Term<String> evaluate(Element context) {
			Attr attr = context.getAttributeNode(name.getValue());
			if (attr == null)
				return null;
			if (asURL) {
				TermURI evaluated = new TermURIImpl(){}.setValue(attr.getValue());
				String base = context.getBaseURI();
				if (base != null && !"".equals(base))
					try {
						evaluated.setBase(new URI(base).toURL());
					} catch (URISyntaxException | MalformedURLException e) {
						throw new IllegalArgumentException(e);
					}
				return new UnmodifiableTermURI(evaluated);
			} else
				return new UnmodifiableTermString(new TermStringImpl(){}.setValue(attr.getValue()));
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			s.append("attr").append(OutputUtil.FUNCTION_OPENING).append(name);
			if (asURL)
				s.append(" url");
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}

	public static class URL {

		private final TermURI url;
		private final AttrFunction urlAttr;

		public boolean isAttrFunction() {
			return urlAttr != null;
		}

		public AttrFunction asAttrFunction() {
			if (urlAttr == null)
				throw new UnsupportedOperationException();
			return urlAttr;
		}

		public TermURI asURL() {
			if (url == null)
				throw new UnsupportedOperationException();
			return url;
		}

		private URL(TermURI url) {
			this.url = url;
			this.urlAttr = null;
		}

		private URL(AttrFunction urlAttr) {
			this.url = null;
			this.urlAttr = urlAttr;
		}

		/**
		 * @param t assumed to not change
		 */
		private static URL of(Term<?> t) {
			if (t instanceof TermURI)
				return new URL((TermURI)t);
			else if (t instanceof TermFunction) {
				AttrFunction a = AttrFunction.of((TermFunction)t);
				if (a != null) {
					if (!a.asURL)
						a = new AttrFunction(a.name, true);
					return new URL(a);
				} else
					return null; }
			else
				return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private URL evaluate(Element context) {
			if (urlAttr != null) {
				Attr attr = context.getAttributeNode(urlAttr.name.getValue());
				if (attr == null)
					return null;
				TermURI evaluated = new TermURIImpl(){}.setValue(attr.getValue());
				String base = context.getBaseURI();
				if (base != null && !"".equals(base))
					try {
						evaluated.setBase(new URI(base).toURL());
					} catch (URISyntaxException | MalformedURLException e) {
						throw new IllegalArgumentException(e);
					}
				return new URL(evaluated);
			} else
				return this;
		}

		@Override
		public String toString() {
			if (url != null)
				return url.toString();
			else
				return urlAttr.toString();
		}
	}

	/**
	 * This class is immutable
	 */
	public static class ContentFunction extends UnmodifiableTerm<ContentFunction> {

		// this field needs to be package private because it is used in BrailleCssSerializer
		private final Optional<URL> target;

		public Optional<URL> getTarget() {
			return target;
		}

		private ContentFunction() {
			this.target = Optional.empty();
		}

		private ContentFunction(URL target) {
			this.target = Optional.of(target);
		}

		/**
		 * @param fn assumed to not change
		 */
		private static ContentFunction of(TermFunction fn) {
			boolean needTarget = false;
			if ("target-content".equals(fn.getFunctionName()))
				needTarget = true;
			else if (!"content".equals(fn.getFunctionName()))
				return null;
			URL target = null;
			for (Term<?> arg : fn)
				if (needTarget && target == null) {
					target = URL.of(arg);
					if (target == null)
						return null; }
				else
					return null;
			if (needTarget && target != null)
				return new ContentFunction(target);
			else if (!needTarget && target == null)
				return new ContentFunction();
			return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private Term<?> evaluate(Element context) {
			if (target.isPresent()) {
				URL url = target.get();
				URL evaluatedURL = url.evaluate(context);
				if (evaluatedURL == null)
					return null;
				else if (evaluatedURL != url)
					return new ContentFunction(evaluatedURL);
			} else
				return new UnmodifiableTermString(new TermStringImpl(){}.setValue(context.getTextContent()));
			return this;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			if (target.isPresent())
				return "target-content(" + target.get() + ")";
			else
				return "content()";
		}
	}

	/**
	 * This class is immutable
	 */
	public static class StringFunction extends UnmodifiableTerm<StringFunction> {

		private final Optional<URL> target;
		private final TermIdent name;
		private final Optional<Scope> scope;

		public String getName() {
			return name.getValue();
		}

		public Optional<URL> getTarget() {
			return target;
		}

		public Optional<Scope> getScope() {
			return scope;
		}

		public enum Scope {

			FIRST("first"),
			START("start"),
			LAST("last"),
			START_EXCEPT_FIRST("start-except-first"),
			START_EXCEPT_LAST("start-except-last"),
			LAST_EXCEPT_START("last-except-start"),
			PAGE_FIRST("page-first"),
			PAGE_START("page-start"),
			PAGE_LAST("page-last"),
			PAGE_START_EXCEPT_LAST("page-start-except-last"),
			PAGE_LAST_EXCEPT_START("page-last-except-start"),
			SPREAD_FIRST("spread-first"),
			SPREAD_START("spread-start"),
			SPREAD_LAST("spread-last"),
			SPREAD_START_EXCEPT_LAST("spread-start-except-last"),
			SPREAD_LAST_EXCEPT_START("spread-last-except-start");

			private final String ident;

			private static final Map<String,Scope> lookup = new HashMap<>(); static {
				for (Scope scope : EnumSet.allOf(Scope.class))
					lookup.put(scope.ident, scope); }

			private Scope(String ident) {
				this.ident = ident;
			}

			public static Scope of(TermIdent term) throws IllegalArgumentException {
				Scope scope = lookup.get(term.getValue());
				if (scope == null)
					throw new IllegalArgumentException("unexpected scope argument in string() function: " + term.getValue());
				return scope;
			}

			@Override
			public String toString() {
				return ident;
			}
		}

		private StringFunction(TermIdent name, Optional<TermIdent> scope) throws IllegalArgumentException {
			this.target = Optional.empty();
			this.name = name;
			this.scope = scope.map(Scope::of);
		}

		private StringFunction(URL target, TermIdent name) {
			this.target = Optional.of(target);
			this.name = name;
			this.scope = Optional.empty();
		}

		/**
		 * @param fn assumed to not change
		 */
		private static StringFunction of(TermFunction fn) {
			boolean needTarget = false;
			if ("target-string".equals(fn.getFunctionName()))
				needTarget = true;
			else if (!"string".equals(fn.getFunctionName()))
				return null;
			URL target = null;
			TermIdent name = null;
			TermIdent scope = null;
			for (Term<?> arg : fn)
				if (needTarget && target == null) {
					target = URL.of(arg);
					if (target == null)
						return null; }
				else if (name == null)
					if (arg instanceof TermIdent)
						name = (TermIdent)arg;
					else
						return null;
				else if (scope == null)
					if (arg instanceof TermIdent)
						scope = (TermIdent)arg;
					else
						return null;
				else
					return null;
			if (name != null)
				if (needTarget && target != null)
					if (scope != null)
						return null;
					else
						return new StringFunction(target, name);
				else if (!needTarget && target == null)
					try {
						return new StringFunction(name, Optional.ofNullable(scope));
					} catch (IllegalArgumentException e) {
						// invalid scope argument
					}
			return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private StringFunction evaluate(Element context) {
			if (target.isPresent()) {
				URL url = target.get();
				URL evaluatedURL = url.evaluate(context);
				if (evaluatedURL == null)
					return null;
				else if (evaluatedURL != url)
					return new StringFunction(evaluatedURL, name);
			}
			return this;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			if (target.isPresent()) {
				s.append("target-string").append(OutputUtil.FUNCTION_OPENING);
				s.append(target.get()).append(", ").append(name);
			}  else {
				s.append("string").append(OutputUtil.FUNCTION_OPENING).append(name);
				if (scope.isPresent())
					s.append(", ").append(scope.get());
			}
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}

	// FIXME: why are the two CounterStyle classes not a single class? only because of XML serialization?
	public static class CounterStyle {

		// these fields need to be package private because they are used in BrailleCssSerializer
		final String name;
		final TermString symbol;
		final TermFunction symbols;
		final org.daisy.braille.css.CounterStyle style;

		private CounterStyle(TermIdent name) {
			if ("none".equals(name.getValue()))
				this.name = null;
			else
				this.name = name.getValue();
			this.symbol = null;
			this.symbols = null;
			this.style = null;
		}

		private CounterStyle(TermString symbol) {
			this.name = null;
			this.symbol = symbol;
			this.symbols = null;
			this.style = org.daisy.braille.css.CounterStyle.constant(symbol.getValue());
		}

		private CounterStyle(TermFunction style) throws IllegalArgumentException {
			this.name = null;
			this.symbol = null;
			this.symbols = style;
			this.style = org.daisy.braille.css.CounterStyle.fromSymbolsFunction(style);
		}

		/**
		 * @param t assumed to not change
		 */
		private static CounterStyle of(Term<?> t) {
			if (t instanceof TermIdent)
				return new CounterStyle((TermIdent)t);
			else if (t instanceof TermString)
				return new CounterStyle((TermString)t);
			else if (t instanceof TermFunction)
				try {
					return new CounterStyle((TermFunction)t);
				} catch (IllegalArgumentException e) {
					// invalid symbols() function
				}
			return null;
		}

		@Override
		public String toString() {
			if (name != null)
				return name;
			else if (symbol != null)
				return symbol.toString();
			else if (symbols != null)
				return symbols.toString();
			else
				return "none";
		}
	}

	/**
	 * This class is immutable
	 */
	public static class CounterFunction extends UnmodifiableTerm<org.daisy.braille.css.CounterFunction>
		                                implements org.daisy.braille.css.CounterFunction {

		private final Optional<URL> target;
		private final TermIdent name;
		private final Optional<CounterStyle> style;

		@Override
		public String getCounter() {
			return name.getValue();
		}

		@Override
		public Optional<org.daisy.braille.css.CounterStyle> getStyle() {
			return style.map(x -> x.style);
		}

		/**
		 * Style identifier or definition ({@code symbols()} function)
		 */
		public Optional<String> getStyleName() {
			return style.map(Object::toString);
		}

		public Optional<URL> getTarget() {
			return target;
		}

		private CounterFunction(TermIdent name, Optional<CounterStyle> style) {
			this.target = Optional.empty();
			this.name = name;
			this.style = style;
		}

		private CounterFunction(URL target, TermIdent name, Optional<CounterStyle> style) {
			this.target = Optional.of(target);
			this.name = name;
			this.style = style;
		}

		/**
		 * @param fn assumed to not change
		 */
		private static CounterFunction of(TermFunction fn, Collection<BrailleCSSExtension> extensions) {
			boolean needTarget = false;
			if ("target-counter".equals(fn.getFunctionName()))
				needTarget = true;
			else if (!"counter".equals(fn.getFunctionName()))
				return null;
			URL target = null;
			TermIdent name = null;
			CounterStyle style = null;
			for (Term<?> arg : fn)
				if (needTarget && target == null) {
					target = URL.of(arg);
					if (target == null)
						return null; }
				else if (name == null) {
					if (extensions != null)
						if (arg instanceof TermIdent && ((TermIdent)arg).getValue().startsWith("-")) {
							// if the counter name starts with an extension prefix, let the extension parse it
							String n = ((TermIdent)arg).getValue();
							for (BrailleCSSExtension x : extensions)
								if (n.startsWith(x.getPrefix()))
									try {
										name = x.parseCounterName(arg);
										break;
									} catch (IllegalArgumentException e) {
										return null;
									}
						} else
							// other, give extensions the chance to normalize names
							for (BrailleCSSExtension x : extensions)
								try {
									name = x.parseCounterName(arg);
									break;
								} catch (IllegalArgumentException e) {
									// continue
								}
					if (name == null && arg instanceof TermIdent)
						name = (TermIdent)arg;
					if (name == null)
						return null;
				} else if (style == null) {
					style = CounterStyle.of(arg);
					if (style == null)
						return null; }
				else
					return null;
			if (name != null)
				if (needTarget && target != null)
					return new CounterFunction(target, name, Optional.ofNullable(style));
				else if (!needTarget && target == null)
					return new CounterFunction(name, Optional.ofNullable(style));
			return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private CounterFunction evaluate(Element context) {
			if (target.isPresent()) {
				URL url = target.get();
				URL evaluatedURL = url.evaluate(context);
				if (evaluatedURL == null)
					return null;
				else if (evaluatedURL != url)
					return new CounterFunction(evaluatedURL, name, style);
			}
			return this;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			if (target.isPresent()) {
				s.append("target-counter").append(OutputUtil.FUNCTION_OPENING);
				s.append(target.get());
				s.append(", ");
			} else
				s.append("counter").append(OutputUtil.FUNCTION_OPENING);
			s.append(name);
			if (style.isPresent())
				s.append(", ").append(style.get());
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}

	/**
	 * This class is immutable
	 */
	public static class CountersFunction extends UnmodifiableTerm<CountersFunction> {

		private final TermIdent name;
		private final String separator;
		private final Optional<CounterStyle> style;

		public String getCounter() {
			return name.getValue();
		}

		public Optional<org.daisy.braille.css.CounterStyle> getStyle() {
			return style.map(x -> x.style);
		}

		/**
		 * Style identifier or definition ({@code symbols()} function)
		 */
		public Optional<String> getStyleName() {
			return style.map(Object::toString);
		}

		public String getSeparator() {
			return separator;
		}

		private CountersFunction(TermIdent name, String separator, Optional<CounterStyle> style) {
			this.name = name;
			this.separator = separator;
			this.style = style;
		}

		/**
		 * @param fn assumed to not change
		 */
		private static CountersFunction of(TermFunction fn, Collection<BrailleCSSExtension> extensions) {
			if (!"counters".equalsIgnoreCase(fn.getFunctionName()))
				return null;
			TermIdent name = null;
			String separator = null;
			CounterStyle style = null;
			for (Term<?> arg : fn)
				if (name == null) {
					if (extensions != null)
						if (arg instanceof TermIdent && ((TermIdent)arg).getValue().startsWith("-")) {
							// if the counter name starts with an extension prefix, let the extension parse it
							String n = ((TermIdent)arg).getValue();
							for (BrailleCSSExtension x : extensions)
								if (n.startsWith(x.getPrefix()))
									try {
										name = x.parseCounterName(arg);
										break;
									} catch (IllegalArgumentException e) {
										return null;
									}
						} else
							// other, give extensions the chance to normalize names
							for (BrailleCSSExtension x : extensions)
								try {
									name = x.parseCounterName(arg);
									break;
								} catch (IllegalArgumentException e) {
									// continue
								}
					if (name == null && arg instanceof TermIdent)
						name = (TermIdent)arg;
					if (name == null)
						// invalid first argument of counters() function: should be the counter name
						return null;
				} else if (separator == null) {
					if (arg instanceof TermString)
						separator = ((TermString)arg).getValue();
					else
						//invalid second argument of counters() function: should be a string
						return null;
				} else if (style == null) {
					style = CounterStyle.of(arg);
					if (style == null)
						// invalid third argument of counters() function: should be a counter style
						return null; }
				else
					// unexpected argument of counters() function: function takes at most three arguments
					return null;
			if (name == null || separator == null)
				// counters() function requires at least two arguments
				return null;
			else
				return new CountersFunction(name, separator, Optional.ofNullable(style));
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			s.append("counters").append(OutputUtil.FUNCTION_OPENING);
			s.append(name);
			s.append(", ").append(separator);
			if (style.isPresent())
				s.append(", ").append(style.get());
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}

	/**
	 * This class is immutable
	 */
	public static class TextFunction extends UnmodifiableTerm<TextFunction> {

		private final URL target;

		public URL getTarget() {
			return target;
		}

		private TextFunction(URL target) {
			this.target = target;
		}

		/**
		 * @param fn assumed to not change
		 */
		private static TextFunction of(TermFunction fn) {
			if (!"target-text".equals(fn.getFunctionName()))
				return null;
			URL target = null;
			for (Term<?> arg : fn)
				if (target == null) {
					target = URL.of(arg);
					if (target == null)
						return null; }
				else
					return null;
			if (target != null)
				return new TextFunction(target);
			return null;
		}

		/**
		 * Evaluate <code>attr()</code> and <code>content()</code> values.
		 */
		private TextFunction evaluate(Element context) {
			URL evaluatedTarget = target.evaluate(context);
			if (evaluatedTarget == null)
				return null;
			else if (evaluatedTarget != target)
				return new TextFunction(evaluatedTarget);
			return this;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			return "target-text(" + target + ")";
		}
	}

	/**
	 * This class is immutable
	 */
	public static class LeaderFunction extends UnmodifiableTerm<LeaderFunction> {

		private final TermString pattern;
		private final Optional<TermLengthOrPercent> position;
		private final Optional<Alignment> alignment;

		public String getPattern() {
			return pattern.getValue();
		}

		public Optional<String> getPosition() {
			return position.map(Object::toString);
		}

		public Optional<Alignment> getAlignment() {
			return alignment;
		}

		public enum Alignment {

			LEFT("left"),
			CENTER("center"),
			RIGHT("right");

			private final String ident;

			private static final Map<String,Alignment> lookup = new HashMap<>(); static {
				for (Alignment alignment : EnumSet.allOf(Alignment.class))
					lookup.put(alignment.ident, alignment); }

			private Alignment(String ident) {
				this.ident = ident;
			}

			public static Alignment of(TermIdent term) throws IllegalArgumentException {
				Alignment alignment = lookup.get(term.getValue());
				if (alignment == null)
					throw new IllegalArgumentException("unexpected alignment argument in leader() function: " + term.getValue());
				return alignment;
			}

			@Override
			public String toString() {
				return ident;
			}
		}

		private LeaderFunction(TermString pattern, Optional<TermLengthOrPercent> position, Optional<TermIdent> alignment)
				throws IllegalArgumentException {
			this.pattern = pattern;
			this.position = position;
			this.alignment = alignment.map(Alignment::of);
		}

		/**
		 * @param fn assumed to not change
		 */
		private static LeaderFunction of(TermFunction fn) {
			if (!"leader".equals(fn.getFunctionName()))
				return null;
			TermString pattern = null;
			TermLengthOrPercent position = null;
			TermIdent alignment = null;
			for (Term<?> arg : fn)
				if (pattern == null)
					if (arg instanceof TermString) {
						pattern = (TermString)arg;
						if (!pattern.getValue().matches("[\\u2800-\\u28ff]*")) // \\p{IsBraillePatterns}*
							return null; }
					else
						return null;
				else if (position == null)
					if (arg instanceof TermInteger || arg instanceof TermPercent)
						position = (TermLengthOrPercent)arg;
					else
						return null;
				else if (alignment == null)
					if (arg instanceof TermIdent)
						alignment = (TermIdent)arg;
					else
						return null;
				else
					return null;
			if (pattern != null)
				try {
					return new LeaderFunction(pattern, Optional.ofNullable(position), Optional.ofNullable(alignment));
				} catch (IllegalArgumentException e) {
					// invalid alignment argument
				}
			return null;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			s.append("leader").append(OutputUtil.FUNCTION_OPENING).append(pattern);
			if (position.isPresent())
				s.append(", ").append(position.get());
			if (alignment.isPresent())
				s.append(", ").append(alignment.get());
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}

	/**
	 * This class is immutable
	 */
	public static class FlowFunction extends UnmodifiableTerm<FlowFunction> {

		private final TermIdent from;
		private final Optional<Scope> scope;

		public String getFlowName() {
			return from.getValue();
		}

		public Optional<Scope> getScope() {
			return scope;
		}

		public enum Scope {

			DOCUMENT("document"),
			VOLUME("volume"),
			PAGE("page");

			private final String ident;

			private static final Map<String,Scope> lookup = new HashMap<>(); static {
				for (Scope scope : EnumSet.allOf(Scope.class))
					lookup.put(scope.ident, scope); }

			private Scope(String ident) {
				this.ident = ident;
			}

			public static Scope of(TermIdent term) throws IllegalArgumentException {
				Scope scope = lookup.get(term.getValue());
				if (scope == null)
					throw new IllegalArgumentException(
						"unexpected scope argument in string() function: " + term.getValue());
				return scope;
			}

			@Override
			public String toString() {
				return ident;
			}
		}

		private FlowFunction(TermIdent from, Optional<TermIdent> scope) throws IllegalArgumentException {
			this.from = from;
			this.scope = scope.map(Scope::of);
		}

		/**
		 * @param fn assumed to not change
		 */
		private static FlowFunction of(TermFunction fn) {
			if (!"flow".equals(fn.getFunctionName()))
				return null;
			TermIdent from = null;
			TermIdent scope = null;
			for (Term<?> arg : fn)
				if (from == null)
					if (arg instanceof TermIdent)
						from = (TermIdent)arg;
					else
						return null;
				else if (scope == null)
					if (arg instanceof TermIdent)
						scope = (TermIdent)arg;
					else
						return null;
				else
					return null;
			if (from != null)
				try {
					return new FlowFunction(from, Optional.ofNullable(scope));
				} catch (IllegalArgumentException e) {
					// invalid scope argument
				}
			return null;
		}

		@Override
		public Operator getOperator() {
			return null;
		}

		@Override
		public String toString() {
			StringBuilder s = new StringBuilder();
			s.append("flow").append(OutputUtil.FUNCTION_OPENING).append(from);
			if (scope.isPresent())
				s.append(", ").append(scope.get());
			s.append(OutputUtil.FUNCTION_CLOSING);
			return s.toString();
		}
	}
}
