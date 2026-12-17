libs/braille-css/VERSION := 2.0.1-SNAPSHOT
libs/braille-css/RELEASED_VERSION := 2.0.0

$(TARGET_DIR)/state/libs/braille-css/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

.SECONDARY : libs/braille-css/.test
libs/braille-css/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

libs/braille-css/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT.pom : libs/braille-css/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1-SNAPSHOT/braille-css-2.0.1-SNAPSHOT% : libs/braille-css/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : libs/braille-css/.install.pom
libs/braille-css/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("libs/braille-css");

libs/braille-css/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : libs/braille-css/.install.jar
libs/braille-css/.install.jar : %/.install.jar : %/.install

.SECONDARY : libs/braille-css/.install
libs/braille-css/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

libs/braille-css/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : libs/braille-css/.install-doc
libs/braille-css/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

libs/braille-css/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : libs/braille-css/.compile-dependencies libs/braille-css/.test-dependencies
libs/braille-css/.compile-dependencies :
libs/braille-css/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/braille/braille-css/2.0.1/braille-css-2.0.1-% : libs/braille-css/.release
	+//

.SECONDARY : libs/braille-css/.release
libs/braille-css/.release : | .maven-init .group-eval
	+$(EVAL) mvn.releaseDir("$(patsubst %/,%,$(dir $@))");

libs/braille-css/.release :

clean : libs/braille-css/.clean
.PHONY : libs/braille-css/.clean
libs/braille-css/.clean :
	rm("libs/braille-css/target");
