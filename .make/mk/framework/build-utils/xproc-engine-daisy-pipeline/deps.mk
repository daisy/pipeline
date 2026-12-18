framework/build-utils/xproc-engine-daisy-pipeline/VERSION := 1.14.9-SNAPSHOT

$(TARGET_DIR)/state/framework/build-utils/xproc-engine-daisy-pipeline/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

# this rule overrides the implicit rule in main.mk
# note that because the modified-since-release_ files created by main.mk, are deleted,
# this rule gets executed at least once
$(TARGET_DIR)/state/framework/build-utils/xproc-engine-daisy-pipeline/modified-since-release_ : framework/build-utils/xproc-engine-daisy-pipeline/pom.xml \
	$(TARGET_DIR)/state/framework/parent/modified-since-release \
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

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.test
framework/build-utils/xproc-engine-daisy-pipeline/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.9-SNAPSHOT/xproc-engine-daisy-pipeline-1.14.9-SNAPSHOT.pom : framework/build-utils/xproc-engine-daisy-pipeline/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.9-SNAPSHOT/xproc-engine-daisy-pipeline-1.14.9-SNAPSHOT% : framework/build-utils/xproc-engine-daisy-pipeline/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.install.pom
framework/build-utils/xproc-engine-daisy-pipeline/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("framework/build-utils/xproc-engine-daisy-pipeline");

framework/build-utils/xproc-engine-daisy-pipeline/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.install.jar
framework/build-utils/xproc-engine-daisy-pipeline/.install.jar : %/.install.jar : %/.install

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.install
framework/build-utils/xproc-engine-daisy-pipeline/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.install-doc
framework/build-utils/xproc-engine-daisy-pipeline/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

framework/build-utils/xproc-engine-daisy-pipeline/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.compile-dependencies framework/build-utils/xproc-engine-daisy-pipeline/.test-dependencies
framework/build-utils/xproc-engine-daisy-pipeline/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9-SNAPSHOT/framework-parent-1.15.9-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6-SNAPSHOT/ds-to-spi-maven-plugin-1.1.6-SNAPSHOT.jar
framework/build-utils/xproc-engine-daisy-pipeline/.test-dependencies :

$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.9/xproc-engine-daisy-pipeline-1.14.9.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/maven/xproc-engine-daisy-pipeline/1.14.9/xproc-engine-daisy-pipeline-1.14.9-% : framework/build-utils/xproc-engine-daisy-pipeline/.release
	+//

.SECONDARY : framework/build-utils/xproc-engine-daisy-pipeline/.release
framework/build-utils/xproc-engine-daisy-pipeline/.release : framework/.release
	+$(EVAL) mvn.releaseModulesInDir("framework").apply("build-utils/xproc-engine-daisy-pipeline");

framework/build-utils/xproc-engine-daisy-pipeline/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/framework-parent/1.15.9/framework-parent-1.15.9.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/build/ds-to-spi-maven-plugin/1.1.6/ds-to-spi-maven-plugin-1.1.6.jar

clean : framework/build-utils/xproc-engine-daisy-pipeline/.clean
.PHONY : framework/build-utils/xproc-engine-daisy-pipeline/.clean
framework/build-utils/xproc-engine-daisy-pipeline/.clean :
	rm("framework/build-utils/xproc-engine-daisy-pipeline/target");
