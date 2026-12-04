<?xml version="1.0" encoding="UTF-8"?>
<!-- <xsl:package version="3.0" -->
<!--              name="http://www.daisy.org/pipeline/modules/css-utils/library.xsl" -->
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="3.0"
             xmlns:xs="http://www.w3.org/2001/XMLSchema"
             xmlns:map="http://www.w3.org/2005/xpath-functions/map"
             xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
             xmlns:f="http://www.daisy.org/ns/pipeline/internal-functions"
             xmlns:d="http://www.daisy.org/ns/pipeline/data"
             xmlns:c="http://www.w3.org/ns/xproc-step"
             exclude-result-prefixes="#all"
             >

	<!-- <xsl:expose component="function" names="pf:css-to-fileset" visibility="public"/> -->

	<xsl:import href="http://www.daisy.org/pipeline/modules/file-utils/library.xsl"/>

	<xsl:function name="pf:css-to-fileset" as="element(d:fileset)">
		<xsl:param name="css-uri" as="xs:string"/>
		<xsl:param name="context.fileset" as="document-node(element(d:fileset))?"/>
		<xsl:param name="context.in-memory" as="document-node()*"/>
		<xsl:variable name="css" as="xs:string?" select="f:load($css-uri,$context.fileset,$context.in-memory)"/>
		<d:fileset>
			<xsl:attribute name="xml:base" select="$css-uri"/>
			<xsl:for-each select="($css-uri,
			                       if ($css) then pf:css-to-fileset($css,$css-uri,$context.fileset,$context.in-memory)
			                       else ())">
				<xsl:variable name="href" select="."/>
				<xsl:variable name="file-in-context" as="element(d:file)?"
							  select="$context.fileset//d:file[resolve-uri(@href,base-uri(.))=$href][1]"/>
				<d:file href="{pf:relativize-uri($href,$css-uri)}">
					<xsl:choose>
						<xsl:when test="$file-in-context[@original-href]">
							<xsl:sequence select="$file-in-context/@original-href"/>
						</xsl:when>
						<xsl:when test="$file-in-context"/>
						<xsl:otherwise>
							<xsl:attribute name="original-href" select="$href"/>
						</xsl:otherwise>
					</xsl:choose>
					<xsl:if test="pf:get-extension($href)='css'">
						<xsl:attribute name="media-type" select="'text/css'"/>
					</xsl:if>
				</d:file>
			</xsl:for-each>
		</d:fileset>
	</xsl:function>

	<xsl:function name="pf:css-to-fileset" as="xs:string*">
		<xsl:param name="css" as="xs:string"/>
		<xsl:param name="css-base" as="xs:string"/>
		<xsl:param name="context.fileset" as="document-node(element(d:fileset))?"/>
		<xsl:param name="context.in-memory" as="document-node()*"/>
		<xsl:analyze-string select="$css" regex="@import\s+(.*?)(\s*|\s+[^)].*);">
			<xsl:matching-substring>
				<xsl:variable name="url" select="f:parse-css-url(replace(regex-group(1),'^url\(\s*(.*?)\s*\)$','$1'))"/>
				<xsl:if test="$url">
					<xsl:variable name="url" select="resolve-uri($url,$css-base)"/>
					<!-- TODO: remove query fragments -->
					<xsl:sequence select="$url"/>
					<xsl:if test="pf:get-extension($url)='css'">
						<xsl:variable name="css" as="xs:string?"
						              select="f:load($url,$context.fileset,$context.in-memory)"/>
						<xsl:if test="exists($css)">
							<xsl:sequence select="pf:css-to-fileset($css,$url,$context.fileset,$context.in-memory)"/>
						</xsl:if>
					</xsl:if>
				</xsl:if>
			</xsl:matching-substring>
			<xsl:non-matching-substring>
				<xsl:analyze-string select="." regex="url\(\s*(.*?)\s*\)">
					<xsl:matching-substring>
						<xsl:variable name="url" select="f:parse-css-url(regex-group(1))"/>
						<xsl:if test="$url and not(starts-with($url,'data:'))">
							<xsl:variable name="url" select="resolve-uri($url,$css-base)"/>
							<xsl:sequence select="$url"/>
							<xsl:if test="pf:get-extension($url)='css'">
								<xsl:variable name="css" as="xs:string?"
								              select="f:load($url,$context.fileset,$context.in-memory)"/>
								<xsl:if test="exists($css)">
									<xsl:sequence select="pf:css-to-fileset($css,$url,$context.fileset,$context.in-memory)"/>
								</xsl:if>
							</xsl:if>
						</xsl:if>
					</xsl:matching-substring>
				</xsl:analyze-string>
			</xsl:non-matching-substring>
		</xsl:analyze-string>
	</xsl:function>

	<xsl:function name="f:parse-css-url" as="xs:string?">
		<xsl:param name="url" as="xs:string"/>
		<xsl:sequence select="if (matches($url,'''(.*?)''')) then replace($url,'''(.*?)''','$1')
		                      else if (matches($url,'&quot;(.*?)&quot;')) then replace($url,'&quot;(.*?)&quot;','$1')
		                      else if (matches($url,'^[^''&quot;]') and not(matches($url,'^attr\('))) then $url
		                      else ()"
		              />
	</xsl:function>

	<xsl:function name="f:load" as="xs:string?">
		<xsl:param name="url" as="xs:string"/>
		<xsl:param name="context.fileset" as="document-node(element(d:fileset))?"/>
		<xsl:param name="context.in-memory" as="document-node()*"/>
		<xsl:variable name="file" as="element(d:file)?"
		              select="$context.fileset//d:file[resolve-uri(@href,base-uri(.))=$url][1]"/>
		<xsl:choose>
			<xsl:when test="$file[@original-href]">
				<xsl:variable name="url" select="$file/resolve-uri(@original-href,base-uri(.))"/>
				<xsl:variable name="url" select="if (matches($url,'^file:') and contains($url,'!/'))
				                                 then replace($url,'^file:','jar:file:')
				                                 else $url"/>
				<xsl:if test="unparsed-text-available($url)">
					<xsl:sequence select="unparsed-text($url)"/>
				</xsl:if>
			</xsl:when>
			<xsl:when test="$file">
				<xsl:sequence select="$context.in-memory[/c:data][base-uri(/*)=$url][1]/string(.)"/>
			</xsl:when>
			<xsl:otherwise>
				<xsl:variable name="url" select="if (matches($url,'^file:') and contains($url,'!/'))
				                                 then replace($url,'^file:','jar:file:')
				                                 else $url"/>
				<xsl:if test="unparsed-text-available($url)">
					<xsl:sequence select="unparsed-text($url)"/>
				</xsl:if>
			</xsl:otherwise>
		</xsl:choose>
	</xsl:function>

	<doc xmlns="http://www.oxygenxml.com/ns/doc/xsl">
		<desc>
			<p>Test whether a media query matches a medium.</p>
		</desc>
	</doc>
	<xsl:function name="pf:media-query-matches" as="xs:boolean"
	              xmlns:CssMediaFunctions="org.daisy.pipeline.css.saxon.impl.CssMediaFunctionProvider$CssMediaFunctions">
		<xsl:param name="media-query" as="xs:string"/>
		<xsl:param name="medium" as="item()*"/> <!-- xs:string | map() | item() -->
		<xsl:sequence select="CssMediaFunctions:matches($media-query,$medium)">
			<!--
			    Implemented in ../../java/org.daisy/pipeline/css/saxon/impl/CssMediaFunctionProvider.java
			-->
		</xsl:sequence>
	</xsl:function>

	<doc xmlns="http://www.oxygenxml.com/ns/doc/xsl">
		<desc>
			<p>Parse a media query and select a Medium object based on it.</p>
			<p>The argument may also be a map, or an already parsed medium in the form of a Medium
			object.</p>
			<p>If a sequence of arguments is provided, a single medium combining all the features is
			returned. Duplicate features are not allowed.</p>
		</desc>
	</doc>
	<xsl:function name="pf:css-parse-medium" as="item()"
	              xmlns:CssMediaFunctions="org.daisy.pipeline.css.saxon.impl.CssMediaFunctionProvider$CssMediaFunctions">
		<xsl:param name="medium" as="item()*"/> <!-- xs:string | map() | item() -->
		<xsl:sequence select="CssMediaFunctions:parse($medium)">
			<!--
			    Implemented in ../../java/org/daisy/pipeline/css/saxon/impl/CssMediaFunctionProvider.java
			-->
		</xsl:sequence>
	</xsl:function>

	<doc xmlns="http://www.oxygenxml.com/ns/doc/xsl">
		<desc>
			<p>Parse a style sheet parameter set string and return it as a map.</p>
			<p>The argument may also be an already parsed parameter set in the form of a
			map or c:param-set document.</p>
			<p>If a sequence of arguments is provided, a single map containing all the
			parameters is returned. In case of duplicates, the first occurence wins.</p>
		</desc>
	</doc>
	<xsl:function name="pf:css-parse-param-set" as="map(xs:string,item())"
	              xmlns:StylesheetParametersParser="org.daisy.pipeline.css.impl.StylesheetParametersParser">
		<xsl:param name="param-set" as="item()*"/> <!-- xs:string | map() | document-node() | element() -->
		<xsl:map>
			<xsl:for-each select="$param-set">
				<xsl:choose>
					<xsl:when test=". instance of map(*)">
						<xsl:if test="map:size(.)&gt;0">
							<xsl:sequence select="."/>
						</xsl:if>
					</xsl:when>
					<xsl:when test=". instance of document-node() or . instance of element()">
						<xsl:for-each select=".//c:param[not(@namespace[not(.='')])]">
							<xsl:map-entry key="string(@name)">
								<xsl:choose>
									<xsl:when test="matches(@value,'^(0|-?[1-9][0-9]*)$')">
										<xsl:sequence select="xs:integer(number(@value))"/>
									</xsl:when>
									<xsl:when test="@value='true'">
										<xsl:sequence select="true()"/>
									</xsl:when>
									<xsl:when test="@value='false'">
										<xsl:sequence select="false()"/>
									</xsl:when>
									<xsl:otherwise>
										<xsl:sequence select="string(@value)"/>
									</xsl:otherwise>
								</xsl:choose>
							</xsl:map-entry>
						</xsl:for-each>
					</xsl:when>
					<xsl:when test=". castable as xs:string">
						<xsl:sequence select="StylesheetParametersParser:parse(string(.))">
							<!--
							    Implemented in ../../java/org/daisy/pipeline/css/saxon/impl/CssParseParamSetFunctionProvider.java
							-->
						</xsl:sequence>
					</xsl:when>
					<xsl:otherwise>
						<!--
						    note that this does not trigger an error when the function is called from XProc
						-->
						<xsl:message terminate="yes">illegal argument</xsl:message>
					</xsl:otherwise>
				</xsl:choose>
			</xsl:for-each>
		</xsl:map>
	</xsl:function>

	<doc xmlns="http://www.oxygenxml.com/ns/doc/xsl">
		<desc>
			<p>Parse a speech CSS style sheet.</p>
			<p>The style sheet must be specified as a collection of zero or more attribute nodes. A
			`tts:text-transform` attribute is parsed as a `@text-transform` rule. A `tts:before` or
			`tts:after` attribute is parsed as the content property of a nested `::before` or
			`::after` rule. A `tts:*` attribute with the name of a property is parsed as a property
			declaration. `attr()` values in `content` properties are evaluated.</p>
			<p>The return value is an optional `InlineStyle` item.</p>
		</desc>
	</doc>
	<xsl:function name="pf:css-speech-parse" as="item()?"
	              xmlns:Style="org.daisy.pipeline.css.speech.saxon.impl.SpeechCssStyleFunctionProvider$Style">
		<xsl:param name="style" as="attribute(*)*"/>
		<xsl:sequence select="Style:parse($style)">
			<!--
			    Implemented in ../../java/org/daisy/pipeline/css/speech/saxon/impl/SpeechCssStyleFunctionProvider.java
			-->
		</xsl:sequence>
	</xsl:function>

</xsl:stylesheet>
