package org.daisy.braille.css;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.Set;

import com.google.common.collect.ForwardingMap;

import cz.vutbr.web.css.CSSFactory;
import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.css.CSSProperty.Border;
import cz.vutbr.web.css.CSSProperty.CounterIncrement;
import cz.vutbr.web.css.CSSProperty.CounterReset;
import cz.vutbr.web.css.CSSProperty.CounterSet;
import cz.vutbr.web.css.CSSProperty.PageBreak;
import cz.vutbr.web.css.CSSProperty.PageBreakInside;
import cz.vutbr.web.css.CSSProperty.TextAlign;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.MediaQuery;
import cz.vutbr.web.css.MediaQueryList;
import cz.vutbr.web.css.MediaSpec;
import cz.vutbr.web.css.SupportedCSS;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermFactory;
import cz.vutbr.web.css.TermFunction;
import cz.vutbr.web.css.TermIdent;
import cz.vutbr.web.css.TermInteger;
import cz.vutbr.web.css.TermLength;
import cz.vutbr.web.css.TermList;
import cz.vutbr.web.css.TermNumber;
import cz.vutbr.web.css.TermNumeric;
import cz.vutbr.web.css.TermPair;
import cz.vutbr.web.css.TermPercent;
import cz.vutbr.web.css.TermString;
import cz.vutbr.web.domassign.DeclarationTransformer;
import cz.vutbr.web.domassign.Repeater;
import cz.vutbr.web.domassign.SupportedCSS3;
import cz.vutbr.web.domassign.Variator;

import org.daisy.braille.css.BrailleCSSProperty.AbsoluteMargin;
import org.daisy.braille.css.BrailleCSSProperty.BorderAlign;
import org.daisy.braille.css.BrailleCSSProperty.BorderPattern;
import org.daisy.braille.css.BrailleCSSProperty.BorderStyle;
import org.daisy.braille.css.BrailleCSSProperty.BorderWidth;
import org.daisy.braille.css.BrailleCSSProperty.BrailleCharset;
import org.daisy.braille.css.BrailleCSSProperty.Content;
import org.daisy.braille.css.BrailleCSSProperty.Display;
import org.daisy.braille.css.BrailleCSSProperty.Flow;
import org.daisy.braille.css.BrailleCSSProperty.GenericVendorCSSPropertyProxy;
import org.daisy.braille.css.BrailleCSSProperty.HyphenateCharacter;
import org.daisy.braille.css.BrailleCSSProperty.Hyphens;
import org.daisy.braille.css.BrailleCSSProperty.LetterSpacing;
import org.daisy.braille.css.BrailleCSSProperty.LineHeight;
import org.daisy.braille.css.BrailleCSSProperty.ListStyleType;
import org.daisy.braille.css.BrailleCSSProperty.Margin;
import org.daisy.braille.css.BrailleCSSProperty.MaxHeight;
import org.daisy.braille.css.BrailleCSSProperty.MaxLength;
import org.daisy.braille.css.BrailleCSSProperty.MinLength;
import org.daisy.braille.css.BrailleCSSProperty.Orphans;
import org.daisy.braille.css.BrailleCSSProperty.Padding;
import org.daisy.braille.css.BrailleCSSProperty.Page;
import org.daisy.braille.css.BrailleCSSProperty.RenderTableBy;
import org.daisy.braille.css.BrailleCSSProperty.Size;
import org.daisy.braille.css.BrailleCSSProperty.StringSet;
import org.daisy.braille.css.BrailleCSSProperty.TableHeaderPolicy;
import org.daisy.braille.css.BrailleCSSProperty.TextIndent;
import org.daisy.braille.css.BrailleCSSProperty.TextTransform;
import org.daisy.braille.css.BrailleCSSProperty.VolumeBreak;
import org.daisy.braille.css.BrailleCSSProperty.VolumeBreakInside;
import org.daisy.braille.css.BrailleCSSProperty.WhiteSpace;
import org.daisy.braille.css.BrailleCSSProperty.Widows;
import org.daisy.braille.css.BrailleCSSProperty.WordSpacing;
import org.daisy.braille.css.ContentList.ContentFunction;
import org.daisy.braille.css.Dimension.RelativeDimensionBase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author bert
 */
public class SupportedBrailleCSS extends DeclarationTransformer implements SupportedCSS {

	public SupportedBrailleCSS() {
		this(false, true);
	}

	public SupportedBrailleCSS(boolean allowComponentProperties, boolean allowShorthandProperties) {
		this(allowComponentProperties, allowShorthandProperties, Collections.emptyList(), true);
	}

	/**
	 * @param allowUnknownVendorExtensions Whether to allow unknown vendor extensions.
	 */
	public SupportedBrailleCSS(boolean allowComponentProperties,
	                           boolean allowShorthandProperties,
	                           Collection<BrailleCSSExtension> extensions,
	                           boolean allowUnknownVendorExtensions) {
		this(allowComponentProperties, allowShorthandProperties, extensions, allowUnknownVendorExtensions, true);
	}

	/**
	 * @param warningsForUnsupportedButKnownProperties Set to {@code false} to skip warnings if
	 *                                                it is a known property in standard CSS.
	 */
	public SupportedBrailleCSS(boolean allowComponentProperties,
	                           boolean allowShorthandProperties,
	                           Collection<BrailleCSSExtension> extensions,
	                           boolean allowUnknownVendorExtensions,
	                           boolean warningsForUnsupportedButKnownProperties) {
		this(allowComponentProperties, allowShorthandProperties, extensions, allowUnknownVendorExtensions,
		     warningsForUnsupportedButKnownProperties, false);
	}

	/**
	 * @param normalizeValues Whether to normalize values to unitless (integer) values.
	 */
	public SupportedBrailleCSS(boolean allowComponentProperties,
	                           boolean allowShorthandProperties,
	                           Collection<BrailleCSSExtension> extensions,
	                           boolean allowUnknownVendorExtensions,
	                           boolean warningsForUnsupportedButKnownProperties,
	                           boolean normalizeValues) {
		// SupportedCSSImpl is defined at the bottom of this file
		// it is a separate class because we need an argument to pass to the constructor of DeclarationTransformer
		super(new SupportedCSSImpl(allowComponentProperties, allowShorthandProperties, prefix, extensions));
		this.allowShorthandProperties = allowShorthandProperties;
		this.methods = parsingMethods(extensions);
		this.extensions = new ArrayList<>();
		for (BrailleCSSExtension x : extensions)
			if (x.getPrefix() == null || !x.getPrefix().matches("-.+-"))
				log.warn("CSS extension without prefix ignored: " + x);
			else
				this.extensions.add(x);
		this.allowUnknownVendorExtensions = allowUnknownVendorExtensions;
		this.warningsForUnsupportedButKnownProperties = warningsForUnsupportedButKnownProperties;
		this.normalizeValues = normalizeValues;
	}

	protected SupportedBrailleCSS(SupportedCSS css) {
		super(css);
		this.allowShorthandProperties = false;
		this.extensions = null;
		this.allowUnknownVendorExtensions = false;
		this.warningsForUnsupportedButKnownProperties = true;
		this.normalizeValues = true;
	}

	private static final String prefix = "-daisy-"; // optional prefix for properties that are
	                                                // not standard CSS and not extensions
	private final boolean allowShorthandProperties;
	protected final Collection<BrailleCSSExtension> extensions;
	protected final boolean allowUnknownVendorExtensions;
	private final boolean warningsForUnsupportedButKnownProperties;
	private final boolean normalizeValues;
	private static final SupportedCSS standardCSS = SupportedCSS3.getInstance();

	///////////////////////////////////////////////////////////////
	// DeclarationTransformer
	///////////////////////////////////////////////////////////////

	@Override
	protected final Map<String, Method> parsingMethods() {
		return null;
	}

