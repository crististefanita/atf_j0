package atf.libraries;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import atf.governance.LibraryIdentity;
import atf.governance.maven.MavenDependencyRules;
import atf.governance.maven.MavenProject;
import atf.governance.publication.PublishedLibrary;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import org.w3c.dom.Element;

/** Consumer acceptance inspects the declared physical library; it never reconstructs its source. */
public record PlatformLibrarySurface(Path root, String artifact) {
    private static final java.util.Map<PublishedLibrary.Code, String> PAIR_CODES = java.util.Map.of(
            PublishedLibrary.Code.HASH_JAR, "LIB-JAR-HASH", PublishedLibrary.Code.HASH_POM, "LIB-POM-HASH",
            PublishedLibrary.Code.COORDINATE, "LIB-COORDINATE", PublishedLibrary.Code.EMBEDDED_POM, "LIB-EMBEDDED-POM",
            PublishedLibrary.Code.LOADED_IDENTITY, "LIB-CODESOURCE", PublishedLibrary.Code.LAYOUT, "LIB-NAMESPACE");
    private static final Set<MavenDependencyRules.VersionSubstitution> CORE_COMPATIBILITY = Set.of(
            new MavenDependencyRules.VersionSubstitution("atf.api:atf-console:1.0.0-c3", "atf.api:atf-core:1.0.0-c5", "atf.api:atf-core:1.0.0-c6"),
            new MavenDependencyRules.VersionSubstitution("atf.api:atf-mock:1.0.0-m3", "atf.api:atf-core:1.0.0-c5", "atf.api:atf-core:1.0.0-c6"));

    public PlatformLibrarySurface {
        root = root.toAbsolutePath().normalize();
        require(List.of("console", "mock", "test-kit", "debug-ui").contains(artifact), "LIB-ARTIFACT");
    }

    private String namespace() { return artifact.equals("test-kit") ? "atf/testkit/" : artifact.equals("debug-ui") ? "atf/debugui/" : "atf/" + artifact + "/"; }

