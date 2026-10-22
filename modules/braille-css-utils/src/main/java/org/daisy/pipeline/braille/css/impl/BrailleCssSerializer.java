package org.daisy.pipeline.braille.css.impl;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import com.google.common.collect.Iterables;
import com.google.common.collect.Ordering;

import cz.vutbr.web.css.CSSProperty;
import cz.vutbr.web.css.CSSProperty.CounterIncrement;
import cz.vutbr.web.css.CSSProperty.CounterSet;
import cz.vutbr.web.css.CSSProperty.CounterReset;
import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.css.TermFunction;
import cz.vutbr.web.css.TermString;
import cz.vutbr.web.css.TermURI;

import static org.daisy.common.stax.XMLStreamWriterHelper.writeAttribute;
import static org.daisy.common.stax.XMLStreamWriterHelper.writeStartElement;

import org.daisy.braille.css.BrailleCSSProperty.Content;
import org.daisy.braille.css.BrailleCSSProperty.StringSet;
import org.daisy.braille.css.InlineStyle;
import org.daisy.braille.css.ContentList;
import org.daisy.braille.css.ContentList.AttrFunction;
import org.daisy.braille.css.ContentList.ContentFunction;
import org.daisy.braille.css.ContentList.CounterFunction;
import org.daisy.braille.css.ContentList.FlowFunction;
import org.daisy.braille.css.ContentList.LeaderFunction;
import org.daisy.braille.css.ContentList.StringFunction;
import org.daisy.braille.css.ContentList.TextFunction;
import org.daisy.braille.css.CounterSetList;
import org.daisy.braille.css.PropertyValue;
import org.daisy.braille.css.StringSetList;
import org.daisy.common.file.URLs;

public class BrailleCssSerializer {

	private static BrailleCssSerializer INSTANCE = new BrailleCssSerializer();

	public static BrailleCssSerializer getInstance() {
		return INSTANCE;
	}

	/* =================================================== */
	/* toAttributes                                        */
	/* =================================================== */

	public void toAttributes(InlineStyle style, XMLStreamWriter writer) throws XMLStreamException {
		if (!Iterables.isEmpty(style.getSelectors()))
			throw new UnsupportedOperationException();
		for (Declaration d : style.getDeclarations())
			toAttribute(d, writer);
	}

	/**
	 * @param relativeTo If not {@code null}, include only those declarations that are needed
	 *                   to reconstruct {@code style} with {@code relativeTo} as the parent
	 *                   style. Relativizes even if the parent style is empty.
	 */
	public void toAttributes(InlineStyle style, InlineStyle relativeTo, XMLStreamWriter writer)
			throws XMLStreamException {
		if (relativeTo == null)
			toAttributes(style, writer);
		else
			toAttributes(style.relativize(relativeTo), writer);
	}

	private void toAttribute(Declaration declaration, XMLStreamWriter writer) throws XMLStreamException {
		writeAttribute(writer,
		               new QName(XMLNS_CSS, declaration.getProperty().replaceAll("^-", "_"), "css"),
		               Term.serializeTermList(declaration));
	}

	/* =================================================== */
	/* toXml                                               */
	/* =================================================== */

	private static final String XMLNS_CSS       = "http://www.daisy.org/ns/pipeline/braille-css";
	private static final QName CSS_RULE         = new QName(XMLNS_CSS, "rule",     "css");
	private static final QName CSS_PROPERTY     = new QName(XMLNS_CSS, "property", "css");
	private static final QName CSS_STRING       = new QName(XMLNS_CSS, "string",   "css");
	private static final QName CSS_CONTENT      = new QName(XMLNS_CSS, "content",  "css");
	private static final QName CSS_ATTR         = new QName(XMLNS_CSS, "attr",     "css");
	private static final QName CSS_COUNTER      = new QName(XMLNS_CSS, "counter",  "css");
	private static final QName CSS_TEXT         = new QName(XMLNS_CSS, "text",     "css");
	private static final QName CSS_LEADER       = new QName(XMLNS_CSS, "leader",   "css");
	private static final QName CSS_FLOW         = new QName(XMLNS_CSS, "flow", "css");
	private static final QName CSS_CUSTOM_FUNC  = new QName(XMLNS_CSS, "custom-func", "css");
	private static final QName CSS_STRING_SET   = new QName(XMLNS_CSS, "string-set", "css");
	private static final QName CSS_COUNTER_SET  = new QName(XMLNS_CSS, "counter-set", "css");
	private static final QName SELECTOR         = new QName("selector");
	private static final QName NAME             = new QName("name");
	private static final QName VALUE            = new QName("value");
	private static final QName STYLE            = new QName("style");
	private static final QName TARGET           = new QName("target");
	private static final QName TARGET_ATTRIBUTE = new QName("target-attribute");
	private static final QName SCOPE            = new QName("scope");
	private static final QName PATTERN          = new QName("pattern");
	private static final QName POSITION         = new QName("position");
	private static final QName ALIGNMENT        = new QName("alignment");
	private static final QName FROM             = new QName("from");

