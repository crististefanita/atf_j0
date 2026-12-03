package atf.governance.jvm.layers;

import atf.governance.jvm.JavaSourceContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class JavaLayerRulesTest {
    private static final JavaLayerRules.ExecutionProfile EXECUTION = new JavaLayerRules.ExecutionProfile(
            Set.of("Suite"), Set.of("Test"), "Nested");
    private static final Map<String, String> ANNOTATIONS = Map.of(
            "example.Owner", "package example; @Component public @interface Owner {}",
            "example.Component", "package example; @UnitComponent public @interface Component {}");
    private static final JavaSourceReachability.Profile POLICY = new JavaSourceReachability.Profile(
            Set.of("@UnitComponent"), Set.of("@Owner"), Set.of("@Suite"), Set.of("unobserved.Assert"));

    @Test void composedLayersTerminateCyclesAndDoNotReadNestedFixtureAnnotations() {
        var annotations = Map.of("example.Wrapper", "package example; @UnitComponent public @interface Wrapper {}",
                "example.Loop", "package example; @Loop public @interface Loop {}");
        assertEquals(List.of("@UnitComponent"), JavaLayerRules.declaredAnnotations(
                "package example; @Wrapper class Subject { @Other static class Fixture {} }", annotations, Set.of("@UnitComponent", "@Other")));
        assertTrue(JavaLayerRules.declaredAnnotations("package example; @Loop class Subject {}", annotations, Set.of("@UnitComponent")).isEmpty());
        assertEquals(List.of("@Other", "@UnitComponent"), JavaLayerRules.declaredAnnotations(
                "package example; @Other @Wrapper class Subject {}", annotations, Set.of("@UnitComponent", "@Other")));
    }

    @Test void executableFactsIgnoreCommentsLiteralsAndAbstractOwnersThenAcceptRepair() {
        String example = "class Subject { String example = \"@Test void check() {}\"; /* @Test */ }";
        assertFalse(JavaLayerRules.concreteExecutable(example, EXECUTION));
        assertFalse(JavaLayerRules.concreteExecutable("abstract class Subject { @Test void check() {} }", EXECUTION));
        assertTrue(JavaLayerRules.concreteExecutable("class Subject { @Test void check() {} }", EXECUTION));
        assertTrue(JavaLayerRules.concreteExecutable("@Suite class Subject {}", EXECUTION));
    }

    @Test void logicalAnnotationFragmentsRetainIdentityAndRejectNameOrPackageDrift() {
        String subject = "import fixture.Outer; @Outer class Subject {}";
        var fragments = Map.of("fixture.Outer", "import fixture.Inner; @Inner public @interface Outer {}",
                "fixture.Inner", "@UnitComponent public @interface Inner {}",
                "fixture.Loop", "import fixture.Loop; @Loop public @interface Loop {}");
        assertEquals(List.of("@UnitComponent"), JavaLayerRules.declaredAnnotations(subject, fragments, Set.of("@UnitComponent")));
        assertEquals(List.of("@Suite"), JavaLayerRules.declaredAnnotations("import fixture.Alias; @Alias class Subject {}",
                Map.of("fixture.Alias", "@Suite public @interface Alias {}"), Set.of("@Suite")));
        assertTrue(JavaLayerRules.declaredAnnotations("import fixture.Loop; @Loop class Subject {}", fragments,
                Set.of("@UnitComponent")).isEmpty());
        for (String invalid : List.of("@UnitComponent public @interface Different {}",
                "package other; @UnitComponent public @interface Inner {}",
                "package fixture; @UnitComponent public @interface Inner {}",
                "public class Inner {}")) {
            String key = invalid.startsWith("package fixture;") ? "fixture.wrong.Inner" : "fixture.Inner";
            assertTrue(assertThrows(IllegalArgumentException.class, () -> JavaLayerRules.declaredAnnotations(
                    subject, Map.of(key, invalid), Set.of("@UnitComponent"))).getMessage().contains("GOV-ANNOTATION-IDENTITY"));
        }
        assertEquals(List.of("@UnitComponent"), JavaLayerRules.declaredAnnotations(subject, fragments, Set.of("@UnitComponent")));
        var nested = JavaLayerRules.from(Map.of("holder", "package fixture; class Holder { @UnitComponent @interface Inner {} }"), Map.of());
        // Filesystem models are the authoritative producer of complete nested annotation identities.
        var described = atf.governance.jvm.JavaTestDeclarations.describe(nested.facts().get("holder"), Set.of());
        var definition = atf.governance.jvm.JavaTestDeclarations.annotations(List.of(described)).get("fixture.Holder.Inner");
        String fragment = definition.unit().header() + definition.type().annotationSource();
        assertEquals(List.of("@UnitComponent"), JavaLayerRules.declaredAnnotations(
                "import fixture.Holder.Inner; @Inner class Subject {}", Map.of("fixture.Holder.Inner", fragment), Set.of("@UnitComponent")));
    }

    @Test void admittedFilesystemFactsAndAnnotationSourcesReuseOneSyntaxTask(@TempDir Path root) throws Exception {
        Path first = Files.writeString(root.resolve("Marker.java"), "package example; @UnitComponent public @interface Marker {}");
        Path second = Files.writeString(root.resolve("Subject.java"), "package example; @Marker class Subject { @Test void check() {} }");
        try (var context = JavaSourceContext.analyze(root, List.of(first, second))) {
            var model = JavaLayerRules.from(context);
            assertEquals(1, context.taskCount());
            assertEquals(Set.of("example.Marker"), model.annotationSources().keySet());
            assertEquals(List.of("@UnitComponent"), model.declaredAnnotations("Subject.java", Set.of("@UnitComponent")));
            assertTrue(model.concreteExecutable("Subject.java", EXECUTION));
            assertThrows(IllegalArgumentException.class, () -> model.unit("unadmitted.java"));
        }
    }

    @Test void hierarchyImportsStaticHelpersAndCyclesPreserveForbiddenReachabilityUntilRepaired() {
        for (String imported : List.of("import helper.Helper;", "import helper.*;", "import static helper.Helper.check;")) {
            String invocation = imported.startsWith("import static") ? "check();" : "Helper.check();";
            var sources = Map.of("example.Subject", "package example; " + imported + " @Owner class Subject extends Parent { @Test void check() { " + invocation + " } }",
                    "example.Parent", "package example; @Owner abstract class Parent {}",
                    "helper.Helper", "package helper; class Helper { static void check() { unobserved.Assert.check(); } }");
            var findings = JavaSourceReachability.inspect(sources, ANNOTATIONS, POLICY);
            assertTrue(findings.stream().anyMatch(finding -> finding.kind() == JavaSourceReachability.Kind.FORBIDDEN_REFERENCE && finding.type().equals("helper.Helper")));
            var repaired = new java.util.HashMap<>(sources);
            repaired.put("helper.Helper", sources.get("helper.Helper").replace("unobserved.Assert", "audited.Assert"));
            assertTrue(JavaSourceReachability.inspect(repaired, ANNOTATIONS, POLICY).isEmpty());
        }
        var cycle = Map.of("example.First", "package example; @Owner class First extends Second {}",
                "example.Second", "package example; class Second extends First { void check() { unobserved.Assert.check(); } }");
        assertFalse(JavaSourceReachability.inspect(cycle, ANNOTATIONS, POLICY).isEmpty());
    }

    @Test void classLiteralsAndExamplesDoNotCreateExecutableReachabilityButRealCallsDo() {
        var sources = Map.of("example.Subject", "package example; @Owner class Subject { Class<?> example = Helper.class; String text = \"Helper.check()\"; }",
                "example.Helper", "package example; class Helper { static void check() { unobserved.Assert.check(); } }");
        assertTrue(JavaSourceReachability.inspect(sources, ANNOTATIONS, POLICY).isEmpty());
        var invalid = new java.util.HashMap<>(sources);
        invalid.put("example.Subject", sources.get("example.Subject").replace("Class<?> example = Helper.class;", "void actual() { Helper.check(); }"));
        assertFalse(JavaSourceReachability.inspect(invalid, ANNOTATIONS, POLICY).isEmpty());
        var renamed = new java.util.HashMap<>(invalid);
        renamed.put("different.Helper", renamed.remove("example.Helper"));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> JavaSourceReachability.inspect(renamed, ANNOTATIONS, POLICY)).getMessage().contains("GOV-REACHABILITY-OWNER"));
        renamed.put("example.Helper", renamed.remove("different.Helper"));
        assertFalse(JavaSourceReachability.inspect(renamed, ANNOTATIONS, POLICY).isEmpty());
        renamed.put("example.Helper", sources.get("example.Helper").replace("unobserved.Assert", "audited.Assert"));
        assertTrue(JavaSourceReachability.inspect(renamed, ANNOTATIONS, POLICY).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> JavaLayerRules.from(Map.of(), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> JavaLayerRules.from(Map.of("broken", "class Broken { void missing("), Map.of()));
    }
}
