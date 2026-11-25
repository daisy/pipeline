modules/html-to-epub3/VERSION := 2.6.1

$(TARGET_DIR)/state/modules/html-to-epub3/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/html-to-epub3/.test
modules/html-to-epub3/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/html-to-epub3/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-to-epub3/2.6.1/html-to-epub3-2.6.1.pom : modules/html-to-epub3/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/html-to-epub3/2.6.1/html-to-epub3-2.6.1% : modules/html-to-epub3/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/html-to-epub3/.install.pom
modules/html-to-epub3/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/html-to-epub3");

modules/html-to-epub3/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-epub3/.install.jar
modules/html-to-epub3/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/html-to-epub3/.install
modules/html-to-epub3/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/html-to-epub3/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-epub3/.install-doc.jar
modules/html-to-epub3/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/html-to-epub3/.install-xprocdoc.jar
modules/html-to-epub3/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/html-to-epub3/.install-doc
modules/html-to-epub3/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/html-to-epub3/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/html-to-epub3/.compile-dependencies modules/html-to-epub3/.test-dependencies
modules/html-to-epub3/.compile-dependencies :
modules/html-to-epub3/.test-dependencies :

.SECONDARY : modules/html-to-epub3/.release

clean : modules/html-to-epub3/.clean
.PHONY : modules/html-to-epub3/.clean
modules/html-to-epub3/.clean :
	rm("modules/html-to-epub3/target");