	private Map<String, Method> parsingMethods(Collection<BrailleCSSExtension> extensions) {
		Map<String, Method> map = new HashMap<String, Method>(css.getTotalProperties(), 1.0f);
		for (String property : css.getDefinedPropertyNames()) {
			boolean isExtensionProperty = false; {
				for (BrailleCSSExtension x : extensions)
					if (property.startsWith(x.getPrefix())) {
						isExtensionProperty = true;
						break; }}
			if (isExtensionProperty)
				continue; // will be handled by extension
			Method m = null;
			try {
				m = SupportedBrailleCSS.class.getDeclaredMethod(
					camelCase("process-" + property),
					Declaration.class, Map.class, Map.class, MediaSpec.class);
			} catch (NoSuchMethodException e) {
			}
			if (m == null)
				try {
					m = SupportedBrailleCSS.class.getDeclaredMethod(
						camelCase("process-" + property),
						Declaration.class, Map.class, Map.class);
				} catch (NoSuchMethodException e) {
				}
			if (m == null)
				try {
					m = DeclarationTransformer.class.getDeclaredMethod(
						DeclarationTransformer.camelCase("process-" + property),
						Declaration.class, Map.class, Map.class);
					m.setAccessible(true);
				} catch (NoSuchMethodException e) {
				}
			if (m == null)
				log.debug("Unable to find method for property {}.", property);
			else
				map.put(property, m);
		}
		log.debug("Totally found {} parsing methods", map.size());
		return map;
	}

	@Override
	public boolean parseDeclaration(Declaration d, Map<String,
	                                CSSProperty> properties,
	                                Map<String, Term<?>> values,
	                                MediaSpec medium) {
		if (methods == null || extensions == null)
			throw new IllegalStateException("parseDeclaration() method must be overridden");
		String property = d.getProperty().toLowerCase();
		if (property.startsWith("-")) {
			if (property.startsWith(prefix)) {
				if (css.isSupportedCSSProperty(property.substring(prefix.length()))) {
					// normalize property name
					d.setProperty(property.substring(prefix.length()));
					try {
						return parseDeclaration(
							d,
							new ForwardingMap<String,CSSProperty>() {
								@Override
								protected Map<String,CSSProperty> delegate() {
									return properties;
								}
								@Override
								public CSSProperty put(String propertyName, CSSProperty value) {
									// some properties are allowed to have a prefix,
									// some properties should not have a prefix (warning),
									// some properties are not allowed to have a prefix (ignored)
									if (value instanceof AbsoluteMargin ||
									    value instanceof BorderWidth ||
									    value instanceof Content ||
									    value instanceof Display ||
									    value instanceof HyphenateCharacter ||
									    value instanceof Hyphens ||
									    value instanceof LetterSpacing ||
									    value instanceof LineHeight ||
									    value instanceof ListStyleType ||
									    value instanceof Margin ||
									    value instanceof MaxHeight ||
									    value instanceof Orphans ||
									    value instanceof Padding ||
									    value instanceof Page ||
									    value instanceof Size ||
									    value instanceof TextIndent ||
									    value instanceof WhiteSpace ||
									    value instanceof Widows ||
									    value instanceof WordSpacing ||
									    !(value instanceof BrailleCSSProperty)
									) {
										log.warn("Ignoring unsupported property: {}{}", prefix, propertyName);
										throw new IllegalArgumentException();
									} else if (// property from official WD spec that is not implemented in browsers
									           value instanceof StringSet ||
									           // properties that can only occur inside @-daisy-volume rules
									           value instanceof MaxLength ||
									           value instanceof MinLength ||
									           // property that should only be prefixed when the value is a dot pattern
									           // or "none" (i.e. when the property is an alias for border-*-pattern)
									           value == BorderStyle.SOLID
									) {
										log.warn("Unexpected prefix '{}' in '{}{}', assuming '{}' was meant",
										         prefix, prefix, propertyName, propertyName);
									} else {
										// BorderAlign
										// BorderPattern
										// BorderStyle
										// BrailleCharset
										// Flow
										// RenderTableBy
										// TableHeaderPolicy
										// TextTransform
										// VolumeBreak
										// VolumeBreakInside
									}
									return super.put(propertyName, value);
								}
							},
							values,
							medium);
					} catch (IllegalArgumentException e) {
						return false;
					}
				} else {
					log.warn("Ignoring unsupported declaration: " + declarationToString(d));
					return false;
				}
			} else {
				for (BrailleCSSExtension x : extensions)
					if (property.startsWith(x.getPrefix())) {
						if (!x.isSupportedCSSProperty(property)) {
							log.debug("Ignoring unsupported property: " + property);
							return false;
						} else if (x.parseDeclaration(d, properties, values, medium)) {
							return true;
						} else {
							log.warn("Ignoring unsupported declaration: " + declarationToString(d));
							return false;
						}
					}
				if (!allowUnknownVendorExtensions) {
					log.debug("Ignoring unsupported property: " + property);
					return false;
				}
				if (d.size() == 1) {
					Term<?> term = d.get(0);
					if (term instanceof TermIdent)
						return genericProperty(GenericVendorCSSPropertyProxy.class, (TermIdent)term,
						                       ALLOW_INH, properties, property);
					else if (term instanceof TermInteger)
						return genericTerm(TermInteger.class, term, d.getProperty(),
						                   GenericVendorCSSPropertyProxy.valueOf(null), false, properties, values);
					else if (term instanceof TermFunction)
						return genericTerm(TermFunction.class, term, d.getProperty(),
						                   GenericVendorCSSPropertyProxy.valueOf(null), false, properties, values);
				}
				log.warn("Ignoring unsupported declaration: " + declarationToString(d));
				return false;
			}
		}
		if (css.isSupportedCSSProperty(property)) {
			try {
				Method m = methods.get(property);
				if (m == null)
					log.debug("No parsing method for property " + property);
				else
					try {
						if (m.getParameterCount() == 4) {
							if ((Boolean)m.invoke(this, d, properties, values, medium))
								return true;
						} else {
							if ((Boolean)m.invoke(this, d, properties, values))
								return true;
						}
					} catch (IllegalAccessException|IllegalArgumentException e) {
						log.debug("Unexpected error happened", e);
					} catch (InvocationTargetException e) {
						log.debug("Failed to parse declaration: " + declarationToString(d), e.getCause());
					}
				// might be a declaration with a non-standard value that an extension can parse
				for (BrailleCSSExtension x : extensions)
					if (x.parseDeclaration(d, properties, values, medium))
						return true;
			} catch (Exception e) {
			}
		} else {
			// might be an unprefixed extension property (which the extension's parser may or may not support)
			for (BrailleCSSExtension x : extensions)
				if (x.isSupportedCSSProperty(x.getPrefix() + property))
					if (x.parseDeclaration(d,
					                       new NormalizingMap<CSSProperty>(x, properties),
					                       new NormalizingMap<Term<?>>(x, values),
					                       medium))
						return true;
		}
		if (!warningsForUnsupportedButKnownProperties) {
			// check whether the media query associated with the declaration explicitly mentions "embossed"
			// or "braille"
			boolean brailleMedia = false; {
				MediaQueryList mq = d.getMediaQueries();
				if (mq != null)
					for (MediaQuery q : mq)
						if ("embossed".equals(q.getType()) || "braille".equals(q.getType())) {
							brailleMedia = true;
							break; }}
			if (!brailleMedia && standardCSS.isSupportedCSSProperty(property)) {
				log.debug("Ignoring unsupported declaration: " + declarationToString(d));
				return false;
			}
		}
		log.warn("Ignoring unsupported declaration: " + declarationToString(d));
		return false;
	}

	/**
	 * Normalize property names by adding a prefix if needed. No warnings are issued.
	 */
	private class NormalizingMap<T> extends ForwardingMap<String,T> {

		private final BrailleCSSExtension extension;
		private final Map<String,T> map;

		public NormalizingMap(BrailleCSSExtension extension, Map<String,T> map) {
			this.extension = extension;
			this.map = map;
		}

		@Override
		protected Map<String,T> delegate() {
			return map;
		}

		@Override
		public T put(String propertyName, T value) {
			if (!extension.isSupportedCSSProperty(propertyName)
			    && !propertyName.startsWith(extension.getPrefix())
			    && extension.isSupportedCSSProperty(extension.getPrefix() + propertyName))
				propertyName = extension.getPrefix() + propertyName;
			return super.put(propertyName, value);
		}
	}

	private static String declarationToString(Declaration d) {
		StringBuilder b = new StringBuilder();
		b.append(d.getProperty()).append(":");
		for (Term<?> t : d)
			b.append(" ").append(t);
		b.append(";");
		return b.toString();
	}

	/****************************************************************
	 * PROCESSING METHODS
	 ****************************************************************/

