modules/zedai-to-epub3/VERSION := 2.8.1

$(TARGET_DIR)/state/modules/zedai-to-epub3/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : modules/zedai-to-epub3/.test
modules/zedai-to-epub3/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-epub3/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-to-epub3/2.8.1/zedai-to-epub3-2.8.1.pom : modules/zedai-to-epub3/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/zedai-to-epub3/2.8.1/zedai-to-epub3-2.8.1% : modules/zedai-to-epub3/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/zedai-to-epub3/.install.pom
modules/zedai-to-epub3/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/zedai-to-epub3");

modules/zedai-to-epub3/.install.pom : %/.install.pom : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-epub3/.install.jar
modules/zedai-to-epub3/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/zedai-to-epub3/.install
modules/zedai-to-epub3/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-epub3/.install : %/.install : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-epub3/.install-doc.jar
modules/zedai-to-epub3/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/zedai-to-epub3/.install-xprocdoc.jar
modules/zedai-to-epub3/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/zedai-to-epub3/.install-doc
modules/zedai-to-epub3/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/zedai-to-epub3/.install-doc : %/.install-doc : | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/zedai-to-epub3/.compile-dependencies modules/zedai-to-epub3/.test-dependencies
modules/zedai-to-epub3/.compile-dependencies :
modules/zedai-to-epub3/.test-dependencies :

.SECONDARY : modules/zedai-to-epub3/.release

clean : modules/zedai-to-epub3/.clean
.PHONY : modules/zedai-to-epub3/.clean
modules/zedai-to-epub3/.clean :
	rm("modules/zedai-to-epub3/target");
