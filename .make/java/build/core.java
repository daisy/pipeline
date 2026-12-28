package build;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;
import java.util.regex.*;
import java.util.stream.*;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.xpath.XPathExpressionException;

import com.neva.commons.gitignore.GitIgnore;

import static lib.util.*;

import net.sf.saxon.ma.map.HashTrieMap;
import net.sf.saxon.ma.map.KeyValuePair;
import net.sf.saxon.ma.map.MapItem;
import net.sf.saxon.om.Item;
import net.sf.saxon.s9api.ItemType;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.QName;
import net.sf.saxon.s9api.Serializer;
import net.sf.saxon.s9api.XdmAtomicValue;
import net.sf.saxon.s9api.XdmValue;
import net.sf.saxon.s9api.Xslt30Transformer;
import net.sf.saxon.s9api.XsltCompiler;
import net.sf.saxon.s9api.XsltExecutable;
import net.sf.saxon.s9api.XsltTransformer;
import net.sf.saxon.value.EmptySequence;
import net.sf.saxon.value.SequenceExtent;
import net.sf.saxon.value.StringValue;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class core {
	private core() {}

	public static void mvn(String... args) throws IOException, InterruptedException {
		mvn.mvn(null, args);
	}

	public static void mvn(File cd, String... args) throws IOException, InterruptedException {
		mvn.mvn(cd, args);
	}

	public static void mvnNoDaemon(File cd, String... args) throws IOException, InterruptedException {
		mvn.mvn(cd, true, args);
	}

	public static void gradle(String... args) throws IOException, InterruptedException {
		gradle.gradlew(null, args);
	}

	public static void redirectTo(String file) throws IOException {
		cp(System.in, new FileOutputStream(file));
	}

	public static boolean isOutOfDate(String target, String... prerequisites) {
		File[] prerequisiteFiles = new File[prerequisites.length];
		for (int i = 0; i < prerequisites.length; i++)
			prerequisiteFiles[i] = new File(prerequisites[i]);
		return isOutOfDate(new File(target), prerequisiteFiles);
	}

	public static boolean isOutOfDate(File target, File... prerequisites) {
		if (!target.exists())
			return true;
		for (File f : prerequisites)
			if (f.lastModified() > target.lastModified())
				return true;
		return false;
	}

	public static OutputStream updateFileIfChanged(String file) throws IOException {
		return updateFileIfChanged(new File(file));
	}

	public static OutputStream updateFileIfChanged(File file) throws IOException {
		if (!file.exists()) {
			mkdirs(file.getParentFile());
			return new FileOutputStream(file);
		}
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		return new FilterOutputStream(buffer) {
			@Override
			public void close() throws IOException {
				super.close();
				byte[] newContent = buffer.toByteArray();
				boolean changed = false; {
					try (InputStream oldContent = new FileInputStream(file)) {
						int len = newContent.length;
						byte[] block = new byte[1024];
						int read = 0;
						int totalRead = 0;
						while (true) {
							read = oldContent.read(block);
							if (read < 0) {
								changed = (totalRead != len);
								break;
							}
							if (totalRead + read > len) {
								changed = true;
								break;
							}
							for (int i = 0; i < read; i++)
								if (block[i] != newContent[totalRead + i]) {
									changed = true;
									break;
								}
							if (changed)
								break;
							totalRead += read;
						}
					}
				}
				if (changed)
					try (OutputStream s = new FileOutputStream(file)) {
						s.write(newContent);
					}
			}
		};
	}

	public static void traverseModules(File rootDir, BiConsumer<File,Boolean> collector) throws XPathExpressionException {
		new Consumer<File>() {
			public void accept(File module) {
				try {
					String[] submodules = xpath(
						new File(module, "pom.xml"), "string(/*/*[local-name()='modules'])"
					).trim().split("\\s+");
					if (submodules.length > 0 && !(submodules.length == 1 && submodules[0].equals(""))) {
						collector.accept(module, true);
						for (String m : submodules)
							accept(".".equals(module.toString()) ? new File(m) : new File(module, m));
					} else
						collector.accept(module, false);
				} catch (RuntimeException e) {
					throw e;
				} catch (Throwable e) {
					throw new RuntimeException(e);
				}
			}
		}.accept(rootDir);
	}

	public static mvn.Coords getMavenCoords(File dirOrFile) throws IOException, XPathExpressionException {
		File gradleBuildFile = null;
		File pomFile = null;
		File dir; {
			if (dirOrFile.isDirectory()) {
				dir = dirOrFile;
				gradleBuildFile = new File(dir, "build.gradle");
				if (gradleBuildFile.exists())
					;
				else {
					gradleBuildFile = null;
					pomFile = new File(dir, "pom.xml");
					if (!pomFile.exists())
						throw new IllegalArgumentException();
				}
			} else if (dirOrFile.exists()) {
				if (dirOrFile.getName().endsWith(".xml"))
					pomFile = dirOrFile;
				else if (dirOrFile.getName().equals("build.gradle"))
					gradleBuildFile = dirOrFile;
				else
					throw new IllegalArgumentException("No pom.xml or build.gradle in directory: " + dirOrFile);
				dir = dirOrFile.getParentFile();
			} else
				throw new IllegalArgumentException("No such file or directory: " + dirOrFile);
		}
		if (pomFile != null) {
			String v = xpath(pomFile, "/*/*[local-name()='version']/text()");
			String g = xpath(pomFile, "/*/*[local-name()='groupId']/text()");
			if ("".equals(g))
				g = xpath(pomFile, "/*/*[local-name()='parent']/*[local-name()='groupId']/text()");
			String a = xpath(pomFile, "/*/*[local-name()='artifactId']/text()");
			return new mvn.Coords(g, a ,v);
		} else {
			File propertiesFile = new File(dir, "gradle.properties");
			File settingsFile = new File(dir, "settings.gradle");
			String g = egrep("^group", gradleBuildFile).map(x -> x.replaceAll("^.*=\\s*['\"](.*)['\"].*$", "$1"))
			                                           .findFirst().get();
			String a = dir.getName();
			if (settingsFile.exists())
				a = egrep("^rootProject\\.name", settingsFile).map(x -> x.replaceAll("^.*=\\s*['\"](.*)['\"].*$", "$1"))
				                                              .findFirst().orElse(a);
			String v = egrep("^distVersion", propertiesFile).map(x -> x.replaceAll("^.*=\\s*", ""))
			                                                .findFirst().orElse(null);
			if (v == null)
				v = egrep("^version", propertiesFile).map(x -> x.replaceAll("^.*=\\s*", ""))
				                                     .findFirst().get();
			return new mvn.Coords(g, a ,v);
		}
	}

	private static final PrintStream nullOutputStream = new PrintStream(new OutputStream() { public void write(int b) {}});

	public static int xslt(File source, OutputStream destination, File stylesheet, Object... parameters) {
		if (!source.exists())
			throw new IllegalArgumentException("Source file " + source + " does not exist");
		if (!stylesheet.exists())
			throw new IllegalArgumentException("Stylesheet file " + stylesheet + " does not exist");
		try {
			Processor processor = new Processor(false);
			processor.getUnderlyingConfiguration().getDefaultXsltCompilerInfo().setSchemaAware(false);
			XsltCompiler compiler = processor.newXsltCompiler();
			Map<QName,XdmValue> paramMap = new HashMap<>(); {
				String param = null;
				for (Object p : parameters)
					if (param == null)
						if (p == null)
							throw new IllegalArgumentException("parameter key must not be null");
						else if (!(p instanceof String))
							throw new IllegalArgumentException("parameter key must be a string");
						else
							param = (String)p;
					else {
						XdmValue value; {
							if (p == null)
								value = XdmValue.wrap(EmptySequence.getInstance());
							else if (p instanceof String)
								value = new XdmAtomicValue((String)p, ItemType.UNTYPED_ATOMIC);
							else if (p instanceof Boolean)
								value = new XdmAtomicValue((Boolean)p);
							else if (p instanceof Iterable) {
								List<Item> seq = new ArrayList<>();
								for (Object o : (Iterable)p)
									if (o instanceof String)
										seq.add(new StringValue((String)o));
									else
										throw new IllegalArgumentException(
											"parameter values must be strings, booleans or maps");
								value = XdmValue.wrap(new SequenceExtent(seq));
							} else if (p instanceof Map) {
								MapItem mapItem = new HashTrieMap();
								for (Map.Entry e : ((Map<?,?>)p).entrySet()) {
									if (!(e.getKey() instanceof String))
										throw new IllegalArgumentException("map keys must be strings");
									if (!(e.getValue() instanceof String))
										throw new IllegalArgumentException("map values must be strings");
									mapItem = mapItem.addEntry(
										new StringValue((String)e.getKey()),
										new StringValue((String)e.getValue()));
								}
								value = XdmValue.wrap(mapItem);
							} else
								throw new IllegalArgumentException(
									"parameter values must be strings, booleans or maps");
						}
						paramMap.put(QName.fromClarkName(param), value);
						param = null; }
				if (param != null)
					throw new IllegalArgumentException("no value specified for parameter " + param);
			}
			for (Map.Entry<QName,XdmValue> e : paramMap.entrySet())
				compiler.setParameter(e.getKey(), e.getValue());
			XsltExecutable exec = compiler.compile(new StreamSource(stylesheet.toURI().toString()));
			boolean xslt3 = true;
			if (xslt3) {
				Xslt30Transformer transformer = exec.load30();
				transformer.setStylesheetParameters(paramMap);
				XdmValue result = transformer.applyTemplates(new StreamSource(source.toURI().toString()));
				if (destination != null)
					transformer.newSerializer(new PrintStream(destination)).serializeXdmValue(result);
			} else {
				XsltTransformer transformer = exec.load();
				transformer.setSource(new StreamSource(source.toURI().toString()));
				Serializer serializer = processor.newSerializer();
				serializer.setOutputStream(destination != null ? destination : nullOutputStream);
				transformer.setDestination(serializer);
				transformer.transform();
			}
			return 0;
		} catch (Throwable e) {
			e.printStackTrace();
			return 1;
		}
	}

	public enum ModificationType {
		PATCH,
		MINOR,
		MAJOR;
		@Override
		public String toString() {
			return name().toLowerCase();
		}
		public ModificationType and(ModificationType other) {
			if (other == null)
				return this;
			switch (this) {
			case PATCH:
				return other;
			case MINOR:
				return other == PATCH
					? this
					: other;
			case MAJOR:
			default:
				return this;
			}
		}
	}

	public static String computeCompileDeps(File module) throws Exception {
		Map<String,String> sourceModules = getSourceModules();
		File pomFile = new File(module, "pom.xml");
		List<String> deps = new ArrayList<>();
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document doc = dbf.newDocumentBuilder().parse(pomFile);
		NodeList depNodes = doc.getElementsByTagName("dependency");
		for (int i = 0; i < depNodes.getLength(); i++) {
			Element dep = (Element)depNodes.item(i);
			if (dep.getParentNode() == null) continue;
			String parentName = dep.getParentNode().getLocalName();
			if (!"dependencies".equals(parentName)) continue;
			String grandparent = dep.getParentNode().getParentNode() != null
				? dep.getParentNode().getParentNode().getLocalName() : "";
			if ("dependencyManagement".equals(grandparent) || "plugin".equals(grandparent))
				continue;
			String g = "";
			String a = "";
			String scope = "compile";
			for (Node n = dep.getFirstChild(); n != null; n = n.getNextSibling()) {
				if (n.getNodeType() != Node.ELEMENT_NODE) continue;
				String ln = n.getLocalName();
				if ("groupId".equals(ln)) g = n.getTextContent().trim();
				else if ("artifactId".equals(ln)) a = n.getTextContent().trim();
				else if ("scope".equals(ln)) scope = n.getTextContent().trim();
			}
			if ("compile".equals(scope) || "provided".equals(scope)) {
				String sm = sourceModules.get(g + ":" + a);
				if (sm != null)
					deps.add(sm);
			}
		}
		return String.join(" ", deps);
	}

	private static Map<String,String> sourceModulesCache = null;

	private static Map<String,String> getSourceModules() throws XPathExpressionException {
		if (sourceModulesCache != null) return sourceModulesCache;
		Map<String,String> map = new LinkedHashMap<>();
		traverseModules(new File("."), (module, isAggregator) -> {
			if (!isAggregator)
				try {
					mvn.Coords gav = getMavenCoords(module);
					map.put(gav.g + ":" + gav.a, module.toString().replace('\\', '/'));
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
		});
		sourceModulesCache = map;
		return map;
	}

	// cache `git diff-index commands' (only meaningful in REPL mode)
	private static Map<String,List<String>> diffTreeCache = new HashMap<>();
	private static Map<String,List<String>> parentCommits = new HashMap<>();
	private static Map<String,String> subrepoCommits = new HashMap<>();
	private static Map<String,String> commitMessages = new HashMap<>();
	private static Map<String,List<String>> pomCommitsByPath = new HashMap<>();
	private static final Pattern CHANGE_ANNOTATION =
		Pattern.compile("(?m)^(Minor|Major)-Change: *([^\\s]+) *$");
	private static boolean cachesPrePopulated = false;

	/**
	 * Pre-populate parentCommits, commitMessages and diffTreeCache in bulk
	 * so that isModifiedSinceLastRelease() finds data in cache instead of
	 * spawning per-commit subprocesses.
	 */
	public static void prePopulateCaches() throws IOException, InterruptedException {
		if (cachesPrePopulated) return;
		cachesPrePopulated = true;
		// all parent relationships in one call
		captureOutput(
			line -> {
				String[] parts = line.trim().split("\\s+");
				if (parts.length >= 1 && !parts[0].isEmpty()) {
					List<String> parents = new ArrayList<>();
					for (int i = 1; i < parts.length; i++)
						parents.add(parts[i]);
					parentCommits.put(parts[0], parents);
				}
			},
			"git", "rev-list", "--parents", "--all"
		);
		// all commit messages in one call
		StringBuilder[] currentMessage = {null};
		String[] currentCommit = {null};
		captureOutput(
			line -> {
				if (line.startsWith("COMMIT_BOUNDARY ") && line.length() >= 56) {
					if (currentCommit[0] != null)
						commitMessages.put(currentCommit[0], currentMessage[0].toString());
					currentCommit[0] = line.substring(16);
					currentMessage[0] = new StringBuilder();
				} else if (currentMessage[0] != null) {
					currentMessage[0].append(line).append('\n');
				}
			},
			"git", "log", "--format=COMMIT_BOUNDARY %H%n%B", "--all"
		);
		if (currentCommit[0] != null)
			commitMessages.put(currentCommit[0], currentMessage[0].toString());
		// changed files for HEAD history (subrepo branches lazy-load)
		String[] dtCommit = {null};
		String[] dtParent = {null};
		@SuppressWarnings("unchecked") List<String>[] dtFiles = new List[]{null};
		captureOutput(
			line -> {
				if (line.startsWith("DIFF_BOUNDARY ")) {
					if (dtCommit[0] != null && dtParent[0] != null)
						diffTreeCache.put(dtParent[0] + " " + dtCommit[0], dtFiles[0]);
					String rest = line.substring(14);
					String[] hashes = rest.split(" ");
					dtCommit[0] = hashes[0];
					dtParent[0] = hashes.length > 1 ? hashes[1] : null;
					dtFiles[0] = new ArrayList<>();
				} else if (!line.isEmpty() && dtFiles[0] != null) {
					String file = line.replace('\\', '/');
					dtFiles[0].add(file);
					if (dtCommit[0] != null && (file.endsWith("/pom.xml") || file.equals("pom.xml")))
						pomCommitsByPath.computeIfAbsent(file, k -> new ArrayList<>()).add(dtCommit[0]);
				}
			},
			"git", "log", "--format=DIFF_BOUNDARY %H %P", "--name-only", "HEAD"
		);
		if (dtCommit[0] != null && dtParent[0] != null)
			diffTreeCache.put(dtParent[0] + " " + dtCommit[0], dtFiles[0]);
	}

	/**
	 * @return a {@code ModificationType}, or {@code null} if there are no modifications
	 */
	public static ModificationType isModifiedSinceLastRelease(File module)
			throws IOException, InterruptedException, XPathExpressionException, SystemExit {

		/*
		 * By settings the "FULL_BUILD" environment variable, all modules are marked as
		 * "modified" so that all snapshot dependencies are build.
		 * Note that even though this bypasses the optimization, it can contradictorily
		 * speed up the build (notably on a Windows VM).
		 */
		if (System.getenv("FULL_BUILD") != null)
			return ModificationType.MINOR;
		prePopulateCaches();
		String pom = new File(module, "pom.xml").toString().replace('\\', '/');
		String mainDir = new File(module, "src/main").toString().replace('\\', '/');
		String docDir = new File(module, "doc").toString().replace('\\', '/');
		ModificationType modified = null;
		// check for uncommitted changes
		if (captureOutput(_x -> {}, "git", "diff-index", "--quiet", "HEAD", "--", mainDir, docDir) != 0)
			modified = ModificationType.PATCH; // might be a minor or major change, but we don't know yet
		// check for committed changes
		String currentVersion = getMavenCoords(module).v;
		if (!currentVersion.endsWith("-SNAPSHOT"))
			return null;
		else if (currentVersion.endsWith(".0-SNAPSHOT"))
			// if the module got a minor or major version update, assume that there have been changes
			return currentVersion.endsWith(".0.0-SNAPSHOT")
				? ModificationType.MAJOR
				: ModificationType.MINOR;
		String subrepo = null; {
			File f = module;
			while (true) {
				if (new File(f, ".gitrepo").exists()) {
					subrepo = f.toString().replace('\\', '/');
					break; }
				f = f.getParentFile();
				if (f == null)
					break; }}
		LinkedList<String> todo = new LinkedList<>();
		LinkedList<String> todoSubrepo = new LinkedList<>();
		todo.add("HEAD");
		Set<String> done = new HashSet<>();
		Map<String,String> versions = new HashMap<>();
		File tmpPom = File.createTempFile("pom-", ".xml");
		try {
			// Find version boundary upfront using the cached pom-changing commit list
			// (built during prePopulateCaches from the same git log that populates
			// diffTreeCache — no extra subprocess). This lets us skip the per-commit
			// git show calls for version checking during the history walk.
			String boundaryCommit = null;
			{
				List<String> pomCommits = pomCommitsByPath.get(pom);
				if (pomCommits != null) {
					for (int i = 0; i < pomCommits.size(); i++) {
						String pc = pomCommits.get(i);
						PrintStream restoreErr = System.err;
						System.setErr(nullOutputStream);
						try {
							if (captureOutput(new PrintStream(new FileOutputStream(tmpPom))::println,
							                  "git", "show", pc + ":" + pom) != 0)
								break;
						} finally {
							System.setErr(restoreErr);
						}
						String v = getMavenCoords(tmpPom).v;
						versions.put(pc, v);
						if (!v.equals(currentVersion)) {
							if (i + 1 < pomCommits.size())
								boundaryCommit = pc;
							break;
						}
					}
				}
			}
			if (boundaryCommit != null)
				done.add(boundaryCommit);
			loop: while (true) {
				if (todo.isEmpty()) {
					if (subrepo == null || todoSubrepo.isEmpty())
						break;
					// batch-populate diff-tree cache for subrepo branch
					{
						Set<String> walked = new HashSet<>();
						LinkedList<String> walkQueue = new LinkedList<>(todoSubrepo);
						List<String[]> uncachedPairs = new ArrayList<>();
						while (!walkQueue.isEmpty() && walked.size() < 1000) {
							String c = walkQueue.poll();
							if (!walked.add(c)) continue;
							List<String> ps = parentCommits.get(c);
							if (ps != null)
								for (String p : ps) {
									String key = p + " " + c;
									if (!diffTreeCache.containsKey(key)) {
										uncachedPairs.add(new String[]{p, c});
										diffTreeCache.put(key, new ArrayList<>());
									}
									walkQueue.add(p);
								}
						}
						if (!uncachedPairs.isEmpty()) {
							Map<String,List<String[]>> pairsByParent = new HashMap<>();
							StringBuilder stdinBuf = new StringBuilder();
							for (String[] pair : uncachedPairs) {
								pairsByParent.computeIfAbsent(pair[0], k -> new ArrayList<>()).add(pair);
								stdinBuf.append(pair[0]).append(' ').append(pair[1]).append('\n');
							}
							File tmpIn = File.createTempFile("dt-", ".txt");
							try {
								try (java.io.FileWriter fw = new java.io.FileWriter(tmpIn)) {
									fw.write(stdinBuf.toString());
								}
								String[][] current = {null};
								int rc = captureOutput(
									line -> {
										if (line.startsWith(":")) {
											if (current[0] != null) {
												int tab = line.indexOf('\t');
												if (tab >= 0)
													diffTreeCache.get(current[0][0] + " " + current[0][1])
														.add(line.substring(tab + 1).replace('\\', '/'));
											}
										} else if (line.length() >= 40 && !line.isEmpty()) {
											String hash = line.trim();
											List<String[]> candidates = pairsByParent.get(hash);
											if (candidates != null && !candidates.isEmpty())
												current[0] = candidates.remove(0);
											else
												current[0] = null;
										}
									},
									"sh", "-c", "git diff-tree -r --stdin < " + tmpIn.getAbsolutePath()
								);
								if (rc != 0)
									for (String[] pair : uncachedPairs)
										diffTreeCache.remove(pair[0] + " " + pair[1]);
							} finally {
								tmpIn.delete();
							}
						}
					}
					todo.addAll(todoSubrepo);
					todoSubrepo.clear();
					module = module.toString().length() > subrepo.length()
						? new File(module.toString().substring(subrepo.length() + 1))
						: new File(".");
					pom = pom.substring(subrepo.length() + 1);
					mainDir = mainDir.substring(subrepo.length() + 1);
					docDir = docDir.substring(subrepo.length() + 1);
					subrepo = null;
					boundaryCommit = null;
				}
				String commit = todo.poll();
				if (!done.add(commit))
					// we already reached this commit through another branch
					continue; // loop
				String commitMessage; {
					if (commitMessages.containsKey(commit))
						commitMessage = commitMessages.get(commit);
					else {
						commitMessage = getCommitMessage(commit);
						commitMessages.put(commit, commitMessage);
					}
				}
				// check for "Minor-Change" or "Major-Change" in commit message
				{
					Matcher m = CHANGE_ANNOTATION.matcher(commitMessage);
					if (m.find()) {
						String prf = module.toString().replace('\\', '/');
						do {
							String path = m.group(2).replace('\\', '/');
							if (path.equals(prf) || path.startsWith(prf + "/"))
								if ("Major".equals(m.group(1)))
									return ModificationType.MAJOR;
								else
									modified = ModificationType.MINOR;
						} while (m.find());
					}
				}
				for (String parent : getParentCommits(commit)) {
					List<String> changedFiles; {
						if (diffTreeCache.containsKey(parent + " " + commit))
							changedFiles = diffTreeCache.get(parent + " " + commit);
						else {
							changedFiles = new ArrayList<>();
							diffTreeCache.put(parent + " " + commit, changedFiles);
							captureOutput(
								line -> {
									try { changedFiles.add(line.split("\\t")[1].replace('\\', '/')); }
									catch (IndexOutOfBoundsException e) {}},
								"git", "diff-tree", "--exit-code", "-r", parent, commit
							);
						}
					}
					if (!changedFiles.isEmpty()) {
						if (subrepo != null && changedFiles.contains(subrepo + "/.gitrepo")) {
							// continue looking for changes on subrepo branch after other branches have been checked
							String subrepoCommit; {
								if (subrepoCommits.containsKey(commit))
									subrepoCommit = subrepoCommits.get(commit);
								else {
									Matcher m = Pattern
										.compile("(?m)^subrepo:\n +subdir: *\"([^\"]*)\"\n +merged: *\"([0-9a-fA-F]{7,})\"")
										.matcher(commitMessage);
									if (m.find() && m.group(1).equals(subrepo)) {
										String[] resolved = {null};
										if (captureOutput(l -> resolved[0] = l.trim(),
										                  "git", "rev-parse", "-q", "--verify", m.group(2)) != 0)
											subrepoCommit = null;
										else
											subrepoCommit = resolved[0];
									} else
										subrepoCommit = null;
									subrepoCommits.put(commit, subrepoCommit);
								}
							}
							if (subrepoCommit != null)
								todoSubrepo.add(subrepoCommit);
							else
								// If the subrepo commits haven't been fetched, or something else is
								// wrong, fall back to assuming that the changes happened after the
								// version update.
								modified = ModificationType.PATCH; // note that we will miss out on any minor/major info
						}
						// check if the version number changed
						if (changedFiles.contains(pom) && boundaryCommit == null) {
							String version; {
								version = versions.get(commit);
								if (version == null) {
									if (captureOutput(new PrintStream(new FileOutputStream(tmpPom))::println,
									                  "git", "show", commit + ":" + pom) != 0)
										exit(1);
									version = getMavenCoords(tmpPom).v;
									versions.put(commit, version);
								}
							}
							String versionBefore; {
								versionBefore = versions.get(parent);
								if (versionBefore == null) {
									PrintStream restoreErr = System.err;
									System.setErr(nullOutputStream);
									try {
										if (captureOutput(new PrintStream(new FileOutputStream(tmpPom))::println,
										                  "git", "show", parent + ":" + pom) == 0) {
											versionBefore = getMavenCoords(tmpPom).v;
											versions.put(parent, versionBefore);
										} else
											// file did not exist yet before this commit
											versionBefore = "";
									} finally {
										System.setErr(restoreErr);
									}
								}
							}
							if (!versionBefore.equals(version)) {
								// We either found the non-snapshot, or we know there must be a non-snapshot
								// following this version (and preceding the current version). In both cases
								// we need to keep looking for changes, but not in this branch.
								//
								// There is one caveat. The above relies on the assumption that when a version
								// changes from a SNAPSHOT to a non-SNAPSHOT, this happens in a separate
								// commit. This is generally true because we use maven-release-plugin. However
								// in case a module is moved, this condition is normally not satisfied, which
								// could result in changes to that module not being tracked. To overcome this
								// issue, when a pom file did not exist yet, we always mark it as
								// "changed".
								if ("".equals(versionBefore))
									return ModificationType.PATCH.and(modified);
								continue; // loop
							}
							// ignore other changes to pom
						}
						// check changes to src/main and doc directories
						if (changedFiles.stream().anyMatch(startsWith(mainDir + "/")
						                               .or(startsWith(docDir + "/"))))
							modified = ModificationType.PATCH.and(modified);
					}
					// keep looking for changes on this branch
					todo.add(parent);
				}
			}
		} finally {
			tmpPom.delete();
		}
		return modified;
	}

	private static Predicate<String> startsWith(String prefix) {
		return x -> x.startsWith(prefix);
	}

	private static String getCommitMessage(String commit) throws IOException, InterruptedException, SystemExit {
		try (ByteArrayOutputStream commitMessage = new ByteArrayOutputStream()) {
			if (captureOutput(new PrintStream(commitMessage)::println,
			                  "git", "log", "--format=%B", "-n", "1", commit) != 0)
				exit(1);
			return commitMessage.toString();
		}
	}

	private static List<String> getParentCommits(String commit) throws IOException, InterruptedException, SystemExit {
		if (parentCommits.containsKey(commit))
			return parentCommits.get(commit);
		else {
			List<String> list = new ArrayList<>();
			parentCommits.put(commit, list);
			if (captureOutput(line -> list.addAll(Arrays.asList(line.trim().split("\\s+"))), "git", "log", "--pretty=%P", "-n", "1", commit) != 0)
				exit(1);
			if (list.size() == 1 && "".equals(list.get(0)))
				list.clear();
			return list;
		}
	}

	/**
	 * @param source is a POM file that is either a BOM (name of parent directory is "bom"), or an
	 *               aggregator (contains {@code modules} element).
	 * @param unchangedModulesStr space-separated list of module paths that are unchanged since
	 *                            release (for BOM optimization)
	 */
	public static void optimizePom(File source, File dest, String unchangedModulesStr) throws IOException, InterruptedException, XPathExpressionException, SystemExit {
		String MY_DIR = System.getenv("MY_DIR");
		List<mvn.Coords> unchangedSinceRelease = new ArrayList<>();
		List<String> optimizedModules = new ArrayList<>();
		if (source.getParentFile() != null && "bom".equals(source.getParentFile().getName())) {
			if (unchangedModulesStr != null && !unchangedModulesStr.trim().isEmpty())
				for (String module : unchangedModulesStr.trim().split("\\s+"))
					try {
						unchangedSinceRelease.add(getMavenCoords(new File(module)));
					} catch (IOException|XPathExpressionException e) {}
		} else {
			// assuming all bom and aggregator modules are optimized
			String[] modules = xpath(
				source, "string(/*/*[local-name()='modules'])"
			).trim().split("\\s+");
			if (modules.length > 0 && !(modules.length == 1 && modules[0].equals("")))
				for (String m : modules)
					if (m.equals("bom")
					    || !xpath(new File(new File(source.getParentFile(), m), "pom.xml"),
					              "string(/*/*[local-name()='modules'])").trim().equals(""))
						optimizedModules.add(m); }
		String bomModulePath = "";
		if (optimizedModules.contains("bom"))
			bomModulePath = relativize(new File(MY_DIR + "/pom/" + source.getParentFile().getName() + "/bom"), dest);
		ByteArrayOutputStream buf = new ByteArrayOutputStream();
		if (
			xslt(
				source,
				buf,
				new File(MY_DIR + "/mvn-optimize-pom.xsl"),
				"unchanged-deps", unchangedSinceRelease.stream()
				                                       .map(gav -> gav.g + ":" + gav.a)
				                                       .collect(Collectors.toList()),
				"optimized-modules", optimizedModules,
				"bom-module-path", bomModulePath,
				"relative-path-to-original-dir", relativize(source.getParentFile() != null
				                                                ? source.getParentFile()
				                                                : new File("."),
				                                            dest)
			) != 0) {
			rm(dest);
			exit(1);
		}
		try (OutputStream out = updateFileIfChanged(dest.getPath())) {
			buf.writeTo(out);
		}
	}

	private static String relativize(File file, File base) throws IOException {
		String filePath = file.getCanonicalPath().replace('\\', '/');
		String basePath = base.getCanonicalPath().replace('\\', '/');
		if (base.isDirectory()) basePath += "/.";
		String[] filePathSegments = filePath.split("/", -1);
		String[] basePathSegments = basePath.split("/", -1);
		int i = 0, j = 0;
		while (i < filePathSegments.length && j < basePathSegments.length - 1) {
			if (basePathSegments[i].equals(filePathSegments[j])) {
				i++;
				j++; }
			else
				break; }
		String relativizedPath = "";
		while (j < basePathSegments.length - 1) {
			relativizedPath += "../";
			j++; }
		while (i < filePathSegments.length) {
			relativizedPath += filePathSegments[i] + "/";
			i++; }
		relativizedPath = relativizedPath.substring(0, relativizedPath.length() - 1);
		return relativizedPath;
	}

	public static void computeMavenDeps(File effectivePom, File gradlePom, File outputBaseDir, String outputFileName) throws Exception {
		mavenDeps.generate(effectivePom, gradlePom, outputBaseDir, outputFileName);
	}

	public static void computeGradleDeps(String module, File outputBaseDir, String outputFileName) throws IOException, XPathExpressionException {
		File outputFile = new File(new File(outputBaseDir, module), outputFileName);
		mkdirs(outputFile.getParentFile());
		try {
			mvn.Coords gav = getMavenCoords(new File(module));
			String g = gav.g;
			String a = gav.a;
			String v = gav.v;
			String m = module;
			try (PrintStream s = new PrintStream(new FileOutputStream(outputFile))) {
				s.println(m + "/VERSION := " + v);
				s.println();
				s.println("$(TARGET_DIR)/state/" + m + "/last-tested : $(TARGET_DIR)/state/%/last-tested : %/.test | .group-eval");
				s.println("	+$(EVAL) mkdirs(\"$(dir $@)\"); touch(\"$@\");");
				s.println();
				s.println(".SECONDARY : " + m + "/.test");
				s.println(m + "/.test : | .gradle-init .group-eval");
				s.println("	+$(EVAL) gradle.test(\"" + m + "\");");
				s.println();
				s.println(m + "/.test : %/.test : "
				          + "%/build.gradle %/gradle.properties %/.dependencies");
				if (v.endsWith("-SNAPSHOT")) {
					s.println();
					s.println(String.format("$(MVN_LOCAL_REPOSITORY)/%s/%s/%s/%s-%s.jar : %s/.install.jar",
					                        g.replace(".", "/"), a, v, a, v, m));
					s.println("	+$(EVAL) exit(new File(\"$@\").exists());");
					s.println("	+$(EVAL) touch(\"$@\");");
					s.println();
					s.println(".SECONDARY : " + m + "/.install.jar");
					s.println(m + "/.install.jar : %/.install.jar : %/.install");
					s.println();
					s.println(".SECONDARY : " + m + "/.install");
					s.println(m + "/.install : | .gradle-init .group-eval");
					s.println("	+$(EVAL) gradle.install(\"" + m + "\");");
					s.println();
					s.println(m + "/.install : %/.install : "
					          + "%/build.gradle %/gradle.properties %/.dependencies");
					s.println();
					s.println(".SECONDARY : " + m + "/.dependencies");
					s.println(m + "/.dependencies :");
				}
				s.println();
				s.println(String.format("$(MVN_LOCAL_REPOSITORY)/%s/%s/%s/%s-%s.jar : %s/.release",
				                        g.replace(".", "/"), a, v.replace("-SNAPSHOT", ""), a, v.replace("-SNAPSHOT", ""), m));
				s.println();
				s.println(".SECONDARY : " + m + "/.release");
				if (v.endsWith("-SNAPSHOT")) {
					s.println(m + "/.release : | .gradle-init .group-eval");
					s.println("	+$(EVAL) gradle.release(\"" + m + "\");");
				} else {
					// already released, but empty rule is needed because jar might not be in .maven-workspace yet
					s.println(m + "/.release :");
				}
				if (v.endsWith("-SNAPSHOT")) {
					s.println();
					// FIXME: gradle eclipse does not link up projects
					// FIXME: gradle eclipse does not take into account localRepository from gradle-settings/conf/settings.xml
					// when creating .classpath (but it does need the dependencies to be installed in .maven-workspace)
					s.println(m + "/.project : " + m + "/build.gradle " + m + "/gradle.properties " + m + "/.dependencies .group-eval");
					s.println("	+$(EVAL) gradle.eclipse(\"" + m + "\");");
					s.println();
					s.println("clean-eclipse : " + m + "/.clean-eclipse");
					s.println(".PHONY : " + m + "/.clean-eclipse");
					s.println(m + "/.clean-eclipse :");
					s.println("	$(call bash, \\");
					s.println("		if ! git ls-files --error-unmatch " + m + "/.project >/dev/null 2>/dev/null; then \\");
					s.println("			rm -rf $(addprefix " + m + "/,.project .classpath); \\");
					s.println("		else \\");
					s.println("			git checkout HEAD -- $(addprefix " + m + "/,.project .classpath); \\");
					s.println("		fi \\");
					s.println("	)");
				}
			}
		} catch (RuntimeException|IOException e) {
			rm(outputFile);
			try (PrintStream s = new PrintStream(new FileOutputStream(outputFile))) {
				s.println("$(error $@ could not be generated)");
			}
			throw e;
		}
	}

	public static GitIgnore findGitIgnore(File current) {
		File dir = current.isDirectory() ? current : current.getParentFile();
		while (dir != null) {
			File gitignore = new File(dir, ".gitignore");
			if (gitignore.isFile())
				return new GitIgnore(dir);
			dir = dir.getParentFile();
		}
		return null;
	}

	public static void groupEval() throws Exception {
		groupEval(System.in);
	}

	public static void groupEval(InputStream commands) throws Exception {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(commands))) {
			groupEval(
				new Iterator<String>() {
					boolean nextComputed = false;
					String next = null;
					public boolean hasNext() {
						if (!nextComputed) {
							try {
								next = in.readLine();
							} catch (IOException e) {
								throw new RuntimeException(e);
							}
							if (next != null)
								next = next.trim();
							nextComputed = true;
						}
						return next != null;
					}
					public String next() throws NoSuchElementException {
						if (!hasNext())
							throw new NoSuchElementException();
						nextComputed = false;
						return next;
					}
				}
			);
		}
	}

	public static void groupEval(Iterator<String> commands) throws Exception {
		String EVAL_JAVA = System.getenv("SHELL");
		String ANSI_YELLOW_BOLD = "\033[1;33m";
		String ANSI_RED_BOLD = "\033[1;31m";
		String ANSI_RESET = "\u001B[0m";
		LinkedList<Object> groupedCommands = new LinkedList<>(); {
			while (commands.hasNext()) {
				String line = commands.next();
				Pattern methodCall = Pattern.compile(
					"^(mvn\\.releaseModulesInDir\\([^)]+\\))\\s*\\.apply\\(\\s*((?:[^\\s\"]|\"(\\\\\"|[^\"])*\")+\\s*(,\\s*(?:[^\\s\"]|\"(\\\\\"|[^\"])*\")+\\s*)*)\\)\\s*;$");
				Matcher m = methodCall.matcher(line);
				if (m.matches()) {
					String func = m.group(1);
					String arguments = m.group(2).trim();
					CombinableCommand cmd = new CombinableCommand(func, arguments);
					CombinableCommand appendTo = (CombinableCommand)
						groupedCommands.stream()
						               .filter(x -> x instanceof CombinableCommand && ((CombinableCommand)x).isCombinableWith(cmd))
						               .findFirst()
						               .orElse(null);
					if (appendTo != null)
						appendTo.append(cmd);
					else
						groupedCommands.add(cmd);
				} else
					groupedCommands.add(line);
			}
		}
		println("-------------- " + ANSI_YELLOW_BOLD + "Build order" + ANSI_RESET + ": -------------");
		for (Object cmd : groupedCommands)
			println(cmd);
		println("-------------- " + ANSI_YELLOW_BOLD + "Environment" + ANSI_RESET + ": -------------");
		Map<String,String> oldEnv = new HashMap<>(); {
			File envFile = new File(System.getenv("TARGET_DIR") + "/env");
			try (BufferedReader f = new BufferedReader(new FileReader(envFile))) {
				String line;
				while ((line = f.readLine()) != null) {
					if ("".equals(line)) {
					} else if (line.contains("=")) {
						int i = line.indexOf("=");
						oldEnv.put(line.substring(0, i), line.substring(i + 1));
					} else {
						System.err.println("Unexpected line: " + line);
						exit(1);
					}
				}
			} catch (IOException e) {
				System.err.println("Could not open " + envFile);
				exit(1);
			}
		}
		Map<String,String> env = System.getenv();
		for (String k : new TreeSet<>(env.keySet())) {
			if (!"_".equals(k)) {
				String v = env.get(k);
				if (!v.equals(oldEnv.get(k)))
					println("export " + k + "=\"" + v + "\"");
			}
		}
		println("-----------------------------------------");
		for (Object cmd : groupedCommands) {
			System.out.println("--> " + ANSI_YELLOW_BOLD + cmd + ANSI_RESET);
			int rv = captureOutput(System.out::println, EVAL_JAVA, cmd.toString());
			if (rv != 0) {
				System.err.print(ANSI_RED_BOLD);
				System.err.println("\ncommand exited with value " + rv);
				System.err.print(ANSI_RESET);
				exit(rv);
			}
		}
	}

	private static class CombinableCommand {

		final String func;
		private String[] args;

		CombinableCommand(String func, String... args) {
			this.func = func;
			this.args = args;
		}

		boolean isCombinableWith(Object o) {
			return o instanceof CombinableCommand && func.equals(((CombinableCommand)o).func);
		}

		void append(CombinableCommand o) {
			if (!isCombinableWith(o))
			    throw new IllegalArgumentException();
			String[] combinedArgs = new String[args.length + o.args.length];
			System.arraycopy(args, 0, combinedArgs, 0, args.length);
			System.arraycopy(o.args, 0, combinedArgs, args.length, o.args.length) ;
			args = combinedArgs;
		}

		@Override
		public String toString() {
			return String.format("%s.apply(%s);", func, args.length > 1
				? (" \\\n   " + String.join(", \\\n   ", args))
				: String.join(", ", args));
		}
	}
}
