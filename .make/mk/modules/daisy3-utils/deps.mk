modules/daisy3-utils/VERSION := 4.3.2-SNAPSHOT

$(TARGET_DIR)/state/modules/daisy3-utils/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

# this rule overrides the implicit rule in main.mk
# note that because the modified-since-release_ files created by main.mk, are deleted,
# this rule gets executed at least once
$(TARGET_DIR)/state/modules/daisy3-utils/modified-since-release_ : modules/daisy3-utils/pom.xml \
	$(TARGET_DIR)/state/modules/parent/modified-since-release \
	$(TARGET_DIR)/state/framework/build-utils/ds-to-spi/ds-to-spi-maven-plugin/modified-since-release
	mkdirs("$(dir $@)"); \
	try (OutputStream s = new FileOutputStream("$@")) { \
		ModificationType modified = isModifiedSinceLastRelease(new File("$<").getParentFile()); \
		if (modified == null) \
			for (String d : "$(filter %/modified-since-release,$^)".trim().split("\\s+")) \
				if ("major".equals(slurp(new File(d)).trim())) { \
					modified = ModificationType.PATCH; \
					break; } \
		new PrintStream(s).print("" + modified); }

.SECONDARY : modules/daisy3-utils/.test
modules/daisy3-utils/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/daisy3-utils/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.2-SNAPSHOT/daisy3-utils-4.3.2-SNAPSHOT.pom : modules/daisy3-utils/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.2-SNAPSHOT/daisy3-utils-4.3.2-SNAPSHOT% : modules/daisy3-utils/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/daisy3-utils/.install.pom
modules/daisy3-utils/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/daisy3-utils");

modules/daisy3-utils/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-utils/.install.jar
modules/daisy3-utils/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/daisy3-utils/.install
modules/daisy3-utils/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/daisy3-utils/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-utils/.install-doc.jar
modules/daisy3-utils/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/daisy3-utils/.install-xprocdoc.jar
modules/daisy3-utils/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/daisy3-utils/.install-doc
modules/daisy3-utils/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/daisy3-utils/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/daisy3-utils/.compile-dependencies modules/daisy3-utils/.test-dependencies
modules/daisy3-utils/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7-SNAPSHOT/modules-parent-1.15.7-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/daisy3-utils/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.2/daisy3-utils-4.3.2.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.2/daisy3-utils-4.3.2-% : modules/daisy3-utils/.release
	+//

.SECONDARY : modules/daisy3-utils/.release
modules/daisy3-utils/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("daisy3-utils");

modules/daisy3-utils/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7/modules-parent-1.15.7.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/daisy3-utils/.clean
.PHONY : modules/daisy3-utils/.clean
modules/daisy3-utils/.clean :
	rm("modules/daisy3-utils/target");