	public void toXml(InlineStyle style, XMLStreamWriter writer) throws XMLStreamException {
		toXml(style, writer, false);
	}

	private void toXml(InlineStyle style,
	                   XMLStreamWriter w,
	                   boolean recursive) throws XMLStreamException {
		List<Declaration> declarations = new ArrayList<>();
		for (Declaration d : style.getDeclarations()) declarations.add(d);
		Iterable<String> nestedStyles = style.getSelectors();
		if (!declarations.isEmpty()) {
			if (!recursive || !Iterables.isEmpty(nestedStyles))
				writeStartElement(w, CSS_RULE);
			Collections.sort(declarations, Ordering.natural().onResultOf(Declaration::getProperty));
			for (Declaration d : declarations)
				toXml(d, w);
			if (!recursive || !Iterables.isEmpty(nestedStyles))
				w.writeEndElement();
		}
		for (String selector : nestedStyles) {
			writeStartElement(w, CSS_RULE);
			writeAttribute(w, SELECTOR, selector);
			toXml(style.getNestedStyle(selector), w, true);
			w.writeEndElement();
		}
	}

	public void toXml(Declaration declaration, XMLStreamWriter writer) throws XMLStreamException {
		if (declaration instanceof PropertyValue)
			toXml((PropertyValue)declaration, writer);
		else {
			writeStartElement(writer, CSS_PROPERTY);
			writeAttribute(writer, NAME, declaration.getProperty());
			writeAttribute(writer, VALUE, Term.serializeTermList(declaration));
			writer.writeEndElement();
		}
	}

	public void toXml(PropertyValue value, XMLStreamWriter writer) throws XMLStreamException {
		writeStartElement(writer, CSS_PROPERTY);
		writeAttribute(writer, NAME, value.getProperty());
		CSSProperty p = value.getCSSProperty();
		if (p == Content.NONE || p == Content.INITIAL)
			;
		else if (p == Content.INHERIT)
			writeAttribute(writer, VALUE, Content.INHERIT.toString());
		else if (p == Content.content_list) {
			if (value.getValue() instanceof ContentList)
				toXml((ContentList)value.getValue(), writer);
			else
				throw new IllegalArgumentException();
		} else if (p == StringSet.NONE || p == StringSet.INITIAL)
			;
		else if (p == StringSet.INHERIT)
			writeAttribute(writer, VALUE, StringSet.INHERIT.toString());
		else if (p == StringSet.list_values)
			if (value.getValue() instanceof StringSetList)
				toXml((StringSetList)value.getValue(), writer);
			else
				throw new IllegalArgumentException();
		else if (p == CounterSet.NONE || p == CounterSet.INITIAL ||
		         p == CounterReset.NONE || p == CounterReset.INITIAL ||
		         p == CounterIncrement.NONE || p == CounterIncrement.INITIAL)
			;
		else if (p == CounterSet.INHERIT ||
		         p == CounterReset.INHERIT ||
		         p == CounterIncrement.INHERIT)
			writeAttribute(writer, VALUE, "inherit");
		else if (p == CounterSet.list_values ||
		         p == CounterReset.list_values ||
		         p == CounterIncrement.list_values)
			if (value.getValue() instanceof CounterSetList)
				toXml((CounterSetList)value.getValue(), writer);
			else
				throw new IllegalArgumentException();
		else
			writeAttribute(writer, VALUE, Term.serializeTermList(value));
		writer.writeEndElement();
	}

