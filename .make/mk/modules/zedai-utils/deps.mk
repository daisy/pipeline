modules/zedai-utils/VERSION := 1.3.4-SNAPSHOT
modules/zedai-utils/RELEASED_VERSION := 1.3.3

$(TARGET_DIR)/state/modules/zedai-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/zedai-utils/.test
modules/zedai-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/zedai-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-utils/1.3.4-SNAPSHOT/zedai-utils-1.3.4-SNAPSHOT.pom : modules/zedai-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-utils/1.3.4-SNAPSHOT/zedai-utils-1.3.4-SNAPSHOT% : modules/zedai-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/zedai-utils/.install.pom
modules/zedai-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/zedai-utils");

modules/zedai-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/zedai-utils/.install.jar
modules/zedai-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/zedai-utils/.install
modules/zedai-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/zedai-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/zedai-utils/.install-doc.jar
modules/zedai-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/zedai-utils/.install-xprocdoc.jar
modules/zedai-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/zedai-utils/.install-doc
modules/zedai-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/zedai-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-utils/.compile-dependencies modules/zedai-utils/.test-dependencies
modules/zedai-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8-SNAPSHOT/modules-parent-1.15.8-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/zedai-utils/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-utils/1.3.4/zedai-utils-1.3.4.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-utils/1.3.4/zedai-utils-1.3.4-% : modules/zedai-utils/.release
	+//

.SECONDARY : modules/zedai-utils/.release
modules/zedai-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("zedai-utils");

modules/zedai-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.8/modules-parent-1.15.8.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/zedai-utils/.clean
.PHONY : modules/zedai-utils/.clean
modules/zedai-utils/.clean :
	rm("modules/zedai-utils/target");
