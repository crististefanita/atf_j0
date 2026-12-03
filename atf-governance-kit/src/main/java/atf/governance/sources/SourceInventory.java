package atf.governance.sources;

import atf.governance.maven.MavenProject;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Literal source discovery and canonical file admission; no Maven or Gradle process is executed. */
public final class SourceInventory {
    private SourceInventory() { }

    public record MavenInventory(Path project, List<Path> poms, List<SourceRoot> roots, List<String> declaredModules) {
        public MavenInventory { poms = List.copyOf(poms); roots = List.copyOf(roots); declaredModules = List.copyOf(declaredModules); }

        public List<Path> mainSources() throws IOException { return files(project, roots.stream().filter(root -> !root.test()).toList()); }

        public List<Path> testSources() throws IOException { return files(project, roots.stream().filter(SourceRoot::test).toList()); }

        public List<Path> allSources() throws IOException { return files(project, roots); }
    }

    public static MavenInventory maven(Path project, Set<String> excludedDiscoveryNames) throws Exception {
        return maven(project, excludedDiscoveryNames, true);
    }

    /** A consumer may explicitly retain optional configured roots; default Maven roots are always optional. */
    public static MavenInventory maven(Path project, Set<String> excludedDiscoveryNames,
                                       boolean requireConfiguredDirectories) throws Exception {
        Path root = SourceRoot.canonicalProject(project);
        List<Path> poms = poms(root, excludedDiscoveryNames);
        var roots = new ArrayList<SourceRoot>();
        for (Path pom : poms) {
            var facts = MavenProject.read(pom);
            addRoot(root, pom.getParent(), facts.sourceDirectory(), facts.declaresSourceDirectory(false),
                    "src/main/java", false, requireConfiguredDirectories, roots);
            addRoot(root, pom.getParent(), facts.testSourceDirectory(), facts.declaresSourceDirectory(true),
                    "src/test/java", true, requireConfiguredDirectories, roots);
        }
        List<String> modules = Files.isRegularFile(root.resolve("pom.xml")) ? declaredModules(root.resolve("pom.xml")) : List.of();
        return new MavenInventory(root, poms, roots.stream().distinct().toList(), modules);
    }

    /** Returns only the direct literal module declarations of this POM, without profile evaluation. */
    public static List<String> declaredModules(Path pom) throws Exception {
        return MavenProject.read(pom).modules();
    }

    public static List<String> reactorModules(Path project, Collection<Path> admittedPoms) throws Exception {
        Path root = SourceRoot.canonicalProject(project);
        var known = new java.util.HashSet<Path>();
        for (Path pom : admittedPoms) {
            Path file = pom.toAbsolutePath().normalize();
            requireCanonical(root, file);
            if (!Files.isRegularFile(file) || !file.getFileName().toString().equals("pom.xml") || !known.add(file))
                throw new IOException("GOV-REACTOR-SCOPE: POM inventory must be canonical, regular and unique: " + pom);
        }
        if (!known.contains(root.resolve("pom.xml"))) throw new IOException("GOV-REACTOR-SCOPE: root POM must be admitted");
        var modules = new ArrayList<String>();
        collectModules(root, root.resolve("pom.xml"), known, new java.util.HashSet<>(), modules);
        return List.copyOf(modules);
    }

