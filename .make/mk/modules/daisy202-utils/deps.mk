modules/daisy202-utils/VERSION := 1.8.2-SNAPSHOT
modules/daisy202-utils/RELEASED_VERSION := 1.8.1

$(TARGET_DIR)/state/modules/daisy202-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/daisy202-utils/.test
modules/daisy202-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/daisy202-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-utils/1.8.2-SNAPSHOT/daisy202-utils-1.8.2-SNAPSHOT.pom : modules/daisy202-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-utils/1.8.2-SNAPSHOT/daisy202-utils-1.8.2-SNAPSHOT% : modules/daisy202-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/daisy202-utils/.install.pom
modules/daisy202-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/daisy202-utils");

modules/daisy202-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy202-utils/.install.jar
modules/daisy202-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/daisy202-utils/.install
modules/daisy202-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/daisy202-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy202-utils/.install-doc.jar
modules/daisy202-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/daisy202-utils/.install-xprocdoc.jar
modules/daisy202-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/daisy202-utils/.install-doc
modules/daisy202-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/daisy202-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/daisy202-utils/.compile-dependencies modules/daisy202-utils/.test-dependencies
modules/daisy202-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/daisy202-utils/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-utils/1.8.2/daisy202-utils-1.8.2.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy202-utils/1.8.2/daisy202-utils-1.8.2-% : modules/daisy202-utils/.release
	+//

.SECONDARY : modules/daisy202-utils/.release
modules/daisy202-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("daisy202-utils");

modules/daisy202-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/daisy202-utils/.clean
.PHONY : modules/daisy202-utils/.clean
modules/daisy202-utils/.clean :
	rm("modules/daisy202-utils/target");
