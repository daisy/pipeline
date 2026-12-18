modules/html-to-pef/VERSION := 10.1.1

$(TARGET_DIR)/state/modules/html-to-pef/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/html-to-pef/.test
modules/html-to-pef/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/html-to-pef/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/html-to-pef/10.1.1/html-to-pef-10.1.1.pom : modules/html-to-pef/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/html-to-pef/10.1.1/html-to-pef-10.1.1% : modules/html-to-pef/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/html-to-pef/.install.pom
modules/html-to-pef/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/html-to-pef");

modules/html-to-pef/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-pef/.install.jar
modules/html-to-pef/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/html-to-pef/.install
modules/html-to-pef/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/html-to-pef/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-pef/.install-doc.jar
modules/html-to-pef/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/html-to-pef/.install-xprocdoc.jar
modules/html-to-pef/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/html-to-pef/.install-doc
modules/html-to-pef/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/html-to-pef/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-pef/.compile-dependencies modules/html-to-pef/.test-dependencies
modules/html-to-pef/.compile-dependencies :
modules/html-to-pef/.test-dependencies :

.SECONDARY : modules/html-to-pef/.release

clean : modules/html-to-pef/.clean
.PHONY : modules/html-to-pef/.clean
modules/html-to-pef/.clean :
	rm("modules/html-to-pef/target");
