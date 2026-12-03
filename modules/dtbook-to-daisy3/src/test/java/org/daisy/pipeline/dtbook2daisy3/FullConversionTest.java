package org.daisy.pipeline.dtbook2daisy3;

import org.daisy.pipeline.junit.AbstractTest;
import org.daisy.pipeline.junit.TestConfiguration;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

import javax.inject.Inject;

import javax.xml.namespace.QName;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;

import com.google.common.base.Optional;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;

import org.custommonkey.xmlunit.Diff;
import org.custommonkey.xmlunit.Difference;
import org.custommonkey.xmlunit.DifferenceConstants;
import org.custommonkey.xmlunit.DifferenceListener;

import org.daisy.common.file.URLs;
import org.daisy.pipeline.job.Job;
import org.daisy.pipeline.job.JobFactory;
import org.daisy.pipeline.job.JobResult;
import org.daisy.pipeline.script.BoundScript;
import org.daisy.pipeline.script.ScriptRegistry;
import org.daisy.pipeline.script.ScriptService;
import org.daisy.zedval.ZedVal;
import org.daisy.zedval.engine.FailureMessage;
import org.daisy.zedval.engine.ZedContext;
import org.daisy.zedval.engine.ZedContextException;
import org.daisy.zedval.engine.ZedFileInitializationException;
import org.daisy.zedval.engine.ZedMessage;
import org.daisy.zedval.engine.ZedReporter;
import org.daisy.zedval.engine.ZedReporterException;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

