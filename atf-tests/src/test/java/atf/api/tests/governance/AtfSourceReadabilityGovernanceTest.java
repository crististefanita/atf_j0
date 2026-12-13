package atf.api.tests.governance;

import atf.api.tests.governance.distribution.ReportingHarnessOwnership;
import atf.api.tests.governance.layers.AtfJavaSourceInventory;
import atf.core.config.module.AtfModuleIds;
import atf.core.files.AtfJavaSourceReferences;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceRules;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Keeps source imports and reporting call sites readable across declared Maven layouts. */
@AtfComponentTest
public class AtfSourceReadabilityGovernanceTest {
    private static final Set<String> REVIEWED_ADAPTERS = Set.of(
            "atf/reporting/support/CoreReportPortsAdapter.java",
            "atf/ui/tests/extent/support/audit/ReportAuditContext.java",
            "atf/ui/tests/extent/support/audit/ReportUiActionAdapters.java");

    @Test
    void reportingTestsDoNotUseFullyQualifiedAtfInvocationsInExpressions() throws Exception {
        Path root = locateProjectRoot();
        ReportingHarnessOwnership.read(root).inspect(() -> {
            var violations = reportingViolations(root);
            assertTrue(violations.isEmpty(), () -> "Use normal or static imports for ATF invocations: " + violations);
        });
    }

    @Test
    void projectJavaSourcesDoNotRepeatTheSameImport() throws Exception {
        var violations = duplicateImports(locateProjectRoot());
        assertTrue(violations.isEmpty(), () -> "Remove duplicate imports before promotion: " + violations);
    }

    @Test
    void sourceInventoryIncludesBothShopLayoutsDefaultsAndOverlappingRoots(@TempDir Path root) throws Exception {
        source(root, "shop/pom.xml", """
                <project><build><sourceDirectory>src/main</sourceDirectory>
                <testSourceDirectory>src/test</testSourceDirectory></build></project>
                """);
        source(root, "standard/pom.xml", "<project><!-- <sourceDirectory>ignored</sourceDirectory> --></project>");
        source(root, "overlap/pom.xml", """
                <project><build><sourceDirectory>src</sourceDirectory>
                <testSourceDirectory>src/test</testSourceDirectory></build></project>
                """);
        var expected = new HashSet<Path>();
        for (String relative : List.of("shop/src/main/A.java", "shop/src/test/B.java",
                "standard/src/main/java/C.java", "standard/src/test/java/D.java", "overlap/src/test/E.java",
                "shop/src/main/target/Generated.java")) {
            expected.add(source(root, relative, "import java.util.List;\nimport java . util . List;\nclass Example {}"));
        }
        Path valid = source(root, "shop/src/main/Valid.java", """
                // import java.util.List;
                class Valid { String example = "import java.util.List; import java.util.List;"; }
                """);
        source(root, "shop/target/src/main/java/Generated.java", "import a.B;\nimport a.B;");
        source(root, "shop/unrelated/Outside.java", "import a.B;\nimport a.B;");
        assertEquals(expected.size(), duplicateImports(root).size());
        expected.add(valid);
        assertEquals(expected, Set.copyOf(AtfJavaSourceInventory.allSources(root)));
    }

    @Test
    void sourceInventoryRejectsEscapingAndEmptyConfiguredRoots(@TempDir Path root) throws Exception {
        Path pom = source(root, "module/pom.xml", """
                <project><build><sourceDirectory>../outside</sourceDirectory></build></project>
                """);
        assertTrue(assertThrows(IOException.class, () -> AtfJavaSourceInventory.allSources(root))
                .getMessage().contains("sourceDirectory"));
        Files.writeString(pom, "<project><build><sourceDirectory> </sourceDirectory></build></project>");
        assertTrue(assertThrows(IOException.class, () -> AtfJavaSourceInventory.allSources(root))
                .getMessage().contains("Empty sourceDirectory"));
    }

    @Test
    void qualifiedCallsIncludeCurrentLegacyConstructorsAndMultilineButExcludeExamples() {
        String sample = """
                atf.api.Legacy.run();
                new atf.reporting.contract.Sample();
                atf /* split */ .
                    reporting.contract.Sample.run
                    ();
                // atf.ui.Example.run();
                /* new atf.core.Example(); */
                String example = "atf.validation.Example.run()";
                import atf.reporting.contract.Imported;
                import static atf.reporting.contract.Imported.run;
                Imported.run();
                run();
                """;
        assertEquals(3, JavaSourceRules.fullyQualifiedInvocationOffsets(sample, "atf").size());
    }

