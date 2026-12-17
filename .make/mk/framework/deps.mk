framework/VERSION := 1.15.9-SNAPSHOT
framework/RELEASED_VERSION := 1.15.8

.SECONDARY : framework/.install
framework/.install : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-bom/1.15.9-SNAPSHOT/framework-bom-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/clientlib-java-jaxb/3.1.1-SNAPSHOT/clientlib-java-jaxb-3.1.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.9-SNAPSHOT/xproc-engine-daisy-pipeline-1.14.9-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline-logging/1.0.1-SNAPSHOT/xproc-engine-daisy-pipeline-logging-1.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1-SNAPSHOT/ds-to-spi-annotations-1.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5-SNAPSHOT/ds-to-spi-annotations-processor-1.1.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2-SNAPSHOT/ds-to-spi-runtime-1.2.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-build-helper/3.0.3-SNAPSHOT/modules-build-helper-3.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1-SNAPSHOT/modules-test-helper-3.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4-SNAPSHOT/saxon-adapter-5.8.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3-SNAPSHOT/calabash-adapter-7.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2-SNAPSHOT/framework-core-12.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.15-SNAPSHOT/framework-persistence-2.1.15-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2-SNAPSHOT/logging-appender-3.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4-SNAPSHOT/modules-registry-5.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/persistence-derby/2.0.14-SNAPSHOT/persistence-derby-2.0.14-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3-SNAPSHOT/webservice-4.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.jar

check : $(TARGET_DIR)/state/framework/last-tested
.PHONY : $(TARGET_DIR)/state/framework/last-tested
$(TARGET_DIR)/state/framework/last-tested : \
	$(TARGET_DIR)/state/framework/bom/last-tested \
	$(TARGET_DIR)/state/framework/parent/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/clientlib-java-jaxb/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/xproc-engine-daisy-pipeline/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/xproc-engine-daisy-pipeline-logging/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/ds-to-spi/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/modules-build-helper/last-tested \
	$(TARGET_DIR)/state/framework/build-utils/modules-test-helper/last-tested \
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
framework/.release : | .maven-init .group-eval

framework/.release :
