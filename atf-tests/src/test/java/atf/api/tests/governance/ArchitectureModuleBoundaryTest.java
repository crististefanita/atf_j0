package atf.api.tests.governance;

import atf.api.tests.governance.distribution.ReportingHarnessOwnership;

import atf.core.config.module.AtfModuleIds;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceContext;
import atf.api.tests.governance.distribution.GovernanceDeployment;
import atf.api.tests.governance.distribution.ReportingGovernanceSurface;
import atf.api.tests.governance.distribution.core.CoreGovernanceSurface;
import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static atf.api.tests.governance.AtfGovernanceTestSupport.*;

/** Whole-ATF guard for source imports, Maven direction and process-state ownership. */
@AtfComponentTest
public class ArchitectureModuleBoundaryTest {
    @TempDir Path fixtureRoot;

    @Test
    void rejectsForbiddenNamespacesBeforeAndAfterSourceMoves() throws Exception {
        List<String> references = List.of(
                "import atf.reporting.Widget;", "import static atf.reporting.Widget.VALUE;",
                "import atf.reporting.*;", "package atf.reporting.misplaced;",
                "class Bad { atf.reporting.Widget value; }",
                "class Bad { Object value = atf . reporting . Widget.create(); }",
                "/* example only */ class Bad { atf.reporting.Widget real; }",
                "import " + "\\" + "u0061" + "tf.reporting.Widget;",
                "// example " + "\\" + "u000a" + " import atf.reporting.Widget;");
        for (String location : List.of("src/test/java/legacy/Example.java",
                "src/main/java/canonical/Example.java")) {
            Path file = fixtureRoot.resolve(location);
            Files.createDirectories(file.getParent());
            for (String source : references) {
                Files.writeString(file, source);
                var violations = new ArrayList<String>();
                assertNoForbidden(file.getParent(), List.of("atf.reporting"), violations);
                assertEquals(List.of(file + " contains atf.reporting"), violations, source);
            }
        }
    }

    @Test
    void permitsConfigurationAndDocumentationButNotAdjacentJavaReferences() throws Exception {
        Path file = fixtureRoot.resolve("Example.java");
        String source = "// import atf.reporting.Widget;\n/* atf.reporting.Widget */\n"
                + "class Good { String key = \"atf.reporting.extent.enabled\";"
                + " String escaped = \"" + "\\" + "u0061" + "tf.reporting.enabled\";"
                + " atf.reportingish.Widget allowed; }";
        Files.writeString(file, source);
        var violations = new ArrayList<String>();
        assertNoForbidden(fixtureRoot, List.of("atf.reporting"), violations);
        assertTrue(violations.isEmpty(), () -> violations.toString());
        Files.writeString(file, source + "\nclass Bad { atf.reporting.Widget actual; }");
        assertNoForbiddenReportingCore(fixtureRoot, List.of("atf.reporting"), violations);
        assertEquals(List.of(file + " contains atf.reporting"), violations);
    }
    @Test
    void rootPomExposesTheCanonicalReactorModuleCatalog() throws Exception {
        Path root = locateProjectRoot();
        var deployment = GovernanceDeployment.read(root);
        assertEquals(deployment.reportingSource() ? AtfModuleIds.REACTOR_MODULES : AtfModuleIds.REACTOR_MODULES.stream()
                        .filter(module -> !List.of(AtfModuleIds.REPORTING, AtfModuleIds.GOVERNANCE_KIT).contains(module))
                        .filter(module -> deployment.coreSource() || !module.equals(AtfModuleIds.CORE))
                        .filter(module -> !List.of(AtfModuleIds.CONSOLE, AtfModuleIds.MOCK, AtfModuleIds.TEST_KIT).contains(module) || deployment.sourceModules().contains(module))
                        .filter(module -> !List.of(AtfModuleIds.PRACTICE_SHOP, AtfModuleIds.AUTOMATION_EXERCISE).contains(module) || deployment.sourceModules().contains(module))
                        .filter(module -> !module.equals(AtfModuleIds.REPORTING_TESTS)
                                || deployment.sourceModules().contains(AtfModuleIds.REPORTING_TESTS)).toList(), deployment.sourceModules());
    }

