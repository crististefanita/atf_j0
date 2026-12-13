package atf.reporting.standalone.contract;

import atf.reporting.api.ReportResponse;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import atf.reporting.model.diagnostic.ReportPhaseDiagnostic;
import atf.reporting.model.timing.ReportPhaseTiming;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.network.ReportNetworkInspector;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static atf.reporting.contract.AtfReportCapability.*;
import static atf.reporting.contract.AtfReportStatus.PASS;
import static org.junit.jupiter.api.Assertions.*;

final class ReportingAdapterCapabilitiesTest {
    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+aUVcAAAAASUVORK5CYII=";
    private static final String MEDIA_PNG = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAAAANSURBVBhXY2Bg+P8fAAMCAf/Jsq3uAAAAAElFTkSuQmCC";

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void declaredCapabilitiesReachThePublishedHtml(boolean extent, @TempDir Path directory) throws Exception {
        Path report = directory.resolve("capabilities.html");
        publish(report, extent, request -> request.screenshot("Required capture", PNG));
        verifyArtifact(report);
    }

    @Test
    void lightweightAdaptersRefuseMandatoryEvidenceAtTheOwningPort() {
        var phase = new LegacyPhase();
        var request = new LegacyRequest();
        assertEquals(Set.of(), phase.capabilities());
        assertEquals(Set.of(), request.capabilities());
        assertEquals(Set.of(OBSERVATION), new LegacyPhase() {
            @Override public boolean supportsObservations() { return true; }
        }.capabilities());

        var phaseRefusal = assertThrows(UnsupportedOperationException.class,
                () -> phase.requireCapabilities(EXECUTION_TIMING, ASSERTION_STEP, PHASE_DIAGNOSTIC));
        assertEquals("Required report evidence is unavailable: [EXECUTION_TIMING, ASSERTION_STEP, PHASE_DIAGNOSTIC]",
                phaseRefusal.getMessage());
        var requestRefusal = assertThrows(UnsupportedOperationException.class,
                () -> request.requireCapabilities(SCREENSHOT, UI_ACTIONS, REQUEST_EXECUTION, NETWORK_AGGREGATE));
        assertEquals("Required report evidence is unavailable: [SCREENSHOT, UI_ACTIONS, REQUEST_EXECUTION, NETWORK_AGGREGATE]",
                requestRefusal.getMessage());
        try (var validation = request.startValidation("Legacy validation")) {
            assertThrows(UnsupportedOperationException.class, () -> validation.requireCapabilities(NESTED_REQUEST));
        }
    }

    @Test
    void declarationCannotSubstituteForTheMandatoryPublishedCapture(@TempDir Path directory) throws Exception {
        Path report = directory.resolve("dropped-capture.html");
        publish(report, false, request -> { });
        var refusal = assertThrows(AssertionError.class, () -> verifyArtifact(report));
        assertTrue(refusal.getMessage().contains("required screenshot payload"));
    }

