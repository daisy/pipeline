framework/framework-persistence/.test framework/framework-persistence/.install framework/framework-persistence/.install-doc $(TARGET_DIR)/mk/framework/framework-persistence/optimize.mk : \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/webservice/FileBasedClientStorage.java \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/webservice/FileBasedWebserviceStorage.java \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/job/RestoredJob.java \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/job/PersistentJob.java \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/job/FileBasedJobStorage.java
framework/framework-persistence/.test framework/framework-persistence/.install-doc : \
	framework/framework-persistence/src/test/resources/data/clients.conf \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence/impl/webservice/FileBasedClientStorageTest.java \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence/impl/job/FileBasedJobStorageTest.java
.make/mk/framework/framework-persistence/sources.mk : \
	framework/framework-persistence/src \
	framework/framework-persistence/src/test \
	framework/framework-persistence/src/test/resources \
	framework/framework-persistence/src/test/resources/data \
	framework/framework-persistence/src/test/java \
	framework/framework-persistence/src/test/java/org \
	framework/framework-persistence/src/test/java/org/daisy \
	framework/framework-persistence/src/test/java/org/daisy/pipeline \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence/impl \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence/impl/webservice \
	framework/framework-persistence/src/test/java/org/daisy/pipeline/persistence/impl/job \
	framework/framework-persistence/src/main \
	framework/framework-persistence/src/main/java \
	framework/framework-persistence/src/main/java/org \
	framework/framework-persistence/src/main/java/org/daisy \
	framework/framework-persistence/src/main/java/org/daisy/pipeline \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/webservice \
	framework/framework-persistence/src/main/java/org/daisy/pipeline/persistence/impl/job
