modules/epub-utils/VERSION := 2.6.0

$(TARGET_DIR)/state/modules/epub-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/epub-utils/.test
modules/epub-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/epub-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub-utils/2.6.0/epub-utils-2.6.0.pom : modules/epub-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/epub-utils/2.6.0/epub-utils-2.6.0% : modules/epub-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/epub-utils/.install.pom
modules/epub-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/epub-utils");

modules/epub-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub-utils/.install.jar
modules/epub-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/epub-utils/.install
modules/epub-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/epub-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub-utils/.install-doc.jar
modules/epub-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/epub-utils/.install-xprocdoc.jar
modules/epub-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/epub-utils/.install-doc
modules/epub-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/epub-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub-utils/.compile-dependencies modules/epub-utils/.test-dependencies
modules/epub-utils/.compile-dependencies :
modules/epub-utils/.test-dependencies :

.SECONDARY : modules/epub-utils/.release

clean : modules/epub-utils/.clean
.PHONY : modules/epub-utils/.clean
modules/epub-utils/.clean :
	rm("modules/epub-utils/target");
