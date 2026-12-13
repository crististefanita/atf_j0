package atf.ui.tests.extent.support.inspection.assertions;

import atf.reporting.audit.AssertionAuditReport;
import atf.reporting.audit.AssertionAuditRun;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.reporting.security.SensitiveDataRedactor;
import atf.reporting.ui.contract.ReportUiContract;
import atf.reporting.ui.contract.ReportUiContract.Phase;
import atf.ui.tests.extent.support.lifecycle.BrowserResources;
import atf.ui.tests.extent.support.locators.ReportUiLocators;
import atf.ui.tests.extent.support.locators.disclosure.ReportBulkDisclosureLocators;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import org.opentest4j.AssertionFailedError;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Browser proof for a field in one phase-owned observation. */
public final class AssertionAuditObservationDisclosureProbe {
    private static final ReportBulkDisclosureLocators TREE = new ReportBulkDisclosureLocators();
    private static final ReportUiLocators UI = new ReportUiLocators();
    private static final String OBSERVATIONS = "[data-atf-node-role='observation'] > details.atf-observation-evidence";
    private static final Target FIXTURE = new Target("RecoveryOperations", "Selected recovery", Phase.TEST_BODY,
            "Backend recovery trace", new ReportField("ATTEMPT 1 · RESULT", "RECOVERED"));

    public record Target(String owner, String scenario, Phase phase, String observation, ReportField field) { }

    private AssertionAuditObservationDisclosureProbe() { }

    public static void verify() throws Exception {
        verify(publishFixture(), FIXTURE, true);
    }

    /** Opens the extent report and checks the published labels and value provided by its caller. */
    public static void verify(Path report, Target target) throws Exception {
        verify(report, target, false);
    }

    private static void verify(Path report, Target target, boolean fixture) throws Exception {
        if (!Files.isRegularFile(report)) throw new IllegalArgumentException("Report is not a regular file: " + report);

        try (var playwright = BrowserResources.open(Playwright::create);
             var browser = BrowserResources.open(() -> BrowserResources.launch(playwright.value()));
             var page = BrowserResources.open(() -> BrowserResources.newPage(browser.value()))) {
            try {
                inspect(page.value(), report, target, fixture);
            } catch (Exception | Error reportingBrowserFailure) {
                BrowserResources.recordFailure(reportingBrowserFailure);
                throw reportingBrowserFailure;
            }
        }
    }

