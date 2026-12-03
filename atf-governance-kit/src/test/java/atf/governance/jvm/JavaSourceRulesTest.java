package atf.governance.jvm;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaSourceRulesTest {
    @Test
    void explicitInvocationFragmentsRetainBoundariesAndDoNotRequireACompilationUnit() {
        String source = "new atf.reporting.Sample(); // atf.fake.example()\nString literal=\"atf.fake.example()\";";
        assertEquals(List.of(4), JavaSourceRules.fullyQualifiedInvocationOffsets(source, "atf"));
        assertEquals(List.of(), JavaSourceRules.fullyQualifiedInvocationOffsets("xatf.reporting.Sample(); atf.reporting.Sample value;", "atf"));
        assertEquals(List.of(0), JavaSourceRules.fullyQualifiedInvocationOffsets("atf . reporting . Sample();", "atf"));
    }

    @Test
    void canonicalImportsRetainStaticIdentityAndIgnoreLiteralExamples() {
        String source = "import sample.Type; import sample.Type; import static sample.Type.member; import static sample.Type.member;\n"
                + "class C { String example=\"import sample.Type;\"; /* import sample.Type; */ }";
        var facts = JavaSourceFacts.parse(source);
        assertEquals(List.of("sample.Type", "static sample.Type.member"), JavaSourceRules.duplicateImports(facts));
        assertEquals(List.of(), JavaSourceRules.duplicateImports(JavaSourceFacts.parse(
                "import sample.Type; import static sample.Type.member; class C {}")));
    }

    @Test
    void sourceBoundariesIgnoreExamplesButRetainActualQualifiedReferences() {
        String source = "package sample; /* org.junit.fake */ class C { String text=\"org.junit.fake\"; org.junit.Test leaked; }";
        var result = JavaSourceRules.observe(JavaSourceFacts.parse(source), "different", List.of("org.junit", "org.junitx"));
        assertFalse(result.packageMatches());
        assertEquals(List.of("org.junit"), result.forbiddenReferences());
        var repaired = JavaSourceRules.observe(JavaSourceFacts.parse(source.replace("org.junit.Test leaked;", "String neutral;")),
                "sample", List.of("org.junit"));
        assertTrue(repaired.packageMatches());
        assertEquals(List.of(), repaired.forbiddenReferences());
    }

    @Test
    void declaredPackageMatchesExactSourceRootRelativeDirectorySegments() {
        var source = JavaSourceFacts.parse("package sample.ui; class C {}");
        assertTrue(JavaSourceRules.matchesPackageDirectory(source, Path.of("sample", "ui", "C.java")));
        assertFalse(JavaSourceRules.matchesPackageDirectory(source, Path.of("sample.ui", "C.java")));
        assertFalse(JavaSourceRules.matchesPackageDirectory(source, Path.of("Sample", "ui", "C.java")));
        assertFalse(JavaSourceRules.matchesPackageDirectory(source, Path.of("C.java")));
        assertThrows(IllegalArgumentException.class,
                () -> JavaSourceRules.matchesPackageDirectory(source, Path.of("..", "sample", "ui", "C.java")));
        assertThrows(IllegalArgumentException.class,
                () -> JavaSourceRules.matchesPackageDirectory(source, Path.of("sample", "..", "C.java")));
        assertThrows(IllegalArgumentException.class,
                () -> JavaSourceRules.matchesPackageDirectory(source, Path.of("C.txt")));
        assertTrue(JavaSourceRules.matchesPackageDirectory(JavaSourceFacts.parse("class C {}"), Path.of("C.java")));
    }

    @Test
    void exactMethodAndTypeBudgetsUsePhysicalLinesAndIgnoreBodylessMethods() {
        String method100 = "class C {\n void work() {\n" + " // owned line\n".repeat(98) + " }\n}";
        assertEquals(List.of(), JavaSourceRules.spanBudgets(JavaSourceFacts.parse(method100), method100, 100, 1000));
        String method101 = method100.replaceFirst(" // owned line\n", " // owned line\n\n");
        assertEquals(101, JavaSourceRules.spanBudgets(JavaSourceFacts.parse(method101), method101, 100, 1000).stream()
                .filter(value -> value.kind().equals("METHOD")).findFirst().orElseThrow().lines());
        String type320 = "class C {\n" + " // owned line\n".repeat(318) + "}";
        assertEquals(List.of(), JavaSourceRules.spanBudgets(JavaSourceFacts.parse(type320), type320, 100, 320));
        String type321 = type320.replaceFirst("\\n", "\n\n");
        assertEquals(321, JavaSourceRules.spanBudgets(JavaSourceFacts.parse(type321), type321, 100, 320).getFirst().lines());
        String bodyless = "interface C {\n @Anno({\n" + " \"literal\",\n".repeat(110) + " \"last\"}) void work();\n}";
        assertEquals(List.of(), JavaSourceRules.spanBudgets(JavaSourceFacts.parse(bodyless), bodyless, 100, 1000));
    }

    @Test
    void characterPolicyUsesLiteralMaskedSourceAndPhysicalUtf16Locations() {
        String source = "class C { String text=\"ă🧭\";\r\n // ă\r\n}";
        var result = JavaSourceRules.forbiddenCharacters(JavaSourceFacts.parse(source).literalMasked(), point -> point == 'ă');
        assertEquals(List.of(new JavaSourceRules.CharacterFinding('ă', 2, 5)), result);
        assertEquals(List.of(), JavaSourceRules.forbiddenCharacters("class C {}", point -> point > 127));
    }

    @Test
    void invocationFactsComeFromRealCallsAndRetainTheReceiverAndArguments() {
        String source = "class C { Object run() { String note=\"fake.toList()\"; /* fake.toList() */ return values.stream().toList(); } }";
        var calls = JavaSourceRules.methodInvocations(JavaSourceFacts.parse(source));
        assertEquals(2, calls.size());
        assertTrue(calls.stream().anyMatch(call -> call.name().equals("toList") && call.receiver().equals("values.stream()") && call.arguments() == 0));
        assertFalse(calls.stream().anyMatch(call -> call.receiver().equals("fake")));
    }
}
