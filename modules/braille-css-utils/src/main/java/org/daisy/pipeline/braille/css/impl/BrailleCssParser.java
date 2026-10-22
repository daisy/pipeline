package org.daisy.pipeline.braille.css.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Iterables;

import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.csskit.OutputUtil;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.NodeData;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.domassign.SingleMapNodeData;

import org.daisy.braille.css.BrailleCSSExtension;
import org.daisy.braille.css.BrailleCSSParserFactory;
import org.daisy.braille.css.BrailleCSSParserFactory.Context;
import org.daisy.braille.css.BrailleCSSRuleFactory;
import org.daisy.braille.css.InlineStyle;
import org.daisy.braille.css.PropertyValue;
import org.daisy.braille.css.SimpleInlineStyle;
import org.daisy.braille.css.SupportedBrailleCSS;
import org.daisy.braille.css.UnmodifiableTerm;
import org.daisy.common.spi.ServiceLoader;
import org.daisy.pipeline.braille.css.TextStyleParser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.w3c.dom.Element;

public abstract class BrailleCssParser extends InlineStyle.Factory implements TextStyleParser {

	private static final Logger logger = LoggerFactory.getLogger(BrailleCssParser.class);

	private static BrailleCssParser INSTANCE_WITH_EXTENSIONS = null;

	BrailleCssParser(BrailleCSSParserFactory parserFactory) {
		super(null, parserFactory);
	}

	public static BrailleCssParser getInstance() {
		if (INSTANCE_WITH_EXTENSIONS == null) {
			List<BrailleCSSExtension> extensions = new ArrayList<>();
			try {
				Iterator<BrailleCSSExtension> i = SPIHelper.getCSSExtensions();
					while (i.hasNext()) {
						try {
							BrailleCSSExtension extension = i.next();
							extensions.add(extension);
							logger.debug("Binding BrailleCSSExtension: {}", extension);
						} catch (Throwable e) {
							logger.error("Error while binding BrailleCSSExtension", e);
						}
					}
			} catch (Throwable e) {
				logger.error("Error while binding BrailleCSSExtension services", e);
			}
			boolean allowUnknownVendorExtensions = false;
			BrailleCSSParserFactory parserFactory = new BrailleCSSParserFactory(
				new BrailleCSSRuleFactory(extensions, allowUnknownVendorExtensions));
			Map<Context,SupportedBrailleCSS> supportedBrailleCSS = new HashMap<>();
			INSTANCE_WITH_EXTENSIONS = new BrailleCssParser(parserFactory) {{
				for (Context context : new Context[]{Context.ELEMENT, Context.PAGE, Context.VOLUME})
					supportedBrailleCSS.put(
						context,
						new DeepDeclarationTransformer(
							context, true, false, extensions, allowUnknownVendorExtensions));
			}
					@Override
					public Optional<SupportedBrailleCSS> getSupportedBrailleCSS(Context context) {
						return Optional.ofNullable(supportedBrailleCSS.get(context));
					}
				};
		}
		return INSTANCE_WITH_EXTENSIONS;
	}

	public abstract Optional<SupportedBrailleCSS> getSupportedBrailleCSS(Context context);

	private SupportedBrailleCSS supportedBrailleCSS = null;

	public final boolean isSupportedCSSProperty(String propertyName) {
		if (supportedBrailleCSS == null) {
			Optional<SupportedBrailleCSS> o = getSupportedBrailleCSS(Context.ELEMENT);
			if (!o.isPresent())
				throw new IllegalStateException();
			supportedBrailleCSS = o.get();
		}
		return supportedBrailleCSS.isSupportedCSSProperty(propertyName);
	}

	@Override
	public SelfCachingInlineStyleBuilder builder(Context context, Object underlyingObject) {
		return new SelfCachingInlineStyleBuilder(context, underlyingObject);
	}

	private class SelfCachingInlineStyleBuilder extends Builder {

		private final Context context;
		private final Object underlyingObject;

		private SelfCachingInlineStyleBuilder(Context context, Object underlyingObject) {
			super(BrailleCssParser.this);
			this.context = context;
			this.underlyingObject = underlyingObject;
		}

