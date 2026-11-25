modules/dtbook-to-epub3/VERSION := 2.9.1

$(TARGET_DIR)/state/modules/dtbook-to-epub3/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/dtbook-to-epub3/.test
modules/dtbook-to-epub3/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-epub3/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-epub3/2.9.1/dtbook-to-epub3-2.9.1.pom : modules/dtbook-to-epub3/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-to-epub3/2.9.1/dtbook-to-epub3-2.9.1% : modules/dtbook-to-epub3/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/dtbook-to-epub3/.install.pom
modules/dtbook-to-epub3/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/dtbook-to-epub3");

modules/dtbook-to-epub3/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-epub3/.install.jar
modules/dtbook-to-epub3/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/dtbook-to-epub3/.install
modules/dtbook-to-epub3/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-epub3/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-epub3/.install-doc.jar
modules/dtbook-to-epub3/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/dtbook-to-epub3/.install-xprocdoc.jar
modules/dtbook-to-epub3/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/dtbook-to-epub3/.install-doc
modules/dtbook-to-epub3/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/dtbook-to-epub3/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-to-epub3/.compile-dependencies modules/dtbook-to-epub3/.test-dependencies
modules/dtbook-to-epub3/.compile-dependencies :
modules/dtbook-to-epub3/.test-dependencies :

.SECONDARY : modules/dtbook-to-epub3/.release

clean : modules/dtbook-to-epub3/.clean
.PHONY : modules/dtbook-to-epub3/.clean
modules/dtbook-to-epub3/.clean :
	rm("modules/dtbook-to-epub3/target");
