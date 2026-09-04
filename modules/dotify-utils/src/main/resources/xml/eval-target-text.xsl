<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="2.0"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:css="http://www.daisy.org/ns/pipeline/braille-css"
                exclude-result-prefixes="#all">

    <xsl:template match="@*|node()">
        <xsl:param name="source-lang" tunnel="yes" select="()"/>
        <xsl:param name="result-lang" tunnel="yes" select="()"/>
        <xsl:copy>
            <xsl:sequence select="@*"/>
            <xsl:apply-templates>
                <xsl:with-param name="source-lang" tunnel="yes" select="(@xml:lang/string(.),$source-lang)[1]"/>
                <xsl:with-param name="result-lang" tunnel="yes" select="(@xml:lang/string(.),$result-lang)[1]"/>
            </xsl:apply-templates>
        </xsl:copy>
    </xsl:template>

    <xsl:template match="css:text[@target]" mode="#default copy-text-content">
        <xsl:if test="@css:white-space">
            <xsl:message select="concat('white-space:',@css:white-space,' could not be applied to target-text()')"/>
        </xsl:if>
        <xsl:variable name="target" select="@target"/>
        <xsl:variable name="target" select="//*[@css:id=$target][1]"/>
        <xsl:if test="$target">
            <xsl:apply-templates mode="copy-text-content" select="$target">
                <xsl:with-param name="anchor" select="@target"/>
                <xsl:with-param name="source-lang" tunnel="yes" select="$target/ancestor::*[@xml:lang][1]/@xml:lang"/>
            </xsl:apply-templates>
        </xsl:if>
    </xsl:template>

    <xsl:template mode="copy-text-content" match="*">
        <xsl:param name="source-lang" tunnel="yes" select="()"/>
        <xsl:param name="result-lang" tunnel="yes" select="()"/>
        <xsl:param name="anchor" as="xs:string?" select="()"/>
        <xsl:variable name="source-lang" select="(@xml:lang/string(.),$source-lang)[1]"/>
        <xsl:choose>
            <xsl:when test="$anchor or $source-lang[not(.=$result-lang)]">
                <css:box type="inline">
                    <xsl:if test="$anchor">
                        <xsl:attribute name="css:anchor" select="$anchor"/>
                    </xsl:if>
                    <xsl:if test="$source-lang[not(.=$result-lang)]">
                        <xsl:attribute name="xml:lang" select="$source-lang"/>
                    </xsl:if>
                    <xsl:apply-templates mode="#current" select="text()|*">
                        <xsl:with-param name="source-lang" tunnel="yes" select="$source-lang"/>
                        <xsl:with-param name="result-lang" tunnel="yes" select="$source-lang"/>
                    </xsl:apply-templates>
                </css:box>
            </xsl:when>
            <xsl:otherwise>
                <xsl:apply-templates mode="#current" select="text()|*"/>
            </xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template mode="copy-text-content" match="text()">
        <xsl:sequence select="."/>
    </xsl:template>

</xsl:stylesheet>
