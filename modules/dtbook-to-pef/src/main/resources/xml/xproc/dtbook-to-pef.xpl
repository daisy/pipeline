<?xml version="1.0" encoding="UTF-8"?>
<p:declare-step type="px:dtbook-to-pef.script" version="1.0"
                xmlns:p="http://www.w3.org/ns/xproc"
                xmlns:px="http://www.daisy.org/ns/pipeline/xproc"
                xmlns:pf="http://www.daisy.org/ns/pipeline/functions"
                xmlns:c="http://www.w3.org/ns/xproc-step"
                xmlns:cx="http://xmlcalabash.com/ns/extensions"
                xmlns:map="http://www.w3.org/2005/xpath-functions/map"
                exclude-inline-prefixes="#all"
                name="main"
                px:input-filesets="daisy202"
                px:output-filesets="pef">

    <p:documentation xmlns="http://www.w3.org/1999/xhtml">
        <h1 px:role="name">DTBook to braille</h1>
        <p px:role="desc" xml:space="preserve">Transforms a DTBook (DAISY 3 XML) document into an embosser ready braille document.</p>
        <a px:role="homepage" href="http://daisy.github.io/pipeline/Get-Help/User-Guide/Scripts/dtbook-to-pef/">
            Online documentation
        </a>
        <address>
            Authors:
            <dl px:role="author">
                <dt>Name:</dt>
                <dd px:role="name">Bert Frees</dd>
                <dt>E-mail:</dt>
                <dd><a px:role="contact" href="mailto:bertfrees@gmail.com">bertfrees@gmail.com</a></dd>
                <dt>Organization:</dt>
                <dd px:role="organization" href="http://www.sbs-online.ch/">SBS</dd>
            </dl>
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

    <p:input port="source" primary="true" px:media-type="application/x-dtbook+xml">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">Input DTBook</h2>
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

- [http://www.daisy.org/pipeline/modules/braille/dtbook-to-pef/_generate-toc.scss](http://daisy.github.io/pipeline/modules/braille/dtbook-to-pef/src/main/resources/css/generate-toc):
  for generating a table of content
- [http://www.daisy.org/pipeline/modules/braille/dtbook-to-pef/_tables.scss](http://daisy.github.io/pipeline/modules/braille/dtbook-to-pef/src/main/resources/css/tables):
  for styling tables
- [http://www.daisy.org/pipeline/modules/braille/dtbook-to-pef/_definition-lists.scss](http://daisy.github.io/pipeline/modules/braille/dtbook-to-pef/src/main/resources/css/definition-lists):
  for styling definition lists
- [http://www.daisy.org/pipeline/modules/braille/dtbook-to-pef/_legacy.scss](http://daisy.github.io/pipeline/modules/braille/dtbook-to-pef/src/main/resources/css/_legacy.scss/):
  collection of styles that used to be included by default
</p>
        </p:documentation>
    </p:option>

    <p:option name="stylesheet-parameters"/>
    <p:option name="transform"/>
    <p:option name="include-preview"/>
    <p:option name="include-pdf"/>
    <p:option name="include-pef"/>
    <p:option name="include-obfl"/>
    <p:option name="include-css" px:type="boolean" select="'false'">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">Include DTBook with inline CSS</h2>
            <p px:role="desc" xml:space="preserve">Whether or not the include the intermediary DTBook with all CSS styles inlined (for debugging).</p>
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
    <p:option name="css" px:output="result" px:type="anyDirURI" px:media-type="application/x-dtbook+xml" select="''">
        <p:documentation xmlns="http://www.w3.org/1999/xhtml">
            <h2 px:role="name">DTBook with inline CSS</h2>
            <p px:role="desc">The intermediary DTBook file with inline CSS.</p>
        </p:documentation>
    </p:option>
    
    <p:option name="temp-dir" required="true" px:output="temp" px:type="anyDirURI">
        <!-- directory used for temporary files -->
    </p:option>
    
    <!-- ======= -->
    <!-- Imports -->
    <!-- ======= -->
    <p:import href="library.xpl">
        <p:documentation>
            px:dtbook-to-pef
            px:dtbook-to-pef.store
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
    <p:import href="http://www.daisy.org/pipeline/modules/dtbook-utils/library.xpl">
        <p:documentation>
            px:dtbook-load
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

    <!-- ======= -->
    <!-- LOAD -->
    <!-- ======= -->
    <p:sink/>
    <px:fileset-add-entry media-type="application/x-dtbook+xml" name="dtbook">
        <p:input port="entry">
            <p:pipe step="main" port="source"/>
        </p:input>
    </px:fileset-add-entry>
    <px:dtbook-load name="load" px:progress=".01" warn-on-missing-files="false">
        <p:input port="source.in-memory">
            <p:pipe step="dtbook" port="result.in-memory"/>
        </p:input>
    </px:dtbook-load>
    
    <p:group name="convert-and-store" px:progress=".98">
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
                                  map:entry('-daisy-document-locale',(/*/@xml:lang,'und')[1]))))))">
            <p:pipe step="main" port="source"/>
        </p:variable>
        
        <!-- ======= -->
        <!-- CONVERT -->
        <!-- ======= -->
        <px:dtbook-to-pef name="convert" px:message="Transforming from DTBook to PEF" px:progress="92/98">
            <p:input port="source.in-memory">
                <p:pipe step="load" port="result.in-memory"/>
            </p:input>
            <p:with-option name="temp-dir" select="$temp-dir"/>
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

        </px:dtbook-to-pef>
        
        <!-- ===== -->
        <!-- STORE -->
        <!-- ===== -->
        <px:dtbook-to-pef.store px:progress="6/98">
            <p:input port="dtbook">
                <p:pipe step="main" port="source"/>
            </p:input>
            <p:input port="obfl">
                <p:pipe step="convert" port="obfl"/>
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
            <p:with-option name="css-output-dir" select="$css"/>
        </px:dtbook-to-pef.store>
    </p:group>
    
</p:declare-step>
