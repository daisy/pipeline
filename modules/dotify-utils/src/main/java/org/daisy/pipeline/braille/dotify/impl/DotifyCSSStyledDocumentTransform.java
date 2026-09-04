package org.daisy.pipeline.braille.dotify.impl;

import java.net.URI;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import javax.xml.namespace.QName;

import com.google.common.base.MoreObjects;
import com.google.common.base.MoreObjects.ToStringHelper;
import com.google.common.collect.ImmutableMap;

import com.xmlcalabash.core.XProcRuntime;
import com.xmlcalabash.runtime.XAtomicStep;

import org.daisy.common.file.URLs;
import org.daisy.common.saxon.SaxonInputValue;
import org.daisy.common.transform.InputValue;
import org.daisy.common.transform.Mult;
import org.daisy.common.transform.SingleInSingleOutXMLTransformer;
import org.daisy.common.transform.TransformerException;
import org.daisy.common.transform.XMLInputValue;
import org.daisy.common.transform.XMLOutputValue;
import org.daisy.common.xproc.calabash.XProcBasedTransformer;
import org.daisy.common.xproc.calabash.XProcStep;
import org.daisy.common.xproc.calabash.XProcStepProvider;
import org.daisy.common.xproc.XProcMonitor;
import org.daisy.dotify.api.table.Table;
import org.daisy.pipeline.braille.common.AbstractTransform;
import org.daisy.pipeline.braille.common.AbstractTransformProvider;
import org.daisy.pipeline.braille.common.AbstractTransformProvider.util.Iterables;
import static org.daisy.pipeline.braille.common.AbstractTransformProvider.util.logCreate;
import org.daisy.pipeline.braille.common.BrailleTranslatorRegistry;
import org.daisy.pipeline.braille.common.Query;
import org.daisy.pipeline.braille.common.Query.Feature;
import org.daisy.pipeline.braille.common.Query.MutableQuery;
import static org.daisy.pipeline.braille.common.Query.util.mutableQuery;
import static org.daisy.pipeline.braille.common.Query.util.query;
import org.daisy.pipeline.braille.common.Transform;
import org.daisy.pipeline.braille.common.TransformProvider;
import org.daisy.pipeline.braille.pef.TableRegistry;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

/**
 * @see <a href="../../../../../../../../../doc/">User documentation</a>.
 */
public interface DotifyCSSStyledDocumentTransform {
	
	@Component(
		name = "org.daisy.pipeline.braille.dotify.impl.DotifyCSSStyledDocumentTransform.Provider",
		service = {
			TransformProvider.class
		}
	)
	public class Provider extends AbstractTransformProvider<Transform> {
		
		private static final Logger logger = LoggerFactory.getLogger(DotifyCSSStyledDocumentTransform.class);
		
		private URI href;
		
		@Activate
		protected void activate(final Map<?,?> properties) {
			href = URLs.asURI(URLs.getResourceFromJAR("xml/transform/dotify-transform.xpl", DotifyCSSStyledDocumentTransform.class));
		}
		
		private final static Iterable<Transform> empty = Iterables.<Transform>empty();
		
		protected Iterable<Transform> _get(Query query) {
			final MutableQuery q = mutableQuery(query);
			try {
				if ("css".equals(q.removeOnly("input").getValue().get())) {
					if (q.containsKey("formatter"))
						if (!"dotify".equals(q.removeOnly("formatter").getValue().get()))
							return empty;
					boolean braille = false;
					boolean pef = false;
					boolean obfl = false;
					for (Feature f : q.removeAll("output"))
						if ("pef".equals(f.getValue().get()))
							pef = true;
						else if ("obfl".equals(f.getValue().get()))
							obfl = true;
						else if ("braille".equals(f.getValue().get()))
							braille = true;
						else
							return empty;
					if ((pef && obfl) || !(pef || obfl))
						return empty;
					boolean forcePreTranslation = false;
					if (q.containsKey("force-pre-translation")) {
						forcePreTranslation = true;
						q.removeOnly("force-pre-translation");
					}
					return AbstractTransformProvider.util.Iterables.of(
						logCreate(new TransformImpl(obfl,
						                            // only pre-translate if an intermediary OBFL with braille content is requested
						                            obfl && braille || forcePreTranslation,
						                            // not checking (yet) whether this query returns something because we want to
						                            // allow specifying the query in the input (@text-transform rules)
						                            mutableQuery(q).add("input", "text-css").add("output", "braille"))));
				}
			} catch (IllegalStateException e) {}
			return empty;
		}
		
