modules/VERSION := 1.15.7

.SECONDARY : modules/.install
modules/.install :

check : $(TARGET_DIR)/state/modules/last-tested
.PHONY : $(TARGET_DIR)/state/modules/last-tested
$(TARGET_DIR)/state/modules/last-tested : \
	$(TARGET_DIR)/state/modules/bom/last-tested \
	$(TARGET_DIR)/state/modules/parent/last-tested \
	$(TARGET_DIR)/state/modules/daisy202-utils/last-tested \
	$(TARGET_DIR)/state/modules/html-to-dtbook/last-tested \
	$(TARGET_DIR)/state/modules/html-to-pef/last-tested

.SECONDARY : modules/.release
