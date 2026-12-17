modules/dotify-utils/VERSION := 6.7.1-SNAPSHOT
modules/dotify-utils/RELEASED_VERSION := 6.7.0

$(TARGET_DIR)/state/modules/dotify-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/dotify-utils/.test
modules/dotify-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.1-SNAPSHOT/dotify-utils-6.7.1-SNAPSHOT.pom : modules/dotify-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.1-SNAPSHOT/dotify-utils-6.7.1-SNAPSHOT% : modules/dotify-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/dotify-utils/.install.pom
modules/dotify-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/dotify-utils");

modules/dotify-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/dotify-utils/.install.jar
modules/dotify-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/dotify-utils/.install
modules/dotify-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/dotify-utils/.install-doc.jar
modules/dotify-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-xprocdoc.jar
modules/dotify-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-javadoc.jar
modules/dotify-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-doc
modules/dotify-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dotify-utils/.compile-dependencies modules/dotify-utils/.test-dependencies
modules/dotify-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/dotify-utils/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.1/dotify-utils-6.7.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.1/dotify-utils-6.7.1-% : modules/dotify-utils/.release
	+//

.SECONDARY : modules/dotify-utils/.release
modules/dotify-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("dotify-utils");

modules/dotify-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/dotify-utils/.clean
.PHONY : modules/dotify-utils/.clean
modules/dotify-utils/.clean :
	rm("modules/dotify-utils/target");
