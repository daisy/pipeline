modules/metadata-utils/VERSION := 2.0.4-SNAPSHOT
modules/metadata-utils/RELEASED_VERSION := 2.0.3

$(TARGET_DIR)/state/modules/metadata-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/metadata-utils/.test
modules/metadata-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/metadata-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/metadata-utils/2.0.4-SNAPSHOT/metadata-utils-2.0.4-SNAPSHOT.pom : modules/metadata-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/metadata-utils/2.0.4-SNAPSHOT/metadata-utils-2.0.4-SNAPSHOT% : modules/metadata-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/metadata-utils/.install.pom
modules/metadata-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/metadata-utils");

modules/metadata-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/metadata-utils/.install.jar
modules/metadata-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/metadata-utils/.install
modules/metadata-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/metadata-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/metadata-utils/.install-doc.jar
modules/metadata-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/metadata-utils/.install-xprocdoc.jar
modules/metadata-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/metadata-utils/.install-doc
modules/metadata-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/metadata-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/metadata-utils/.compile-dependencies modules/metadata-utils/.test-dependencies
modules/metadata-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7-SNAPSHOT/modules-parent-1.15.7-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/metadata-utils/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/metadata-utils/2.0.4/metadata-utils-2.0.4.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/metadata-utils/2.0.4/metadata-utils-2.0.4-% : modules/metadata-utils/.release
	+//

.SECONDARY : modules/metadata-utils/.release
modules/metadata-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("metadata-utils");

modules/metadata-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7/modules-parent-1.15.7.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/metadata-utils/.clean
.PHONY : modules/metadata-utils/.clean
modules/metadata-utils/.clean :
	rm("modules/metadata-utils/target");
