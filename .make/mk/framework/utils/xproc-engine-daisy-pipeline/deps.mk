framework/utils/xproc-engine-daisy-pipeline/VERSION := 1.14.8

$(TARGET_DIR)/state/framework/utils/xproc-engine-daisy-pipeline/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.test
framework/utils/xproc-engine-daisy-pipeline/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/utils/xproc-engine-daisy-pipeline/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.8/xproc-engine-daisy-pipeline-1.14.8.pom : framework/utils/xproc-engine-daisy-pipeline/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.8/xproc-engine-daisy-pipeline-1.14.8% : framework/utils/xproc-engine-daisy-pipeline/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.install.pom
framework/utils/xproc-engine-daisy-pipeline/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/utils/xproc-engine-daisy-pipeline");

framework/utils/xproc-engine-daisy-pipeline/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.install.jar
framework/utils/xproc-engine-daisy-pipeline/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.install
framework/utils/xproc-engine-daisy-pipeline/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/utils/xproc-engine-daisy-pipeline/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.install-doc
framework/utils/xproc-engine-daisy-pipeline/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/utils/xproc-engine-daisy-pipeline/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.compile-dependencies framework/utils/xproc-engine-daisy-pipeline/.test-dependencies
framework/utils/xproc-engine-daisy-pipeline/.compile-dependencies :
framework/utils/xproc-engine-daisy-pipeline/.test-dependencies :

.SECONDARY : framework/utils/xproc-engine-daisy-pipeline/.release

clean : framework/utils/xproc-engine-daisy-pipeline/.clean
.PHONY : framework/utils/xproc-engine-daisy-pipeline/.clean
framework/utils/xproc-engine-daisy-pipeline/.clean :
	rm("framework/utils/xproc-engine-daisy-pipeline/target");
