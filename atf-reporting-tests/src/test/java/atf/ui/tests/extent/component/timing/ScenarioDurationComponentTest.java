package atf.ui.tests.extent.component.timing;

import atf.reporting.browser.junit.ReportBrowserTest;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.duration.AtfDurationFormatter;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.timing.ReportPhaseTiming;
import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.lifecycle.BrowserResources;
import atf.ui.tests.extent.support.locators.diagnostic.ReportPhaseAuditLocators;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static atf.reporting.contract.AtfReportStatus.PASS;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
@ReportBrowserTest
class ScenarioDurationComponentTest {
    private static final ReportPhaseAuditLocators LOCATORS = new ReportPhaseAuditLocators();
    private static final long UNRECORDED_WAIT_MS = 230;
    private static final String ELAPSED = "scenario-elapsed";
    private static final String STEPS = "recorded-steps";
    private static final String ELAPSED_SUM = "scenario-elapsed-sum";

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void scenarioElapsedAndStepTotalStaySeparateDuringExpansion(boolean fallback, @TempDir Path directory) throws Exception {
        Path report = directory.resolve(fallback ? "fallback-scenario-timing.html" : "extent-scenario-timing.html");
        publish(report, fallback);
        var clocks = readPublishedClocks(report, fallback);

        try (var playwright = BrowserResources.open(Playwright::create);
             var browser = BrowserResources.open(() -> BrowserResources.launch(playwright.value()));
             var page = BrowserResources.open(() -> BrowserResources.newPage(browser.value()))) {
            try {
                verifyBrowser(page.value(), report, fallback, clocks);
            } catch (Exception | Error failure) {
                BrowserResources.recordFailure(failure);
                throw failure;
            }
        }
    }

    private static void publish(Path path, boolean fallback) throws InterruptedException {
        try (AtfReportPorts.Session session = fallback ? new HtmlReportSession(path) : new ExtentReportSession(path)) {
            publishScenario(session, "Unrecorded wait", false);
            publishScenario(session, "Explicit phase execution", true);
            try (var scenario = session.startScenario("ScenarioClock", "No recorded steps", List.of("timing"))) {
                scenario.complete(PASS);
            }
        }
    }

    private static void publishScenario(AtfReportPorts.Session session, String title, boolean explicit) throws InterruptedException {
        try (var scenario = session.startScenario("ScenarioClock", title, List.of("timing"));
             var phase = scenario.startPhase("TEST BODY")) {
            Thread.sleep(UNRECORDED_WAIT_MS);
            if (explicit) phase.executionTiming(new ReportPhaseTiming(Duration.ofMillis(17), 1));
            try (var request = phase.startRequest("Small request", "GET", "/clock")) {
                request.detail("Outcome", "ready");
                request.complete(PASS);
            }
            try (var assertion = phase.startAssertionStep("Final check")) {
                assertion.assertions(List.of(new AtfAssertion("Clock fixture", "ready", "ready", true)));
                assertion.complete(PASS);
            }
            phase.complete(PASS);
            scenario.complete(PASS);
        }
    }

    private static List<Clock> readPublishedClocks(Path report, boolean fallback) throws Exception {
        var document = Jsoup.parse(report.toFile(), "UTF-8");
        var markers = document.select(fallback ? ".scenario-title [" + source(ELAPSED) + "]"
                : "#test-view [data-atf-scenario-elapsed-ms]");
        assertEquals(3, markers.size(), "one published timing per scenario");
        var clocks = new ArrayList<Clock>();
        for (var marker : markers) {
            var elapsed = Long.parseLong(marker.attr(fallback ? "data-duration-ms" : "data-atf-scenario-elapsed-ms"));
            var adjacent = fallback ? marker.nextElementSibling() : null;
            String steps = fallback ? adjacent == null ? "" : adjacent.attr("data-duration-ms")
                    : marker.attr("data-atf-step-total-ms");
            clocks.add(new Clock(elapsed, steps.isEmpty() ? null : Long.valueOf(steps)));
        }
        for (Clock clock : clocks.subList(0, 2)) {
            assertTrue(clock.steps() != null && clock.elapsed() - clock.steps() >= UNRECORDED_WAIT_MS - 1,
                    "the wait outside steps must survive in elapsed time");
        }
        assertNull(clocks.getLast().steps(), "no measured step differs from a zero-millisecond step");
        return clocks;
    }

