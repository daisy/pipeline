VERSION := 0-SNAPSHOT

.SECONDARY : .install
.install : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/daisy/6-SNAPSHOT/daisy-6-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1-SNAPSHOT/modules-test-helper-3.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1-SNAPSHOT/ds-to-spi-annotations-1.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5-SNAPSHOT/ds-to-spi-annotations-processor-1.1.5-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2-SNAPSHOT/ds-to-spi-runtime-1.2.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/archetypes/basic-module/1.0.0-SNAPSHOT/basic-module-1.0.0-SNAPSHOT.maven-archetype \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xspec-runner/1.0.6-SNAPSHOT/xspec-runner-1.0.6-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xspec-maven-plugin/1.0.2-SNAPSHOT/xspec-maven-plugin-1.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/xprocspec/xprocspec/1.4.4-SNAPSHOT/xprocspec-1.4.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-api/1.3.1-SNAPSHOT/xproc-engine-api-1.3.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-calabash/1.2.1-SNAPSHOT/xproc-engine-calabash-1.2.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xprocspec-runner/1.2.9-SNAPSHOT/xprocspec-runner-1.2.9-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-maven-plugin/1.0.4-SNAPSHOT/xproc-maven-plugin-1.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/libs/jing/20151127.0.2-SNAPSHOT/jing-20151127.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/libs/jnaerator/0.11-p2-SNAPSHOT/jnaerator-0.11-p2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/libs/parboiled/1.0.1-SNAPSHOT/parboiled-1.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/libs/pegdown/1.0.1-SNAPSHOT/pegdown-1.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/libs/saxon-he/10.5-p1-SNAPSHOT/saxon-he-10.5-p1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/x/x/x-SNAPSHOT/x-x-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/clientlib-java-httpclient/2.1.3-SNAPSHOT/clientlib-java-httpclient-2.1.3-SNAPSHOT.jar

check : $(TARGET_DIR)/state/last-tested
.PHONY : $(TARGET_DIR)/state/last-tested
$(TARGET_DIR)/state/last-tested : \
	$(TARGET_DIR)/state/utils/daisy-parent/daisy-parent/last-tested \
	$(TARGET_DIR)/state/utils/build-utils/last-tested \
	$(TARGET_DIR)/state/utils/xspec-maven-plugin/last-tested \
	$(TARGET_DIR)/state/utils/xprocspec/last-tested \
	$(TARGET_DIR)/state/utils/xproc-maven-plugin/last-tested \
	$(TARGET_DIR)/state/libs/jstyleparser/last-tested \
	$(TARGET_DIR)/state/libs/braille-css/last-tested \
	$(TARGET_DIR)/state/libs/osgi-libs/last-tested \
	$(TARGET_DIR)/state/framework/last-tested \
	$(TARGET_DIR)/state/modules/last-tested \
	$(TARGET_DIR)/state/cli/last-tested \
	$(TARGET_DIR)/state/assembly/last-tested \
	$(TARGET_DIR)/state/website/target/maven/last-tested \
	$(TARGET_DIR)/state/clientlib/java/last-tested
