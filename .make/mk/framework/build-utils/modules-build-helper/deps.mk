framework/build-utils/modules-build-helper/VERSION := 3.0.3-SNAPSHOT
framework/build-utils/modules-build-helper/RELEASED_VERSION := 3.0.2

$(TARGET_DIR)/state/framework/build-utils/modules-build-helper/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/modules-build-helper/.test
framework/build-utils/modules-build-helper/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-build-helper/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-build-helper/3.0.3-SNAPSHOT/modules-build-helper-3.0.3-SNAPSHOT.pom : framework/build-utils/modules-build-helper/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-build-helper/3.0.3-SNAPSHOT/modules-build-helper-3.0.3-SNAPSHOT% : framework/build-utils/modules-build-helper/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/modules-build-helper/.install.pom
framework/build-utils/modules-build-helper/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/modules-build-helper");

framework/build-utils/modules-build-helper/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/modules-build-helper/.install.jar
framework/build-utils/modules-build-helper/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/modules-build-helper/.install
framework/build-utils/modules-build-helper/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-build-helper/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/modules-build-helper/.install-doc
framework/build-utils/modules-build-helper/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/modules-build-helper/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/modules-build-helper/.compile-dependencies framework/build-utils/modules-build-helper/.test-dependencies
framework/build-utils/modules-build-helper/.compile-dependencies :
framework/build-utils/modules-build-helper/.test-dependencies : $(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-build-helper/3.0.3/modules-build-helper-3.0.3.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/modules-build-helper/3.0.3/modules-build-helper-3.0.3-% : framework/build-utils/modules-build-helper/.release
	+//

.SECONDARY : framework/build-utils/modules-build-helper/.release
framework/build-utils/modules-build-helper/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/modules-build-helper");

framework/build-utils/modules-build-helper/.release : $(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : framework/build-utils/modules-build-helper/.clean
.PHONY : framework/build-utils/modules-build-helper/.clean
framework/build-utils/modules-build-helper/.clean :
	rm("framework/build-utils/modules-build-helper/target");
