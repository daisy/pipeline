framework/build-utils/modules-test-helper/VERSION := 3.0.1-SNAPSHOT
framework/build-utils/modules-test-helper/RELEASED_VERSION := 3.0.0

$(TARGET_DIR)/state/framework/build-utils/modules-test-helper/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/modules-test-helper/.test
framework/build-utils/modules-test-helper/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-test-helper/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1-SNAPSHOT/modules-test-helper-3.0.1-SNAPSHOT.pom : framework/build-utils/modules-test-helper/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1-SNAPSHOT/modules-test-helper-3.0.1-SNAPSHOT% : framework/build-utils/modules-test-helper/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/modules-test-helper/.install.pom
framework/build-utils/modules-test-helper/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/modules-test-helper");

framework/build-utils/modules-test-helper/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/modules-test-helper/.install.jar
framework/build-utils/modules-test-helper/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/modules-test-helper/.install
framework/build-utils/modules-test-helper/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-test-helper/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/modules-test-helper/.install-doc
framework/build-utils/modules-test-helper/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-test-helper/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/modules-test-helper/.compile-dependencies framework/build-utils/modules-test-helper/.test-dependencies
framework/build-utils/modules-test-helper/.compile-dependencies :
framework/build-utils/modules-test-helper/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1/modules-test-helper-3.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-test-helper/3.0.1/modules-test-helper-3.0.1-% : framework/build-utils/modules-test-helper/.release
	+//

.SECONDARY : framework/build-utils/modules-test-helper/.release
framework/build-utils/modules-test-helper/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/modules-test-helper");

framework/build-utils/modules-test-helper/.release :

clean : framework/build-utils/modules-test-helper/.clean
.PHONY : framework/build-utils/modules-test-helper/.clean
framework/build-utils/modules-test-helper/.clean :
	rm("framework/build-utils/modules-test-helper/target");
