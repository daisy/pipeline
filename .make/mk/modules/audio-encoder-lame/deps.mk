modules/audio-encoder-lame/VERSION := 3.0.11

$(TARGET_DIR)/state/modules/audio-encoder-lame/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/audio-encoder-lame/.test
modules/audio-encoder-lame/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/audio-encoder-lame/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.11/audio-encoder-lame-3.0.11.pom : modules/audio-encoder-lame/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.11/audio-encoder-lame-3.0.11% : modules/audio-encoder-lame/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/audio-encoder-lame/.install.pom
modules/audio-encoder-lame/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/audio-encoder-lame");

modules/audio-encoder-lame/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/audio-encoder-lame/.install.jar
modules/audio-encoder-lame/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/audio-encoder-lame/.install
modules/audio-encoder-lame/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/audio-encoder-lame/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/audio-encoder-lame/.install-doc.jar
modules/audio-encoder-lame/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/audio-encoder-lame/.install-xprocdoc.jar
modules/audio-encoder-lame/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/audio-encoder-lame/.install-doc
modules/audio-encoder-lame/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/audio-encoder-lame/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/audio-encoder-lame/.compile-dependencies modules/audio-encoder-lame/.test-dependencies
modules/audio-encoder-lame/.compile-dependencies :
modules/audio-encoder-lame/.test-dependencies :

.SECONDARY : modules/audio-encoder-lame/.release

clean : modules/audio-encoder-lame/.clean
.PHONY : modules/audio-encoder-lame/.clean
modules/audio-encoder-lame/.clean :
	rm("modules/audio-encoder-lame/target");
