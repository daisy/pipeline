framework/build-utils/xproc-engine-daisy-pipeline-logging/VERSION := 1.0.1-SNAPSHOT
framework/build-utils/xproc-engine-daisy-pipeline-logging/RELEASED_VERSION := 1.0.0

$(TARGET_DIR)/state/framework/build-utils/xproc-engine-daisy-pipeline-logging/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.test
framework/build-utils/xproc-engine-daisy-pipeline-logging/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline-logging/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline-logging/1.0.1-SNAPSHOT/xproc-engine-daisy-pipeline-logging-1.0.1-SNAPSHOT.pom : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline-logging/1.0.1-SNAPSHOT/xproc-engine-daisy-pipeline-logging-1.0.1-SNAPSHOT% : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.pom
framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/xproc-engine-daisy-pipeline-logging");

framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.jar
framework/build-utils/xproc-engine-daisy-pipeline-logging/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install
framework/build-utils/xproc-engine-daisy-pipeline-logging/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline-logging/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.install-doc
framework/build-utils/xproc-engine-daisy-pipeline-logging/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline-logging/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.compile-dependencies framework/build-utils/xproc-engine-daisy-pipeline-logging/.test-dependencies
framework/build-utils/xproc-engine-daisy-pipeline-logging/.compile-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom
framework/build-utils/xproc-engine-daisy-pipeline-logging/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline-logging/1.0.1/xproc-engine-daisy-pipeline-logging-1.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline-logging/1.0.1/xproc-engine-daisy-pipeline-logging-1.0.1-% : framework/build-utils/xproc-engine-daisy-pipeline-logging/.release
	+//

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.release
framework/build-utils/xproc-engine-daisy-pipeline-logging/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/xproc-engine-daisy-pipeline-logging");

framework/build-utils/xproc-engine-daisy-pipeline-logging/.release : $(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9/framework-parent-1.15.9.pom

clean : framework/build-utils/xproc-engine-daisy-pipeline-logging/.clean
.PHONY : framework/build-utils/xproc-engine-daisy-pipeline-logging/.clean
framework/build-utils/xproc-engine-daisy-pipeline-logging/.clean :
	rm("framework/build-utils/xproc-engine-daisy-pipeline-logging/target");
