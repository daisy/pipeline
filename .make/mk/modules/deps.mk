modules/VERSION := 1.15.8-SNAPSHOT
modules/RELEASED_VERSION := 1.15.7

.SECONDARY : modules/.install
modules/.install : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-bom/1.15.8-SNAPSHOT/modules-bom-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ace-adapter/1.0.14-SNAPSHOT/ace-adapter-1.0.14-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/asciimath-utils/2.0.3-SNAPSHOT/asciimath-utils-2.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-common/5.1.10-SNAPSHOT/audio-common-5.1.10-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.12-SNAPSHOT/audio-encoder-lame-3.0.12-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-common/7.1.1-SNAPSHOT/braille-common-7.1.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-css-utils/6.0.1-SNAPSHOT/braille-css-utils-6.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/common-utils/3.5.1-SNAPSHOT/common-utils-3.5.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.1-SNAPSHOT/css-utils-10.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-to-daisy3/1.0.13-SNAPSHOT/daisy202-to-daisy3-1.0.13-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-to-epub3/2.1.7-SNAPSHOT/daisy202-to-epub3-2.1.7-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-to-mp3/1.1.11-SNAPSHOT/daisy202-to-mp3-1.1.11-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-utils/1.8.2-SNAPSHOT/daisy202-utils-1.8.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-daisy202/2.1.10-SNAPSHOT/daisy3-to-daisy202-2.1.10-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-epub3/3.1.7-SNAPSHOT/daisy3-to-epub3-3.1.7-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12-SNAPSHOT/daisy3-to-mp3-1.2.12-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.2-SNAPSHOT/daisy3-utils-4.3.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.1-SNAPSHOT/dotify-utils-6.7.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-daisy3/4.1.3-SNAPSHOT/dtbook-to-daisy3-4.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-ebraille/1.3.2-SNAPSHOT/dtbook-to-ebraille-1.3.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-epub3/2.9.2-SNAPSHOT/dtbook-to-epub3-2.9.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-html/4.1.2-SNAPSHOT/dtbook-to-html-4.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-latex/1.0.2-SNAPSHOT/dtbook-to-latex-1.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-odt/2.2.1-SNAPSHOT/dtbook-to-odt-2.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dtbook-to-pef/13.1.1-SNAPSHOT/dtbook-to-pef-13.1.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-rtf/2.0.16-SNAPSHOT/dtbook-to-rtf-2.0.16-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-zedai/4.2.2-SNAPSHOT/dtbook-to-zedai-4.2.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-utils/6.3.1-SNAPSHOT/dtbook-utils-6.3.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub-to-daisy/1.5.2-SNAPSHOT/epub-to-daisy-1.5.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub-utils/2.6.1-SNAPSHOT/epub-utils-2.6.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub3-to-daisy202/2.2.14-SNAPSHOT/epub3-to-daisy202-2.2.14-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub3-to-daisy3/1.0.15-SNAPSHOT/epub3-to-daisy3-1.0.15-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub3-to-html/1.0.3-SNAPSHOT/epub3-to-html-1.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/epub3-to-pef/10.1.1-SNAPSHOT/epub3-to-pef-10.1.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epubcheck-adapter/1.1.16-SNAPSHOT/epubcheck-adapter-1.1.16-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/file-utils/5.0.2-SNAPSHOT/file-utils-5.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/fileset-utils/8.0.2-SNAPSHOT/fileset-utils-8.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-to-dtbook/2.0.13-SNAPSHOT/html-to-dtbook-2.0.13-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-to-epub3/2.6.2-SNAPSHOT/html-to-epub3-2.6.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/html-to-pef/10.1.2-SNAPSHOT/html-to-pef-10.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-utils/6.7.1-SNAPSHOT/html-utils-6.7.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/image-utils/1.0.10-SNAPSHOT/image-utils-1.0.10-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/libhyphen-utils/3.5.2-SNAPSHOT/libhyphen-utils-3.5.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/liblouis-utils/6.6.1-SNAPSHOT/liblouis-utils-6.6.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathcat-adapter/1.1.1-SNAPSHOT/mathcat-adapter-1.1.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathml-utils/1.2.1-SNAPSHOT/mathml-utils-1.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mediatype-utils/2.1.3-SNAPSHOT/mediatype-utils-2.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/metadata-utils/2.0.4-SNAPSHOT/metadata-utils-2.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/nlp-common/3.1.2-SNAPSHOT/nlp-common-3.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/obfl-utils/2.0.3-SNAPSHOT/obfl-utils-2.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.1-SNAPSHOT/ocr-utils-1.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/odf-utils/1.0.9-SNAPSHOT/odf-utils-1.0.9-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/pandoc-adapter/1.0.3-SNAPSHOT/pandoc-adapter-1.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/pipeline1-adapter/1.1.5-SNAPSHOT/pipeline1-adapter-1.1.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/pef-utils/8.0.4-SNAPSHOT/pef-utils-8.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/smil-utils/4.0.6-SNAPSHOT/smil-utils-4.0.6-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-acapela/3.2.1-SNAPSHOT/tts-adapter-acapela-3.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-aws/1.0.5-SNAPSHOT/tts-adapter-aws-1.0.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-azure/1.1.7-SNAPSHOT/tts-adapter-azure-1.1.7-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-cereproc/1.2.1-SNAPSHOT/tts-adapter-cereproc-1.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-espeak/3.0.20-SNAPSHOT/tts-adapter-espeak-3.0.20-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-google/1.3.5-SNAPSHOT/tts-adapter-google-1.3.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-osx/3.3.1-SNAPSHOT/tts-adapter-osx-3.3.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-qfrency/1.0.16-SNAPSHOT/tts-adapter-qfrency-1.0.16-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-sapinative/3.2.5-SNAPSHOT/tts-adapter-sapinative-3.2.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.1-SNAPSHOT/tts-common-9.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.7-SNAPSHOT/tts-mocks-1.0.7-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/validation-utils/2.0.5-SNAPSHOT/validation-utils-2.0.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/word-to-dtbook/1.1.5-SNAPSHOT/word-to-dtbook-1.1.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-to-epub3/2.8.2-SNAPSHOT/zedai-to-epub3-2.8.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-to-html/2.6.4-SNAPSHOT/zedai-to-html-2.6.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/zedai-to-pef/7.1.3-SNAPSHOT/zedai-to-pef-7.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-utils/1.3.4-SNAPSHOT/zedai-utils-1.3.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zip-utils/2.1.12-SNAPSHOT/zip-utils-2.1.12-SNAPSHOT.jar