    private static void publish(Path path, boolean extent, Consumer<AtfReportPorts.Request> capture) throws Exception {
        try (AtfReportPorts.Session session = extent ? new ExtentReportSession(path) : new HtmlReportSession(path);
             var scenario = session.startScenario("ApiConsumer", "Capabilities", List.of());
             var phase = scenario.startPhase("TEST BODY")) {
            assertEquals(ReportingPublicApiContractTest.capabilities("phase"), phase.capabilities());
            phase.requireCapabilities(EXECUTION_TIMING, OBSERVATION, ASSERTION_STEP, PHASE_DIAGNOSTIC);
            phase.executionTiming(new ReportPhaseTiming(Duration.ofMillis(37), 1));
            phase.observation(new ReportObservation("Required observation", List.of(new ReportField("Value", "Observed")), List.of(), List.of()));
            phase.diagnostic(ReportPhaseDiagnostic.Kind.CONTRACT_ASSOCIATION, "Required diagnostic");
            try (var assertion = phase.startAssertionStep("Required assertion")) {
                assertion.assertions(List.of(new AtfAssertion("Evidence comparison", "ready", "ready", true)));
                assertion.complete(PASS);
            }
            try (var request = phase.startRequest("Parent evidence request", "GET", "/parent")) {
                assertEquals(ReportingPublicApiContractTest.capabilities("request"), request.capabilities());
                request.requireCapabilities(SCREENSHOT, UI_ACTIONS, REQUEST_EXECUTION, NETWORK_AGGREGATE);
                capture.accept(request);
                request.uiActions(List.of(new AtfUiActionRecord(1, "Required action", "Target", "A", "A", 2, PASS)));
                var response = new ReportResponse(200, "{}", Map.of(), Duration.ofMillis(4), "");
                request.execution(new ReportExecutionEvidence(response, 1, Duration.ofMillis(4), List.of(), List.of(), null, null));
                var authentication = new ReportNetworkInspector.AuthenticationObservation("GET", "Aggregate marker", 200, 1);
                request.networkAggregate(new ReportNetworkInspector.JourneyAggregate(List.of(authentication), List.of(), null, List.of(), List.of()));
                try (var validation = request.startValidation("Nested owner")) {
                    assertEquals(ReportingPublicApiContractTest.capabilities("validation"), validation.capabilities());
                    validation.requireCapabilities(NESTED_REQUEST, SCREENSHOT, MEDIA_SCREENSHOT, UI_ACTIONS);
                    validation.mediaScreenshot("Required validation media", MEDIA_PNG);
                    validation.uiActions(List.of(new AtfUiActionRecord(1, "Required validation action", "Target", "A", "A", 2, PASS)));
                    try (var nested = validation.startRequest("Required nested request", "GET", "/nested-proof")) {
                        nested.complete(PASS);
                    }
                    validation.complete(PASS);
                }
                try (var validation = request.startValidation("Inline capture owner")) {
                    validation.requireCapabilities(SCREENSHOT);
                    validation.screenshot("Required validation inline", MEDIA_PNG);
                    validation.complete(PASS);
                }
                request.complete(PASS);
            }
            phase.complete(PASS);
            scenario.complete(PASS);
        }
    }

    private static void verifyArtifact(Path path) throws Exception {
        var document = Jsoup.parse(path.toFile(), "UTF-8");
        assertTrue(document.select("[data-atf-screenshot]").stream()
                .anyMatch(node -> node.attr("href").equals("data:image/png;base64," + PNG)), "required screenshot payload");
        assertTrue(document.select("[data-atf-screenshot]").stream()
                .anyMatch(node -> node.attr("href").equals("data:image/png;base64," + MEDIA_PNG)), "required validation screenshot");
        assertFalse(document.select("[aria-label='Open Required validation inline']").isEmpty(), "required inline capture");
        assertFalse(document.select("[aria-label='Open Required validation media']").isEmpty(), "required media capture");
        assertFalse(document.select("[data-atf-execution-duration-ms=37]").isEmpty(), "required phase timing");
        String text = document.text();
        for (String required : List.of("Required observation", "Required diagnostic", "Evidence comparison",
                "Required action", "Required validation action", "Aggregate marker", "/nested-proof")) {
            assertTrue(text.contains(required), "required evidence: " + required);
        }
        assertFalse(document.select("[data-atf-transport-duration-ms=4]").isEmpty(), "required request execution");
    }

    private static class LegacyPhase implements AtfReportPorts.Phase {
        @Override public AtfReportPorts.Request startRequest(String title, String method, String path) { return new LegacyRequest(); }
        @Override public void complete(AtfReportStatus status) { }
        @Override public void close() { }
    }

    private static final class LegacyRequest implements AtfReportPorts.Request {
        @Override public void detail(String name, String value) { }
        @Override public void json(String label, String json) { }
        @Override public AtfReportPorts.Validation startValidation(String title) { return new LegacyValidation(); }
        @Override public void complete(AtfReportStatus status) { }
        @Override public void close() { }
    }

    private static final class LegacyValidation implements AtfReportPorts.Validation {
        @Override public void assertions(Collection<AtfAssertion> assertions) { }
        @Override public void complete(AtfReportStatus status) { }
        @Override public void close() { }
    }
}
