framework/common-utils/VERSION := 6.7.1

$(TARGET_DIR)/state/framework/common-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/common-utils/.test
framework/common-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/common-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.1/common-utils-6.7.1.pom : framework/common-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.1/common-utils-6.7.1% : framework/common-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/common-utils/.install.pom
framework/common-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/common-utils");

framework/common-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/common-utils/.install.jar
framework/common-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/common-utils/.install
framework/common-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/common-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/common-utils/.install-javadoc.jar
framework/common-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/common-utils/.install-doc
framework/common-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/common-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/common-utils/.compile-dependencies framework/common-utils/.test-dependencies
framework/common-utils/.compile-dependencies :
framework/common-utils/.test-dependencies :

.SECONDARY : framework/common-utils/.release

clean : framework/common-utils/.clean
.PHONY : framework/common-utils/.clean
framework/common-utils/.clean :
	rm("framework/common-utils/target");
