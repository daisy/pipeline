package org.daisy.braille.css;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.daisy.braille.css.BrailleCSSProperty.Content;
import org.daisy.braille.css.BrailleCSSProperty.StringSet;
import org.daisy.braille.css.BrailleCSSProperty.TextTransform;

import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.NodeData;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.domassign.SingleMapNodeData;

public class SimpleInlineStyle extends SingleMapNodeData implements NodeData, Cloneable, Iterable<PropertyValue> {
	
	final static SupportedBrailleCSS defaultCSS = new SupportedBrailleCSS(true, false);
	final static BrailleCSSParserFactory defaultParserFactory = new BrailleCSSParserFactory();
	
	public static final SimpleInlineStyle EMPTY = new SimpleInlineStyle((List<Declaration>)null);
	
	private SupportedBrailleCSS css; // not final for clone
	
	public SimpleInlineStyle(String style) {
		this(style, null);
	}
	
	/**
	 * @param parentStyle if a parent style is provided (not <code>null</code>), all <a
	 *                    href="https://www.w3.org/TR/CSS2/cascade.html#inheritance">inherited</a>
	 *                    properties are included, and all "<a
	 *                    href="https://www.w3.org/TR/CSS2/cascade.html#value-def-inherit
	 *                    >inherit</a>" values are concretized. If no parent style is provided,
	 *                    nothing gets inherited or concretized.
	 */
	public SimpleInlineStyle(String style, SimpleInlineStyle parentStyle) {
		this(
			(style != null && !"".equals(style)) ? defaultParserFactory.parseSimpleInlineStyle(style) : (List<Declaration>)null,
			parentStyle);
	}
	
	public SimpleInlineStyle(Iterable<? extends Declaration> declarations) {
		this(declarations, null);
	}
	
	public SimpleInlineStyle(Iterable<? extends Declaration> declarations, SimpleInlineStyle parentStyle) {
		this(declarations, parentStyle, null);
	}
	
	/**
	 * @param css {@link SupportedBrailleCSS} to be used to process declarations that are not {@link
	 *            PropertyValue} instances. If non-{@code null}, assert that declarations that are
	 *            {@link PropertyValue} were created using the given {@link SupportedBrailleCSS}. If
	 *            {@code null}, assert that all {@link PropertyValue} declarations were created with
	 *            the same {@link SupportedBrailleCSS}.
	 * @throws IllegalArgumentException if a parent style or declaration is provided that is not
	 *                                  compatible with the provided {@code SupportedBrailleCSS}
	 */
	public SimpleInlineStyle(Iterable<? extends Declaration> declarations, SimpleInlineStyle parentStyle, SupportedBrailleCSS css) {
		super(css == null ? defaultCSS : css,
		      css == null ? defaultCSS : css);
		if (declarations != null) {
			for (Declaration d : declarations) {
				if (!(d instanceof PropertyValue)) {
					if (css == null)
						css = defaultCSS;
					super.push(d);
				}
			}
			for (Declaration d : declarations) {
				if (d instanceof PropertyValue) {
					PropertyValue v = (PropertyValue)d;
					if (css == null)
						css = v.css;
					if (v.css.equals(css))
						map.put(v.getProperty(), v.propertyValue);
					else 
						throw new IllegalArgumentException();
				}
			}
		}
		if (parentStyle != null) {
			if (declarations != null)
				for (Declaration _d : declarations)
					for (PropertyValue dd : parentStyle) {
						if (!css.equals(dd.css))
							throw new IllegalArgumentException();
						break; }
			super.inheritFrom(parentStyle.concretize());
			super.concretize(true, true);
			inherited = concretizedInherit = concretizedInitial = true;
			if (css == null)
				css = parentStyle.css;
		} else {
			super.concretize(false, true);
			concretizedInitial = true;
		}
		this.css = css;
	}

