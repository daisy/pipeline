package org.daisy.pipeline.css.speech.saxon.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.SupportedCSS;
import cz.vutbr.web.domassign.SupportedCSS21;

import org.daisy.braille.css.BrailleCSSParserFactory.Context;
import org.daisy.braille.css.InlineStyle;
import org.daisy.common.xpath.saxon.ExtensionFunctionProvider;
import org.daisy.common.xpath.saxon.ReflexiveExtensionFunctionProvider;
import org.daisy.pipeline.css.speech.SpeechDeclarationTransformer;

import org.osgi.service.component.annotations.Component;

import org.w3c.dom.Attr;

@Component(
	name = "SpeechCssStyle",
	service = { ExtensionFunctionProvider.class }
)
public class SpeechCssStyleFunctionProvider extends ReflexiveExtensionFunctionProvider {

	public SpeechCssStyleFunctionProvider() {
		super(Style.class);
	}

	public static class Style {

		private static final String XMLNS_TTS = "http://www.daisy.org/ns/pipeline/tts";
		private static final SupportedCSS css = SupportedCSS21.getInstance();
		private static final InlineStyle.Factory parser = InlineStyle.factory(
			css, new SpeechDeclarationTransformer());

		public static Optional<InlineStyle> parse(Iterable<Attr> attrs) {
			List<InlineStyle> style = new ArrayList<>();
			for (Attr a : attrs)
				if (XMLNS_TTS.equals(a.getNamespaceURI())) {
					String name = a.getLocalName();
					if ("before".equals(name) || "after".equals(name)) {
					} else {
						if ("text-transform".equals(name)) {
							InlineStyle s = parser.create(Context.TEXT_TRANSFORM, a.getNodeValue());
							if (s != null) {
								s = parser.builder().add("@text-transform", s).build();
								style.add(s);
								continue;
							}
						}
						if ("text-transform".equals(name) || css.isSupportedCSSProperty(name)) {
							InlineStyle s = parser.create(Context.ELEMENT, String.format("%s: %s", name, a.getNodeValue()));
							if (s != null) style.add(s);
						}
					}
				}
			if (style.isEmpty())
				return Optional.empty();
			else if (style.size() == 1)
				return Optional.of(style.get(0));
			else {
				InlineStyle.Factory.Builder merged = parser.builder(Context.ELEMENT);
				for (InlineStyle s : style) merged.add(s);
				return Optional.of(merged.build());
			}
		}
	}
}
