package org.daisy.braille.css;

import java.util.AbstractList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.MediaQueryList;
import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.SourceLocator;
import cz.vutbr.web.css.StyleSheet.Origin;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.csskit.OutputUtil;
import cz.vutbr.web.csskit.TermIdentImpl;
import cz.vutbr.web.domassign.SingleMapNodeData;

import org.daisy.braille.css.SimpleInlineStyle.Quadruple;

public class PropertyValue extends AbstractList<Term<?>> implements Cloneable, Declaration {
	
	private final String propertyName;
	protected Quadruple propertyValue; // not final for clone()
	SupportedBrailleCSS css; // not final for clone()
	private CSSProperty property; // not final for clone()
	private Term<?> value; // not final for clone()
	protected Term<?> declaration; // not final for clone()
	private Declaration sourceDeclaration; // not final for clone()
	
	public PropertyValue(String propertyName,
	                     final CSSProperty property,
	                     final Term<?> value,
	                     final Declaration sourceDeclaration,
	                     SupportedBrailleCSS css) {
		this(propertyName, new SingleMapNodeData.Quadruple(css, propertyName) {{
			curProp = property;
			curValue = value;
			curSource = sourceDeclaration;
		}}, css);
	}
	
	public PropertyValue(PropertyValue propertyValue) {
		this(propertyValue.propertyName, propertyValue.propertyValue, propertyValue.css);
	}
	
	PropertyValue(String propertyName, SingleMapNodeData.Quadruple propertyValue, SupportedBrailleCSS css) {
		if (propertyValue.isEmpty())
			throw new IllegalArgumentException();
		this.propertyName = propertyName;
		if (propertyValue instanceof Quadruple)
			this.propertyValue = (Quadruple)propertyValue;
		else
			this.propertyValue = new Quadruple(propertyName,
			                                   propertyValue.getProperty(true),
			                                   propertyValue.getValue(true),
			                                   propertyValue.getSourceDeclaration(true),
			                                   css);
		this.css = css;
		init();
	}

	// called from constructor and from clone()
	private void init() {
		property = propertyValue.getProperty(true);
		value = propertyValue.getValue(true);
		sourceDeclaration = propertyValue.getSourceDeclaration(true);
		if (value != null)
			declaration = value;
		else
			// repeater and/or variator was applied
			declaration = new UnmodifiableTermIdent(new TermIdentImpl(){}.setValue(property.toString()));
	}
	
	/**
	 * {@link SupportedBrailleCSS} instance that was used to create this {@link PropertyValue}
	 */
	public SupportedBrailleCSS getSupportedBrailleCSS() {
		return css;
	}

	public CSSProperty getCSSProperty() {
		return property;
	}
	
	/**
	 * Returned object is not immutable.
	 */
	public Term<?> getValue() {
		return value;
	}

	/**
	 * Returned object can be assumed to be immutable.
	 */
	public Declaration getSourceDeclaration() {
		return sourceDeclaration;
	}
	
	/**
	 * Returns <code>null</code> if the property is unknown.
	 */
	public PropertyValue getDefault() {
		SingleMapNodeData.Quadruple q = propertyValue.getDefault();
		if (q == propertyValue)
			return this;
		else if (q.isEmpty())
			// unknown property
			return null;
		else
			return new PropertyValue(propertyName, q, css);
	}
	
	private boolean concretizedInherit = false;
	private boolean concretizedInitial = false;
	
	/**
	 * Does not mutate the object. Returns a new object if needed.
	 */
	public PropertyValue concretize(boolean concretizeInherit, boolean concretizeInitial) {
		if ((concretizedInherit || !concretizeInherit) && (concretizedInitial || !concretizeInitial))
			return this;
		else {
			Quadruple q = (Quadruple)propertyValue.clone();
			q.concretize(concretizeInherit, concretizeInitial);
			PropertyValue concretized = new PropertyValue(propertyName, q, css);
			concretized.concretizedInherit = concretizeInherit;
			concretized.concretizedInitial = concretizeInitial;
			return concretized;
		}
	}

	private boolean inherited = false;
	