		@Override
		public SelfCachingInlineStyle build() {
			SortedMap<String,InlineStyle> nested = nestedStyles != null && !nestedStyles.isEmpty()
				? ImmutableSortedMap.copyOfSorted(buildNestedStyles())
				: null;
			if ((context != null && getSupportedBrailleCSS(context).isPresent())
			    || (declarations != null && Iterables.any(declarations.values(),
			                                              d -> d instanceof PropertyValue))) {
				ParsedDeclarations decls = new ParsedDeclarations(
					BrailleCssParser.this,
					context,
					declarations != null ? declarations.values() : null);
				return new SelfCachingInlineStyle(decls.context,
				                                  underlyingObject,
				                                  decls,
				                                  nested);
			} else
				return new SelfCachingInlineStyle(context,
				                                  underlyingObject,
				                                  (declarations == null || declarations.isEmpty())
				                                      ? null
				                                      : ImmutableList.copyOf(declarations.values()),
				                                  nested);
		}
	}

	private class SelfCachingInlineStyle extends InlineStyle {

		private String serialized = null;

		private SelfCachingInlineStyle(Context context,
		                               Object underlyingObject,
		                               Iterable<? extends Declaration> declarations,
		                               SortedMap<String,InlineStyle> nestedStyles) {
			super(BrailleCssParser.this, underlyingObject);
			this.context = context;
			this.declarations = declarations;
			this.nestedStyles = nestedStyles;

		}

		@Override
		public String toString() {
			if (serialized == null) {
				serialized = super.toString();
				// cache
				BrailleCssParser.this.cache.put(context, serialized, this);
			} else {
				// access cache to keep entry longer in it
				BrailleCssParser.this.cache.get(context, serialized);
			}
			return serialized;
		}

		@Override
		public String toString(InlineStyle relativeTo) {
			String s = super.toString(relativeTo);
			if (relativeTo != null)
				// cache
				BrailleCssParser.this.cache.put(context,
				                                s,
				                                relativeTo,
				                                true,
				                                this);
			return s;
		}

		@Override
		public InlineStyle clone() {
			SelfCachingInlineStyle clone = (SelfCachingInlineStyle)super.clone();
			clone.serialized = null;
			return clone;
		}

		@Override
		public boolean equals(Object other) {
			if (this == other)
				return true;
			if (!(other instanceof SelfCachingInlineStyle))
				return false;
			SelfCachingInlineStyle that = (SelfCachingInlineStyle)other;
			if (this.declarations == null)
				return that.declarations == null;
			else if (that.declarations == null)
				return false;
			if (this.declarations instanceof ParsedDeclarations) {
				if (!(that.declarations instanceof ParsedDeclarations))
					return false;
				if (((ParsedDeclarations)that.declarations).parser
				    != ((ParsedDeclarations)this.declarations).parser)
					return false;
				if (((ParsedDeclarations)that.declarations).context
				    != ((ParsedDeclarations)this.declarations).context)
					return false;
			} else if (that.declarations instanceof ParsedDeclarations)
				return false;
			// using toString() for efficiency, because toString() is memoized
			return this.toString().equals(that.toString());
		}
	}

	@Override
	public InlineStyle create(SimpleInlineStyle declarations) {
		if (!(declarations instanceof ParsedDeclarations))
			declarations = new ParsedDeclarations(null, null, declarations);
		BrailleCssParser parser = ((ParsedDeclarations)declarations).parser;
		if (parser == null) parser = this;
		return parser.new SelfCachingInlineStyle(((ParsedDeclarations)declarations).context,
		                                         null,
		                                         ((ParsedDeclarations)declarations).lock(),
		                                         null);
	}

	@Override
	public InlineStyle create(Declaration declaration) {
		ParsedDeclarations declarations = new ParsedDeclarations(null, null, Collections.singleton(declaration));
		BrailleCssParser parser = ((ParsedDeclarations)declarations).parser;
		if (parser == null) parser = this;
		return parser.new SelfCachingInlineStyle(((ParsedDeclarations)declarations).context,
		                                         null,
		                                         ((ParsedDeclarations)declarations).lock(),
		                                         null);
	}

	/**
	 * The returned object is immutable.
	 */
	public InlineStyle parseInlineStyle(String style, Context context) {
		if (context == null)
			throw new IllegalArgumentException();
		InlineStyle s = cache.get(context, style);
		if (s == null) {
			// try if a declaration was cached
			if (context == Context.ELEMENT) {
				Declaration d = declCache.get(style);
				if (d != null)
					s = create(d);
			}
			if (s == null)
				s = create(context, style);
			cache.put(context, style, s);
		}
		return s;
	}

