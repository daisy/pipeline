<?xml version="1.0" encoding="UTF-8"?>
<p:declare-step type="px:html-to-pef.script" version="1.0"
                xmlns:p="http://www.w3.org/ns/xproc"
                xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
                xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
                xmlns:d="http://www.daisy.org/ns/pipeline/data"
                xmlns:c="http://www.w3.org/ns/xproc-step"
                xmlns:cx="http://xmlcalabash.com/ns/extensions"
                xmlns:xs="http://www.w3.org/2001/XMLSchema"
                xmlns:map="http://www.w3.org/2005/xpath-functions/map"
                xmlns:pef="http://www.daisy.org/ns/2008/pef"
                exclude-inline-prefixes="#all"
                name="main"
                px:input-filesets="html"
                px:output-filesets="pef">
    
    <p:documentation xmlns="http://www.w3.org/1999/xhtml">
        <h1 px:role="name">HTML to braille</h1>
        <p px:role="desc">Transforms a HTML document into an embosser ready braille document.</p>
        <a px:role="homepage" href="http://daisy.github.io/pipeline/Get-Help/User-Guide/Scripts/html-to-pef/">
            Online documentation
        </a>
        <address>
            Authors:
            <dl px:role="author">
                <dt>Name:</dt>
                <dd px:role="name">Jostein Austvik Jacobsen</dd>
                <dt>E-mail:</dt>
                <dd><a px:role="contact" href="mailto:josteinaj@gmail.com">josteinaj@gmail.com</a></dd>
                <dt>Organization:</dt>
                <dd px:role="organization" href="http://www.nlb.no/">NLB</dd>
            </dl>
        </address>
    </p:documentation>
    
    <p:input port="source" px:media-type="application/xhtml+xml text/html">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">Input HTML</h2>
            <p px:role="desc" xml:space="preserve">The HTML you want to convert to braille.</p>
        </p:documentation>
    </p:input>
    
    <p:output port="status" px:media-type="application/vnd.pipeline.status+xml">
        <!-- when `include-obfl` is set to true, the conversion may fail but still output a document
             on the "obfl" port -->
        <p:pipe step="convert-and-store" port="status"/>
    </p:output>
    
    <!-- defined in ../../../../../../common-options.xpl -->
    <p:option name="braille-code"/>

    <p:option name="formatting-standard">
        <p:pipeinfo>
            <px:type>
                <choice xmlns:a="http://relaxng.org/ns/compatibility/annotations/1.0">
                    <value></value>
                    <a:documentation xml:lang="en">-</a:documentation>
                    <value>https://raw.githubusercontent.com/daisy/braille-stylesheets/refs/heads/main/bana/bana.scss</value>
                    <a:documentation xml:lang="en" xml:space="preserve">United States and Canada (BANA)