    private static void verifyBrowser(Page page, Path report, boolean fallback, List<Clock> clocks) {
        page.navigate(report.toUri() + (fallback ? "" : "#test-view"));
        if (fallback) LOCATORS.testsTab(page, true).click();
        else LOCATORS.firstOwner(page).click();
        var scenarios = LOCATORS.scenarios(page, fallback);
        String header = fallback ? ":scope > .scenario-title " : ":scope > .card-header ";
        for (int index = 0; index < clocks.size(); index++) {
            var scenario = scenarios.nth(index);
            var clock = clocks.get(index);
            var elapsed = scenario.locator(header + "[" + source(ELAPSED) + "]");
            var steps = scenario.locator(header + "[" + source(STEPS) + "]");
            verifyBadge(elapsed, clock.elapsed(), "Scenario elapsed");
            if (clock.steps() == null) assertThat(steps).hasCount(0);
            else verifyBadge(steps, clock.steps(), "Recorded step total");
        }

        var explicit = scenarios.nth(1);
        var phase = LOCATORS.phases(explicit).first();
        if (fallback) {
            page.locator("a.test-link").nth(1).click();
            LOCATORS.assertionStep(phase).locator("summary").first().click();
        } else {
            LOCATORS.header(explicit).click();
            LOCATORS.header(phase).click();
        }
        assertThat(phase.locator("[" + source("execution") + "]").first()).hasAttribute("data-duration-ms", "17");
        verifyBadge(explicit.locator(header + "[" + source(ELAPSED) + "]"), clocks.get(1).elapsed(), "Scenario elapsed");

        long total = clocks.stream().mapToLong(Clock::elapsed).sum();
        long steps = clocks.subList(0, 2).stream().mapToLong(Clock::steps).sum();
        if (fallback) {
            page.locator("button[data-tab=overview]").click();
            verifyBadge(page.locator("#overview [" + source(ELAPSED_SUM) + "]"), total, "Scenario elapsed sum");
            verifyBadge(page.locator("#overview [" + source(STEPS) + "]"), steps, "Recorded step total");
        } else {
            assertThat(page.locator("#test-view .test-list-item > .test-item[" + source(ELAPSED_SUM) + "]"))
                    .hasAttribute("data-duration-ms", Long.toString(total));
            page.locator("#nav-overview").click();
            var timeline = page.locator("#timeline");
            assertThat(timeline).hasAttribute("data-duration-source", ELAPSED_SUM);
            assertThat(timeline).hasAttribute("data-duration-ms", Long.toString(total));
            assertThat(timeline).hasAttribute("data-atf-step-total-ms", Long.toString(steps));
            assertThat(page.locator("#atf-overview-duration-summary")).hasText(
                    caption("Scenario elapsed sum", total) + " · " + caption("Recorded step total", steps));
        }
    }

    private static void verifyBadge(Locator badge, long millis, String label) {
        assertThat(badge).hasText(AtfDurationFormatter.formatMillis(millis));
        assertThat(badge).hasAttribute("data-duration-ms", Long.toString(millis));
        assertThat(badge).hasAttribute("title", caption(label, millis));
        assertThat(badge).hasAttribute("aria-label", caption(label, millis));
        assertTrue(badge.evaluate("node => getComputedStyle(node, '::after').content").toString().contains(label));
    }

    private static String caption(String label, long millis) {
        return label + " " + AtfDurationFormatter.formatMillis(millis);
    }

    private static String source(String name) { return "data-duration-source='" + name + "'"; }

    private record Clock(long elapsed, Long steps) { }
}
