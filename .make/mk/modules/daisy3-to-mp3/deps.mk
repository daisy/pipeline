modules/daisy3-to-mp3/VERSION := 1.2.12-SNAPSHOT

$(TARGET_DIR)/state/modules/daisy3-to-mp3/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval
	+$(EVAL) mkdirs("$(dir $@)"); touch("$@");

# this rule overrides the implicit rule in main.mk
# note that because the modified-since-release_ files created by main.mk, are deleted,
# this rule gets executed at least once
$(TARGET_DIR)/state/modules/daisy3-to-mp3/modified-since-release_ : modules/daisy3-to-mp3/pom.xml \
	$(TARGET_DIR)/state/modules/parent/modified-since-release \
	$(TARGET_DIR)/state/modules/common-utils/modified-since-release \
	$(TARGET_DIR)/state/modules/daisy3-utils/modified-since-release \
	$(TARGET_DIR)/state/modules/audio-encoder-lame/modified-since-release
	mkdirs("$(dir $@)"); \
	try (OutputStream s = new FileOutputStream("$@")) { \
		ModificationType modified = isModifiedSinceLastRelease(new File("$<").getParentFile()); \
		if (modified == null) \
			for (String d : "$(filter %/modified-since-release,$^)".trim().split("\\s+")) \
				if ("major".equals(slurp(new File(d)).trim())) { \
					modified = ModificationType.PATCH; \
					break; } \
		new PrintStream(s).print("" + modified); }

.SECONDARY : modules/daisy3-to-mp3/.test
modules/daisy3-to-mp3/.test : | .maven-init .group-eval
	+$(EVAL) mvn.test("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12-SNAPSHOT/daisy3-to-mp3-1.2.12-SNAPSHOT.pom : modules/daisy3-to-mp3/.install.pom | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12-SNAPSHOT/daisy3-to-mp3-1.2.12-SNAPSHOT% : modules/daisy3-to-mp3/.install% | .group-eval
	+$(EVAL) if (new File("$@").exists()) touch("$@"); else exit(1);

.SECONDARY : modules/daisy3-to-mp3/.install.pom
modules/daisy3-to-mp3/.install.pom : | .maven-init .group-eval
	+$(EVAL) mvn.installPom("modules/daisy3-to-mp3");

modules/daisy3-to-mp3/.install.pom : %/.install.pom : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.install.jar
modules/daisy3-to-mp3/.install.jar : %/.install.jar : %/.install

.SECONDARY : modules/daisy3-to-mp3/.install
modules/daisy3-to-mp3/.install : | .maven-init .group-eval
	+$(EVAL) mvn.install("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.install : %/.install : %/pom.xml %/.compile-dependencies | %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.install-doc.jar
modules/daisy3-to-mp3/.install-doc.jar : %/.install-doc.jar : %/.install-doc

.SECONDARY : modules/daisy3-to-mp3/.install-xprocdoc.jar
modules/daisy3-to-mp3/.install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc

.SECONDARY : modules/daisy3-to-mp3/.install-doc
modules/daisy3-to-mp3/.install-doc : | .maven-init .group-eval
	+$(EVAL) mvn.installDoc("$(patsubst %/,%,$(dir $@))");

modules/daisy3-to-mp3/.install-doc : %/.install-doc : %/pom.xml | %/.compile-dependencies %/.test-dependencies

.SECONDARY : modules/daisy3-to-mp3/.compile-dependencies modules/daisy3-to-mp3/.test-dependencies
modules/daisy3-to-mp3/.compile-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.6-SNAPSHOT/modules-parent-1.15.6-SNAPSHOT.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/common-utils/3.5.0-SNAPSHOT/common-utils-3.5.0-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.1-SNAPSHOT/daisy3-utils-4.3.1-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-utils/6.3.0-SNAPSHOT/dtbook-utils-6.3.0-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.0-SNAPSHOT/css-utils-10.0.0-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathml-utils/1.2.0-SNAPSHOT/mathml-utils-1.2.0-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.0-SNAPSHOT/tts-common-9.2.0-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/nlp-common/3.1.1-SNAPSHOT/nlp-common-3.1.1-SNAPSHOT.jar
modules/daisy3-to-mp3/.test-dependencies : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.11-SNAPSHOT/audio-encoder-lame-3.0.11-SNAPSHOT.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/common-utils/3.5.0-SNAPSHOT/common-utils-3.5.0-SNAPSHOT.jar

$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12/daisy3-to-mp3-1.2.12.% \
$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-to-mp3/1.2.12/daisy3-to-mp3-1.2.12-% : modules/daisy3-to-mp3/.release
	+//

.SECONDARY : modules/daisy3-to-mp3/.release
modules/daisy3-to-mp3/.release : modules/.release
	+$(EVAL) mvn.releaseModulesInDir("modules").apply("daisy3-to-mp3");

modules/daisy3-to-mp3/.release : \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/modules-parent/1.15.6/modules-parent-1.15.6.pom \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/common-utils/3.5.0/common-utils-3.5.0.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/daisy3-utils/4.3.1/daisy3-utils-4.3.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/dtbook-utils/6.3.0/dtbook-utils-6.3.0.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/css-utils/10.0.0/css-utils-10.0.0.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/mathml-utils/1.2.0/mathml-utils-1.2.0.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/tts-common/9.2.0/tts-common-9.2.0.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/nlp-common/3.1.1/nlp-common-3.1.1.jar \
	$(MVN_LOCAL_REPOSITORY)/org/daisy/pipeline/modules/audio-encoder-lame/3.0.11/audio-encoder-lame-3.0.11.jar

clean : modules/daisy3-to-mp3/.clean
.PHONY : modules/daisy3-to-mp3/.clean
modules/daisy3-to-mp3/.clean :
	rm("modules/daisy3-to-mp3/target");
