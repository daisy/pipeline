framework/VERSION := 1.15.8

.SECONDARY : framework/.install
framework/.install :

check : $(TARGET_DIR)/state/framework/last-tested
.PHONY : $(TARGET_DIR)/state/framework/last-tested
$(TARGET_DIR)/state/framework/last-tested : \
	$(TARGET_DIR)/state/framework/bom/last-tested \
	$(TARGET_DIR)/state/framework/parent/last-tested \
	$(TARGET_DIR)/state/framework/utils/xproc-engine-daisy-pipeline/last-tested \
	$(TARGET_DIR)/state/framework/saxon-adapter/last-tested \
	$(TARGET_DIR)/state/framework/calabash-adapter/last-tested \
	$(TARGET_DIR)/state/framework/common-utils/last-tested \
	$(TARGET_DIR)/state/framework/framework-core/last-tested \
	$(TARGET_DIR)/state/framework/framework-persistence/last-tested \
	$(TARGET_DIR)/state/framework/logging-appender/last-tested \
	$(TARGET_DIR)/state/framework/modules-registry/last-tested \
	$(TARGET_DIR)/state/framework/persistence-derby/last-tested \
	$(TARGET_DIR)/state/framework/webservice/last-tested \
	$(TARGET_DIR)/state/framework/xproc-api/last-tested

.SECONDARY : framework/.release
