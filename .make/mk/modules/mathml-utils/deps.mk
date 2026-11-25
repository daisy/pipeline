modules/mathml-utils/VERSION := 1.2.0

$(TARGET_DIR)/state/modules/mathml-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/mathml-utils/.test
modules/mathml-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/mathml-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathml-utils/1.2.0/mathml-utils-1.2.0.pom : modules/mathml-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathml-utils/1.2.0/mathml-utils-1.2.0% : modules/mathml-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/mathml-utils/.install.pom
modules/mathml-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/mathml-utils");

modules/mathml-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/mathml-utils/.install.jar
modules/mathml-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/mathml-utils/.install
modules/mathml-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/mathml-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/mathml-utils/.install-doc.jar
modules/mathml-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/mathml-utils/.install-xprocdoc.jar
modules/mathml-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/mathml-utils/.install-doc
modules/mathml-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/mathml-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/mathml-utils/.compile-dependencies modules/mathml-utils/.test-dependencies
modules/mathml-utils/.compile-dependencies :
modules/mathml-utils/.test-dependencies :

.SECONDARY : modules/mathml-utils/.release

clean : modules/mathml-utils/.clean
.PHONY : modules/mathml-utils/.clean
modules/mathml-utils/.clean :
	rm("modules/mathml-utils/target");
