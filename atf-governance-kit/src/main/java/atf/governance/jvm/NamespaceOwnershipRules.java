package atf.governance.jvm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/** Namespace authority applies equally to imports and qualified source references. */
public final class NamespaceOwnershipRules {
    public record Allowance(String prefix, Set<String> modules, Set<String> sourceSets) {
        public Allowance { modules = Set.copyOf(modules); sourceSets = Set.copyOf(sourceSets); requirePrefix(prefix); }
    }
    public record Rule(String id, List<String> prefixes, Set<String> sourceSets, List<Allowance> allowances) {
        public Rule {
            prefixes = List.copyOf(prefixes); sourceSets = Set.copyOf(sourceSets); allowances = List.copyOf(allowances);
            if (id.isBlank() || prefixes.isEmpty()) throw new IllegalArgumentException("GOV-NAMESPACE-PROFILE: explicit rule identity and prefixes required");
            prefixes.forEach(NamespaceOwnershipRules::requirePrefix);
        }
    }
    public record Finding(String rule, String prefix, String reference, long line) { }
    private record Reference(String name, long line) { }

    private NamespaceOwnershipRules() { }

    public static List<Finding> inspect(JavaSourceFacts facts, String module, String sourceSet, List<Rule> rules) {
        var candidates = new LinkedHashMap<String, Reference>();
        for (var imported : facts.importFacts()) {
            var reference = new Reference(imported.qualifiedName(), imported.line());
            candidates.putIfAbsent(reference.name() + ':' + reference.line(), reference);
        }
        for (var reference : facts.references()) if (reference.name().matches(".*\\.[A-Z][\\w$]*(?:\\..*)?"))
            candidates.putIfAbsent(reference.name() + ':' + reference.line(), new Reference(reference.name(), reference.line()));
        var findings = new ArrayList<Finding>();
        for (var rule : rules) {
            if (!rule.sourceSets().isEmpty() && !rule.sourceSets().contains(sourceSet)) continue;
            for (var reference : candidates.values()) {
                String prefix = rule.prefixes().stream().filter(value -> within(reference.name(), value)).findFirst().orElse(null);
                if (prefix == null || rule.allowances().stream().anyMatch(allowance -> within(reference.name(), allowance.prefix())
                        && (allowance.modules().isEmpty() || allowance.modules().contains(module))
                        && (allowance.sourceSets().isEmpty() || allowance.sourceSets().contains(sourceSet)))) continue;
                findings.add(new Finding(rule.id(), prefix, reference.name(), reference.line()));
                break;
            }
        }
        return List.copyOf(findings);
    }

    private static boolean within(String name, String prefix) { return name.equals(prefix) || name.startsWith(prefix + '.'); }

    private static void requirePrefix(String prefix) {
        if (prefix == null || !prefix.matches("[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*"))
            throw new IllegalArgumentException("GOV-NAMESPACE-PROFILE: use explicit namespace prefixes, not patterns");
    }
}
