modules/tts-common/VERSION := 9.2.1-SNAPSHOT
modules/tts-common/RELEASED_VERSION := 9.2.0

$(TARGET_DIR)/state/modules/tts-common/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/tts-common/.test
modules/tts-common/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/tts-common/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.1-SNAPSHOT/tts-common-9.2.1-SNAPSHOT.pom : modules/tts-common/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.1-SNAPSHOT/tts-common-9.2.1-SNAPSHOT% : modules/tts-common/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/tts-common/.install.pom
modules/tts-common/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/tts-common");

modules/tts-common/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-common/.install.jar
modules/tts-common/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/tts-common/.install
modules/tts-common/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/tts-common/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-common/.install-doc.jar
modules/tts-common/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/tts-common/.install-xprocdoc.jar
modules/tts-common/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/tts-common/.install-javadoc.jar
modules/tts-common/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/tts-common/.install-doc
modules/tts-common/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/tts-common/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-common/.compile-dependencies modules/tts-common/.test-dependencies
modules/tts-common/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/tts-common/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.1/tts-common-9.2.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.1/tts-common-9.2.1-% : modules/tts-common/.release
	+//

.SECONDARY : modules/tts-common/.release
modules/tts-common/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("tts-common");

modules/tts-common/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/tts-common/.clean
.PHONY : modules/tts-common/.clean
modules/tts-common/.clean :
	rm("modules/tts-common/target");
