framework/modules-registry/VERSION := 5.0.3

$(TARGET_DIR)/state/framework/modules-registry/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/modules-registry/.test
framework/modules-registry/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/modules-registry/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.3/modules-registry-5.0.3.pom : framework/modules-registry/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules-registry/5.0.3/modules-registry-5.0.3% : framework/modules-registry/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/modules-registry/.install.pom
framework/modules-registry/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/modules-registry");

framework/modules-registry/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/modules-registry/.install.jar
framework/modules-registry/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/modules-registry/.install
framework/modules-registry/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/modules-registry/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/modules-registry/.install-javadoc.jar
framework/modules-registry/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/modules-registry/.install-doc
framework/modules-registry/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/modules-registry/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/modules-registry/.compile-dependencies framework/modules-registry/.test-dependencies
framework/modules-registry/.compile-dependencies :
framework/modules-registry/.test-dependencies :

.SECONDARY : framework/modules-registry/.release

clean : framework/modules-registry/.clean
.PHONY : framework/modules-registry/.clean
framework/modules-registry/.clean :
	rm("framework/modules-registry/target");
