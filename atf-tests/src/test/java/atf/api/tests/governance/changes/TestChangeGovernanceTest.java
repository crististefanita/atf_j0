package atf.api.tests.governance.changes;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
public class TestChangeGovernanceTest {
    private static final Set<String> PRODUCER_ROOTS = Set.of(
            "atf-console", "atf-core", "atf-debug-ui", "atf-governance-kit", "atf-mock",
            "atf-reporting", "atf-reporting-tests", "atf-test-kit", "atf-tests");

    @Test
    void moduleTestChangesRequireAnExplicitControlRecord() throws Exception {
        var root = locateProjectRoot();
        var snapshot = GitTestChanges.read(root, GitTestChanges.baseRef(
                System.getProperty(GitTestChanges.BASE_PROPERTY), System.getenv()));
        var requests = FeedbackTestChangeRequests.read(root.resolve("docs/feedback"));
        var violations = TestChangePolicy.validate(snapshot.changes(), requests, snapshot.base(), LocalDate.now());
        assertTrue(violations.isEmpty(), () -> "Test-change governance failed:\n" + String.join("\n", violations));
    }

    @Test
    void verifiedRegisterKeepsProducerPathsOnly() throws Exception {
        var root = locateProjectRoot();
        var controls = FeedbackTestChangeRequests.read(root.resolve("docs/feedback")).stream()
                .filter(request -> request.source().equals("governance/ATF_Test_Changes_Baseline.md")).toList();
        assertFalse(controls.isEmpty(), "The producer register must contain real controls");
        var outOfScope = controls.stream().flatMap(request -> request.paths().stream()
                .filter(path -> !isProducerPath(path)).sorted().map(path -> request.id() + ": " + path)).toList();
        assertTrue(outOfScope.isEmpty(), () -> "Consumer paths belong to their own register: " + outOfScope);
    }

    @Test
    void producerScopeDistinguishesReportingFixturesFromConsumerModules() {
        assertTrue(isProducerPath("atf-reporting-tests/src/test/java/atf/ui/RenderContractTest.java"));
        assertTrue(isProducerPath("atf-tests/src/test/java/atf/api/tests/governance/SourceTest.java"));
        assertTrue(isProducerPath("pom.xml"));
        for (String module : Set.of("atf-test-auto-ex", "atf-test-practice-shop", "atf-ui", "atf-validation")) {
            assertFalse(isProducerPath(module + "/src/test/java/example/ScenarioTest.java"), module);
        }
    }

    private static boolean isProducerPath(String path) {
        int separator = path.indexOf('/');
        return path.equals("pom.xml") || separator > 0 && PRODUCER_ROOTS.contains(path.substring(0, separator));
    }
}
