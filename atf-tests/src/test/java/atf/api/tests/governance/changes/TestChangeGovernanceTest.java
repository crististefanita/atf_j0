package atf.api.tests.governance.changes;

import atf.governance.changes.TestChangeGate;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** J0 owns the producer profile and its register. The kit owns the admission policy and proof. */
@AtfComponentTest
public class TestChangeGovernanceTest {
    private static final Path FEEDBACK = Path.of("docs/feedback");
    private static final Path BASELINE = Path.of("docs/governance/ATF_Test_Changes_Baseline.md");
    private static final Path PROFILE = Path.of("docs/governance/test-change-roots.txt");
    private static final String BASELINE_SOURCE = "docs/governance/ATF_Test_Changes_Baseline.md";
    private static final Set<String> PRODUCER_ROOTS = Set.of(
            "atf-console", "atf-core", "atf-debug-ui", "atf-governance-kit", "atf-mock",
            "atf-reporting", "atf-reporting-tests", "atf-test-kit", "atf-tests");

    @Test
    void moduleTestChangesRequireAnExplicitControlRecord() throws Exception {
        var root = locateProjectRoot();
        var profile = Files.readAllLines(root.resolve(PROFILE));
        var roots = profile.stream().filter(row -> !row.startsWith("!")).toList();
        var pointers = profile.stream().filter(row -> row.startsWith("!")).map(row -> row.substring(1)).toList();
        String base = TestChangeGate.baseRef(System.getProperty(TestChangeGate.BASE_PROPERTY), System.getenv());
        String evidence = System.getProperty(TestChangeGate.EVIDENCE_DIRECTORY_PROPERTY, "");
        var result = TestChangeGate.evaluate(root, base, FEEDBACK, BASELINE, roots,
                LocalDate.now(Clock.systemUTC()), evidence.isBlank() ? null : Path.of(evidence), pointers);
        assertTrue(result.accepted(), () -> "Test-change governance failed:\n" + String.join("\n", result.violations()));
    }

    @Test
    void verifiedRegisterKeepsProducerPathsOnly() throws Exception {
        var root = locateProjectRoot();
        var controls = TestChangeGate.readControls(root, FEEDBACK, BASELINE).stream()
                .filter(row -> row.source().equals(BASELINE_SOURCE)).toList();
        assertFalse(controls.isEmpty(), "Keep the real producer controls in the verified baseline");
        var outOfScope = controls.stream().flatMap(row -> row.paths().stream()
                .filter(path -> !isProducerPath(path)).sorted().map(path -> row.id() + ": " + path)).toList();
        assertTrue(outOfScope.isEmpty(), () -> "Consumer paths belong to their own register: " + outOfScope);
    }

    @Test
    void producerScopeDistinguishesReportingFixturesFromConsumerModules() throws Exception {
        var profile = Files.readAllLines(locateProjectRoot().resolve(PROFILE));
        assertTrue(profile.containsAll(List.of("pom.xml", "atf-reporting-tests/src/test/",
                "atf-tests/src/test/", "atf-governance-kit/src/main/", "docs/governance/test-change-roots.txt")));
        var missing = PRODUCER_ROOTS.stream().sorted()
                .flatMap(module -> java.util.stream.Stream.of(module + "/pom.xml", module + "/src/test/"))
                .filter(path -> !profile.contains(path)).toList();
        assertTrue(missing.isEmpty(), () -> "Protect each producer module's build descriptor and test sources: " + missing);
        var unrelated = profile.stream().filter(path -> !path.startsWith("!")).filter(path -> !isProducerPath(path)).toList();
        assertTrue(unrelated.isEmpty(), () -> "Keep only producer-owned paths in the J0 profile: " + unrelated);
    }

    private static boolean isProducerPath(String path) {
        int separator = path.indexOf('/');
        return path.equals("pom.xml") || path.equals("docs/governance/test-change-roots.txt")
                || separator > 0 && PRODUCER_ROOTS.contains(path.substring(0, separator));
    }
}