	/**
	 * Concretizes "inherit" even if the parent style is null or empty.
	 *
	 * The returned object is immutable.
	 */
	public InlineStyle parseInlineStyle(String style, Context context, InlineStyle parent) {
		if (context != Context.ELEMENT)
			throw new IllegalArgumentException();
		InlineStyle s = cache.get(context, style, parent, true);
		if (s == null) {
			s = parseInlineStyle(style, context);
			s = s.inheritFrom(parent);
			cache.put(context, style, parent, true, s);
		}
		return s;
	}

	/**
	 * Style assumed to be specified in the context of a (pseudo-)element.
	 *
	 * @param context element for evaluating attr() and content() values against.
	 * @param mutable Whether the caller wishes to mutate the returned declaration.
	 */
	public Optional<Declaration> parseDeclaration(String property, String value, Element context) {
		String style = String.format("%s: %s", property, value);
		Declaration declaration = declCache.get(style);
		if (declaration == null) {
			declaration = parseInlineStyle(style, Context.ELEMENT).getDeclaration(property);
			if (declaration == null)
				return Optional.empty();
			declCache.put(style, declaration);
		}
		if (context != null) {
			Declaration evaluated = InlineStyle.evaluateDeclaration(declaration, context);
			if (evaluated != declaration)
				return Optional.of(evaluated);
		}
		return Optional.of(declaration);
	}

	/**
	 * @param style assumed to be specified in the context of a (pseudo-)element
	 * @param context element for evaluating attr() and content() values against.
	 * @param mutable Whether the caller wishes to mutate the returned style object.
	 */
	public SimpleInlineStyle parseSimpleInlineStyle(String style, Element context, boolean mutable) {
		InlineStyle s = parseInlineStyle(style, Context.ELEMENT);
		// evaluate attr() and content() values in content and string-set properties
		if (context != null)
			s = s.evaluate(context);
		try {
			return s.asSimpleInlineStyle(mutable);
		} catch (UnsupportedOperationException e) {
			throw new IllegalArgumentException(e);
		}
	}

	/**
	 * Concretizes "inherit" even if the parent style is null or empty.
	 */
	public SimpleInlineStyle parseSimpleInlineStyle(String style,
	                                                Element context,
	                                                SimpleInlineStyle parent,
	                                                boolean mutable) {
		InlineStyle s = parseInlineStyle(style, Context.ELEMENT, parent != null ? create(parent) : null);
		// evaluate attr() and content() values in content and string-set properties
		if (context != null)
			s = s.evaluate(context);
		try {
			return s.asSimpleInlineStyle(mutable);
		} catch (UnsupportedOperationException e) {
			throw new IllegalArgumentException(e);
		}
	}

	@Override // TextStyleParser
	public SimpleInlineStyle parse(String style) {
		if (style == null) style = "";
		// clone because we make SimpleInlineStyle available and SimpleInlineStyle is mutable (and we want it to be)
		return parseSimpleInlineStyle(style, null, true);
	}

	@Override // TextStyleParser
	public SimpleInlineStyle parse(String style, SimpleInlineStyle parent) {
		if (style == null) style = "";
		// clone because we make SimpleInlineStyle available and SimpleInlineStyle is mutable (and we want it to be)
		return parseSimpleInlineStyle(style, null, parent, true);
	}

	/* =================================================================== */
	/* The fields and classes below are used only from InlineStyle but     */
	/* we keep it in this class because it is all related with parsing.    */
	/* =================================================================== */

	/**
	 * {@link SimpleInlineStyle} that is part of a {@link InlineStyle} and created
	 * by {@link BrailleCssParser}.
	 *
	 * The purpose of having this class instead of {@link SimpleInlineStyle} is:
	 *
	 * 1. to easier recognize styles that were created by {@link BrailleCssParser}.
	 *
	 * 2. to control by whom and when styles can be mutated. Objects are mutable, but should be regarded as
	 *    being immutable outside this class, unless the {@code locked} field was set to {@code false}.
	 *
	 * 3. to make {@link SimpleInlineStyle#inheritFrom} return something that can be cached
	 */
	private static class ParsedDeclarations extends SimpleInlineStyle {

		private BrailleCssParser parser;
		private Context context;

