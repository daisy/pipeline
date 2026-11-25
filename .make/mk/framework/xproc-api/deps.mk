framework/xproc-api/VERSION := 8.1.2

$(TARGET_DIR)/state/framework/xproc-api/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/xproc-api/.test
framework/xproc-api/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.2/xproc-api-8.1.2.pom : framework/xproc-api/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.2/xproc-api-8.1.2% : framework/xproc-api/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/xproc-api/.install.pom
framework/xproc-api/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/xproc-api");

framework/xproc-api/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/xproc-api/.install.jar
framework/xproc-api/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/xproc-api/.install
framework/xproc-api/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/xproc-api/.install-javadoc.jar
framework/xproc-api/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/xproc-api/.install-doc
framework/xproc-api/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/xproc-api/.compile-dependencies framework/xproc-api/.test-dependencies
framework/xproc-api/.compile-dependencies :
framework/xproc-api/.test-dependencies :

.SECONDARY : framework/xproc-api/.release

clean : framework/xproc-api/.clean
.PHONY : framework/xproc-api/.clean
framework/xproc-api/.clean :
	rm("framework/xproc-api/target");
