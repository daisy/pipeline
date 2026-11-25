framework/persistence-derby/VERSION := 2.0.13

$(TARGET_DIR)/state/framework/persistence-derby/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/persistence-derby/.test
framework/persistence-derby/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/persistence-derby/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/persistence-derby/2.0.13/persistence-derby-2.0.13.pom : framework/persistence-derby/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/persistence-derby/2.0.13/persistence-derby-2.0.13% : framework/persistence-derby/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/persistence-derby/.install.pom
framework/persistence-derby/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/persistence-derby");

framework/persistence-derby/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/persistence-derby/.install.jar
framework/persistence-derby/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/persistence-derby/.install
framework/persistence-derby/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/persistence-derby/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/persistence-derby/.install-doc
framework/persistence-derby/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/persistence-derby/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/persistence-derby/.compile-dependencies framework/persistence-derby/.test-dependencies
framework/persistence-derby/.compile-dependencies :
framework/persistence-derby/.test-dependencies :

.SECONDARY : framework/persistence-derby/.release

clean : framework/persistence-derby/.clean
.PHONY : framework/persistence-derby/.clean
framework/persistence-derby/.clean :
	rm("framework/persistence-derby/target");
