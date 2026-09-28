<?xml version="1.0" encoding="UTF-8"?>
<p:declare-step xmlns:p="http://www.w3.org/ns/xproc" version="1.0"
                xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
                xmlns:pxi="http://www.daisy.org/ns/pipeline/xproc/internal"
                xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
                xmlns:c="http://www.w3.org/ns/xproc-step"
                xmlns:cx="http://xmlcalabash.com/ns/extensions"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:map="http://www.w3.org/2005/xpath-functions/map"
                xmlns:d="http://www.daisy.org/ns/pipeline/data"
                xmlns:css="http://www.daisy.org/ns/pipeline/braille-css"
                xmlns:ocf="urn:oasis:names:tc:opendocument:xmlns:container"
                xmlns:html="http://www.w3.org/1999/xhtml"
                xmlns:epub="http://www.idpf.org/2007/ops"
                xmlns:opf="http://www.idpf.org/2007/opf"
                xmlns:dc="http://purl.org/dc/elements/1.1/"
                xmlns:rendition="http://www.idpf.org/2013/rendition"
                exclude-inline-prefixes="#all"
                type="px:epub3-to-epub3"
                name="main">
    
    <p:input port="source.fileset" primary="true"/>
    <p:input port="source.in-memory" sequence="true">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>Must include exactly one navigation document, which should be marked with a
            <code>role</code> attribute with value <code>nav</code> in the fileset manifest.</p>
        </p:documentation>
    </p:input>
    
    <p:output port="result.fileset" primary="true"/>
    <p:output port="result.in-memory" sequence="true">
        <p:pipe step="add-braille-rendition" port="in-memory"/>
    </p:output>
    
    <p:input port="metadata" sequence="true">
        <p:empty/>
    </p:input>
    
    <!-- for tests -->
    <p:input port="ebraille-metadata" sequence="true">
        <p:empty/>
    </p:input>
    
    <p:option name="result-base" required="false">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>If not specified, will not copy EPUB before modifying it.</p>
        </p:documentation>
    </p:option>
    <p:option name="update-lang-attributes" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="update-identifier-in-content-docs" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="update-title-in-content-docs" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="ensure-pagenum-text" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="ensure-section-headings" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="braille" cx:as="xs:boolean" select="false()"/>
    <p:option name="ebraille-compatibility" cx:as="xs:string?" select="()">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>When a braille rendition is added, ensure the output is a valid eBraille publication.</p>
            <p>"Soft" means be compatible with the eBraille standard as much as possible, but don't break
            other features.</p>
        </p:documentation>
    </p:option>
    <p:option name="ebraille-stylesheet" cx:as="xs:string*" select="()">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>CSS style sheets to be attached to the HTML documents.</p>
            <p>Sequence of absolute URIs of files that exist on disk.</p>
        </p:documentation>
    </p:option>
    <p:option name="tts" required="false" select="'default'" cx:as="xs:string"/>
    <p:option name="sentence-detection" required="false" select="'false'" cx:as="xs:string"/>
    <p:option name="braille-translator" select="''"/>
    <p:option name="stylesheet" select="''">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>CSS style sheets as space separated list of absolute URIs.</p>
        </p:documentation>
    </p:option>
    <p:option name="stylesheet-parameters" select="map{}"/> <!-- (map(xs:string,item()) | xs:string)* -->
    <p:option name="lexicon" cx:as="xs:anyURI*" select="()">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>PLS lexicons as list of absolute URIs.</p>
        </p:documentation>
    </p:option>
    <p:option name="apply-document-specific-stylesheets" select="'false'" cx:as="xs:string"/>
    <p:option name="set-default-rendition-to-braille" select="false()" cx:as="xs:boolean">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>Note that when the ebraille-compatibility option is set, the default rendition is
            always the braille rendition.</p>
        </p:documentation>
    </p:option>
    <p:option name="delete-original-rendition" select="false()" cx:as="xs:boolean">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>Delete the original rendition if a braille rendition is created.</p>
        </p:documentation>
    </p:option>
    <p:option name="content-media-types" select="'application/xhtml+xml'">
        <!--
            space separated list of content document media-types to include in the braille rendition
        -->
    </p:option>
    <p:input port="tts-config">
        <p:inline><d:config/></p:inline>
    </p:input>
    <p:option name="tts-audio-file-type" select="'audio/mpeg'">
      <p:documentation xmlns="http://www.w3.org/1999/xhtml">
        <p>The desired file type of the generated audio files, specified as a MIME type.</p>
        <p>Examples:</p>
        <ul>
          <li>"audio/mpeg"</li>
          <li>"audio/x-wav" (but note that this is not a core media type)</li>
        </ul>
      </p:documentation>
    </p:option>
    <p:option name="sentence-class" required="false" select="''"/>
    <p:output port="temp-audio-files">
        <p:documentation>
            List of audio files generated by the TTS step. May be deleted when the result fileset is
            stored.
        </p:documentation>
        <p:pipe step="add-mediaoverlays" port="temp-audio.fileset"/>
    </p:output>
    <p:option name="include-tts-log" select="'false'">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>Whether or not to make the TTS log available on the "tts-log" port.</p>
        </p:documentation>
    </p:option>
    <p:output port="tts-log" sequence="true">
        <p:pipe step="add-mediaoverlays" port="log"/>
    </p:output>
    <p:option name="temp-dir" required="false" select="''">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <p>Empty directory dedicated to this step. If set, the directory will be used to store
            audio files. If not set, the audio files will be stored in temporary directory that is
            automatically created.</p>
        </p:documentation>
    </p:option>
    
    <p:import href="http://www.daisy.org/pipeline/modules/common-utils/library.xpl">
        <p:documentation>
            px:error
            px:message
            px:tokenize
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/file-utils/library.xpl">
        <p:documentation>
            px:set-base-uri
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/fileset-utils/library.xpl">
        <p:documentation>
            px:fileset-create
            px:fileset-add-entry
            px:fileset-join
            px:fileset-rebase
            px:fileset-copy
            px:fileset-load
            px:fileset-filter
            px:fileset-update
            px:fileset-intersect
            px:fileset-diff
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/html-utils/library.xpl">
        <p:documentation>
            px:html-outline
            px:html-break-detect
            px:html-unwrap-words
            px:html-load
        </p:documentation>
    </p:import>
    <p:import href="../library.xpl">
        <p:documentation>
            px:epub-rename-files
            px:epub3-create-mediaoverlays
            px:epub3-add-mediaoverlays
            px:epub3-add-metadata
            px:epub3-label-pagebreaks-from-nav
            px:opf-spine-to-fileset
            px:tts-for-epub3
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/braille/common-utils/library.xpl">
        <p:documentation>
            px:transform
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xpl">
        <p:documentation>
            px:css-cascade
            px:css-detach
            px:sass-compile
            px:css-to-fileset
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/tts-common/library.xpl">
        <p:documentation>
            px:isolate-skippable
        </p:documentation>
    </p:import>
    <p:import href="../ocf/opf-manifest-to-fileset.xpl">
        <p:documentation>
            pxi:opf-manifest-to-fileset
        </p:documentation>
    </p:import>
    <cx:import href="http://www.daisy.org/pipeline/modules/braille/common-utils/library.xsl" type="application/xslt+xml">
        <p:documentation>
            pf:get-braille-code-info
        </p:documentation>
    </cx:import>
    <cx:import href="http://www.daisy.org/pipeline/modules/file-utils/library.xsl" type="application/xslt+xml">
        <p:documentation>
            pf:relativize-uri
            pf:longest-common-uri
        </p:documentation>
    </cx:import>
    <cx:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xsl" type="application/xslt+xml">
        <p:documentation>
            pf:css-parse-param-set
        </p:documentation>
    </cx:import>

    <p:declare-step type="pxi:html-insert-sync-points">
        <p:input port="source" sequence="true"/>
        <p:output port="result" sequence="true"/>
        <!--
            Implemented in ../../../java/org/daisy/pipeline/epub/calabash/impl/HtmlInsertSyncPointsStep.java
        -->
    </p:declare-step>
    
    <p:variable name="parameter-map" select="pf:css-parse-param-set($stylesheet-parameters)"> <!-- cx:as="map(xs:string,item())" -->
        <!-- takes first in case of duplicates -->
    </p:variable>
    
    <p:identity>
        <p:input port="source">
            <p:pipe step="main" port="source.fileset"/>
        </p:input>
    </p:identity>
    
    <!--
        Make sure that the base uri of the fileset is the directory containing the mimetype
        file. This will normally also eliminate any relative hrefs starting with "..", which is
        needed because px:fileset-copy errors when it encounters these.
    -->
    <p:choose>
        <p:when test="//d:file[matches(@href,'^(.+/)?mimetype$')]">
            <px:fileset-rebase>
                <p:with-option name="new-base"
                               select="//d:file[matches(@href,'^(.+/)?mimetype$')][1]
                                       /replace(resolve-uri(@href,base-uri(.)),'mimetype$','')"/>
            </px:fileset-rebase>
        </p:when>
        <p:otherwise>
            <px:error code="XXXXX" message="Fileset must contain a 'mimetype' file"/>
        </p:otherwise>
    </p:choose>
    
    <!--
        copy EPUB to new location
    -->
    <p:choose name="maybe-copy" px:progress="2/16">
        <p:when test="p:value-available('result-base')">
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="copy" port="result.in-memory"/>
            </p:output>
            <px:fileset-copy name="copy" px:progress="1">
                <p:with-option name="target" select="$result-base"/>
                <p:input port="source.in-memory">
                    <p:pipe step="main" port="source.in-memory"/>
                </p:input>
            </px:fileset-copy>
        </p:when>
        <p:otherwise>
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="main" port="source.in-memory"/>
            </p:output>
            <p:identity/>
        </p:otherwise>
    </p:choose>
    
    <!--
        Add metadata
    -->
    <p:sink/>
    <p:count>
        <p:input port="source">
            <p:pipe step="main" port="metadata"/>
        </p:input>
    </p:count>
    <p:choose name="add-metadata" px:progress="1/16">
        <p:when test="/*=0">
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="maybe-copy" port="in-memory"/>
            </p:output>
            <p:sink/>
            <p:identity>
                <p:input port="source">
                    <p:pipe step="maybe-copy" port="fileset"/>
                </p:input>
            </p:identity>
        </p:when>
        <p:otherwise>
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="add" port="result.in-memory"/>
            </p:output>
            <p:sink/>
            <!-- note that px:epub3-add-metadata does not support multiple renditions in the fileset -->
            <px:epub3-add-metadata name="add" px:message="Adding metadata" px:progress="1">
                <p:input port="source.fileset">
                    <p:pipe step="maybe-copy" port="fileset"/>
                </p:input>
                <p:input port="source.in-memory">
                    <p:pipe step="maybe-copy" port="in-memory"/>
                </p:input>
                <p:input port="metadata">
                    <p:pipe step="main" port="metadata"/>
                </p:input>
            </px:epub3-add-metadata>
        </p:otherwise>
    </p:choose>
    
    <!--
        Update metadata in content documents and lang attributes in package and content documents
    -->
    <p:choose name="update-lang-attributes-and-html-meta" px:progress="2/16">
        <p:when test="'true'=($update-lang-attributes,
                              $update-identifier-in-content-docs,
                              $update-title-in-content-docs)">
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="update-html" port="in-memory"/>
            </p:output>
            <!-- load default rendition -->
            <px:fileset-filter media-types="application/oebps-package+xml"/>
            <p:delete match="d:file[preceding::d:file]"/>
            <px:fileset-load name="package-doc">
                <p:input port="in-memory">
                    <p:pipe step="add-metadata" port="in-memory"/>
                </p:input>
            </px:fileset-load>
            <p:choose name="update-package-doc" px:progress="1/10">
                <!-- only do something when there is exactly one dc:language -->
                <p:when test="($update-lang-attributes='true' and count(/*/opf:metadata/dc:language)=1)">
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="update" port="result.in-memory"/>
                    </p:output>
                    <p:variable name="language" select="/*/opf:metadata/dc:language/string(.)"/>
                    <p:add-attribute px:message="Updating dc:language in OPF to '{$language}'"
                                     px:progress="1/10"
                                     match="/*" attribute-name="xml:lang" name="package-doc-with-new-lang">
                        <p:with-option name="attribute-value" select="$language"/>
                    </p:add-attribute>
                    <p:sink/>
                    <px:fileset-update name="update" px:progress="9/10">
                        <p:input port="source.fileset">
                            <p:pipe step="add-metadata" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="add-metadata" port="in-memory"/>
                        </p:input>
                        <p:input port="update.fileset">
                            <p:pipe step="package-doc" port="result.fileset"/>
                        </p:input>
                        <p:input port="update.in-memory">
                            <p:pipe step="package-doc-with-new-lang" port="result"/>
                        </p:input>
                    </px:fileset-update>
                </p:when>
                <p:otherwise>
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="add-metadata" port="in-memory"/>
                    </p:output>
                    <p:sink/>
                    <p:identity>
                        <p:input port="source">
                            <p:pipe step="add-metadata" port="fileset"/>
                        </p:input>
                    </p:identity>
                </p:otherwise>
            </p:choose>
            <p:choose name="update-html" px:progress="9/10">
                <p:xpath-context>
                    <p:pipe step="package-doc" port="result"/>
                </p:xpath-context>
                <!--
                    * only update lang attributes when there is exactly one dc:language
                    * only update title element if there is at least one dc:title
                -->
                <p:when test="($update-lang-attributes='true' and count(/*/opf:metadata/dc:language)=1)
                              or $update-identifier-in-content-docs='true'
                              or ($update-title-in-content-docs='true' and exists(/*/opf:metadata/dc:title))">
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="update" port="result.in-memory"/>
                    </p:output>
                    <px:opf-spine-to-fileset px:progress="1/10">
                        <p:input port="source.in-memory">
                            <p:pipe step="update-package-doc" port="in-memory"/>
                        </p:input>
                    </px:opf-spine-to-fileset>
                    <px:fileset-load media-types="application/xhtml+xml" name="html" px:progress="8/10">
                        <p:input port="in-memory">
                            <p:pipe step="update-package-doc" port="in-memory"/>
                        </p:input>
                    </px:fileset-load>
                    <p:sink/>
                    <p:identity>
                        <p:input port="source">
                            <p:pipe step="package-doc" port="result"/>
                        </p:input>
                    </p:identity>
                    <p:choose>
                        <p:when test="$update-lang-attributes='true' and count(/*/opf:metadata/dc:language)=1">
                            <p:variable name="language" select="/*/opf:metadata/dc:language/string(.)"/>
                            <p:identity px:message="Updating 'lang' attributes to '{$language}'"/>
                        </p:when>
                        <p:when test="$update-lang-attributes='true' and count(/*/opf:metadata/dc:language)=0">
                            <p:identity px:message-severity="WARNING"
                                        px:message="Not updating 'lang' attributes. No dc:language present in package document."/>
                        </p:when>
                        <p:when test="$update-lang-attributes='true'">
                            <p:identity px:message-severity="WARNING"
                                        px:message="Not updating 'lang' attributes. More than one dc:language present in package document."/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:choose>
                        <p:when test="$update-identifier-in-content-docs='true'">
                            <p:variable name="identifier"
                                        select="/*/opf:metadata/dc:identifier[@id=root()/*/@unique-identifier]/string(.)"/>
                            <p:identity px:message="Updating &lt;meta name='dc:identifier'&gt; elements to '{$identifier}'"/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:choose>
                        <p:when test="$update-title-in-content-docs='true' and exists(/*/opf:metadata/dc:title)">
                            <p:variable name="title" select="(/*/opf:metadata/dc:title)[1]/string(.)"/>
                            <p:identity px:message="Updating &lt;title&gt; elements to '{$title}'"/>
                        </p:when>
                        <p:when test="$update-lang-attributes='true' and count(/*/opf:metadata/dc:title)=0">
                            <p:identity px:message-severity="WARNING"
                                        px:message="Not updating &lt;title&gt; elements. No dc:title present in package document."/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:for-each name="updated-html">
                        <p:iteration-source>
                            <p:pipe step="html" port="result"/>
                        </p:iteration-source>
                        <p:output port="result"/>
                        <p:xslt>
                            <p:input port="source">
                                <p:pipe step="updated-html" port="current"/>
                                <p:pipe step="package-doc" port="result"/>
                            </p:input>
                            <p:input port="stylesheet">
                                <p:document href="html-derive-meta-from-package-doc.xsl"/>
                            </p:input>
                            <p:with-param name="update-lang-attributes" select="$update-lang-attributes"/>
                            <p:with-param name="update-identifier-in-content-docs" select="$update-identifier-in-content-docs"/>
                            <p:with-param name="update-title-in-content-docs" select="$update-title-in-content-docs"/>
                        </p:xslt>
                    </p:for-each>
                    <p:sink/>
                    <px:fileset-update name="update" px:progress="1/10">
                        <p:input port="source.fileset">
                            <p:pipe step="update-package-doc" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="update-package-doc" port="in-memory"/>
                        </p:input>
                        <p:input port="update.fileset">
                            <p:pipe step="html" port="result.fileset"/>
                        </p:input>
                        <p:input port="update.in-memory">
                            <p:pipe step="updated-html" port="result"/>
                        </p:input>
                    </px:fileset-update>
                </p:when>
                <p:otherwise>
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="update-package-doc" port="in-memory"/>
                    </p:output>
                    <p:identity/>
                </p:otherwise>
            </p:choose>
        </p:when>
        <p:otherwise>
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="add-metadata" port="in-memory"/>
            </p:output>
            <p:identity/>
        </p:otherwise>
    </p:choose>

    <!--
        Add missing headings
    -->
    <p:choose name="add-missing-headings" px:progress="1/16">
        <p:when test="$ensure-section-headings='true'" px:message="Adding headings for sections that don't have one">
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="update" port="result.in-memory"/>
            </p:output>
            <px:fileset-load media-types="application/xhtml+xml" name="html" px:progress="1/10">
                <p:input port="in-memory">
                    <p:pipe step="update-lang-attributes-and-html-meta" port="in-memory"/>
                </p:input>
            </px:fileset-load>
            <p:for-each name="fixed-html" px:progress="1/10">
                <p:output port="result"/>
                <p:choose px:progress="1">
                    <p:when test="(//html:body|//html:section|//html:nav|//html:article|//html:aside)/@aria-label">
                        <px:html-outline fix-untitled-sections="imply-heading-from-aria-label" px:progress="1">
                            <p:input port="input-toc">
                                <p:pipe step="toc" port="result"/>
                            </p:input>
                        </px:html-outline>
                    </p:when>
                    <p:otherwise>
                        <p:identity/>
                    </p:otherwise>
                </p:choose>
            </p:for-each>
            <p:sink/>
            <p:group name="toc" px:progress="1/10">
                <p:output port="result"/>
                <p:identity>
                    <p:input port="source">
                        <p:pipe step="update-lang-attributes-and-html-meta" port="fileset"/>
                    </p:input>
                </p:identity>
                <p:choose px:progress="1">
                    <p:when test="exists(//d:file[@role='nav'])">
                        <px:fileset-load px:progress="1/2">
                            <p:input port="in-memory">
                                <p:pipe step="update-lang-attributes-and-html-meta" port="in-memory"/>
                            </p:input>
                            <p:with-option name="href" select="//d:file[@role='nav'][1]/@href"/>
                        </px:fileset-load>
                        <p:add-xml-base px:progress="1/2">
                            <!-- Not sure why this is needed. Omitted this triggers a base URI error
                                 in px:html-outline. Bug? -->
                        </p:add-xml-base>
                        <p:filter select="//html:nav[tokenize(@epub:type,'\s+')='toc' or @role='doc-toc'][1]/html:ol"/>
                    </p:when>
                    <p:otherwise>
                        <p:identity>
                            <p:input port="source">
                                <p:empty/>
                            </p:input>
                        </p:identity>
                    </p:otherwise>
                </p:choose>
            </p:group>
            <p:sink/>
            <px:fileset-update name="update" px:progress="7/10">
                <p:input port="source.fileset">
                    <p:pipe step="update-lang-attributes-and-html-meta" port="fileset"/>
                </p:input>
                <p:input port="source.in-memory">
                    <p:pipe step="update-lang-attributes-and-html-meta" port="in-memory"/>
                </p:input>
                <p:input port="update.fileset">
                    <p:pipe step="html" port="result.fileset"/>
                </p:input>
                <p:input port="update.in-memory">
                    <p:pipe step="fixed-html" port="result"/>
                </p:input>
            </px:fileset-update>
        </p:when>
        <p:otherwise>
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="update-lang-attributes-and-html-meta" port="in-memory"/>
            </p:output>
            <p:identity/>
        </p:otherwise>
    </p:choose>

    <!--
        Page number fixes
    -->
    <p:group name="fix-pagenum" px:progress="2/16">
        <p:output port="fileset" primary="true"/>
        <p:output port="in-memory" sequence="true">
            <p:pipe step="update" port="result.in-memory"/>
        </p:output>
        <!--
            Read navigation document and label page break elements with epub:type="pagebreak" if
            missing (and also add aria-label attribute if missing)
        -->
        <px:epub3-label-pagebreaks-from-nav name="label-pagebreaks-from-nav" px:progress="5/10">
            <p:input port="source.in-memory">
                <p:pipe step="add-missing-headings" port="in-memory"/>
            </p:input>
        </px:epub3-label-pagebreaks-from-nav>
        <px:fileset-load media-types="application/xhtml+xml" name="html">
            <p:input port="in-memory">
                <p:pipe step="label-pagebreaks-from-nav" port="result.in-memory"/>
            </p:input>
        </px:fileset-load>
        <p:choose>
            <p:xpath-context>
                <p:empty/>
            </p:xpath-context>
            <p:when test="$ensure-pagenum-text=('true','hidden')">
                <p:identity px:message="Fixing empty page numbers"/>
            </p:when>
            <p:otherwise>
                <p:identity/>
            </p:otherwise>
        </p:choose>
        <p:for-each name="fixed-html" px:progress="1/10">
            <p:output port="result"/>
            <!--
                Convert DPUB-ARIA role="doc-pagebreak" to epub:type="pagebreak"
            -->
            <p:label-elements match="*[@role='doc-pagebreak']" attribute="epub:type" replace="true"
                              label="string-join(
                                       distinct-values((
                                         @epub:type/tokenize(.,'\s+')[not(.='')],
                                         replace(@role,'^doc-',''))),
                                       ' ')"
                              px:progress="1/2"/>
            <!--
                Generate text for empty page numbers
            -->
            <p:choose name="ensure-pagenum-text" px:progress="1/2">
                <p:when test="$ensure-pagenum-text=('true','hidden')">
                    <p:xslt>
                        <p:input port="stylesheet">
                            <p:document href="ensure-pagenum-text.xsl"/>
                        </p:input>
                        <p:with-param name="hidden" select="$ensure-pagenum-text='hidden'"/>
                    </p:xslt>
                </p:when>
                <p:otherwise>
                    <p:identity/>
                </p:otherwise>
            </p:choose>
        </p:for-each>
        <px:fileset-update name="update" px:progress="4/10">
            <p:input port="source.fileset">
                <p:pipe step="label-pagebreaks-from-nav" port="result.fileset"/>
            </p:input>
            <p:input port="source.in-memory">
                <p:pipe step="label-pagebreaks-from-nav" port="result.in-memory"/>
            </p:input>
            <p:input port="update.fileset">
                <p:pipe step="html" port="result.fileset"/>
            </p:input>
            <p:input port="update.in-memory">
                <p:pipe step="fixed-html" port="result"/>
            </p:input>
        </px:fileset-update>
    </p:group>

    <!--
        Perform TTS or only sentence detection or nothing
    -->
    <p:group name="add-mediaoverlays" px:progress="1/4">
        <p:output port="fileset" primary="true"/>
        <p:output port="in-memory" sequence="true">
            <p:pipe step="skip-if-disabled" port="in-memory"/>
        </p:output>
        <p:output port="temp-audio.fileset">
            <p:pipe step="skip-if-disabled" port="temp-audio.fileset"/>
        </p:output>
        <p:output port="log">
            <p:pipe step="skip-if-disabled" port="log"/>
        </p:output>
        <px:fileset-filter media-types="application/oebps-package+xml"/>
        <p:delete match="d:file[preceding::d:file]"/>
        <px:fileset-load name="package-document">
            <p:input port="in-memory">
                <p:pipe step="fix-pagenum" port="in-memory"/>
            </p:input>
        </px:fileset-load>
        <p:choose name="skip-if-disabled" px:progress="1">
            <p:when test="$tts='true' or $tts='default' and not(//opf:item/@media-overlay)" px:message="Performing TTS">
                <p:output port="fileset" primary="true"/>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="add" port="result.in-memory"/>
                </p:output>
                <p:output port="temp-audio.fileset">
                    <p:pipe step="mo" port="original-audio.fileset"/>
                </p:output>
                <p:output port="log">
                    <p:pipe step="tts" port="log"/>
                </p:output>

                <!--
                    perform TTS
                -->
                <p:group name="tts" px:progress="1">
                    <p:output port="result.fileset" primary="true"/>
                    <p:output port="result.in-memory" sequence="true">
                        <p:pipe step="update" port="result.in-memory"/>
                    </p:output>
                    <p:output port="audio-map">
                        <p:pipe step="do-tts" port="audio-map"/>
                    </p:output>
                    <p:output port="log" sequence="true">
                        <p:pipe step="do-tts" port="log"/>
                    </p:output>
                    <!-- don't perform TTS on documents that are not in spine -->
                    <px:opf-spine-to-fileset name="spine">
                        <p:input port="source.fileset">
                            <p:pipe step="fix-pagenum" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="fix-pagenum" port="in-memory"/>
                        </p:input>
                    </px:opf-spine-to-fileset>
                    <!-- add CSS -->
                    <p:group>
                        <p:sink/>
                        <px:fileset-filter name="css" media-types="text/css text/x-scss">
                            <p:input port="source">
                                <p:pipe step="fix-pagenum" port="fileset"/>
                            </p:input>
                        </px:fileset-filter>
                        <p:sink/>
                        <px:fileset-join>
                            <p:input port="source">
                                <p:pipe step="spine" port="result"/>
                                <p:pipe step="css" port="result"/>
                            </p:input>
                        </px:fileset-join>
                    </p:group>
                    <px:tts-for-epub3 name="do-tts" audio="true" px:progress="1">
                        <p:input port="source.in-memory">
                            <p:pipe step="fix-pagenum" port="in-memory"/>
                        </p:input>
                        <p:input port="config">
                            <p:pipe step="main" port="tts-config"/>
                        </p:input>
                        <p:with-option name="stylesheet" select="$stylesheet"/>
                        <p:with-option name="stylesheet-parameters" select="$parameter-map"/>
                        <p:with-option name="lexicon" select="$lexicon"/>
                        <p:with-option name="audio-file-type" select="$tts-audio-file-type"/>
                        <p:with-option name="include-log" select="$include-tts-log"/>
                        <p:with-option name="temp-dir" select="if ($temp-dir='') then $temp-dir else concat($temp-dir,'tts/')"/>
                        <p:with-option name="sentence-class" select="$sentence-class"/>
                    </px:tts-for-epub3>
                    <p:sink/>
                    <px:fileset-update name="update">
                        <p:input port="source.fileset">
                            <p:pipe step="fix-pagenum" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="fix-pagenum" port="in-memory"/>
                        </p:input>
                        <p:input port="update.fileset">
                            <p:pipe step="do-tts" port="result.fileset"/>
                        </p:input>
                        <p:input port="update.in-memory">
                            <p:pipe step="do-tts" port="result.in-memory"/>
                        </p:input>
                    </px:fileset-update>
                </p:group>

                <!--
                    generate SMIL files and copy audio files
                -->

                <px:epub3-create-mediaoverlays flatten="true" name="mo">
                    <p:input port="source.in-memory">
                        <p:pipe step="tts" port="result.in-memory"/>
                    </p:input>
                    <p:input port="audio-map">
                        <p:pipe step="tts" port="audio-map"/>
                    </p:input>
                    <p:with-option name="mediaoverlay-dir" select="resolve-uri('mo/',base-uri(/*))">
                        <p:pipe step="package-document" port="result"/>
                    </p:with-option>
                    <p:with-option name="audio-dir" select="resolve-uri('audio/',base-uri(/*))">
                        <p:pipe step="package-document" port="result"/>
                    </p:with-option>
                </px:epub3-create-mediaoverlays>
                <p:sink/>

                <!--
                    update EPUB with mediaoverlays
                -->

                <!-- not declaring "media" prefix because this appears to cause issues in Adobe
                     Digital Editions -->
                <px:epub3-add-mediaoverlays declare-media-prefix="false" name="add">
                    <p:input port="source.fileset">
                        <p:pipe step="tts" port="result.fileset"/>
                    </p:input>
                    <p:input port="source.in-memory">
                        <p:pipe step="tts" port="result.in-memory"/>
                    </p:input>
                    <p:input port="mo.fileset">
                        <p:pipe step="mo" port="result.fileset"/>
                    </p:input>
                    <p:input port="mo.in-memory">
                        <p:pipe step="mo" port="result.in-memory"/>
                    </p:input>
                </px:epub3-add-mediaoverlays>
            </p:when>
            <p:when test="$sentence-detection='true'" px:message="Performing sentence detection">
                <!--
                    perform sentence detection
                -->
                <p:output port="fileset" primary="true"/>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="update" port="result.in-memory"/>
                </p:output>
                <p:output port="temp-audio.fileset">
                    <p:inline><d:fileset/></p:inline>
                </p:output>
                <p:output port="log" sequence="true">
                    <p:empty/>
                </p:output>
                <px:opf-spine-to-fileset name="spine">
                    <p:input port="source.fileset">
                        <p:pipe step="fix-pagenum" port="fileset"/>
                    </p:input>
                    <p:input port="source.in-memory">
                        <p:pipe step="fix-pagenum" port="in-memory"/>
                    </p:input>
                </px:opf-spine-to-fileset>
                <px:fileset-load media-types="application/xhtml+xml" name="html">
                    <p:input port="in-memory">
                        <p:pipe step="fix-pagenum" port="in-memory"/>
                    </p:input>
                </px:fileset-load>
                <p:for-each name="sentence-detection" px:progress="1">
                    <p:output port="result"/>
                    <px:html-break-detect name="break-detect">
                        <p:with-option name="sentence-attr" select="if ($sentence-class!='') then 'class' else ''"/>
                        <p:with-option name="sentence-attr-val" select="$sentence-class"/>
                    </px:html-break-detect>
                    <px:isolate-skippable match="*[@epub:type/tokenize(.,'\s+')=('pagebreak','noteref')]|
                                                 *[@role='doc-pagebreak']|
                                                 *[@role='doc-noteref']">
                        <p:input port="sentence-ids">
                            <p:pipe step="break-detect" port="sentence-ids"/>
                        </p:input>
                    </px:isolate-skippable>
                    <px:html-unwrap-words>
                        <!-- only keep the sentences, not the words -->
                    </px:html-unwrap-words>
                </p:for-each>
                <p:sink/>
                <px:fileset-update name="update">
                    <p:input port="source.fileset">
                        <p:pipe step="fix-pagenum" port="fileset"/>
                    </p:input>
                    <p:input port="source.in-memory">
                        <p:pipe step="fix-pagenum" port="in-memory"/>
                    </p:input>
                    <p:input port="update.fileset">
                        <p:pipe step="html" port="result.fileset"/>
                    </p:input>
                    <p:input port="update.in-memory">
                        <p:pipe step="sentence-detection" port="result"/>
                    </p:input>
                </px:fileset-update>
            </p:when>
            <p:otherwise>
                <p:output port="fileset" primary="true"/>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="fix-pagenum" port="in-memory"/>
                </p:output>
                <p:output port="temp-audio.fileset">
                    <p:inline><d:fileset/></p:inline>
                </p:output>
                <p:output port="log" sequence="true">
                    <p:empty/>
                </p:output>
                <p:identity>
                    <p:input port="source">
                        <p:pipe step="fix-pagenum" port="fileset"/>
                    </p:input>
                </p:identity>
            </p:otherwise>
        </p:choose>
    </p:group>
    
    <p:choose name="add-braille-rendition" px:progress="1/4">
        <p:when test="not($braille)">
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="add-mediaoverlays" port="in-memory"/>
            </p:output>
            <p:identity/>
        </p:when>
        <p:otherwise>
            <p:output port="fileset" primary="true"/>
            <p:output port="in-memory" sequence="true">
                <p:pipe step="update-container" port="in-memory"/>
            </p:output>
            
            <!--
                load default rendition
            -->
            
            <p:group>
                <p:output port="result"/>
                <px:fileset-filter media-types="application/oebps-package+xml"/>
                <p:delete match="d:file[preceding::d:file]"/>
                <px:fileset-load>
                    <p:input port="in-memory">
                        <p:pipe step="add-mediaoverlays" port="in-memory"/>
                    </p:input>
                </px:fileset-load>
                <pxi:opf-manifest-to-fileset name="fileset"/>
                <p:sink/>
                <px:fileset-intersect>
                    <p:input port="source">
                        <p:pipe step="add-mediaoverlays" port="fileset"/>
                        <p:pipe step="fileset" port="result"/>
                    </p:input>
                </px:fileset-intersect>
            </p:group>
            <p:choose name="maybe-move-default-rendition">
                <p:when test="$ebraille-compatibility and not($delete-original-rendition)">
                    <!--
                        move the default rendition to another folder
                    -->
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="rename" port="result.in-memory"/>
                    </p:output>
                    <p:output port="default-rendition.fileset">
                        <p:pipe step="move" port="result.fileset"/>
                    </p:output>
                    <p:variable name="epub-base" select="base-uri(/*)">
                        <p:pipe step="maybe-copy" port="fileset"/>
                    </p:variable>
                    <px:fileset-rebase>
                        <p:with-option name="new-base" select="pf:longest-common-uri(//d:file/resolve-uri(@href,base-uri(.)))"/>
                    </px:fileset-rebase>
                    <px:fileset-copy name="move">
                        <p:with-option name="target" select="resolve-uri('original/',$epub-base)"/>
                    </px:fileset-copy>
                    <p:sink/>
                    <!--
                        rename files and update cross references (notably in container.xml)
                    -->
                    <px:epub-rename-files name="rename">
                        <p:input port="source.fileset">
                            <p:pipe step="add-mediaoverlays" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="add-mediaoverlays" port="in-memory"/>
                        </p:input>
                        <p:input port="mapping">
                            <p:pipe step="move" port="mapping"/>
                        </p:input>
                    </px:epub-rename-files>
                    <px:fileset-rebase>
                        <p:with-option name="new-base" select="$epub-base"/>
                    </px:fileset-rebase>
                </p:when>
                <p:otherwise>
                    <p:output port="fileset" primary="true">
                        <p:pipe step="add-mediaoverlays" port="fileset"/>
                    </p:output>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="add-mediaoverlays" port="in-memory"/>
                    </p:output>
                    <p:output port="default-rendition.fileset">
                        <p:pipe step="identity" port="result"/>
                    </p:output>
                    <p:identity name="identity"/>
                    <p:sink/>
                </p:otherwise>
            </p:choose>
            <px:fileset-load media-types="application/oebps-package+xml">
                <p:input port="in-memory">
                    <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                </p:input>
            </px:fileset-load>
            <!-- perform a unity XSL transformation because otherwise for some reason the
                 base URI is not available within resource-map.xsl -->
            <p:xslt>
                <p:input port="stylesheet">
                    <p:inline>
                        <xsl:stylesheet version="2.0">
                            <xsl:template match="@*|node()">
                                <xsl:copy>
                                    <xsl:apply-templates select="@*|node()"/>
                                </xsl:copy>
                            </xsl:template>
                        </xsl:stylesheet>
                    </p:inline>
                </p:input>
                <p:input port="parameters">
                    <p:empty/>
                </p:input>
            </p:xslt>
            <p:identity name="default-rendition.package-document"/>
            <p:sink/>
            
            <!--
                insert synchronization anchors in original html
                (for creating mapping document later)
            -->
            
            <p:choose name="default-rendition.html-with-sync-points">
                <p:when test="not($delete-original-rendition)">
                    <p:output port="fileset">
                        <p:pipe step="load" port="result.fileset"/>
                    </p:output>
                    <p:output port="in-memory" sequence="true" primary="true"/>
                    <px:fileset-load name="load">
                        <p:input port="fileset">
                            <p:pipe step="maybe-move-default-rendition" port="default-rendition.fileset"/>
                        </p:input>
                        <p:input port="in-memory">
                            <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                        </p:input>
                        <p:with-option name="media-types" select="$content-media-types"/>
                    </px:fileset-load>
                    <p:for-each>
                        <pxi:html-insert-sync-points>
                            <!--
                                insert synchronization anchors at the start of blocks (first text node
                                after the beginning or end of a block element, and skipping any white
                                space)
                            -->
                        </pxi:html-insert-sync-points>
                    </p:for-each>
                    <px:add-ids match="*[@class='__tmp__sync__']" prefix="__sync__"/>
                    <p:for-each>
                        <!-- perform a unity XSL transformation because otherwise for some reason the
                             base URI is not available within resource-map.xsl -->
                        <p:xslt>
                            <p:input port="stylesheet">
                                <p:inline>
                                    <xsl:stylesheet version="2.0">
                                        <xsl:template match="@*|node()">
                                            <xsl:copy>
                                                <xsl:apply-templates select="@*|node()"/>
                                            </xsl:copy>
                                        </xsl:template>
                                    </xsl:stylesheet>
                                </p:inline>
                            </p:input>
                            <p:input port="parameters">
                                <p:empty/>
                            </p:input>
                        </p:xslt>
                    </p:for-each>
                </p:when>
                <p:otherwise>
                    <p:output port="fileset">
                        <p:pipe step="maybe-move-default-rendition" port="default-rendition.fileset"/>
                    </p:output>
                    <p:output port="in-memory" sequence="true" primary="true"/>
                    <p:identity>
                        <p:input port="source">
                            <p:empty/>
                        </p:input>
                    </p:identity>
                </p:otherwise>
            </p:choose>
            
            <!--
                copy html and smil files
            -->
            
            <p:sink/>
            <p:group name="braille-rendition.copy">
                <p:output port="fileset" primary="true">
                    <p:pipe step="rename" port="result.fileset"/>
                </p:output>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="rename" port="result.in-memory"/>
                </p:output>
                <!--
                    take html with sync points
                -->
                <p:identity>
                    <p:input port="source">
                        <p:pipe step="maybe-move-default-rendition" port="default-rendition.fileset"/>
                    </p:input>
                </p:identity>
                <p:choose name="maybe-update-html">
                    <p:when test="not($delete-original-rendition)">
                        <p:output port="fileset" primary="true"/>
                        <p:output port="in-memory" sequence="true">
                            <p:pipe step="update-html" port="result.in-memory"/>
                        </p:output>
                        <px:fileset-filter>
                            <p:with-option name="media-types"
                                           select="string-join(
                                                     ('application/oebps-package+xml','application/smil+xml',
                                                      if ($ebraille-compatibility='strict') then ()
                                                                                            else 'application/x-dtbncx+xml',
                                                      $content-media-types),
                                                     ' ')"/>
                        </px:fileset-filter>
                        <px:fileset-update name="update-html">
                            <p:input port="source.in-memory">
                                <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                            </p:input>
                            <p:input port="update.fileset">
                                <p:pipe step="default-rendition.html-with-sync-points" port="fileset"/>
                            </p:input>
                            <p:input port="update.in-memory">
                                <p:pipe step="default-rendition.html-with-sync-points" port="in-memory"/>
                            </p:input>
                        </px:fileset-update>
                    </p:when>
                    <p:otherwise>
                        <!-- No need for html with sync points because there will be no rendition mapping. No
                             need for filtering because no files are shared between renditions. Note that some
                             files, notably CSS and resources referenced from CSS, could be dropped because
                             all original CSS is detached. -->
                        <p:output port="fileset" primary="true"/>
                        <p:output port="in-memory" sequence="true">
                            <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                        </p:output>
                        <p:identity/>
                    </p:otherwise>
                </p:choose>
                <!--
                    rename files and update cross references
                -->
                <px:epub-rename-files name="rename">
                    <p:input port="source.in-memory">
                        <p:pipe step="maybe-update-html" port="in-memory"/>
                    </p:input>
                    <p:input port="mapping">
                        <p:pipe step="mapping" port="result"/>
                    </p:input>
                </px:epub-rename-files>
                <p:sink/>
                <p:xslt name="mapping">
                    <p:input port="source">
                        <p:pipe step="maybe-update-html" port="fileset"/>
                    </p:input>
                    <p:input port="stylesheet">
                        <p:document href="braille-rendition.fileset.xsl"/>
                    </p:input>
                    <p:with-param name="epub-base" select="base-uri(/*)">
                        <p:pipe step="maybe-copy" port="fileset"/>
                    </p:with-param>
                    <p:with-param name="ebraille-compatibility" select="$ebraille-compatibility"/>
                    <p:with-param name="delete-original-rendition" select="$delete-original-rendition"/>
                    <p:with-param name="content-media-types" select="tokenize($content-media-types,'\s+')[not(.='')]"/>
                </p:xslt>
                <p:sink/>
            </p:group>
            
            <!--
                process braille rendition xhtml documents
            -->
            
            <p:group name="braille-rendition.process-html" px:message="Translating to braille">
                <p:output port="result.fileset" primary="true"/>
                <p:output port="result.in-memory" sequence="true">
                    <p:pipe step="update-fileset" port="result.in-memory"/>
                </p:output>
                <p:output port="html.fileset">
                    <p:pipe step="load" port="result.fileset"/>
                </p:output>
                <p:output port="html.in-memory" sequence="true">
                    <p:pipe step="processed" port="html"/>
                </p:output>
                <p:output port="html-with-sync-points.in-memory" sequence="true">
                    <p:pipe step="processed" port="html-with-sync-points"/>
                </p:output>
                <p:output port="css.fileset">
                    <p:pipe step="css" port="fileset"/>
                </p:output>
                <p:output port="css.in-memory" sequence="true">
                    <p:pipe step="css" port="in-memory"/>
                </p:output>
                <p:output port="braille-codes">
                    <p:pipe step="braille-codes" port="result"/>
                </p:output>
                <p:variable name="nav-base" select="//d:file[@role='nav']/resolve-uri(@href,base-uri(.))"/>
                <p:variable name="opf-base" select="//d:file[@media-type='application/oebps-package+xml']
                                                     /resolve-uri(@href,base-uri(.))"/>
                <px:fileset-load name="load">
                    <p:input port="in-memory">
                        <p:pipe step="braille-rendition.copy" port="in-memory"/>
                    </p:input>
                    <p:with-option name="media-types" select="$content-media-types"/>
                </px:fileset-load>
                <p:for-each name="processed">
                    <p:output port="html" primary="true"/>
                    <p:output port="html-with-sync-points">
                        <p:pipe step="with-sync-points" port="result"/>
                    </p:output>
                    <p:output port="braille-codes">
                        <p:pipe step="get-braille-codes" port="secondary"/>
                    </p:output>
                    <p:variable name="lang" select="(/*/opf:metadata/dc:language[not(@refines)])[1]/text()">
                        <p:pipe step="default-rendition.package-document" port="result"/>
                    </p:variable>
                    <p:variable name="base" select="base-uri(/*)"/>
                    <px:message message="Generating $1" severity="DEBUG">
                        <p:with-option name="param1" select="substring-after($base,'!/')"/>
                    </px:message>
                    <p:choose>
                        <p:when test="$ebraille-compatibility and $base=$nav-base">
                            <!--
                                make navigation document a valid eBraille primary entry page
                            -->
                            <p:xslt>
                                <p:input port="stylesheet">
                                    <p:document href="ebraille-navigation-document.xsl"/>
                                </p:input>
                                <p:with-param name="package-document-base" select="$opf-base"/>
                            </p:xslt>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <!-- style -->
                    <p:choose>
                        <p:when test="$apply-document-specific-stylesheets='true'">
                            <px:message severity="DEBUG" message="Inlining document-specific CSS"/>
                            <px:css-cascade type="text/css text/x-scss" media="braille">
                                <p:input port="source.in-memory">
                                    <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                                </p:input>
                            </px:css-cascade>
                        </p:when>
                        <p:otherwise>
                            <p:delete match="@style"/>
                        </p:otherwise>
                    </p:choose>
                    <px:css-detach/>
                    <px:css-cascade type="text/css text/x-scss" media="braille" include-user-agent-stylesheet="true"
                                    content-type="application/xhtml+xml">
                        <p:with-option name="user-stylesheet" select="$stylesheet"/>
                    </px:css-cascade>
                    <px:transform name="transform">
                        <p:with-option name="query" select="concat('(input:html)(input:css)(output:html)(output:css)(output:braille)',
                                                                   '(include-braille-code-in-language)',
                                                                   $braille-translator,
                                                                   '(document-locale:',$lang,')')"/>
                        <p:with-param port="parameters" name="translate-attributes" select="'@alt|@abbr|@title'"/>
                    </px:transform>
                    <p:choose>
                        <p:when test="$ebraille-compatibility and $base=$nav-base">
                            <!--
                                post-process navigation document
                            -->
                            <p:label-elements match="*[@__original-title__]" attribute="title" replace="true"
                                              label="@__original-title__"/>
                            <p:delete match="@__original-title__"/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:delete match="@style">
                        <p:documentation>Delete styles added by px:css-cascade before attaching full style sheet
                        <!-- insert note about styles being applied twice  -->
                        </p:documentation>
                    </p:delete>
                    <p:xslt name="attach-css">
                        <p:documentation>Attach CSS style sheets by inserting <code>link</code> elements in the HTML</p:documentation>
                        <p:input port="stylesheet">
                            <p:document href="braille-rendition.attach-css.xsl"/>
                        </p:input>
                        <p:with-param name="stylesheet-links" select="//d:file[@role='stylesheet']/resolve-uri(@href,base-uri(.))">
                            <p:pipe step="css" port="fileset"/>
                        </p:with-param>
                    </p:xslt>
                    <p:identity name="with-sync-points"/>
                    <p:delete match="*[@class='__tmp__sync__']"/>
                    <!-- get list of used braille codes with usage count, and remove -t- extension from xml:lang attributes. -->
                    <p:xslt name="get-braille-codes">
                        <p:input port="stylesheet">
                            <p:document href="http://www.daisy.org/pipeline/modules/braille/common-utils/get-used-braille-codes.xsl"/>
                        </p:input>
                        <p:input port="parameters">
                            <p:empty/>
                        </p:input>
                    </p:xslt>
                    <p:label-elements match="*[@xml:lang]" attribute="lang" label="@xml:lang" replace="true"/>
                    <px:set-base-uri>
                        <p:with-option name="base-uri" select="base-uri(/*)">
                            <p:pipe step="processed" port="current"/>
                        </p:with-option>
                    </px:set-base-uri>
                </p:for-each>
                <p:sink/>

                <p:group name="css">
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="each" port="in-memory"/>
                    </p:output>
                    <p:documentation>CSS style sheets to be attached to the HTML documents, together with any
                    referenced resources (fonts, images, imported style sheets). The top-level files are
                    marked with a <code>role</code> attribute with value <code>stylesheet</code>. The order of
                    the style sheets in the fileset determines the order in which <code>link</code> elements
                    are inserted in the HTML.</p:documentation>
                    <p:variable name="attach-stylesheet" select="false()">
                        <!-- Whether to attach the style sheets specified through the "stylesheet" option if
                             the "ebraille-stylesheet" option is left empty. Disabled for now because too many
                             issues. -->
                    </p:variable>
                    <px:tokenize regex="\s+">
                        <p:with-option name="string" select="if ($ebraille-stylesheet)
                                                             then string-join($ebraille-stylesheet,' ')
                                                             else if ($attach-stylesheet)
                                                             then normalize-space($stylesheet)
                                                             else ''"/>
                    </px:tokenize>
                    <p:for-each name="each">
                        <p:output port="fileset" primary="true"/>
                        <p:output port="in-memory" sequence="true">
                            <p:pipe step="copy" port="result.in-memory"/>
                        </p:output>
                        <p:variable name="href" select="string(.)"/>
                        <px:fileset-create>
                            <p:with-option name="base" select="resolve-uri('./',$href)"/>
                        </px:fileset-create>
                        <px:fileset-add-entry>
                            <p:with-option name="href" select="$href"/>
                            <p:with-option name="media-type"
                                           select="if (empty($ebraille-stylesheet) and $attach-stylesheet and ends-with($href,'.scss'))
                                                   then 'text/x-scss'
                                                   else 'text/css'"/>
                        </px:fileset-add-entry>
                        <!-- remote Sass files are supported (will be downloaded and compiled) -->
                        <px:sass-compile name="compile">
                            <p:with-option name="parameters" select="$parameter-map"/>
                        </px:sass-compile>
                        <p:add-attribute match="d:file[@media-type='text/css']" attribute-name="role" attribute-value="stylesheet"/>
                        <!-- remote plain CSS files aren't -->
                        <px:css-to-fileset>
                            <!-- warns about missing (including remote) resources -->
                            <p:input port="source.in-memory">
                                <p:pipe step="compile" port="result.in-memory"/>
                            </p:input>
                        </px:css-to-fileset>
                        <px:fileset-copy name="copy">
                            <p:documentation>Copy all style sheets to a common place within the braille
                            rendition. This will raise an error if some referenced resources fall outside the
                            directory that contains the style sheet.</p:documentation>
                            <p:input port="source.in-memory">
                                <p:pipe step="compile" port="result.in-memory"/>
                            </p:input>
                            <!-- FIXME: Assuming that if the original rendition is deleted, it does not have a
                                 "css" folder. (Note that if some files are overwritten, it is probably not a
                                 problem because all original CSS files are detached anyway.) -->
                            <p:with-option name="target"
                                           select="resolve-uri(
                                                     if ($ebraille-compatibility)
                                                       then 'ebraille/css/'
                                                       else if ($delete-original-rendition)
                                                         then 'css/'
                                                         else 'braille/css/',
                                                     base-uri(/*))">
                                <p:pipe step="maybe-copy" port="fileset"/>
                            </p:with-option>
                        </px:fileset-copy>
                    </p:for-each>
                    <px:fileset-join/>
                </p:group>
                <p:sink/>

                <!--
                    get list of used braille codes in all HTML, sorted by use
                -->
                <p:xslt name="braille-codes" template-name="main">
                    <p:input port="source">
                        <p:empty/>
                    </p:input>
                    <p:with-param name="codes" select="distinct-values(collection()//d:code/string(.))">
                        <p:pipe step="processed" port="braille-codes"/>
                    </p:with-param>
                    <p:with-param name="weights"
                                  select="map:merge(
                                            for $code in distinct-values(collection()//d:code/string(.))
                                            return map:entry(
                                              $code,
                                              sum(collection()//d:code[string(.)=$code]/@weight
                                                              /xs:integer(number(.)))))">
                        <p:pipe step="processed" port="braille-codes"/>
                    </p:with-param>
                    <p:input port="stylesheet">
                        <p:inline>
                            <xsl:stylesheet version="2.0">
                                <xsl:param name="codes"/>
                                <xsl:param name="weights"/>
                                <xsl:template name="main">
                                    <d:codes>
                                        <xsl:for-each select="$codes">
                                            <xsl:sort order="descending" select="$weights(.)"/>
                                            <d:code><xsl:value-of select="."/></d:code>
                                        </xsl:for-each>
                                    </d:codes>
                                </xsl:template>
                            </xsl:stylesheet>
                        </p:inline>
                    </p:input>
                </p:xslt>
                <p:sink/>

                <!--
                    update braille rendition fileset
                -->
                <px:fileset-join>
                    <p:input port="source">
                        <p:pipe step="braille-rendition.copy" port="fileset"/>
                        <p:pipe step="css" port="fileset"/>
                    </p:input>
                </px:fileset-join>
                <px:fileset-update name="update-fileset">
                    <p:input port="source.in-memory">
                        <p:pipe step="braille-rendition.copy" port="in-memory"/>
                        <p:pipe step="css" port="in-memory"/>
                    </p:input>
                    <p:input port="update.fileset">
                        <p:pipe step="load" port="result.fileset"/>
                    </p:input>
                    <p:input port="update.in-memory">
                        <p:pipe step="processed" port="html"/>
                    </p:input>
                </px:fileset-update>
            </p:group>
            
            <!--
                process braille rendition package document
            -->
            
            <p:group name="braille-rendition.process-package-doc">
                <p:output port="fileset" primary="true"/>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="add-ebraille-metadata" port="in-memory"/>
                </p:output>
                <px:fileset-load media-types="application/oebps-package+xml" name="copied-package-doc">
                    <p:input port="in-memory">
                        <p:pipe step="braille-rendition.process-html" port="result.in-memory"/>
                    </p:input>
                </px:fileset-load>
                <p:sink/>
                <!--
                    change dc:language and dcterms:modified, and add extracted css files
                    
                    also drop resources that are referenced by the content documents of the original
                    rendition, but not by the content documents of the braille rendition (the files are kept
                    for now, because we aren't sure that they are not used by other renditions)
                -->
                <p:xslt name="package-doc">
                    <p:input port="source">
                        <p:pipe step="copied-package-doc" port="result"/>
                        <p:pipe step="braille-rendition.process-html" port="css.fileset"/>
                        <p:pipe step="braille-rendition.process-html" port="html.in-memory"/>
                    </p:input>
                    <p:input port="stylesheet">
                        <p:document href="braille-rendition.package-document.xsl"/>
                    </p:input>
                    <p:with-param name="ebraille-compatibility" select="$ebraille-compatibility">
                        <p:empty/>
                    </p:with-param>
                    <p:with-param name="unreferenced-resources" select="/">
                        <p:pipe step="unreferenced-resources" port="result"/>
                    </p:with-param>
                </p:xslt>
                <p:sink/>
                <p:group name="unreferenced-resources">
                    <p:output port="result"/>
                    <px:fileset-filter media-types="application/xhtml+xml" name="default-rendition-filter-html">
                        <p:input port="source">
                            <p:pipe step="maybe-move-default-rendition" port="fileset"/>
                        </p:input>
                        <p:input port="source.in-memory">
                            <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                        </p:input>
                    </px:fileset-filter>
                    <p:sink/>
                    <px:fileset-join>
                        <p:input port="source">
                            <p:pipe step="braille-rendition.copy" port="fileset"/>
                            <p:pipe step="default-rendition-filter-html" port="not-matched"/>
                        </p:input>
                    </px:fileset-join>
                    <px:html-load name="original-html-fileset">
                        <p:input port="source.in-memory">
                            <p:pipe step="braille-rendition.copy" port="in-memory"/>
                            <p:pipe step="default-rendition-filter-html" port="not-matched.in-memory"/>
                        </p:input>
                    </px:html-load>
                    <p:sink/>
                    <px:fileset-join>
                        <p:input port="source">
                            <p:pipe step="braille-rendition.process-html" port="result.fileset"/>
                            <p:pipe step="default-rendition-filter-html" port="not-matched"/>
                        </p:input>
                    </px:fileset-join>
                    <px:html-load name="braille-html-fileset">
                        <p:input port="source.in-memory">
                            <p:pipe step="braille-rendition.process-html" port="result.in-memory"/>
                            <p:pipe step="default-rendition-filter-html" port="not-matched.in-memory"/>
                        </p:input>
                    </px:html-load>
                    <p:sink/>
                    <px:fileset-diff>
                        <p:input port="source">
                            <p:pipe step="original-html-fileset" port="result.fileset"/>
                        </p:input>
                        <p:input port="secondary">
                            <p:pipe step="braille-html-fileset" port="result.fileset"/>
                        </p:input>
                    </px:fileset-diff>
                </p:group>
                <p:sink/>
                <px:fileset-update name="update-fileset">
                    <p:input port="source.fileset">
                        <p:pipe step="braille-rendition.process-html" port="result.fileset"/>
                    </p:input>
                    <p:input port="source.in-memory">
                        <p:pipe step="braille-rendition.process-html" port="result.in-memory"/>
                    </p:input>
                    <p:input port="update.fileset">
                        <p:pipe step="copied-package-doc" port="result.fileset"/>
                    </p:input>
                    <p:input port="update.in-memory">
                        <p:pipe step="package-doc" port="result"/>
                    </p:input>
                </px:fileset-update>
                <p:group name="add-ebraille-metadata" px:message="Updating metadata of braille rendition">
                    <p:output port="fileset" primary="true">
                        <p:pipe step="add" port="result.fileset"/>
                    </p:output>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="add" port="result.in-memory"/>
                    </p:output>
                    <px:epub3-add-metadata name="add">
                        <p:input port="source.in-memory">
                            <p:pipe step="update-fileset" port="result.in-memory"/>
                        </p:input>
                        <p:input port="metadata">
                            <p:pipe step="metadata" port="result"/>
                            <p:pipe step="main" port="ebraille-metadata"/>
                        </p:input>
                        <p:with-option name="compatibility-mode"
                                       select="if ($ebraille-compatibility='strict') then 'false' else 'true'"/>
                    </px:epub3-add-metadata>
                    <p:sink/>
                    <p:xslt>
                        <p:input port="source">
                            <p:pipe step="copied-package-doc" port="result"/>
                            <p:pipe step="main" port="ebraille-metadata"/>
                        </p:input>
                        <p:input port="stylesheet">
                            <p:document href="ebraille-metadata.xsl"/>
                        </p:input>
                        <p:with-param name="brailleCellType"
                                      select="string-join(
                                                distinct-values(
                                                  //d:code/pf:get-braille-code-info(string(.))('dots')),
                                                ', ')">
                            <p:pipe step="braille-rendition.process-html" port="braille-codes"/>
                        </p:with-param>
                        <p:with-param name="brailleSystem" select="//d:code/string(.)">
                            <p:pipe step="braille-rendition.process-html" port="braille-codes"/>
                        </p:with-param>
                        <p:with-param name="ebraille-compatibility" select="$ebraille-compatibility"/>
                    </p:xslt>
                    <p:choose>
                        <p:when test="$ebraille-compatibility='strict'">
                            <p:uuid match="dc:identifier[@id='pub-id']/text()"/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:identity name="metadata"/>
                    <p:sink/>
                </p:group>
            </p:group>
            
            <!--
                final braille rendition package document
            -->
            <px:fileset-load media-types="application/oebps-package+xml" name="braille-rendition.package-document">
                <p:input port="in-memory">
                    <p:pipe step="braille-rendition.process-package-doc" port="in-memory"/>
                </p:input>
            </px:fileset-load>
            <p:sink/>
            
            <!--
                add braille rendition (and possibly delete original rendition)
            -->
            
            <p:group name="add-rendition">
                <p:output port="fileset" primary="true"/>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="update" port="result.in-memory"/>
                </p:output>
                <p:identity>
                    <p:input port="source">
                        <p:pipe step="maybe-move-default-rendition" port="fileset"/>
                    </p:input>
                </p:identity>
                <p:choose>
                    <p:when test="$delete-original-rendition">
                        <px:fileset-diff>
                            <p:input port="secondary">
                                <p:pipe step="maybe-move-default-rendition" port="default-rendition.fileset"/>
                            </p:input>
                        </px:fileset-diff>
                    </p:when>
                    <p:otherwise>
                        <p:identity/>
                    </p:otherwise>
                </p:choose>
                <p:identity name="maybe-delete-original-rendition"/>
                <p:sink/>
                <px:fileset-join>
                    <p:input port="source">
                        <p:pipe step="maybe-delete-original-rendition" port="result"/>
                        <p:pipe step="braille-rendition.process-package-doc" port="fileset"/>
                    </p:input>
                </px:fileset-join>
                <px:fileset-update name="update">
                    <p:input port="source.in-memory">
                        <p:pipe step="maybe-move-default-rendition" port="in-memory"/>
                    </p:input>
                    <p:input port="update.fileset">
                        <p:pipe step="braille-rendition.process-package-doc" port="fileset"/>
                    </p:input>
                    <p:input port="update.in-memory">
                        <p:pipe step="braille-rendition.process-package-doc" port="in-memory"/>
                    </p:input>
                </px:fileset-update>
            </p:group>
            
            <!--
                create and add metadata.xml
            -->
            
            <p:group name="add-metadata-xml">
                <p:output port="fileset" primary="true">
                    <p:pipe step="add-entry" port="result.fileset"/>
                </p:output>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="add-entry" port="result.in-memory"/>
                </p:output>
                <px:fileset-add-entry name="add-entry">
                    <p:input port="source.in-memory">
                        <p:pipe step="add-rendition" port="in-memory"/>
                    </p:input>
                    <p:input port="entry">
                        <p:pipe step="metadata" port="result"/>
                    </p:input>
                </px:fileset-add-entry>
                <p:sink/>
                <p:group name="metadata">
                    <p:output port="result"/>
                    <p:identity>
                        <p:input port="source">
                            <p:inline xmlns="http://www.idpf.org/2007/opf">
        <metadata xmlns:dcterms="http://purl.org/dc/terms/"/></p:inline>
                        </p:input>
                    </p:identity>
                    <p:add-attribute match="/opf:metadata" attribute-name="unique-identifier">
                        <p:with-option name="attribute-value" select="/opf:package/@unique-identifier">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:with-option>
                    </p:add-attribute>
                    <p:insert match="/opf:metadata" position="last-child">
                        <p:input port="insertion" select="for $unique-identifier in /opf:package/@unique-identifier
                                                          return /opf:package/opf:metadata/dc:identifier[@id=$unique-identifier]">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:input>
                    </p:insert>
                    <p:insert match="/opf:metadata" position="last-child">
                        <p:input port="insertion" select="/opf:package/opf:metadata/opf:meta[@property='dcterms:modified']">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:input>
                    </p:insert>
                    <px:set-base-uri>
                        <p:with-option name="base-uri" select="resolve-uri('META-INF/metadata.xml',base-uri(/*))">
                            <p:pipe step="maybe-copy" port="fileset"/>
                        </p:with-option>
                    </px:set-base-uri>
                </p:group>
                <p:sink/>
            </p:group>
            
            <!--
                create and add rendition mapping document
            -->
            <p:choose name="add-rendition-mapping">
                <p:when test="$delete-original-rendition">
                    <p:output port="fileset" primary="true"/>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="add-metadata-xml" port="in-memory"/>
                    </p:output>
                    <p:identity/>
                </p:when>
                <p:otherwise>
                    <p:output port="fileset" primary="true">
                        <p:pipe step="add-entry" port="result.fileset"/>
                    </p:output>
                    <p:output port="in-memory" sequence="true">
                        <p:pipe step="add-entry" port="result.in-memory"/>
                    </p:output>
                    <px:fileset-add-entry name="add-entry">
                        <p:input port="source.in-memory">
                            <p:pipe step="add-metadata-xml" port="in-memory"/>
                        </p:input>
                        <p:input port="entry">
                            <p:pipe step="rendition-mapping" port="result"/>
                        </p:input>
                        <p:with-param port="file-attributes" name="indent" select="'true'"/>
                    </px:fileset-add-entry>
                    <p:sink/>
                    <p:xslt template-name="main">
                        <p:input port="stylesheet">
                            <p:document href="resource-map.xsl"/>
                        </p:input>
                        <p:input port="source">
                            <p:empty/>
                        </p:input>
                        <p:with-param name="default-rendition.package-document" select="/">
                            <p:pipe step="default-rendition.package-document" port="result"/>
                        </p:with-param>
                        <p:with-param name="braille-rendition.package-document" select="/">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:with-param>
                        <p:with-param name="default-rendition.html" select="collection()">
                            <p:pipe step="default-rendition.html-with-sync-points" port="in-memory"/>
                        </p:with-param>
                        <p:with-param name="braille-rendition.html" select="collection()">
                            <p:pipe step="braille-rendition.process-html" port="html-with-sync-points.in-memory"/>
                        </p:with-param>
                        <!-- FIXME: assumes there is no file named "renditionMapping.html" yet -->
                        <p:with-param name="output-base-uri" select="resolve-uri('renditionMapping.html',base-uri(/*))">
                            <p:pipe step="maybe-copy" port="fileset"/>
                        </p:with-param>
                    </p:xslt>
                    <px:set-base-uri name="rendition-mapping">
                        <p:with-option name="base-uri" select="resolve-uri('renditionMapping.html',base-uri(/*))">
                            <p:pipe step="maybe-copy" port="fileset"/>
                        </p:with-option>
                    </px:set-base-uri>
                    <p:sink/>
                </p:otherwise>
            </p:choose>
            
            <!--
                update container.xml
            -->
            
            <p:group name="update-container">
                <p:output port="fileset" primary="true">
                    <p:pipe step="update-fileset" port="result.fileset"/>
                </p:output>
                <p:output port="in-memory" sequence="true">
                    <p:pipe step="update-fileset" port="result.in-memory"/>
                </p:output>
                <px:fileset-update name="update-fileset">
                    <p:input port="source.in-memory">
                        <p:pipe step="add-rendition-mapping" port="in-memory"/>
                    </p:input>
                    <p:input port="update.fileset">
                        <p:pipe step="original-container" port="result.fileset"/>
                    </p:input>
                    <p:input port="update.in-memory">
                        <p:pipe step="container" port="result"/>
                    </p:input>
                </px:fileset-update>
                <p:sink/>
                <px:fileset-load name="original-container">
                    <p:input port="fileset">
                        <p:pipe step="add-rendition-mapping" port="fileset"/>
                    </p:input>
                    <p:input port="in-memory">
                        <p:pipe step="add-rendition-mapping" port="in-memory"/>
                    </p:input>
                    <p:with-option name="href" select="resolve-uri('META-INF/container.xml',base-uri(/*))">
                        <p:pipe step="maybe-copy" port="fileset"/>
                    </p:with-option>
                </px:fileset-load>
                <p:group name="container">
                    <p:output port="result"/>
                    <p:variable name="epub-base" select="base-uri(/*)">
                        <p:pipe step="maybe-copy" port="fileset"/>
                    </p:variable>
                    <p:choose>
                        <p:when test="$delete-original-rendition">
                            <p:delete match="/ocf:container/ocf:rootfiles/ocf:rootfile[1]"/>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <p:insert match="/ocf:container/ocf:rootfiles">
                        <p:input port="insertion">
                            <p:inline xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
                                <rootfile full-path="@@@" media-type="application/oebps-package+xml"
                                          rendition:accessMode="tactile" rendition:label="Transcribed to braille"/>
                            </p:inline>
                        </p:input>
                        <p:with-option name="position" select="if ($set-default-rendition-to-braille
                                                                   or $ebraille-compatibility
                                                                   or $delete-original-rendition)
                                                               then 'first-child'
                                                               else 'last-child'"/>
                    </p:insert>
                    <p:add-attribute match="/ocf:container/ocf:rootfiles/ocf:rootfile[@full-path='@@@']"
                                     attribute-name="rendition:language">
                        <p:with-option name="attribute-value" select="/opf:package/opf:metadata/dc:language[1]/string(.)">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:with-option>
                    </p:add-attribute>
                    <p:add-attribute match="/ocf:container/ocf:rootfiles/ocf:rootfile[@full-path='@@@']"
                                     attribute-name="rendition:layout">
                        <p:with-option name="attribute-value"
                                       select="(/opf:package/opf:metadata/opf:meta[@property='rendition:layout']/string(.),'reflowable')[1]">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:with-option>
                    </p:add-attribute>
                    <p:add-attribute match="/ocf:container/ocf:rootfiles/ocf:rootfile[@full-path='@@@']"
                                     attribute-name="full-path">
                        <p:with-option name="attribute-value" select="pf:relativize-uri(base-uri(/*),$epub-base)">
                            <p:pipe step="braille-rendition.package-document" port="result"/>
                        </p:with-option>
                    </p:add-attribute>
                    <p:choose>
                        <p:when test="not($delete-original-rendition)">
                            <p:insert position="last-child" match="/ocf:container">
                                <p:input port="insertion">
                                    <p:inline xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
                                        <links>
                                            <link href="renditionMapping.html" rel="mapping" media-type="application/xhtml+xml"/>
                                        </links>
                                    </p:inline>
                                </p:input>
                            </p:insert>
                        </p:when>
                        <p:otherwise>
                            <p:identity/>
                        </p:otherwise>
                    </p:choose>
                    <px:set-base-uri>
                        <p:with-option name="base-uri" select="base-uri(/*)">
                            <p:pipe step="original-container" port="result"/>
                        </p:with-option>
                    </px:set-base-uri>
                </p:group>
                <p:sink/>
            </p:group>
        </p:otherwise>
    </p:choose>

    <!--
        Pretty print package documents
    -->
    <p:add-attribute match="d:file[@media-type='application/oebps-package+xml']"
                     attribute-name="indent" attribute-value="true"/>

    <!--
        Set correct HTML doctype just in case
    -->
    <p:add-attribute match="d:file[@media-type='application/xhtml+xml']"
                     attribute-name="doctype" attribute-value="&lt;!DOCTYPE html&gt;"/>

</p:declare-step>
