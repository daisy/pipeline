package org.daisy.braille.css;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Iterables;

import cz.vutbr.web.css.CombinedSelector;
import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.MediaSpec;
import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RuleBlock;
import cz.vutbr.web.css.RuleMargin;
import cz.vutbr.web.css.RulePage;
import cz.vutbr.web.css.RuleSet;
import cz.vutbr.web.css.Selector;
import cz.vutbr.web.css.Selector.Combinator;
import cz.vutbr.web.css.Selector.PseudoClass;
import cz.vutbr.web.css.Selector.PseudoElement;
import cz.vutbr.web.css.Selector.SelectorPart;
import cz.vutbr.web.css.SourceLocator;
import cz.vutbr.web.css.SupportedCSS;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermURI;
import cz.vutbr.web.csskit.DeclarationImpl;
import cz.vutbr.web.csskit.TermURIImpl;
import cz.vutbr.web.domassign.DeclarationTransformer;

import org.daisy.braille.css.BrailleCSSParserFactory.Context;
import org.daisy.braille.css.BrailleCSSProperty.Content;
import org.daisy.braille.css.BrailleCSSProperty.StringSet;
import org.daisy.braille.css.SelectorImpl.PseudoElementImpl;

import org.w3c.dom.Element;

/**
 * Tree reprentation of a CSS style of an element, that is the result of cascading and which can be
 * serialized in a style attribute. This serialization to style attributes (or "inlining") is an
 * operation intended to be done by CSS processors internally, and as such the resuling style
 * attributes are not valid in an input document. The tree structure is based on Sass' nesting of
 * selectors.
 *
 * This class is immutable
 */
public class InlineStyle implements Cloneable {

	public final static InlineStyle EMPTY = Factory.DEFAULT.builder().build();

	// note that even though the declarations are assumed to not change, we don't assume they are unmodifiable
	protected Iterable<? extends Declaration> declarations;
	protected SortedMap<String,InlineStyle> nestedStyles; // sorted by key
	protected Context context;
	private final Factory factory;

	public final Object underlyingObject; // - CounterStyle
	                                      // - RuleHyphenationResource
	                                      // - null

	public final boolean isEmpty() {
		if (nestedStyles != null)
			return false;
		if (declarations instanceof SimpleInlineStyle)
			// a SimpleInlineStyle is never *really* empty because it contains information about initial values
			return false;
		if (declarations == null)
			return true;
		if (Iterables.isEmpty(declarations))
			return true;
		return false;
	}

	private boolean evaluated = false;

	/**
	 * Evaluate <code>attr()</code> and <code>content()</code> values in <code>content</code> and
	 * <code>string-set</code> properties.
	 */
	public final InlineStyle evaluate(Element context) {
		if (evaluated) return this;
		InlineStyle copy = null;
		if (declarations != null) {
			Iterable<? extends Declaration> evaluatedDeclarations = evaluateDeclarations(context);
			if (copy == null && evaluatedDeclarations != declarations)
				copy = clone();
			if (copy != null) {
				copy.declarations = evaluatedDeclarations;
				copy.declarationMap = null;
			}
		}
		if (nestedStyles != null) {
			SortedMap<String,InlineStyle> nestedStylesCopy = new TreeMap<>(sortSelectors);
			for (Map.Entry<String,InlineStyle> e : nestedStyles.entrySet()) {
				InlineStyle nestedStyle = e.getValue();
				InlineStyle nestedStyleEvaluated = nestedStyle.evaluate(context);
				if (copy == null && nestedStyleEvaluated != nestedStyle)
					copy = clone();
				nestedStylesCopy.put(e.getKey(), nestedStyleEvaluated);
			}
			if (copy != null)
				copy.nestedStyles = nestedStylesCopy;
		}
		if (copy != null) {
			copy.evaluated = true;
			return copy;
		} else
			return this;
	}

	private Iterable<? extends Declaration> evaluateDeclarations(Element context) {
		Iterable<? extends Declaration> copy = null;
		if (declarations != null)
			for (Declaration d : declarations) {
				if (d instanceof PropertyValue) {
					PropertyValue pv = (PropertyValue)d;
					CSSProperty p = pv.getCSSProperty();
					if (p == Content.content_list) {
						Term<?> v = pv.getValue();
						if (v instanceof ContentList) {
							// clone because evaluate() mutates the value
							if (copy == null)
								copy = copyDeclarations();
							// find value in cloned declarations
							for (Declaration dd : copy)
								if (((PropertyValue)dd).getCSSProperty() == Content.content_list) {
									((ContentList)((PropertyValue)dd).getValue()).evaluate(context);
									((ContentList)((PropertyValue)dd).getValue()).lock();
									break; }
						} else
							throw new IllegalStateException(); // coding error
					} else if (p == StringSet.list_values) {
						Term<?> v = pv.getValue();
						if (v instanceof StringSetList) {
							// clone because evaluate() mutates the value
							if (copy == null)
								copy = copyDeclarations();
							// find value in cloned declarations
							for (Declaration dd : copy)
								if (((PropertyValue)dd).getCSSProperty() == StringSet.list_values) {
									((StringSetList)((PropertyValue)dd).getValue()).evaluate(context);
									((StringSetList)((PropertyValue)dd).getValue()).lock();
									break; }
						} else
							throw new IllegalStateException(); // coding error
					}
				}
			}
		if (copy != null)
			return copy;
		else
			return declarations;
	}

	// also used in BrailleCssParser
	public static Declaration evaluateDeclaration(Declaration declaration, Element context) {
		if (!(declaration instanceof PropertyValue))
			return declaration;
		PropertyValue pv = (PropertyValue)declaration;
		PropertyValue copy = null;
		CSSProperty p = pv.getCSSProperty();
		if (p == Content.content_list) {
			if (pv.getValue() instanceof ContentList) {
				// clone because evaluate() mutates the value
				copy = ((PropertyValue)declaration).mutableClone();
				((ContentList)copy.getValue()).evaluate(context);
				((ContentList)copy.getValue()).lock();
			} else
				throw new IllegalStateException(); // coding error
		} else if (p == StringSet.list_values) {
			if (pv.getValue() instanceof StringSetList) {
				// clone because evaluate() mutates the value
				copy = ((PropertyValue)declaration).mutableClone();
				((StringSetList)copy.getValue()).evaluate(context);
				((StringSetList)copy.getValue()).lock();
			} else
				throw new IllegalStateException(); // coding error
		}
		if (copy != null)
			return copy;
		else
			return declaration;
	}