    @Test
    void productionModulesDoNotImportForbiddenLayersOrMarkup() throws Exception {
        Path root = locateProjectRoot();
        var violations = new ArrayList<String>();
        for (AtfGovernanceRules.SourceRule rule : AtfGovernanceRules.PRODUCTION_SOURCE_RULES) {
            if (List.of(AtfModuleIds.PRACTICE_SHOP, AtfModuleIds.AUTOMATION_EXERCISE).contains(rule.module())
                    && !AtfGovernanceTestSupport.consumerDeclared(root, rule.module())) continue;
            if (rule.module().equals(AtfModuleIds.REPORTING) && !GovernanceDeployment.read(root).reportingSource())
                violations.addAll(ReportingGovernanceSurface.read(root).forbiddenReferences(rule.forbiddenTokens()));
            else if (rule.module().equals(AtfModuleIds.CORE) && !GovernanceDeployment.read(root).coreSource())
                violations.addAll(CoreGovernanceSurface.read(root).forbiddenReferences(rule.forbiddenTokens()));
            else if (List.of(AtfModuleIds.CONSOLE, AtfModuleIds.MOCK, AtfModuleIds.TEST_KIT).contains(rule.module())
                    && !GovernanceDeployment.read(root).sourceModules().contains(rule.module()))
                violations.addAll(new atf.libraries.PlatformLibrarySurface(root, rule.module().substring(4)).forbiddenReferences(rule.forbiddenTokens()));
            else assertNoForbidden(moduleSource(root, rule.module(), false), rule.forbiddenTokens(), violations);
        }
        assertTrue(violations.isEmpty(), () -> "Architecture boundary violations: " + violations);
    }

    @Test
    void modulePomsKeepRendererNeutralDependencyDirection() throws Exception {
        Path root = locateProjectRoot();
        assertAll(AtfGovernanceRules.MODULE_DEPENDENCY_RULES.stream()
                .map(rule -> () -> {
                    if (rule.required()) {
                        assertDependencyPresent(root, rule.module(), rule.dependency());
                    } else if (rule.module().equals(AtfModuleIds.REPORTING)) {
                        assertProductionDependencyAbsent(root, rule.module(), rule.dependency());
                    } else {
                        assertDependencyAbsent(root, rule.module(), rule.dependency());
                    }
                }));
    }

    @Test
    void dependencyAssertionsRequireRealDirectEdgesAndIgnoreCommentedScopes() throws Exception {
        Path module = Files.createDirectories(fixtureRoot.resolve("fixture"));
        Path pom = module.resolve("pom.xml");
        String edge = "<dependency><groupId> atf.api </groupId><artifactId>atf-core</artifactId>%s</dependency>";
        Files.writeString(pom, "<project><!--" + edge.formatted("<scope>test</scope>") + "--></project>");
        assertThrows(AssertionError.class,
                () -> assertDependencyPresent(fixtureRoot, "fixture", "atf-core"));
        assertDependencyAbsent(fixtureRoot, "fixture", "atf-core");
        Files.writeString(pom, "<project><dependencies>" + edge.formatted("<!--<scope>test</scope>-->") + "</dependencies></project>");
        assertThrows(AssertionError.class,
                () -> assertProductionDependencyAbsent(fixtureRoot, "fixture", "atf-core"));
        assertThrows(AssertionError.class,
                () -> assertAllAtfDependenciesAreTestScoped(fixtureRoot, "fixture"));
        Files.writeString(pom, "<project><dependencies>" + edge.formatted("<scope> test </scope>") + "</dependencies></project>");
        assertDependencyPresent(fixtureRoot, "fixture", "atf-core");
        assertDependencyScope(fixtureRoot, "fixture", "atf-core", "test");
        assertAllAtfDependenciesAreTestScoped(fixtureRoot, "fixture");
    }

