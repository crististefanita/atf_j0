package atf.reporting.ui;

import atf.reporting.ui.UiUnifiedFlowCheckpoint.ValidationKind;
import atf.reporting.api.ReportRequest;
import atf.reporting.api.ReportTransportProvenance;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.model.AtfUiEvidenceSource;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static atf.reporting.contract.AtfReportStatus.FAIL;
import static atf.reporting.contract.AtfReportStatus.PASS;
import static atf.reporting.contract.AtfReportStatus.SKIP;
import static atf.reporting.contract.AtfReportStatus.WARNING;
import static atf.reporting.evidence.ReportScreenshotPolicy.EACH_CHECKPOINT;
import static atf.reporting.evidence.ReportScreenshotPolicy.FINAL_ONLY;
import static atf.reporting.evidence.ReportScreenshotPolicy.NONE;
import static atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.CHECKPOINT;
import static atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.FINAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class UiUnifiedFlowProjectionTest {
    @Test
    void phaseGroupsChannelsInOrderWithSeparateVerdictsAndOriginalCaptures() {
        var firstCheck = new AtfAssertion("first UI", "a", "a", true);
        var lastCheck = new AtfAssertion("last UI", "b", "b", true);
        var first = visual("THEN", "first", "first-png", firstCheck, true);
        var terminal = visual("THEN", "confirmed", "last-png", lastCheck, false);
        var api = apiOnly(FAIL);
        var plan = UiUnifiedFlowProjection.forPhase(" scenario ", "TEST BODY",
                List.of(first, api, terminal, empty("AND", "closed")), PASS, EACH_CHECKPOINT).orElseThrow();

        assertEquals("THEN confirmed", plan.title());
        assertEquals("scenario", plan.scenario());
        assertEquals("TEST BODY", plan.phases());
        assertEquals(FAIL, plan.status());
        assertTrue(plan.sources().isEmpty());
        assertFalse(plan.compact());
        var uiValidation = assertInstanceOf(UiUnifiedFlowProjection.UiValidation.class, plan.validations().getFirst());
        var apiValidation = assertInstanceOf(UiUnifiedFlowProjection.ApiValidation.class, plan.validations().getLast());
        assertEquals(List.of(firstCheck, lastCheck), uiValidation.assertions());
        assertSame(firstCheck, uiValidation.assertions().getFirst());
        assertEquals(PASS, uiValidation.status());
        assertEquals(List.of(
                new UiUnifiedFlowProjection.Capture("#screen", "UI screenshot — first — PASS", "first-png", true),
                new UiUnifiedFlowProjection.Capture("#screen", "UI assertion — confirmed — PASS", "last-png", false)),
                uiValidation.captures());
        assertEquals(FAIL, apiValidation.status());
        assertSame(api.apiValidation().exchanges().getFirst(), apiValidation.evidence().exchanges().getFirst());
    }

    @Test
    void phaseWithOnlyApiHasNoUiValidationAndUsesLastStepWithoutThen() {
        var plan = UiUnifiedFlowProjection.forPhase("", "TEST BODY",
                List.of(empty("GIVEN", "ready"), apiOnly(WARNING)), PASS, NONE).orElseThrow();

        assertEquals("WHEN endpoint is observed", plan.title());
        assertEquals(WARNING, plan.status());
        assertEquals(1, plan.validations().size());
        assertInstanceOf(UiUnifiedFlowProjection.ApiValidation.class, plan.validations().getFirst());
        assertTrue(UiUnifiedFlowProjection.forPhase("", "TEST BODY", List.of(), PASS, NONE).isEmpty());
        assertTrue(UiUnifiedFlowProjection.acrossPhases("", List.of(), PASS, NONE).isEmpty());
    }

    @Test
    void compactFlowKeepsEncounterOrderAndOnlyTheEligibleOriginalImage() {
        var setup = visual("GIVEN", "prepared", "early-png",
                new AtfAssertion("precondition", "a", "a", true), false);
        var body = visual("THEN", "confirmed", "final-png",
                new AtfAssertion("result", "b", "b", true), false);
        var entries = new ArrayList<>(List.of(source("SETUP", PASS, setup), source("TEST BODY", PASS, body),
                source("CLEANUP", PASS, empty("AND", "closed"))));
        var plan = UiUnifiedFlowProjection.acrossPhases("scenario", entries, PASS, FINAL_ONLY).orElseThrow();
        entries.clear();

        assertTrue(plan.compact());
        assertEquals("THEN confirmed", plan.title());
        assertEquals("SETUP → TEST BODY → CLEANUP", plan.phases());
        assertEquals(List.of("GIVEN prepared", "THEN confirmed", "AND closed"),
                plan.sources().stream().map(UiUnifiedFlowProjection.Source::step).toList());
        assertTrue(plan.sources().stream().allMatch(item -> item.validations().isEmpty()));
        var validation = assertInstanceOf(UiUnifiedFlowProjection.UiValidation.class, plan.validations().getFirst());
        assertSame(setup.actions().getFirst(), validation.actions().getFirst());
        assertSame(body.actions().getFirst(), validation.actions().getLast());
        assertEquals(List.of(setup.assertions().getFirst(), body.assertions().getFirst()), validation.assertions());
        assertSame(body.base64Png(), validation.captures().getFirst().base64Png());
        assertEquals(1, validation.captures().size());
        assertEquals(PASS, plan.status());
        var expanded = UiUnifiedFlowProjection.acrossPhases("scenario",
                List.of(source("SETUP", PASS, setup), source("TEST BODY", PASS, body)), PASS, EACH_CHECKPOINT)
                .orElseThrow();
        assertFalse(expanded.compact(), "An additional eligible capture retains separate checkpoints");
    }

    @ParameterizedTest
    @EnumSource(value = AtfReportStatus.class, names = {"FAIL", "SKIP"})
    void intermediatePhaseVerdictSurvivesFinalPassAndApiOnlyCheckpointStaysApi(AtfReportStatus intermediate) {
        var api = apiOnly(WARNING);
        var plan = UiUnifiedFlowProjection.acrossPhases("scenario", List.of(
                source("SETUP", PASS, empty("GIVEN", "prepared")),
                source("TEST BODY", intermediate, api),
                source("CLEANUP", PASS, visual("THEN", "closed", "cleanup-png",
                        new AtfAssertion("cleanup", "done", "done", true), false))),
                PASS, EACH_CHECKPOINT).orElseThrow();

        assertFalse(plan.compact());
        assertEquals(intermediate, plan.status());
        var body = plan.sources().get(1);
        assertEquals("TEST BODY", body.phase());
        assertEquals(intermediate, body.phaseStatus());
        assertEquals(WARNING, body.status());
        assertEquals(1, body.validations().size());
        var validation = assertInstanceOf(UiUnifiedFlowProjection.ApiValidation.class, body.validations().getFirst());
        assertEquals("TEST BODY · API validation", validation.title());
        assertEquals(WARNING, validation.status());
        assertSame(api.apiValidation(), validation.evidence());
    }

    private static UiScenarioLifecycle.PhaseCheckpoint source(String phase, AtfReportStatus status,
                                                               UiUnifiedFlowCheckpoint checkpoint) {
        return new UiScenarioLifecycle.PhaseCheckpoint(phase, status, checkpoint);
    }

    private static UiUnifiedFlowCheckpoint visual(String keyword, String title, String base64,
                                                   AtfAssertion check, boolean media) {
        var action = new AtfUiActionRecord(1, title, "#screen", "ready", "ready", 1, PASS, AtfUiEvidenceSource.ACTION);
        return new UiUnifiedFlowCheckpoint(keyword, title, "#screen", base64, List.of(check), PASS,
                ValidationKind.VISUAL, List.of(action), UiApiValidationEvidence.empty(),
                "GIVEN".equals(keyword) ? CHECKPOINT : FINAL, media);
    }

    private static UiUnifiedFlowCheckpoint empty(String keyword, String title) {
        return new UiUnifiedFlowCheckpoint(keyword, title, "", "", List.of(), PASS, ValidationKind.STANDARD,
                List.of(), UiApiValidationEvidence.empty(), CHECKPOINT, false);
    }

    private static UiUnifiedFlowCheckpoint apiOnly(AtfReportStatus status) {
        var request = new ReportRequest("GET", "/observed", Map.of(), Map.of(), "none", "");
        var execution = new ReportExecutionEvidence(null, 1, Duration.ZERO, List.of(), List.of(),
                request, ReportTransportProvenance.LIVE_HTTP);
        var api = new UiApiValidationEvidence(List.of(),
                List.of(new UiApiValidationEvidence.Exchange(execution, List.of(), status)));
        return new UiUnifiedFlowCheckpoint("WHEN", "endpoint is observed", "", "", List.of(), PASS,
                ValidationKind.STANDARD, List.of(), api, CHECKPOINT, false);
    }
}
