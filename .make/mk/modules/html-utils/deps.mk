modules/html-utils/VERSION := 6.7.1-SNAPSHOT
modules/html-utils/RELEASED_VERSION := 6.7.0

$(TARGET_DIR)/state/modules/html-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/html-utils/.test
modules/html-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/html-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-utils/6.7.1-SNAPSHOT/html-utils-6.7.1-SNAPSHOT.pom : modules/html-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-utils/6.7.1-SNAPSHOT/html-utils-6.7.1-SNAPSHOT% : modules/html-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/html-utils/.install.pom
modules/html-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/html-utils");

modules/html-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/html-utils/.install.jar
modules/html-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/html-utils/.install
modules/html-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/html-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/html-utils/.install-doc.jar
modules/html-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/html-utils/.install-xprocdoc.jar
modules/html-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/html-utils/.install-doc
modules/html-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/html-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-utils/.compile-dependencies modules/html-utils/.test-dependencies
modules/html-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/html-utils/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-utils/6.7.1/html-utils-6.7.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-utils/6.7.1/html-utils-6.7.1-% : modules/html-utils/.release
	+//

.SECONDARY : modules/html-utils/.release
modules/html-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("html-utils");

modules/html-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/html-utils/.clean
.PHONY : modules/html-utils/.clean
modules/html-utils/.clean :
	rm("modules/html-utils/target");
