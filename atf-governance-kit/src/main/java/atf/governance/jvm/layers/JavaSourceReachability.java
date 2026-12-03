package atf.governance.jvm.layers;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.ParameterizedTypeTree;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Conservative source reachability over a shared syntax model; runtime audit authority remains with the consumer. */
public final class JavaSourceReachability {
    public enum Kind { MISSING_MARKER, FORBIDDEN_REFERENCE }
    public record Finding(Kind kind, String root, String type) { }
    public record Profile(Set<String> componentAnnotations, Set<String> requiredMarkers, Set<String> suiteAnnotations,
                          Set<String> forbiddenNamespaces) {
        public Profile {
            componentAnnotations = Set.copyOf(componentAnnotations); requiredMarkers = Set.copyOf(requiredMarkers);
            suiteAnnotations = Set.copyOf(suiteAnnotations); forbiddenNamespaces = Set.copyOf(forbiddenNamespaces);
            if (componentAnnotations.isEmpty() || requiredMarkers.isEmpty() || forbiddenNamespaces.isEmpty())
                throw new IllegalArgumentException("GOV-REACHABILITY-PROFILE: component, marker and forbidden-reference policies are required");
        }
    }
    private JavaSourceReachability() { }

    public static List<Finding> inspect(Map<String, String> sources, Map<String, String> annotations, Profile profile) {
        return inspect(JavaLayerRules.from(sources, annotations), profile);
    }

    public static List<Finding> inspect(JavaLayerRules.Model model, Profile profile) {
        // Logical graph identities are an admitted input, not a way to rename an offending helper out of reach.
        for (var entry : model.units().entrySet()) {
            var unit = entry.getValue();
            if (unit.types().isEmpty()) throw new IllegalArgumentException("GOV-REACHABILITY-OWNER: graph source has no primary declared type: " + entry.getKey());
            String name = unit.types().getFirst().name();
            String actual = unit.packageName().isEmpty() ? name : unit.packageName() + '.' + name;
            if (!entry.getKey().equals(actual)) throw new IllegalArgumentException("GOV-REACHABILITY-OWNER: graph key "
                    + entry.getKey() + " differs from declared source owner " + actual);
        }
        var findings = new ArrayList<Finding>();
        var graph = new HashMap<String, List<String>>();
        for (String root : new java.util.TreeSet<>(model.units().keySet())) {
            var unit = model.unit(root);
            if (unit.types().isEmpty() || !unit.types().getFirst().concrete()
                    || !model.declaredAnnotations(root, profile.suiteAnnotations()).isEmpty()) continue;
            var hierarchy = hierarchy(root, model, new HashSet<>());
            if (hierarchy.stream().noneMatch(type -> !model.declaredAnnotations(type, profile.componentAnnotations()).isEmpty())) continue;
            if (hierarchy.stream().noneMatch(type -> !model.declaredAnnotations(type, profile.requiredMarkers()).isEmpty()))
                findings.add(new Finding(Kind.MISSING_MARKER, root, root));
            var visited = new HashSet<String>();
            for (String type : hierarchy) inspect(type, root, model, profile, graph, visited, findings);
        }
        return List.copyOf(findings);
    }

    private static List<String> hierarchy(String type, JavaLayerRules.Model model, Set<String> seen) {
        if (!seen.add(type)) return List.of();
        var result = new ArrayList<String>();
        result.add(type);
        var tree = model.facts().get(type).tree();
        ClassTree declaration = tree.getTypeDecls().stream().filter(ClassTree.class::isInstance).map(ClassTree.class::cast).findFirst().orElse(null);
        if (declaration != null && declaration.getExtendsClause() != null) {
            var parent = declaration.getExtendsClause();
            String name = parent instanceof ParameterizedTypeTree parameterized ? parameterized.getType().toString() : parent.toString();
            String resolved = resolve(name, type, model);
            if (resolved != null) result.addAll(hierarchy(resolved, model, seen));
        }
        return List.copyOf(result);
    }

    private static void inspect(String type, String root, JavaLayerRules.Model model, Profile profile,
                                Map<String, List<String>> graph, Set<String> seen, List<Finding> findings) {
        if (!seen.add(type)) return;
        var facts = model.facts().get(type);
        if (profile.forbiddenNamespaces().stream().anyMatch(facts::containsNamespace))
            findings.add(new Finding(Kind.FORBIDDEN_REFERENCE, root, type));
        for (String candidate : graph.computeIfAbsent(type, key -> references(key, model)))
            inspect(candidate, root, model, profile, graph, seen, findings);
    }

    private static List<String> references(String type, JavaLayerRules.Model model) {
        var facts = model.facts().get(type);
        var names = new LinkedHashSet<String>();
        new TreeScanner<Void, Void>() {
            @Override public Void visitImport(ImportTree node, Void ignored) { return null; }
            @Override public Void visitIdentifier(IdentifierTree node, Void ignored) { names.add(node.getName().toString()); return null; }
            @Override public Void visitMemberSelect(MemberSelectTree node, Void ignored) {
                if (node.getIdentifier().contentEquals("class")) return null;
                names.add(node.toString());
                return super.visitMemberSelect(node, ignored);
            }
        }.scan(facts.tree(), null);
        var references = new ArrayList<String>();
        for (String candidate : new java.util.TreeSet<>(model.units().keySet())) {
            if (candidate.equals(type)) continue;
            String simple = candidate.substring(candidate.lastIndexOf('.') + 1);
            boolean qualified = names.stream().anyMatch(name -> name.equals(candidate) || name.startsWith(candidate + '.'));
            boolean simpleReference = names.contains(simple) && candidate.equals(resolve(simple, type, model));
            boolean staticImport = facts.importFacts().stream().anyMatch(item -> item.isStatic() && item.qualifiedName().startsWith(candidate + '.'));
            if (qualified || simpleReference || staticImport) references.add(candidate);
        }
        return List.copyOf(references);
    }

    private static String resolve(String name, String owner, JavaLayerRules.Model model) {
        if (model.units().containsKey(name)) return name;
        String resolved = model.unit(owner).qualified(name, model.units());
        return model.units().containsKey(resolved) ? resolved : null;
    }
}
