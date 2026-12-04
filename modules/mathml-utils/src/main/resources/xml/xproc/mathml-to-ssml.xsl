<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="2.0"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
                xmlns:m="http://www.w3.org/1998/Math/MathML"
                xmlns:tts="http://www.daisy.org/ns/pipeline/tts"
                exclude-result-prefixes="#all">

    <xsl:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xsl"/>

    <xsl:function name="pf:mathml-to-ssml" as="element()?"
                  xmlns:MathMLToSSML="org.daisy.pipeline.mathml.tts.saxon.impl.MathMLToSSMLFunctionProvider$MathMLToSSML">
        <xsl:param name="mathml" as="element(m:math)"/>
        <xsl:param name="language" as="xs:string"/>
        <xsl:param name="style" as="item()?"/>
        <xsl:variable name="ssml" select="MathMLToSSML:transform($mathml,$language,$style)">
            <!-- Implemented in ../../../java/org/daisy/pipeline/mathml/tts/saxon/impl/MathMLToSSMLFunctionProvider.java  -->
        </xsl:variable>
        <xsl:sequence select="if ($ssml instance of document-node()) then $ssml/* else $ssml"/>
    </xsl:function>

    <xsl:template match="*[@xml:lang|@lang]" priority="1">
        <xsl:next-match>
            <xsl:with-param name="lang" tunnel="yes" select="string((@xml:lang,@lang)[1])"/>
        </xsl:next-match>
    </xsl:template>

    <xsl:template match="@*|node()">
        <xsl:copy>
            <xsl:apply-templates select="@*|node()"/>
        </xsl:copy>
    </xsl:template>

    <!-- px:mathml-to-ssml ensures every m:math has a @id -->
    <xsl:template match="m:math[@id]" priority="1.1">
        <xsl:param name="lang" tunnel="yes" as="xs:string" select="'und'"/>
        <xsl:variable name="mathml" as="element()" select="."/>
        <!-- FIXME: inherited styles are currently not taken into account -->
        <xsl:variable name="style" as="attribute()*" select="@tts:text-transform"/>
        <xsl:variable name="style" as="item()?" select="pf:css-speech-parse($style)"/>
        <xsl:variable name="ssml" as="element()?"
                      select="pf:mathml-to-ssml(.,(@xml:lang/string(.),$lang)[1],$style)"/>
        <!-- make sure the SSML has the same id as the input, and that other attributes are copied too -->
        <xsl:for-each select="$ssml">
            <xsl:copy>
                <xsl:sequence select="$mathml/(@id,@xml:lang,@tts:* except @tts:text-transform)"/>
                <xsl:apply-templates select="(@* except (@id|@xml:lang|@tts:text-transform))|node()"/>
            </xsl:copy>
        </xsl:for-each>
    </xsl:template>

</xsl:stylesheet>