	@SuppressWarnings("unused")
	private boolean processBorder(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Variator border = new BorderVariator();
		border.assignTermsFromDeclaration(d);
		border.assignDefaults(properties, values);
		return border.vary(properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderAlign(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		Repeater r = new BorderAlignRepeater();
		return r.repeatOverFourTermDeclaration(d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderBottom(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Variator borderSide = new BorderSideVariator("bottom");
		borderSide.assignTermsFromDeclaration(d);
		borderSide.assignDefaults(properties, values);
		return borderSide.vary(properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderBottomAlign(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(BorderAlign.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processBorderBottomPattern(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrDotPattern(BorderPattern.class, BorderPattern.dot_pattern,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderBottomStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		boolean rv = false;
		if (genericTermIdent(BorderStyle.class, term, ALLOW_INH, d.getProperty(), properties))
			rv = true;
		if (allowShorthandProperties) {
			String borderPatternName = "border-bottom-pattern";
			if (genericTermIdent(
			        BorderPattern.class, term, ALLOW_INH, borderPatternName, properties)
			    || genericTermDotPattern(
			           term, BorderPattern.dot_pattern, borderPatternName,
			           properties, values))
				rv = true;
		}
		return rv;
	}

	@SuppressWarnings("unused")
	private boolean processBorderBottomWidth(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			BorderWidth.class, BorderWidth.length, BorderWidth.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderLeft(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Variator borderSide = new BorderSideVariator("left");
		borderSide.assignTermsFromDeclaration(d);
		borderSide.assignDefaults(properties, values);
		return borderSide.vary(properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderLeftAlign(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(BorderAlign.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processBorderLeftPattern(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrDotPattern(BorderPattern.class, BorderPattern.dot_pattern,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderLeftStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		boolean rv = false;
		if (genericTermIdent(BorderStyle.class, term, ALLOW_INH, d.getProperty(), properties))
			rv = true;
		if (allowShorthandProperties) {
			String borderPatternName = "border-left-pattern";
			if (genericTermIdent(
			        BorderPattern.class, term, ALLOW_INH, borderPatternName, properties)
			    || genericTermDotPattern(
			           term, BorderPattern.dot_pattern, borderPatternName,
			           properties, values))
				rv = true;
		}
		return rv;
	}

	@SuppressWarnings("unused")
	private boolean processBorderLeftWidth(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			BorderWidth.class, BorderWidth.length, BorderWidth.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderPattern(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		Repeater r = new BorderPatternRepeater();
		return r.repeatOverFourTermDeclaration(d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderRight(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Variator borderSide = new BorderSideVariator("right");
		borderSide.assignTermsFromDeclaration(d);
		borderSide.assignDefaults(properties, values);
		return borderSide.vary(properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderRightAlign(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(BorderAlign.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processBorderRightPattern(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrDotPattern(BorderPattern.class, BorderPattern.dot_pattern,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderRightStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		boolean rv = false;
		if (genericTermIdent(BorderStyle.class, term, ALLOW_INH, d.getProperty(), properties))
			rv = true;
		if (allowShorthandProperties) {
			String borderPatternName = "border-right-pattern";
			if (genericTermIdent(
			        BorderPattern.class, term, ALLOW_INH, borderPatternName, properties)
			    || genericTermDotPattern(
			           term, BorderPattern.dot_pattern, borderPatternName,
			           properties, values))
				rv = true;
		}
		return rv;
	}

	@SuppressWarnings("unused")
	private boolean processBorderRightWidth(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			BorderWidth.class, BorderWidth.length, BorderWidth.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		Repeater r = new BorderStyleRepeater(true);
		return r.repeatOverFourTermDeclaration(d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderTop(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Variator borderSide = new BorderSideVariator("top");
		borderSide.assignTermsFromDeclaration(d);
		borderSide.assignDefaults(properties, values);
		return borderSide.vary(properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderTopAlign(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(BorderAlign.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processBorderTopPattern(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrDotPattern(BorderPattern.class, BorderPattern.dot_pattern,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processBorderTopStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		boolean rv = false;
		if (genericTermIdent(BorderStyle.class, term, ALLOW_INH, d.getProperty(), properties))
			rv = true;
		if (allowShorthandProperties) {
			String borderPatternName = "border-top-pattern";
			if (genericTermIdent(
			        BorderPattern.class, term, ALLOW_INH, borderPatternName, properties)
			    || genericTermDotPattern(
			           term, BorderPattern.dot_pattern, borderPatternName,
			           properties, values))
				rv = true;
		}
		return rv;
	}

	@SuppressWarnings("unused")
	private boolean processBorderTopWidth(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			BorderWidth.class, BorderWidth.length, BorderWidth.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBorderWidth(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Repeater r = new BorderWidthRepeater();
		return r.repeatOverFourTermDeclaration(d, properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processBrailleCharset(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(BrailleCharset.class, d, properties);
	}

	private final static Set<String> validContentFuncNames
	= new HashSet<String>(Arrays.asList("content", "attr", "counter", "counters", "string", "leader", "flow",
	                                    "target-text", "target-string", "target-counter", "target-content"));

	private final static Pattern customIdentOrFuncName = Pattern.compile("^-.*");

	@SuppressWarnings("unused")
	protected boolean processContent(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() == 1 && genericOneIdent(Content.class, d, properties))
			return true;
		TermList list = tf.createList();
		for (Term<?> t : d.asList()) {
			if (t instanceof TermString) {
				list.add(t);
				continue;
			} else if (t instanceof TermFunction) {
				TermFunction f = (TermFunction)t;
				String funcName = f.getFunctionName();
				boolean normalize = false;
				if (funcName.startsWith(prefix)) {
					funcName = funcName.substring(prefix.length());
					normalize = true;
				}
				if (validContentFuncNames.contains(funcName)) {
					if (normalize) {
						if (// features from WD spec that are not implemented in browsers
						    "content".equals(funcName) ||
						    "string".equals(funcName) ||
						    "target-text".equals(funcName) ||
						    "target-counter".equals(funcName) ||
						    ("leader".equals(funcName) && f.size() == 1)) {
							f = f.setFunctionName(funcName);
							log.warn("Unexpected prefix '{}' in value '{}{}', assuming '{}' was meant",
							         prefix, prefix, f.toString().trim(), f.toString().trim());
						} else if ("flow".equals(funcName) ||
						           "leader".equals(funcName) || // assume 2 or 3 arguments
						           "target-content".equals(funcName) ||
						           "target-string".equals(funcName)) {
							f = f.setFunctionName(funcName);
						} else {
							// attr
							// counter
							// counters
							return false;
						}
					}
					list.add(f);
					continue;
				}
			}
			boolean parsedByExtension = false;
			for (BrailleCSSExtension x : extensions) {
				if (x.parseContentTerm(t, list)) {
					parsedByExtension = true;
					break;
				}
			}
			if (parsedByExtension)
				continue;
			if (allowUnknownVendorExtensions)
				if (t instanceof TermFunction) {
					String funcName = ((TermFunction)t).getFunctionName();
					if (customIdentOrFuncName.matcher(funcName).matches()) {
						for (BrailleCSSExtension x : extensions)
							if (funcName.startsWith(x.getPrefix()))
								return false; // x.parseContentTerm() above should have returned true
						list.add(t);
						continue;
					}
				}
			return false;
		}
		if (list.isEmpty())
			return false;
		properties.put(d.getProperty(), Content.content_list);
		ContentList contentList = ContentList.of(this, extensions, list).lock();
		for (Term<?> t : contentList)
			if (t instanceof ContentFunction && !((ContentFunction)t).getTarget().isPresent())
				throw new IllegalArgumentException("unexpected term in content list: " + t);
		values.put(d.getProperty(), contentList);
		return true;
	}

	private <T extends CSSProperty> boolean genericCounterProperty(Class<T> type,
	                                                               T listIdentification,
	                                                               int defaultValue,
	                                                               Declaration d,
	                                                               Map<String, CSSProperty> properties,
	                                                               Map<String, Term<?>> values) {
		if (d.size() == 1 && genericOneIdent(type, d, properties))
			return true;
		else {
			Set<Term<?>> termList = new LinkedHashSet<>();
			String counterName = null;
			for (Term<?> term : d.asList()) {
				if (term instanceof TermIdent) {
					counterName = ((TermIdent)term).getValue();
					termList.add(tf.createPair(counterName, defaultValue));
				} else if (term instanceof TermInteger && counterName != null) {
					termList.add(tf.createPair(counterName, ((TermInteger)term).getIntValue()));
					counterName = null;
				} else
					return false;
			}
			if (!termList.isEmpty()) {
				TermList list = tf.createList(termList.size());
				list.addAll(termList);
				properties.put(d.getProperty(), listIdentification);
				values.put(d.getProperty(), CounterSetList.of(list));
				return true;
			}
			return false;
		}
	}

	protected boolean processCounterIncrement(Declaration d,
	                                        Map<String,CSSProperty> properties,
	                                        Map<String,Term<?>> values) {
		return genericCounterProperty(CounterIncrement.class, CounterIncrement.list_values, 1,
		                              d, properties, values);
	}

	protected boolean processCounterReset(Declaration d,
	                                      Map<String,CSSProperty> properties,
	                                      Map<String,Term<?>> values) {
		return genericCounterProperty(CounterReset.class, CounterReset.list_values, 0,
		                              d, properties, values);
	}

	protected boolean processCounterSet(Declaration d,
	                                    Map<String,CSSProperty> properties,
	                                    Map<String,Term<?>> values) {
		return genericCounterProperty(CounterSet.class, CounterSet.list_values, 0,
		                              d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processDisplay(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term t = d.get(0);
		String prop = d.getProperty();
		if (genericTermIdent(Display.class, t, ALLOW_INH, prop, properties))
			return true;
		if (allowUnknownVendorExtensions)
			if (t instanceof TermIdent) {
				String ident = ((TermIdent)t).getValue();
				if (customIdentOrFuncName.matcher(ident).matches()) {
					for (BrailleCSSExtension x : extensions)
						if (ident.startsWith(x.getPrefix()))
							return false;
					properties.put(prop, Display.custom);
					values.put(prop, t);
					return true; }}
		return false;
	}

	@SuppressWarnings("unused")
	private boolean processFlow(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrIdentifier(Flow.class, Flow.identifier, true,
				d, properties, values);
	}

	private static final Pattern HYPHENATE_CHARACTER_RE = Pattern.compile("[\u2800-\u28ff]+");

	@SuppressWarnings("unused")
	private boolean processHyphenateCharacter(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		String prop = d.getProperty();
		if (genericTermIdent(HyphenateCharacter.class, term, ALLOW_INH, prop, properties))
			return true;
		else if (TermString.class.isInstance(term)) {
			if (!HYPHENATE_CHARACTER_RE.matcher("" + term.getValue()).matches()) {
				return false;
			}
			properties.put(prop, HyphenateCharacter.braille_string);
			values.put(prop, term);
			return true; }
		return false;
	}

	@SuppressWarnings("unused")
	private boolean processHyphens(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(Hyphens.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processLeft(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			AbsoluteMargin.class, AbsoluteMargin.length, AbsoluteMargin.length, true,
			true, d, properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processLetterSpacing(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		if (genericOneIdentOrIntegerOrHorizontalLength(
		        LetterSpacing.class, LetterSpacing.length, LetterSpacing.length, true,
		        true, d, properties, values, medium))
			return true;
		else {
			log.warn("{} not supported, illegal number", d);
			return false; }
	}

	@SuppressWarnings("unused")
	private boolean processLineHeight(Declaration d, Map<String,CSSProperty> properties,
			Map<String,Term<?>> values, MediaSpec medium) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		return genericTermIdent(LineHeight.class, term, ALLOW_INH, d.getProperty(),
				properties)
			|| genericTerm(TermInteger.class, term, d.getProperty(), LineHeight.length,
				true, properties, values)
			|| genericTerm(TermNumber.class, term, d.getProperty(), LineHeight.length,
				true, properties, values)
			|| genericVerticalLength(term, d.getProperty(), LineHeight.length, true,
				false, properties, values, medium)
			|| genericTerm(TermPercent.class, term, d.getProperty(), LineHeight.percentage,
				true, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processListStyle(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return processListStyleType(d, properties, values);
	}

	private boolean processListStyleType(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		String propertyName = "list-style-type";
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		if (genericTermIdent(ListStyleType.class, term, ALLOW_INH, propertyName, properties))
			return true;
		else
			try {
				if (term instanceof TermIdent) {
					properties.put(propertyName, ListStyleType.counter_style_name);
					values.put(propertyName, term);
					return true; }
				else if (TermString.class.isInstance(term)) {
					properties.put(propertyName, ListStyleType.braille_string);
					values.put(propertyName, term);
					return true; }
				else if (TermFunction.class.isInstance(term)
				         && "symbols".equals(((TermFunction)term).getFunctionName().toLowerCase())) {
					properties.put(propertyName, ListStyleType.symbols_fn);
					values.put(propertyName, term);
					return true; }}
			catch (Exception e) {}
		return false;
	}

	@SuppressWarnings("unused")
	private boolean processMarginBottom(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			Margin.class, Margin.length, Margin.length, true, true, d, properties,
			values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMarginLeft(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			Margin.class, Margin.length, Margin.length, false, true, d, properties,
			values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMarginRight(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			Margin.class, Margin.length, Margin.length, false, true, d, properties,
			values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMarginTop(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			Margin.class, Margin.length, Margin.length, true, true, d, properties,
			values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMargin(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Repeater r = new MarginRepeater();
		return r.repeatOverFourTermDeclaration(d, properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMaxHeight(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			MaxHeight.class, MaxHeight.length, MaxHeight.length, false, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processMaxLength(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrInteger(MaxLength.class, MaxLength.integer, true,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processMinLength(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrInteger(MinLength.class, MinLength.integer, true,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processOrphans(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrInteger(Orphans.class, Orphans.integer, true,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processPaddingBottom(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			Padding.class, Padding.length, Padding.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processPaddingLeft(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			Padding.class, Padding.length, Padding.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processPaddingRight(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			Padding.class, Padding.length, Padding.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processPaddingTop(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrVerticalLength(
			Padding.class, Padding.length, Padding.length, true, true, d,
			properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processPadding(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		Repeater r = new PaddingRepeater();
		return r.repeatOverFourTermDeclaration(d, properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processPage(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrIdentifier(Page.class, Page.identifier, true,
				d, properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processRenderTableBy(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() == 1 && genericOneIdent(RenderTableBy.class, d, properties))
			return true;
		TermList list = tf.createList();
		for (Term<?> t : d.asList())
			if (t instanceof TermIdent)
				list.add(t);
			else
				return false;
		if (list.isEmpty())
			return false;
		properties.put(d.getProperty(), RenderTableBy.axes);
		values.put(d.getProperty(), list);
		return true;
	}

	@SuppressWarnings("unused")
	private boolean processRight(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			AbsoluteMargin.class, AbsoluteMargin.length, AbsoluteMargin.length, true,
			true, d, properties, values, medium);
	}

	@SuppressWarnings("unused")
	private boolean processSize(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		if (d.size() == 1 && genericOneIdent(Size.class, d, properties))
			return true;
		TermLength width = null;
		TermLength height = null;
		for (Term<?> t : d.asList()) {
			if (height != null || !(t instanceof TermLength))
				return false;
			else if (width == null)
				try {
					width = normalizeHorizontalLength((TermLength)t, false, medium);
				} catch (IllegalStateException e) {
					log.warn("Don't know how to convert " + t + " to a ch value");
					return false;
				}
			else
				try {
					height = normalizeVerticalLength((TermLength)t, false, medium);
				} catch (IllegalStateException e) {
					log.warn("Don't know how to convert " + t + " to a em value");
					return false;
				}
		}
		if (height == null) {
			return false;
		}
		TermList size = tf.createList(2);
		size.add(width);
		size.add(height);
		properties.put(d.getProperty(), Size.length_pair);
		values.put(d.getProperty(), size);
		return true;
	}

	@SuppressWarnings("unused")
	protected boolean processStringSet(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() == 1 && genericOneIdent(StringSet.class, d, properties))
			return true;
		final Set<String> validFuncNames = new HashSet<String>(Arrays.asList("content", "attr"));
		TermList list = tf.createList();
		TermList contentList = tf.createList();
		String stringName = null;
		boolean first = true;
		for (Term<?> t : d.asList()) {
			if (stringName == null) {
				if (t instanceof TermIdent)
					stringName = ((TermIdent)t).getValue();
				else
					return false;
			} else if (t instanceof TermIdent) {
				if (contentList.isEmpty())
					return false;
				TermPair pair = tf.createPair(stringName, contentList);
				if (!first) pair.setOperator(Term.Operator.COMMA);
				list.add(pair);
				stringName = ((TermIdent)t).getValue();
				contentList = tf.createList();
				first = false;
			} else if (t instanceof TermString)
				contentList.add(t);
			else if (t instanceof TermFunction
			         && validFuncNames.contains(((TermFunction)t).getFunctionName().toLowerCase()))
				contentList.add(t);
			else
				return false;
		}
		if (contentList.isEmpty())
			return false;
		TermPair pair = tf.createPair(stringName, contentList);
		if (!first) pair.setOperator(Term.Operator.COMMA);
		list.add(pair);
		properties.put(d.getProperty(), StringSet.list_values);
		values.put(d.getProperty(), StringSetList.of(this, list).lock());
		return true;
	}

	@SuppressWarnings("unused")
	private boolean processTableHeaderPolicy(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(TableHeaderPolicy.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processTextIndent(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		return genericOneIdentOrIntegerOrHorizontalLength(
			TextIndent.class, TextIndent.length, TextIndent.length, false,
			true, d, properties, values, medium);
	}

	protected boolean processTextTransform(Declaration d,
	                                       Map<String, CSSProperty> properties,
	                                       Map<String, Term<?>> values) {
		if (d.size() == 1 && genericOneIdent(TextTransform.class, d, properties))
			return true;
		TermList list = tf.createList();
		for (Term<?> t : d.asList()) {
			TermIdent textTransform = null;
			if (t instanceof TermIdent && ((TermIdent)t).getValue().startsWith("-")) {
				// if the counter name starts with an extension prefix, let the extension parse it
				for (BrailleCSSExtension x : extensions)
					if (((TermIdent)t).getValue().startsWith(x.getPrefix()))
						try {
							textTransform = x.parseTextTransform(t);
							break;
						} catch (IllegalArgumentException e) {
							return false;
						}
			} else 
				// other, give extensions the chance to normalize names
				for (BrailleCSSExtension x : extensions)
					try {
						textTransform = x.parseTextTransform(t);
						break;
					} catch (IllegalArgumentException e) {
						// continue
					}
			if (textTransform == null && t instanceof TermIdent)
				textTransform = (TermIdent)t;
			if (textTransform == null)
				return false;
			if (!"auto".equalsIgnoreCase(textTransform.getValue()))
				list.add(textTransform);
		}
		if (list.isEmpty())
			return false;
		properties.put(d.getProperty(), TextTransform.list_values);
		values.put(d.getProperty(), TextTransformList.of(list).lock());
		return true;
	}

	@SuppressWarnings("unused")
	private boolean processVolumeBreakAfter(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(VolumeBreak.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processVolumeBreakBefore(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(VolumeBreak.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processVolumeBreakInside(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (genericOneIdent(VolumeBreakInside.class, d, properties))
			return true;
		if (allowUnknownVendorExtensions)
			if (d.size() == 1) {
				Term<?> term = d.get(0);
				if (term instanceof TermFunction) {
					String funcName = ((TermFunction)term).getFunctionName();
					if (customIdentOrFuncName.matcher(funcName).matches()) {
						for (BrailleCSSExtension x : extensions)
							if (funcName.startsWith(x.getPrefix()))
								return false;
						properties.put(d.getProperty(), VolumeBreakInside.custom);
						values.put(d.getProperty(), term);
						return true;
					}
				}
			}
		return false;
	}

	@SuppressWarnings("unused")
	private boolean processWhiteSpace(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdent(WhiteSpace.class, d, properties);
	}

	@SuppressWarnings("unused")
	private boolean processWidows(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		return genericOneIdentOrInteger(Widows.class, Widows.integer, true, d,
				properties, values);
	}

	@SuppressWarnings("unused")
	private boolean processWordSpacing(Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values,
			MediaSpec medium) {
		if (genericOneIdentOrIntegerOrHorizontalLength(
			    WordSpacing.class, WordSpacing.length, WordSpacing.length, true,
			    true, d, properties, values, medium))
			return true;
		else {
			log.warn("{} not supported, illegal number", d);
			return false; }
	}

	/****************************************************************
	 * GENERIC METHODS
	 ****************************************************************/

	private <T extends CSSProperty> boolean genericOneIdentOrIntegerOrHorizontalLength(
		Class<T> type, T integerIdentification, T lengthIdentification, boolean sanify,
		boolean round, Declaration d, Map<String,CSSProperty> properties,
		Map<String,Term<?>> values, MediaSpec medium) {
		if (d.size() != 1)
			return false;
		return genericTermIdent(type, d.get(0), ALLOW_INH, d.getProperty(), properties)
			|| genericTerm(TermInteger.class, d.get(0), d.getProperty(),
			               integerIdentification, sanify, properties, values)
			|| genericHorizontalLength(d.get(0), d.getProperty(), lengthIdentification,
			                           sanify, round, properties, values, medium);
	}

	private <T extends CSSProperty> boolean genericOneIdentOrIntegerOrVerticalLength(
		Class<T> type, T integerIdentification, T lengthIdentification, boolean sanify,
		boolean round, Declaration d, Map<String,CSSProperty> properties,
		Map<String,Term<?>> values, MediaSpec medium) {
		if (d.size() != 1)
			return false;
		return genericTermIdent(type, d.get(0), ALLOW_INH, d.getProperty(), properties)
			|| genericTerm(TermInteger.class, d.get(0), d.getProperty(),
			               integerIdentification, sanify, properties, values)
			|| genericVerticalLength(d.get(0), d.getProperty(), lengthIdentification,
			                         sanify, round, properties, values, medium);
	}

	/**
	 * Parse a horizontal dimension. Normalize the value to a unitless value if {@code normalizeValues} is set.
	 *
	 * @param round Whether to normalize to a whole number.
	 */
	private <T extends CSSProperty> boolean genericHorizontalLength(Term<?> term, String propertyName,
			T lengthIdentification, boolean sanify, boolean round, Map<String,CSSProperty> properties,
			Map<String,Term<?>> values, MediaSpec medium) {
		if (normalizeValues && term instanceof TermLength && !(term instanceof TermInteger)) {
			try {
				term = normalizeHorizontalLength((TermLength)term, round, medium);
			} catch (IllegalStateException e) {
				String message = "Don't know how to convert " + propertyName + ": " + term + " to a ch value";
				log.debug(message, e);
				log.warn(message);
				return false;
			}
			if (round)
				if (genericTerm(TermInteger.class, term, propertyName, lengthIdentification, sanify,
				                properties, values))
					return true;
		}
		return genericTermLength(term, propertyName, lengthIdentification, sanify, properties, values);
	}

	private TermLength normalizeHorizontalLength(TermLength length, boolean round, MediaSpec medium)
			throws IllegalStateException {
		double value = length.getValue();
		TermNumeric.Unit unit = length.getUnit();
		if (unit != null && unit != TermNumeric.Unit.none) {
			if (unit != TermNumeric.Unit.ch) {
				if (medium == null || !(medium instanceof RelativeDimensionBase))
					throw new IllegalStateException("Can not normalize values because medium is unknown");
				try {
					value = new Dimension(value,
					                      Dimension.Unit.parse(unit.value()))
						.toUnit(Dimension.Unit.CH, (RelativeDimensionBase) medium)
						.getValue()
						.doubleValue();
				} catch (IllegalArgumentException|UnsupportedOperationException e) {
					throw new IllegalStateException(e);
				}
			}
			if (round)
				return tf.createInteger((int)Math.round(value));
			else
				return tf.createLength((float)value);
		} else if (round)
			return tf.createInteger((int)Math.round(value));
		else
			return length;
	}

	/**
	 * Parse a vertical dimension. Normalize the value to a unitless value if {@code normalizeValues} is set.
	 *
	 * @param round Whether to normalize to a whole number.
	 */
	private <T extends CSSProperty> boolean genericVerticalLength(Term<?> term, String propertyName,
			T lengthIdentification, boolean sanify, boolean round, Map<String,CSSProperty> properties,
			Map<String,Term<?>> values, MediaSpec medium) {
		if (normalizeValues && term instanceof TermLength && !(term instanceof TermInteger)) {
			try {
				term = normalizeVerticalLength((TermLength)term, round, medium);
			} catch (IllegalStateException e) {
				String message = "Don't know how to convert " + propertyName + ": " + term + " to a ch value";
				log.debug(message, e);
				log.warn(message);
				return false;
			}
			if (round)
				if (genericTerm(TermInteger.class, term, propertyName, lengthIdentification, sanify,
				                properties, values))
					return true;
		}
		return genericTermLength(term, propertyName, lengthIdentification, sanify, properties, values);
	}

	private TermLength normalizeVerticalLength(TermLength length, boolean round, MediaSpec medium)
			throws IllegalStateException {
		double value = length.getValue();
		TermNumeric.Unit unit = length.getUnit();
		if (unit != null && unit != TermNumeric.Unit.none) {
			if (unit != TermNumeric.Unit.em) {
				if (medium == null || !(medium instanceof RelativeDimensionBase))
					throw new IllegalStateException("Can not normalize values because medium is unknown");
				try {
					value = new Dimension(value,
					                      Dimension.Unit.parse(unit.value()))
						.toUnit(Dimension.Unit.EM, (RelativeDimensionBase)medium)
						.getValue()
						.doubleValue();
				} catch (IllegalArgumentException|UnsupportedOperationException e) {
					throw new IllegalStateException(e);
				}
			}
			if (round)
				return tf.createInteger((int)Math.round(value));
			else
				return tf.createLength((float)value);
		} else if (round)
		    return tf.createInteger((int)Math.round(value));
		else
			return length;
	}

	private <T extends CSSProperty> boolean genericOneIdentOrDotPattern(
			Class<T> type, T dotPatternIdentification, Declaration d,
			Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		Term<?> term = d.get(0);
		return genericTermIdent(type, term, ALLOW_INH, d.getProperty(), properties)
			|| genericTermDotPattern(
				term, dotPatternIdentification, d.getProperty(), properties, values);
	}

	private boolean genericTermDotPattern(Term<?> term, CSSProperty dotPatternIdentification,
			String propertyName, Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		try {
			if (TermIdent.class.isInstance(term)) {
				TermDotPattern value = TermDotPattern.createDotPattern((TermIdent)term);
				properties.put(propertyName, dotPatternIdentification);
				values.put(propertyName, value);
				return true;
			}
		} catch (Exception e) {
		}
		return false;
	}

	private <T extends CSSProperty> boolean genericOneIdentOrIdentifier(
			Class<T> type, T identifierIdentification, boolean sanify,
			Declaration d, Map<String, CSSProperty> properties,
			Map<String, Term<?>> values) {
		if (d.size() != 1)
			return false;
		return genericTermIdent(type, d.get(0), ALLOW_INH, d.getProperty(),
				properties)
				|| (genericTerm(TermIdent.class, d.get(0), d.getProperty(),
						identifierIdentification, sanify, properties, values)
					&& !((TermIdent)d.get(0)).getValue().startsWith("-"));
	}

	/****************************************************************
	 * REPEATER CLASSES
	 ****************************************************************/

	private final class MarginRepeater extends Repeater {

		public MarginRepeater() {
			super(4, css);
			type = Margin.class;
			names.add("margin-top");
			names.add("margin-right");
			names.add("margin-bottom");
			names.add("margin-left");
		}

		protected boolean operation(int i,
		                            Map<String,CSSProperty> properties,
		                            Map<String,Term<?>> values,
		                            MediaSpec medium) {
			boolean horizontal = (i == 1 || i == 3);
			return genericTermIdent(type, terms.get(i), ALLOW_INH, names.get(i), properties)
				|| genericTerm(TermInteger.class, terms.get(i), names.get(i), Margin.length,
				               false, properties, values)
				|| (horizontal
					? genericHorizontalLength(terms.get(i), names.get(i), Margin.length,
					                          false, true, properties, values, medium)
					: genericVerticalLength(terms.get(i), names.get(i), Margin.length,
					                        false, true, properties, values, medium));
		}
	}

	private final class PaddingRepeater extends Repeater {

		public PaddingRepeater() {
			super(4, css);
			type = Padding.class;
			names.add("padding-top");
			names.add("padding-right");
			names.add("padding-bottom");
			names.add("padding-left");
		}

		protected boolean operation(int i,
		                            Map<String,CSSProperty> properties,
		                            Map<String,Term<?>> values,
		                            MediaSpec medium) {
			boolean horizontal = (i == 1 || i == 3);
			return genericTermIdent(type, terms.get(i), ALLOW_INH, names.get(i), properties)
				|| genericTerm(TermInteger.class, terms.get(i), names.get(i), Padding.length,
				               false, properties, values)
				|| (horizontal
					? genericHorizontalLength(terms.get(i), names.get(i), Padding.length,
					                          false, true, properties, values, medium)
					: genericVerticalLength(terms.get(i), names.get(i), Padding.length,
					                        false, true, properties, values, medium));
		}
	}

	private final class BorderStyleRepeater extends Repeater {

		private final boolean allowDotPatterns;

		public BorderStyleRepeater(boolean allowDotPatterns) {
			super(4, css);
			this.type = BorderStyle.class;
			names.add("border-top-style");
			names.add("border-right-style");
			names.add("border-bottom-style");
			names.add("border-left-style");
			this.allowDotPatterns = allowDotPatterns;
		}

		@Override
		protected boolean operation(int i, Map<String, CSSProperty> properties,
		                            Map<String, Term<?>> values, MediaSpec medium) {
			Term<?> term = terms.get(i);
			String propertyName = names.get(i);
			boolean rv = false;
			if (genericTermIdent(type, term, ALLOW_INH, propertyName, properties))
				rv = true;
			if (allowShorthandProperties && allowDotPatterns) {
				String borderPatternName = propertyName.replace("style", "pattern");
				if (genericTermIdent(
				        BorderPattern.class, term, ALLOW_INH, borderPatternName, properties)
				    || genericTermDotPattern(
				           term, BorderPattern.dot_pattern, borderPatternName,
				           properties, values))
					rv = true;
			}
			return rv;
		}
	}

	private final class BorderAlignRepeater extends Repeater {

		public BorderAlignRepeater() {
			super(4, css);
			this.type = BorderAlign.class;
			names.add("border-top-align");
			names.add("border-right-align");
			names.add("border-bottom-align");
			names.add("border-left-align");
		}

		@Override
		protected boolean operation(int i, Map<String, CSSProperty> properties,
		                            Map<String, Term<?>> values, MediaSpec medium) {
			return genericTermIdent(BorderAlign.class, terms.get(i), ALLOW_INH, names.get(i),
			                        properties);
		}
	}

	private final class BorderWidthRepeater extends Repeater {

		public BorderWidthRepeater() {
			super(4, css);
			this.type = BorderWidth.class;
			names.add("border-top-width");
			names.add("border-right-width");
			names.add("border-bottom-width");
			names.add("border-left-width");
		}

		@Override
		protected boolean operation(int i, Map<String, CSSProperty> properties,
		                            Map<String, Term<?>> values, MediaSpec medium) {
			boolean horizontal = (i == 1 || i == 3);
			return genericTermIdent(type, terms.get(i), ALLOW_INH, names.get(i), properties)
				|| genericTerm(TermInteger.class, terms.get(i), names.get(i), BorderWidth.length,
				               false, properties, values)
				|| (horizontal
					? genericHorizontalLength(terms.get(i), names.get(i), BorderWidth.length,
					                          false, true, properties, values, medium)
					: genericVerticalLength(terms.get(i), names.get(i), BorderWidth.length,
					                        false, true, properties, values, medium));
		}
	}

	private final class BorderPatternRepeater extends Repeater {

		public BorderPatternRepeater() {
			super(4, css);
			this.type = BorderPattern.class;
			names.add("border-top-pattern");
			names.add("border-right-pattern");
			names.add("border-bottom-pattern");
			names.add("border-left-pattern");
		}

		@Override
		protected boolean operation(int i, Map<String, CSSProperty> properties,
		                            Map<String, Term<?>> values, MediaSpec medium) {
			Term<?> term = terms.get(i);
			String propertyName = names.get(i);
			if (genericTermIdent(type, term, ALLOW_INH, propertyName, properties)) {
				values.remove(propertyName);
				return true;
			} else
				return genericTermDotPattern(
					term, BorderPattern.dot_pattern, propertyName, properties, values);
		}
	}

	/****************************************************************
	 * VARIATOR CLASSES
	 ****************************************************************/

	private final class BorderVariator extends Variator {

		public static final int WIDTH = 0;
		public static final int STYLE = 1;
		public static final int ALIGN = 2;

		private final List<Repeater> repeaters;
		private final Repeater patternRepeater;

		public BorderVariator() {
			super(3, css);
			types.add(BorderWidth.class);
			types.add(BorderStyle.class);
			types.add(BorderAlign.class);
			repeaters = new ArrayList<Repeater>(variants);
			repeaters.add(new BorderWidthRepeater());
			repeaters.add(new BorderStyleRepeater(false));
			repeaters.add(new BorderAlignRepeater());
			patternRepeater = new BorderPatternRepeater();
		}

		@Override
		protected boolean variant(int variant, IntegerRef iteration,
		                          Map<String, CSSProperty> properties, Map<String, Term<?>> values,
		                          MediaSpec medium) {
			int i = iteration.get();
			Term<?> term = terms.get(i);
			Repeater r;
			switch (variant) {
			case WIDTH:
			case STYLE:
			case ALIGN:
				r = repeaters.get(variant);
				r.assignTerms(term, term, term, term);
				return r.repeat(properties, values, medium);
			default:
				return false;
			}
		}

		@Override
		protected boolean checkInherit(int variant, Term<?> term, Map<String, CSSProperty> properties) {
			if (!(term instanceof TermIdent)
			    || !CSSProperty.INHERIT_KEYWORD.equalsIgnoreCase(((TermIdent) term).getValue())) {
				return false;
			}
			if (variant == ALL_VARIANTS) {
				for (int i = 0; i < variants; i++) {
					Repeater r = repeaters.get(i);
					r.assignTerms(term, term, term, term);
					r.repeat(properties, null);
				}
				return true;
			}
			Repeater r = repeaters.get(variant);
			r.assignTerms(term, term, term, term);
			r.repeat(properties, null);
			return true;
		}

		@Override
		public void assignDefaults(Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
			for (Repeater r : repeaters)
				r.assignDefaults(properties, values);
			patternRepeater.assignDefaults(properties, values);
		}

		private Declaration d = null;

		@Override
		public void assignTermsFromDeclaration(Declaration d) {
			super.assignTermsFromDeclaration(d);
			this.d = d;
		}

		@Override
		public boolean vary(Map<String, CSSProperty> properties, Map<String, Term<?>> values,
		                    MediaSpec medium) {
			boolean rv = false;
			if (super.vary(properties, values, medium))
				rv = true;
			if (d != null && (d.size() == 1 || !rv))
				if (patternRepeater.repeatOverFourTermDeclaration(d, properties, values))
					rv = true;
			return rv;
		}
	}

	private final class BorderSideVariator extends Variator {

		public static final int ALIGN = 0;
		public static final int STYLE = 1;
		public static final int WIDTH = 2;

		private final String borderPatternName;
		private final boolean horizontal;

		public BorderSideVariator(String side) {
			super(3, css);
			names.add("border-" + side + "-align");
			types.add(BorderAlign.class);
			names.add("border-" + side + "-style");
			types.add(BorderStyle.class);
			names.add("border-" + side + "-width");
			types.add(BorderWidth.class);
			borderPatternName = "border-" + side + "-pattern";
			horizontal = "left".equals(side) || "right".equals(side);
		}

		@Override
		public void assignDefaults(Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
			super.assignDefaults(properties, values);
			assignDefault(borderPatternName, properties, values);
		}

		@Override
		protected boolean variant(int variant, IntegerRef iteration,
		                          Map<String, CSSProperty> properties, Map<String, Term<?>> values,
		                          MediaSpec medium) {
			int i = iteration.get();
			switch (variant) {
			case WIDTH:
				return genericTermIdent(types.get(variant), terms.get(i), AVOID_INH, names.get(variant),
				                        properties)
					|| genericTerm(TermInteger.class, terms.get(i), names.get(variant), BorderWidth.length,
					               false, properties, values)
					|| (horizontal
						? genericHorizontalLength(terms.get(i), names.get(i), BorderWidth.length,
						                          false, true, properties, values, medium)
						: genericVerticalLength(terms.get(i), names.get(i), BorderWidth.length,
						                        false, true, properties, values, medium));
			case ALIGN:
			case STYLE:
				return genericTermIdent(types.get(variant), terms.get(i), AVOID_INH, names.get(variant),
				                        properties);
			default:
				return false;
			}
		}

		@Override
		public boolean vary(Map<String, CSSProperty> properties, Map<String, Term<?>> values,
		                    MediaSpec medium) {
			boolean rv = false;
			if (super.vary(properties, values, medium))
				rv = true;
			if (terms.size() == 1) {
				Term<?> t = terms.get(0);
				if (genericTermIdent(BorderPattern.class, t, ALLOW_INH, borderPatternName, properties)
				    || genericTermDotPattern(
				           t, BorderPattern.dot_pattern, borderPatternName, properties, values))
					rv = true;
			}
			return rv;
		}
	}

	private final void assignDefault(String propertyName, Map<String, CSSProperty> properties, Map<String, Term<?>> values) {
		CSSProperty dp = css.getDefaultProperty(propertyName);
		if (dp != null)
			properties.put(propertyName, dp);
		Term<?> dv = css.getDefaultValue(propertyName);
		if (dv != null)
			values.put(propertyName, dv);
	}
	
	///////////////////////////////////////////////////////////////
	// SupportedCSS
	///////////////////////////////////////////////////////////////

	@Override
	public boolean isSupportedMedia(String media) {
		return css.isSupportedMedia(media);
	}
	@Override
	public final boolean isSupportedCSSProperty(String property) {
		return css.isSupportedCSSProperty(property);
	}
	@Override
	public final CSSProperty getDefaultProperty(String property) {
		return css.getDefaultProperty(property);
	}
	@Override
	public final Term<?> getDefaultValue(String property) {
		return css.getDefaultValue(property);
	}
	@Override
	public final int getTotalProperties() {
		return css.getTotalProperties();
	}
	@Override
	public final Set<String> getDefinedPropertyNames() {
		return css.getDefinedPropertyNames();
	}
	@Override
	public String getRandomPropertyName() {
		return css.getRandomPropertyName();
	}
	@Override
	public int getOrdinal(String propertyName) {
		return css.getOrdinal(propertyName);
	}
	@Override
	public String getPropertyName(int o) {
		return css.getPropertyName(o);
	}
}

class SupportedCSSImpl implements SupportedCSS {

	private static Logger log = LoggerFactory.getLogger(SupportedBrailleCSS.class);

	private static final TermFactory tf = CSSFactory.getTermFactory();

	private static final CSSProperty DEFAULT_UA_TEXT_ALIGN = TextAlign.LEFT;
	private static final Term<?> DEFAULT_UA_TEXT_IDENT = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_MARGIN = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_PADDING = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_BORDER_WIDTH = tf.createInteger(1);
	private static final Term<?> DEFAULT_UA_ORPHANS = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_WIDOWS = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_LINE_HEIGHT = tf.createInteger(1);
	private static final Term<?> DEFAULT_UA_LETTER_SPACING = tf.createInteger(0);
	private static final Term<?> DEFAULT_UA_WORD_SPACING = tf.createInteger(1);

	private final int TOTAL_SUPPORTED_DECLARATIONS;

	private Set<String> supportedCSSproperties;
	private Map<String, CSSProperty> defaultCSSproperties;
	private Map<String, Term<?>> defaultCSSvalues;
	private Map<String, Integer> ordinals;
	private Map<Integer, String> ordinalsRev;

	SupportedCSSImpl(boolean allowComponentProperties, boolean allowShorthandProperties,
	                 String prefix, Collection<BrailleCSSExtension> extensions) {
		this.TOTAL_SUPPORTED_DECLARATIONS = 71 + 2 * extensions.stream().mapToInt(BrailleCSSExtension::getTotalProperties).sum();
		this.setSupportedCSS(allowComponentProperties, allowShorthandProperties, prefix, extensions);
		this.setOridinals();
	}

	@Override
	public boolean isSupportedMedia(String media) {
		if (media == null)
			return false;
		return media.toLowerCase().equals("embossed");
	}

	@Override
	public final boolean isSupportedCSSProperty(String property) {
		if (supportedCSSproperties.contains(property))
			return true;
		else {
			if (defaultCSSproperties.containsKey(property))
				log.info("Shorthand or component property not supported: {}");
			return false; }
	}

	@Override
	public final CSSProperty getDefaultProperty(String property) {
		CSSProperty value = defaultCSSproperties.get(property);
		log.debug("Asked for property {}'s default value: {}", property, value);
		return value;
	}

	@Override
	public final Term<?> getDefaultValue(String property) {
		return defaultCSSvalues.get(property);
	}

	@Override
	public final int getTotalProperties() {
		return defaultCSSproperties.size();
	}

	@Override
	public final Set<String> getDefinedPropertyNames() {
		return defaultCSSproperties.keySet();
	}

	@Override
	public String getRandomPropertyName() {
		final Random generator = new Random();
		int o = generator.nextInt(getTotalProperties());
		return getPropertyName(o);
	}

	@Override
	public int getOrdinal(String propertyName) {
		Integer i = ordinals.get(propertyName);
		return (i == null) ? -1 : i.intValue();
	}

	@Override
	public String getPropertyName(int o) {
		return ordinalsRev.get(o);
	}

	private void setProperty(String name, CSSProperty defaultProperty) {
		setProperty(name, true, defaultProperty, null);
	}

	private void setProperty(String name, boolean allow, CSSProperty defaultProperty) {
		setProperty(name, allow, defaultProperty, null);
	}

	private void setProperty(String name, CSSProperty defaultProperty, Term<?> defaultValue) {
		setProperty(name, true, defaultProperty, defaultValue);
	}

	private void setProperty(String name, boolean allow, CSSProperty defaultProperty, Term<?> defaultValue) {
		if (allow)
			supportedCSSproperties.add(name);
		if (defaultProperty != null)
			defaultCSSproperties.put(name, defaultProperty);
		if (defaultValue != null)
			defaultCSSvalues.put(name, defaultValue);
	}

	private void setSupportedCSS(boolean allowComponentProperties, boolean allowShorthandProperties,
	                             String prefix, Collection<BrailleCSSExtension> extensions) {

		supportedCSSproperties = new HashSet<String>(TOTAL_SUPPORTED_DECLARATIONS, 1.0f);
		defaultCSSproperties = new HashMap<String, CSSProperty>(TOTAL_SUPPORTED_DECLARATIONS, 1.0f);
		defaultCSSvalues = new HashMap<String, Term<?>>(TOTAL_SUPPORTED_DECLARATIONS, 1.0f);;

		// text spacing
		setProperty("text-align", DEFAULT_UA_TEXT_ALIGN);
		setProperty("text-indent", TextIndent.length, DEFAULT_UA_TEXT_IDENT);
		setProperty("line-height", LineHeight.length, DEFAULT_UA_LINE_HEIGHT);

		// layout box
		setProperty("left", AbsoluteMargin.AUTO);
		setProperty("right", AbsoluteMargin.AUTO);

		setProperty("margin-top", Margin.length, DEFAULT_UA_MARGIN);
		setProperty("margin-right", Margin.length, DEFAULT_UA_MARGIN);
		setProperty("margin-bottom", Margin.length, DEFAULT_UA_MARGIN);
		setProperty("margin-left", Margin.length, DEFAULT_UA_MARGIN);
		setProperty("margin", allowShorthandProperties, Margin.component_values);

		setProperty("padding-top", Padding.length, DEFAULT_UA_PADDING);
		setProperty("padding-right", Padding.length, DEFAULT_UA_PADDING);
		setProperty("padding-bottom", Padding.length, DEFAULT_UA_PADDING);
		setProperty("padding-left", Padding.length, DEFAULT_UA_PADDING);
		setProperty("padding", allowShorthandProperties, Padding.component_values);

		setProperty("border-top-pattern", allowComponentProperties, BorderPattern.NONE);
		setProperty("border-right-pattern", allowComponentProperties, BorderPattern.NONE);
		setProperty("border-bottom-pattern", allowComponentProperties, BorderPattern.NONE);
		setProperty("border-left-pattern", allowComponentProperties, BorderPattern.NONE);
		setProperty("border-pattern", allowShorthandProperties, BorderPattern.NONE);

		setProperty("border-top-style", allowComponentProperties, BorderStyle.NONE);
		setProperty("border-right-style", allowComponentProperties, BorderStyle.NONE);
		setProperty("border-bottom-style", allowComponentProperties, BorderStyle.NONE);
		setProperty("border-left-style", allowComponentProperties, BorderStyle.NONE);
		setProperty("border-style", allowShorthandProperties, BorderStyle.component_values);

		setProperty("border-top-width", allowComponentProperties, BorderWidth.length, DEFAULT_UA_BORDER_WIDTH);
		setProperty("border-right-width", allowComponentProperties, BorderWidth.length, DEFAULT_UA_BORDER_WIDTH);
		setProperty("border-bottom-width", allowComponentProperties, BorderWidth.length, DEFAULT_UA_BORDER_WIDTH);
		setProperty("border-left-width", allowComponentProperties, BorderWidth.length, DEFAULT_UA_BORDER_WIDTH);
		setProperty("border-width", allowShorthandProperties, BorderWidth.component_values);

		setProperty("border-top-align", allowComponentProperties, BorderAlign.CENTER);
		setProperty("border-right-align", allowComponentProperties, BorderAlign.CENTER);
		setProperty("border-bottom-align", allowComponentProperties, BorderAlign.CENTER);
		setProperty("border-left-align", allowComponentProperties, BorderAlign.CENTER);
		setProperty("border-align", allowShorthandProperties, BorderAlign.component_values);

		setProperty("border-top", allowShorthandProperties, Border.component_values);
		setProperty("border-right", allowShorthandProperties, Border.component_values);
		setProperty("border-bottom", allowShorthandProperties, Border.component_values);
		setProperty("border-left", allowShorthandProperties, Border.component_values);
		setProperty("border", allowShorthandProperties, Border.component_values);

		// positioning
		setProperty("display", Display.INLINE);

		// elements
		setProperty("list-style-type", ListStyleType.NONE);
		setProperty("list-style", allowShorthandProperties, ListStyleType.NONE);

		// @page rule
		setProperty("size", Size.AUTO);

		// paged
		setProperty("page", Page.AUTO);
		setProperty("page-break-before", PageBreak.AUTO);
		setProperty("page-break-after", PageBreak.AUTO);
		setProperty("page-break-inside", PageBreakInside.AUTO);
		setProperty("orphans", Orphans.integer, DEFAULT_UA_ORPHANS);
		setProperty("widows", Widows.integer, DEFAULT_UA_WIDOWS);

		// @footnotes rule
		setProperty("max-height", MaxHeight.NONE);

		// @volume rule
		setProperty("min-length", MinLength.AUTO);
		setProperty("max-length", MaxLength.AUTO);

		// volume breaking
		setProperty("volume-break-before", VolumeBreak.AUTO);
		setProperty("volume-break-after", VolumeBreak.AUTO);
		setProperty("volume-break-inside", VolumeBreakInside.AUTO);

		// tables
		setProperty("render-table-by", RenderTableBy.AUTO);
		setProperty("table-header-policy", TableHeaderPolicy.ONCE);

		// misc
		setProperty("counter-reset", CounterReset.NONE);
		setProperty("counter-set", CounterSet.NONE);
		setProperty("counter-increment", CounterIncrement.NONE);
		setProperty("string-set", StringSet.NONE);
		setProperty("content", Content.NONE);
		setProperty("text-transform", TextTransform.AUTO);
		setProperty("braille-charset", BrailleCharset.UNICODE);
		setProperty("white-space", WhiteSpace.NORMAL);
		setProperty("hyphenate-character", HyphenateCharacter.AUTO);
		setProperty("hyphens", Hyphens.MANUAL);
		setProperty("letter-spacing", LetterSpacing.length, DEFAULT_UA_LETTER_SPACING);
		setProperty("word-spacing", WordSpacing.length, DEFAULT_UA_WORD_SPACING);
		setProperty("flow", Flow.NORMAL);

		// vendor extensions
		for (BrailleCSSExtension x : extensions)
			for (String p : x.getDefinedPropertyNames())
				// p includes prefix
				setProperty(p, x.getDefaultProperty(p), x.getDefaultValue(p));
	}

	private void setOridinals() {
		Map<String, Integer> ords = new HashMap<String, Integer>(getTotalProperties(), 1.0f);
		Map<Integer, String> ordsRev = new HashMap<Integer, String>(getTotalProperties(), 1.0f);
		int i = 0;
		for (String key : defaultCSSproperties.keySet()) {
			ords.put(key, i);
			ordsRev.put(i, key);
			i++;
		}
		this.ordinals = ords;
		this.ordinalsRev = ordsRev;
	}
}