    @Test
    void reportingProductionCodeDoesNotReachIntoExecutionOrBusinessValidation() throws Exception {
        Path root = locateProjectRoot();
        var violations = new ArrayList<String>();
        if (GovernanceDeployment.read(root).reportingSource())
            assertNoForbiddenReportingCore(moduleSource(root, AtfModuleIds.REPORTING, false),
                    AtfGovernanceRules.REPORTING_FORBIDDEN_PRODUCTION_PACKAGES, violations);
        else violations.addAll(ReportingGovernanceSurface.read(root).forbiddenReferences(
                AtfGovernanceRules.REPORTING_FORBIDDEN_PRODUCTION_PACKAGES));
        var console = new atf.libraries.PlatformLibrarySurface(root, "console");
        if (console.source()) assertNoForbidden(moduleSource(root, AtfModuleIds.CONSOLE, false), List.of("atf.reporting", "com.aventstack"), violations);
        else violations.addAll(console.forbiddenReferences(List.of("atf.reporting", "com.aventstack")));
        assertTrue(violations.isEmpty(), () -> "Reporting boundary violations: " + violations);
    }

    @Test
    void concreteExecutionFixtureIsTestOnlyAndGenericExecutionIsCoreOwned() throws Exception {
        Path root = locateProjectRoot();
        assertTrue(Files.notExists(root.resolve("atf-execution")),
                "the retired concrete atf-execution module must not return");
        assertTrue(CoreGovernanceSurface.read(root).owns(root.resolve(
                        "atf-core/src/main/java/atf/core/lifecycle/CleanupRegistry.java")),
                "generic lifecycle cleanup belongs to core");
        ReportingHarnessOwnership.read(root).requireFile(root.resolve(
                "atf-reporting-tests/src/test/java/atf/reporting/api/execution/ApiModule.java"));
    }

    @Test
    void everyAtfDependencyDeclaredByReportingIsTestOnly() throws Exception {
        Path root = locateProjectRoot();
        assertNoAtfDependencies(root, AtfModuleIds.REPORTING);
    }

    @Test
    void reportingCompositionIsExplicitlyTestOnlyAndConsumesStandaloneReporting() throws Exception {
        ReportingHarnessOwnership.read(locateProjectRoot()).inspect(() -> {
            Path root = locateProjectRoot();
            assertDependencyScope(root, AtfModuleIds.REPORTING_TESTS, AtfModuleIds.REPORTING, "test");
            assertAllAtfDependenciesAreTestScoped(root, AtfModuleIds.REPORTING_TESTS);
        });
    }

    @Test
    void testOnlyCompositionModulesConsumeFrameworkModulesOnlyInTestScope() throws Exception {
        Path root = locateProjectRoot();
        assertAll(AtfModuleIds.TEST_ONLY_COMPOSITION_MODULES.stream()
                .filter(GovernanceDeployment.read(root).sourceModules()::contains)
                .map(module -> () -> assertAllAtfDependenciesAreTestScoped(root, module)));
    }

    @Test
    void processStreamOutputBelongsOnlyToTheConsoleModule() throws Exception {
        Path root = locateProjectRoot();
        var violations = new ArrayList<String>();
        var admitted = new java.util.LinkedHashSet<Path>();
        for (String module : AtfModuleIds.SOURCE_GOVERNED_MODULES) {
            if (module.equals(AtfModuleIds.CONSOLE)) continue;
            for (Path sourceRoot : List.of(
                    sourceRoots(root, module, false).getFirst(),
                    sourceRoots(root, module, true).getFirst())) {
                if (!Files.isDirectory(sourceRoot)) continue;
                try (var files = Files.walk(sourceRoot)) {
                    admitted.addAll(files.filter(path -> path.toString().endsWith(".java")).toList());
                }
            }
        }
        try (var analysis = JavaSourceContext.analyze(root, admitted)) {
            for (var source : analysis.sources()) {
                for (String finding : processStreamFindings(source.facts())) violations.add(source.relativePath() + " " + finding);
            }
            assertEquals(1, analysis.taskCount(), "Process-stream ownership must consume one shared source batch");
        }
        assertTrue(violations.isEmpty(), () ->
                "Only atf-console may own process stream output: " + violations);
    }