	/**
	 * Only properties of the provided {@code nodeData} itself are included. {@link
	 * NodeData#inheritFrom} and {@link NodeData#concretize} are assumed to have been called on it
	 * if desired.
	 */
	public SimpleInlineStyle(NodeData nodeData, SupportedBrailleCSS css) {
		super(css == null ? defaultCSS : css,
		      css == null ? defaultCSS : css);
		if (css == null)
			css = defaultCSS;
		for (String propertyName : nodeData.getPropertyNames())
			map.put(propertyName, new Quadruple(propertyName,
			                                    nodeData.getProperty(propertyName, false),
			                                    nodeData.getValue(propertyName, false),
			                                    nodeData.getSourceDeclaration(propertyName, false),
			                                    css));
		super.concretize(false, true);
		concretizedInitial = true;
		this.css = css;
	}

	public Term<?> getValue(String name) {
		return getValue(name, true);
	}
	
	public void removeProperty(String name) {
		map.remove(name);
	}
	
	public boolean isEmpty() {
		return map.isEmpty();
	}
	
	public int size() {
		return map.size();
	}
	
	public Iterator<PropertyValue> iterator() {
		return new Iterator<PropertyValue>() {
			Iterator<String> props = SimpleInlineStyle.this.map.keySet().iterator();
			public boolean hasNext() {
				return props.hasNext();
			}
			public PropertyValue next() {
				return SimpleInlineStyle.this.get(props.next());
			}
			public void remove() {
				props.remove();
			}
		};
	}
	
	public PropertyValue get(String property) {
		SingleMapNodeData.Quadruple q = map.get(property);
		if (q == null)
			return null;
		if (css == null)
			throw new IllegalStateException(); // can not happen
		return new PropertyValue(property, q, css);
	}

	public PropertyValue getOrDefault(String property) {
		PropertyValue d = get(property);
		if (d == null && css != null) {
			return new PropertyValue(
				property,
				css.getDefaultProperty(property),
				css.getDefaultValue(property),
				null,
				css);
		}
		return d;
	}

	@Override
	public String toString() {
		return Declaration.serializeDeclarationList(this, "; ");
	}

	@Override
	public final boolean equals(Object other) {
		if (other instanceof SimpleInlineStyle) {
			SimpleInlineStyle that = (SimpleInlineStyle)other;
			Set<String> keys = map.keySet();
			if (!keys.equals(that.map.keySet()))
				return false;
			if (!isEmpty() && css != that.css)
				return false;
			for (String key : keys) {
				Term<?> value = getValue(key);
				if ((value == null && that.getValue(key) != null)
				    || (value != null && !value.equals(that.getValue(key))))
					return false;
				CSSProperty prop = getProperty(key);
				if ((prop == null && that.getProperty(key) != null)
				    || (prop != null && !prop.equals(that.getProperty(key))))
					return false;
			}
			return true;
		}
		return false;
	}
	
	private boolean concretizedInherit = false;
	private boolean concretizedInitial = false;

	@Override
	public SimpleInlineStyle concretize() {
		return (SimpleInlineStyle)super.concretize();
	}

	@Override
	public SimpleInlineStyle concretize(boolean concretizeInherit, boolean concretizeInitial) {
		if ((concretizedInherit || !concretizeInherit) && (concretizedInitial || !concretizeInitial))
			return this;
		else {
			SimpleInlineStyle copy = (SimpleInlineStyle)clone();
			copy.noCopyConcretize(concretizeInherit, concretizeInitial);
			return copy;
		}
	}
	
	private void noCopyConcretize(boolean concretizeInherit, boolean concretizeInitial) {
		super.concretize(concretizeInherit, concretizeInitial);
		concretizedInherit = concretizeInherit;
		concretizedInitial = concretizeInitial;
	}

	private boolean inherited = false;
	