	public void toXml(ContentList list, XMLStreamWriter w) throws XMLStreamException {
		for (Term<?> i : list)
			if (i instanceof TermString || i instanceof TermURI) {
				Term<String> s = (Term<String>)i;
				writeStartElement(w, CSS_STRING);
				writeAttribute(w, VALUE, s.getValue());
				w.writeEndElement(); }
			else if (i instanceof AttrFunction) {
				AttrFunction f = (AttrFunction)i;
				writeStartElement(w, CSS_ATTR);
				writeAttribute(w, NAME, f.getAttributeName());
				w.writeEndElement(); }
			else if (i instanceof ContentFunction) {
				ContentFunction f = (ContentFunction)i;
				writeStartElement(w, CSS_CONTENT);
				if (f.getTarget().isPresent())
					if (f.getTarget().get().isAttrFunction())
						writeAttribute(w, TARGET_ATTRIBUTE, f.getTarget().get().asAttrFunction()
						                                                       .getAttributeName());
					else {
						TermURI t = f.getTarget().get().asURL();
						URI url = URLs.asURI(t.getValue());
						if (t.getBase() != null)
							url = URLs.resolve(URLs.asURI(t.getBase()), url);
						writeAttribute(w, TARGET, url.toString());
					}
				w.writeEndElement(); }
			else if (i instanceof StringFunction) {
				StringFunction f = (StringFunction)i;
				writeStartElement(w, CSS_STRING);
				writeAttribute(w, NAME, f.getName());
				if (f.getTarget().isPresent())
					if (f.getTarget().get().isAttrFunction())
						writeAttribute(w, TARGET_ATTRIBUTE, f.getTarget().get().asAttrFunction()
						                                                       .getAttributeName());
					else {
						TermURI t = f.getTarget().get().asURL();
						URI url = URLs.asURI(t.getValue());
						if (t.getBase() != null)
							url = URLs.resolve(URLs.asURI(t.getBase()), url);
						writeAttribute(w, TARGET, url.toString());
					}
				else if (f.getScope().isPresent())
					writeAttribute(w, SCOPE, f.getScope().get().toString());
				w.writeEndElement(); }
			else if (i instanceof CounterFunction) {
				CounterFunction f = (CounterFunction)i;
				writeStartElement(w, CSS_COUNTER);
				writeAttribute(w, NAME, f.getCounter());
				if (f.getTarget().isPresent())
					if (f.getTarget().get().isAttrFunction())
						writeAttribute(w, TARGET_ATTRIBUTE, f.getTarget().get().asAttrFunction()
						                                                       .getAttributeName());
					else {
						TermURI t = f.getTarget().get().asURL();
						URI url = URLs.asURI(t.getValue());
						if (t.getBase() != null)
							url = URLs.resolve(URLs.asURI(t.getBase()), url);
						writeAttribute(w, TARGET, url.toString());
					}
				if (f.getStyleName().isPresent())
					writeAttribute(w, STYLE, f.getStyleName().get());
				w.writeEndElement(); }
			else if (i instanceof TextFunction) {
				TextFunction f = (TextFunction)i;
				writeStartElement(w, CSS_TEXT);
				if (f.getTarget().isAttrFunction())
					writeAttribute(w, TARGET_ATTRIBUTE, f.getTarget().asAttrFunction()
						                                                       .getAttributeName());
				else {
					TermURI t = f.getTarget().asURL();
					URI url = URLs.asURI(t.getValue());
					if (t.getBase() != null)
						url = URLs.resolve(URLs.asURI(t.getBase()), url);
					writeAttribute(w, TARGET, url.toString());
				}
				w.writeEndElement(); }
			else if (i instanceof LeaderFunction) {
				LeaderFunction f = (LeaderFunction)i;
				writeStartElement(w, CSS_LEADER);
				writeAttribute(w, PATTERN, f.getPattern());
				if (f.getPosition().isPresent())
					writeAttribute(w, POSITION, f.getPosition().get());
				if (f.getAlignment().isPresent())
					writeAttribute(w, ALIGNMENT, f.getAlignment().get().toString());
				w.writeEndElement(); }
			else if (i instanceof FlowFunction) {
				FlowFunction f = (FlowFunction)i;
 				writeStartElement(w, CSS_FLOW);
				writeAttribute(w, FROM, f.getFlowName());
				if (f.getScope().isPresent())
					writeAttribute(w, SCOPE, f.getScope().get().toString());
				w.writeEndElement(); }
			else if (i instanceof TermFunction) {
				TermFunction f = (TermFunction)i;
				writeStartElement(w, CSS_CUSTOM_FUNC);
				writeAttribute(w, NAME, f.getFunctionName());
				int k = 0;
				for (Term<?> arg : f) {
					k++;
					writeAttribute(w, new QName("arg" + k), arg.toString()); }
				w.writeEndElement(); }
			else
				throw new RuntimeException("coding error");
	}

	public void toXml(StringSetList list, XMLStreamWriter w) throws XMLStreamException {
		for (Term<?> i : list) {
			if (i instanceof StringSetList.StringSet) {
				StringSetList.StringSet s = (StringSetList.StringSet)i;
				writeStartElement(w, CSS_STRING_SET);
				writeAttribute(w, NAME, s.getKey());
				toXml(s.getValue(), w);
				w.writeEndElement(); }
			else
				throw new RuntimeException("coding error");
		}
	}

	public void toXml(CounterSetList list, XMLStreamWriter w) throws XMLStreamException {
		for (Term<?> i : list) {
			if (i instanceof CounterSetList.CounterSet) {
				CounterSetList.CounterSet s = (CounterSetList.CounterSet)i;
				writeStartElement(w, CSS_COUNTER_SET);
				writeAttribute(w, NAME, s.getKey());
				writeAttribute(w, VALUE, "" + s.getValue());
				w.writeEndElement(); }
			else
				throw new RuntimeException("coding error");
		}
	}
}
