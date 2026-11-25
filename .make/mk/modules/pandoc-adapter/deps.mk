modules/pandoc-adapter/VERSION := 1.0.2

$(TARGET_DIR)/state/modules/pandoc-adapter/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/pandoc-adapter/.test
modules/pandoc-adapter/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/pandoc-adapter/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/pandoc-adapter/1.0.2/pandoc-adapter-1.0.2.pom : modules/pandoc-adapter/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/pandoc-adapter/1.0.2/pandoc-adapter-1.0.2% : modules/pandoc-adapter/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/pandoc-adapter/.install.pom
modules/pandoc-adapter/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/pandoc-adapter");

modules/pandoc-adapter/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/pandoc-adapter/.install.jar
modules/pandoc-adapter/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/pandoc-adapter/.install
modules/pandoc-adapter/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/pandoc-adapter/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/pandoc-adapter/.install-doc.jar
modules/pandoc-adapter/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/pandoc-adapter/.install-xprocdoc.jar
modules/pandoc-adapter/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/pandoc-adapter/.install-doc
modules/pandoc-adapter/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/pandoc-adapter/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/pandoc-adapter/.compile-dependencies modules/pandoc-adapter/.test-dependencies
modules/pandoc-adapter/.compile-dependencies :
modules/pandoc-adapter/.test-dependencies :

.SECONDARY : modules/pandoc-adapter/.release

clean : modules/pandoc-adapter/.clean
.PHONY : modules/pandoc-adapter/.clean
modules/pandoc-adapter/.clean :
	rm("modules/pandoc-adapter/target");
