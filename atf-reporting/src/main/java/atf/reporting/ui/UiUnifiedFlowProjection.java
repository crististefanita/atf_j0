package atf.reporting.ui;

import atf.reporting.ui.UiUnifiedFlowCheckpoint.ValidationKind;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.validation.UiApiValidationEvidence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Plans grouped UI and API evidence from buffered checkpoints, independently of publication. */
record UiUnifiedFlowProjection(String title, String scenario, String phases, boolean compact,
                               List<Source> sources, List<Validation> validations, AtfReportStatus status) {
    static final String UI_VALIDATION = "UI validation";
    static final String API_VALIDATION = "API validation";

    static Optional<UiUnifiedFlowProjection> forPhase(
            String scenario, String phase, List<UiUnifiedFlowCheckpoint> checkpoints,
            AtfReportStatus phaseStatus, ReportScreenshotPolicy screenshotPolicy) {
        if (checkpoints == null || checkpoints.isEmpty()) return Optional.empty();
        var evidence = checkpoints.stream().map(checkpoint -> project(checkpoint, screenshotPolicy)).toList();
        var flowStatus = AtfReportStatus.orInfo(phaseStatus);
        var uiStatus = AtfReportStatus.INFO;
        var apiStatus = AtfReportStatus.INFO;
        boolean hasUi = false;
        for (var item : evidence) {
            flowStatus = AtfReportStatus.worst(flowStatus, item.status());
            if (item.hasUi()) {
                hasUi = true;
                uiStatus = AtfReportStatus.worst(uiStatus, item.checkpoint().status());
            }
            apiStatus = AtfReportStatus.worst(apiStatus, item.apiStatus());
        }
        var validations = new ArrayList<Validation>(2);
        if (hasUi) validations.add(groupUi(evidence, uiStatus));
        var api = new UiApiValidationEvidence(
                checkpoints.stream().flatMap(c -> c.apiValidation().assertions().stream()).toList(),
                checkpoints.stream().flatMap(c -> c.apiValidation().exchanges().stream()).toList());
        if (!api.isEmpty()) validations.add(new ApiValidation(API_VALIDATION, api, apiStatus));
        return Optional.of(new UiUnifiedFlowProjection(proposition(checkpoints),
                scenario == null ? "" : scenario.trim(), phase, false, List.of(),
                List.copyOf(validations), flowStatus));
    }

    static Optional<UiUnifiedFlowProjection> acrossPhases(
            String scenario, List<UiScenarioLifecycle.PhaseCheckpoint> entries,
            AtfReportStatus finalStatus, ReportScreenshotPolicy screenshotPolicy) {
        if (entries.isEmpty()) return Optional.empty();
        var checkpoints = entries.stream().map(UiScenarioLifecycle.PhaseCheckpoint::checkpoint).toList();
        var evidence = checkpoints.stream().map(checkpoint -> project(checkpoint, screenshotPolicy)).toList();
        boolean compact = canCompact(entries, evidence, finalStatus);
        var flowStatus = AtfReportStatus.orInfo(finalStatus);
        var sources = new ArrayList<Source>(entries.size());
        for (int index = 0; index < entries.size(); index++) {
            var entry = entries.get(index);
            var item = evidence.get(index);
            var phaseStatus = AtfReportStatus.orInfo(entry.phaseStatus());
            flowStatus = AtfReportStatus.worst(flowStatus, AtfReportStatus.worst(phaseStatus, item.status()));
            sources.add(new Source(entry.phase(), phaseStatus, item.checkpoint().gherkinTitle(), item.status(),
                    compact ? List.of() : checkpointValidations(entry.phase(), item)));
        }
        String phases = entries.stream().map(UiScenarioLifecycle.PhaseCheckpoint::phase)
                .distinct().collect(Collectors.joining(" → "));
        return Optional.of(new UiUnifiedFlowProjection(proposition(checkpoints), scenario, phases, compact,
                List.copyOf(sources), compact ? List.of(groupUi(evidence, AtfReportStatus.PASS)) : List.of(),
                flowStatus));
    }

    private static Evidence project(UiUnifiedFlowCheckpoint checkpoint, ReportScreenshotPolicy screenshotPolicy) {
        var apiStatus = checkpoint.apiValidation().status();
        var status = AtfReportStatus.worst(checkpoint.status(), apiStatus);
        boolean hasImage = !checkpoint.base64Png().isBlank();
        boolean hasUi = checkpoint.validationKind().hasVisualEvidence() || !checkpoint.assertions().isEmpty()
                || !checkpoint.actions().isEmpty() || hasImage;
        Optional<Capture> capture = Optional.empty();
        if (hasImage && screenshotPolicy.captures(checkpoint.capturePoint())) {
            String prefix = checkpoint.mediaScreenshot() ? "UI screenshot" : "UI assertion";
            capture = Optional.of(new Capture(checkpoint.target(), prefix + " — " + checkpoint.title() + " — " + status,
                    checkpoint.base64Png(), checkpoint.mediaScreenshot()));
        }
        return new Evidence(checkpoint, hasUi, apiStatus, status, capture);
    }

    private static UiValidation groupUi(List<Evidence> evidence, AtfReportStatus status) {
        return new UiValidation(UI_VALIDATION, status,
                evidence.stream().flatMap(item -> item.checkpoint().actions().stream()).toList(),
                evidence.stream().flatMap(item -> item.checkpoint().assertions().stream()).toList(),
                evidence.stream().flatMap(item -> item.capture().stream()).toList());
    }

    private static List<Validation> checkpointValidations(String phase, Evidence evidence) {
        var checkpoint = evidence.checkpoint();
        var validations = new ArrayList<Validation>(2);
        if (evidence.hasUi() || checkpoint.validationKind() == ValidationKind.SETUP) {
            validations.add(new UiValidation(phase + " · " + checkpoint.validationKind().reportTitle(),
                    checkpoint.status(), checkpoint.actions(), checkpoint.assertions(), evidence.capture().stream().toList()));
        }
        if (!checkpoint.apiValidation().isEmpty()) {
            validations.add(new ApiValidation(phase + " · " + API_VALIDATION, checkpoint.apiValidation(),
                    evidence.apiStatus()));
        }
        return List.copyOf(validations);
    }

    private static boolean canCompact(List<UiScenarioLifecycle.PhaseCheckpoint> entries,
                                      List<Evidence> evidence, AtfReportStatus finalStatus) {
        if (finalStatus != AtfReportStatus.PASS || evidence.stream().noneMatch(Evidence::hasUi)) return false;
        boolean hasBody = false;
        boolean hasTerminalCapture = false;
        for (int index = 0; index < entries.size(); index++) {
            var entry = entries.get(index);
            var item = evidence.get(index);
            var checkpoint = item.checkpoint();
            boolean body = "TEST BODY".equals(entry.phase());
            hasBody |= body;
            if (entry.phaseStatus() != AtfReportStatus.PASS || checkpoint.status() != AtfReportStatus.PASS
                    || !checkpoint.apiValidation().isEmpty()
                    || checkpoint.actions().stream().anyMatch(action ->
                            action.status().severity() > AtfReportStatus.PASS.severity())
                    || checkpoint.assertions().stream().anyMatch(assertion ->
                            assertion.resultStatus() != AtfReportStatus.PASS)) return false;
            if (item.capture().isPresent()) {
                if (hasTerminalCapture || !body || checkpoint.mediaScreenshot()
                        || checkpoint.capturePoint() != ReportScreenshotPolicy.CapturePoint.FINAL) return false;
                hasTerminalCapture = true;
            }
        }
        return hasBody;
    }

    private static String proposition(List<UiUnifiedFlowCheckpoint> checkpoints) {
        var proposition = checkpoints.getLast();
        for (var checkpoint : checkpoints) {
            if (AtfGherkinKeyword.THEN.text().equalsIgnoreCase(checkpoint.keyword())) proposition = checkpoint;
        }
        String title = proposition.gherkinTitle();
        return title.isBlank() ? AtfGherkinKeyword.THEN.text() + " UI flow completed" : title;
    }

    record Source(String phase, AtfReportStatus phaseStatus, String step, AtfReportStatus status,
                  List<Validation> validations) { }

    sealed interface Validation permits UiValidation, ApiValidation {
        String title();
        AtfReportStatus status();
    }

    record UiValidation(String title, AtfReportStatus status, List<AtfUiActionRecord> actions,
                        List<AtfAssertion> assertions, List<Capture> captures) implements Validation { }

    record ApiValidation(String title, UiApiValidationEvidence evidence,
                         AtfReportStatus status) implements Validation { }

    record Capture(String target, String title, String base64Png, boolean media) { }

    private record Evidence(UiUnifiedFlowCheckpoint checkpoint, boolean hasUi, AtfReportStatus apiStatus,
                            AtfReportStatus status, Optional<Capture> capture) { }
}
