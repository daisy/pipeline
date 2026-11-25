modules/liblouis-utils/VERSION := 6.6.0

$(TARGET_DIR)/state/modules/liblouis-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/liblouis-utils/.test
modules/liblouis-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/liblouis-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/liblouis-utils/6.6.0/liblouis-utils-6.6.0.pom : modules/liblouis-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/braille/liblouis-utils/6.6.0/liblouis-utils-6.6.0% : modules/liblouis-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/liblouis-utils/.install.pom
modules/liblouis-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/liblouis-utils");

modules/liblouis-utils/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/liblouis-utils/.install.jar
modules/liblouis-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/liblouis-utils/.install
modules/liblouis-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/liblouis-utils/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/liblouis-utils/.install-doc.jar
modules/liblouis-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/liblouis-utils/.install-xprocdoc.jar
modules/liblouis-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/liblouis-utils/.install-javadoc.jar
modules/liblouis-utils/.install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc

.SECONDARY : modules/liblouis-utils/.install-doc
modules/liblouis-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/liblouis-utils/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/liblouis-utils/.compile-dependencies modules/liblouis-utils/.test-dependencies
modules/liblouis-utils/.compile-dependencies :
modules/liblouis-utils/.test-dependencies :

.SECONDARY : modules/liblouis-utils/.release

clean : modules/liblouis-utils/.clean
.PHONY : modules/liblouis-utils/.clean
modules/liblouis-utils/.clean :
	rm("modules/liblouis-utils/target");