	/**
	 * @return a mutable deep copy of the {@code declarations} field
	 */
	private Iterable<? extends Declaration> copyDeclarations() {
		if (declarations instanceof SimpleInlineStyle)
			return ((SimpleInlineStyle)declarations).mutableClone();
		else {
			List<Declaration> declarationsCopy = new ArrayList<>();
			for (Declaration dd : declarations)
				if (dd instanceof PropertyValue)
					declarationsCopy.add(((PropertyValue)dd).mutableClone());
				else
					declarationsCopy.add((Declaration)dd.clone());
			return ImmutableList.copyOf(declarationsCopy);
		}
	}

	private Map<String,Declaration> declarationMap = null;

	private Map<String,Declaration> getDeclarationMap() {
		if (declarations != null) {
			synchronized (this) {
				if (declarationMap == null) {
					declarationMap = new TreeMap<>();
					for (Declaration d : declarations)
						declarationMap.put(d.getProperty(), d);
				}
			}
		}
		return declarationMap;
	}

	public final Iterable<String> getPropertyNames() {
		if (declarations != null)
			return getDeclarationMap().keySet();
		else
			return Collections.emptyList();
	}

	/**
	 * Caller must guarantee that the {@link Declaration} objects will not be modified.
	 */
	public final Iterable<Declaration> getDeclarations() {
		if (declarations != null)
			return getDeclarationMap().values();
		else
			return Collections.emptyList();
	}

	public final Iterable<String> getSelectors() {
		if (nestedStyles != null)
			return nestedStyles.keySet();
		else
			return Collections.emptyList();
	}

	private List<InlineStyle> rules = null;

	public final Iterable<InlineStyle> getRules() {
		if (nestedStyles != null) {
			synchronized (this) {
				if (rules == null) {
					rules = new ArrayList<>();
					for (Map.Entry<String,InlineStyle> e : nestedStyles.entrySet())
						rules.add(factory.builder().add(e.getKey(), e.getValue()).build());
				}
			}
			return rules;
		} else
			return Collections.emptyList();
	}

	/**
	 * Return the style as a {@link SimpleInlineStyle} object.
	 *
	 * @param mutable Whether the caller wishes to mutate the returned object.
	 * @throws UnsupportedOperationException if this is not a simple inline style
	 */
	public final SimpleInlineStyle asSimpleInlineStyle(boolean mutable) {
		if (nestedStyles != null)
			throw new UnsupportedOperationException("not a simple inline style: " + toString());
		else if (declarations == null)
			return SimpleInlineStyle.EMPTY;
		else if (context != Context.ELEMENT)
			throw new UnsupportedOperationException("not a simple inline style: " + toString());
		else if (!(declarations instanceof SimpleInlineStyle))
			throw new IllegalStateException(); // coding error
		SimpleInlineStyle s = (SimpleInlineStyle)declarations;
		if (mutable && !s.isEmpty())
			s = s.mutableClone(); // makes a deep copy
		return s;
	}

	/**
	 * Get the declaration for the given property name.
	 *
	 * Caller must guarantee that the object will not be modified.
	 */
	public final Declaration getDeclaration(String propertyName) {
		return getDeclaration(propertyName, false);
	}

	/**
	 * @param includeInitial Whether to include the initial value if the style does not contain the property.
	 */
	public final Declaration getDeclaration(String propertyName, boolean includeInitial) {
		if (declarations != null) {
			Declaration d = getDeclarationMap().get(propertyName);
			if (d != null)
				return d;
		}
		if (includeInitial && declarations instanceof SimpleInlineStyle)
			return ((SimpleInlineStyle)declarations).getOrDefault(propertyName);
		return null;
	}

	/**
	 * Get the nested style for the given selector.
	 */
	public final InlineStyle getNestedStyle(String selector) {
		if (nestedStyles != null) {
			InlineStyle n = nestedStyles.get(selector);
			if (n != null)
				return n;
		}
		if (context == Context.ELEMENT) {
			// return empty @page rule rather than null, in order to make it possible to
			// get default page property values using s:getOrDefault()
			if ("@page".equals(selector))
				// by passing parser this object will not be empty (because it contains
				// information about initial values, see #isEmpty())
				return factory.builder(Context.PAGE).build();
		}
		return null;
	}

	/**
	 * Remove declaration if key is a property name, or nested style if key is a selector.
	 */
	public final InlineStyle remove(String key) {
		if (getDeclaration(key) != null ||
			nestedStyles != null && nestedStyles.containsKey(key))
			return factory.builder(this).remove(key).build();
		else
			return this;
	}

	/**
	 * For each provided key, remove declaration if key is a property name, or rule if key is a selector.
	 */
	public final InlineStyle remove(Iterator<String> keys) {
		if (keys.hasNext()) {
			Factory.Builder b = factory.builder(this);
			while (keys.hasNext()) {
				String key = keys.next();
				if (getDeclaration(key) != null ||
				    nestedStyles != null && nestedStyles.containsKey(key))
					b = b.remove(key);
			}
			return b.build();
		}
		return this;
	}

	/**
	 * Add other styles to this style. Properties are overwritten by properties declared in
	 * following style items.
	 *
	 * @param styles objects must be of type {@link InlineStyle} or {@link Declaration}.
	 */
	public final InlineStyle add(Iterator<Object> styles) {
		Factory.Builder b = null;
		while (styles.hasNext()) {
			Object s = styles.next();
			if (s instanceof InlineStyle) {
				if (((InlineStyle)s).isEmpty())
					continue;
				if (b == null) b = factory.builder(this);
				b.add((InlineStyle)s);
			} else if (s instanceof Declaration) {
				if (b == null) b = factory.builder(this);
				b.add((Declaration)s);
			} else
				throw new IllegalArgumentException();
		}
		if (b != null)
			return b.build();
		else
			return this;
	}

	/**
	 * Add a declaration. If a declaration for the same property already exists, it is overwritten.
	 */
	public final InlineStyle add(Declaration declaration) {
		return factory.builder(this).add(declaration).build();
	}

	/**
	 * @param contentList assumed to not change
	 */
	public final InlineStyle add(String propertyName, ContentList contentList) {
		return add(
			new PropertyValue(propertyName,
			                  Content.content_list,
			                  contentList,
			                  null,
			                  contentList.getSupportedBrailleCSS()));
	}

	/**
	 * Add a rule. If a rule with the same selector already exists, the rules are merged. Properties
	 * in the existing rule are overwritten by properties in the new rule.
	 */
	public final InlineStyle add(String key, InlineStyle nestedStyle) {
		return factory.builder(this).add(key, nestedStyle).build();
	}

