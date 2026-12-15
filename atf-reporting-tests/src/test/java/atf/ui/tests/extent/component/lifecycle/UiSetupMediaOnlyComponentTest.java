package atf.ui.tests.extent.component.lifecycle;

import atf.reporting.browser.junit.ReportBrowserTest;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.evidence.profile.ReportEvidenceFlowMode;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.ReportScreenshot;
import atf.reporting.support.TestReportPaths;
import atf.reporting.support.screenshot.ScreenshotViewerFixture;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.lifecycle.BrowserResources;
import atf.ui.tests.extent.support.locators.disclosure.ReportDisclosureLocators;
import atf.ui.tests.extent.support.locators.verdict.VerdictReportLocators;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import org.jsoup.Jsoup;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static atf.reporting.support.screenshot.ScreenshotLinkContract.assertSingleOriginal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
@ReportBrowserTest
class UiSetupMediaOnlyComponentTest {
    private static final String SCENARIO = "setup with only a PNG";
    private static final String SETUP = "the initial viewport is captured";
    private static final String BODY = "the body has no capture";
    private static final String CANARY = "setup-media-synthetic-value";
    private static final String CAPTURE = "Initial viewport password=" + CANARY;
    private static final String PNG_URI = "data:image/png;base64,";
    private static final String CAPTURE_LINK = "a[data-atf-screenshot=base64]";
    private static final VerdictReportLocators VIEWS = new VerdictReportLocators();
    private static final ReportDisclosureLocators DISCLOSURES = new ReportDisclosureLocators();

    @ParameterizedTest(name = "fallback={0}, mode={1}")
    @CsvSource({"false, SCREEN_CHECKPOINTS", "true, SCREEN_CHECKPOINTS",
            "false, UNIFIED_FLOW", "true, UNIFIED_FLOW"})
    void setupCaptureWithoutActionsOrComparisonsKeepsItsOwner(boolean fallback, ReportEvidenceFlowMode mode)
            throws Exception {
        String png = ScreenshotViewerFixture.png("portrait");
        var report = TestReportPaths.report("setup-media-only-" + (fallback ? "fallback" : "extent")
                + "-" + mode.configValue() + ".html");
        publish(report, fallback, mode, png);
        String caption = mode == ReportEvidenceFlowMode.UNIFIED_FLOW
                ? "UI assertion — " + SETUP + " — PASS" : "Initial viewport password=***REDACTED***";

        String html = Files.readString(report);
        assertFalse(html.contains(CANARY), "The capture title is masked before publication");
        assertSingleOriginal(html, png, caption);
        var mutated = Jsoup.parse(html);
        mutated.select(CAPTURE_LINK).attr("aria-label", "Open " + BODY);
        assertThrows(AssertionError.class, () -> assertSingleOriginal(mutated.outerHtml(), png, caption),
                "The same PNG under the wrong checkpoint cannot satisfy the oracle");
        mutated.select(CAPTURE_LINK).attr("aria-label", "Open " + caption)
                .attr("href", PNG_URI + ScreenshotViewerFixture.png("landscape"));
        assertThrows(AssertionError.class, () -> assertSingleOriginal(mutated.outerHtml(), png, caption),
                "The right checkpoint cannot satisfy the oracle with a substituted PNG");

        try (var playwright = BrowserResources.open(Playwright::create);
             var browser = BrowserResources.open(() -> BrowserResources.launch(playwright.value()));
             var page = BrowserResources.open(() -> BrowserResources.newPage(browser.value()))) {
            try {
                inspect(page.value(), report, fallback, png, caption);
            } catch (Exception | Error failure) {
                BrowserResources.recordFailure(failure);
                throw failure;
            }
        }
    }

    private static void publish(Path report, boolean fallback, ReportEvidenceFlowMode mode, String png)
            throws Exception {
        var profile = ReportEvidenceProfile.builder().flowMode(mode)
                .screenshotPolicy(ReportScreenshotPolicy.EACH_CHECKPOINT).build();
        try (AtfReportPorts.Session session = fallback ? new HtmlReportSession(report) : new ExtentReportSession(report)) {
            var scenario = UiExtentReportSession.adaptScenario(
                    session.startScenario("SetupMediaOnly", SCENARIO, List.of("component")), profile, SCENARIO);
            if (mode == ReportEvidenceFlowMode.UNIFIED_FLOW) scenario.unifyAcrossPhases();

            var setup = scenario.startPhase("SETUP");
            setup.setup(AtfGherkinKeyword.GIVEN, SETUP, "#viewport", List.of(), List.of(),
                    UiApiValidationEvidence.empty(), new ReportScreenshot(CAPTURE, png), AtfReportStatus.PASS);
            setup.complete(AtfReportStatus.PASS);

            var body = scenario.startPhase("TEST BODY");
            body.step(AtfGherkinKeyword.WHEN, BODY, "#body", null, List.of(), AtfReportStatus.PASS);
            body.completeFinal(AtfReportStatus.PASS);
            scenario.complete(AtfReportStatus.PASS);
        }
    }

    private static void inspect(Page page, Path report, boolean fallback, String png, String caption) {
        page.route("http://**/*", Route::abort);
        page.route("https://**/*", Route::abort);
        page.navigate(report.toUri().toString(), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        VIEWS.tests(page, fallback).click();
        if (fallback) {
            VIEWS.scenario(page, true, SCENARIO).locator("details")
                    .evaluateAll("nodes => nodes.forEach(node => node.open = true)");
        } else {
            DISCLOSURES.firstOwner(page).click();
            VIEWS.expandAll(page).click();
        }
        var owner = VIEWS.scenario(page, fallback, SCENARIO);
        var capture = owner.locator(CAPTURE_LINK);
        assertEquals(1, capture.count());
        assertTrue(capture.isVisible());
        assertEquals("Open " + caption, capture.getAttribute("aria-label"));
        String originalLocation = page.url();

        capture.press("Enter");
        var viewer = page.getByRole(AriaRole.DIALOG, new Page.GetByRoleOptions().setName("Screenshot viewer"));
        viewer.waitFor();
        assertEquals(PNG_URI + png, viewer.locator("img").getAttribute("src"));
        page.keyboard().press("Escape");
        assertFalse(viewer.isVisible());
        assertEquals(originalLocation, page.url());
        assertTrue(capture.isVisible(), "The setup disclosure stays open");
        assertEquals(true, capture.evaluate("anchor => document.activeElement === anchor"),
                "Focus returns to the original setup capture");
        VIEWS.overview(page, fallback).click();
        assertEquals("1", VIEWS.metric(page, fallback, fallback ? "Passed" : "Tests Passed").innerText(),
                "A capture publishes the caller's verdict without adding a comparison");
    }
}
