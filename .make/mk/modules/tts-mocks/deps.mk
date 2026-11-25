modules/tts-mocks/VERSION := 1.0.6

$(TARGET_DIR)/state/modules/tts-mocks/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/tts-mocks/.test
modules/tts-mocks/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.6/tts-mocks-1.0.6.pom : modules/tts-mocks/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.6/tts-mocks-1.0.6% : modules/tts-mocks/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/tts-mocks/.install.pom
modules/tts-mocks/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/tts-mocks");

modules/tts-mocks/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-mocks/.install.jar
modules/tts-mocks/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/tts-mocks/.install
modules/tts-mocks/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-mocks/.install-doc.jar
modules/tts-mocks/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/tts-mocks/.install-xprocdoc.jar
modules/tts-mocks/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/tts-mocks/.install-doc
modules/tts-mocks/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-mocks/.compile-dependencies modules/tts-mocks/.test-dependencies
modules/tts-mocks/.compile-dependencies :
modules/tts-mocks/.test-dependencies :

.SECONDARY : modules/tts-mocks/.release

clean : modules/tts-mocks/.clean
.PHONY : modules/tts-mocks/.clean
modules/tts-mocks/.clean :
	rm("modules/tts-mocks/target");