    public static Path workspace() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("pom.xml")) && Files.isDirectory(current.resolve("atf-tests"))) return current;
            current = current.getParent();
        }
        throw new IllegalStateException("LIB-WORKSPACE");
    }

    public boolean source() throws Exception { return version(root, artifact).isBlank(); }
    public Path jar() throws Exception { return root.resolve("lib/atf-" + artifact + "-" + version(root, artifact) + ".jar"); }
    public String pom() throws Exception {
        Path file = source() ? root.resolve("atf-" + artifact + "/pom.xml")
                : root.resolve("lib/atf-" + artifact + "-" + version(root, artifact) + ".pom");
        return Files.readString(file);
    }

    public void inspect() throws Exception {
        inspect(true);
    }

    /** Checks a consumer's physical JAR/POM without requiring producer-only ownership metadata. */
    public void inspectConsumerArtifact() throws Exception {
        inspect(false);
    }

    private void inspect(boolean verifyProducerOwnership) throws Exception {
        String ownerPom = pom();
        if (source()) {
            require(MavenProject.parse(ownerPom).artifactId().equals("atf-" + artifact), "LIB-SOURCE-COORDINATE");
            require(Files.isDirectory(root.resolve("atf-" + artifact + "/src/main/java").resolve(namespace())), "LIB-SOURCE");
            return;
        }
        var project = xml(ownerPom);
        require(project.getElementsByTagName("parent").getLength() == 0, "LIB-PARENT");
        require(text(project, "groupId").equals("atf.api") && text(project, "artifactId").equals("atf-" + artifact), "LIB-COORDINATE");
        var dependencies = project.getElementsByTagName("dependency");
        boolean debugUiConsole = false;
        boolean debugUiTestKit = false;
        for (int index = 0; index < dependencies.getLength(); index++) {
            var dependency = (Element) dependencies.item(index);
            require(!text(dependency, "version").isBlank() || text(dependency, "groupId").startsWith("org.junit"), "LIB-DEPENDENCY-VERSION");
            if (artifact.equals("test-kit")) require(!text(dependency, "groupId").equals("atf.api"), "LIB-KIT-BOUNDARY");
            if (!text(dependency, "groupId").equals("atf.api")) continue;
            String id = text(dependency, "artifactId");
            require(id.equals("atf-core") || id.equals("atf-test-kit") || artifact.equals("debug-ui") && id.equals("atf-console"), "LIB-BOUNDARY");
            if (artifact.equals("debug-ui") && id.equals("atf-console")) {
                debugUiConsole = text(dependency, "scope").isBlank() || text(dependency, "scope").equals("compile");
                require(debugUiConsole, "LIB-DEBUGUI-CONSOLE-SCOPE");
            }
            if (artifact.equals("debug-ui") && id.equals("atf-test-kit")) {
                debugUiTestKit = text(dependency, "scope").equals("test");
                require(debugUiTestKit, "LIB-DEBUGUI-KIT-SCOPE");
            }
            if (id.equals("atf-test-kit")) require(text(dependency, "scope").equals("test")
                    || artifact.equals("console") && text(dependency, "optional").equals("true"), "LIB-KIT-SCOPE");
        }
        if (artifact.equals("debug-ui")) require(debugUiConsole && debugUiTestKit, "LIB-DEBUGUI-DEPENDENCIES");
        require(!Files.exists(root.resolve("atf-" + artifact)), "LIB-SOURCE-SHADOW");
        require(text(project, "version").equals(version(root, artifact)), "LIB-COORDINATE");
        if (List.of("console", "mock").contains(artifact)) assertCoreVersion(pom(), version(root, "core"));
        if (verifyProducerOwnership) {
            var ownership = new ObjectMapper().readTree(root.resolve("library-provenance.json").toFile()).path("platformLibraryOwnership");
            require(ownership.path("sourceOwner").asText().equals("atf_j0")
                    && ownership.path("feedbackOwner").asText().equals("atf_j0")
                    && ownership.path("feedbackRegistry").asText().equals("atf_j0/docs/feedback/README.md")
                    && ownership.path("contract").asText().equals("lib/README.md"), "LIB-OWNERSHIP");
        }
        var metadata = metadata();
        require(metadata.path("coordinate").asText().equals("atf.api:atf-" + artifact + ":" + version(root, artifact)), "LIB-PROVENANCE-COORDINATE");
        verifyPair(null);
        JsonNode inputs = metadata.path("producerInputs");
        require(digest(inputs.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8))
                .equalsIgnoreCase(metadata.path("producerInputsSha256").asText()), "LIB-INPUTS-HASH");
        require(inputs.path("files").asInt() > 0 && inputs.path("sha256").asText().matches("[a-fA-F0-9]{64}"), "LIB-INPUTS");
        var names = new java.util.HashSet<String>();
        require(inputs.path("nativeTests").isArray() && !inputs.path("nativeTests").isEmpty(), "LIB-NATIVE-CATALOG");
        for (var row : inputs.path("nativeTests")) {
            String name = row.path("path").asText();
            require(name.startsWith("src/test/java/") && name.endsWith(".java") && !name.contains("..") && !name.contains("\\")
                    && names.add(name) && row.path("sha256").asText().matches("[a-fA-F0-9]{64}"), "LIB-NATIVE-CATALOG");
        }
        try (var archive = new JarFile(jar().toFile())) {
            String apiEntry = switch (artifact) {
                case "console" -> "AtfConsoleReporter";
                case "mock" -> "AtfMockTransport";
                case "debug-ui" -> "AtfDebugUiLauncher";
                default -> "assertions/RecordedAssertions";
            };
            require(archive.getJarEntry(namespace() + apiEntry + ".class") != null, "LIB-API");
            require(archive.stream().noneMatch(archiveEntry -> archiveEntry.getName().endsWith(".java")
                    || archiveEntry.getName().endsWith(".class") && !archiveEntry.getName().startsWith(namespace())), "LIB-NAMESPACE");
        }
        assertFlatLayout(root);
    }

    static void assertCoreVersion(String ownerPom, String selectedCore) throws Exception {
        var owner = MavenProject.parse(ownerPom);
        String declared = MavenDependencyRules.selectedVersion(owner, MavenProject.DependencyRegion.DIRECT, "atf.api", "atf-core");
        try {
            require(MavenDependencyRules.acceptsVersion(owner.groupId() + ':' + owner.artifactId() + ':' + owner.version(),
                    "atf.api:atf-core:" + declared, "atf.api:atf-core:" + selectedCore, CORE_COMPATIBILITY), "LIB-CORE-VERSION");
        } catch (IllegalArgumentException invalid) { throw new IllegalStateException("LIB-CORE-VERSION", invalid); }
    }

    public void assertLoaded(Class<?> entry) throws Exception {
        if (source()) return;
        Path loaded = Path.of(entry.getProtectionDomain().getCodeSource().getLocation().toURI());
        require(Files.isRegularFile(loaded) && loaded.getFileName().equals(jar().getFileName()), "LIB-CODESOURCE");
        verifyPair(LibraryIdentity.loaded(entry));
    }

    private void verifyPair(LibraryIdentity loaded) throws Exception {
        var metadata = metadata();
        Path selected = jar();
        PublicationPairAcceptance.verify(root, selected, selected.resolveSibling(selected.getFileName().toString().replaceAll("\\.jar$", ".pom")),
                metadata.path("coordinate").asText(), metadata.path("binarySha256").asText(),
                metadata.path("publishedPomSha256").asText(), loaded, PAIR_CODES);
    }

    public boolean owns(Path logical) throws Exception {
        if (source()) return Files.isRegularFile(logical);
        inspect();
        String relative = root.resolve("atf-" + artifact).relativize(logical).toString().replace('\\', '/');
        if (relative.startsWith("src/test/")) {
            for (var row : metadata().path("producerInputs").path("nativeTests")) if (row.path("path").asText().equals(relative)) return true;
            return false;
        }
        if (!relative.startsWith("src/main/java/")) return false;
        try (var archive = new JarFile(jar().toFile())) {
            return archive.getJarEntry(relative.substring("src/main/java/".length()).replaceAll("\\.java$", ".class")) != null;
        }
    }

    public List<String> forbiddenReferences(List<String> namespaces) throws Exception {
        var output = new java.io.StringWriter(); var errors = new java.io.StringWriter();
        int exit = java.util.spi.ToolProvider.findFirst("jdeps").orElseThrow().run(new java.io.PrintWriter(output), new java.io.PrintWriter(errors),
                "--multi-release", "base", "--ignore-missing-deps", "-verbose:class", "-filter:none", jar().toString());
        require(exit == 0, "LIB-JDEPS: " + errors);
        return output.toString().lines().filter(line -> namespaces.stream()
                .anyMatch(namespace -> line.matches(".*->\\s+" + java.util.regex.Pattern.quote(namespace) + "[.$].*"))).toList();
    }

    public static void assertFlatLayout(Path root) throws Exception {
        var expected = new java.util.HashSet<String>();
        expected.addAll(List.of("README.md", "README.Core.md", "README.Reporting.md", "README.Console.md", "README.Mock.md", "README.TestKit.md", "README.DebugUi.md", "README.Governance.md"));
        for (String artifact : List.of("core", "reporting", "console", "mock", "test-kit", "debug-ui", "governance-kit")) {
            String version = version(root, artifact);
            if (!version.isBlank()) for (String extension : List.of("jar", "pom")) expected.add("atf-" + artifact + "-" + version + "." + extension);
        }
        try (var files = Files.list(root.resolve("lib"))) {
            var actual = files.toList();
            require(actual.stream().allMatch(Files::isRegularFile)
                    && actual.stream().map(file -> file.getFileName().toString()).collect(Collectors.toSet()).equals(expected), "LIB-FLAT-LAYOUT");
        }
    }

    public static String version(Path root, String artifact) throws Exception {
        String property = artifact.equals("test-kit") ? "testkit" : artifact.equals("debug-ui") ? "debugui" : artifact.equals("governance-kit") ? "governancekit" : artifact;
        String value = text(xml(Files.readString(root.resolve("pom.xml"))), "atf." + property + ".version");
        require(value.isBlank() || value.matches("[A-Za-z0-9][A-Za-z0-9._-]*"), "LIB-UNSAFE-VERSION");
        return value;
    }
    private JsonNode metadata() throws Exception {
        return new ObjectMapper().readTree(root.resolve("library-provenance.json").toFile()).path("platformLibraries").path(artifact);
    }
    public static String hash(Path path) throws Exception { return digest(Files.readAllBytes(path)); }
    private static String digest(byte[] bytes) throws Exception { return PublishedLibrary.sha256(bytes); }
    private static Element xml(String source) throws Exception {
        return atf.governance.maven.MavenProject.parseDocument(source).getDocumentElement();
    }
    private static String text(Element parent, String tag) {
        var elements = parent.getElementsByTagName(tag);
        require(elements.getLength() <= 1 || !tag.startsWith("atf."), "LIB-DUPLICATE-VERSION");
        return elements.getLength() == 0 ? "" : elements.item(0).getTextContent().strip();
    }
    private static void require(boolean condition, String diagnostic) { if (!condition) throw new IllegalStateException(diagnostic); }
}
