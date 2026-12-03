package atf.api.tests.governance.consumers;

import atf.governance.jvm.layers.JavaSourceReachability;
import atf.governance.jvm.layers.JavaLayerRules;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaTestDeclarations;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Consumer audit policy delegates annotation/type reachability to the shared syntax model. */
final class ConsumerAuditSourceGraph {
    private static final JavaSourceReachability.Profile POLICY = new JavaSourceReachability.Profile(
            Set.of("@AtfComponentTest"), Set.of("@AutoExComponentTest", "@ShopComponentTest"),
            Set.of("@Suite"), Set.of("org.junit.jupiter.api.Assertions"));

    static List<String> violations(Map<String, String> sources, Map<String, String> annotations) {
        return render(JavaSourceReachability.inspect(sources, annotations, POLICY));
    }

    /** Selected consumer files use their already admitted AST facts, including Unicode package syntax. */
    static List<String> violations(JavaLayerRules.Model model, List<String> sourceKeys) {
        var facts = new LinkedHashMap<String, JavaSourceFacts>();
        var units = new LinkedHashMap<String, JavaTestDeclarations.Unit>();
        for (String key : sourceKeys) {
            var unit = model.unit(key);
            String filename = Path.of(key).getFileName().toString();
            if (unit.types().isEmpty() && Set.of("package-info.java", "module-info.java").contains(filename)) continue;
            if (unit.types().size() != 1) throw new IllegalArgumentException(
                    "GOV-CONSUMER-SOURCE-OWNER: require one named top-level owner per consumer code file: " + key);
            String name = unit.types().getFirst().name();
            String owner = unit.packageName().isEmpty() ? name : unit.packageName() + '.' + name;
            if (units.putIfAbsent(owner, unit) != null) throw new IllegalArgumentException(
                    "GOV-CONSUMER-SOURCE-OWNER: duplicate declared consumer type: " + owner);
            facts.put(owner, model.facts().get(key));
        }
        if (units.isEmpty()) throw new IllegalArgumentException("GOV-CONSUMER-SOURCE-OWNER: required consumer type inventory is empty");
        return render(JavaSourceReachability.inspect(new JavaLayerRules.Model(facts, units, model.definitions()), POLICY));
    }

    private static List<String> render(List<JavaSourceReachability.Finding> findings) {
        return findings.stream().map(finding ->
                finding.kind() == JavaSourceReachability.Kind.MISSING_MARKER
                        ? finding.root() + " needs its consumer reporting marker"
                        : finding.root() + " reaches unaudited assertions in " + finding.type()).toList();
    }
}
