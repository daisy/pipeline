modules/dtbook-to-pef/VERSION := 13.1.0

$(TARGET_DIR)/state/modules/dtbook-to-pef/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/dtbook-to-pef/.test
modules/dtbook-to-pef/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-pef/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dtbook-to-pef/13.1.0/dtbook-to-pef-13.1.0.pom : modules/dtbook-to-pef/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dtbook-to-pef/13.1.0/dtbook-to-pef-13.1.0% : modules/dtbook-to-pef/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/dtbook-to-pef/.install.pom
modules/dtbook-to-pef/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/dtbook-to-pef");

modules/dtbook-to-pef/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-pef/.install.jar
modules/dtbook-to-pef/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/dtbook-to-pef/.install
modules/dtbook-to-pef/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-pef/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-pef/.install-doc.jar
modules/dtbook-to-pef/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/dtbook-to-pef/.install-xprocdoc.jar
modules/dtbook-to-pef/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/dtbook-to-pef/.install-doc
modules/dtbook-to-pef/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-pef/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-pef/.compile-dependencies modules/dtbook-to-pef/.test-dependencies
modules/dtbook-to-pef/.compile-dependencies :
modules/dtbook-to-pef/.test-dependencies :

.SECONDARY : modules/dtbook-to-pef/.release

clean : modules/dtbook-to-pef/.clean
.PHONY : modules/dtbook-to-pef/.clean
modules/dtbook-to-pef/.clean :
	rm("modules/dtbook-to-pef/target");
