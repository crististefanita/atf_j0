package atf.governance.ownership;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.publication.PublishedLibrary;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.util.TreeScanner;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

/** Shared ownership admission for old packages, renamed copies and explicitly delegated facades. */
public final class LegacyImplementationRules {
    public record Finding(String code, Path file, long line, String observed, String rule, String hint) { }
    public record Engine(String id, String typeName, Set<String> classDigests, Set<String> methodDigests, int minimumMethodMatches) {
        public Engine {
            Objects.requireNonNull(id); Objects.requireNonNull(typeName);
            classDigests = Set.copyOf(classDigests); methodDigests = Set.copyOf(methodDigests);
            if (minimumMethodMatches < 2) throw new IllegalArgumentException("GOV-LEGACY-PROFILE: at least two substantial methods are required");
        }
    }
    public record Catalog(Set<String> typeNames, List<Engine> engines) {
        public Catalog {
            typeNames = Set.copyOf(typeNames); engines = List.copyOf(engines);
            if (typeNames.isEmpty()) throw new IllegalArgumentException("GOV-LEGACY-PROFILE: required legacy identities cannot be empty");
        }
    }
    public record Facade(Path file, String qualifiedName, Set<String> targets) {
        public Facade {
            requireRelative(file);
            Objects.requireNonNull(qualifiedName);
            targets = Set.copyOf(targets);
            if (qualifiedName.isBlank() || targets.isEmpty() || targets.stream().anyMatch(String::isBlank))
                throw new IllegalArgumentException("GOV-LEGACY-FACADE: exact identity and delegated API targets are required");
        }
    }
    public record ImmutableOwner(Path file, String qualifiedName, String sourceSha256) {
        public ImmutableOwner {
            requireRelative(file);
            Objects.requireNonNull(qualifiedName); Objects.requireNonNull(sourceSha256);
            if (!file.toString().endsWith(".java") || !javax.lang.model.SourceVersion.isName(qualifiedName)
                    || !sourceSha256.matches("[a-f0-9]{64}"))
                throw new IllegalArgumentException("GOV-IMMUTABLE-OWNER: exact Java file, declared FQN and canonical UTF-8/LF SHA-256 are required");
        }
    }
    public record Profile(List<Facade> facades, List<Path> producerRoots, Catalog catalog, List<ImmutableOwner> immutableOwners) {
        public Profile {
            facades = List.copyOf(facades); producerRoots = List.copyOf(producerRoots); Objects.requireNonNull(catalog);
            immutableOwners = List.copyOf(immutableOwners);
            producerRoots.forEach(LegacyImplementationRules::requireRelative);
            if (facades.stream().map(Facade::file).distinct().count() != facades.size())
                throw new IllegalArgumentException("GOV-LEGACY-FACADE: duplicate facade path");
            if (immutableOwners.stream().map(owner -> owner.file() + "#" + owner.qualifiedName()).distinct().count() != immutableOwners.size())
                throw new IllegalArgumentException("GOV-IMMUTABLE-OWNER: duplicate immutable source identity");
        }

        public Profile(List<Facade> facades, List<Path> producerRoots, Catalog catalog) { this(facades, producerRoots, catalog, List.of()); }

        public static Profile consumer(List<Facade> facades) { return new Profile(facades, List.of(), standardCatalog()); }

        public Profile withProducerRoots(Collection<Path> roots) { return new Profile(facades, List.copyOf(roots), catalog, immutableOwners); }

        public Profile withImmutableOwners(Collection<ImmutableOwner> owners) { return new Profile(facades, producerRoots, catalog, List.copyOf(owners)); }
    }

    private static final Set<String> BACKENDS = Set.of("JavacTask", "JavaCompiler", "ToolProvider", "StandardJavaFileManager",
            "DocumentBuilderFactory", "SAXParserFactory", "XMLInputFactory", "TreeScanner", "TreePathScanner");

    private LegacyImplementationRules() { }

    public static Catalog standardCatalog() {
        try (var stream = LegacyImplementationRules.class.getResourceAsStream("/atf/governance/legacy-implementations.properties")) {
            if (stream == null) throw new IllegalStateException("GOV-LEGACY-CATALOG: packaged legacy ownership catalog is missing");
            var data = new Properties(); data.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
            if (!"1".equals(data.getProperty("schema"))) throw new IllegalStateException("GOV-LEGACY-CATALOG: unsupported schema");
            var engines = new ArrayList<Engine>();
            for (String id : values(data.getProperty("engines", "")).stream().sorted().toList()) {
                String prefix = "engine." + id + ".";
                engines.add(new Engine(id, data.getProperty(prefix + "type"), values(data.getProperty(prefix + "classes", "")),
                        values(data.getProperty(prefix + "methods", "")), Integer.parseInt(data.getProperty(prefix + "minimumMethods", "2"))));
            }
            if (engines.isEmpty()) throw new IllegalStateException("GOV-LEGACY-CATALOG: structural fingerprint corpus must not be empty");
            return new Catalog(values(data.getProperty("types", "")), engines);
        } catch (java.io.IOException invalid) {
            throw new IllegalStateException("GOV-LEGACY-CATALOG: cannot read packaged ownership catalog", invalid);
        }
    }

