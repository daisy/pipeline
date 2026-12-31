modules/image-utils/VERSION := 1.0.10-SNAPSHOT
modules/image-utils/RELEASED_VERSION := 1.0.9

$(TARGET_DIR)/state/modules/image-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/image-utils/.test
modules/image-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/image-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/image-utils/1.0.10-SNAPSHOT/image-utils-1.0.10-SNAPSHOT.pom : modules/image-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/image-utils/1.0.10-SNAPSHOT/image-utils-1.0.10-SNAPSHOT% : modules/image-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/image-utils/.install.pom
modules/image-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/image-utils");

modules/image-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/image-utils/.install.jar
modules/image-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/image-utils/.install
modules/image-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/image-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/image-utils/.install-doc.jar
modules/image-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/image-utils/.install-xprocdoc.jar
modules/image-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/image-utils/.install-doc
modules/image-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/image-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/image-utils/.compile-dependencies modules/image-utils/.test-dependencies
modules/image-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4-SNAPSHOT/modules-registry-5.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/image-utils/.test-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3-SNAPSHOT/calabash-adapter-7.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4-SNAPSHOT/saxon-adapter-5.8.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4-SNAPSHOT/modules-registry-5.0.4-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2-SNAPSHOT/logging-appender-3.0.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2-SNAPSHOT/framework-core-12.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3-SNAPSHOT/webservice-4.0.3-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/image-utils/1.0.10/image-utils-1.0.10.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/image-utils/1.0.10/image-utils-1.0.10-% : modules/image-utils/.release
	+//

.SECONDARY : modules/image-utils/.release
modules/image-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("image-utils");

modules/image-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3/calabash-adapter-7.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2/common-utils-6.7.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.4/saxon-adapter-5.8.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.4/modules-registry-5.0.4.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/logging-appender/3.0.2/logging-appender-3.0.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2/framework-core-12.1.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.3/webservice-4.0.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/image-utils/.clean
.PHONY : modules/image-utils/.clean
modules/image-utils/.clean :
	rm("modules/image-utils/target");
