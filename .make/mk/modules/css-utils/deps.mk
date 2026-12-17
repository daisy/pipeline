modules/css-utils/VERSION := 10.0.1-SNAPSHOT
modules/css-utils/RELEASED_VERSION := 10.0.0

$(TARGET_DIR)/state/modules/css-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/css-utils/.test
modules/css-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.1-SNAPSHOT/css-utils-10.0.1-SNAPSHOT.pom : modules/css-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.1-SNAPSHOT/css-utils-10.0.1-SNAPSHOT% : modules/css-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/css-utils/.install.pom
modules/css-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/css-utils");

modules/css-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/css-utils/.install.jar
modules/css-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/css-utils/.install
modules/css-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/css-utils/.install-doc.jar
modules/css-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-xprocdoc.jar
modules/css-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-javadoc.jar
modules/css-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-doc
modules/css-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/css-utils/.compile-dependencies modules/css-utils/.test-dependencies
modules/css-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/css-utils/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.1/css-utils-10.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.1/css-utils-10.0.1-% : modules/css-utils/.release
	+//

.SECONDARY : modules/css-utils/.release
modules/css-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("css-utils");

modules/css-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/css-utils/.clean
.PHONY : modules/css-utils/.clean
modules/css-utils/.clean :
	rm("modules/css-utils/target");