		private class TransformImpl extends AbstractTransform implements XProcStepProvider {
			
			private final String output;
			private final boolean enablePreTranslation;
			private final Query textTransformQuery;

			/**
			 * Note that the braille translator used by this transformer is determined by the given
			 * {@code textTransformQuery}, and the input XML (possibly containing CSS
			 * {@code @text-transform} rules). It is not guaranteed that the transformer can handle
			 * all input because it may fail to select a braille translator for it.
			 */
			private TransformImpl(boolean obfl,
			                      boolean enablePreTranslation,
			                      Query textTransformQuery) {
				this.output = obfl ? "obfl" : "pef";
				this.enablePreTranslation = enablePreTranslation;
				this.textTransformQuery = textTransformQuery;
			}
			
			@Override
			public XProcStep newStep(XProcRuntime runtime, XAtomicStep step, XProcMonitor monitor, Map<String,String> properties) {
				return XProcStep.of(
					new SingleInSingleOutXMLTransformer() {
						public Runnable transform(XMLInputValue<?> source, XMLOutputValue<?> result, InputValue<?> params) {
							return () -> {
								Map<QName,InputValue<?>> options = new HashMap<>();
								options.put(new QName("output"), new InputValue<>(TransformImpl.this.output));

								// analyze the input to get CSS and check if a translator can be selected
								XMLInputValue<?> sourceCopy = source;
								String style = null;
								URI styleBaseURI = null;
								{
									if (!(source instanceof SaxonInputValue))
										throw new IllegalArgumentException();
									Mult<SaxonInputValue> m = ((SaxonInputValue)source).mult(2);
									sourceCopy = m.get();
									Node doc = m.get().ensureSingleItem().asNodeIterator().next();
									if (!(doc instanceof Document))
										throw new TransformerException(new IllegalArgumentException());
									style = (((Document)doc).getDocumentElement()).getAttribute("style");
									styleBaseURI = URLs.asURI(((Document)doc).getBaseURI());
									if (!translatorRegistry.getWithHyphenator(textTransformQuery, style, styleBaseURI, false)
									                       .iterator().hasNext())
										throw new TransformerException(
											new IllegalArgumentException(
												"No translator available for query '" + textTransformQuery + "' and given input CSS."));
								}

								// process parameters
								InputValue<?> paramsCopy = params;
								String brailleCharset = null;
								boolean forcePreTranslation = false;
								try {
									Mult<? extends InputValue<?>> m = params.mult(2); // multiply params input
									paramsCopy = m.get();
									Map paramsMap = m.get().asObject(Map.class);
									// turn medium parameter into an option
									Object v = paramsMap.get(new QName("medium"));
									if (v != null)
										if (v instanceof InputValue) {
											m = ((InputValue<?>)v).mult(2); // multiply value
											try {
												options.put(new QName("medium"), m.get());
												paramsMap.remove(new QName("medium"));
											} catch (UnsupportedOperationException e) {
												paramsMap.put(new QName("medium"), m.get());
											}
										}
									// turn skip-margin-top-of-page parameter into an option
									v = paramsMap.get(new QName("skip-margin-top-of-page"));
									if (v != null)
										if (v instanceof InputValue) {
											m = ((InputValue<?>)v).mult(2); // multiply value
											try {
												options.put(new QName("skip-margin-top-of-page"), m.get());
												paramsMap.remove(new QName("skip-margin-top-of-page"));
											} catch (UnsupportedOperationException e) {
												paramsMap.put(new QName("skip-margin-top-of-page"), m.get());
											}
										}
									// get value of preview-table parameter
									v = paramsMap.get(new QName("preview-table"));
									if (v != null)
										if (v instanceof InputValue) {
											m = ((InputValue<?>)v).mult(2); // multiply value
											paramsMap.put(new QName("preview-table"), m.get());
											try {
												v = m.get().asObject();
												if (v instanceof String) {
													try {
														Table previewTable = tableRegistry.get(query((String)v)).iterator().next();
														// Check if the output charset of the braille translator can be
														// set to this table. If not, ignore preview-table.
														if (translatorRegistry.getWithHyphenator(
														        mutableQuery(textTransformQuery).add("braille-charset",
														                                             previewTable.getIdentifier()),
														        style,
														        styleBaseURI,
														        false)
														    .iterator().hasNext()) {
															brailleCharset = previewTable.getIdentifier();
															options.put(new QName("braille-charset"), new InputValue<>(brailleCharset));
														}
													} catch (NoSuchElementException e) {
													}
												}
											} catch (UnsupportedOperationException e) {
											}
										}
									// check if force-pre-translation is a parameter instead of a query feature
									v = paramsMap.get(new QName("force-pre-translation"));
									if (v != null)
										if (v instanceof InputValue) {
											m = ((InputValue<?>)v).mult(2); // multiply value
											paramsMap.put(new QName("force-pre-translation"), m.get());
											try {
												v = m.get().asObject();
												if (v instanceof Boolean)
													forcePreTranslation = (Boolean)v;
												else if (v instanceof String)
													forcePreTranslation = "true".equalsIgnoreCase((String)v);
												// otherwise just ignore silently
												paramsMap.remove(new QName("force-pre-translation"));
											} catch (UnsupportedOperationException e) {
											}
										}
								} catch (UnsupportedOperationException e) {
								}
								MutableQuery mode = mutableQuery(textTransformQuery);
								String locale = "und"; {
									if (mode.containsKey("document-locale"))
										locale = mode.removeOnly("document-locale").getValue().get();
									// (input:text-css) is assumed
									Iterator<Feature> input = mode.get("input").iterator();
									while (input.hasNext())
										if ("text-css".equals(input.next().getValue().get()))
											input.remove();
									// (output:braille) is assumed
									Iterator<Feature> output = mode.get("output").iterator();
									while (output.hasNext())
										if ("braille".equals(output.next().getValue().get()))
											output.remove();
									// drop math specific features because math is handled before pxi:css-to-obfl
									mode.removeAll("math-code");
									mode.removeAll("math-translator");
								}
								options.put(new QName("document-locale"), new InputValue<>(locale));
								options.put(new QName("default-mode"), new InputValue<>(mode.toString()));
								if (enablePreTranslation || forcePreTranslation) {
									MutableQuery blockTransformQuery = mutableQuery(mode).add("document-locale", locale)
									                                                     .add("input", "css")
									                                                     .add("output", "css")
									                                                     .add("output", "braille");
									if (brailleCharset != null)
										blockTransformQuery = blockTransformQuery.add("braille-charset", brailleCharset);
									options.put(new QName("css-block-transform"), new InputValue<>(blockTransformQuery.toString()));
								} else {
									MutableQuery mathmlTransformQuery = mutableQuery().add("document-locale", locale)
									                                                  .addAll(textTransformQuery.get("locale"))
									                                                  .addAll(textTransformQuery.get("math-translator"))
									                                                  .addAll(textTransformQuery.get("math-code"))
									                                                  .addAll(textTransformQuery.get("include-braille-code-in-language"));
									options.put(new QName("mathml-transform"), new InputValue<>(mathmlTransformQuery.toString()));
								}
								new XProcBasedTransformer(
									href,
									options
								).newStep(runtime, step, monitor, properties).transform(
									ImmutableMap.of(
										new QName("source"), sourceCopy,
										new QName("parameters"), paramsCopy),
									ImmutableMap.of(
										new QName("result"), result)
								).run();
							};
						}
					},
					runtime,
					step
				);
			}
			
			@Override
			public ToStringHelper toStringHelper() {
				return MoreObjects.toStringHelper("DotifyCSSStyledDocumentTransform$Provider$TransformImpl")
					.add("output", output)
					.add("textTransform", textTransformQuery);
			}
		}
		
		@Reference(
			name = "BrailleTranslatorRegistry",
			unbind = "-",
			service = BrailleTranslatorRegistry.class,
			cardinality = ReferenceCardinality.MANDATORY,
			policy = ReferencePolicy.STATIC
		)
		protected void bindBrailleTranslatorRegistry(BrailleTranslatorRegistry registry) {
			translatorRegistry = registry.withContext(logger);
		}
		
		private BrailleTranslatorRegistry translatorRegistry;
		
		@Reference(
			name = "TableRegistry",
			unbind = "-",
			service = TableRegistry.class,
			cardinality = ReferenceCardinality.MANDATORY,
			policy = ReferencePolicy.STATIC
		)
		protected void bindTableRegistry(TableRegistry registry) {
			tableRegistry = registry;
		}
		
		private TableRegistry tableRegistry;
		
		@Override
		public ToStringHelper toStringHelper() {
			return MoreObjects.toStringHelper("DotifyCSSStyledDocumentTransform$Provider");
		}
	}
}
