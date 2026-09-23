package org.daisy.pipeline.braille.common;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import javax.xml.namespace.QName;

import com.google.common.collect.Maps;

import org.daisy.common.transform.InputValue;
import org.daisy.common.transform.SingleInSingleOutXMLTransformer;
import org.daisy.common.transform.TransformerException;
import org.daisy.common.transform.XMLInputValue;
import org.daisy.common.transform.XMLOutputValue;
import static org.daisy.pipeline.braille.common.Query.util.query;
import static org.daisy.pipeline.braille.common.Query.util.mutableQuery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.w3c.dom.Attr;

/**
 * Utility functions to transform HTML replaced elements, such as {@code math} and {@code object}, to braille.
 */
public class ReplacedElementsBrailleTranslator {

	public Map<String,ReplacedElementsBrailleTranslator> parseTextTransformRules(Optional<Attr> style,
	                                                                             String baseQuery,
	                                                                             Map<String,Object> parameters) {
		return parseTextTransformRules(style.isPresent() ? style.get().getNodeValue() : null,
		                               style.isPresent() ? URI.create(style.get().getBaseURI()) : null,
		                               query(baseQuery),
		                               parameters);
	}

	private Map<String,ReplacedElementsBrailleTranslator> parseTextTransformRules(String style,
	                                                                              URI baseURI,
	                                                                              Query baseQuery,
	                                                                              Map<String,Object> parameters) {
		Map<String,Query> queries = TextTransformParser.getBrailleTranslatorQueries(style, baseURI, baseQuery);
		if (queries == null) {
			queries = new HashMap<>();
			queries.put("auto", baseQuery);
		} else if (!queries.containsKey("auto")) {
			queries = new HashMap<>(queries);
			queries.put("auto", baseQuery);
		}
		return Maps.transformValues(
			queries,
			q -> new ReplacedElementsBrailleTranslator(ReplacedElementsBrailleTranslator.this,
			                                           q,
			                                           parameters));
	}

	// FIXME: this is a static function (and the instance method is private) to make
	// ReplacedElementsBrailleTranslatorFunctionProvider work
	public static void transform(ReplacedElementsBrailleTranslator t,
	                             XMLInputValue<?> source,
	                             XMLOutputValue<?> result,
	                             String contentType) {
		t.transform(source, result, contentType);
	}

	private void transform(XMLInputValue<?> source, XMLOutputValue<?> result, String contentType)
			throws TransformerException {
		try {
			try {
				if (transformer == null) {
					Query query = (baseQuery != null ? mutableQuery(baseQuery) : mutableQuery())
						.add("input", contentType).add("output", "braille");
					try {
						transformer = transformProvider.get(query).iterator().next();
					} catch (NoSuchElementException e) {
						throw new RuntimeException("Could not find a transformer for query: " + query);
					}
				}
				Map<QName,InputValue<Object>> params = new HashMap<>(); {
					for (Map.Entry<String,Object> e : parameters.entrySet())
						params.put(new QName(e.getKey()), new InputValue<Object>(e.getValue())); }
				transformer.transform(source, result, new InputValue<>(params)).run();
			} catch (Throwable e) {
				throw new TransformerException(
					new RuntimeException("Failed to convert " + contentType + " to braille", e));
			}
		} catch (TransformerException e) {
			// log error in Java because it is ignored in replaced-elements-to-braille.xsl and
			// there is no px:log-error equivalent for XSLT
			logger.warn(e.getMessage() + " (Please see detailed log for more info.)");
			logger.debug(e.getMessage(), e);
			throw e;
		}
	}

	private final Provider<Query,SingleInSingleOutXMLTransformer> transformProvider;
	private final Query baseQuery;
	private SingleInSingleOutXMLTransformer transformer = null; // computed lazily
	private final Map<String,Object> parameters;

	public ReplacedElementsBrailleTranslator(Provider<Query,SingleInSingleOutXMLTransformer> transformProvider) {
		this.transformProvider = transformProvider;
		this.baseQuery = null;
		this.parameters = null;
	}

	private ReplacedElementsBrailleTranslator(ReplacedElementsBrailleTranslator from,
	                                          Query query,
	                                          Map<String,Object> parameters) {
		this.transformProvider = from.transformProvider;
		this.baseQuery = query;
		this.parameters = parameters;
	}

	private final static Logger logger = LoggerFactory.getLogger(ReplacedElementsBrailleTranslator.class);

}