	@Override
	public InlineStyle clone() {
		try {
			return (InlineStyle)super.clone();
		} catch (CloneNotSupportedException e) {
			throw new InternalError("coding error");
		}
	}

	@Override
	public String toString() {
		return toString(this, null, null);
	}

	/**
	 * @param relativeTo If not {@code null}, include only those declarations that are needed
	 *                   to reconstruct this style with {@code relativeTo} as the parent
	 *                   style. Relativizes even if the parent style is empty.
	 */
	public String toString(InlineStyle relativeTo) {
		if (relativeTo == null)
			return toString();
		return relativize(relativeTo).toString();
	}

	public String toPrettyString(String indentation) {
		// this function doesn't update the cache, nor does it store the string in the style object, as
		// it's meant to pretty print a style (for the purpose of showing in temporary files or log
		//messages)
		return toString(this, null, indentation);
	}

	private static String toString(InlineStyle style, String base, String indent) {
		StringBuilder b = new StringBuilder();
		StringBuilder rel = new StringBuilder();
		if ("".equals(indent))
			indent = null;
		String newline = indent != null ? "\n" : " ";
		if (style.declarations != null) {
			b.append(Declaration.serializeDeclarationList(style.declarations, ";" + newline));
			if (indent != null && b.length() > 0)
				b.append(";");
		}
		if (style.nestedStyles != null)
			for (Map.Entry<String,InlineStyle> e : style.nestedStyles.entrySet()) {
				if (base != null && e.getKey().startsWith("&")) {
					if (rel.length() > 0)
						rel.append(newline);
					rel.append(toString(e.getValue(), base + e.getKey().substring(1), indent));
				} else {
					if (b.length() > 0) {
						if (indent == null && b.charAt(b.length() - 1) != '}')
							b.append(";");
						b.append(newline);
					}
					b.append(toString(e.getValue(), e.getKey(), indent));
				}
			}
		if (base != null && b.length() > 0) {
			if (indent != null) {
				String s = b.toString();
				s = indent + s.trim().replaceAll("\n", "\n" + indent);
				b.setLength(0);
				b.append(s);
			}
			b.insert(0, base + " {" + newline);
			b.append(newline + "}");
		}
		if (rel.length() > 0) {
			if (b.length() > 0) {
				if (indent == null && b.charAt(b.length() - 1) != '}')
					b.append(";");
				b.append(newline);
			}
			b.append(rel);
		}
		return b.toString();
	}

	public final InlineStyle relativize(InlineStyle base) {
		if (base.declarations != null && !(base.declarations instanceof SimpleInlineStyle))
			throw new IllegalArgumentException();
		return relativize((SimpleInlineStyle)base.declarations).build();
	}

	private Factory.Builder relativize(SimpleInlineStyle base) {
		if (declarations != null && !(declarations instanceof SimpleInlineStyle))
			throw new IllegalArgumentException();
		Factory.Builder relative = factory.builder(this);
		if (base != null)
			for (PropertyValue p : base) {
				if (p.getCSSProperty().inherited()) {
					PropertyValue pp = (PropertyValue)getDeclaration(p.getProperty());
					if (pp != null) {
						if (equal(p, pp))
							relative.remove(p.getProperty());
					} else {
						PropertyValue def = p.getDefault();
						if (def != null && !equalIgnoreSource(p, def))
							relative.add(def);
					}
				}
			}
		// omit properties that have the default value and are not inherited or don't exist in the parent style
		if (declarations != null)
			for (Declaration d : getDeclarationMap().values()) {
				PropertyValue p = (PropertyValue)d;
				PropertyValue def = p.getDefault();
				if ((!p.getCSSProperty().inherited() || base == null || base.getProperty(p.getProperty()) == null) && equal(p, def))
					relative.remove(p.getProperty());
			}
		// relativize nested styles
		InlineStyle main = null;
		for (String sel : getSelectors()) {
			if (sel.startsWith("@"))
				// skip at-rules
				continue;
			InlineStyle nested = getNestedStyle(sel);
			if (sel.equals("&::before") ||
			    sel.equals("&::after") ||
			    (sel.startsWith("&:") && !sel.startsWith("&::"))) {
				// pseudo-classes and ::before and ::after pseudo-elements inherit from main style
				if (relative.declarations != null && !relative.declarations.isEmpty()) {
					relative.remove(sel);
					if (main == null) main = relative.build();
					if (main.declarations != null && !(main.declarations instanceof SimpleInlineStyle))
						throw new IllegalStateException();
					relative.add(sel, nested.relativize((SimpleInlineStyle)main.declarations));
				}
			} else {
				relative.remove(sel);
				relative.add(sel, nested.relativize(base));
			}
		}
		return relative;
	}

	public InlineStyle inheritFrom(InlineStyle base) {
		SimpleInlineStyle baseDecls; {
			if (base == null || base.declarations == null)
				baseDecls = (SimpleInlineStyle)factory.builder(context).build().declarations;
			else if (!(base.declarations instanceof SimpleInlineStyle))
				throw new IllegalArgumentException();
			else
				baseDecls = (SimpleInlineStyle)base.declarations;
		}
		return inheritFrom(baseDecls);
	}

