package atf.reporting.ui.profile;

import atf.reporting.api.ReportModelAdapters;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.contract.evidence.ReportEvidenceOwner;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.evidence.profile.ReportEvidenceFlowMode;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.timing.ReportPhaseTiming;
import atf.reporting.semantic.AtfReportSemanticSnapshot;
import atf.reporting.support.MockApiReportContractFixtures;
import atf.reporting.support.MockApiReportExecution;
import atf.reporting.support.ReportTestScreenshots;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static atf.reporting.contract.AtfGherkinKeyword.GIVEN;
import static atf.reporting.contract.AtfGherkinKeyword.WHEN;
import static atf.reporting.contract.AtfReportStatus.PASS;
import static atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.CHECKPOINT;
import static atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.FINAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
class UiCrossPhaseProjectionComponentTest {
    private static final Duration BODY_TIME = Duration.ofMillis(37);

    @ParameterizedTest
    @EnumSource(value = AtfReportStatus.class, names = {"FAIL", "SKIP"})
    void intermediateVerdictAndApiOnlyOwnershipSurviveFinalPassInBothRenderers(
            AtfReportStatus intermediate, @TempDir Path output) throws Exception {
        var api = apiEvidence();
        var extent = verify(output.resolve("cross-phase-extent-" + intermediate + ".html"), false, intermediate, api);
        var fallback = verify(output.resolve("cross-phase-fallback-" + intermediate + ".html"), true, intermediate, api);
        assertEquals(extent, fallback, "Both renderers must publish the same request tree");
    }

    private static AtfReportSemanticSnapshot.RequestSnapshot verify(
            Path file, boolean fallback, AtfReportStatus intermediate, UiApiValidationEvidence api) throws Exception {
        var profile = ReportEvidenceProfile.builder().flowMode(ReportEvidenceFlowMode.UNIFIED_FLOW)
                .screenshotPolicy(ReportScreenshotPolicy.FINAL_ONLY).build();
        var settings = new ReportingSettings(30);
        String value = "terminal-source-".repeat(12);
        AtfReportSemanticSnapshot snapshot;
        try (AtfReportPorts.Session session = fallback
                ? new HtmlReportSession(file, settings) : new ExtentReportSession(file, settings)) {
            var scenario = UiExtentReportSession.adaptScenario(session.startScenario(
                    "CrossPhaseProjectionFixture", "atf.reporting.fixture", "intermediate verdict retained", List.of()),
                    profile, "intermediate verdict retained");
            scenario.unifyAcrossPhases();
            var setup = scenario.startPhase("SETUP");
            setup.setup(GIVEN, "check configuration", "fixture",
                    List.of(new AtfAssertion("Setup retained", "ready", "ready", true)), PASS);
            setup.complete(PASS);
            var body = scenario.startPhase("TEST BODY");
            body.executionTiming(new ReportPhaseTiming(BODY_TIME, 1));
            body.step(WHEN, "only the endpoint is observed", "fixture endpoint", "",
                    List.of(), List.of(), api, CHECKPOINT, PASS);
            body.complete(intermediate);
            var cleanup = scenario.startPhase("CLEANUP");
            cleanup.uiValidation("cleanup is confirmed", "#cleanup", ReportTestScreenshots.SECOND_PIXEL_PNG,
                    List.of(new AtfAssertion("Cleanup retained", value, value, true)), List.of(), FINAL, PASS);
            cleanup.completeFinal(PASS);
            scenario.complete(intermediate);
            snapshot = session instanceof ExtentReportSession extent ? extent.semanticSnapshot()
                    : ((HtmlReportSession) session).semanticSnapshot();
        }

        var phases = snapshot.classes().getFirst().scenarios().getFirst().phases();
        assertEquals(List.of("SETUP", "TEST BODY", "CLEANUP"),
                phases.stream().map(AtfReportSemanticSnapshot.PhaseSnapshot::name).toList());
        assertEquals(intermediate, phases.get(1).status());
        assertEquals(BODY_TIME, phases.get(1).timing().orElseThrow().execution());
        assertEquals(1, snapshot.requestCount());
        var flow = (AtfReportSemanticSnapshot.RequestSnapshot) phases.getLast().nodes().getFirst();
        assertEquals("THEN cleanup is confirmed", flow.title());
        assertEquals(intermediate, flow.status());
        assertFalse(flow.detailNames().contains("flow.presentation"));
        var validations = flow.validations();
        assertEquals(List.of("SETUP · Setup validation", "TEST BODY · API validation", "CLEANUP · UI validation"),
                validations.stream().map(AtfReportSemanticSnapshot.ValidationSnapshot::title).toList());
        assertEquals(List.of(ReportEvidenceOwner.UI, ReportEvidenceOwner.API, ReportEvidenceOwner.UI),
                validations.stream().map(AtfReportSemanticSnapshot.ValidationSnapshot::evidenceOwner).toList());
        var exchange = validations.get(1).requests().getFirst();
        assertEquals("GET", exchange.method());
        assertEquals("/demo", exchange.path());
        assertEquals(PASS, exchange.status());
        assertTrue(exchange.executionPresent());
        assertEquals(List.of("HTTP response retained"), exchange.validations().getFirst().assertionNames());
        assertEquals(List.of("Cleanup retained"), validations.getLast().assertionNames());
        assertEquals(1, validations.getLast().screenshotCount());
        String html = Files.readString(file);
        assertTrue(html.contains("SETUP → TEST BODY → CLEANUP"));
        assertTrue(html.contains("data:image/png;base64," + ReportTestScreenshots.SECOND_PIXEL_PNG));
        System.out.println("[ATF] Cross-phase projection report: " + file.toAbsolutePath());
        return flow;
    }

    private static UiApiValidationEvidence apiEvidence() {
        var route = MockApiReportContractFixtures.transportGetRoute();
        var execution = MockApiReportExecution.execute(MockApiReportContractFixtures.configuration(route),
                route, "", MockApiReportContractFixtures.BASE_URL);
        var evidence = ReportModelAdapters.execution(execution.execution());
        var comparison = new AtfAssertion("HTTP response retained", "200", Integer.toString(evidence.response().status()),
                evidence.response().status() == 200);
        return new UiApiValidationEvidence(List.of(),
                List.of(new UiApiValidationEvidence.Exchange(evidence, List.of(comparison))));
    }
}