	/**
	 * Does not mutate the object. Returns a new object if needed.
	 */
	public PropertyValue inheritFrom(PropertyValue parent) {
		if (inherited)
			throw new UnsupportedOperationException("Can not inherit from more than one parent style");
		else if (concretizedInherit)
			throw new UnsupportedOperationException("Can not inherit from a parent style: 'inherit' values were already concretized.");
		Quadruple q = (Quadruple)propertyValue.clone();
		q.inheritFrom(parent.concretize(true, false).propertyValue);
		q.concretize(true, false);
		PropertyValue inherited = new PropertyValue(propertyName, q, css);
		inherited.inherited = inherited.concretizedInherit = true;
		return inherited;
	}
	
	/* ===== Declaration ===== */
	
	@Override
	public String getProperty() {
		return propertyName;
	}
	
	@Override
	public boolean isImportant() {
		return sourceDeclaration != null ? sourceDeclaration.isImportant() : false;
	}
	
	@Override
	public SourceLocator getSource() {
		return sourceDeclaration != null ? sourceDeclaration.getSource() : null;
	}
	
	@Override
	public Origin getOrigin() {
		return sourceDeclaration != null ? sourceDeclaration.getOrigin() : null;
	}
	
	@Override
	public MediaQueryList getMediaQueries() {
		return sourceDeclaration != null ? sourceDeclaration.getMediaQueries() : null;
	}

	@Override public void setProperty(String p) { throw new UnsupportedOperationException("immutable"); }
	@Override public void setImportant(boolean i) { throw new UnsupportedOperationException("immutable"); }
	@Override public void setSource(SourceLocator sl) { throw new UnsupportedOperationException("immutable"); }
	@Override public void setOrigin(Origin o) { throw new UnsupportedOperationException("immutable"); }
	@Override public void setMediaQueries(MediaQueryList m) { throw new UnsupportedOperationException("immutable"); }
	
	// List<Term<?>>
	
	@Override
	public int size() {
		return 1;
	}
	
	@Override
	public Term<?> get(int i) {
		return i == 0 ? declaration : null;
	}
	
	// Rule<Term<?>>
	
	@Override
	public List<Term<?>> asList() {
		return this;
	}
	
	@Override public Rule<Term<?>> replaceAll(List<Term<?>> replacement) { throw new UnsupportedOperationException("immutable"); }
	@Override public Rule<Term<?>> unlock() { throw new UnsupportedOperationException("immutable"); }
	
	// PrettyOutput
	
	@Override
	public String toString(int depth) {
		StringBuilder s = new StringBuilder();
		s = OutputUtil.appendTimes(s, OutputUtil.DEPTH_DELIM, depth);
		s.append(propertyName);
		s.append(OutputUtil.PROPERTY_OPENING);
		s.append(Term.serializeTermList(this));
		return s.toString();
	}
	
	// Comparable<Declaration>
	
	@Override
	public int compareTo(Declaration o) {
		if (this.isImportant() && !o.isImportant())
			return 1;
		else if (o.isImportant() && !this.isImportant())
			return -1;
		return 0;
	}
	
	/* ============================= */
	
	@Override
	public PropertyValue clone() {
		PropertyValue clone; {
			try {
				clone = (PropertyValue)super.clone(); }
			catch (CloneNotSupportedException e) {
				throw new InternalError("coding error"); }}
		clone.propertyValue = (Quadruple)propertyValue.clone();
		clone.init();
		return clone;
	}
	
	public PropertyValue mutableClone() {
		PropertyValue clone; {
			try {
				clone = (PropertyValue)super.clone(); }
			catch (CloneNotSupportedException e) {
				throw new InternalError("coding error"); }}
		clone.propertyValue = propertyValue.mutableClone();
		clone.init();
		return clone;
	}
	
	@Override
	public String toString() {
		return toString(0);
	}

	/* ============================= */
	
	public static PropertyValue parse(String property, String value) {
		return parse(SimpleInlineStyle.defaultParserFactory.parseDeclaration(property + ":" + value));
	}
	
	public static PropertyValue parse(final Declaration declaration) {
		final Map<String,CSSProperty> properties = new HashMap<String,CSSProperty>();
		final Map<String,Term<?>> terms = new HashMap<String,Term<?>>();
		if (!SimpleInlineStyle.defaultCSS.parseDeclaration(declaration, properties, terms))
			return null;
		final String propertyName = declaration.getProperty();
		return new PropertyValue(
			propertyName,
			properties.get(propertyName),
			terms.get(propertyName),
			declaration,
			SimpleInlineStyle.defaultCSS);
	}
}
