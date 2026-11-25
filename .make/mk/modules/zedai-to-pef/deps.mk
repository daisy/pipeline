modules/zedai-to-pef/VERSION := 7.1.2

$(TARGET_DIR)/state/modules/zedai-to-pef/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/zedai-to-pef/.test
modules/zedai-to-pef/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-pef/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/zedai-to-pef/7.1.2/zedai-to-pef-7.1.2.pom : modules/zedai-to-pef/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/zedai-to-pef/7.1.2/zedai-to-pef-7.1.2% : modules/zedai-to-pef/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/zedai-to-pef/.install.pom
modules/zedai-to-pef/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/zedai-to-pef");

modules/zedai-to-pef/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-pef/.install.jar
modules/zedai-to-pef/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/zedai-to-pef/.install
modules/zedai-to-pef/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-pef/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-pef/.install-doc.jar
modules/zedai-to-pef/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/zedai-to-pef/.install-xprocdoc.jar
modules/zedai-to-pef/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/zedai-to-pef/.install-doc
modules/zedai-to-pef/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-pef/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-pef/.compile-dependencies modules/zedai-to-pef/.test-dependencies
modules/zedai-to-pef/.compile-dependencies :
modules/zedai-to-pef/.test-dependencies :

.SECONDARY : modules/zedai-to-pef/.release

clean : modules/zedai-to-pef/.clean
.PHONY : modules/zedai-to-pef/.clean
modules/zedai-to-pef/.clean :
	rm("modules/zedai-to-pef/target");