The document is formatted according to the rules of the [Braille Authority of North America
(BANA)](https://www.brailleauthority.org/). Note that this does not select
[UEB](https://iceb.org/) as the braille code automatically.

Equivalent to specifying the value
`https://raw.githubusercontent.com/daisy/braille-stylesheets/refs/heads/main/bana/bana.scss` for the
"Custom style sheets" option.

See the [online documentation](https://daisy.github.io/braille-stylesheets/bana/) for more information.
</a:documentation>
                </choice>
            </px:type>
        </p:pipeinfo>
    </p:option>
    
    <p:option name="_:stylesheet" xmlns:_="embossed">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
          <p px:role="desc" xml:space="preserve" px:inherit="prepend">

A number of [partials](https://sass-lang.com/documentation/at-rules/import#partials) (helper style
sheet modules) are available for use in Sass style sheets:

- [http://www.daisy.org/pipeline/modules/braille/html-to-pef/_generate-toc.scss](http://daisy.github.io/pipeline/modules/braille/html-to-pef/src/main/resources/css/generate-toc):
  for generating a table of content
- [http://www.daisy.org/pipeline/modules/braille/html-to-pef/_tables.scss](http://daisy.github.io/pipeline/modules/braille/html-to-pef/src/main/resources/css/tables):
  for styling tables
- [http://www.daisy.org/pipeline/modules/braille/html-to-pef/_definition-lists.scss](http://daisy.github.io/pipeline/modules/braille/html-to-pef/src/main/resources/css/definition-lists):
  for styling definition lists
- [http://www.daisy.org/pipeline/modules/braille/html-to-pef/_legacy.scss](http://daisy.github.io/pipeline/modules/braille/html-to-pef/src/main/resources/css/_legacy.scss/):
  collection of styles that used to be included by default
</p>
        </p:documentation>
    </p:option>
    
    <!-- defined in ../../../../../../common-options.xpl -->
    <p:option name="stylesheet-parameters" cx:as="xs:string*"/>
    <p:option name="transform"/>
    <p:option name="include-preview"/>
    <p:option name="include-pdf"/>
    <p:option name="include-pef"/>
    <p:option name="include-obfl"/>
    <p:option name="include-css" px:type="boolean" select="'false'">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">Include HTML with inline CSS</h2>
            <p px:role="desc" xml:space="preserve">Whether or not the include the intermediary HTML with all CSS styles inlined (for debugging).</p>
        </p:documentation>
    </p:option>
    <p:option name="output-file-format"/>
    <p:option name="preview-table"/>
    <p:option name="pdf-offset-x"/>
    <p:option name="pdf-offset-y"/>
    <p:option name="pdf-scale-font"/>
    <p:option name="pdf-font-color"/>

    <!-- defined in ../../css/medium.params -->
    <p:option name="page-width"/>
    <p:option name="page-height"/>
    <p:option name="duplex"/>
    <p:option name="saddle-stitch"/>

    <!-- defined in ../../css/dotify.params -->
    <p:option name="hyphenation-at-page-breaks"/>
    <p:option name="allow-text-overflow-trimming"/>

    <!-- defined in ../../../../../../common-options.xpl -->
    <p:option name="result"/>
    <p:option name="pef"/>
    <p:option name="preview"/>
    <p:option name="pdf"/>
    <p:option name="obfl"/>

    <p:option name="html-with-css" px:output="result" px:type="anyDirURI" px:media-type="application/xhtml+xml" select="''">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">HTML with inline CSS</h2>
            <p px:role="desc">The intermediary HTML file with inline CSS.</p>
        </p:documentation>
    </p:option>
    
    <p:option name="temp-dir" required="true" px:output="temp" px:type="anyDirURI">
        <!-- directory used for temporary files -->
    </p:option>
    
    <!-- hidden options -->
    <p:option name="handle-xinclude" px:type="boolean" select="'false'" px:hidden="true">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
	        <p>Apply XIhitenclude processing on the source document.</p>
            <p>If this option is set, it is assumed that the source document is XHTML.</p>
        </p:documentation>
    </p:option>

    <p:import href="library.xpl">
        <p:documentation>
            px:html-to-pef
            px:html-to-pef.store
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/common-utils/library.xpl">
        <p:documentation>
            px:assert
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/fileset-utils/library.xpl">
        <p:documentation>
            px:fileset-add-entry
        </p:documentation>
    </p:import>
    <p:import href="http://www.daisy.org/pipeline/modules/html-utils/library.xpl">
        <p:documentation>
            px:html-load
        </p:documentation>
    </p:import>
    <cx:import href="http://www.daisy.org/pipeline/modules/css-utils/library.xsl" type="application/xslt+xml">
        <p:documentation>
            pf:css-parse-medium
        </p:documentation>
    </cx:import>
    <cx:import href="http://www.daisy.org/pipeline/modules/braille/pef-utils/library.xsl" type="application/xslt+xml">
        <p:documentation>
            pf:pef-assert-embossable
        </p:documentation>
    </cx:import>
    
    <!-- display message in CLI format because the option is already hidden in the GUI -->
    <px:assert message="The &quot;--transform&quot; option is deprecated. Please use the &quot;Braille code&quot; option for basic, and `@-daisy-text-transform' rules for more advanced transformer selection.">
        <p:with-option name="test" select="$transform=''"/>
    </px:assert>

    <!-- ========= -->
    <!-- LOAD HTML -->
    <!-- ========= -->
	<p:sink/>
    <px:fileset-add-entry media-type="application/xhtml+xml" name="source">
        <p:input port="source.fileset">
            <p:inline><d:fileset/></p:inline>
        </p:input>
        <p:input port="entry">
            <p:pipe step="main" port="source"/>
        </p:input>
    </px:fileset-add-entry>
    <px:html-load name="html" px:message="Loading HTML" px:progress=".04" warn-on-missing-files="false">
        <p:input port="source.in-memory">
            <p:pipe step="source" port="result.in-memory"/>
        </p:input>
        <p:with-option name="handle-xinclude" select="$handle-xinclude='true'"/>
    </px:html-load>
    
    <p:group name="convert-and-store" px:progress=".96">
        <p:output port="status">
            <p:pipe step="convert" port="status"/>
        </p:output>
        
        <p:variable name="medium"
                    select="pf:pef-assert-embossable(
                              pf:css-parse-medium((
                                ($output-file-format,'embossed AND (-daisy-format:pef)')[not(.='')][1],
                                map:merge((
                                  for $page-width in $page-width return map:entry('device-width',$page-width),
                                  for $page-height in $page-height return map:entry('device-height',$page-height),
                                  for $duplex in $duplex return map:entry('duplex',$duplex),
                                  for $saddle-stitch in $saddle-stitch return map:entry('saddle-stitch',$saddle-stitch),
                                  map:entry('-daisy-document-locale',(/*/@xml:lang,/*/@lang,'und')[1]))))))">
            <p:pipe step="main" port="source"/>
        </p:variable>
        
        <!-- ============ -->
        <!-- HTML TO PEF -->
        <!-- ============ -->
        <px:html-to-pef name="convert" px:message="Converting from HTML to PEF" px:progress="90/96">
            <p:input port="source.in-memory">
                <p:pipe step="html" port="result.in-memory"/>
            </p:input>
            <p:with-option name="temp-dir" select="concat($temp-dir,'convert/')"/>
            <p:with-option name="stylesheet" select="string-join(($formatting-standard,$_:stylesheet),' ')" xmlns:_="embossed"/>
            <p:with-option name="parameters" select="($stylesheet-parameters,
                                                      map:merge((
                                                        for $page-width in $page-width return map:entry('page-width',$page-width),
                                                        for $page-height in $page-width return map:entry('page-height',$page-height),
                                                        for $duplex in $duplex return map:entry('duplex',$duplex),
                                                        for $saddle-stitch in $saddle-stitch return map:entry('saddle-stitch',$saddle-stitch),
                                                        map:entry('hyphenation-at-page-breaks',$hyphenation-at-page-breaks),
                                                        map:entry('allow-text-overflow-trimming',$allow-text-overflow-trimming),
                                                        map:entry('preview-table',$preview-table))))"/>
            <p:with-option name="transform"
                           select="concat($braille-code,($transform,'(translator:liblouis)(formatter:dotify)')[not(.='')][1])"/>
            <p:with-option name="medium" select="$medium"/>
            <p:with-option name="include-obfl" select="$include-obfl"/>
        </px:html-to-pef>
        
        <!-- ========= -->
        <!-- STORE PEF -->
        <!-- ========= -->
        <px:html-to-pef.store px:progress="6/96">
            <p:input port="obfl">
                <p:pipe step="convert" port="obfl"/>
            </p:input>
            <p:input port="html">
                <p:pipe step="html" port="result.in-memory"/>
            </p:input>
            <p:input port="css">
                <p:pipe step="convert" port="css"/>
            </p:input>
            <p:with-option name="include-pef" select="$include-pef"/>
            <p:with-option name="include-preview" select="$include-preview"/>
            <p:with-option name="include-pdf" select="$include-pdf"/>
            <p:with-option name="include-css" select="$include-css"/>
            <p:with-option name="medium" select="$medium"/>
            <p:with-option name="preview-table" select="$preview-table"/>
            <p:with-option name="pdf-offset-x" select="$pdf-offset-x"/>
            <p:with-option name="pdf-offset-y" select="$pdf-offset-y"/>
            <p:with-option name="pdf-scale-font" select="$pdf-scale-font"/>
            <p:with-option name="pdf-font-color" select="$pdf-font-color"/>
            <p:with-option name="output-dir" select="$result"/>
            <p:with-option name="pef-output-dir" select="$pef"/>
            <p:with-option name="preview-output-dir" select="$preview"/>
            <p:with-option name="pdf-output-dir" select="$pdf"/>
            <p:with-option name="obfl-output-dir" select="$obfl"/>
            <p:with-option name="css-output-dir" select="$html-with-css"/>
        </px:html-to-pef.store>
    </p:group>
    
</p:declare-step>
