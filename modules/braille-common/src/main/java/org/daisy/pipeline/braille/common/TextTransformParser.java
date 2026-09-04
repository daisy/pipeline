package org.daisy.pipeline.braille.common;

import java.util.HashMap;
import java.util.Map;
import java.net.URI;
import java.net.URL;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.TermIdent;
import cz.vutbr.web.css.TermInteger;
import cz.vutbr.web.css.TermURI;

import org.daisy.braille.css.InlineStyle;
import org.daisy.braille.css.BrailleCSSParserFactory.Context;
import org.daisy.common.file.URLs;

import org.daisy.pipeline.braille.common.Query.MutableQuery;
import static org.daisy.pipeline.braille.common.Query.util.mutableQuery;

public class TextTransformParser {

	/**
	 * Parse <code>@text-transform</code> rules with <code>system: braille-translator</code> and
	 * return them as a set of named queries.
	 *
	 * @param baseQuery When not {@code null}, will be used as the base query for adding the
	 *                  features defined in the {@code @text-transform} rules.
	 */
	public static Map<String,Query> getBrailleTranslatorQueries(String style, URI baseURI, Query baseQuery) {
		if (style != null && !"".equals(style)) {
			Map<String,Iterable<Declaration>> textTransformRules = new HashMap<>(); {
				InlineStyle s = InlineStyle.factory().create(Context.ELEMENT, style).getNestedStyle("@text-transform");
				if (s != null) {
					textTransformRules.put("auto", s.getDeclarations());
					for (String sel : s.getSelectors()) {
						if (!sel.startsWith("& "))
							throw new IllegalStateException("coding error");
						textTransformRules.put(sel.substring(2), s.getNestedStyle(sel).getDeclarations());
					}
				}
			}
			Map<String,Query> queries = null;
			for (Map.Entry<String,Iterable<Declaration>> rule : textTransformRules.entrySet()) {
				// default system is braille
				String system = "braille";
				for (Declaration d : rule.getValue())
					if (d.getProperty().equals("system")) {
						if (d.size() == 1
						    && d.get(0) instanceof TermIdent)
							system = ((TermIdent)d.get(0)).getValue();
						else
							system = null;
						break; }
				if (system == null)
					continue;
				if ("braille-translator".equals(system))
					system = "braille";
				String translator = null;
				if ("liblouis".equalsIgnoreCase(system)) {
					system = "braille";
					translator = "liblouis"; }
				else if ("mathcat".equalsIgnoreCase(system)) {
					system = "braille";
					translator = "mathcat"; }
				MutableQuery query = baseQuery != null ? mutableQuery(baseQuery) : mutableQuery();
				// System could be "braille" or something else. Because at this point DAISY Pipeline
				// does not support any other systems than braille systems, we assume that
				// "something else" could be a feature that Liblouis or another translator provider
				// may support.
				if (!"braille".equals(system)) {
					if (query.containsKey("system"))
						query.removeAll("system");
					query.add("system", system); }
				if (translator != null) {
					if (query.containsKey("translator"))
						query.removeAll("translator");
					query.add("translator", translator);
				}
				for (Declaration d : rule.getValue())
					if (d.getProperty().equals("system")) continue;
					else if (d.size() == 1
					         && (d.get(0) instanceof TermIdent
					             || d.get(0) instanceof TermURI
					             || d.get(0) instanceof TermInteger)) {
						String key = d.getProperty();
						if (key.equals("charset") || key.equals("braille-charset")) {
							// (silently) ignoring this feature because all braille translators
							// used in the whole conversion must use the same output character set
							continue;
						} else if (key.equals("document-locale")) {
							// document-locale is an internal feature and not supported in @text-transform rules
							query = null;
							break;
						} else if (key.equals("hyphenator")) {
							// FIXME: deprecate hyphenator feature (in favor of @hyphenation-resource rules)
						}
						String value;
						if (d.get(0) instanceof TermURI) {
							URI uri = URLs.asURI(((TermURI)d.get(0)).getValue());
							if (!uri.isAbsolute() && !uri.getSchemeSpecificPart().startsWith("/")) {
								// relative URI
								URI cssBase; {
									URL b = ((TermURI)d.get(0)).getBase(); // this is always null because the style is provided as a string
									cssBase = b != null ? URLs.asURI(b) : baseURI;
								}
								uri = URLs.resolve(cssBase, uri);
							}
							value = uri.toASCIIString();
						} else {
							if (d.get(0) instanceof TermInteger)
								value = "" + ((TermInteger)d.get(0)).getIntValue();
							else
								value = "" + d.get(0).getValue();
						}
						if (query.containsKey(key))
							// features in base query are overridden by descriptors in @text-transform rule
							query.removeAll(key);
						if (translator != null && key.equals("translator") && !translator.equals(value)) {
							query = null;
							break; }
						else if (key.equals("contraction") && value.equals("no"))
							query.removeAll("grade");
						else if (key.equals("table") || key.equals("liblouis-table")) {
							query.removeAll("table");
							query.removeAll("liblouis-table");
							query.removeAll("locale");
							query.removeAll("type");
							query.removeAll("contraction");
							query.removeAll("grade");
							query.removeAll("dots");
							query.removeAll("direction");
						}
						query.add(key, value);
					} else {
						query = null;
						break;
					}
				if (query != null) {
					if (queries == null) queries = new HashMap<>();
					queries.put(rule.getKey(), query);
				}
			}
			return queries;
		} else
			return null;
	}
}
