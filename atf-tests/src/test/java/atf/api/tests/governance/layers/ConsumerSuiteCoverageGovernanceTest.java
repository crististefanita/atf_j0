package atf.api.tests.governance.layers;

import atf.testkit.AtfIntegrationTest;
import atf.api.tests.governance.AtfGovernanceTestSupport;
import atf.core.files.AtfJavaSourceReferences;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Proves complete, disjoint source selection without launching external consumers. */
@AtfIntegrationTest
public class ConsumerSuiteCoverageGovernanceTest {
    private static final Pattern PACKAGE = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");
    private static final Pattern IMPORT = Pattern.compile("(?m)^\\s*import\\s+([\\w.]+)\\s*;");
    private static final Pattern SELECTED_PACKAGE = Pattern.compile("\"([\\w.]+)\"");
    private static final Pattern SELECTED_CLASS = Pattern.compile("([\\w.]+)\\.class");
    private static final Map<String, Set<String>> PRIMARY = Map.of(
            "atf-test-practice-shop", Set.of("ShopComponentSuite", "ShopE2eSuite", "ShopApiLiveSuite"),
            "atf-test-auto-ex", Set.of("AutoExComponentSuite", "AutoExE2eSuite", "AutoExApiLiveSuite"));

    @Test
    void everyConsumerExecutableHasExactlyOnePrimaryGateWithTheRightLayer() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        try (var context = atf.governance.jvm.JavaSourceContext.analyze(root, AtfJavaSourceInventory.requireAllSources(root))) {
            var model = atf.governance.jvm.layers.JavaLayerRules.from(context);
            for (var module : PRIMARY.entrySet()) {
                if (!AtfGovernanceTestSupport.consumerDeclared(root, module.getKey())) continue;
                var tests = new ArrayList<TestSource>();
                var suites = new ArrayList<Selection>();
                for (Path file : AtfTestLayerArchitectureTest.testSources(root.resolve(module.getKey()))) {
                    var source = context.source(file);
                    String key = source.relativePath().toString().replace((char) 92, '/');
                    if (!model.concreteExecutable(key, AtfTestLayerArchitectureTest.EXECUTION)) continue;
                    String name = file.getFileName().toString().replace(".java", "");
                    if (!model.declaredAnnotations(key, Set.of("@Suite")).isEmpty()) {
                        assertTrue(module.getValue().contains(name), "Redundant consumer suite: " + file);
                        suites.add(selection(name, source.text()));
                    } else {
                        var layers = model.declaredAnnotations(key, AtfTestLayerArchitectureTest.LAYER_ANNOTATIONS);
                        assertEquals(1, layers.size(), "Declare exactly one layer before selecting " + file);
                        tests.add(new TestSource(model.unit(key).packageName() + "." + name, layers.getFirst()));
                    }
                }
                assertEquals(module.getValue(), suites.stream().map(Selection::name)
                        .collect(java.util.stream.Collectors.toSet()), "Missing primary gate: " + module.getKey());
                assertTrue(!tests.isEmpty(), "Consumer inventory must not be empty: " + module.getKey());
                List<String> violations = violations(tests, suites);
                assertTrue(violations.isEmpty(), () -> module.getKey()
                        + " suite coverage: add missing selections; remove overlap, never tests: " + violations);
            }
            assertEquals(1, context.taskCount(), "Consumer suite coverage must reuse one admitted source batch");
        }
    }

    @Test
    void coverageRejectsOmissionsOverlapAndWrongExecutionLayers() {
        var local = new TestSource("fixture.support.api.ContractTest", "@AtfComponentTest");
        var live = new TestSource("fixture.api.LiveTest", "@AtfIntegrationTest");
        var component = new Selection("ComponentSuite", List.of("fixture.component"), List.of());
        assertEquals(2, violations(List.of(local), List.of(component)).size());
        var complete = new Selection("ComponentSuite", List.of("fixture"), List.of());
        assertEquals(1, violations(List.of(local), List.of(complete, complete)).size());
        assertEquals(1, violations(List.of(live), List.of(complete)).size());
        assertTrue(violations(List.of(local), List.of(
                new Selection("ComponentSuite", List.of("fixture.support"), List.of()))).isEmpty());
    }

    @Test
    void onlyTheOwnerDeclarationCanIdentifyAPrimarySuite() {
        assertTrue(declaresSuite("package fixture;\n@Suite\nclass ExtraGate {}", Map.of()));
        assertTrue(declaresSuite("package fixture;\n@Alias\nclass ExtraGate {}",
                Map.of("fixture.Alias", "@Suite\npublic @interface Alias {}")));
        assertTrue(!declaresSuite("""
                package fixture;
                // @Suite is only an example
                @AtfComponentTest
                class Probe { @Suite static class NestedFixture {} }
                """, Map.of()));
    }

    private static boolean declaresSuite(String source, Map<String, String> annotations) {
        return !AtfTestLayerArchitectureTest.declaredAnnotations(source, annotations, Set.of("@Suite")).isEmpty();
    }

    @Test
    void selectorParserResolvesImportsAndRejectsNestedOrFilteredGates() {
        var parsed = selection("E2eSuite", """
                package fixture.suites;
                import fixture.journey.PurchaseTest;
                @SelectClasses(PurchaseTest.class)
                """);
        assertTrue(parsed.selects("fixture.journey.PurchaseTest"));
        assertTrue(!parsed.selects("fixture.other.PurchaseTest"));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> selection("ComponentSuite", "@ExcludeTags(\"slow\") @SelectPackages(\"fixture\")"));
    }

    private static List<String> violations(List<TestSource> tests, List<Selection> suites) {
        var result = new ArrayList<String>();
        for (TestSource test : tests) {
            List<Selection> selected = suites.stream().filter(suite -> suite.selects(test.name())).toList();
            if (selected.size() != 1) {
                result.add(test.name() + " belongs to " + selected.size() + " gates: " + selected);
            } else if (!selected.getFirst().accepts(test.layer())) {
                result.add(test.name() + " has " + test.layer() + " inside " + selected.getFirst().name());
            }
        }
        for (Selection suite : suites) {
            if (tests.stream().noneMatch(test -> suite.selects(test.name()))) {
                result.add("Empty gate: " + suite.name());
            }
        }
        return result;
    }

    @Test
    void commentedPackagesCannotSatisfyCoverageOrInventFilters() {
        var parsed = selection("ComponentSuite", """
                // @ExcludeTags("fast")
                /* @SelectPackages("fixture.omitted") */
                @SelectPackages({
                    // "fixture.omitted",
                    "fixture.active"
                })
                class ComponentSuite { }
                """);
        assertTrue(parsed.selects("fixture.active.CaseTest"));
        assertTrue(!parsed.selects("fixture.omitted.CaseTest"));
        assertTrue(!violations(List.of(new TestSource("fixture.omitted.CaseTest", "@AtfComponentTest")),
                List.of(parsed)).isEmpty());
    }

    @Test
    void onlyTheOwnerSelectorAndRealImportsParticipate() {
        var parsed = selection("ComponentSuite", """
                /* import wrong.PurchaseTest; */
                import fixture.real.PurchaseTest;
                @SelectClasses(PurchaseTest.class)
                class ComponentSuite {
                    String example = "@SelectPackages(\\"fixture.fake\\")";
                    @SelectPackages("fixture.nested") class Child { }
                }
                """);
        assertTrue(parsed.selects("fixture.real.PurchaseTest"));
        assertTrue(!parsed.selects("wrong.PurchaseTest"));
        assertTrue(!parsed.selects("fixture.nested.CaseTest"));
    }

    @Test
    void componentSuitesDeclareSharedReportingScopeExplicitly() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        for (String relative : List.of(
                "atf-test-auto-ex/src/test/java/atf/autoex/tests/suites/AutoExComponentSuite.java",
                "atf-test-practice-shop/src/test/atf/shop/tests/suites/ShopComponentSuite.java")) {
            if (!AtfGovernanceTestSupport.consumerDeclared(root, relative.substring(0, relative.indexOf('/')))) continue;
            String configured = AtfJavaSourceReferences.annotationArguments(
                    Files.readString(root.resolve(relative)), "ConfigurationParameter").orElseThrow();
            assertTrue(configured.contains("TestRunScope.CONFIGURATION_PARAMETER") && configured.contains("\"suite\""),
                    "Component suite requires an explicit shared report owner: " + relative);
        }
    }

    private static Selection selection(String name, String source) {
        if (List.of("ExcludeTags", "ExcludePackages", "ExcludeClassNamePatterns", "ExcludeEngines",
                        "IncludeTags", "IncludeClassNamePatterns", "IncludeEngines").stream()
                .anyMatch(annotation -> AtfJavaSourceReferences.annotationArguments(source, annotation).isPresent())) {
            throw new IllegalArgumentException("Primary gates must be complete, unfiltered selections: " + name);
        }
        var packages = SELECTED_PACKAGE.matcher(arguments(source, "SelectPackages")).results()
                .map(match -> match.group(1)).toList();
        var imports = new java.util.HashMap<String, String>();
        IMPORT.matcher(AtfJavaSourceReferences.codeOnly(source)).results().forEach(match -> {
            String full = match.group(1);
            imports.put(full.substring(full.lastIndexOf('.') + 1), full);
        });
        var classes = SELECTED_CLASS.matcher(arguments(source, "SelectClasses")).results()
                .map(match -> imports.getOrDefault(match.group(1),
                        match.group(1).contains(".") ? match.group(1)
                                : packageName(source) + "." + match.group(1))).toList();
        if (packages.isEmpty() && classes.isEmpty()) {
            throw new IllegalArgumentException("Primary gate has no explicit selectors: " + name);
        }
        return new Selection(name, packages, classes);
    }

    private static String arguments(String source, String annotation) {
        return AtfJavaSourceReferences.annotationArguments(source, annotation).orElse("");
    }

    private static String packageName(String source) {
        var matcher = PACKAGE.matcher(AtfJavaSourceReferences.codeOnly(source));
        return matcher.find() ? matcher.group(1) : "";
    }

    private record TestSource(String name, String layer) { }

    private record Selection(String name, List<String> packages, List<String> classes) {
        boolean selects(String test) {
            return classes.contains(test) || packages.stream().anyMatch(prefix -> test.startsWith(prefix + "."));
        }

        boolean accepts(String layer) {
            if (name.endsWith("E2eSuite")) return layer.equals("@AtfE2eTest");
            if (name.endsWith("ApiLiveSuite")) return layer.equals("@AtfIntegrationTest");
            return layer.equals("@AtfUnitTest") || layer.equals("@AtfComponentTest");
        }
    }
}
