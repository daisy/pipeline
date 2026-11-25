modules/epub3-to-pef/VERSION := 10.1.0

$(TARGET_DIR)/state/modules/epub3-to-pef/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/epub3-to-pef/.test
modules/epub3-to-pef/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/epub3-to-pef/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/epub3-to-pef/10.1.0/epub3-to-pef-10.1.0.pom : modules/epub3-to-pef/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/epub3-to-pef/10.1.0/epub3-to-pef-10.1.0% : modules/epub3-to-pef/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/epub3-to-pef/.install.pom
modules/epub3-to-pef/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/epub3-to-pef");

modules/epub3-to-pef/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub3-to-pef/.install.jar
modules/epub3-to-pef/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/epub3-to-pef/.install
modules/epub3-to-pef/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/epub3-to-pef/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub3-to-pef/.install-doc.jar
modules/epub3-to-pef/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/epub3-to-pef/.install-xprocdoc.jar
modules/epub3-to-pef/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/epub3-to-pef/.install-doc
modules/epub3-to-pef/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/epub3-to-pef/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/epub3-to-pef/.compile-dependencies modules/epub3-to-pef/.test-dependencies
modules/epub3-to-pef/.compile-dependencies :
modules/epub3-to-pef/.test-dependencies :

.SECONDARY : modules/epub3-to-pef/.release

clean : modules/epub3-to-pef/.clean
.PHONY : modules/epub3-to-pef/.clean
modules/epub3-to-pef/.clean :
	rm("modules/epub3-to-pef/target");
