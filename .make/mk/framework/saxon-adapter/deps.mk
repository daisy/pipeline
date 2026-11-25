framework/saxon-adapter/VERSION := 5.8.3

$(TARGET_DIR)/state/framework/saxon-adapter/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/saxon-adapter/.test
framework/saxon-adapter/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/saxon-adapter/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.3/saxon-adapter-5.8.3.pom : framework/saxon-adapter/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/saxon-adapter/5.8.3/saxon-adapter-5.8.3% : framework/saxon-adapter/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/saxon-adapter/.install.pom
framework/saxon-adapter/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/saxon-adapter");

framework/saxon-adapter/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/saxon-adapter/.install.jar
framework/saxon-adapter/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/saxon-adapter/.install
framework/saxon-adapter/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/saxon-adapter/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/saxon-adapter/.install-javadoc.jar
framework/saxon-adapter/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/saxon-adapter/.install-doc
framework/saxon-adapter/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/saxon-adapter/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/saxon-adapter/.compile-dependencies framework/saxon-adapter/.test-dependencies
framework/saxon-adapter/.compile-dependencies :
framework/saxon-adapter/.test-dependencies :

.SECONDARY : framework/saxon-adapter/.release

clean : framework/saxon-adapter/.clean
.PHONY : framework/saxon-adapter/.clean
framework/saxon-adapter/.clean :
	rm("framework/saxon-adapter/target");
