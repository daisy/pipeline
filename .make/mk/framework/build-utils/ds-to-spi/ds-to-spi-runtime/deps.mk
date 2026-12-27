framework/build-utils/ds-to-spi/ds-to-spi-runtime/VERSION := 1.2.2-SNAPSHOT
framework/build-utils/ds-to-spi/ds-to-spi-runtime/RELEASED_VERSION := 1.2.1

$(TARGET_DIR)/state/framework/build-utils/ds-to-spi/ds-to-spi-runtime/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.test
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-runtime/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2-SNAPSHOT/ds-to-spi-runtime-1.2.2-SNAPSHOT.pom : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2-SNAPSHOT/ds-to-spi-runtime-1.2.2-SNAPSHOT% : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.pom
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/ds-to-spi/ds-to-spi-runtime");

framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.jar
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install-javadoc.jar
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install-doc
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/ds-to-spi/ds-to-spi-runtime/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.compile-dependencies framework/build-utils/ds-to-spi/ds-to-spi-runtime/.test-dependencies
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.compile-dependencies :
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2/ds-to-spi-runtime-1.2.2.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/ds-to-spi-runtime/1.2.2/ds-to-spi-runtime-1.2.2-% : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.release
	+//

.SECONDARY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.release
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/ds-to-spi/ds-to-spi-runtime");

framework/build-utils/ds-to-spi/ds-to-spi-runtime/.release :

clean : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.clean
.PHONY : framework/build-utils/ds-to-spi/ds-to-spi-runtime/.clean
framework/build-utils/ds-to-spi/ds-to-spi-runtime/.clean :
	rm("framework/build-utils/ds-to-spi/ds-to-spi-runtime/target");
