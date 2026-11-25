modules/VERSION := 1.15.6

.SECONDARY : modules/.install
modules/.install :

check : $(TARGET_DIR)/state/modules/last-tested
.PHONY : $(TARGET_DIR)/state/modules/last-tested
$(TARGET_DIR)/state/modules/last-tested : \
	$(TARGET_DIR)/state/modules/bom/last-tested \
	$(TARGET_DIR)/state/modules/parent/last-tested \
	$(TARGET_DIR)/state/modules/audio-encoder-lame/last-tested \
	$(TARGET_DIR)/state/modules/braille-common/last-tested \
	$(TARGET_DIR)/state/modules/braille-css-utils/last-tested \
	$(TARGET_DIR)/state/modules/common-utils/last-tested \
	$(TARGET_DIR)/state/modules/css-utils/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-utils/last-tested \
	$(TARGET_DIR)/state/modules/daisy3-utils/last-tested \
	$(TARGET_DIR)/state/modules/dotify-utils/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-daisy3/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-ebraille/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-latex/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/dtbook-utils/last-tested \
	$(TARGET_DIR)/state/modules/epub-utils/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-daisy202/last-tested \
	$(TARGET_DIR)/state/modules/epub3-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/html-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/html-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/html-utils/last-tested \
	$(TARGET_DIR)/state/modules/liblouis-utils/last-tested \
	$(TARGET_DIR)/state/modules/mathcat-adapter/last-tested \
	$(TARGET_DIR)/state/modules/mathml-utils/last-tested \
	$(TARGET_DIR)/state/modules/nlp-common/last-tested \
	$(TARGET_DIR)/state/modules/ocr-utils/last-tested \
	$(TARGET_DIR)/state/modules/pandoc-adapter/last-tested \
	$(TARGET_DIR)/state/modules/pipeline1-adapter/last-tested \
	$(TARGET_DIR)/state/modules/pef-utils/last-tested \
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
	$(TARGET_DIR)/state/modules/word-to-dtbook/last-tested \
	$(TARGET_DIR)/state/modules/zedai-to-epub3/last-tested \
	$(TARGET_DIR)/state/modules/zedai-to-pef/last-tested \
	$(TARGET_DIR)/state/modules/zedai-utils/last-tested

.SECONDARY : modules/.release
