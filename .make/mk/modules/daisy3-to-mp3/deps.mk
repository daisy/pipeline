modules/daisy3-to-mp3/VERSION := 1.2.12-SNAPSHOT
modules/daisy3-to-mp3/RELEASED_VERSION := 1.2.11

$(TARGET_DIR)/state/modules/daisy3-to-mp3/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/daisy3-to-mp3/.test
modules/daisy3-to-mp3/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12-SNAPSHOT/daisy3-to-mp3-1.2.12-SNAPSHOT.pom : modules/daisy3-to-mp3/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12-SNAPSHOT/daisy3-to-mp3-1.2.12-SNAPSHOT% : modules/daisy3-to-mp3/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/daisy3-to-mp3/.install.pom
modules/daisy3-to-mp3/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/daisy3-to-mp3");

modules/daisy3-to-mp3/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.install.jar
modules/daisy3-to-mp3/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/daisy3-to-mp3/.install
modules/daisy3-to-mp3/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.install-doc.jar
modules/daisy3-to-mp3/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/daisy3-to-mp3/.install-xprocdoc.jar
modules/daisy3-to-mp3/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/daisy3-to-mp3/.install-doc
modules/daisy3-to-mp3/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.compile-dependencies modules/daisy3-to-mp3/.test-dependencies
modules/daisy3-to-mp3/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/daisy3-to-mp3/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.12-SNAPSHOT/audio-encoder-lame-3.0.12-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12/daisy3-to-mp3-1.2.12.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12/daisy3-to-mp3-1.2.12-% : modules/daisy3-to-mp3/.release
	+//

.SECONDARY : modules/daisy3-to-mp3/.release
modules/daisy3-to-mp3/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("daisy3-to-mp3");

modules/daisy3-to-mp3/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.12/audio-encoder-lame-3.0.12.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/daisy3-to-mp3/.clean
.PHONY : modules/daisy3-to-mp3/.clean
modules/daisy3-to-mp3/.clean :
	rm("modules/daisy3-to-mp3/target");
