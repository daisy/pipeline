package org.daisy.pipeline.braille.css.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.xml.namespace.QName;
import javax.xml.transform.URIResolver;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;

import cz.vutbr.web.css.NodeData;
import cz.vutbr.web.css.RuleFactory;
import cz.vutbr.web.css.RulePage;
import cz.vutbr.web.css.Selector.PseudoElement;
import cz.vutbr.web.css.SupportedCSS;
import cz.vutbr.web.css.Term;
import cz.vutbr.web.csskit.antlr.CSSParserFactory;
import cz.vutbr.web.csskit.RuleFactoryImpl;
import cz.vutbr.web.domassign.DeclarationTransformer;

import org.daisy.braille.css.BrailleCSSExtension;
import org.daisy.braille.css.BrailleCSSParserFactory;
import org.daisy.braille.css.BrailleCSSParserFactory.Context;
import org.daisy.braille.css.BrailleCSSRuleFactory;
import org.daisy.braille.css.InlineStyle;
import org.daisy.braille.css.PageStyle;
import org.daisy.braille.css.SimpleInlineStyle;
import org.daisy.braille.css.SupportedBrailleCSS;
import org.daisy.common.transform.XMLTransformer;
import org.daisy.pipeline.braille.css.SupportedPrintCSS;
import org.daisy.pipeline.css.CssCascader;
import org.daisy.pipeline.css.CssPreProcessor;
import org.daisy.pipeline.css.JStyleParserCssCascader;
import org.daisy.pipeline.css.Medium;
import org.daisy.pipeline.css.XsltProcessor;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.w3c.dom.Element;
import org.w3c.dom.Node;

@Component(
	name = "BrailleCssCascader",
	service = { CssCascader.class }
)
public class BrailleCssCascader implements CssCascader {

	private static final Logger logger = LoggerFactory.getLogger(BrailleCssCascader.class);

	/**
	 * Note that this implementation only supports a very small subset of medium "print", namely the
	 * properties color, font-style, font-weight, text-decoration.
	 */
	public boolean supportsMedium(Medium medium) {
		if (medium.getType() == null)
			return false;
		switch (medium.getType()) {
		case EMBOSSED:
		case BRAILLE:
		case PRINT:
			return true;
		default:
			return false;
		}
	}

	public XMLTransformer newInstance(Medium medium,
	                                  String userAndUserAgentStylesheets,
	                                  URIResolver uriResolver,
	                                  CssPreProcessor preProcessor,
	                                  XsltProcessor xsltProcessor,
	                                  QName attributeName,
	                                  boolean multipleAttrs) {
		if (multipleAttrs)
			throw new UnsupportedOperationException("Cascading to multiple attributes per element not supported");
		if (attributeName == null)
			throw new UnsupportedOperationException("A style attribute must be specified");
		switch (medium.getType()) {
		case EMBOSSED:
		case BRAILLE: // treat braille as embossed, even though only a subset of the properties should be supported
			return new Transformer(uriResolver, preProcessor, xsltProcessor, userAndUserAgentStylesheets, medium, attributeName,
			                       brailleParserFactory, brailleRuleFactory, brailleCSS, brailleCSS);
		case PRINT:
			return new Transformer(uriResolver, preProcessor, xsltProcessor, userAndUserAgentStylesheets, medium, attributeName,
			                       printParserFactory, printRuleFactory, printCSS, printDeclarationTransformer);
		default:
			throw new IllegalArgumentException("medium not supported: " + medium);
		}
	}

	// medium print
	private static final SupportedCSS printCSS = SupportedPrintCSS.getInstance();
	private static DeclarationTransformer printDeclarationTransformer = new DeclarationTransformer(printCSS);
	private static final RuleFactory printRuleFactory = RuleFactoryImpl.getInstance();
	private static final CSSParserFactory printParserFactory = CSSParserFactory.getInstance();

	// medium braille/embossed
	private final List<BrailleCSSExtension> brailleCSSExtensions = new ArrayList<>();
	private SupportedBrailleCSS brailleCSS = null;
	private BrailleCSSRuleFactory brailleRuleFactory = null;
	private BrailleCSSParserFactory brailleParserFactory = null;
	private BrailleCssParser brailleCSSParser = null;