    public static List<Path> poms(Path project, Set<String> excludedDiscoveryNames) throws IOException {
        Path root = SourceRoot.canonicalProject(project);
        if (excludedDiscoveryNames == null || excludedDiscoveryNames.stream().anyMatch(name -> name == null || name.isBlank()
                || name.contains("/") || name.contains("\\") || name.equals(".") || name.equals("..")))
            throw new IOException("GOV-POM-EXCLUSIONS: discovery exclusions must be explicit directory names");
        var result = new TreeSet<Path>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                if (!directory.equals(root) && excludedDiscoveryNames.contains(directory.getFileName().toString())) return FileVisitResult.SKIP_SUBTREE;
                requireCanonical(root, directory);
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                if (excludedDiscoveryNames.contains(file.getFileName().toString()) && Files.isDirectory(file)) return FileVisitResult.CONTINUE;
                if (attributes.isSymbolicLink() && Files.isDirectory(file)) requireCanonical(root, file);
                if (file.getFileName().toString().equals("pom.xml")) {
                    requireCanonical(root, file);
                    if (!attributes.isRegularFile()) throw new IOException("GOV-POM-SCOPE: required POM is not a regular file: " + file);
                    result.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return List.copyOf(result);
    }

    public static List<Path> files(Path project, Collection<SourceRoot> sourceRoots) throws IOException {
        Path root = SourceRoot.canonicalProject(project);
        if (sourceRoots == null) throw new IOException("GOV-SOURCE-INVENTORY: explicit roots are required");
        var result = new TreeSet<Path>();
        for (SourceRoot source : sourceRoots) {
            if (source == null || !source.module().startsWith(root) || !source.directory().startsWith(source.module())
                    || source.directory().equals(source.module()))
                throw new IOException("GOV-SOURCE-OWNER: each source root must stay below its module");
            SourceRoot.requireDirectory(root, source.module());
            SourceRoot.requireDirectory(root, source.directory());
            collect(root, source.directory(), result);
        }
        return List.copyOf(result);
    }

    public static List<Path> requireFiles(Path project, Collection<SourceRoot> roots) throws IOException {
        List<Path> result = files(project, roots);
        if (result.isEmpty()) throw new IOException("GOV-SOURCE-INVENTORY-EMPTY: required authored Java scope has no files");
        return result;
    }

    /** Strict consumers may require exclusive ownership instead of the default overlap de-duplication. */
    public static void requireDistinctRoots(Path project, Collection<SourceRoot> roots) throws IOException {
        Path root = SourceRoot.canonicalProject(project);
        var admitted = new ArrayList<Path>();
        for (SourceRoot source : roots) {
            if (source == null || !source.directory().startsWith(source.module()) || source.directory().equals(source.module()))
                throw new IOException("GOV-SOURCE-OWNER: each source root must stay below its module");
            SourceRoot.requireDirectory(root, source.module());
            SourceRoot.requireDirectory(root, source.directory());
            if (admitted.stream().anyMatch(other -> source.directory().startsWith(other) || other.startsWith(source.directory())))
                throw new IOException("GOV-SOURCE-OVERLAP: strict source ownership does not permit equal or overlapping roots: " + source.directory());
            admitted.add(source.directory());
        }
    }

    /** Optional conventional roots may be absent; existing roots and every admitted descendant must be canonical. */
    public static List<Path> files(Path sourceDirectory) throws IOException {
        Path source = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.exists(source)) return List.of();
        SourceRoot.requireDirectory(source, source);
        var result = new TreeSet<Path>();
        collect(source, source, result);
        return List.copyOf(result);
    }

    private static void collect(Path project, Path source, Set<Path> result) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                requireCanonical(project, directory);
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                if (attributes.isSymbolicLink() || file.toString().endsWith(".java")) requireCanonical(project, file);
                if (attributes.isRegularFile() && file.toString().endsWith(".java")) result.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void addRoot(Path project, Path module, String configured, boolean declared, String fallback,
                                boolean tests, boolean required, List<SourceRoot> roots) throws IOException {
        String element = tests ? "testSourceDirectory" : "sourceDirectory";
        if (declared && configured.isBlank()) throw new IOException("GOV-SOURCE-LITERAL: Empty " + element + " in " + module.resolve("pom.xml"));
        String literal = declared ? configured : fallback;
        if (literal.contains("${")) throw new IOException("GOV-SOURCE-LITERAL: source expressions are not evaluated: " + literal);
        Path relative;
        try { relative = Path.of(literal); }
        catch (RuntimeException invalid) { throw new IOException("GOV-SOURCE-LITERAL: invalid source directory " + literal, invalid); }
        Path directory = module.resolve(relative).normalize();
        if (relative.isAbsolute() || !directory.startsWith(module) || directory.equals(module))
            throw new IOException("GOV-SOURCE-ESCAPE: Invalid " + element + " must stay below its module: " + literal);
        if (!Files.exists(directory) && (!declared || !required)) return;
        roots.add(SourceRoot.admit(project, module, literal, tests));
    }

    private static void requireCanonical(Path project, Path file) throws IOException {
        if (!file.startsWith(project) || !file.toRealPath().equals(file))
            throw new IOException("GOV-SOURCE-SCOPE: linked or escaped input is not admitted: " + file);
    }

    private static void collectModules(Path project, Path pom, Set<Path> known, Set<Path> visited, List<String> modules) throws Exception {
        if (!visited.add(pom)) throw new IOException("GOV-REACTOR-REPEATED: repeated or cyclic module: " + pom);
        for (String literal : declaredModules(pom)) {
            if (literal.isBlank() || literal.contains("${") || literal.contains("\\"))
                throw new IOException("GOV-REACTOR-MODULE: modules must be explicit portable literal directories");
            Path relative;
            try { relative = Path.of(literal); }
            catch (RuntimeException invalid) { throw new IOException("GOV-REACTOR-MODULE: invalid module directory " + literal, invalid); }
            Path module = pom.getParent().resolve(relative).normalize();
            if (relative.isAbsolute() || module.equals(project) || !module.startsWith(pom.getParent())
                    || !pom.getParent().relativize(module).toString().replace('\\', '/').equals(literal))
                throw new IOException("GOV-REACTOR-MODULE: escaped or noncanonical module: " + literal);
            Path child = module.resolve("pom.xml");
            if (!known.contains(child)) throw new IOException("GOV-REACTOR-MISSING: module POM is missing from admitted inventory: " + child);
            modules.add(project.relativize(module).toString().replace('\\', '/'));
            collectModules(project, child, known, visited, modules);
        }
    }
}
