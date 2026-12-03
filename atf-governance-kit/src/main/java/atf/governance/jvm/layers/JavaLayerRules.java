package atf.governance.jvm.layers;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceParser;
import atf.governance.jvm.JavaTestDeclarations;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Batch-backed test and composed-annotation facts; layer names and runner policy are supplied by the owner. */
public final class JavaLayerRules {
    public record ExecutionProfile(Set<String> suiteAnnotations, Set<String> methodAnnotations, String nestedAnnotation) {
        public ExecutionProfile {
            suiteAnnotations = Set.copyOf(suiteAnnotations); methodAnnotations = Set.copyOf(methodAnnotations);
            if (suiteAnnotations.isEmpty() && methodAnnotations.isEmpty())
                throw new IllegalArgumentException("GOV-LAYER-PROFILE: a nonempty executable annotation policy is required");
        }
    }

    public record Model(Map<String, JavaSourceFacts> facts, Map<String, JavaTestDeclarations.Unit> units,
                        Map<String, JavaTestDeclarations.Definition> definitions) {
        public Model { facts = Map.copyOf(facts); units = Map.copyOf(units); definitions = Map.copyOf(definitions); }

        public List<String> declaredAnnotations(String key, Set<String> terminals) {
            var unit = unit(key);
            if (unit.types().isEmpty()) return List.of();
            return JavaTestDeclarations.resolve(unit.types().getFirst(), unit, definitions, terminals);
        }

        public boolean concreteExecutable(String key, ExecutionProfile profile) {
            return unit(key).types().stream().anyMatch(type -> JavaTestDeclarations.executable(type,
                    profile.suiteAnnotations(), profile.methodAnnotations(), profile.nestedAnnotation()));
        }

        public JavaTestDeclarations.Unit unit(String key) {
            var unit = units.get(key);
            if (unit == null) throw new IllegalArgumentException("GOV-LAYER-SCOPE: source is outside the admitted model: " + key);
            return unit;
        }

        public Map<String, String> annotationSources() {
            var result = new LinkedHashMap<String, String>();
            definitions.forEach((name, definition) -> result.put(name, definition.unit().header() + definition.type().annotationSource()));
            return Map.copyOf(result);
        }
    }

    private JavaLayerRules() { }

    public static Model from(JavaSourceContext context) {
        var facts = new LinkedHashMap<String, JavaSourceFacts>();
        for (var source : context.sources()) facts.put(source.relativePath().toString().replace('\\', '/'), source.facts());
        return model(facts, null);
    }

    /** Pure fixture/consumer data uses one syntax task; no files are executed or loaded. */
    public static Model from(Map<String, String> sources, Map<String, String> annotationSources) {
        if (sources.isEmpty()) throw new IllegalArgumentException("GOV-LAYER-SCOPE: required source inventory is empty");
        var snapshots = new LinkedHashMap<Path, String>();
        var sourcePaths = new LinkedHashMap<String, Path>();
        var annotationPaths = new LinkedHashMap<String, Path>();
        int ordinal = 0;
        for (var source : new java.util.TreeMap<>(sources).entrySet()) {
            Path file = Path.of("governance-model", "source-" + ordinal++ + ".java").toAbsolutePath().normalize();
            sourcePaths.put(source.getKey(), file); snapshots.put(file, source.getValue());
        }
        for (var annotation : new java.util.TreeMap<>(annotationSources).entrySet()) {
            Path file = Path.of("governance-model", "annotation-" + ordinal++ + ".java").toAbsolutePath().normalize();
            annotationPaths.put(annotation.getKey(), file); snapshots.put(file, annotation.getValue());
        }
        try (var parser = new JavaSourceParser()) {
            var units = parser.parseSources(snapshots);
            var parsed = new LinkedHashMap<Path, JavaSourceFacts>();
            for (var tree : units) {
                Path file = Path.of(tree.getSourceFile().toUri()).toAbsolutePath().normalize();
                parsed.put(file, JavaSourceFacts.fromParsed(snapshots.get(file), tree, parser.positions()));
            }
            var facts = new LinkedHashMap<String, JavaSourceFacts>();
            sourcePaths.forEach((key, file) -> facts.put(key, parsed.get(file)));
            var definitions = new LinkedHashMap<String, JavaTestDeclarations.Definition>();
            annotationPaths.forEach((name, file) -> definitions.put(name, annotation(name, parsed.get(file))));
            var model = model(facts, List.of());
            return new Model(model.facts(), model.units(), definitions);
        }
    }

    public static List<String> declaredAnnotations(String source, Map<String, String> annotations, Set<String> terminals) {
        return from(Map.of("subject", source), annotations).declaredAnnotations("subject", terminals);
    }

    public static boolean concreteExecutable(String source, ExecutionProfile profile) {
        return from(Map.of("subject", source), Map.of()).concreteExecutable("subject", profile);
    }

    private static Model model(Map<String, JavaSourceFacts> facts, Collection<JavaTestDeclarations.Unit> annotationUnits) {
        var units = new LinkedHashMap<String, JavaTestDeclarations.Unit>();
        facts.forEach((key, fact) -> units.put(key, JavaTestDeclarations.describe(fact, Set.of())));
        return new Model(facts, units, JavaTestDeclarations.annotations(annotationUnits == null ? units.values() : annotationUnits));
    }

    private static JavaTestDeclarations.Definition annotation(String name, JavaSourceFacts facts) {
        if (name == null || !javax.lang.model.SourceVersion.isName(name))
            throw new IllegalArgumentException("GOV-ANNOTATION-IDENTITY: an explicit Java annotation name is required: " + name);
        var unit = JavaTestDeclarations.describe(facts, Set.of());
        var declared = JavaTestDeclarations.annotations(List.of(unit));
        if (declared.containsKey(name)) return declared.get(name);
        String simple = name.substring(name.lastIndexOf('.') + 1);
        String owner = name.substring(0, Math.max(0, name.lastIndexOf('.')));
        var candidates = unit.types().stream().filter(type -> type.kind() == com.sun.source.tree.Tree.Kind.ANNOTATION_TYPE
                && type.name().equals(simple)).toList();
        boolean nestedFragment = owner.startsWith(unit.packageName() + ".") && unit.wildcards().contains(owner);
        if (candidates.size() != 1 || (!unit.packageName().isEmpty() && !nestedFragment))
            throw new IllegalArgumentException("GOV-ANNOTATION-IDENTITY: logical annotation " + name
                    + " does not match the declared annotation name/package: " + declared.keySet());
        String packageName = unit.packageName().isEmpty() ? owner : unit.packageName();
        var wildcards = new ArrayList<>(unit.wildcards());
        String header = unit.header();
        if (unit.packageName().isEmpty() && !packageName.isEmpty()) header = "package " + packageName + ";\n" + header;
        if (!owner.isEmpty() && !owner.equals(packageName)) {
            wildcards.add(owner);
            header += "import " + owner + ".*;\n";
        }
        return new JavaTestDeclarations.Definition(new JavaTestDeclarations.Unit(packageName, unit.imports(),
                wildcards, header, List.of(candidates.getFirst())), candidates.getFirst());
    }
}
