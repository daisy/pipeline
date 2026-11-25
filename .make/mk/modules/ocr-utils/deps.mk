modules/ocr-utils/VERSION := 1.2.0

$(TARGET_DIR)/state/modules/ocr-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/ocr-utils/.test
modules/ocr-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.0/ocr-utils-1.2.0.pom : modules/ocr-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/ocr-utils/1.2.0/ocr-utils-1.2.0% : modules/ocr-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/ocr-utils/.install.pom
modules/ocr-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/ocr-utils");

modules/ocr-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/ocr-utils/.install.jar
modules/ocr-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/ocr-utils/.install
modules/ocr-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/ocr-utils/.install-doc.jar
modules/ocr-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-xprocdoc.jar
modules/ocr-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-javadoc.jar
modules/ocr-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/ocr-utils/.install-doc
modules/ocr-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/ocr-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/ocr-utils/.compile-dependencies modules/ocr-utils/.test-dependencies
modules/ocr-utils/.compile-dependencies :
modules/ocr-utils/.test-dependencies :

.SECONDARY : modules/ocr-utils/.release

clean : modules/ocr-utils/.clean
.PHONY : modules/ocr-utils/.clean
modules/ocr-utils/.clean :
	rm("modules/ocr-utils/target");
