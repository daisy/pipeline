modules/braille-css-utils/VERSION := 6.0.1-SNAPSHOT
modules/braille-css-utils/RELEASED_VERSION := 6.0.0

$(TARGET_DIR)/state/modules/braille-css-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/braille-css-utils/.test
modules/braille-css-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/braille-css-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-css-utils/6.0.1-SNAPSHOT/braille-css-utils-6.0.1-SNAPSHOT.pom : modules/braille-css-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-css-utils/6.0.1-SNAPSHOT/braille-css-utils-6.0.1-SNAPSHOT% : modules/braille-css-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/braille-css-utils/.install.pom
modules/braille-css-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/braille-css-utils");

modules/braille-css-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/braille-css-utils/.install.jar
modules/braille-css-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/braille-css-utils/.install
modules/braille-css-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/braille-css-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/braille-css-utils/.install-doc.jar
modules/braille-css-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/braille-css-utils/.install-xprocdoc.jar
modules/braille-css-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/braille-css-utils/.install-javadoc.jar
modules/braille-css-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/braille-css-utils/.install-doc
modules/braille-css-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/braille-css-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/braille-css-utils/.compile-dependencies modules/braille-css-utils/.test-dependencies
modules/braille-css-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3-SNAPSHOT/calabash-adapter-7.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4-SNAPSHOT/saxon-adapter-5.8.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4-SNAPSHOT/modules-registry-5.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2-SNAPSHOT/framework-core-12.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3-SNAPSHOT/webservice-4.0.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/braille-css-utils/.test-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4-SNAPSHOT/modules-registry-5.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4-SNAPSHOT/saxon-adapter-5.8.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2-SNAPSHOT/logging-appender-3.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2-SNAPSHOT/framework-core-12.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3-SNAPSHOT/webservice-4.0.3-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-css-utils/6.0.1/braille-css-utils-6.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/braille-css-utils/6.0.1/braille-css-utils-6.0.1-% : modules/braille-css-utils/.release
	+//

.SECONDARY : modules/braille-css-utils/.release
modules/braille-css-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("braille-css-utils");

modules/braille-css-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2/common-utils-6.7.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3/calabash-adapter-7.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4/saxon-adapter-5.8.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4/modules-registry-5.0.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2/framework-core-12.1.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3/webservice-4.0.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2/logging-appender-3.0.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/braille-css-utils/.clean
.PHONY : modules/braille-css-utils/.clean
modules/braille-css-utils/.clean :
	rm("modules/braille-css-utils/target");
