framework/framework-core/VERSION := 12.1.1

$(TARGET_DIR)/state/framework/framework-core/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/framework-core/.test
framework/framework-core/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/framework-core/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.1/framework-core-12.1.1.pom : framework/framework-core/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.1/framework-core-12.1.1% : framework/framework-core/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/framework-core/.install.pom
framework/framework-core/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/framework-core");

framework/framework-core/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-core/.install.jar
framework/framework-core/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/framework-core/.install
framework/framework-core/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/framework-core/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-core/.install-javadoc.jar
framework/framework-core/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/framework-core/.install-doc
framework/framework-core/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/framework-core/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-core/.compile-dependencies framework/framework-core/.test-dependencies
framework/framework-core/.compile-dependencies :
framework/framework-core/.test-dependencies :

.SECONDARY : framework/framework-core/.release

clean : framework/framework-core/.clean
.PHONY : framework/framework-core/.clean
framework/framework-core/.clean :
	rm("framework/framework-core/target");
