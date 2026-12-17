modules/ocr-utils/VERSION := 1.2.1-SNAPSHOT
modules/ocr-utils/RELEASED_VERSION := 1.2.0

$(TARGET_DIR)/state/modules/ocr-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/ocr-utils/.test
modules/ocr-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.1-SNAPSHOT/ocr-utils-1.2.1-SNAPSHOT.pom : modules/ocr-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.1-SNAPSHOT/ocr-utils-1.2.1-SNAPSHOT% : modules/ocr-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/ocr-utils/.install.pom
modules/ocr-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/ocr-utils");

modules/ocr-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/ocr-utils/.install.jar
modules/ocr-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/ocr-utils/.install
modules/ocr-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/ocr-utils/.install-doc.jar
modules/ocr-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-xprocdoc.jar
modules/ocr-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-javadoc.jar
modules/ocr-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-doc
modules/ocr-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/ocr-utils/.compile-dependencies modules/ocr-utils/.test-dependencies
modules/ocr-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/ocr-utils/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.1/ocr-utils-1.2.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.1/ocr-utils-1.2.1-% : modules/ocr-utils/.release
	+//

.SECONDARY : modules/ocr-utils/.release
modules/ocr-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("ocr-utils");

modules/ocr-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/ocr-utils/.clean
.PHONY : modules/ocr-utils/.clean
modules/ocr-utils/.clean :
	rm("modules/ocr-utils/target");