    @Test
    void reportingBoundaryPreservesReviewedAdaptersAndIgnoresGeneratedOutput(@TempDir Path root) throws Exception {
        source(root, "atf-reporting-tests/pom.xml", "<project/>");
        for (String adapter : REVIEWED_ADAPTERS) {
            source(root, "atf-reporting-tests/src/test/java/" + adapter, "atf.reporting.Sample.run();");
        }
        source(root, "atf-reporting-tests/src/test/java/example/Bad.java", "new atf.reporting.Sample();");
        source(root, "atf-reporting-tests/target/generated-tests/Generated.java", "atf.reporting.Sample.run();");
        source(root, "other/pom.xml", "<project/>");
        source(root, "other/src/test/java/Business.java", "atf.reporting.Sample.run();");
        var violations = reportingViolations(root);
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().replace('\\', '/').equals("example/Bad.java:1"));
    }

    @Test
    void reportingBoundaryRequiresAuthoredTestSources(@TempDir Path root) throws Exception {
        source(root, "atf-reporting-tests/pom.xml", "<project/>");
        source(root, "atf-reporting-tests/src/main/java/Producer.java", "class Producer {}");
        source(root, "atf-reporting-tests/target/generated-tests/Generated.java", "class Generated {}");
        IOException empty = assertThrows(IOException.class, () -> reportingViolations(root));
        assertTrue(empty.getMessage().contains("SOURCE-INVENTORY-EMPTY"));
        assertTrue(empty.getMessage().contains("atf-reporting-tests"));

        source(root, "atf-reporting-tests/src/test/java/RealTest.java", "class RealTest {}");
        assertEquals(List.of(), reportingViolations(root));
    }

    @Test
    void legalOutputNamedPackagesRemainCompiledAndVisibleToTheGuard(@TempDir Path root) throws Exception {
        source(root, "module/pom.xml", "<project/>");
        var expected = new HashSet<Path>();
        for (String relative : List.of("src/main/java/legal/Ordinary.java", "src/main/java/legal/target/Hidden.java",
                "src/test/java/legal/OrdinaryTest.java", "src/test/java/legal/artifacts/HiddenTest.java")) {
            String packageName = relative.contains("/target/") ? "legal.target"
                    : relative.contains("/artifacts/") ? "legal.artifacts" : "legal";
            String name = Path.of(relative).getFileName().toString().replace(".java", "");
            expected.add(source(root, "module/" + relative, "package " + packageName
                    + ";\nimport java.util.List;\nimport java . util . List;\npublic class " + name + " {}"));
        }
        Path output = Files.createDirectories(root.resolve("module/target/classes"));
        var arguments = new ArrayList<String>(List.of("-d", output.toString()));
        expected.stream().sorted().map(Path::toString).forEach(arguments::add);
        assertEquals(0, javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null, arguments.toArray(String[]::new)),
                "Every expected source is independently compilable, including legal target/artifacts packages");
        source(root, "module/target/generated/Outside.java", "import a.B;\nimport a.B;");
        source(root, "module/artifacts/stale/pom.xml", "not XML and not a module");
        assertEquals(expected, Set.copyOf(AtfJavaSourceInventory.allSources(root)));
        assertEquals(4, duplicateImports(root).size(), "Each compiled source carries a violation detected by the real guard");
    }

    private static List<String> reportingViolations(Path project) throws Exception {
        Path module = project.resolve(AtfModuleIds.REPORTING_TESTS);
        Path sourceRoot = module.resolve("src/test/java");
        var violations = new ArrayList<String>();
        for (Path file : AtfJavaSourceInventory.requireTestSources(module)) inspect(file, sourceRoot, violations);
        return violations;
    }

    private static List<String> duplicateImports(Path project) throws Exception {
        var violations = new ArrayList<String>();
        try (var analysis = JavaSourceContext.analyze(project, AtfJavaSourceInventory.requireAllSources(project))) {
            for (var source : analysis.sources()) {
                var duplicates = JavaSourceRules.duplicateImports(source.facts());
                if (!duplicates.isEmpty()) violations.add(source.relativePath() + " -> " + duplicates);
            }
        }
        return violations;
    }

    private static void inspect(Path path, Path sourceRoot, List<String> violations) {
        try {
            if (REVIEWED_ADAPTERS.contains(sourceRoot.relativize(path).toString().replace('\\', '/'))) return;
            String source = Files.readString(path);
            String code = AtfJavaSourceReferences.codeOnly(source);
            for (int offset : JavaSourceRules.fullyQualifiedInvocationOffsets(source, "atf")) {
                long line = 1 + code.substring(0, offset).chars().filter(value -> value == '\n').count();
                violations.add(sourceRoot.relativize(path) + ":" + line);
            }
        } catch (Exception error) {
            violations.add("cannot read " + sourceRoot.relativize(path) + ": " + error.getMessage());
        }
    }

    private static Path source(Path root, String relative, String contents) throws Exception {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, contents);
        return file;
    }
}