check : $(TARGET_DIR)/state/modules/last-tested
.PHONY : $(TARGET_DIR)/state/modules/last-tested
$(TARGET_DIR)/state/modules/last-tested : \
	$(TARGET_DIR)/state/modules/bom/last-tested \
	$(TARGET_DIR)/state/modules/parent/last-tested \
	$(TARGET_DIR)/state/modules/ace-adapter/last-tested \
	$(TARGET_DIR)/state/modules/asciimath-utils/last-tested \
	$(TARGET_DIR)/state/modules/audio-common/last-tested \
	$(TARGET_DIR)/state/modules/audio-encoder-lame/last-tested \
	$(TARGET_DIR)/state/modules/braille-common/last-tested \
	$(TARGET_DIR)/state/modules/braille-css-utils/last-tested \
	$(TARGET_DIR)/state/modules/common-utils/last-tested \
	$(TARGET_DIR)/state/modules/css-utils/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-to-daisy3/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-to-mp3/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-utils/last-tested \
	$(TARGET_DIR)/state/modules/daisy3-to-daisy202/last-tested \
	$(TARGET_DIR)/state/modules/daisy3-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/daisy3-to-mp3/last-tested \
	$(TARGET_DIR)/state/modules/daisy3-utils/last-tested \
	$(TARGET_DIR)/state/modules/dotify-utils/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-daisy3/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-ebraille/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-html/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-latex/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-odt/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-rtf/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-zedai/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-utils/last-tested \
	$(TARGET_DIR)/state/modules/epub-to-daisy/last-tested \
	$(TARGET_DIR)/state/modules/epub-utils/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-daisy202/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-daisy3/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-html/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/epubcheck-adapter/last-tested \
	$(TARGET_DIR)/state/modules/file-utils/last-tested \
	$(TARGET_DIR)/state/modules/fileset-utils/last-tested \
	$(TARGET_DIR)/state/modules/html-to-dtbook/last-tested \
	$(TARGET_DIR)/state/modules/html-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/html-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/html-utils/last-tested \
	$(TARGET_DIR)/state/modules/image-utils/last-tested \
	$(TARGET_DIR)/state/modules/libhyphen-utils/last-tested \
	$(TARGET_DIR)/state/modules/liblouis-utils/last-tested \
	$(TARGET_DIR)/state/modules/mathcat-adapter/last-tested \
	$(TARGET_DIR)/state/modules/mathml-utils/last-tested \
	$(TARGET_DIR)/state/modules/mediatype-utils/last-tested \
	$(TARGET_DIR)/state/modules/metadata-utils/last-tested \
	$(TARGET_DIR)/state/modules/nlp-common/last-tested \
	$(TARGET_DIR)/state/modules/obfl-utils/last-tested \
	$(TARGET_DIR)/state/modules/ocr-utils/last-tested \
	$(TARGET_DIR)/state/modules/odf-utils/last-tested \
	$(TARGET_DIR)/state/modules/pandoc-adapter/last-tested \
	$(TARGET_DIR)/state/modules/pipeline1-adapter/last-tested \
	$(TARGET_DIR)/state/modules/pef-utils/last-tested \
	$(TARGET_DIR)/state/modules/smil-utils/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-acapela/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-aws/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-azure/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-cereproc/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-espeak/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-google/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-osx/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-qfrency/last-tested \
	$(TARGET_DIR)/state/modules/tts-adapter-sapinative/last-tested \
	$(TARGET_DIR)/state/modules/tts-common/last-tested \
	$(TARGET_DIR)/state/modules/tts-mocks/last-tested \
	$(TARGET_DIR)/state/modules/validation-utils/last-tested \
	$(TARGET_DIR)/state/modules/word-to-dtbook/last-tested \
	$(TARGET_DIR)/state/modules/zedai-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/zedai-to-html/last-tested \
	$(TARGET_DIR)/state/modules/zedai-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/zedai-utils/last-tested \
	$(TARGET_DIR)/state/modules/zip-utils/last-tested

.SECONDARY : modules/.release
modules/.release : | .maven-init .group-eval

modules/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-bom/1.15.9/framework-bom-1.15.9.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3/webservice-4.0.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2/common-utils-6.7.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2/framework-core-12.1.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3/calabash-adapter-7.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4/saxon-adapter-5.8.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4/modules-registry-5.0.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2/logging-appender-3.0.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar
