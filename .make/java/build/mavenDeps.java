package build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import static lib.util.glob;
import static lib.util.mkdirs;
import static lib.util.rm;
import static lib.util.xpath;

public class mavenDeps {
	private mavenDeps() {}

	// Entry point
	static void generate(File effectivePom, File gradlePom, File outputBaseDir, String outputFileName) throws Exception {
		String rootDir = System.getenv("ROOT_DIR");
		boolean verbose = System.getenv("VERBOSE") != null;
		Map<String,String> sourceModules = new LinkedHashMap<>();
		core.traverseModules(new File("."), (module, isAggregator) -> {
			if (!isAggregator)
				try {
					mvn.Coords gav = core.getMavenCoords(module);
					sourceModules.put(gav.g + ":" + gav.a,
					                  module.toString().replace('\\', '/'));
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
		});
		for (String m : sourceModules.values())
			rm(new File(new File(outputBaseDir, m), outputFileName));
		try {
			Document epDoc = parseDomXml(effectivePom);
			Map<String,Project> byGA = new LinkedHashMap<>();
			Map<String,Project> byGAV = new HashMap<>();
			for (Node n = epDoc.getDocumentElement().getFirstChild(); n != null; n = n.getNextSibling())
				if (n.getNodeType() == Node.ELEMENT_NODE && "project".equals(n.getLocalName())) {
					Project p = Project.parse((Element)n);
					byGA.put(p.groupId + ":" + p.artifactId, p);
					byGAV.put(p.groupId + ":" + p.artifactId + ":" + p.version, p);
				}
			List<Project> gradleProjects = new ArrayList<>();
			Document gpDoc = parseDomXml(gradlePom);
			for (Node n = gpDoc.getDocumentElement().getFirstChild(); n != null; n = n.getNextSibling())
				if (n.getNodeType() == Node.ELEMENT_NODE && "project".equals(n.getLocalName())) {
					Project gp = new Project();
					gp.groupId = childText((Element)n, "groupId");
					gp.artifactId = childText((Element)n, "artifactId");
					gp.version = childText((Element)n, "version");
					gp.type = "jar";
					gradleProjects.add(gp);
				}
			Map<String,IRDProject> ird = buildInternalRuntimeDeps(byGA, gradleProjects);
			Set<String> releaseDirs = new LinkedHashSet<>();
			for (File f : glob("[!.]**/.gitrepo")) {
				File dir = f.getParentFile();
				if (new File(dir, "bom/pom.xml").exists())
					releaseDirs.add(dir.toString().replace('\\', '/'));
			}
			List<String[]> allMk = new ArrayList<>();
			generateModuleMk(".", null, releaseDirs, sourceModules, rootDir,
			                  byGA, byGAV, ird, verbose, allMk);
			for (String[] entry : allMk) {
				File f = new File(new File(outputBaseDir, entry[0]), outputFileName);
				mkdirs(f.getParentFile());
				try (PrintStream s = new PrintStream(new FileOutputStream(f))) {
					s.print(entry[1]);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			for (String m : sourceModules.values())
				rm(new File(new File(outputBaseDir, m), outputFileName));
		}
	}

	private static ArtifactDeps generateModuleMk(
		String module, String releaseDir,
		Set<String> releaseDirs, Map<String,String> sourceModules, String rootDir,
		Map<String,Project> projectsByGA, Map<String,Project> projectsByGAV,
		Map<String,IRDProject> internalRuntimeDeps, boolean verbose,
		List<String[]> out
	) throws Exception {
		File pomFile = new File(rootDir, module.equals(".") ? "pom.xml" : module + "/pom.xml");
		String dn = module.equals(".") ? "" : module + "/";
		String[] subs = xpath(pomFile, "string(/*/*[local-name()='modules'])").trim().split("\\s+");
		boolean isAgg = subs.length > 0 && !(subs.length == 1 && subs[0].isEmpty());
		mvn.Coords coords = core.getMavenCoords(pomFile);
		String groupId = coords.g;
		String artifactId = coords.a;
		String version = coords.v;
		String packaging = xpath(pomFile, "/*/*[local-name()='packaging']/text()");
		String type = (packaging.isEmpty() || "bundle".equals(packaging) || "maven-plugin".equals(packaging))
		              ? "jar" : packaging;
		boolean isRelDir = releaseDir == null && releaseDirs.contains(module);
		ArtifactDeps subAD = new ArtifactDeps();
		if (isAgg)
			for (String sub : subs) {
				if (sub.isEmpty()) continue;
				String subm = module.equals(".") ? sub : module + "/" + sub;
				ArtifactDeps sr = generateModuleMk(subm, isRelDir ? module : releaseDir,
					releaseDirs, sourceModules, rootDir, projectsByGA, projectsByGAV,
					internalRuntimeDeps, verbose, out);
				subAD.artifactItems.addAll(sr.artifactItems);
				subAD.dependencies.addAll(sr.dependencies);
			}
		ArtifactDeps ad = new ArtifactDeps();
		if (isAgg) {
			ad.artifactItems.addAll(subAD.artifactItems);
			for (Dep dep : subAD.dependencies) {
				boolean dup = false;
				for (Dep ai : subAD.artifactItems)
					if (ai.groupId.equals(dep.groupId) && ai.artifactId.equals(dep.artifactId)
					    && ai.version.equals(dep.version) && ai.type.equals(dep.type)) { dup = true; break; }
				if (!dup) ad.dependencies.add(dep);
			}
		} else {
			if (version.endsWith("-SNAPSHOT"))
				ad.artifactItems.add(new Dep(groupId, artifactId, version, type, null, null));
			Document rawDoc = parseDomXml(pomFile);
			Element rawRoot = rawDoc.getDocumentElement();
			Element rawDm = childEl(rawRoot, "dependencyManagement");
			if (rawDm != null) {
				Element rawDmDeps = childEl(rawDm, "dependencies");
				if (rawDmDeps != null)
					for (Element de : childEls(rawDmDeps, "dependency")) {
						String dv = childText(de, "version");
						if (dv.endsWith("-SNAPSHOT")) {
							Dep d = new Dep();
							d.groupId = childText(de, "groupId");
							d.artifactId = childText(de, "artifactId");
							d.version = dv;
							String dt = childText(de, "type");
							d.type = dt.isEmpty() ? "jar" : dt;
							String ds = childText(de, "scope");
							d.scope = "import".equals(ds) ? "import" : null;
							String dc = childText(de, "classifier");
							d.classifier = dc.isEmpty() ? null : dc;
							d.fromDependencyManagement = true;
							ad.dependencies.add(d);
						}
					}
			}
			String gav = groupId + ":" + artifactId + ":" + version;
			Project ep = projectsByGAV.get(gav);
			if (ep != null) {
				Map<String,List<ManagedDep>> mIRD = buildManagedIRD(ep, internalRuntimeDeps);
				if (verbose)
					System.err.println("Dependency tree of " + gav + ":");
				ad.dependencies.addAll(resolveSnapshotDeps(ep, mIRD, null, null, true, verbose, "  "));
			}
		}

		// generate makefile text
		StringBuilder mk = new StringBuilder();
		mk.append(dn).append("VERSION := ").append(version).append('\n');
		mk.append('\n');
		if (isAgg) {
			mk.append(".SECONDARY : ").append(dn).append(".install\n");
			mk.append(dn).append(".install :");
			for (Dep ai : ad.artifactItems) {
				mk.append(" \\\n\t");
				mk.append(mvn.locationInRepo(ai.groupId, ai.artifactId, ai.version, ai.type, ai.classifier));
			}
			mk.append('\n');
			mk.append('\n');
			mk.append("check : $(TARGET_DIR)/state/").append(dn).append("last-tested\n");
			mk.append(".PHONY : $(TARGET_DIR)/state/").append(dn).append("last-tested\n");
			mk.append("$(TARGET_DIR)/state/").append(dn).append("last-tested :");
			for (String sub : subs) {
				if (sub.isEmpty()) continue;
				mk.append(" \\\n\t$(TARGET_DIR)/state/").append(dn).append(sub).append("/last-tested");
			}
			mk.append('\n');
		} else {
			Set<String> compileDeps = new LinkedHashSet<>();
			if (version.endsWith("-SNAPSHOT")) {
				Project ep = projectsByGAV.get(groupId + ":" + artifactId + ":" + version);
				if (ep != null) {
					List<Dep> directDeps = resolveSnapshotDeps(ep, null, null, null, false, false, "  ");
					for (Dep d : directDeps) {
						String sm = sourceModules.get(d.groupId + ":" + d.artifactId);
						if (sm != null)
							compileDeps.add(sm);
					}
				}
				mk.append("# source module compile dependencies (non-transitive, not restricted to snapshot)\n");
				mk.append(dn).append("COMPILE_DEPS :=");
				if (!compileDeps.isEmpty())
					mk.append(" \\\n\t").append(String.join(" \\\n\t", compileDeps));
				mk.append("\n\n");
			}
			mk.append("$(TARGET_DIR)/state/").append(dn)
			  .append("last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval\n");
			mk.append("\t+$(EVAL) mkdirs(\"$(dir $@)\"); touch(\"$@\");\n");
			if (version.endsWith("-SNAPSHOT")) {
				Project ep = projectsByGAV.get(groupId + ":" + artifactId + ":" + version);
				if (ep != null) {
					if (!compileDeps.isEmpty()) {
						mk.append('\n');
						mk.append("# this rule overrides the implicit rule in main.mk\n");
						mk.append("# note that because the modified-since-release_ files created by main.mk, are deleted,\n");
						mk.append("# this rule gets executed at least once\n");
						mk.append("$(TARGET_DIR)/state/").append(dn).append("modified-since-release_ : \\\n\t")
						  .append(dn).append("pom.xml \\\n\t$(addprefix $(TARGET_DIR)/state/,$(addsuffix /modified-since-release,$(")
						  .append(dn).append("COMPILE_DEPS)))\n");
						mk.append("\tmkdirs(\"$(dir $@)\"); \\\n");
						mk.append("\ttry (OutputStream s = new FileOutputStream(\"$@\")) { \\\n");
						mk.append("\t\tModificationType modified = isModifiedSinceLastRelease(new File(\"$<\").getParentFile()); \\\n");
						mk.append("\t\tif (modified == null) \\\n");
						mk.append("\t\t\tfor (String d : \"$(filter %/modified-since-release,$^)\".trim().split(\"\\\\s+\")) \\\n");
						mk.append("\t\t\t\tif (\"major\".equals(slurp(new File(d)).trim())) { \\\n");
						mk.append("\t\t\t\t\tmodified = ModificationType.PATCH; \\\n");
						mk.append("\t\t\t\t\tbreak; } \\\n");
						mk.append("\t\tnew PrintStream(s).print(\"\" + modified); }\n");
					}
				}
			}
			mk.append('\n');
			mk.append(".SECONDARY : ").append(dn).append(".test\n");
			mk.append(dn).append(".test : | .maven-init .group-eval\n");
			mk.append("\t+$(EVAL) mvn.test(\"$(patsubst %/,%,$(dir $@))\");\n");
			mk.append('\n');
			mk.append(dn).append(".test : %/.test : %/pom.xml %/.compile-dependencies %/.test-dependencies\n");
			mk.append('\n');
			String rb = "$(MVN_LOCAL_REPOSITORY)/" + groupId.replace('.', '/')
			            + "/" + artifactId + "/" + version + "/" + artifactId + "-" + version;
			mk.append(rb).append(".pom : ").append(dn).append(".install.pom | .group-eval\n");
			mk.append("\t+$(EVAL) if (new File(\"$@\").exists()) touch(\"$@\"); else exit(1);\n");
			mk.append('\n');
			mk.append(rb).append("% : ").append(dn).append(".install% | .group-eval\n");
			mk.append("\t+$(EVAL) if (new File(\"$@\").exists()) touch(\"$@\"); else exit(1);\n");
			mk.append('\n');
			boolean isBom = module.endsWith("/bom") || module.equals("bom");
			mk.append(".SECONDARY : ").append(dn).append(".install.pom\n");
			mk.append(dn).append(".install.pom : | .maven-init .group-eval\n");
			mk.append("\t+$(EVAL) mvn.installPom(\"").append(isBom ? "$(MY_DIR)/pom/" + module : module).append("\");\n");
			mk.append('\n');
			mk.append(dn).append(".install.pom : %/.install.pom :");
			if (version.endsWith("-SNAPSHOT")) {
				mk.append(' ');
				if (isBom) mk.append("$(MY_DIR)/pom/");
				mk.append("%/pom.xml %/.compile-dependencies | %/.test-dependencies");
			} else {
				mk.append(" | %/.compile-dependencies %/.test-dependencies");
			}
			mk.append('\n');
			if ("jar".equals(type)) {
				mk.append('\n');
				mk.append(".SECONDARY : ").append(dn).append(".install.jar\n");
				mk.append(dn).append(".install.jar : %/.install.jar : %/.install\n");
				mk.append('\n');
				mk.append(".SECONDARY : ").append(dn).append(".install\n");
				mk.append(dn).append(".install : | .maven-init .group-eval\n");
				mk.append("\t+$(EVAL) mvn.install(\"$(patsubst %/,%,$(dir $@))\");\n");
				mk.append('\n');
				mk.append(dn).append(".install : %/.install :");
				if (version.endsWith("-SNAPSHOT"))
					mk.append(" %/pom.xml %/.compile-dependencies | %/.test-dependencies");
				else
					mk.append(" | %/.compile-dependencies %/.test-dependencies");
				mk.append('\n');
				Project ep = projectsByGAV.get(groupId + ":" + artifactId + ":" + version);
				if (ep != null) {
					if (ep.hasDocClassifier) {
						mk.append('\n');
						mk.append(".SECONDARY : ").append(dn).append(".install-doc.jar\n");
						mk.append(dn).append(".install-doc.jar : %/.install-doc.jar : %/.install-doc\n");
					}
					if (ep.hasXprocdocClassifier) {
						mk.append('\n');
						mk.append(".SECONDARY : ").append(dn).append(".install-xprocdoc.jar\n");
						mk.append(dn).append(".install-xprocdoc.jar : %/.install-xprocdoc.jar : %/.install-doc\n");
					}
					if (ep.hasJavadocClassifier) {
						mk.append('\n');
						mk.append(".SECONDARY : ").append(dn).append(".install-javadoc.jar\n");
						mk.append(dn).append(".install-javadoc.jar : %/.install-javadoc.jar : %/.install-doc\n");
					}
				}
			}
			mk.append('\n');
			mk.append(".SECONDARY : ").append(dn).append(".install-doc\n");
			mk.append(dn).append(".install-doc : | .maven-init .group-eval\n");
			mk.append("\t+$(EVAL) mvn.installDoc(\"$(patsubst %/,%,$(dir $@))\");\n");
			mk.append('\n');
			mk.append(dn).append(".install-doc : %/.install-doc :");
			if (version.endsWith("-SNAPSHOT")) mk.append(" %/pom.xml");
			mk.append(" | %/.compile-dependencies %/.test-dependencies\n");
			mk.append('\n');
			mk.append(".SECONDARY : ").append(dn).append(".compile-dependencies ")
			  .append(dn).append(".test-dependencies\n");
			mk.append(dn).append(".compile-dependencies :");
			if (version.endsWith("-SNAPSHOT")) {
				List<String> cds = new ArrayList<>();
				for (Dep d : ad.dependencies) {
					if (d.fromDependencyManagement) {
						if ("import".equals(d.scope))
							cds.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version, d.type, d.classifier));
					} else {
						String s = d.scope != null ? d.scope : "compile";
						if ("compile".equals(s) || "provided".equals(s))
							cds.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version, d.type, d.classifier));
					}
				}
				cds = new ArrayList<>(new LinkedHashSet<>(cds));
				if (!cds.isEmpty()) {
					mk.append(' ');
					if (cds.size() > 1) mk.append("\\\n\t");
					mk.append(String.join(" \\\n\t", cds));
				}
			}
			mk.append('\n');
			mk.append(dn).append(".test-dependencies :");
			if (version.endsWith("-SNAPSHOT")) {
				List<String> tds = new ArrayList<>();
				for (Dep d : ad.dependencies) {
					if (d.fromDependencyManagement) {
						if ("import".equals(d.scope))
							tds.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version, d.type, d.classifier));
					} else {
						String s = d.scope != null ? d.scope : "compile";
						if ("runtime".equals(s) || "test".equals(s))
							tds.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version, d.type, d.classifier));
					}
				}
				tds = new ArrayList<>(new LinkedHashSet<>(tds));
				if (!tds.isEmpty()) {
					mk.append(' ');
					if (tds.size() > 1) mk.append("\\\n\t");
					mk.append(String.join(" \\\n\t", tds));
				}
			}
			mk.append('\n');
			if (version.endsWith("-SNAPSHOT")) {
				mk.append('\n');
				String vns = version.replace("-SNAPSHOT", "");
				String rlb = "$(MVN_LOCAL_REPOSITORY)/" + groupId.replace('.', '/')
				             + "/" + artifactId + "/" + vns + "/" + artifactId + "-" + vns;
				mk.append(rlb).append(".% \\\n");
				mk.append(rlb).append("-% : ").append(dn).append(".release\n");
				mk.append("\t+//\n");
			}
		}
		if (isRelDir || !isAgg) {
			mk.append('\n');
			mk.append(".SECONDARY : ").append(dn).append(".release\n");
			if (version.endsWith("-SNAPSHOT")) {
				if (isAgg) {
					mk.append(dn).append(".release : | .maven-init .group-eval\n");
				} else if (releaseDir != null) {
					mk.append(dn).append(".release : ").append(releaseDir).append("/.release\n");
					mk.append("\t+$(EVAL) mvn.releaseModulesInDir(\"").append(releaseDir)
					  .append("\").apply(\"").append(module.substring(releaseDir.length() + 1)).append("\");\n");
				} else {
					mk.append(dn).append(".release : | .maven-init .group-eval\n");
					mk.append("\t+$(EVAL) mvn.releaseDir(\"$(patsubst %/,%,$(dir $@))\");\n");
				}
				mk.append('\n');
				mk.append(dn).append(".release :");
				List<Dep> rDeps;
				if (isRelDir || (!isAgg && releaseDir == null))
					rDeps = ad.dependencies;
				else {
					rDeps = new ArrayList<>();
					for (Dep d : ad.dependencies)
						if (!d.fromDependencyManagement || "import".equals(d.scope))
							rDeps.add(d);
				}
				List<String> rLocs = new ArrayList<>();
				for (Dep d : rDeps) {
					IRDProject ip = internalRuntimeDeps.get(d.groupId + ":" + d.artifactId);
					if (ip != null) {
						String dvns = d.version.replace("-SNAPSHOT", "");
						if (ip.version.equals(d.version) || ip.version.equals(dvns))
							rLocs.add(mvn.locationInRepo(d.groupId, d.artifactId, dvns, d.type, d.classifier));
						else
							rLocs.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version + "!!!", d.type, d.classifier));
					} else if (d.version.endsWith("-SNAPSHOT")) {
						rLocs.add(mvn.locationInRepo(d.groupId, d.artifactId, d.version + "!!!", d.type, d.classifier));
					}
				}
				rLocs = new ArrayList<>(new LinkedHashSet<>(rLocs));
				if (!rLocs.isEmpty()) {
					mk.append(' ');
					if (rLocs.size() > 1) mk.append("\\\n\t");
					mk.append(String.join(" \\\n\t", rLocs));
				}
				mk.append('\n');
			}
		}
		if (!isAgg) {
			mk.append('\n');
			mk.append("clean : ").append(dn).append(".clean\n");
			mk.append(".PHONY : ").append(dn).append(".clean\n");
			mk.append(dn).append(".clean :\n");
			mk.append("\trm(\"").append(dn).append("target\");\n");
		}
		out.add(new String[]{module, mk.toString()});
		return ad;
	}

	private static Map<String,IRDProject> buildInternalRuntimeDeps(Map<String,Project> projectsByGA, List<Project> gradleProjects) {
		Set<String> allGAs = new HashSet<>(projectsByGA.keySet());
		for (Project gp : gradleProjects)
			allGAs.add(gp.groupId + ":" + gp.artifactId);
		Map<String,IRDProject> result = new LinkedHashMap<>();
		for (Project p : projectsByGA.values()) {
			IRDProject ird = new IRDProject();
			ird.groupId = p.groupId;
			ird.artifactId = p.artifactId;
			ird.version = p.version;
			for (Dep d : p.dependencies) {
				String scope = d.scope == null ? "compile" : d.scope;
				if ("compile".equals(scope) || "runtime".equals(scope))
					if (allGAs.contains(d.groupId + ":" + d.artifactId))
						ird.deps.add(d);
			}
			result.put(p.groupId + ":" + p.artifactId, ird);
		}
		for (Project gp : gradleProjects) {
			String ga = gp.groupId + ":" + gp.artifactId;
			if (!result.containsKey(ga)) {
				IRDProject ird = new IRDProject();
				ird.groupId = gp.groupId;
				ird.artifactId = gp.artifactId;
				ird.version = gp.version;
				result.put(ga, ird);
			}
		}
		return result;
	}

	private static Map<String,List<ManagedDep>> buildManagedIRD(Project project, Map<String,IRDProject> ird) {
		Map<String,List<ManagedDep>> result = new LinkedHashMap<>();
		for (IRDProject ip : ird.values()) {
			List<ManagedDep> mds = new ArrayList<>();
			for (Dep d : ip.deps) {
				ManagedDep md = new ManagedDep();
				md.groupId = d.groupId;
				md.artifactId = d.artifactId;
				md.type = d.type;
				md.classifier = d.classifier;
				md.scope = d.scope;
				md.managedFrom = d.version;
				String managedV = null;
				for (Dep dm : project.dependencyManagement)
					if (dm.groupId.equals(d.groupId) && dm.artifactId.equals(d.artifactId)
					    && dm.type.equals(d.type) && Objects.equals(dm.classifier, d.classifier)) {
						managedV = dm.version;
						break;
					}
				md.version = managedV != null ? managedV : "DUMMY";
				for (Dep dd : project.dependencies)
					if (dd.groupId.equals(d.groupId) && dd.artifactId.equals(d.artifactId)
					    && dd.type.equals(d.type) && Objects.equals(dd.classifier, d.classifier)) {
						md.exclusions = dd.exclusions;
						break;
					}
				mds.add(md);
			}
			result.put(ip.groupId + ":" + ip.artifactId, mds);
		}
		return result;
	}

	private static List<Dep> resolveSnapshotDeps(
			Project project, Map<String,List<ManagedDep>> managedIRD,
			String inheritedScope, List<String[]> exclusions,
			boolean includeTransitive, boolean verbose, String indent) {
		if (inheritedScope != null
		    && !"compile".equals(inheritedScope) && !"provided".equals(inheritedScope)
		    && !"runtime".equals(inheritedScope) && !"test".equals(inheritedScope))
			return Collections.emptyList();
		List<Dep> result = new ArrayList<>();
		List<Object[]> entries = new ArrayList<>();
		if (project.parentGroupId != null)
			entries.add(new Object[]{"parent",
				new Dep(project.parentGroupId, project.parentArtifactId, project.parentVersion,
				        "pom", null, null)});
		for (Dep d : project.dependencies)
			entries.add(new Object[]{"dependency", d});
		for (Dep d : project.plugins)
			entries.add(new Object[]{"plugin", d});
		for (Dep d : project.pluginDeps)
			entries.add(new Object[]{"dependency", d});
		for (ArtifactItem ai : project.artifactItems)
			entries.add(new Object[]{"artifactItem", ai});
		for (Object[] entry : entries) {
			String kind = (String)entry[0];
			String g, a, v, t, sc, cl;
			String managedFrom = null;
			List<String[]> depExcl = null;
			if ("artifactItem".equals(kind)) {
				ArtifactItem ai = (ArtifactItem)entry[1];
				g = ai.groupId; a = ai.artifactId; v = ai.version;
				t = ai.type != null ? ai.type : "jar";
				cl = ai.classifier;
				sc = inheritedScope == null ? "compile" : inheritedScope;
			} else {
				Dep d = (Dep)entry[1];
				g = d.groupId; a = d.artifactId; v = d.version;
				cl = d.classifier;
				depExcl = d.exclusions;
				managedFrom = d.managedFrom;
				t = "parent".equals(kind) ? "pom" : (d.type != null ? d.type : "jar");
				String declScope = d.scope != null ? d.scope : "compile";
				if (inheritedScope == null)
					sc = declScope;
				else if ("compile".equals(declScope))
					sc = inheritedScope;
				else if ("runtime".equals(declScope))
					sc = "compile".equals(inheritedScope) ? "runtime" : inheritedScope;
				else
					sc = "";
			}
			if (sc.isEmpty()) continue;
			if ("dependency".equals(kind) && exclusions != null) {
				boolean excl = false;
				for (String[] e : exclusions)
					if (e[1].equals(a) && e[0].equals(g)) { excl = true; break; }
				if (excl) continue;
			}
			if ("artifactItem".equals(kind) && (v == null || v.isEmpty())) {
				ArtifactItem ai = (ArtifactItem)entry[1];
				boolean alreadyHandled = false;
				String resolvedV = null;
				for (Dep pd : project.dependencies) {
					if (pd.groupId.equals(g) && pd.artifactId.equals(a)) {
						String pdType = pd.type != null ? pd.type : "jar";
						String aiType = ai.type != null ? ai.type : "jar";
						if (pdType.equals(aiType) && Objects.equals(pd.classifier, cl)) {
							alreadyHandled = true; break;
						}
						if (resolvedV == null) resolvedV = pd.version;
					}
				}
				if (alreadyHandled) continue;
				if (resolvedV == null) {
					for (Dep dm : project.dependencyManagement) {
						if (dm.groupId.equals(g) && dm.artifactId.equals(a)) {
							if (Objects.equals(dm.classifier, cl)) { resolvedV = dm.version; break; }
							if (dm.classifier == null && resolvedV == null) resolvedV = dm.version;
						}
					}
				}
				if (resolvedV != null) v = resolvedV;
				else continue;
			}
			if ("plugin".equals(kind) && (v == null || v.isEmpty()))
				continue;
			if (v != null && v.endsWith("-SNAPSHOT")) {
				Dep rd = new Dep(g, a, v, t, sc, cl);
				rd.managedFrom = managedFrom;
				result.add(rd);
			}
			if (verbose && v != null) {
				String lg = "plugin".equals(kind)
				            ? (g.isEmpty() ? "org.apache.maven.plugins" : g) : g;
				String msg = indent + lg + ":" + a
				    + ("DUMMY".equals(v) ? "" : ":" + v) + ":" + sc;
				if (managedFrom != null && !"DUMMY".equals(v) && !v.equals(managedFrom))
					msg += " (managed from " + managedFrom + ")";
				System.err.println(msg);
			}
			if (includeTransitive && "dependency".equals(kind) && managedIRD != null) {
				List<ManagedDep> tDeps = managedIRD.get(g + ":" + a);
				if (tDeps != null) {
					Project tp = new Project();
					tp.groupId = g; tp.artifactId = a;
					for (ManagedDep md : tDeps) {
						Dep td = new Dep(md.groupId, md.artifactId, md.version,
						                 md.type, md.scope, md.classifier);
						td.managedFrom = md.managedFrom;
						td.exclusions = md.exclusions;
						tp.dependencies.add(td);
					}
					result.addAll(resolveSnapshotDeps(
						tp, managedIRD, sc, depExcl, true, verbose, indent + "  "));
				}
			}
		}
		return result;
	}

	// ======== DOM helpers ========

	private static String childText(Element parent, String localName) {
		for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling())
			if (n.getNodeType() == Node.ELEMENT_NODE && localName.equals(n.getLocalName()))
				return n.getTextContent().trim();
		return "";
	}

	private static Element childEl(Element parent, String localName) {
		for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling())
			if (n.getNodeType() == Node.ELEMENT_NODE && localName.equals(n.getLocalName()))
				return (Element)n;
		return null;
	}

	private static List<Element> childEls(Element parent, String localName) {
		List<Element> result = new ArrayList<>();
		for (Node n = parent.getFirstChild(); n != null; n = n.getNextSibling())
			if (n.getNodeType() == Node.ELEMENT_NODE && localName.equals(n.getLocalName()))
				result.add((Element)n);
		return result;
	}

	private static Document parseDomXml(File file) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		return dbf.newDocumentBuilder().parse(file);
	}

	// ======== Data structures ========

	private static class Project {
		String groupId, artifactId, version;
		String type; // derived from packaging: jar/pom/etc
		String parentGroupId, parentArtifactId, parentVersion;
		List<Dep> dependencies = new ArrayList<>();
		List<Dep> dependencyManagement = new ArrayList<>();
		List<Dep> plugins = new ArrayList<>();
		List<Dep> pluginDeps = new ArrayList<>();
		List<ArtifactItem> artifactItems = new ArrayList<>();
		boolean hasDocClassifier, hasXprocdocClassifier, hasJavadocClassifier;

		static Project parse(Element projectEl) {
			Project p = new Project();
			Element parentEl = childEl(projectEl, "parent");
			if (parentEl != null) {
				p.parentGroupId = childText(parentEl, "groupId");
				p.parentArtifactId = childText(parentEl, "artifactId");
				p.parentVersion = childText(parentEl, "version");
			}
			p.groupId = childText(projectEl, "groupId");
			if (p.groupId.isEmpty() && parentEl != null)
				p.groupId = p.parentGroupId;
			p.artifactId = childText(projectEl, "artifactId");
			p.version = childText(projectEl, "version");
			String packaging = childText(projectEl, "packaging");
			p.type = (packaging.isEmpty() || "bundle".equals(packaging) || "maven-plugin".equals(packaging))
			         ? "jar" : packaging;
			Element depsEl = childEl(projectEl, "dependencies");
			if (depsEl != null)
				for (Element d : childEls(depsEl, "dependency"))
					p.dependencies.add(Dep.parse(d));
			Element dmEl = childEl(projectEl, "dependencyManagement");
			if (dmEl != null) {
				Element dmDepsEl = childEl(dmEl, "dependencies");
				if (dmDepsEl != null)
					for (Element d : childEls(dmDepsEl, "dependency"))
						p.dependencyManagement.add(Dep.parse(d));
			}
			parseBuild(childEl(projectEl, "build"), p, true);
			Element profilesEl = childEl(projectEl, "profiles");
			if (profilesEl != null)
				for (Element profile : childEls(profilesEl, "profile"))
					parseBuild(childEl(profile, "build"), p, false);
			return p;
		}

		private static void parseBuild(Element buildEl, Project p, boolean isDirect) {
			if (buildEl == null) return;
			Element pluginsEl = childEl(buildEl, "plugins");
			if (pluginsEl == null) return;
			for (Element plugin : childEls(pluginsEl, "plugin")) {
				String pG = childText(plugin, "groupId");
				String pA = childText(plugin, "artifactId");
				if (pG.isEmpty()) pG = "org.apache.maven.plugins";
				if (isDirect) {
					p.plugins.add(new Dep(pG, pA, childText(plugin, "version"), "jar", "compile", null));
					Element pdEl = childEl(plugin, "dependencies");
					if (pdEl != null)
						for (Element d : childEls(pdEl, "dependency"))
							p.pluginDeps.add(Dep.parse(d));
				}
				if ("maven-dependency-plugin".equals(pA) && "org.apache.maven.plugins".equals(pG)) {
					Element execsEl = childEl(plugin, "executions");
					if (execsEl != null)
						for (Element exec : childEls(execsEl, "execution")) {
							if (!hasCopyOrUnpackGoal(exec)) continue;
							Element confEl = childEl(exec, "configuration");
							if (confEl == null) continue;
							Element itemsEl = childEl(confEl, "artifactItems");
							if (itemsEl == null) continue;
							for (Element item : childEls(itemsEl, "artifactItem")) {
								ArtifactItem ai = new ArtifactItem();
								ai.groupId = childText(item, "groupId");
								ai.artifactId = childText(item, "artifactId");
								ai.version = childText(item, "version");
								String t = childText(item, "type");
								ai.type = t.isEmpty() ? "jar" : t;
								String c = childText(item, "classifier");
								ai.classifier = c.isEmpty() ? null : c;
								p.artifactItems.add(ai);
							}
						}
				}
				if ("maven-jar-plugin".equals(pA) && "org.apache.maven.plugins".equals(pG)) {
					Element execsEl = childEl(plugin, "executions");
					if (execsEl != null)
						for (Element exec : childEls(execsEl, "execution"))
							if (hasJarGoal(exec)) {
								Element confEl = childEl(exec, "configuration");
								if (confEl != null) {
									String cls = childText(confEl, "classifier");
									if ("doc".equals(cls)) p.hasDocClassifier = true;
									else if ("xprocdoc".equals(cls)) p.hasXprocdocClassifier = true;
								}
							}
				}
				if (isDirect && "maven-javadoc-plugin".equals(pA) && "org.apache.maven.plugins".equals(pG)) {
					Element execsEl = childEl(plugin, "executions");
					if (execsEl != null)
						for (Element exec : childEls(execsEl, "execution"))
							if (hasJarGoal(exec))
								p.hasJavadocClassifier = true;
				}
			}
		}

		private static boolean hasCopyOrUnpackGoal(Element exec) {
			Element goalsEl = childEl(exec, "goals");
			if (goalsEl == null) return false;
			for (Element g : childEls(goalsEl, "goal")) {
				String s = g.getTextContent().trim();
				if ("copy".equals(s) || "unpack".equals(s)) return true;
			}
			return false;
		}

		private static boolean hasJarGoal(Element exec) {
			Element goalsEl = childEl(exec, "goals");
			if (goalsEl == null) return false;
			for (Element g : childEls(goalsEl, "goal"))
				if ("jar".equals(g.getTextContent().trim())) return true;
			return false;
		}
	}

	private static class Dep {
		String groupId, artifactId, version, type, scope, classifier;
		boolean fromDependencyManagement;
		String managedFrom;
		List<String[]> exclusions;
		Dep() {}
		Dep(String g, String a, String v, String type, String scope, String classifier) {
			this.groupId = g; this.artifactId = a; this.version = v;
			this.type = type; this.scope = scope; this.classifier = classifier;
		}
		static Dep parse(Element depEl) {
			Dep d = new Dep();
			d.groupId = childText(depEl, "groupId");
			d.artifactId = childText(depEl, "artifactId");
			d.version = childText(depEl, "version");
			String t = childText(depEl, "type");
			d.type = t.isEmpty() ? "jar" : t;
			String s = childText(depEl, "scope");
			d.scope = s.isEmpty() ? null : s;
			String c = childText(depEl, "classifier");
			d.classifier = c.isEmpty() ? null : c;
			Element exclsEl = childEl(depEl, "exclusions");
			if (exclsEl != null) {
				d.exclusions = new ArrayList<>();
				for (Element excl : childEls(exclsEl, "exclusion"))
					d.exclusions.add(new String[]{childText(excl, "groupId"), childText(excl, "artifactId")});
			}
			return d;
		}
	}

	private static class ArtifactItem {
		String groupId, artifactId, version, type, classifier;
	}

	private static class ArtifactDeps {
		List<Dep> artifactItems = new ArrayList<>();
		List<Dep> dependencies = new ArrayList<>();
	}

	private static class IRDProject {
		String groupId, artifactId, version;
		List<Dep> deps = new ArrayList<>();
	}

	private static class ManagedDep {
		String groupId, artifactId, version, type, scope, classifier;
		String managedFrom;
		List<String[]> exclusions;
	}
}
