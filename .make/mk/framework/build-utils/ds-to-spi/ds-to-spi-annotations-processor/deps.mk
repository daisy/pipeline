framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/VERSION := 1.1.5-SNAPSHOT
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/RELEASED_VERSION := 1.1.4

$(TARGET_DIR)/state/framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.test
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5-SNAPSHOT/ds-to-spi-annotations-processor-1.1.5-SNAPSHOT.pom : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5-SNAPSHOT/ds-to-spi-annotations-processor-1.1.5-SNAPSHOT% : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.pom
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor");

framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.jar
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install-doc
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.compile-dependencies framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.test-dependencies
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.compile-dependencies :
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5/ds-to-spi-annotations-processor-1.1.5.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-annotations-processor/1.1.5/ds-to-spi-annotations-processor-1.1.5-% : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.release
	+//

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.release
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/ds-to-spi/ds-to-spi-annotations-processor");

framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.release :

clean : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.clean
.PHONY : framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.clean
framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/.clean :
	rm("framework/build-utils/ds-to-spi/ds-to-spi-annotations-processor/target");
