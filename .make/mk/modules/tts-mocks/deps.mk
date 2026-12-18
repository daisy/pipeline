modules/tts-mocks/VERSION := 1.0.7-SNAPSHOT

$(TARGET_DIR)/state/modules/tts-mocks/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

# this rule overrides the implicit rule in main.mk
# note that because the modified-since-release_ files created by main.mk, are deleted,
# this rule gets executed at least once
$(TARGET_DIR)/state/modules/tts-mocks/modified-since-release_ : modules/tts-mocks/pom.xml \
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

.SECONDARY : modules/tts-mocks/.test
modules/tts-mocks/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.7-SNAPSHOT/tts-mocks-1.0.7-SNAPSHOT.pom : modules/tts-mocks/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.7-SNAPSHOT/tts-mocks-1.0.7-SNAPSHOT% : modules/tts-mocks/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/tts-mocks/.install.pom
modules/tts-mocks/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/tts-mocks");

modules/tts-mocks/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-mocks/.install.jar
modules/tts-mocks/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/tts-mocks/.install
modules/tts-mocks/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/tts-mocks/.install-doc.jar
modules/tts-mocks/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/tts-mocks/.install-xprocdoc.jar
modules/tts-mocks/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/tts-mocks/.install-doc
modules/tts-mocks/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/tts-mocks/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/tts-mocks/.compile-dependencies modules/tts-mocks/.test-dependencies
modules/tts-mocks/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7-SNAPSHOT/modules-parent-1.15.7-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
modules/tts-mocks/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.7/tts-mocks-1.0.7.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-mocks/1.0.7/tts-mocks-1.0.7-% : modules/tts-mocks/.release
	+//

.SECONDARY : modules/tts-mocks/.release
modules/tts-mocks/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("tts-mocks");

modules/tts-mocks/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.7/modules-parent-1.15.7.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : modules/tts-mocks/.clean
.PHONY : modules/tts-mocks/.clean
modules/tts-mocks/.clean :
	rm("modules/tts-mocks/target");
