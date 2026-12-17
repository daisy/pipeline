modules/tts-adapter-acapela/VERSION := 3.2.1-SNAPSHOT
modules/tts-adapter-acapela/RELEASED_VERSION := 3.2.0

$(TARGET_DIR)/state/modules/tts-adapter-acapela/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/tts-adapter-acapela/.test
modules/tts-adapter-acapela/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/tts-adapter-acapela/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-acapela/3.2.1-SNAPSHOT/tts-adapter-acapela-3.2.1-SNAPSHOT.pom : modules/tts-adapter-acapela/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-acapela/3.2.1-SNAPSHOT/tts-adapter-acapela-3.2.1-SNAPSHOT% : modules/tts-adapter-acapela/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/tts-adapter-acapela/.install.pom
modules/tts-adapter-acapela/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/tts-adapter-acapela");

modules/tts-adapter-acapela/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-adapter-acapela/.install.jar
modules/tts-adapter-acapela/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/tts-adapter-acapela/.install
modules/tts-adapter-acapela/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/tts-adapter-acapela/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-adapter-acapela/.install-doc.jar
modules/tts-adapter-acapela/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/tts-adapter-acapela/.install-xprocdoc.jar
modules/tts-adapter-acapela/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/tts-adapter-acapela/.install-doc
modules/tts-adapter-acapela/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/tts-adapter-acapela/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-adapter-acapela/.compile-dependencies modules/tts-adapter-acapela/.test-dependencies
modules/tts-adapter-acapela/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/tts-adapter-acapela/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-acapela/3.2.1/tts-adapter-acapela-3.2.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-adapter-acapela/3.2.1/tts-adapter-acapela-3.2.1-% : modules/tts-adapter-acapela/.release
	+//

.SECONDARY : modules/tts-adapter-acapela/.release
modules/tts-adapter-acapela/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("tts-adapter-acapela");

modules/tts-adapter-acapela/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/tts-adapter-acapela/.clean
.PHONY : modules/tts-adapter-acapela/.clean
modules/tts-adapter-acapela/.clean :
	rm("modules/tts-adapter-acapela/target");
