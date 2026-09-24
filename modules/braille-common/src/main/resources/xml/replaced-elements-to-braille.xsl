<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="3.0"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:css="http://www.daisy.org/ns/pipeline/braille-css"
                xmlns:s="org.daisy.pipeline.braille.css.xpath.Style"
                xmlns:html="http://www.w3.org/1999/xhtml"
                xmlns:math="http://www.w3.org/1998/Math/MathML"
                xmlns:ReplacedElementsBrailleTranslator="org.daisy.pipeline.braille.common.ReplacedElementsBrailleTranslator"
                exclude-result-prefixes="#all">

	<xsl:param name="text-transforms" as="map(xs:string,item())" required="yes"/>

	<xsl:import href="http://www.daisy.org/pipeline/modules/braille/css-utils/library.xsl"/>

	<xsl:variable name="TEXT_TRANSFORM_NONE" as="item()" select="css:parse-stylesheet('text-transform: none')"/>
	<xsl:variable name="BRAILLE_CHARSET_UNICODE" as="item()" select="css:parse-stylesheet('braille-charset: unicode')"/>

	<xsl:template match="math:math">
		<xsl:param name="style" tunnel="yes" as="item()?"/>
		<xsl:param name="language" tunnel="yes" as="xs:string?" select="()"/>
		<xsl:variable name="text-transform" as="item()?" select="s:get($style,'text-transform')"/>
		<xsl:variable name="text-transform" as="item()?"
		              select="if (exists($text-transform))
		                      then $text-transforms(string($text-transform))
		                      else ()"/>
		<xsl:variable name="text-transform" as="item()"
		              select="if (exists($text-transform))
		                      then $text-transform
		                      else $text-transforms('auto')"/>
		<xsl:variable name="mathml" as="element(math:math)">
			<xsl:choose>
				<xsl:when test="@xml:lang or empty($language)">
					<xsl:sequence select="."/>
				</xsl:when>
				<xsl:otherwise>
					<xsl:copy>
						<xsl:attribute name="xml:lang" select="$language"/>
						<xsl:sequence select="@*|node()"/>
					</xsl:copy>
				</xsl:otherwise>
			</xsl:choose>
		</xsl:variable>
		<xsl:try>
			<xsl:apply-templates mode="clean"
			                     select="ReplacedElementsBrailleTranslator:transform($text-transform,$mathml,'mathml')">
				<xsl:with-param name="element-name" select="QName(namespace-uri(parent::*),'span')"/>
				<xsl:with-param name="class" select="'math'"/>
			</xsl:apply-templates>
			<xsl:catch>
				<!-- error already logged in Java -->
				<xsl:next-match/>
			</xsl:catch>
		</xsl:try>
	</xsl:template>

	<!-- this needs to be handled elsewhere because the element may reference an in-memory file -->
	<xsl:template match="html:object">
		<xsl:next-match/>
	</xsl:template>

	<xsl:template mode="#default" match="@*|node()">
		<xsl:copy>
			<xsl:apply-templates mode="#current" select="@*|node()"/>
		</xsl:copy>
	</xsl:template>

	<xsl:template mode="#default" priority="1" match="*">
		<!-- style of the parent element in the source -->
		<xsl:param name="style" tunnel="yes" as="item()?"/>
		<!-- language of the parent element in the source -->
		<xsl:param name="language" tunnel="yes" as="xs:string?" select="()"/>
		<xsl:next-match>
			<xsl:with-param name="style" tunnel="yes" select="css:parse-stylesheet(@style,$style)"/>
			<xsl:with-param name="language" tunnel="yes" select="(@xml:lang/string(),$language)[1]"/>
		</xsl:next-match>
	</xsl:template>

	<!-- rename c:result to span, add xml:lang, modify style -->
	<xsl:template mode="clean" match="*">
		<xsl:param name="element-name" as="xs:QName" required="true"/>
		<xsl:param name="class" as="xs:string?" select="()"/>
		<xsl:param name="style" tunnel="yes" as="item()?"/>
		<xsl:param name="language" tunnel="yes" as="xs:string?"/>
		<xsl:element namespace="{namespace-uri-from-QName($element-name)}"
		             name="{local-name-from-QName($element-name)}">
			<xsl:if test="exists($class)">
				<xsl:attribute name="class" select="$class"/>
			</xsl:if>
			<xsl:sequence select="@* except (@xml:lang|@style|@class)"/>
			<!-- language is handled here as a fallback, in case math translator does not include
			     the attribute or copies it from the input -->
			<!-- assume that if 'include-braille-code-in-language' is specified in the query, the
			     math translator takes care of it -->
			<xsl:variable name="language" as="xs:string" select="(@xml:lang/string(),$language)[1]"/>
			<xsl:if test="exists($language)">
				<xsl:attribute name="xml:lang"
				               select="replace($language,
				                               '^([a-zA-Z]{2,8})(?:-[A-Z][a-z]{3})?(-.+)?$',
				                               '$1-Brai$2')"/>
			</xsl:if>
			<!-- style is handled here, any style included in the result of the math translator is ignored-->
			<xsl:variable name="translated-style" as="item()*">
				<xsl:for-each select="s:iterate($style)">
					<xsl:choose>
						<xsl:when test="exists(s:property(.))">
							<xsl:variable name="property" as="xs:string" select="s:property(.)"/>
							<xsl:variable name="value" as="xs:string" select="string(s:get($style,$property))"/>
							<xsl:choose>
								<xsl:when test="$property='text-transform' and not($value='none')">
									<!-- replaced with 'none' below -->
								</xsl:when>
								<xsl:when test="$property='braille-charset' and not($value='unicode')">
									<!-- replaced below -->
								</xsl:when>
								<xsl:when test="$property='hyphens' and $value='auto'">
									<!-- manual (initial) -->
								</xsl:when>
								<xsl:otherwise>
									<xsl:sequence select="."/>
								</xsl:otherwise>
							</xsl:choose>
						</xsl:when>
						<xsl:when test="exists(s:selector(.))">
							<!-- not processing nested rules -->
							<xsl:sequence select="."/>
						</xsl:when>
						<xsl:otherwise>
							<!-- can not happen -->
						</xsl:otherwise>
					</xsl:choose>
				</xsl:for-each>
			</xsl:variable>
			<xsl:variable name="translated-style" as="item()"
			              select="s:merge(($TEXT_TRANSFORM_NONE,$BRAILLE_CHARSET_UNICODE,$translated-style))"/>
			<xsl:sequence select="css:style-attribute(css:serialize-stylesheet($translated-style,$style))"/>
			<xsl:sequence select="node()"/>
		</xsl:element>
	</xsl:template>

</xsl:stylesheet>
