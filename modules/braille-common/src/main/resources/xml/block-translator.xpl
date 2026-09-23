<?xml version="1.0" encoding="UTF-8"?>
<p:pipeline xmlns:p="http://www.w3.org/ns/xproc" version="1.0"
            xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
            xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
            xmlns:cx="http://xmlcalabash.com/ns/extensions"
            xmlns:m="http://www.w3.org/1998/Math/MathML"
            exclude-inline-prefixes="#all"
            type="px:block-translate"
            name="main">
	
	<p:option name="text-transform" select="''"/>
	<p:option name="mathml-transform" select="''"/>
	<p:option name="braille-charset" select="''"/>
	<p:option name="include-braille-code-in-language" select="'false'"/>
	
	<p:import href="http://www.daisy.org/pipeline/modules/braille/common-utils/library.xpl">
		<p:documentation>
			px:replaced-elements-to-braille
		</p:documentation>
	</p:import>
	<p:import href="http://www.daisy.org/pipeline/modules/braille/css-utils/library.xpl">
		<p:documentation>
			px:css-parse-properties
		</p:documentation>
	</p:import>
	<cx:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xsl" type="application/xslt+xml">
		<p:documentation>
			pf:css-parse-param-set
		</p:documentation>
	</cx:import>
	
	<p:xslt px:progress="0.05">
		<p:documentation>
			Make css:before and css:after elements from pseudo-element rules.
		</p:documentation>
		<p:input port="stylesheet">
			<p:document href="expand-pseudo-elements.xsl"/>
		</p:input>
	</p:xslt>
	
	<px:css-parse-properties px:message="Parsing CSS properties" px:message-severity="DEBUG" px:progress=".05"
	                         properties="display"/>
	
	<p:choose>
		<p:when test="//m:math" px:message="Translating MathML" px:message-severity="DEBUG" px:progress="0.1">
			<px:replaced-elements-to-braille>
				<p:with-option name="query" select="$mathml-transform"/>
				<p:with-option name="parameters" select="pf:css-parse-param-set(collection())">
					<p:pipe step="main" port="parameters"/>
				</p:with-option>
			</px:replaced-elements-to-braille>
		</p:when>
		<p:otherwise>
			<p:identity/>
		</p:otherwise>
	</p:choose>

	<p:xslt px:message="Translating CSS blocks" px:message-severity="DEBUG" px:progress=".75">
		<p:input port="stylesheet">
			<p:document href="block-translator-from-text-transform.xsl"/>
		</p:input>
		<p:with-param name="text-transform" select="$text-transform"/>
		<p:with-param name="braille-charset" select="$braille-charset"/>
		<p:with-param name="include-braille-code-in-language"
		              select="$include-braille-code-in-language='true'"/>
		<p:input port="parameters">
			<p:pipe step="main" port="parameters"/>
		</p:input>
	</p:xslt>
	
	<p:xslt px:progress="0.05">
		<p:documentation>
			Convert css:before and css:after elements back to pseudo-element rules.
		</p:documentation>
		<p:input port="stylesheet">
			<p:document href="collapse-pseudo-elements.xsl"/>
		</p:input>
	</p:xslt>
	
</p:pipeline>