    @Test
    void processStreamOwnershipUsesSyntaxInsteadOfLiteralExamples() {
        String examples = "class Example { String literal = \"System.out System.err printStackTrace\"; "
                + "String block = \"\"\"\nSystem.out.println(1);\n\"\"\"; "
                + "/* System.err.println(1); */ void read() {} }";
        assertEquals(List.of(), processStreamFindings(examples), "Literal and commented examples are not process output");
        String invalid = "class Example { void read(Throwable failure) { System /* split */ . out.println(1); "
                + "java.lang.System.err.println(1); failure.printStackTrace(); } }";
        assertEquals(List.of("owns direct stdout output", "owns direct stderr output", "leaks a direct stack trace"),
                processStreamFindings(invalid), "Real process references must retain the console-only boundary");
        String methodReference = "class Example { void read() { java.util.function.Consumer<Throwable> action = "
                + "Throwable::printStackTrace; } }";
        assertEquals(List.of("leaks a direct stack trace"), processStreamFindings(methodReference),
                "Method-reference syntax must not bypass the existing stack-trace policy");
        assertEquals(List.of(), processStreamFindings(methodReference.replace("Throwable::printStackTrace", "failure -> {}")),
                "The repaired method-reference fixture must pass the same shared masking");
        assertEquals(List.of(), processStreamFindings("class Example { void read() {} }"),
                "The repaired source must pass the same shared syntax analysis");
    }

    private static List<String> processStreamFindings(String source) {
        return processStreamFindings(JavaSourceFacts.parse(source));
    }

    private static List<String> processStreamFindings(JavaSourceFacts facts) {
        var references = facts.references();
        var findings = new ArrayList<String>();
        if (references.stream().anyMatch(reference -> List.of("System.out", "java.lang.System.out").contains(reference.name())))
            findings.add("owns direct stdout output");
        if (references.stream().anyMatch(reference -> List.of("System.err", "java.lang.System.err").contains(reference.name())))
            findings.add("owns direct stderr output");
        if (facts.codeOnly().contains("print" + "StackTrace")) findings.add("leaks a direct stack trace");
        return List.copyOf(findings);
    }

    @Test
    void productionModulesDoNotDeclareMutableStaticFields() throws Exception {
        Path root = locateProjectRoot();
        var violations = new ArrayList<String>();
        for (String module : AtfModuleIds.SOURCE_GOVERNED_MODULES) {
            Path sourceRoot = sourceRoots(root, module, false).getFirst();
            if (!Files.isDirectory(sourceRoot)) continue;
            try (var files = Files.walk(sourceRoot)) {
                files.filter(path -> path.toString().endsWith(".java")).forEach(path -> {
                    try {
                        int lineNumber = 0;
                        for (String line : atf.governance.jvm.JavaLexicalFacts.codeOnly(Files.readString(path)).lines().toList()) {
                            lineNumber++;
                            String trimmed = line.trim();
                            if (trimmed.contains(" static final ") || trimmed.startsWith("static final ")) continue;
                            if (trimmed.matches(".*\\bstatic\\s+(volatile\\s+)?[A-Za-z_$][\\w$<>?, .\\[\\]]*\\s+[A-Za-z_$][\\w$]*\\s*(=.*)?;.*")) {
                                violations.add(path + ":" + lineNumber + " mutable static field");
                            }
                        }
                    } catch (Exception error) {
                        violations.add("cannot read " + path + ": " + error.getMessage());
                    }
                });
            }
        }
        assertTrue(violations.isEmpty(), () -> "Mutable static state found: " + violations);
    }
}
