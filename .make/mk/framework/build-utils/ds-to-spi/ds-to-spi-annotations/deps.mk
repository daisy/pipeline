framework/build-utils/ds-to-spi/ds-to-spi-annotations/VERSION := 1.0.1-SNAPSHOT
framework/build-utils/ds-to-spi/ds-to-spi-annotations/RELEASED_VERSION := 1.0.0

$(TARGET_DIR)/state/framework/build-utils/ds-to-spi/ds-to-spi-annotations/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.test
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1-SNAPSHOT/ds-to-spi-annotations-1.0.1-SNAPSHOT.pom : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1-SNAPSHOT/ds-to-spi-annotations-1.0.1-SNAPSHOT% : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.pom
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/ds-to-spi/ds-to-spi-annotations");

framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.jar
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install-doc
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.compile-dependencies framework/build-utils/ds-to-spi/ds-to-spi-annotations/.test-dependencies
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.compile-dependencies :
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1/ds-to-spi-annotations-1.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-annotations/1.0.1/ds-to-spi-annotations-1.0.1-% : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.release
	+//

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.release
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/ds-to-spi/ds-to-spi-annotations");

framework/build-utils/ds-to-spi/ds-to-spi-annotations/.release :

clean : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.clean
.PHONY : framework/build-utils/ds-to-spi/ds-to-spi-annotations/.clean
framework/build-utils/ds-to-spi/ds-to-spi-annotations/.clean :
	rm("framework/build-utils/ds-to-spi/ds-to-spi-annotations/target");
