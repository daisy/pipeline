framework/calabash-adapter/VERSION := 7.1.3-SNAPSHOT
framework/calabash-adapter/RELEASED_VERSION := 7.1.2

$(TARGET_DIR)/state/framework/calabash-adapter/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/calabash-adapter/.test
framework/calabash-adapter/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/calabash-adapter/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3-SNAPSHOT/calabash-adapter-7.1.3-SNAPSHOT.pom : framework/calabash-adapter/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3-SNAPSHOT/calabash-adapter-7.1.3-SNAPSHOT% : framework/calabash-adapter/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/calabash-adapter/.install.pom
framework/calabash-adapter/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/calabash-adapter");

framework/calabash-adapter/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/calabash-adapter/.install.jar
framework/calabash-adapter/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/calabash-adapter/.install
framework/calabash-adapter/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/calabash-adapter/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/calabash-adapter/.install-javadoc.jar
framework/calabash-adapter/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : framework/calabash-adapter/.install-doc
framework/calabash-adapter/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/calabash-adapter/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/calabash-adapter/.compile-dependencies framework/calabash-adapter/.test-dependencies
framework/calabash-adapter/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
framework/calabash-adapter/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3/calabash-adapter-7.1.3.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/calabash-adapter/7.1.3/calabash-adapter-7.1.3-% : framework/calabash-adapter/.release
	+//

.SECONDARY : framework/calabash-adapter/.release
framework/calabash-adapter/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("calabash-adapter");

framework/calabash-adapter/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9/framework-parent-1.15.9.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : framework/calabash-adapter/.clean
.PHONY : framework/calabash-adapter/.clean
framework/calabash-adapter/.clean :
	rm("framework/calabash-adapter/target");