import org.ops4j.pax.exam.util.PathUtils;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.Constants;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.xml.sax.EntityResolver;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class FullConversionTest extends AbstractTest implements DifferenceListener {

	static final File PIPELINE_BASE = new File(new File(PathUtils.getBaseDir()), "target/tmp");
	static final File PIPELINE_DATA = new File(PIPELINE_BASE, "data");

	@Override
	public Properties systemProperties() {
		Properties props = calabashConfiguration();
		props.setProperty("org.daisy.pipeline.data", PIPELINE_DATA.getAbsolutePath());
		return props;
	}
	
	@TestConfiguration
	public void setup() {
		try {
			FileUtils.deleteDirectory(PIPELINE_BASE);
			new File(PIPELINE_DATA, "log").mkdirs();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@Inject
	public ScriptRegistry scriptRegistry;

	@Inject
	public JobFactory jobFactory;

	@Inject
	public EntityResolver entityResolver;

	interface ErrorFilter {
		boolean isError(FailureMessage m);
	}

	static class NoErrorFiltered implements ErrorFilter {
		public boolean isError(FailureMessage m) {
			return true;
		}
	};

	static class TooShortAudioFilter implements ErrorFilter {
		public boolean isError(FailureMessage m) {
			return !m.getText().contains(
					"duration of the audiofile is shorter than that");
		}
	};

	static class InvalidPagenumFilter implements ErrorFilter {
		public boolean isError(FailureMessage m) {
			return !m.getText().contains(
					"pageTarget combination of value and type is not unique");
		}
	};

	private void runTestsOnFile(String filename, boolean audio,
			boolean testContentUnchanged) throws IOException,
			URISyntaxException, ZedContextException,
			ZedFileInitializationException, SAXException,
			ParserConfigurationException {
		runTestsOnFile(filename, audio, testContentUnchanged,
				new NoErrorFiltered(), true);
	}

	private void runTestsOnFile(String filename, boolean audio,
			boolean testContentUnchanged, final ErrorFilter errorFilter)
			throws IOException, URISyntaxException, ZedContextException,
			ZedFileInitializationException, SAXException,
			ParserConfigurationException {
		runTestsOnFile(filename, audio, testContentUnchanged, errorFilter, true);
	}

	private static class TextCollector extends DefaultHandler {
		private String text = "";

		@Override
		public void characters(char[] str, int begin, int end)
				throws SAXException {
			text += new String(str, begin, end);
		}

		public String getText() {
			return text.replaceAll("\\s+", " ");
		}
	}

	private void runTestsOnFile(String filename, boolean audio,
			boolean testStructureUnchanged, final ErrorFilter errorFilter,
			boolean testTextUnchanged) throws IOException, URISyntaxException,
			ZedContextException, ZedFileInitializationException, SAXException,
			ParserConfigurationException {
		final AtomicInteger numErrors = new AtomicInteger(0);
		ZedReporter reporter = new ZedReporter() {
			public void addMessage(ZedMessage m) throws ZedReporterException {
				if (m instanceof FailureMessage) {
					if (errorFilter.isError((FailureMessage) m)) {
						numErrors.incrementAndGet();
					}
				}
				System.err.println("zedval error: " + m.getText());
			}
			public void close() throws ZedReporterException {
			}
			public void initialize() throws ZedReporterException {
			}
			public void setContext(ZedContext arg0) {
			}
		};
		URL sourceURL = URLs.asURL(URLs.resolve(URLs.asURI(getClass().getResource("/")), URI.create("." + filename)));
		URL ttsConfigURL = getClass().getResource("/tts-config.xml");
		Assert.assertNotNull("file " + filename
		                     + " must exist in resource directory", sourceURL);
		ScriptService<?> script = scriptRegistry.getScript("dtbook-to-daisy3");
		Assert.assertNotNull(script);
		BoundScript.Builder jobBuilder = new BoundScript.Builder(script.load());
		jobBuilder = jobBuilder.withInput("source", sourceURL);
		if (audio)
			jobBuilder = jobBuilder.withInput("tts-config", ttsConfigURL)
			                       .withOption("audio", "true")
			                       .withOption("audio-file-type", "audio/x-wav")
			                       .withOption("include-tts-log", "false");
		Optional<Job> job = jobFactory.newJob(jobBuilder.build()).build();
		Assert.assertTrue(job.isPresent());
		job.get().run();
		Collection<JobResult> result = job.get().getResults().getResults("result");
		Assert.assertNotNull(result);
		boolean resultContainsAudio = false;
		File opf = null;
		File dtbook = null;
		for (JobResult r : result) {
			File f = r.getFile();
			if (opf == null && "book.opf".equals(f.getName()))
				opf = f;
			else if (dtbook == null && FilenameUtils.getName(sourceURL.getPath()).equals(f.getName()))
				dtbook = f;
			else if (audio && !resultContainsAudio && f.getName().endsWith(".wav"))
				resultContainsAudio = true;
		}

		Assert.assertNotNull("No OPF was generated", opf);
		if (audio)
			Assert.assertTrue("No audio was generated", resultContainsAudio);

		ZedVal zv = new ZedVal();
		zv.setReporter(reporter);
		zv.validate(opf);

		Assert.assertEquals("there must not be any validation errors", 0, numErrors.get());

		// ********** check that the content is unchanged **************
		if (testTextUnchanged) {
			Assert.assertNotNull("No DTBook output was generated", dtbook);

			SAXParserFactory factory = SAXParserFactory.newInstance();

			// For some reason, the setEntityResolver() call below does not work. The EntityResolver
			// is not used by the parser. The workaround is to disable DTD handling.
			factory.setValidating(false);
			// Unfortunately, the above disables validation, however it does not prevent the parser
			// from attempting to load and syntax check the DTD itself. The following does work:
			factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
			factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

			SAXParser saxParser = factory.newSAXParser();
			//saxParser.getXMLReader().setEntityResolver(entityResolver);
			TextCollector collector1 = new TextCollector();
			TextCollector collector2 = new TextCollector();
			saxParser.parse(sourceURL.openStream(), collector1);
			saxParser.parse(new FileInputStream(dtbook), collector2);

			// split into chunks to ease the debugging
			String actualText = collector2.getText();
			String expectedtext = collector1.getText();
			int chunkSize = 50;
			for (int k = 0; k < Math.min(expectedtext.length(),
					actualText.length()); k += chunkSize) {
				Assert.assertEquals(
						"text must be left unchanged",
						expectedtext.substring(k,
								Math.min(expectedtext.length(), k + chunkSize)),
						actualText.substring(k,
								Math.min(actualText.length(), k + chunkSize)));
			}
			Assert.assertEquals("text must not change size",
					expectedtext.length(), actualText.length());

			if (testStructureUnchanged) {
				String inputContent = IOUtils.toString(sourceURL.openStream());
				String outputContent = IOUtils.toString(new FileInputStream(dtbook));
				Diff diff = new Diff(inputContent, outputContent);
				diff.overrideDifferenceListener(this);
				Assert.assertTrue("structure must be left unchanged",
						diff.similar());
			}
		}
	}

	private static String removeDTbookHeader(String xml) { // unused
		return xml.replaceAll("<head.+</head>", "");
	}

	private static String simplifyContent(String xml) { // unused
		return xml.replaceAll(" smilref=\"[^\"]+\"", "").replaceAll(
				" id=\"[^\"]+\"", "");
	}

	@Test
	public void autoTests() {
		Assert.assertEquals("we should be able to discard DTBook headers",
				removeDTbookHeader("<book><head>blabla</head><rest/></book>"),
				"<book><rest/></book>");

		Assert.assertEquals(
				"we should be able to discard DTBook complex headers",
				"<book><rest/></book>",
				removeDTbookHeader("<book><head id=\"32\">blabla</head><rest/></book>"));

		Assert.assertEquals(
				"we should be able to remove @smilref and @id from XML",
				"<node>", simplifyContent("<node smilref=\"xxx\">"));

		Assert.assertEquals(
				"we should be able to remove @smilref and @id from XML",
				"<node attr=\"attr\">",
				simplifyContent("<node id=\"id\" attr=\"attr\" smilref=\"xxx\">"));
	}

	private void maybeIgnoreBigTest() {
		boolean runBigTestsToo = false;
		org.junit.Assume.assumeTrue(runBigTestsToo);
	}

	@Test
	public void noAudio1() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_10312_philo.xml", false, true);
	}

	@Test
	public void withAudio1() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_10312_philo.xml", true, false);
	}

	@Test
	public void noAudio2() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_1449_dune_herbert.xml", false, true);
	}

	@Test
	public void withAudio2() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_1449_dune_herbert.xml", true, false);
	}

	@Test
	public void noAudio3() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_11007_xmldtbook_1.xml", false, true);
	}

	@Test
	public void withAudio3() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_11007_xmldtbook_1.xml", true, false);
	}

	@Test
	public void noAudio4() throws Exception {
		maybeIgnoreBigTest();
		// no content check because the DTBook is changed to comply with Daisy3
		// specs
		runTestsOnFile("/samples/shuffled_1724.xml", false, false,
				new TooShortAudioFilter(), false);
	}

	@Test
	public void withAudio4() throws Exception {
		maybeIgnoreBigTest();
		// no content check because the DTBook is changed to comply with Daisy3
		// specs
		runTestsOnFile("/samples/shuffled_1724.xml", true, false,
				new TooShortAudioFilter(), false);
	}

	@Test
	public void noAudio5() throws Exception {
		maybeIgnoreBigTest();
		// MathML entity in doctype not recognized
		// runTestsOnFile("/samples/shuffled_19986_xmldtbook_1.xml", false,
		// true);
	}

	@Test
	public void withAudio5() throws Exception {
		maybeIgnoreBigTest();
		// MathML entity in doctype not recognized
		// runTestsOnFile("/samples/shuffled_19986_xmldtbook_1.xml", true,
		// false);
	}

	@Test
	public void noAudio6() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_21410_xmldtbook_1.xml", false, true);
	}

	@Test
	public void withAudio6() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_21410_xmldtbook_1.xml", true, false);
	}

	@Test
	public void noAudio7() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_4867.xml", false, true);
	}

	@Test
	public void withAudio7() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_4867.xml", true, false);
	}

	@Test
	public void noAudio8() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_5696_xmldtbook_1.xml", false, true);
	}

	@Test
	public void withAudio8() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_5696_xmldtbook_1.xml", true, false);
	}

	@Test
	public void noAudio9() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_5857_xmldtbook_1.xml", false, true);
	}

	@Test
	public void withAudio9() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_5857_xmldtbook_1.xml", true, false);
	}

	@Test
	public void noAudio10() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_6776.xml", false, true);
	}

	@Test
	public void withAudio10() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_6776.xml", true, false);
	}

	@Test
	public void noAudio11() throws Exception {
		maybeIgnoreBigTest();
		// no content check because the DTBook is changed to comply with Daisy3
		// specs
		runTestsOnFile("/samples/shuffled_7019_xmldtbook_1.xml", false, false,
				new TooShortAudioFilter(), false);
	}

	@Test
	public void withAudio11() throws Exception {
		maybeIgnoreBigTest();
		// no content check because the DTBook is changed to comply with Daisy3
		// specs
		runTestsOnFile("/samples/shuffled_7019_xmldtbook_1.xml", true, false,
				new TooShortAudioFilter(), false);
	}

	@Test
	public void noAudio12() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_7277.xml", false, true);
	}

	@Test
	public void withAudio12() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_7277.xml", true, false);
	}

	@Test
	public void noAudio13() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_9400_xmldtbook_1.xml", false, false,
				new InvalidPagenumFilter());
	}

	@Test
	public void withAudio13() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_9400_xmldtbook_1.xml", true, false,
				new InvalidPagenumFilter());
	}

	@Test
	public void noAudio14() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_9868_intro_droit.xml", false, true);
	}

	@Test
	public void withAudio14() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_9868_intro_droit.xml", true, false);
	}

	@Test
	public void noAudio16() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile(
				"/samples/shuffled_economiedesetatsunisl_baudchon_1.xml",
				false, true);
	}

	@Test
	public void withAudio16() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile(
				"/samples/shuffled_economiedesetatsunisl_baudchon_1.xml", true,
				false);
	}

	@Test
	public void noAudio17() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_ideedusieclel_pennac_1.xml", false,
				true);
	}

	@Test
	public void withAudio17() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_ideedusieclel_pennac_1.xml", true,
				false);
	}

	@Test
	public void noAudio18() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_programme_tv.xml", false, true);
	}

	@Test
	public void withAudio18() throws Exception {
		maybeIgnoreBigTest();
		runTestsOnFile("/samples/shuffled_programme_tv.xml", true, false);
	}

	@Test
	public void noAudio19() throws Exception {
		runTestsOnFile("/samples/minimal.xml", false, false);
	}

	@Test
	public void withAudio19() throws Exception {
		runTestsOnFile("/samples/minimal.xml", true, false);
	}

	@Test
	public void noAudio20() throws Exception {
		runTestsOnFile("/samples/skippable.xml", false, false);
	}

	@Test
	public void withAudio20() throws Exception {
		runTestsOnFile("/samples/skippable.xml", true, false);
	}

	// DifferenceListener callback
	public int differenceFound(Difference diff) {
		Node before = diff.getControlNodeDetail().getNode();
		Node after = diff.getTestNodeDetail().getNode();
		boolean genuine = false;

		switch (diff.getId()) {
		case DifferenceConstants.ELEMENT_NUM_ATTRIBUTES_ID:
		case DifferenceConstants.ATTR_NAME_NOT_FOUND_ID:
			NamedNodeMap attrs = before.getAttributes();
			for (int k = 0; k < attrs.getLength(); ++k) {
				Node attr = attrs.item(k);
				Node counterpart = after.getAttributes().getNamedItemNS(
						attr.getNamespaceURI(), attr.getLocalName());
				if (counterpart == null
						&& !"smilref".equals(attr.getLocalName())) {
					System.err.println("difference found: attr " + attr
							+ " is missing in output node " + after);
					genuine = true;
				}
			}
			attrs = after.getAttributes();
			for (int k = 0; k < attrs.getLength(); ++k) {
				Node attr = attrs.item(k);
				String key = attr.getLocalName();
				if (!"id".equals(key) && !"smilref".equals(key)
						&& !"lang".equals(key)) {
					Node counterpart = before.getAttributes().getNamedItemNS(
							attr.getNamespaceURI(), key);
					if (counterpart == null) {
						System.err.println("difference found: attr " + attr
								+ " was not in original node " + before);
						genuine = true;
					}
				}
			}
			break;
		case DifferenceConstants.ATTR_SEQUENCE_ID:
			// not the same order: we don't care
			break;
		case DifferenceConstants.DOCTYPE_NAME_ID:
		case DifferenceConstants.DOCTYPE_PUBLIC_ID_ID:
		case DifferenceConstants.DOCTYPE_SYSTEM_ID_ID:
		case DifferenceConstants.SCHEMA_LOCATION_ID:
			// ignore
			break;
		case DifferenceConstants.ATTR_VALUE_ID:
			String attrname = before.getLocalName();
			if (!"content".equals(attrname) && !"smilref".equals(attrname)) {
				// the @content attributes of the header's metas and the
				// @smilrefs
				genuine = true;
			}
			break;
		default:
			genuine = true;
			break;
		}

		if (genuine) {
			System.err.println("difference found: " + diff.getDescription()
					+ "; before: " + before + ", after: " + after
					+ "; diffid = " + diff.getId());
			return DifferenceListener.RETURN_ACCEPT_DIFFERENCE;
		}

		return DifferenceListener.RETURN_IGNORE_DIFFERENCE_NODES_IDENTICAL;
	}

	// DifferenceListener callback
	public void skippedComparison(Node arg0, Node arg1) {
	}
}
