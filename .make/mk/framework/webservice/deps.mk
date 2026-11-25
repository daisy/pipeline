framework/webservice/VERSION := 4.0.2

$(TARGET_DIR)/state/framework/webservice/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/webservice/.test
framework/webservice/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/webservice/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.2/webservice-4.0.2.pom : framework/webservice/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/webservice/4.0.2/webservice-4.0.2% : framework/webservice/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/webservice/.install.pom
framework/webservice/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/webservice");

framework/webservice/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/webservice/.install.jar
framework/webservice/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/webservice/.install
framework/webservice/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/webservice/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/webservice/.install-doc
framework/webservice/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/webservice/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/webservice/.compile-dependencies framework/webservice/.test-dependencies
framework/webservice/.compile-dependencies :
framework/webservice/.test-dependencies :

.SECONDARY : framework/webservice/.release

clean : framework/webservice/.clean
.PHONY : framework/webservice/.clean
framework/webservice/.clean :
	rm("framework/webservice/target");
