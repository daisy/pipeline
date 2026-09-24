package org.daisy.pipeline.braille.liblouis.impl;

import java.net.URI;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.xml.namespace.QName;

import com.google.common.base.MoreObjects;
import com.google.common.base.MoreObjects.ToStringHelper;

import com.xmlcalabash.core.XProcRuntime;
import com.xmlcalabash.runtime.XAtomicStep;

import org.daisy.common.file.URLs;
import org.daisy.common.transform.InputValue;
import org.daisy.common.xproc.calabash.XProcBasedTransformer;
import org.daisy.common.xproc.calabash.XProcStep;
import org.daisy.common.xproc.calabash.XProcStepProvider;
import org.daisy.common.xproc.XProcMonitor;
import org.daisy.pipeline.braille.common.AbstractTransform;
import org.daisy.pipeline.braille.common.AbstractTransformProvider;
import org.daisy.pipeline.braille.common.AbstractTransformProvider.util.Iterables;
import static org.daisy.pipeline.braille.common.AbstractTransformProvider.util.Iterables.of;
import static org.daisy.pipeline.braille.common.AbstractTransformProvider.util.logCreate;
import org.daisy.pipeline.braille.common.BrailleCode;
import org.daisy.pipeline.braille.common.Query;
import org.daisy.pipeline.braille.common.Query.Feature;
import org.daisy.pipeline.braille.common.Query.MutableQuery;
import static org.daisy.pipeline.braille.common.Query.util.mutableQuery;
import org.daisy.pipeline.braille.common.Transform;
import org.daisy.pipeline.braille.common.TransformProvider;
import static org.daisy.pipeline.braille.common.util.Locales.parseLocale;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

/**
 * @see <a href="../../../../../../../README.md">Documentation</a>
 */
public interface LiblouisMathMLTransform {
	
	public enum MathCode {
		NEMETH("Nemeth"),
		UKMATHS("U.K."),
		MARBURG("Marburg"),
		WOLUWE("Woluwe");
		
		private final String stringValue;
		
		MathCode(String stringValue) {
			this.stringValue = stringValue;
		}
		
		@Override
		public String toString() {
			return stringValue;
		}
	}
	
	@Component(
		name = "org.daisy.pipeline.braille.liblouis.impl.LiblouisMathMLTransform.Provider",
		service = {
			TransformProvider.class
		}
	)
	public class Provider extends AbstractTransformProvider<Transform> {
		
		private URI href;
		
		@Activate
		protected void activate(final Map<?,?> properties) {
			href = URLs.asURI(URLs.getResourceFromJAR("xml/translate-mathml.xpl", LiblouisMathMLTransform.class));
		}
		
		private final static Iterable<Transform> empty = Iterables.<Transform>empty();
		
		protected Iterable<Transform> _get(final Query query) {
			MutableQuery q = mutableQuery(query);
			try {
				if ("mathml".equals(q.removeOnly("input").getValue().get())) {
					if (q.containsKey("math-translator"))
						if (!"liblouis".equalsIgnoreCase(q.removeOnly("math-translator").getValue().get()))
							return empty;
					if (q.containsKey("translator"))
						if (!"liblouis".equalsIgnoreCase(q.removeOnly("translator").getValue().get()))
							return empty;
					for (Feature f : q.removeAll("output"))
						if (!"braille".equals(f.getValue().get()))
							return empty;
					Locale locale = null; {
						if (q.containsKey("locale")) {
							try {
								locale = parseLocale(q.removeOnly("locale").getValue().get()); }
							catch (IllegalArgumentException e) {
								return empty;
							}
						}
						if (q.containsKey("document-locale")) {
							if (locale == null)
								try {
									locale = parseLocale(q.removeOnly("document-locale").getValue().get()); }
								catch (IllegalArgumentException e) {
									return empty;
								}
							else
								q.removeAll("document-locale");
						}
					}
					MathCode code = null; {
						if (q.containsKey("math-code"))
							try {
								code = MathCode.valueOf(MathCode.class, q.removeOnly("math-code").getValue().get().toUpperCase());
							} catch (IllegalArgumentException e) {
								return empty;
							}
					}
					if (q.containsKey("system")) {
						String system = q.removeOnly("system").getValue().get();
						if ("braille".equals(system) || "braille-translator".equals(system))
							;
						else if (code == null)
							try {
								code = MathCode.valueOf(MathCode.class, system.toUpperCase());
							} catch (IllegalArgumentException e) {
								return empty;
							}
						else
							return empty;
					}
					boolean includeBrailleCodeInLanguage = q.containsKey("include-braille-code-in-language")
						&& q.removeOnly("include-braille-code-in-language").getValue().orElse("true").equalsIgnoreCase("true");
					if (q.isEmpty()) {
						if (code == null) {
							if (locale != null)
								code = mathCodeFromLocale(locale);
							if (code == null)
								code = MathCode.NEMETH;
						}
						return of(logCreate((Transform)new TransformImpl(code, includeBrailleCodeInLanguage)));
					}
				}
			} catch (IllegalStateException e) {}
			return empty;
		}
		
		private class TransformImpl extends AbstractTransform implements XProcStepProvider {
			
			private final MathCode code;
			private final Map<String,String> options;
			
			private TransformImpl(MathCode code, boolean includeBrailleCodeInLanguage) {
				this.code = code;
				options = new HashMap<>();
				options.put("math-code", code.name());
				if (includeBrailleCodeInLanguage) {
					String extensionT = new BrailleCode(
						code.toString(),
						BrailleCode.Grade.NO_GRADE,
						BrailleCode.Specialization.MATH
					).toLanguageTag(parseLocale("zxx")).getExtension('t');
					if (extensionT == null || !extensionT.startsWith("zxx-x0-"))
						throw new IllegalStateException("coding error");
					options.put("math-code-for-language-tag", extensionT.substring("zxx-x0-".length()));
				}
			}
			
			@Override
			public XProcStep newStep(XProcRuntime runtime, XAtomicStep step, XProcMonitor monitor, Map<String,String> properties) {
				Map<QName,InputValue<?>> options = new HashMap<>();
				for (String option : this.options.keySet())
					options.put(new QName(option), new InputValue<>(this.options.get(option)));
				return new XProcBasedTransformer(href, options).newStep(runtime, step, monitor, properties);
			}
			
			@Override
			public ToStringHelper toStringHelper() {
				return MoreObjects.toStringHelper("LiblouisMathMLTransform$Provider$TransformImpl")
					.add("mathCode", code);
			}
		}
		
		private static MathCode mathCodeFromLocale(Locale locale) {
			String language = locale.getLanguage().toLowerCase();
			String country = locale.getCountry().toUpperCase();
			if (language.equals("en")) {
				if (country.equals("GB"))
					return MathCode.UKMATHS;
				else
					return MathCode.NEMETH; }
			else if (language.equals("de"))
				return MathCode.MARBURG;
			else if (language.equals("nl"))
				return MathCode.WOLUWE;
			else
				return null;
		}
		
		@Override
		public ToStringHelper toStringHelper() {
			return MoreObjects.toStringHelper("LiblouisMathMLTransform$Provider");
		}
	}
}
