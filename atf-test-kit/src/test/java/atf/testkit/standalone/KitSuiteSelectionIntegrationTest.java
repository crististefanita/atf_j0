package atf.testkit.standalone;

import atf.testkit.AtfIntegrationTest;
import atf.testkit.suites.KitComponentSuite;
import atf.testkit.suites.KitUnitSuite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.util.ArrayList;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** Real suite discovery must keep deliberately failing inner fixtures behind their owning tests. */
@AtfIntegrationTest
class KitSuiteSelectionIntegrationTest {
    private static final String SCOPED_AUDIT_TEST = "atf.testkit.assertions.ScopedComponentAuditExtensionComponentTest";
    private static final String FAILURE_ORACLE = "parallelSetupAndBodyFailuresKeepTheirOwnCauseWhenPublicationFails";

    @Test void directAuditThenNativeSuitesKeepTheirOraclesAndIsolation(TestReporter reporter) {
        var launcher = LauncherFactory.create();
        var directRequest = LauncherDiscoveryRequestBuilder.request().selectors(selectClass(SCOPED_AUDIT_TEST)).build();
        var directSummary = new SummaryGeneratingListener();
        launcher.execute(directRequest, directSummary);
        var direct = directSummary.getSummary();
        reporter.publishEntry("direct", direct.getTestsSucceededCount() + "/" + direct.getTestsFoundCount());
        assertAll(
                () -> assertTrue(direct.getTestsFoundCount() > 0, "Direct audit must discover its tests"),
                () -> assertEquals(0, direct.getTotalFailureCount(), () -> failureDetails(direct)),
                () -> assertEquals(direct.getTestsFoundCount(), direct.getTestsSucceededCount(),
                        "All directly selected audit tests must succeed"));

        var request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(KitUnitSuite.class), selectClass(KitComponentSuite.class)).build();
        var summary = new SummaryGeneratingListener();
        var started = new ArrayList<String>();
        launcher.execute(request, summary, new TestExecutionListener() {
            @Override public void executionStarted(TestIdentifier id) {
                if (id.isTest()) started.add(id.getUniqueId());
            }
        });
        var result = summary.getSummary();
        reporter.publishEntry("suite", result.getTestsSucceededCount() + "/" + result.getTestsFoundCount());
        assertAll(
                () -> assertTrue(result.getTestsFoundCount() > 0, "Native suites must discover real tests"),
                () -> assertEquals(0, result.getTotalFailureCount(), () -> failureDetails(result)),
                () -> assertEquals(0, result.getTestsSkippedCount(), "No disabled fixture may leak into a suite"),
                () -> assertEquals(0, result.getTestsAbortedCount()),
                () -> assertTrue(started.stream().anyMatch(id -> id.contains("RecordedAssertionsTest")), "Unit oracle missing"),
                () -> assertTrue(started.stream().anyMatch(id -> id.contains("ComponentAuditExtensionComponentTest")), "Component oracle missing"),
                () -> assertTrue(started.stream().anyMatch(id -> id.contains("[class:" + SCOPED_AUDIT_TEST + "]")
                        && id.contains("[method:" + FAILURE_ORACLE + "()]")), "Scoped failure-publication oracle missing"),
                () -> assertTrue(started.stream().noneMatch(id -> id.contains("$")), "Inner fixtures were selected directly"));
    }

    private static String failureDetails(TestExecutionSummary result) {
        return result.getFailures().stream()
                .map(failure -> failure.getTestIdentifier().getUniqueId() + ": " + failure.getException())
                .collect(Collectors.joining(System.lineSeparator()));
    }
}
