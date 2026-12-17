package org.daisy.pipeline.nlp.lexing.omni.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.daisy.pipeline.nlp.lexing.LexResultPrettyPrinter;
import org.daisy.pipeline.nlp.lexing.LexService;
import org.daisy.pipeline.nlp.lexing.LexService.LexerInitException;
import org.daisy.pipeline.nlp.lexing.LexService.LexerToken;
import org.daisy.pipeline.nlp.lexing.LexService.Sentence;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

public class OmnilangTest {

	LexResultPrettyPrinter mPrinter;
	LexerToken mLexerToken;
	LexService mLexer;

	private static final boolean JAVA_8 = System.getProperty("java.version").startsWith("1.");

	static Locale SPANISH;
	static Locale CHINESE;
	static Locale ARABIC;

	static {
		if (System.getProperty("java.version").startsWith("1.7.")) {
			SPANISH = new Locale("spa");
			CHINESE = new Locale("zho");
			ARABIC = new Locale("ara");
		} else {
			SPANISH = new Locale("es");
			CHINESE = new Locale("zh");
			ARABIC = new Locale("ar");
		}
	}

	@Before
	public void setUp() throws LexerInitException {
		mPrinter = new LexResultPrettyPrinter();
		mLexer = new OmnilangLexer();
		mLexer.globalInit();
		mLexerToken = mLexer.newToken();
		mLexerToken.addLang(Locale.ENGLISH);
		mLexerToken.addLang(Locale.FRENCH);
		mLexerToken.addLang(SPANISH);
		mLexerToken.addLang(CHINESE);
		mLexerToken.addLang(ARABIC);
	}

	@After
	public void shutDown() {
		mLexer.globalRelease();
	}

	@Test
	public void twoSentences() throws LexerInitException {
		String ref = "first sentence! Second sentence";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/first/ /sentence/! }{/Second/ /sentence/}", text);
	}

	@Test
	public void mixed() throws LexerInitException {
		String ref = "first sentence !!... second sentence";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/first/ /sentence/ !!... }{/second/ /sentence/}", text);
	}

	@Ignore
	@Test
	public void whitespaces1() throws LexerInitException {
		String ref = "first sentence !!  !! second sentence";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/first/ /sentence/ !! !! }{/second/ /sentence/}", text);
	}

	@Test
	public void spanish1() throws LexerInitException {
		String ref = "first sentence. ¿Second sentence?";
		List<Sentence> sentences = mLexerToken.split(ref, SPANISH, new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/first/ /sentence/. }{¿/Second/ /sentence/?}", text);
	}

	@Ignore
	@Test
	public void spanish2() throws LexerInitException {
		String ref = "first sentence. ¿ Second sentence ?";
		List<Sentence> sentences = mLexerToken.split(ref, SPANISH, new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/first/ /sentence/. }{¿ /Second/ /sentence/ ?}", text);
	}

	@Test
	public void chinese() throws LexerInitException {
		String ref = "我喜欢中国。我喜欢英语了。";
		List<Sentence> sentences = mLexerToken.split(ref, CHINESE, new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/我喜欢中国/。}{/我喜欢英语了/。}", text);
	}

	@Test
	public void newline() throws LexerInitException {
		String ref = "They do like\nJames.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/They/ /do/ /like/\n/James/.}", text);
	}

	@Test
	public void abbr1() throws LexerInitException {
		String ref = "J.J.R. Tolkien";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals("{/J.J.R./ /Tolkien/}", text);
	}

	@Test
	public void brackets1() throws LexerInitException {
		String ref = "Bracket example (this is not a sentence!), after.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		String text = mPrinter.convert(sentences, ref);
		Assert.assertEquals(
		        "{/Bracket/ /example/ (/this/ /is/ /not/ /a/ /sentence/!), /after/.}", text);
	}

	// The following tests document a java.text.BreakIterator behavior change between Java 8 and
	// Java 17. The critical difference is how BreakIterator handles the comma: commas after
	// sentence-ending punctuation now prevent the sentence break. This matters because
	// px:html-break-detect inserts commas before <span> elements (ensure-word-before option).

	// This is a regression in sentence detection quality. The commas were meant to help word
	// detection, not to prevent sentence detection. Note that because Pipeline has been running on
	// Java 17 for some time, this is not a new issue -- it describes existing runtime behavior.

	@Test
	public void commaAfterPeriod() throws LexerInitException {
		// Java 17 treats the comma as sentence continuation. On Java 8 this is two sentences. This
		// is the pattern that occurs at every <span> boundary following a period.
		String ref = "First sentence. ,Second sentence.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		Assert.assertEquals("sentence count", JAVA_8 ? 2 : 1, sentences.size());
	}

	@Test
	public void doubleCommaAfterPeriod() throws LexerInitException {
		// Same with nested <span> elements.
		String ref = "First sentence. ,,Second sentence.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		Assert.assertEquals("sentence count", JAVA_8 ? 2 : 1, sentences.size());
	}

	@Test
	public void commaBeforePeriodCommaAfter() throws LexerInitException {
		// <span>...text </span><a>5</a><span>. </span><span>Next...</span>
		String ref = ",sign language 5,. ,Interest in education.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		Assert.assertEquals("sentence count", JAVA_8 ? 2 : 1, sentences.size());
	}

	@Test
	public void withoutCommasPeriodWorks() throws LexerInitException {
		// Without the ensure-word-before commas, the same text splits correctly on both Java 8 and
		// Java 17.
		String ref = "His letter served several purposes. On the one hand.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		Assert.assertEquals("sentence count", 2, sentences.size());
	}

	@Test
	public void withCommasPeriodMerged() throws LexerInitException {
		// With the ensure-word-before comma, the sentence break is lost on Java 17. On Java 8 this
		// is two sentences.
		String ref = ",His letter served several purposes. ,On the one hand.";
		List<Sentence> sentences = mLexerToken.split(ref, Locale.ENGLISH,
		        new ArrayList<String>());
		Assert.assertEquals("sentence count", JAVA_8 ? 2 : 1, sentences.size());
	}
}