	@Reference(
		name = "BrailleCSSExtension",
		unbind = "-",
		service = BrailleCSSExtension.class,
		cardinality = ReferenceCardinality.MULTIPLE,
		policy = ReferencePolicy.STATIC
	)
	protected void addBrailleCSSExtension(BrailleCSSExtension x) {
		logger.debug("Binding BrailleCSSExtension: {}", x);
		brailleCSSExtensions.add(x);
	}

	@Activate
	protected void init() {
		boolean allowUnknownVendorExtensions = false;
		boolean warningsForUnsupportedButKnownProperties = true;
		/*
		 * Normalize to values without unit and round to the nearest integer to make it easier for subsequent
		 * steps to process the styles.
		 */
		boolean normalizeValues = true;
		brailleCSS = new SupportedBrailleCSS(false, true, brailleCSSExtensions, allowUnknownVendorExtensions,
		                                     warningsForUnsupportedButKnownProperties, normalizeValues);
		brailleRuleFactory = new BrailleCSSRuleFactory(brailleCSSExtensions, allowUnknownVendorExtensions);
		brailleParserFactory = new BrailleCSSParserFactory(brailleRuleFactory);
		brailleCSSParser = new BrailleCssParser(brailleParserFactory) {
				@Override
				public Optional<SupportedBrailleCSS> getSupportedBrailleCSS(Context context) {
					switch (context) {
					case ELEMENT:
					case PAGE:
					case VOLUME:
						return Optional.of(brailleCSS);
					default:
						return Optional.empty();
					}
				}
			};
	}

	private class Transformer extends JStyleParserCssCascader {

		private final QName attributeName;
		private final boolean isBrailleCss;

		private Transformer(URIResolver resolver, CssPreProcessor preProcessor, XsltProcessor xsltProcessor,
		                    String userAndUserAgentStyleSheets, Medium medium, QName attributeName,
		                    CSSParserFactory parserFactory, RuleFactory ruleFactory,
		                    SupportedCSS supportedCss, DeclarationTransformer declarationTransformer) {
			super(resolver, preProcessor, xsltProcessor, userAndUserAgentStyleSheets, medium, attributeName,
			      parserFactory, ruleFactory, supportedCss, declarationTransformer);
			this.attributeName = attributeName;
			this.isBrailleCss = medium.getType() == Medium.Type.EMBOSSED || medium.getType() == Medium.Type.BRAILLE;
		}

		private Map<String,PageStyle> pageStyles = null;

		@Override
		protected Map<QName,String> serializeStyle(NodeData mainNodeData,
		                                           Map<PseudoElement,NodeData> pseudoNodeData,
		                                           Element context) {
			if (isBrailleCss && pageStyles == null)
				pageStyles = PageStyle.parsePageRules(Iterables.filter(getParsedStyleSheet(), RulePage.class));
			boolean isRoot = (context.getParentNode().getNodeType() != Node.ELEMENT_NODE);
			SimpleInlineStyle mainStyle = new SimpleInlineStyle(mainNodeData, brailleCSS);
			Map<PseudoElement,SimpleInlineStyle> pseudoStyles = pseudoNodeData != null
				? Maps.transformValues(pseudoNodeData, x -> new SimpleInlineStyle(x, brailleCSS))
				: null;
			InlineStyle style = isBrailleCss
				? isRoot
					? brailleCSSParser.create(mainStyle,
					                          pseudoStyles,
					                          pageStyles,
					                          pageStyles.get("auto"),
					                          Iterables.filter(getParsedStyleSheet(), x -> !(x instanceof RulePage)))
					: brailleCSSParser.create(mainStyle,
					                          pseudoStyles,
					                          pageStyles,
					                          null,
					                          null)
				: brailleCSSParser.create(mainStyle,
				                          pseudoStyles,
				                          null,
				                          null,
				                          null);
			String s = style.toString().trim();
			if (s.isEmpty())
				return null;
			return ImmutableMap.of(attributeName, s);
		}

		@Override
		protected String serializeValue(Term<?> value, String property) {
			return value.toString();
		}
	}
}
