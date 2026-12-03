package atf.api.tests.governance.consumers;

import atf.testkit.AtfComponentTest;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.layers.JavaLayerRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class ConsumerAuditSourceGraphTest {
    private static final Map<String, String> ANNOTATIONS = Map.of(
            "fixture.Alias", "package fixture;\n@ShopComponentTest\npublic @interface Alias {}",
            "fixture.ShopComponentTest", "package fixture;\n@AtfComponentTest\npublic @interface ShopComponentTest {}");
    @Test void documentationCannotExcludeAnExecutableClassFromTheAudit() {
        var sources = Map.of("fixture.Component", """
                package fixture;
                // @Suite abstract class Example {}
                /* @interface Example {} */
                @Alias
                class Component {
                    String example = "@Suite @interface abstract class Example";
                    @Suite static class NestedSuite { }
                    abstract static class NestedAbstract { }
                    @interface NestedAnnotation { }
                    @Test void test() { org.junit.jupiter.api.Assertions.assertTrue(true); }
                }
                """);
        assertFalse(ConsumerAuditSourceGraph.violations(sources, ANNOTATIONS).isEmpty());
        var fakeMarker = Map.of("fixture.Component", """
                package fixture;
                // @Alias
                @AtfComponentTest
                class Component { @Test void test() {} }
                """);
        assertTrue(ConsumerAuditSourceGraph.violations(fakeMarker, ANNOTATIONS).stream()
                .anyMatch(violation -> violation.contains("reporting marker")));
    }

    @Test void rejectsRawAssertionsThroughAnAliasAndAnImportedHelper() {
        var sources = Map.of("fixture.Component", """
                package fixture;
                @Alias
                class Component {
                    @Test void check() { Helper.check(); }
                }
                """, "fixture.Helper", "package fixture; class Helper { void check() { org.junit.jupiter.api.Assertions.assertTrue(true); } }");
        assertTrue(ConsumerAuditSourceGraph.violations(sources, ANNOTATIONS).stream()
                .anyMatch(violation -> violation.contains("fixture.Helper")));
    }

    @Test void followsInheritedComponentContractsAndIgnoresCommentExamples() {
        var sources = Map.of("fixture.Child", "package fixture; class Child extends Parent {}",
                "fixture.Parent", """
                package fixture;
                @Alias
                abstract class Parent {
                    // org.junit.jupiter.api.Assertions is not a call
                    @Test void check() { atf.testkit.assertions.AuditedAssertions.assertTrue(true); }
                }
                """);
        assertTrue(ConsumerAuditSourceGraph.violations(sources, ANNOTATIONS).isEmpty());
        var raw = Map.of("fixture.Child", sources.get("fixture.Child"), "fixture.Parent",
                sources.get("fixture.Parent").replace("atf.testkit.assertions.AuditedAssertions", "org.junit.jupiter.api.Assertions"));
        assertFalse(ConsumerAuditSourceGraph.violations(raw, ANNOTATIONS).isEmpty());
    }

    @Test void rawComponentMarkerStillRequiresItsConsumerReportingContract() {
        var source = Map.of("fixture.Bad", "package fixture;\n@AtfComponentTest\nclass Bad { @Test void test() {} }");
        assertTrue(ConsumerAuditSourceGraph.violations(source, Map.of()).stream()
                .anyMatch(violation -> violation.contains("reporting marker")));
    }

    @Test void followsImportedStaticHelperCalls() {
        var sources = Map.of("fixture.Component", """
                package fixture;
                import static fixture.Helper.check;
                @Alias
                class Component {
                    @Test void test() { check(); }
                }
                """, "fixture.Helper", "package fixture; class Helper { static void check() { org.junit.jupiter.api.Assertions.assertTrue(true); } }");
        assertFalse(ConsumerAuditSourceGraph.violations(sources, ANNOTATIONS).isEmpty());
    }

    @Test void followsHelpersImportedFromAnotherPackageIncludingWildcards() {
        for (String imported : java.util.List.of("other.Helper", "other.*")) {
            var sources = Map.of("fixture.Component", "package fixture;\nimport " + imported + ";\n"
                    + "@Alias class Component { @Test void test() { Helper.check(); } }",
                    "other.Helper", "package other; class Helper { static void check() { org.junit.jupiter.api.Assertions.assertTrue(true); } }");
            assertTrue(ConsumerAuditSourceGraph.violations(sources, ANNOTATIONS).stream()
                    .anyMatch(violation -> violation.contains("other.Helper")), imported);
        }
        var renamed = new java.util.HashMap<>(Map.of("fixture.Component", "package fixture; import other.Helper; @Alias class Component { @Test void test() { Helper.check(); } }",
                "unrelated.Helper", "package other; class Helper { static void check() { org.junit.jupiter.api.Assertions.assertTrue(true); } }"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> ConsumerAuditSourceGraph.violations(renamed, ANNOTATIONS)).getMessage().contains("GOV-REACHABILITY-OWNER"));
        renamed.put("other.Helper", renamed.remove("unrelated.Helper"));
        assertFalse(ConsumerAuditSourceGraph.violations(renamed, ANNOTATIONS).isEmpty());
        renamed.put("other.Helper", renamed.get("other.Helper").replace("org.junit.jupiter.api.Assertions", "atf.testkit.assertions.AuditedAssertions"));
        assertTrue(ConsumerAuditSourceGraph.violations(renamed, ANNOTATIONS).isEmpty());
    }

    @Test void typedConsumerInventoryCannotHideAHelperWithUnicodePackageSyntax(@TempDir Path root) throws Exception {
        Path component = root.resolve("Component.java");
        Path helper = root.resolve("Helper.java");
        Files.writeString(component, """
                package fixture;
                import other.Helper;
                @AtfComponentTest @ShopComponentTest
                class Component { @Test void test() { Helper.check(); } }
                """);
        String helperSource = "p" + "\\" + "u0061ckage other; class Helper { static void check() { "
                + "org.junit.jupiter.api.Assertions.assertTrue(true); } }";
        Files.writeString(helper, helperSource);
        var files = List.of(component, helper);
        try (var context = JavaSourceContext.analyze(root, files)) {
            var model = JavaLayerRules.from(context);
            var keys = files.stream().map(file -> context.source(file).relativePath().toString()
                    .replace(java.io.File.separatorChar, '/')).toList();
            assertTrue(ConsumerAuditSourceGraph.violations(model, keys).stream()
                    .anyMatch(violation -> violation.contains("other.Helper")));
            assertTrue(assertThrows(IllegalArgumentException.class,
                    () -> ConsumerAuditSourceGraph.violations(model, List.of())).getMessage()
                    .contains("GOV-CONSUMER-SOURCE-OWNER"));
            assertEquals(1, context.taskCount());
        }
        Files.writeString(helper, helperSource.replace("org.junit.jupiter.api.Assertions",
                "atf.testkit.assertions.AuditedAssertions"));
        try (var context = JavaSourceContext.analyze(root, files)) {
            var model = JavaLayerRules.from(context);
            var keys = files.stream().map(file -> context.source(file).relativePath().toString()
                    .replace(java.io.File.separatorChar, '/')).toList();
            assertTrue(ConsumerAuditSourceGraph.violations(model, keys).isEmpty());
            assertEquals(1, context.taskCount());
        }
    }
}
