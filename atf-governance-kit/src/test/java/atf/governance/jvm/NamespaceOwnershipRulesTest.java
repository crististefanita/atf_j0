package atf.governance.jvm;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.NamespaceOwnershipRules;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NamespaceOwnershipRulesTest {
    @Test void importsQualifiedReferencesAndRepairsKeepTheirOwnerAndSourceLine() {
        var rule = new NamespaceOwnershipRules.Rule("VENDOR", List.of("vendor.sdk"), Set.of(),
                List.of(new NamespaceOwnershipRules.Allowance("vendor.sdk", Set.of("adapter"), Set.of())));
        for (String source : List.of("package example;\n\nimport vendor.sdk.Engine; class Probe {}",
                "package example;\n\nclass Probe { vendor.sdk.Engine engine; }")) {
            var facts = JavaSourceFacts.parse(source);
            var findings = NamespaceOwnershipRules.inspect(facts, "app", "test", List.of(rule));
            assertEquals(1, findings.size()); assertEquals(3, findings.getFirst().line());
            assertTrue(NamespaceOwnershipRules.inspect(facts, "adapter", "main", List.of(rule)).isEmpty());
        }
        assertTrue(NamespaceOwnershipRules.inspect(JavaSourceFacts.parse(
                "package example; class Probe { String note = \"vendor.sdk.Engine\"; /* vendor.sdk.Engine */ }"), "app", "test", List.of(rule)).isEmpty());
    }

    @Test void narrowerAllowancesDoNotAdmitLegacyPrefixesOrProductionEngines() {
        var rule = new NamespaceOwnershipRules.Rule("RUNNER", List.of("test.framework"), Set.of("main"),
                List.of(new NamespaceOwnershipRules.Allowance("test.framework.api", Set.of("lifecycle"), Set.of("main"))));
        var api = JavaSourceFacts.parse("import test.framework.api.Test; class Probe {}");
        assertTrue(NamespaceOwnershipRules.inspect(api, "lifecycle", "main", List.of(rule)).isEmpty());
        assertEquals(1, NamespaceOwnershipRules.inspect(api, "app", "main", List.of(rule)).size());
        assertTrue(NamespaceOwnershipRules.inspect(api, "app", "test", List.of(rule)).isEmpty());
        var engine = JavaSourceFacts.parse("class Probe { test.framework.engine.Launcher launcher; }");
        assertEquals(1, NamespaceOwnershipRules.inspect(engine, "lifecycle", "main", List.of(rule)).size());
        var repaired = JavaSourceFacts.parse("class Probe { Object launcher; }");
        assertTrue(NamespaceOwnershipRules.inspect(repaired, "app", "main", List.of(rule)).isEmpty());
    }
}
