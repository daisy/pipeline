modules/dotify-utils/VERSION := 6.7.0

$(TARGET_DIR)/state/modules/dotify-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/dotify-utils/.test
modules/dotify-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.0/dotify-utils-6.7.0.pom : modules/dotify-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/dotify-utils/6.7.0/dotify-utils-6.7.0% : modules/dotify-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/dotify-utils/.install.pom
modules/dotify-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/dotify-utils");

modules/dotify-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dotify-utils/.install.jar
modules/dotify-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/dotify-utils/.install
modules/dotify-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dotify-utils/.install-doc.jar
modules/dotify-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-xprocdoc.jar
modules/dotify-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-javadoc.jar
modules/dotify-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/dotify-utils/.install-doc
modules/dotify-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/dotify-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/dotify-utils/.compile-dependencies modules/dotify-utils/.test-dependencies
modules/dotify-utils/.compile-dependencies :
modules/dotify-utils/.test-dependencies :

.SECONDARY : modules/dotify-utils/.release

clean : modules/dotify-utils/.clean
.PHONY : modules/dotify-utils/.clean
modules/dotify-utils/.clean :
	rm("modules/dotify-utils/target");