		/**
		 * @param parser {@link BrailleCssParser} to be used to process declarations that are not {@link
		 *               SelfCachingDeclaration} instances. If non-{@code null}, assert that declarations that are
		 *               {@link SelfCachingDeclaration} were created using the given {@link BrailleCssParser}. If
		 *               {@code null}, assert that all {@link SelfCachingDeclaration} declarations were created with
		 *               the same {@link BrailleCssParser}.
		 */
		private ParsedDeclarations(BrailleCssParser parser, Context context, Iterable<? extends Declaration> declarations) {
			super(declarations, null, parser != null && context != null ? parser.getSupportedBrailleCSS(context).get() : null);
			this.parser = parser;
			this.context = context;
			checkParserAndContext();
		}

		/**
		 * Check that all declarations were parsed with the same parser and context,
		 * and attach parser and context to the Quadruple.
		 */
		private void checkParserAndContext() {
			for (Map.Entry<String,SingleMapNodeData.Quadruple> e : map.entrySet()) {
				try {
					SelfCachingDeclaration.Quadruple q
						= new SelfCachingDeclaration(parser, context, super.get(e.getKey())).getUnderlyingQuadruple();
					if (parser == null)
						parser = q.parser();
					if (context == null)
						context = q.context();
					e.setValue(q);
				} catch (IllegalArgumentException _e) {
				}
			}
		}

		// This is a bit of a lazy implementation of the object's immutability, because it is never
		// actually enforced that the object is not mutated when it is "locked". It is difficult to
		// actually enforce it because a SimpleInlineStyle can be mutated in various ways:
		// declarations can be removed or values can be mutated. This approach is however safe
		// enough, because whenever the object is exposed to the outside (namely through the
		// TextStyleParser/CSSStyledText API), a copy is made. When exposed through the XPath API, no
		// copying is needed because the XPath API doesn't allow for mutation.

		// object should always be cloned before it is unlocked
		private boolean locked = true;

		private ParsedDeclarations lock() {
			locked = true;
			return this;
		}

		// override only methods of SimpleInlineStyle that creates new instances of PropertyValue
		@Override
		public PropertyValue get(String property) {
			PropertyValue d = super.get(property);
			if (d != null && !(d instanceof SelfCachingDeclaration))
				try {
					d = new SelfCachingDeclaration(parser, context, d);
				} catch (IllegalArgumentException _e) {
					// do not create SelfCachingDeclaration
				}
			return d;
		}

		@Override
		public PropertyValue getOrDefault(String property) {
			PropertyValue d = super.getOrDefault(property);
			if (d != null && !(d instanceof SelfCachingDeclaration))
				try {
					d = new SelfCachingDeclaration(parser, context, d);
				} catch (IllegalArgumentException _e) {
					// do not create SelfCachingDeclaration
				}
			return d;
		}

		@Override
		public ParsedDeclarations inheritFrom(NodeData parent) {
			if (!(parent instanceof ParsedDeclarations))
				throw new IllegalArgumentException();
			ParsedDeclarations r = (ParsedDeclarations)super.inheritFrom(parent);
			BrailleCssParser p = ((ParsedDeclarations)parent).parser;
			if (r.parser == null)
				r.parser = p;
			else if (p != null && r.parser != p)
				throw new IllegalArgumentException();
			Context c = ((ParsedDeclarations)parent).context;
			if (r.context == null)
				r.context = c;
			else if (c != null && r.context != c)
				throw new IllegalArgumentException();
			r.checkParserAndContext();
			if (!r.isEmpty()) {
				// Make sure that the resulting SimpleInlineStyle is not based on a parent and that it is
				// not concretized because that would result in an exception when inheritFrom() is called
				// on it (which is possible because we cache values). Note that concretize() does not
				// have the same effect.
				List<PropertyValue> list = new ArrayList<>();
				r.forEach(list::add);
				ListIterator<PropertyValue> i = list.listIterator();
				while (i.hasNext()) {
					SelfCachingDeclaration v = (SelfCachingDeclaration)i.next();
					i.set(
						new SelfCachingDeclaration(
							v.parser,
							v.context,
							new PropertyValue(
								v.getProperty(),
								v.getCSSProperty(),
								v.getValue(),
								v.getSourceDeclaration(),
								v.getSupportedBrailleCSS())));
				}
				r = new ParsedDeclarations(r.parser, r.context, list);
			}
			return r;
		}

		@Override
		public ParsedDeclarations mutableClone() {
			ParsedDeclarations clone = (ParsedDeclarations)super.mutableClone();
			// mark as mutable
			clone.locked = false;
			return clone;
		}
	}

