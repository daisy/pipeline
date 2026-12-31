framework/xproc-api/VERSION := 8.1.3-SNAPSHOT
framework/xproc-api/RELEASED_VERSION := 8.1.2

$(TARGET_DIR)/state/framework/xproc-api/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/xproc-api/.test
framework/xproc-api/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.pom : framework/xproc-api/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT% : framework/xproc-api/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/xproc-api/.install.pom
framework/xproc-api/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/xproc-api");

framework/xproc-api/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/xproc-api/.install.jar
framework/xproc-api/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/xproc-api/.install
framework/xproc-api/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/xproc-api/.install-javadoc.jar
framework/xproc-api/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/xproc-api/.install-doc
framework/xproc-api/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/xproc-api/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/xproc-api/.compile-dependencies framework/xproc-api/.test-dependencies
framework/xproc-api/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar
framework/xproc-api/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3-% : framework/xproc-api/.release
	+//

.SECONDARY : framework/xproc-api/.release
framework/xproc-api/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("xproc-api");

framework/xproc-api/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9/framework-parent-1.15.9.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2/common-utils-6.7.2.jar

clean : framework/xproc-api/.clean
.PHONY : framework/xproc-api/.clean
framework/xproc-api/.clean :
	rm("framework/xproc-api/target");
