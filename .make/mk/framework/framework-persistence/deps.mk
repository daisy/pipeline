framework/framework-persistence/VERSION := 2.1.14

$(TARGET_DIR)/state/framework/framework-persistence/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/framework-persistence/.test
framework/framework-persistence/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.14/framework-persistence-2.1.14.pom : framework/framework-persistence/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.14/framework-persistence-2.1.14% : framework/framework-persistence/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/framework-persistence/.install.pom
framework/framework-persistence/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/framework-persistence");

framework/framework-persistence/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-persistence/.install.jar
framework/framework-persistence/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/framework-persistence/.install
framework/framework-persistence/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-persistence/.install-doc
framework/framework-persistence/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-persistence/.compile-dependencies framework/framework-persistence/.test-dependencies
framework/framework-persistence/.compile-dependencies :
framework/framework-persistence/.test-dependencies :

.SECONDARY : framework/framework-persistence/.release

clean : framework/framework-persistence/.clean
.PHONY : framework/framework-persistence/.clean
framework/framework-persistence/.clean :
	rm("framework/framework-persistence/target");