	/**
	 * Declaration with reference to used parser and parser context. May cache
	 * itself when it is serialized.
	 *
	 * Clones are never cached.
	 */
	private static class SelfCachingDeclaration extends PropertyValue {

		private final BrailleCssParser parser;
		private final Context context;
		private boolean enableCaching = false;

		/**
		 * @param parser If {@code null}, parser is derived from declaration
		 * @param context If {@code null}, context is derived from declaration
		 * @throws IllegalArgumentException if the used parser and parser context can
		 *                                  not be derived from the declaration.
		 */
		private SelfCachingDeclaration(BrailleCssParser parser, Context context, PropertyValue declaration) {
			super(declaration);
			if (this.propertyValue instanceof Quadruple) {
				this.parser = ((Quadruple)this.propertyValue).parser();
				this.context = ((Quadruple)this.propertyValue).context();
				if (parser != null && this.parser != parser)
					throw new IllegalArgumentException();
				if (context != null && this.context != context)
					throw new IllegalArgumentException();
			} else {
				if (this.getSupportedBrailleCSS() instanceof DeepDeclarationTransformer) {
					this.parser = ((DeepDeclarationTransformer)this.getSupportedBrailleCSS()).parser();
					this.context = ((DeepDeclarationTransformer)this.getSupportedBrailleCSS()).context;
					if (parser != null && this.parser != parser)
						throw new IllegalArgumentException();
					if (context != null && this.context != context)
						throw new IllegalArgumentException();
				} else {
					if (parser == null || context == null)
						throw new IllegalArgumentException();
					this.parser = parser;
					this.context = context;
				}
				this.propertyValue = new Quadruple(this.getProperty(),
				                                   this.getCSSProperty(),
				                                   this.getValue(),
				                                   this.getSourceDeclaration(),
				                                   this.getSupportedBrailleCSS());
			}
			this.enableCaching = (this.context == Context.ELEMENT);
			this.declaration = new UnmodifiableTerm<Object>((Term<Object>)this.declaration) {
					@Override
					public String toString() {
						if (valueSerialized == null) {
							valueSerialized = super.toString();
							serialized = getProperty() + OutputUtil.PROPERTY_OPENING + valueSerialized;
							if (enableCaching)
								parser.declCache.put(serialized, SelfCachingDeclaration.this);
						} else {
							// access cache to keep entry longer in it
							if (enableCaching)
								parser.declCache.get(serialized);
						}
						return valueSerialized;
					}
			};
		}

		private Quadruple getUnderlyingQuadruple() {
			return (Quadruple)this.propertyValue;
		}

		@Override
		public SelfCachingDeclaration getDefault() {
			PropertyValue d = super.getDefault();
			if (d == null)
				return null;
			else if (d instanceof SelfCachingDeclaration)
				return (SelfCachingDeclaration)d;
			else
				return new SelfCachingDeclaration(parser, context, d);
		}

		private String valueSerialized = null;
		private String serialized = null;

		@Override
		public String toString() {
			if (serialized != null)
				return serialized;
			else
				return super.toString(); // this sets serialized and updates cache
		}

		@Override
		public SelfCachingDeclaration clone() {
			SelfCachingDeclaration clone = (SelfCachingDeclaration)super.clone();
			// Clones are never cached because we assume that clones are made to expose a
			// declaration to the outside, where they may possibly be mutated. If a clone is made
			// for another purpose, such as for running evaluate() on it, caching might be
			// desirable. Luckily, evalutation is normally already done before a declaration is
			// serialized. An alternative would be to cache copies of the object every time
			// toString() is called, and to also make copies when objects are retreived from the
			// cache. This would allow objects to be mutated.
			clone.enableCaching = false;
			// forget serialization because object may be mutated after it has been cloned
			clone.valueSerialized = null;
			clone.serialized = null;
			return clone;
		}

		@Override
		public SelfCachingDeclaration mutableClone() {
			SelfCachingDeclaration clone = (SelfCachingDeclaration)super.mutableClone();
			clone.enableCaching = false;
			clone.valueSerialized = null;
			clone.serialized = null;
			return clone;
		}

		private class Quadruple extends SimpleInlineStyle.Quadruple {

			private Quadruple(String propertyName,
			                  final CSSProperty property,
			                  final Term<?> value,
			                  final Declaration sourceDeclaration,
			                  SupportedBrailleCSS css) {
				super(propertyName, property, value, sourceDeclaration, css);
			}

