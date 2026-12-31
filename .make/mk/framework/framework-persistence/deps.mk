framework/framework-persistence/VERSION := 2.1.15-SNAPSHOT
framework/framework-persistence/RELEASED_VERSION := 2.1.14

$(TARGET_DIR)/state/framework/framework-persistence/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : framework/framework-persistence/.test
framework/framework-persistence/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.15-SNAPSHOT/framework-persistence-2.1.15-SNAPSHOT.pom : framework/framework-persistence/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.15-SNAPSHOT/framework-persistence-2.1.15-SNAPSHOT% : framework/framework-persistence/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/framework-persistence/.install.pom
framework/framework-persistence/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/framework-persistence");

framework/framework-persistence/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/framework-persistence/.install.jar
framework/framework-persistence/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/framework-persistence/.install
framework/framework-persistence/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/framework-persistence/.install-doc
framework/framework-persistence/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/framework-persistence/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/framework-persistence/.compile-dependencies framework/framework-persistence/.test-dependencies
framework/framework-persistence/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2-SNAPSHOT/framework-core-12.1.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2-SNAPSHOT/common-utils-6.7.2-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3-SNAPSHOT/xproc-api-8.1.3-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
framework/framework-persistence/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.15/framework-persistence-2.1.15.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-persistence/2.1.15/framework-persistence-2.1.15-% : framework/framework-persistence/.release
	+//

.SECONDARY : framework/framework-persistence/.release
framework/framework-persistence/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("framework-persistence");

framework/framework-persistence/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9/framework-parent-1.15.9.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-core/12.1.2/framework-core-12.1.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/common-utils/6.7.2/common-utils-6.7.2.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/xproc-api/8.1.3/xproc-api-8.1.3.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : framework/framework-persistence/.clean
.PHONY : framework/framework-persistence/.clean
framework/framework-persistence/.clean :
	rm("framework/framework-persistence/target");