	@Override
	public SimpleInlineStyle inheritFrom(NodeData parent) throws ClassCastException {
		if (inherited)
			throw new UnsupportedOperationException("Can not inherit from more than one parent style");
		else if (concretizedInherit)
			throw new UnsupportedOperationException("Can not inherit from a parent style: 'inherit' values were already concretized.");
		else if (!(parent instanceof SimpleInlineStyle))
			throw new UnsupportedOperationException("Can only inherit from another SimpleInlineStyle");
		else {
			SimpleInlineStyle copy = (SimpleInlineStyle)clone();
			copy.noCopyInheritFrom(((SimpleInlineStyle)parent).concretize());
			copy.noCopyConcretize(true, false);
			if (copy.css == null)
				copy.css = ((SimpleInlineStyle)parent).css;
			if (!copy.isEmpty())
				// Perform special inheritance of text-transform.
				if (!((SimpleInlineStyle) parent).isEmpty()) {
					for (Map.Entry<String,SingleMapNodeData.Quadruple> e : copy.map.entrySet()) {
						PropertyValue v = copy.get(e.getKey());
						if (v.getCSSProperty() instanceof TextTransform) {
							for (PropertyValue vv : (SimpleInlineStyle)parent)
								if (vv.getCSSProperty() instanceof TextTransform) {
									TextTransformList t = TextTransformList.of(v); // this makes a mutable copy
									t.inheritFrom(TextTransformList.of(vv)); // this mutates the value
									t.lock();
									e.setValue(
										new Quadruple(
											v.getProperty(),
											t.equalsAuto() ? TextTransform.AUTO
											               : t.equalsInitial() ? TextTransform.INITIAL
											                                   : t.equalsNone() ? TextTransform.NONE
											                                                    : TextTransform.list_values,
											t.equalsAuto() || t.equalsInitial() || t.equalsNone() ? null : t,
											v.getSourceDeclaration(),
											v.getSupportedBrailleCSS()));
									break;
								}
						}
					}
				}
			return copy;
		}
	}

	private void noCopyInheritFrom(NodeData parent) {
		super.inheritFrom(parent);
		inherited = true;
	}

	@Override
	public NodeData push(Declaration d) {
		throw new UnsupportedOperationException();
	}

	@Override
	public SimpleInlineStyle clone() {
		return (SimpleInlineStyle)super.clone();
	}

	public SimpleInlineStyle mutableClone() {
		SimpleInlineStyle clone = clone();
		for (Iterator<Map.Entry<String,SingleMapNodeData.Quadruple>> i = clone.map.entrySet().iterator(); i.hasNext();) {
			Map.Entry<String,SingleMapNodeData.Quadruple> e = i.next();
			if (e.getValue() instanceof Quadruple)
				e.setValue(((Quadruple)e.getValue()).mutableClone());
		}
		return clone;
	}

	public static class Quadruple extends SingleMapNodeData.Quadruple {

		protected Quadruple(String propertyName,
		                    CSSProperty property,
		                    Term<?> value,
		                    Declaration sourceDeclaration,
		                    SupportedBrailleCSS css) {
			super(css, propertyName);
			curProp = property;
			curValue = value;
			curSource = sourceDeclaration;
		}

		public Quadruple mutableClone() {
			if ((curProp == TextTransform.list_values && curValue instanceof TextTransformList)
			    || (inhProp == TextTransform.list_values && inhValue instanceof TextTransformList)) {
				Quadruple clone = (Quadruple)clone();
				if (curProp == TextTransform.list_values && curValue instanceof TextTransformList)
					clone.curValue = ((TextTransformList)curValue).mutableClone();
				if (inhProp == TextTransform.list_values && inhValue instanceof TextTransformList)
					clone.inhValue = ((TextTransformList)inhValue).mutableClone();
				return clone;
			} else if ((curProp == Content.content_list && curValue instanceof ContentList)
			           || (inhProp == Content.content_list && inhValue instanceof ContentList)) {
				Quadruple clone = (Quadruple)clone();
				if (curProp == Content.content_list && curValue instanceof ContentList)
					clone.curValue = ((ContentList)curValue).mutableClone();
				if (inhProp == Content.content_list && inhValue instanceof ContentList)
					clone.inhValue = ((ContentList)inhValue).mutableClone();
				return clone;
			} else if ((curProp == StringSet.list_values && curValue instanceof StringSetList)
			           || (inhProp == StringSet.list_values && inhValue instanceof StringSetList)) {
				Quadruple clone = (Quadruple)clone();
				if (curProp == StringSet.list_values && curValue instanceof StringSetList)
					clone.curValue = ((StringSetList)curValue).mutableClone();
				if (inhProp == StringSet.list_values && inhValue instanceof StringSetList)
					clone.inhValue = ((StringSetList)inhValue).mutableClone();
				return clone;
			} else
				return this;
		}
	}
}