			private BrailleCssParser parser() {
				return SelfCachingDeclaration.this.parser;
			}

			private Context context() {
				return SelfCachingDeclaration.this.context;
			}
		}
	}

	private class DeepDeclarationTransformer extends SupportedBrailleCSS {

		private BrailleCssParser parser() {
			return BrailleCssParser.this;
		}

		private final Context context;

		public DeepDeclarationTransformer(Context context,
		                                  boolean allowComponentProperties,
		                                  boolean allowShorthandProperties,
		                                  Collection<BrailleCSSExtension> extensions,
		                                  boolean allowUnknownVendorExtensions) {
			super(allowComponentProperties, allowShorthandProperties, extensions, allowUnknownVendorExtensions);
			this.context = context;
		}
	}

	private final Map<String,Declaration> declCache = CacheBuilder.newBuilder()
	                                                              .expireAfterAccess(60, TimeUnit.SECONDS)
	                                                              .<String,Declaration>build()
	                                                              .asMap();
	private final Cache cache = new Cache();
	
	private class Cache {

		private final Map<CacheKey,InlineStyle> cache = CacheBuilder.newBuilder()
		                                                                .expireAfterAccess(60, TimeUnit.SECONDS)
		                                                                .<CacheKey,InlineStyle>build()
		                                                                .asMap();
		private void put(Context context, String serializedStyle, InlineStyle style) {
			put(context, serializedStyle, null, false, style);
		}

		private void put(Context context, String serializedStyle, InlineStyle parent, boolean concretizeInherit, InlineStyle style) {
			if (context == null) return;
			CacheKey key = new CacheKey(context, serializedStyle, parent, concretizeInherit);
			cache.put(key, style);
		}

		private InlineStyle get(Context context, String serializedStyle) {
			return get(context, serializedStyle, null, false);
		}

		private InlineStyle get(Context context, String serializedStyle, InlineStyle parent, boolean concretizeInherit) {
			if (context == null) return null;
			CacheKey key = new CacheKey(context, serializedStyle, parent, concretizeInherit);
			return cache.get(key);
		}
	}

	private static class CacheKey implements Comparable<CacheKey> {
		private final Context context;
		private final String style;
		private final String parent;
		private final boolean concretizeInherit;
		public CacheKey(Context context, String style, InlineStyle parent, boolean concretizeInherit) {
			if (parent != null && context != Context.ELEMENT)
				throw new IllegalArgumentException();
			this.context = context;
			this.style = style;
			this.parent = parent != null ? Declaration.serializeDeclarationList(parent.getDeclarations(), "; ") : null;
			this.concretizeInherit = concretizeInherit;
		}
		@Override
		public int compareTo(CacheKey that) {
			int i = this.context.compareTo(that.context);
			if (i != 0)
				return i;
			i = this.style.compareTo(that.style);
			if (i != 0)
				return i;
			if (this.parent == null)
				return that.parent == null ? 0 : -1;
			else if (that.parent == null)
				return 1;
			i = this.parent.compareTo(that.parent);
			if (i != 0)
				return i;
			if (this.concretizeInherit == that.concretizeInherit)
				return 0;
			else
				return this.concretizeInherit ? -1 : 1;
		}
		@Override
		public int hashCode() {
			final int prime = 31;
			int hash = 1;
			hash = prime * hash + context.hashCode();
			hash = prime * hash + style.hashCode();
			hash = prime * hash + (parent == null ? 0 : parent.hashCode());
			hash = prime * hash + Boolean.hashCode(concretizeInherit);
			return hash;
		}
		@Override
		public boolean equals(Object o) {
			if (o == null)
				return false;
			if (!(o instanceof CacheKey))
				return false;
			CacheKey that = (CacheKey)o;
			if (this.context != that.context)
				return false;
			if (!this.style.equals(that.style))
				return false;
			if (this.parent == null)
				return that.parent == null;
			else if (that.parent == null)
				return false;
			else if (!this.parent.equals(that.parent))
				return false;
			else
				return this.concretizeInherit == that.concretizeInherit;
		}
	}

	// static nested class in order to delay class loading
	private static abstract class SPIHelper {
		static Iterator<BrailleCSSExtension> getCSSExtensions() {
			return ServiceLoader.load(BrailleCSSExtension.class).iterator();
		}
	}
}