	private InlineStyle inheritFrom(SimpleInlineStyle base) {
		if (declarations != null && !(declarations instanceof SimpleInlineStyle))
			throw new IllegalStateException();
		SimpleInlineStyle decls = declarations != null
			? (SimpleInlineStyle)declarations
			: (SimpleInlineStyle)factory.builder(context).build().declarations;
		decls = decls.inheritFrom(base);
		SortedMap<String,InlineStyle> nested = null;
		if (nestedStyles != null)
			for (String sel : nestedStyles.keySet())
				if (!sel.startsWith("@")) {
					InlineStyle n = nestedStyles.get(sel);
					InlineStyle nn; {
						if (sel.equals("&::before") ||
						    sel.equals("&::after") ||
						    (sel.startsWith("&:") && !sel.startsWith("&::")))
							// pseudo-classes and ::before and ::after pseudo-elements inherit from main style
							nn = n.inheritFrom(decls);
						else
							nn = n.inheritFrom(base);
					}
					if (n != nn) {
						if (nested == null)
							nested = new TreeMap<>(nestedStyles);
						nested.put(sel, nn);
					}
				}
		if (declarations != null || !decls.isEmpty() || nested != null) {
			InlineStyle copy = clone();
			copy.declarations = decls.isEmpty() ? factory.builder(context).build().declarations : decls;
			copy.declarationMap = null;
			if (nested != null) {
				copy.nestedStyles = nested;
				copy.rules = null;
			}
			return copy;
		}
		return this;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other)
			return true;
		if (!(other instanceof InlineStyle))
			return false;
		InlineStyle that = (InlineStyle)other;
		if (declarations == null)
			return that.declarations == null;
		else if (that.declarations == null)
			return false;
		if (declarations instanceof SimpleInlineStyle) {
			if (!(that.declarations instanceof SimpleInlineStyle))
				return false;
		} else if (that.declarations instanceof SimpleInlineStyle)
			return false;
		return toString().equals(that.toString());
	}

	@Override
	public int hashCode() {
		return toString().hashCode();
	}

	private static boolean equal(PropertyValue a, PropertyValue b) {
		return equal(a, b, false);
	}

	private static boolean equalIgnoreSource(PropertyValue a, PropertyValue b) {
		return equal(a, b, true);
	}

	private static boolean equal(PropertyValue a, PropertyValue b, boolean ignoreSource) {
		if (a == null)
			return b == null;
		else if (b == null)
			return false;
		else {
			if (a.getCSSProperty() != b.getCSSProperty())
				return false;
			Term<?> va = a.getValue();
			Term<?> vb = b.getValue();
			if (!equal(va != null ? va.toString() : null,
			           vb != null ? vb.toString() : null))
				return false;
			if (!ignoreSource && !equal(a.getSource(), b.getSource()))
				return false;
		}
		return true;
	}

	private static boolean equal(SourceLocator a, SourceLocator b) {
		if (a != null && a.getURL() == null)
			a = null;
		if (b != null && b.getURL() == null)
			b = null;
		if (a == null)
			return b == null;
		else if (b == null)
			return false;
		else if (!equal(a.getURL(), b.getURL()))
			return false;
		else if (a.getLineNumber() != b.getLineNumber())
			return false;
		else if (a.getColumnNumber() != b.getColumnNumber())
			return false;
		else
			return true;
	}

	private static boolean equal(Object a, Object b) {
		if (a == null)
			return b == null;
		else if (b == null)
			return false;
		else
			return a.equals(b);
	}

	protected InlineStyle(Factory factory, Object underlyingObject) {
		this.factory = factory;
		this.underlyingObject = underlyingObject;
	}

	public static Factory factory() {
		return Factory.DEFAULT;
	}

	public static Factory factory(SupportedBrailleCSS css) {
		return new Factory(css) {};
	}

	public static Factory factory(SupportedBrailleCSS css, BrailleCSSParserFactory parserFactory) {
		return new Factory(css, parserFactory) {};
	}

	/**
	 * It is also allowed to specify {@code SupportedCSS} and {@code DeclarationTransformer}
	 * separately. In this case they must be both non-null.
	 *
	 * The idea is to be able to reuse the {@code InlineStyle} class for other CSS flavours than
	 * braille CSS. Note that the InlineStyle will still be based on a {@code
	 * BrailleCSSParserFactory}.
	 */
	public static Factory factory(SupportedCSS css,
	                              DeclarationTransformer transformer) {
		if (css == transformer && css instanceof SupportedBrailleCSS)
			return new Factory((SupportedBrailleCSS)css) {};
		else
			return new Factory(css, transformer) {};
	}

	public static Factory factory(SupportedCSS css,
	                              DeclarationTransformer transformer,
	                              BrailleCSSParserFactory parserFactory) {
		if (css == transformer && css instanceof SupportedBrailleCSS)
			return new Factory((SupportedBrailleCSS)css, parserFactory) {};
		else
			return new Factory(css, transformer, parserFactory) {};
	}

	public static abstract class Factory {

		private static final BrailleCSSParserFactory defaultParserFactory;
		private static final SelectorPart dummyElementSelectorPart;

		static {
			BrailleCSSRuleFactory defaultRuleFactory = new BrailleCSSRuleFactory();
			defaultParserFactory = new BrailleCSSParserFactory(defaultRuleFactory);
			dummyElementSelectorPart = defaultRuleFactory.createElementDOM(null, true);
		}

		public static final Factory DEFAULT = new Factory() {};

		private final SupportedBrailleCSS css;
		private final BrailleCSSParserFactory parserFactory;

		protected Factory() {
			this(null);
		}

		protected Factory(SupportedBrailleCSS css) {
			this(css, defaultParserFactory);
		}

		protected Factory(SupportedBrailleCSS css, BrailleCSSParserFactory parserFactory) {
			this.css = css;
			if (parserFactory == null)
				throw new IllegalArgumentException("parserFactory must not be null");
			this.parserFactory = parserFactory;
		}

		protected Factory(SupportedCSS css, DeclarationTransformer transformer) {
			this(css, transformer, defaultParserFactory);
		}

		protected Factory(SupportedCSS css,
		                  DeclarationTransformer transformer,
		                  BrailleCSSParserFactory parserFactory) {
			this(
				new SupportedBrailleCSS(css) {
					@Override
					public boolean parseDeclaration(Declaration d,
					                                Map<String,CSSProperty> properties,
					                                Map<String,Term<?>> values,
					                                MediaSpec medium) {
						return transformer.parseDeclaration(d, properties, values, medium);
					}
				},
				parserFactory);
		}

		/**
		 * @param context <code>null</code> means neither of { ELEMENT, PAGE, VOLUME, TEXT_TRANSFORM, COUNTER_STYLE, VENDOR_RULE }
		 */
		public final Builder builder(Context context) {
			return builder(context, null);
		}

		/**
		 * Create a non-parsing Builder.
		 */
		public final Builder builder() {
			return builder(null, null);
		}

		public final Builder builder(InlineStyle style) {
			return builder(style.context, style.underlyingObject).add(style);
		}

		public Builder builder(Context ctxt, Object underlyingObject) {
			return new Builder(this) {
				@Override
				public InlineStyle build() {
					Builder builder = this;
					return new InlineStyle(Factory.this, underlyingObject) {{
						this.context = ctxt;
						if (builder.declarations != null && Iterables.any(builder.declarations.values(),
						                                                  d -> d instanceof PropertyValue))
							this.declarations = new SimpleInlineStyle(builder.declarations.values(),
							                                          null,
							                                          css);
						else if (ctxt == Context.ELEMENT ||
						         ctxt == Context.PAGE    ||
						         ctxt == Context.VOLUME)
							this.declarations = new SimpleInlineStyle(
								builder.declarations != null ? builder.declarations.values() : null,
								null,
								css);
						else if (builder.declarations == null || builder.declarations.isEmpty())
							this.declarations = null;
						else
							this.declarations = ImmutableList.copyOf(builder.declarations.values());
						this.nestedStyles = (builder.nestedStyles != null && !builder.nestedStyles.isEmpty())
							? ImmutableSortedMap.copyOfSorted(buildNestedStyles())
							: null;
					}};
				}
			};
		}

		public static abstract class Builder {

			public abstract InlineStyle build();

			protected SortedMap<String,InlineStyle> buildNestedStyles() {
				if (nestedStyles == null)
					return null;
				SortedMap<String,InlineStyle> map = null;
				for (Map.Entry<String,Object> e : nestedStyles.entrySet()) {
					Object v = e.getValue();
					InlineStyle s = v instanceof Builder ? ((Builder)v).build() : (InlineStyle) v;
					if (!s.isEmpty()) {
						if (map == null)
							map = new TreeMap<String,InlineStyle>(sortSelectors);
						map.put(e.getKey(), s);
					}
				}
				return map;
			}

			private final Factory factory;
			protected Map<String,Declaration> declarations;
			protected Map<String,Object> nestedStyles; // values are instances of Builder or InlineStyle

			protected Builder(Factory factory) {
				this.factory = factory;
			}

			/**
			 * @param declaration assumed to not change
			 */
			public final Builder add(Declaration declaration) {
				if (declaration != null) {
					if (declarations == null) declarations = new TreeMap<>();
					declarations.put(declaration.getProperty(), declaration);
				}
				return this;
			}

			public final Builder add(String selector, Object nestedStyle) {
				if (!(nestedStyle instanceof InlineStyle || nestedStyle instanceof Builder))
					throw new IllegalArgumentException();
				if (this.nestedStyles == null) this.nestedStyles = new TreeMap<String,Object>();
				if (selector == null) {
					if (nestedStyle instanceof InlineStyle)
						add((InlineStyle)nestedStyle);
					else
						add((Builder)nestedStyle);
				} else if (this.nestedStyles.containsKey(selector)) {
					Object s = this.nestedStyles.get(selector);
					if (s instanceof Builder) {
						if (nestedStyle instanceof InlineStyle)
							((Builder)s).add((InlineStyle)nestedStyle);
						else
							((Builder)s).add((Builder)nestedStyle);
					} else {
						if (nestedStyle instanceof InlineStyle)
							this.nestedStyles.put(selector,
							                      factory.builder((InlineStyle)s).add((InlineStyle)nestedStyle));
						else
							this.nestedStyles.put(selector,
							                      factory.builder((InlineStyle)s).add((Builder)nestedStyle));
					}
				} else
					this.nestedStyles.put(selector, nestedStyle);
				return this;
			}

			public final Builder add(InlineStyle style) {
				if (style.declarations != null)
					for (Declaration d : style.declarations)
						add(d);
				if (style.nestedStyles != null)
					for (Map.Entry<String,InlineStyle> e : style.nestedStyles.entrySet())
						add(e.getKey(), e.getValue());
				return this;
			}

			private Builder add(Builder style) {
				if (style.declarations != null)
					for (Declaration d : style.declarations.values())
						add(d);
				if (style.nestedStyles != null)
					for (Map.Entry<String,Object> e : style.nestedStyles.entrySet()) {
						Object s = e.getValue();
						if (s instanceof Builder)
							add(e.getKey(), (Builder)s);
						else
							add(e.getKey(), (InlineStyle)s);
					}
				return this;
			}

			/**
			 * @param key property name or selector
			 */
			private Builder remove(String key) {
				if (this.declarations != null && this.declarations.remove(key) != null)
					;
				else if (this.nestedStyles != null)
					this.nestedStyles.remove(key);
				return this;
			}
		}

		public InlineStyle create(Context context, String style) {
			return create(context, parseToRules(context, style));
		}

		// separate function for testing
		Iterable<RuleBlock<?>> parseToRules(Context context, String style) {
			List<RuleBlock<?>> parsed = new ArrayList<RuleBlock<?>>();
			List<Declaration> mainDeclarations = new ArrayList<Declaration>();
			for (RuleBlock<?> block : parserFactory.parseInlineStyle(style, context, null)) {
				if (block == null) {}
				else if (block instanceof RuleSet) {
					RuleSet set = (RuleSet)block;
					List<CombinedSelector> selectors = set.getSelectors();
					if (selectors.size() != 1)
						throw new RuntimeException("coding error"); // because no commas in selector
					CombinedSelector combinedSelector = selectors.get(0);
					Selector selector = combinedSelector.get(0);
					if (selector.size() < 1)
						// because first part of selector is always the style attribute's parent element
						throw new RuntimeException("coding error");
					if (!dummyElementSelectorPart.equals(selector.get(0)))
						throw new RuntimeException("coding error"); // see BrailleCSSParserFactory.parseInlineStyle()
					if (selector.size() == 1 && combinedSelector.size() == 1) {
						mainDeclarations.addAll(set);
					} else {
						List<Selector> relativeSelector = new ArrayList<Selector>();
						selector.remove(0);
						if (selector.size() > 0) {
							relativeSelector.add(selector);
						}
						relativeSelector.addAll(combinedSelector.subList(1, combinedSelector.size()));
						parsed.add(new RuleRelativeBlock(relativeSelector, set));
					}
				} else {
					parsed.add(block);
				}
			}
			if (!mainDeclarations.isEmpty())
				parsed.add(0, new RuleMainBlock(mainDeclarations));
			return parsed;
		}

		/**
		 * @param declarations assumed to not change
		 */
		public InlineStyle create(SimpleInlineStyle declarations) {
			if (declarations == SimpleInlineStyle.EMPTY)
				return InlineStyle.EMPTY;
			else {
				Builder b = builder();
				for (PropertyValue d : declarations) b.add(d);
				return b.build();
			}
		}

		/**
		 * @param declaration assumed to not change
		 */
		public InlineStyle create(Declaration declaration) {
			return builder().add(declaration).build();
		}

		/**
		 * @param page assumed to not change
		 * @param parser {@link BrailleCssParser} for declarations inside page and margin area rules.
		 */
		private InlineStyle create(RulePage page) {
			return create(page, false);
		}

		private InlineStyle create(RuleRelativePage page) {
			return create(page.asRulePage(), true);
		}

		private InlineStyle create(RulePage page, boolean relative) {
			// assumed to be anonymous page
			Builder style = builder(Context.PAGE);
			for (Rule<?> r : page)
				if (r instanceof Declaration)
					style.add((Declaration)r);
				else if (r instanceof RuleMargin) {
					Builder margin = builder(Context.PAGE);
					for (Declaration d : (RuleMargin)r)
						margin.add(d);
					style.add("@" + ((RuleMargin)r).getMarginArea(), margin);
				} else
					throw new RuntimeException("coding error");
			String pseudo = page.getPseudo();
			Builder relativeRule = (pseudo == null)
				? style
				: builder(Context.PAGE).add("&:" + pseudo, style);
			if (relative)
				return relativeRule.build();
			else
				return builder().add("@page", relativeRule).build();
		}

		/**
		 * @param volumeArea assumed to not change
		 */
		private InlineStyle create(RuleVolumeArea volumeArea) {
			Builder style = builder(Context.VOLUME);
			for (Rule<?> r : volumeArea)
				if (r instanceof Declaration)
					style.add((Declaration)r);
				else if (r instanceof RulePage)
					style.add(create((RulePage)r));
				else
					throw new RuntimeException("coding error");
			return builder().add("@" + volumeArea.getVolumeArea().value, style).build();
		}

		/**
		 * @param volume assumed to not change
		 */
		private InlineStyle create(RuleVolume volume) {
			return create(volume, false);
		}

		private InlineStyle create(RuleRelativeVolume volume) {
			return create(volume.asRuleVolume(), true);
		}

		private InlineStyle create(RuleVolume volume, boolean relative) {
			Builder style = builder(Context.VOLUME);
			for (Rule<?> r : volume)
				if (r instanceof Declaration)
					style.add((Declaration)r);
				else if (r instanceof RuleVolumeArea)
					style.add(create((RuleVolumeArea)r));
				else
					throw new RuntimeException("coding error");
			String pseudo = volume.getPseudo();
			Builder relativeRule = (pseudo == null)
				? style
				: builder(Context.VOLUME).add("&:" + pseudo, style);
			if (relative)
				return relativeRule.build();
			else
				return builder().add("@volume", relativeRule).build();
		}

		private InlineStyle create(CounterStyleImpl counterStyle, String name, boolean relative) {
			// these first three lines will not be needed anymore when CounterStyle is itself a InlineStyle
			Builder style = builder(Context.COUNTER_STYLE, counterStyle);
			for (Declaration d : counterStyle.rule)
				style.add(d);
			Builder relativeRule = builder(Context.COUNTER_STYLE).add("& " + name, style);
			if (relative)
				return relativeRule.build();
			else
				return builder().add("@counter-style", relativeRule).build();
		}

		/**
		 * @param hyphenationResource assumed to not change
		 */
		private InlineStyle create(RuleHyphenationResource hyphenationResource) {
			return create(hyphenationResource, false);
		}

		private InlineStyle create(RuleRelativeHyphenationResource hyphenationResource) {
			return create(hyphenationResource.asRuleHyphenationResource(), true);
		}

		private InlineStyle create(RuleHyphenationResource hyphenationResource, boolean relative) {
			Builder style = builder(Context.HYPHENATION_RESOURCE, hyphenationResource);
			for (Declaration d : hyphenationResource)
				style.add(d);
			Builder relativeRule = builder(Context.HYPHENATION_RESOURCE)
				.add("&:lang(" + LanguageRange.serializeLanguageRangeList(hyphenationResource.getLanguageRanges()) + ")",
				     style);
			if (relative)
				return relativeRule.build();
			else
				return builder().add("@hyphenation-resource", relativeRule).build();
		}

		/**
		 * @param rule assumed to not change
		 */
		private InlineStyle create(VendorAtRule<? extends Rule<?>> rule) {
			Builder style = builder();
			for (Rule<?> r : rule)
				if (r instanceof Declaration)
					style.add((Declaration)r);
				else if (r instanceof VendorAtRule)
					style.add("@" + ((VendorAtRule)r).getName(), create((VendorAtRule<? extends Rule<?>>)r));
				else
					throw new RuntimeException("coding error");
			return style.build();
		}

		/**
		 * @param inlineStyle assumed to not change
		 */
		private InlineStyle create(Context context, Iterable<RuleBlock<?>> inlineStyle) {
			Builder style = builder(context);
			List<RuleCounterStyle> counterStyleRules = null;
			for (RuleBlock<?> rule : inlineStyle) {
				if (rule instanceof RuleMainBlock)
					// Note that the declarations have not been transformed by SupportedBrailleCSS yet.
					// This will be done when build() is called.
					for (Declaration d : (RuleMainBlock)rule)
						style.add(d);
				else if (rule instanceof RuleRelativeBlock) {
					String[] selector = serializeSelector(((RuleRelativeBlock)rule).getSelector());
					if (context == Context.COUNTER_STYLE && selector.length == 1 && selector[0].startsWith("& ")) {
						String name = selector[0].substring(2);
						RuleCounterStyle counterStyle = new RuleCounterStyle(name); {
							for (Rule<?> r : (RuleRelativeBlock)rule)
								if (!(r instanceof Declaration))
									throw new RuntimeException(); // @page can not occur inside @counter-style
							counterStyle.replaceAll((RuleBlock<Declaration>)rule); }
						if (counterStyleRules == null)
							counterStyleRules = new ArrayList<>();
						counterStyleRules.add(counterStyle);
					} else {
						Builder decls = builder(context); {
							for (Rule<?> r : (RuleRelativeBlock)rule)
								if (r instanceof Declaration)
									decls.add((Declaration)r);
								else if (r instanceof RulePage)
									decls.add(create((RulePage)r));
								else
									throw new RuntimeException("coding error");
						}
						if (selector.length > 0) {
							for (int i = selector.length - 1; i > 0; i--)
								decls = builder(context).add(selector[i], decls);
							style.add(selector[0], decls);
						}
					}
				} else if (rule instanceof RulePage)
					style.add(create((RulePage)rule));
				else if (rule instanceof RuleVolume)
					style.add(create((RuleVolume)rule));
				else if (rule instanceof RuleTextTransform) {
					String name = ((RuleTextTransform)rule).getName();
					Builder textTransform = builder(Context.TEXT_TRANSFORM);
					for (Declaration d : (RuleTextTransform)rule)
						textTransform.add(d);
					if (name == null)
						style.add("@text-transform", textTransform);
					else
						style.add("@text-transform", builder(Context.TEXT_TRANSFORM).add("& " + name, textTransform)); }
				else if (rule instanceof RuleHyphenationResource)
					style.add(create((RuleHyphenationResource)rule));
				else if (rule instanceof RuleCounterStyle) {
					if (counterStyleRules == null)
						counterStyleRules = new ArrayList<>();
					counterStyleRules.add((RuleCounterStyle)rule); }
				else if (rule instanceof RuleMargin) {
					Builder margin = builder(Context.PAGE);
					for (Declaration d : (RuleMargin) rule)
						margin.add(d);
					style.add("@" + ((RuleMargin)rule).getMarginArea(), margin);
				} else if (rule instanceof RuleVolumeArea)
					style.add(create((RuleVolumeArea)rule));
				else if (rule instanceof RuleRelativePage)
					style.add(create((RuleRelativePage)rule));
				else if (rule instanceof RuleRelativeVolume)
					style.add(create((RuleRelativeVolume)rule));
				else if (rule instanceof RuleRelativeHyphenationResource)
					style.add(create((RuleRelativeHyphenationResource)rule));
				else if (rule instanceof VendorAtRule)
					style.add("@" + ((VendorAtRule)rule).getName(), create( (VendorAtRule<? extends Rule<?>>)rule));
				else
					throw new RuntimeException("coding error");
			}
			if (counterStyleRules != null)
				for (Map.Entry<String,CounterStyleImpl> e
					     : CounterStyleImpl.parseCounterStyleRules(counterStyleRules).entrySet())
					style.add(create(e.getValue(), e.getKey(), context == Context.COUNTER_STYLE));
			return style.build();
		}

		/**
		 * Create a {@link InlineStyle} from a set of style components associated with an element.
		 *
		 * @param mainStyle The main style, as a declaration list (everything except pseudo-elements and
		 *                  at-rules), or {@code null}.
		 * @param pseudoStyles The pseudo-elements, as a map from pseudo-element selector to declaration
		 *                     list, or {@code null}.
		 * @param pageStyles The list of {@code @page} at-rules, as a map from page type selector (or
		 *                   the string {@code "auto"}) to {@link PageStyle}. See also {@link
		 *                   PageStyle#parsePageRules}. {@code page} properties within {@code
		 *                   mainStyle}, {@code pseudoStyles} and {@code otherRules} will be replaced
		 *                   with (anonymous) {@code @page} rules. When {@code null}, no properties will
		 *                   be replaced.
		 * @param fallbackPageStyle (Anonymous) page style to include if {@code mainStyle} does not have
		 *                          a {@code page} property.
		 * @param otherAtRules Any other at-rules, or {@code null}.
		 */
		public InlineStyle create(SimpleInlineStyle mainStyle,
		                          Map<PseudoElement,SimpleInlineStyle> pseudoStyles,
		                          Map<String, PageStyle> pageStyles,
		                          PageStyle fallbackPageStyle,
		                          Iterable<RuleBlock<?>> otherAtRules) {
			Builder style = builder(Context.ELEMENT);
			if (mainStyle != null) {
				PageStyle page = null;
				for (PropertyValue d : mainStyle)
					if (pageStyles != null && "page".equals(d.getProperty()))
						page = pageStyles.get(Term.serializeTermList(d));
					else
						style.add(d);
				if (page == null)
					page = fallbackPageStyle;
				if (page != null)
					for (RulePage r : page.getUnderlyingRules().values())
						style.add(create(r));
			}
			if (pseudoStyles != null)
				for (PseudoElement pseudo : pseudoStyles.keySet()) {
					SimpleInlineStyle pseudoStyle = pseudoStyles.get(pseudo);
					if (pseudoStyle != null) {
						Builder s = builder(Context.ELEMENT);
						PageStyle page = null;
						for (PropertyValue d : pseudoStyle)
							if (pageStyles != null && "page".equals(d.getProperty()))
								page = pageStyles.get(Term.serializeTermList(d));
							else
								s.add(d);
						if (page != null)
							for (RulePage r : page.getUnderlyingRules().values())
								s.add(create(r));
						List<InlineStyle.CombinatorSelectorPart> selector = new ArrayList<>();
						InlineStyle.flattenSelector(selector, null, pseudo);
						for (int i = selector.size() - 1; i > 0; i--)
							s = builder(Context.ELEMENT).add("&" + selector.get(i), s);
						style.add("&" + selector.get(0), s);
					}
				}
			if (otherAtRules != null) {
				VolumeStyle volumeStyle
					= VolumeStyle.parseVolumeRules(Iterables.filter(otherAtRules, RuleVolume.class));
				Iterable<RuleTextTransform> textTransformRules
					= Iterables.filter(otherAtRules, RuleTextTransform.class);
				Iterable<RuleHyphenationResource> hyphenationResourceRules
					= Iterables.filter(otherAtRules, RuleHyphenationResource.class);
				Iterable<RuleCounterStyle> counterStyleRules
					= Iterables.filter(otherAtRules, RuleCounterStyle.class);
				Iterable<VendorAtRule<? extends Rule<?>>> vendorAtRules
					= (Iterable<VendorAtRule<? extends Rule<?>>>)(Iterable)Iterables.filter(otherAtRules, VendorAtRule.class);
				if (volumeStyle != null)
					for (Map.Entry<String,RuleVolume> e : volumeStyle.getUnderlyingRules().entrySet()) {
						RuleVolume r = e.getValue();
						String pseudo = e.getKey();
						Builder s = builder(Context.VOLUME);
						for (Rule<?> rr : r)
							if (rr instanceof Declaration)
								s.add((Declaration)rr);
							else if (rr instanceof RuleVolumeArea) {
								Builder ss = builder(Context.VOLUME);
								PageStyle page = null;
								for (Rule<?> rrr : (RuleVolumeArea)rr)
									if (rrr instanceof Declaration) {
										if (pageStyles != null && "page".equals(((Declaration)rrr).getProperty()))
											page = pageStyles.get(Term.serializeTermList((Declaration)rrr));
										else
											ss.add((Declaration)rrr);
									} else if (rrr instanceof RulePage)
										ss.add(create((RulePage)rrr));
									else
										throw new RuntimeException("coding error");
								if (page != null)
									for (RulePage rrr : page.getUnderlyingRules().values())
										ss.add(create(rrr));
								s.add(builder().add("@" + ((RuleVolumeArea) rr).getVolumeArea().value, ss).build());
							} else
								throw new RuntimeException("coding error");
						style.add(
							"@volume",
							(pseudo == null || "".equals(pseudo))
								? s
								: builder(Context.VOLUME).add("&:" + pseudo, s));
					}
				for (RuleTextTransform r : textTransformRules) {
					String name = r.getName();
					Builder s = builder(Context.TEXT_TRANSFORM);
					for (Declaration d : r) {
						if (d.size() == 1 && d.get(0) instanceof TermURI) {
							TermURI term = (TermURI)d.get(0);
							URI uri = URI.create(term.getValue());
							if (!uri.isAbsolute() && !uri.getSchemeSpecificPart().startsWith("/")) {
								// relative resource: make absolute and convert to "volatile-file" URI to bypass
								// caching in AbstractTransformProvider
								if (term.getBase() != null)
									try {
										uri = resolveURI(term.getBase().toURI(), uri);
									} catch (URISyntaxException e) {
										throw new RuntimeException(e);
									}
								try {
									new File(uri);
									try {
										uri = new URI("volatile-file", uri.getSchemeSpecificPart(), uri.getFragment());
									} catch (URISyntaxException e) {
										throw new IllegalStateException(e); // should not happen
									}
								} catch (IllegalArgumentException e) {
									// not a file URI
								}
								d = createDeclaration(d.getProperty(), createTermURI(uri));
							}
						}
						s.add(d);
					}
					if (name == null)
						style.add("@text-transform", s);
					else
						style.add("@text-transform", builder(Context.TEXT_TRANSFORM).add("& " + name, s));
				}
				for (RuleHyphenationResource r : hyphenationResourceRules) {
					Builder s = builder(Context.HYPHENATION_RESOURCE, r);
					for (Declaration d : r) {
						if (d.size() == 1 && d.get(0) instanceof TermURI) {
							TermURI term = (TermURI)d.get(0);
							URI uri = URI.create(term.getValue());
							if (!uri.isAbsolute() && !uri.getSchemeSpecificPart().startsWith("/")) {
								// relative resource: make absolute and convert to "volatile-file" URI to bypass
								// caching in AbstractTransformProvider
								if (term.getBase() != null)
									try {
										uri = resolveURI(term.getBase().toURI(), uri);
									} catch (URISyntaxException e) {
										throw new RuntimeException(e);
									}
								try {
									new File(uri);
									try {
										uri = new URI("volatile-file", uri.getSchemeSpecificPart(), uri.getFragment());
									} catch (URISyntaxException e) {
										throw new IllegalStateException(e); // should not happen
									}
								} catch (IllegalArgumentException e) {
									// not a file URI
								}
								try {
									d = createDeclaration(d.getProperty(), createTermURI(uri));
								} catch (RuntimeException e) {
									e.printStackTrace();
									throw e;
								}
							}
						}
						s.add(d);
					}
					String lang = LanguageRange.serializeLanguageRangeList(r.getLanguageRanges());
					style.add(
						"@hyphenation-resource",
						builder(Context.HYPHENATION_RESOURCE).add("&:lang(" + lang + ")", s));
				}
				for (RuleCounterStyle r : counterStyleRules) {
					Builder s = builder(Context.COUNTER_STYLE);
					for (Declaration d : r)
						s.add(d);
					style.add("@counter-style", builder(Context.COUNTER_STYLE).add("& " + r.getName(), s));
				}
				for (VendorAtRule<? extends Rule<?>> r : vendorAtRules)
					style.add("@" + r.getName(), create(r));
			}
			return style.build();
		}

		// note that this InlineStyle will never be cached because the context is unknown
		public InlineStyle create(String selector, InlineStyle style) {
			return builder().add(selector, style).build();
		}
	}

	private static Declaration createDeclaration(String prop, Term<?> val) {
		return new DeclarationImpl() {{
			this.property = prop;
			this.list = ImmutableList.of(val);
		}};
	}

	private static TermURI createTermURI(URI uri) {
		return new TermURIImpl() {{
			this.value = uri.toString();
		}};
	}

	/**
	 * @param base An encoded absolute or relative URL
	 * @param url An encoded absolute or relative URL
	 * @return An encoded absolute or relative URL
	 */
	private static URI resolveURI(URI base, URI url) {
		if (base.toString().startsWith("jar:") && !url.isAbsolute())
			return URI.create("jar:" + URI.create(base.toASCIIString().substring(4)).resolve(url).toASCIIString());
		else
			return base.resolve(url);
	}

	private static final Comparator<String> sortSelectors = new Comparator<String>() {
			public int compare(String selector1, String selector2) {
				if (selector1.startsWith("&") && !selector2.startsWith("&"))
					return 1;
				else if (!selector1.startsWith("&") && selector2.startsWith("&"))
					return -1;
				else
					return selector1.compareTo(selector2);
			}
		};

	/* Split the selector parts and serialize */
	private static String[] serializeSelector(List<Selector> combinedSelector) {
		List<String> selector = new ArrayList<>();
		for (CombinatorSelectorPart part : flattenSelector(combinedSelector))
			selector.add("&" + part);
		return selector.toArray(new String[selector.size()]);
	}

	/* Convert a combined selector, which may contain pseudo element parts with other pseudo
	 * elements stacked onto them, into a flat list of selector parts and combinators */
	private static List<CombinatorSelectorPart> flattenSelector(List<Selector> combinedSelector) {
		List<CombinatorSelectorPart> selector = new ArrayList<>();
		for (Selector s : combinedSelector)
			flattenSelector(selector, s);
		return selector;
	}

	private static void flattenSelector(List<CombinatorSelectorPart> collect, Selector selector) {
		Combinator combinator = selector.getCombinator();
		for (SelectorPart part : selector) {
			flattenSelector(collect, combinator, part);
			combinator = null;
		}
	}

	private static void flattenSelector(List<CombinatorSelectorPart> collect, Combinator combinator, SelectorPart part) {
		collect.add(new CombinatorSelectorPart(combinator, part));
		if (part instanceof PseudoElementImpl) {
			PseudoElementImpl pe = (PseudoElementImpl)part;
			if (!pe.getCombinedSelectors().isEmpty())
				for (Selector s: pe.getCombinedSelectors())
					flattenSelector(collect, s);
			else {
				if (!pe.getPseudoClasses().isEmpty())
					for (PseudoClass pc : pe.getPseudoClasses())
						collect.add(new CombinatorSelectorPart(null, pc));
				if (pe.hasStackedPseudoElement())
					flattenSelector(collect, null, pe.getStackedPseudoElement());
			}
		}
	}

	private static class CombinatorSelectorPart {
		final Combinator combinator;
		final SelectorPart selector;
		CombinatorSelectorPart(Combinator combinator, SelectorPart selector) {
			this.combinator = combinator;
			this.selector = selector;
		}
		@Override
		public String toString() {
			StringBuilder b = new StringBuilder();
			if (combinator != null)
				b.append(combinator.value());
			if (selector instanceof PseudoElementImpl) {
				PseudoElementImpl pe = (PseudoElementImpl)selector;
				b.append(":");
				if (!pe.isSpecifiedAsClass())
					b.append(":");
				b.append(pe.getName());
				String[] args = pe.getArguments();
				if (args.length > 0) {
					b.append("(");
					for (int i = 0; i < args.length; i++) {
						if (i > 0) b.append(", ");
						b.append(args[i]);
					}
					b.append(")");
				}
			} else
				b.append(selector);
			return b.toString();
		}
	}
}