    private static void inspect(Page page, Path report, Target target, boolean fixture) {
        page.setDefaultTimeout(5_000);
        page.setDefaultNavigationTimeout(30_000);
        var errors = new ArrayList<String>();
        page.onPageError(errors::add);
        page.navigate(report.toUri() + "#test-view",
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        page.waitForFunction("() => document.documentElement.dataset.atfTestViewReady === 'true'");
        var owners = TREE.owners(page).all().stream()
                .filter(owner -> target.owner().equals(UI.testOwnerName(owner).textContent().trim())).toList();
        only(owners, "owner " + target.owner()).click();

        var detail = TREE.detail(page);
        TREE.expand(page).click();
        var title = page.locator(".card-title > a.node > span").and(
                page.getByText(target.scenario(), new Page.GetByTextOptions().setExact(true)));
        var scenarios = UI.scenarios(detail).filter(new Locator.FilterOptions().setHas(title));
        scenarios.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        var scenario = only(scenarios.all(), "scenario " + target.owner() + " / " + target.scenario());
        var phase = only(scenario.locator(ReportUiContract.phaseSelector(target.phase())).all(),
                "phase " + identity(target));
        var evidence = observationIn(phase, target);

        assertFalse((Boolean) evidence.evaluate("node => node.open"),
                "Bulk expansion leaves the observation collapsed: " + identity(target));
        checkField(evidence, target, fixture);
        if (fixture) {
            var checks = phase.locator("div.atf-ui-assertions table.helm-validation-table");
            assertTrue(checks.first().isVisible(), "The assertion table remains independent of the observation");
            assertTrue(checks.first().locator("tbody tr").count() > 0);
            rejectMissingAndMoved(scenario, phase, evidence, target);
        }
        assertTrue(errors.isEmpty(), () -> "Report runtime errors: " + errors);
    }

    private static Locator observationIn(Locator phase, Target target) {
        var matches = phase.locator(OBSERVATIONS).all().stream()
                .filter(evidence -> target.observation().equals(evidence.locator(":scope > summary .se-title")
                        .textContent().trim())).toList();
        return only(matches, "observation " + identity(target));
    }

    private static void checkField(Locator evidence, Target target, boolean fixture) {
        var summary = evidence.locator(":scope > summary");
        assertEquals("false", summary.getAttribute("aria-expanded"));
        summary.click();
        assertEquals("true", summary.getAttribute("aria-expanded"));
        var rows = evidence.locator(":scope > .body > .atf-table-viewport > table.helm-evidence-table tbody tr");
        var fields = rows.all().stream()
                .filter(row -> target.field().name().equals(row.locator("td").first().innerText().trim())).toList();
        assertEquals(target.field().value(), only(fields, "field " + identity(target))
                .locator("td").nth(1).innerText().trim(), identity(target));
        if (fixture) {
            assertEquals(3, rows.count());
            assertEquals("INFO", rows.nth(1).locator("td").nth(1).innerText());
            assertEquals("EXHAUSTED", rows.nth(2).locator("td").nth(1).innerText());
        }
        summary.press("Space");
        assertFalse((Boolean) evidence.evaluate("node => node.open"), identity(target));
    }

    private static void rejectMissingAndMoved(Locator scenario, Locator phase, Locator evidence, Target target) {
        var otherPhase = scenario.locator(ReportUiContract.phaseSelector(Phase.TEARDOWN));
        var wrapper = evidence.locator("xpath=..").elementHandle();
        var originalParent = wrapper.evaluateHandle("node => node.parentElement");
        var destination = otherPhase.elementHandle();
        try {
            wrapper.evaluate("(node, destination) => destination.append(node)", destination);
            assertMissing(phase, target);
            wrapper.evaluate("(node, destination) => destination.append(node)", originalParent);
            observationIn(phase, target);
            wrapper.evaluate("node => node.remove()");
            assertMissing(phase, target);
        } finally {
            destination.dispose();
            originalParent.dispose();
            wrapper.dispose();
        }
    }

    private static void assertMissing(Locator phase, Target target) {
        var rejected = assertThrows(AssertionFailedError.class, () -> observationIn(phase, target));
        assertTrue(rejected.getMessage().contains("Expected one observation " + identity(target)));
    }

    private static Locator only(List<Locator> matches, String label) {
        assertEquals(1, matches.size(), "Expected one " + label);
        return matches.getFirst();
    }

    private static String identity(Target target) {
        return target.owner() + " / " + target.scenario() + " / " + target.phase().displayName()
                + " / " + target.observation();
    }

    private static Path publishFixture() throws Exception {
        Path path = Files.createTempDirectory("atf-assertion-observation-browser-").resolve("observation.html");
        try (var run = new AssertionAuditRun(new ExtentReportSession(path), new SensitiveDataRedactor())) {
            publish(run, "EarlierOwner", FIXTURE.scenario(), "OTHER OWNER");
            publish(run, FIXTURE.owner(), "Earlier recovery", "OTHER SCENARIO");
            publish(run, FIXTURE.owner(), FIXTURE.scenario(), "RECOVERED");
        }
        return path;
    }

    private static void publish(AssertionAuditRun run, String owner, String scenario, String outcome) {
        try (var report = run.open(new AssertionAuditReport.Identity(owner, "assertion audit", scenario,
                "verify disclosures", List.of("component")))) {
            report.phase(Phase.TEST_BODY.displayName(), List.of(new AtfAssertion("Business result", "recovered",
                            "recovered", true)), AtfReportStatus.PASS, "", null,
                    List.of(new ReportObservation(FIXTURE.observation(), List.of(
                            new ReportField("Attempt 1 · result", outcome),
                            new ReportField("Attempt 2 · result", "INFO"),
                            new ReportField("Attempt 3 · result", "EXHAUSTED")), List.of(), List.of())));
            report.phase(Phase.TEARDOWN.displayName(), List.of(new AtfAssertion("Cleanup", "ready", "ready", true)),
                    AtfReportStatus.PASS, "");
            report.complete(AtfReportStatus.PASS);
        }
    }
}