    public static List<Finding> inspect(JavaSourceContext context, Profile profile) {
        var findings = new ArrayList<Finding>();
        for (var source : context.sources()) findings.addAll(inspect(source.relativePath(), source.text(), source.facts(), profile));
        return List.copyOf(findings);
    }

    public static List<Finding> inspect(Path relativeFile, String text, JavaSourceFacts facts, Profile profile) {
        requireRelative(relativeFile);
        boolean producer = profile.producerRoots().stream().anyMatch(relativeFile::startsWith);
        var declaredFacades = profile.facades().stream().filter(facade -> facade.file().equals(relativeFile)).toList();
        if (producer && declaredFacades.isEmpty()) return List.of();
        var findings = new ArrayList<Finding>();
        var owned = profile.immutableOwners().stream().filter(owner -> owner.file().equals(relativeFile)).toList();
        String sourceHash = owned.isEmpty() ? "" : canonicalSourceSha256(text);
        var seenOwners = new HashSet<String>();
        var seenFacades = new HashSet<String>();
        for (var owner : owned) if (!owner.sourceSha256().equals(sourceHash)) findings.add(finding(
                "GOV-IMMUTABLE-OWNER", relativeFile, 1, "changed immutable SDK source " + owner.qualifiedName(),
                "Reviewed SDK ownership binds its exact path, declared type and complete canonical source bytes.",
                "Restore the qualified source or qualify a new SDK publication and review its explicit source pin; ordinary legacy checks still apply."));
        String namespace = facts.packageName();
        if (!producer && (namespace.equals("atf.governance") || namespace.startsWith("atf.governance."))) {
            findings.add(finding("GOV-SHADOW", relativeFile, 1, "shared implementation namespace " + namespace,
                    "Only the admitted producer owns atf.governance implementation sources.",
                    "Remove the local implementation and consume the pinned Governance Kit JAR/POM."));
        }
        new TreeScanner<Void, String>() {
            @Override public Void visitClass(ClassTree node, String parent) {
                String name = node.getSimpleName().toString();
                if (name.isEmpty()) return super.visitClass(node, parent);
                String owner = parent == null || parent.isBlank() ? name : parent + "." + name;
                String qualified = namespace.isEmpty() ? owner : namespace + "." + owner;
                var facade = declaredFacades.stream().filter(f -> f.qualifiedName().equals(qualified)).findFirst();
                long offset = facts.positions().getStartPosition(facts.tree(), node);
                long line = offset < 0 ? 1 : facts.tree().getLineMap().getLineNumber(offset);
                if (facade.isPresent()) {
                    seenFacades.add(qualified);
                    Set<String> delegates = delegatedTargets(node, facts);
                    boolean missing = facade.get().targets().stream().anyMatch(target -> !delegates.contains(target));
                    boolean backend = facts.references().stream().anyMatch(ref -> BACKENDS.contains(lastName(ref.name())));
                    if (missing || backend) findings.add(finding("GOV-LEGACY-FACADE", relativeFile, line,
                            "facade " + qualified + ": targets=" + delegates + ", local parser/backend=" + backend,
                            "An approved facade adapts policy and results while the shared API executes portable mechanisms.",
                            "Delegate to every declared common target and remove the local compiler, XML parser or generic AST scanner."));
                }
                var immutable = owned.stream().filter(value -> value.qualifiedName().equals(qualified)).findFirst();
                if (immutable.isPresent()) {
                    seenOwners.add(qualified);
                    if (immutable.get().sourceSha256().equals(sourceHash)) return super.visitClass(node, owner);
                }
                if (producer) return super.visitClass(node, owner);
                if (profile.catalog().typeNames().contains(name)) {
                    if (facade.isEmpty()) {
                        findings.add(finding("GOV-LEGACY-TYPE", relativeFile, line, "local portable engine " + qualified,
                                "Moving or renaming a package does not transfer shared algorithm ownership.",
                                "Delete the copied engine or replace it with an explicitly declared facade that delegates to the common API."));
                    }
                }
                var identity = JavaStructureFingerprint.of(node, name, qualified).sha256();
                var methods = new HashSet<String>();
                for (Tree member : node.getMembers()) if (member instanceof MethodTree method && method.getBody() != null) {
                    var value = JavaStructureFingerprint.of(method.getBody(), name, qualified);
                    if (value.nodes() >= 32) methods.add(value.sha256());
                }
                for (Engine engine : profile.catalog().engines()) {
                    long matches = methods.stream().filter(engine.methodDigests()::contains).count();
                    if (engine.classDigests().contains(identity) || matches >= engine.minimumMethodMatches()) {
                        findings.add(finding("GOV-LEGACY-BODY", relativeFile, line,
                                "structural copy of " + engine.id() + "; matching substantial methods=" + matches,
                                "Portable implementation bodies remain owned by the shared producer, including renamed copies.",
                                "Replace the copied algorithm with its shared API; keep only the project profile and targeted additional validation."));
                    }
                }
                return super.visitClass(node, owner);
            }
        }.scan(facts.tree(), "");
        for (var facade : declaredFacades) if (!seenFacades.contains(facade.qualifiedName())) findings.add(missingFacade(facade,
                "declared facade identity is absent from its exact source file"));
        for (var owner : owned) if (!seenOwners.contains(owner.qualifiedName())) findings.add(finding(
                "GOV-IMMUTABLE-OWNER", relativeFile, 1, "missing declared immutable SDK identity " + owner.qualifiedName(),
                "Only the exact reviewed class may retain SDK implementation ownership.",
                "Restore its declared package/type identity; a path or source digest alone cannot authorize another class."));
        return List.copyOf(findings);
    }

