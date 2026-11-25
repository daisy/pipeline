modules/dtbook-utils/VERSION := 6.3.0

$(TARGET_DIR)/state/modules/dtbook-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/dtbook-utils/.test
modules/dtbook-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/dtbook-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-utils/6.3.0/dtbook-utils-6.3.0.pom : modules/dtbook-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-utils/6.3.0/dtbook-utils-6.3.0% : modules/dtbook-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/dtbook-utils/.install.pom
modules/dtbook-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/dtbook-utils");

modules/dtbook-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-utils/.install.jar
modules/dtbook-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/dtbook-utils/.install
modules/dtbook-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/dtbook-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-utils/.install-doc.jar
modules/dtbook-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/dtbook-utils/.install-xprocdoc.jar
modules/dtbook-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/dtbook-utils/.install-doc
modules/dtbook-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/dtbook-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dtbook-utils/.compile-dependencies modules/dtbook-utils/.test-dependencies
modules/dtbook-utils/.compile-dependencies :
modules/dtbook-utils/.test-dependencies :

.SECONDARY : modules/dtbook-utils/.release

clean : modules/dtbook-utils/.clean
.PHONY : modules/dtbook-utils/.clean
modules/dtbook-utils/.clean :
	rm("modules/dtbook-utils/target");
