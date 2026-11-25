modules/word-to-dtbook/VERSION := 1.1.4

$(TARGET_DIR)/state/modules/word-to-dtbook/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/word-to-dtbook/.test
modules/word-to-dtbook/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/word-to-dtbook/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/word-to-dtbook/1.1.4/word-to-dtbook-1.1.4.pom : modules/word-to-dtbook/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/word-to-dtbook/1.1.4/word-to-dtbook-1.1.4% : modules/word-to-dtbook/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/word-to-dtbook/.install.pom
modules/word-to-dtbook/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/word-to-dtbook");

modules/word-to-dtbook/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/word-to-dtbook/.install.jar
modules/word-to-dtbook/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/word-to-dtbook/.install
modules/word-to-dtbook/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/word-to-dtbook/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/word-to-dtbook/.install-doc.jar
modules/word-to-dtbook/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/word-to-dtbook/.install-xprocdoc.jar
modules/word-to-dtbook/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/word-to-dtbook/.install-doc
modules/word-to-dtbook/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/word-to-dtbook/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/word-to-dtbook/.compile-dependencies modules/word-to-dtbook/.test-dependencies
modules/word-to-dtbook/.compile-dependencies :
modules/word-to-dtbook/.test-dependencies :

.SECONDARY : modules/word-to-dtbook/.release

clean : modules/word-to-dtbook/.clean
.PHONY : modules/word-to-dtbook/.clean
modules/word-to-dtbook/.clean :
	rm("modules/word-to-dtbook/target");
