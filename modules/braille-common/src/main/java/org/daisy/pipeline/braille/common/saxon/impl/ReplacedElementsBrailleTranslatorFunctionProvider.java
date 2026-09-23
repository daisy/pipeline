package org.daisy.pipeline.braille.common.saxon.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import com.google.common.collect.Iterables;
import com.google.common.base.Optional;

import com.xmlcalabash.core.XProcRuntime;

import net.sf.saxon.lib.ExtensionFunctionDefinition;

import org.daisy.common.transform.SingleInSingleOutXMLTransformer;
import org.daisy.common.xpath.saxon.ExtensionFunctionProvider;
import org.daisy.common.xpath.saxon.ReflexiveExtensionFunctionProvider;
import org.daisy.common.xproc.calabash.XProcStepProvider;
import org.daisy.common.xproc.XProcMonitor;
import org.daisy.pipeline.braille.common.Provider;
import org.daisy.pipeline.braille.common.Query;
import org.daisy.pipeline.braille.common.ReplacedElementsBrailleTranslator;
import org.daisy.pipeline.braille.common.Transform;
import org.daisy.pipeline.braille.common.TransformProvider;
import static org.daisy.pipeline.braille.common.TransformProvider.util.dispatch;
import static org.daisy.pipeline.braille.common.TransformProvider.util.logSelect;
import org.daisy.pipeline.braille.common.XMLTransform;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
	name = "ReplacedElementsBrailleTranslator",
	service = { ExtensionFunctionProvider.class }
)
public class ReplacedElementsBrailleTranslatorFunctionProvider extends ReflexiveExtensionFunctionProvider {

	@Override
	public Collection<ExtensionFunctionDefinition> getDefinitions() {
		return getDefinitions(null);
	}

	@Override
	public Collection<ExtensionFunctionDefinition> getDefinitions(Collection<Object> context) {
		// get context for running XProc based transformations
		XProcRuntime runtime = context != null
			? Iterables.getOnlyElement(Iterables.filter(context, XProcRuntime.class), null)
			: null;
		XProcMonitor monitor = context != null
			? Iterables.getOnlyElement(Iterables.filter(context, XProcMonitor.class), null)
			: null;
		Map<String,String> properties = context != null
			? (Map<String,String>)Iterables.getOnlyElement(Iterables.filter(context, Map.class), null)
			: null;
		return new ReflexiveExtensionFunctionProvider() {{
			addExtensionFunctionDefinitionsFromClass(
				ReplacedElementsBrailleTranslator.class,
				// FIXME: this instance is only used for the parseTextTransformRules() function, which
				// returns new instances on which the transform() function is called (via the static
				// method hack)
				new ReplacedElementsBrailleTranslator(
					new Provider<Query,SingleInSingleOutXMLTransformer>() {
						@Override
						public Iterable<SingleInSingleOutXMLTransformer> get(Query query) {
							// FIXME: duplication with PxTransformStep
							SingleInSingleOutXMLTransformer transformer = null;
							try {
								for (Transform t : logSelect(query, transformProvider, logger))
									if (t instanceof XProcStepProvider) {
										if (runtime != null)
											// if the transform is a XProcStepProvider, it is assumed to be declared as a p:pipeline
											transformer = SingleInSingleOutXMLTransformer.from(
												((XProcStepProvider)t).newStep(runtime, null, monitor, properties));
										break; }
									else if (t instanceof XMLTransform) {
										// fromXmlToXml() is assumed to have only a "source", a "parameters" and a "result" port
										// (i.e. the signature of px:transform without the "query" option)
										transformer = SingleInSingleOutXMLTransformer.from(
											((XMLTransform)t).fromXmlToXml());
										break; }}
							catch (NoSuchElementException e) {}
							return Optional.fromNullable(transformer).asSet();
						}
					}
				));
		}}.getDefinitions();
	}

	@Reference(
		name = "TransformProvider",
		unbind = "-",
		service = TransformProvider.class,
		cardinality = ReferenceCardinality.MULTIPLE,
		policy = ReferencePolicy.STATIC
	)
	@SuppressWarnings(
		"unchecked" // safe cast to TransformProvider<Transform>
	)
	public void bindTransformProvider(TransformProvider<?> provider) {
		transformProviders.add((TransformProvider<Transform>)provider);
		logger.debug("Adding Transform provider: {}", provider);
	}

	private List<TransformProvider<Transform>> transformProviders = new ArrayList<>();
	private TransformProvider<Transform> transformProvider = dispatch(transformProviders).withContext(logger);

	private static final Logger logger = LoggerFactory.getLogger(ReplacedElementsBrailleTranslator.class);

}
