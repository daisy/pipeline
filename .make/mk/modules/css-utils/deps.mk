modules/css-utils/VERSION := 10.0.0

$(TARGET_DIR)/state/modules/css-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/css-utils/.test
modules/css-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.0/css-utils-10.0.0.pom : modules/css-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.0/css-utils-10.0.0% : modules/css-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/css-utils/.install.pom
modules/css-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/css-utils");

modules/css-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/css-utils/.install.jar
modules/css-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/css-utils/.install
modules/css-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/css-utils/.install-doc.jar
modules/css-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-xprocdoc.jar
modules/css-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-javadoc.jar
modules/css-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/css-utils/.install-doc
modules/css-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/css-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/css-utils/.compile-dependencies modules/css-utils/.test-dependencies
modules/css-utils/.compile-dependencies :
modules/css-utils/.test-dependencies :

.SECONDARY : modules/css-utils/.release

clean : modules/css-utils/.clean
.PHONY : modules/css-utils/.clean
modules/css-utils/.clean :
	rm("modules/css-utils/target");
