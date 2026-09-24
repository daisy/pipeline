<?xml version="1.1" encoding="UTF-8"?>
<p:pipeline xmlns:p="http://www.w3.org/ns/xproc" version="1.0"
            xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
            xmlns:cx="http://xmlcalabash.com/ns/extensions"
            xmlns:xs="http://www.w3.org/2001/XMLSchema"
            xmlns:c="http://www.w3.org/ns/xproc-step"
            xmlns:louis="http://liblouis.org/liblouis"
            type="louis:translate-mathml" name="main"
            exclude-inline-prefixes="#all">
    
    <p:documentation xmlns="http://www.w3.org/1999/xhtml">
        <p>Translate a MathML document to Braille using liblouisutdml.</p>
    </p:documentation>
    
    <p:option name="math-code" required="true"/>
    <p:option name="math-code-for-language-tag" cx:as="xs:string?" select="()"/>
    
    <p:import href="translate-file.xpl">
        <p:documentation>
            louis:translate-file
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/file-utils/library.xpl">
        <p:documentation>
            px:mkdir
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/fileset-utils/library.xpl">
        <p:documentation>
            px:fileset-create
            px:fileset-add-entry
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/common-utils/library.xpl">
        <p:documentation>
            px:assert
        </p:documentation>
    </p:import>
    
    <px:fileset-create base="http://www.daisy.org/pipeline/modules/braille/liblouis-mathml/lbu_files/"/>
    <px:fileset-add-entry name="styles">
        <p:with-option name="href" select="concat(lower-case($math-code), '.cfg')"/>
    </px:fileset-add-entry>
    <p:sink/>
    
    <px:mkdir>
        <p:with-option name="href" select="//c:param[@name='temp-dir' and not(@namespace[not(.='')])][1]/@value">
            <p:pipe step="main" port="parameters"/>
        </p:with-option>
    </px:mkdir>
    
    <px:assert message="'temp-dir' parameter is required">
        <p:input port="source">
            <p:pipe step="main" port="source"/>
        </p:input>
        <p:with-option name="test" select="exists(//c:param[@name='temp-dir' and not(@namespace[not(.='')])])">
            <p:pipe step="main" port="parameters"/>
        </p:with-option>
    </px:assert>
    
    <louis:translate-file>
        <p:input port="styles">
            <p:pipe step="styles" port="result.fileset"/>
        </p:input>
        <p:input port="semantics">
            <p:empty/>
        </p:input>
        <p:with-param name="page-width" port="page-layout" select="200.0"/>
        <p:with-option name="temp-dir" select="//c:param[@name='temp-dir' and not(@namespace[not(.='')])][1]/@value">
            <p:pipe step="main" port="parameters"/>
        </p:with-option>
    </louis:translate-file>
    
    <p:delete match="/*/@pages"/>
    <p:rename match="/*" new-name="c:result"/>
    
    <p:choose>
        <p:variable name="lang" select="if (. instance of element())
                                        then @xml:lang
                                        else /*/@xml:lang">
            <p:documentation>When this step is called from XSLT, through the
            ReplacedElementsBrailleTranslator:transform XPath function, source may be an element,
            not a document.</p:documentation>
            <p:pipe step="main" port="source"/>
        </p:variable>
        <p:when test="exists($lang)">
            <p:add-attribute match="/*" attribute-name="xml:lang">
                <p:with-option name="attribute-value" select="if (exists($math-code-for-language-tag))
                                                              then concat(
                                                                     replace($lang,
                                                                             '^([a-zA-Z]{2,8})(?:-[A-Z][a-z]{3})?(-.+)?$',
                                                                             '$1-Brai$2'),
                                                                     '-t-',$lang,'-x0-',$math-code-for-language-tag)
                                                              else $lang"/>
            </p:add-attribute>
        </p:when>
        <p:otherwise>
            <p:identity/>
        </p:otherwise>
    </p:choose>
    
    <p:string-replace match="/c:result/text()"
                      replace="translate(replace(., '&#x0A;&#x0C;$', ''), ' ', '&#x2800;')"/>
    
</p:pipeline>
