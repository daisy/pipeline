<?xml version="1.0" encoding="UTF-8"?>
<p:declare-step xmlns:p="http://www.w3.org/ns/xproc" version="1.0"
                xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
                xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
                xmlns:cx="http://xmlcalabash.com/ns/extensions"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:ReplacedElementsBrailleTranslator="org.daisy.pipeline.braille.common.ReplacedElementsBrailleTranslator"
                exclude-inline-prefixes="px"
                type="px:replaced-elements-to-braille"
                name="main">

	<p:documentation>
		<p>Transcribes HTML replaced elements to braille. Also handles MathML embedded in DTBook</p>
	</p:documentation>

	<p:input port="source">
		<p:documentation xmlns="http://www.w3.org/1999/xhtml">
			<p>Input document, with CSS style sheets already cascaded and inlined.</p>
		</p:documentation>
	</p:input>
	<p:output port="result">
		<p:documentation xmlns="http://www.w3.org/1999/xhtml">
			<p>The result document, with replaced elements transcribed to braille where possible.</p>
			<p>Braille transformers are selected based on content type, <code>@text-transform</code> rules,
			and the base query.</p>
			<p><code>xml:lang</code> and <code>lang</code> attributes are updated to reflect the new braille
			content.</p>
		</p:documentation>
	</p:output>
	<p:option name="query" cx:as="xs:string" required="true">
		<p:documentation xmlns="http://www.w3.org/1999/xhtml">
			<p>The base transformer query.</p>
		</p:documentation>
	</p:option>
	<p:option name="parameters" select="map{}"> <!-- (map(xs:string,item()) | xs:string | document-node() | element())* -->
		<p:documentation xmlns="http://www.w3.org/1999/xhtml">
			<p>Parameters are passed to the braille transformers.</p>
		</p:documentation>
	</p:option>

	<cx:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xsl" type="application/xslt+xml">
		<p:documentation>
			pf:css-parse-param-set
		</p:documentation>
	</cx:import>

	<p:variable name="parameter-map" select="pf:css-parse-param-set($parameters)"> <!-- cx:as="map(xs:string,item())" -->
		<!-- pf:css-parse-param-set takes first in case of duplicates -->
	</p:variable>
	<p:variable name="text-transforms"
	            select="ReplacedElementsBrailleTranslator:parseTextTransformRules(
	                      /*/@style,$query,$parameter-map)"> <!-- cx:as="map(xs:string,item())" -->
		<p:documentation>
			Map from text-transform identifier to braille transformer query.
		</p:documentation>
	</p:variable>

	<p:xslt>
		<p:input port="stylesheet">
			<p:document href="replaced-elements-to-braille.xsl"/>
		</p:input>
		<p:with-param port="parameters" name="text-transforms" select="$text-transforms"/>
	</p:xslt>

</p:declare-step>