    private static Finding missingFacade(Facade facade, String observed) {
        return finding("GOV-LEGACY-FACADE", facade.file(), 1, observed + ": " + facade.qualifiedName(),
                "An encountered facade source must contain its declared FQN and actual common API delegation.",
                "Restore the declared class identity or review the stale facade policy; its file path alone cannot prove shared delegation.");
    }

    public static String canonicalSourceSha256(String source) {
        try { return PublishedLibrary.sha256(source.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8)); }
        catch (Exception unavailable) { throw new IllegalStateException("GOV-IMMUTABLE-OWNER: canonical source digest unavailable", unavailable); }
    }

    /** Used by the controlled catalog generator and negative fixtures, never to reinterpret a project policy. */
    public static Engine catalogEntry(String id, JavaSourceFacts facts) {
        var type = facts.tree().getTypeDecls().stream().filter(ClassTree.class::isInstance).map(ClassTree.class::cast).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("GOV-LEGACY-CATALOG: a named top-level implementation is required"));
        String name = type.getSimpleName().toString();
        String qualified = facts.packageName().isEmpty() ? name : facts.packageName() + "." + name;
        var methods = new HashSet<String>();
        for (Tree member : type.getMembers()) if (member instanceof MethodTree method && method.getBody() != null) {
            var value = JavaStructureFingerprint.of(method.getBody(), name, qualified);
            if (value.nodes() >= 32) methods.add(value.sha256());
        }
        return new Engine(id, name, Set.of(JavaStructureFingerprint.of(type, name, qualified).sha256()), methods, 2);
    }

    public static Set<String> delegatedTargets(ClassTree type, JavaSourceFacts facts) {
        var imports = new HashMap<String, String>();
        for (var value : facts.importFacts()) if (!value.onDemand()) imports.put(lastName(value.qualifiedName()), value.qualifiedName());
        var targets = new HashSet<String>();
        new TreeScanner<Void, Void>() {
            @Override public Void visitMethodInvocation(MethodInvocationTree node, Void ignored) {
                if (node.getMethodSelect() instanceof MemberSelectTree select) add(select.getExpression().toString());
                else if (node.getMethodSelect() instanceof IdentifierTree identifier) {
                    String imported = imports.get(identifier.getName().toString());
                    if (imported != null && imported.contains(".")) targets.add(imported.substring(0, imported.lastIndexOf('.')));
                }
                return super.visitMethodInvocation(node, ignored);
            }

            @Override public Void visitNewClass(NewClassTree node, Void ignored) {
                add(node.getIdentifier().toString()); return super.visitNewClass(node, ignored);
            }

            private void add(String owner) { targets.add(imports.getOrDefault(owner, owner)); }
        }.scan(type, null);
        return Set.copyOf(targets);
    }

    private static Finding finding(String code, Path file, long line, String observed, String rule, String hint) {
        return new Finding(code, file, line, observed, rule, hint);
    }

    private static Set<String> values(String text) {
        var result = new LinkedHashSet<String>();
        for (String value : text.split(",")) if (!value.isBlank()) result.add(value.trim());
        return Set.copyOf(result);
    }

    private static String lastName(String name) { int dot = name.lastIndexOf('.'); return dot < 0 ? name : name.substring(dot + 1); }

    private static void requireRelative(Path path) {
        Objects.requireNonNull(path);
        if (path.isAbsolute() || path.toString().isBlank() || !path.normalize().equals(path) || path.startsWith(".."))
            throw new IllegalArgumentException("GOV-LEGACY-SCOPE: canonical nonempty project-relative path required: " + path);
    }
}
