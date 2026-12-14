package atf.reporting.ui;
import atf.reporting.ui.UiUnifiedFlowCheckpoint.ValidationKind;
import atf.reporting.contract.ReportStatusAggregator;
import atf.reporting.contract.evidence.ReportEvidenceOwner;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.api.evidence.ApiExchangeEvidence;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.evidence.profile.ReportEvidenceFlowMode;
import atf.reporting.evidence.profile.ReportUiActionDetailsMode;

import atf.reporting.model.ReportScreenshot;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.failure.UiFailureEvidencePublisher;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import atf.reporting.markup.AtfReportEvidenceKeys;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import static atf.reporting.publication.ReportPublicationScope.publishScope;
import static atf.reporting.ui.UiUnifiedFlowProjection.API_VALIDATION;
import static atf.reporting.ui.UiUnifiedFlowProjection.UI_VALIDATION;

/**
 * Publishes the concrete UI evidence attached to one report phase.
 *
 * <p>{@link UiExtentReportSession} owns lifecycle state; this component owns
 * the evidence contract. Keeping those responsibilities separate prevents
 * screenshot, action and assertion rules from being duplicated across the
 * normal, media and failure paths.</p>
 */
public final class UiEvidencePublisher {
    private final AtfReportPorts.Phase phase;
    private final ReportScreenshotPolicy screenshotPolicy;
    private final ReportUiActionDetailsMode detailsMode;
    private final ApiEvidencePublisher apiEvidence = new ApiEvidencePublisher();

    UiEvidencePublisher(AtfReportPorts.Phase phase) {
        this(phase, ReportScreenshotPolicy.EACH_CHECKPOINT);
    }

    UiEvidencePublisher(AtfReportPorts.Phase phase,
                        ReportScreenshotPolicy screenshotPolicy) {
        this(phase, screenshotPolicy, ReportUiActionDetailsMode.INCLUDED_COLLAPSED);
    }

    UiEvidencePublisher(AtfReportPorts.Phase phase, ReportScreenshotPolicy screenshotPolicy,
                        ReportUiActionDetailsMode detailsMode) {
        this.phase = Objects.requireNonNull(phase, "phase");
        this.screenshotPolicy = Objects.requireNonNull(screenshotPolicy, "screenshotPolicy");
        this.detailsMode = Objects.requireNonNull(detailsMode, "detailsMode");
    }

    void publishOutcome(String keyword, String title, String target,
                       AtfReportStatus status) {
        String stepTitle = stepTitle(keyword, title);
        var request = phase.startRequest(stepTitle, "", "");
        publishScope(() -> {
            request.detail(AtfReportEvidenceKeys.REQUEST_ACTION, stepTitle);
            detailTarget(request, target);
            request.detail(AtfReportEvidenceKeys.OUTCOME_TYPE, AtfReportEvidenceKeys.ARTIFACT_PUBLICATION);
            request.complete(defaultStatus(status, AtfReportStatus.PASS));
        }, request::close);
    }

    /**
     * Publishes precondition checks under SETUP. The compact setup table
     * summarizes readiness; captured UI actions and selected API exchanges
     * remain separate evidence under the same checkpoint. Setup evidence is
     * not UI validation; screen assertions belong to TEST BODY.
     */
    void publishSetup(String keyword, String title, String target,
                      Collection<AtfAssertion> assertions, AtfReportStatus status) {
        publishSetup(keyword, title, target, assertions, List.of(), UiApiValidationEvidence.empty(), status);
    }

    void publishSetup(String keyword, String title, String target,
                      Collection<AtfAssertion> assertions,
                      Collection<AtfUiActionRecord> actions,
                      UiApiValidationEvidence apiValidation,
                      AtfReportStatus status) {
        publishSetup(keyword, title, target, assertions, actions, apiValidation, null, status);
    }

    void publishSetup(String keyword, String title, String target,
                      Collection<AtfAssertion> assertions,
                      Collection<AtfUiActionRecord> actions,
                      UiApiValidationEvidence apiValidation,
                      ReportScreenshot screenshot,
                      AtfReportStatus status) {
        var initialStatus = new ReportStatusAggregator().resolve(defaultStatus(status, AtfReportStatus.PASS), assertions);
        String stepTitle = stepTitle(keyword, title);
        var request = phase.startRequest(stepTitle, "", "");
        publishScope(() -> {
            var effectiveStatus = initialStatus;
            request.detail(AtfReportEvidenceKeys.REQUEST_ACTION, stepTitle);
            detailTarget(request, target);
            request.detail(AtfReportEvidenceKeys.EVIDENCE_TYPE, AtfReportEvidenceKeys.REPORT_SETUP);
            request.detail(AtfReportEvidenceKeys.SETUP_RESULT,
                    effectiveStatus.displayValue());
            if (assertions != null) {
                int index = 0;
                for (AtfAssertion assertion : assertions) {
                    if (assertion == null) continue;
                    index++;
                    request.detail(AtfReportEvidenceKeys.setupCheck(index),
                            assertion.name() + " | expected=" + assertion.expected()
                                    + " | actual=" + assertion.actual()
                                    + " | result=" + assertion.resultStatus().displayValue());
                }
            }
            request.uiActionDetailsMode(detailsMode);
            if (actions != null && !actions.isEmpty()) request.uiActions(actions);
            if (screenshot != null) request.screenshot(screenshot.title(), screenshot.base64Png());
            if (!apiValidation.isEmpty()) {
                effectiveStatus = AtfReportStatus.worst(effectiveStatus, apiValidation.status());
                var validation = request.startValidation(API_VALIDATION);
                publishScope(() -> {
                    apiEvidence.publish(validation, apiValidation);
                    validation.complete(apiValidation.status());
                }, validation::close);
            }
            request.complete(effectiveStatus);
        }, request::close);
    }

    void publishAction(String keyword, String title, String target, String base64Png,
                       Collection<AtfAssertion> assertions, AtfReportStatus status,
                       ValidationKind validationKind, Collection<AtfUiActionRecord> actions) {
        publishAction(keyword, title, target, base64Png, assertions, status,
                validationKind, actions, UiApiValidationEvidence.empty(), ReportScreenshotPolicy.CapturePoint.CHECKPOINT);
    }

    /** Publishes separately owned UI and API verdicts for a single journey checkpoint. */
    void publishAction(String keyword, String title, String target, String base64Png,
                       Collection<AtfAssertion> uiAssertions, AtfReportStatus uiStatus,
                       ValidationKind validationKind, Collection<AtfUiActionRecord> actions,
                       UiApiValidationEvidence apiValidation,
                       ReportScreenshotPolicy.CapturePoint capturePoint) {
        String stepTitle = stepTitle(keyword, title);
        var request = phase.startRequest(stepTitle, "", "");
        publishScope(() -> {
            request.detail(AtfReportEvidenceKeys.REQUEST_ACTION, stepTitle);
            detailTarget(request, target);
            boolean visualValidation = validationKind.hasVisualEvidence();
            boolean hasApiValidation = !java.util.Objects.requireNonNull(apiValidation, "apiValidation").isEmpty();
            if (visualValidation) {
                request.detail(AtfReportEvidenceKeys.EVIDENCE_TYPE, AtfReportEvidenceKeys.UI_VALIDATION);
                request.detail(AtfReportEvidenceKeys.EVIDENCE_POLICY,
                        "one Base64 screenshot link per visual state; policy="
                                + screenshotPolicy.configValue());
            }
            if (visualValidation || (uiAssertions != null && !uiAssertions.isEmpty())) {
                var validation = request.startValidation(validationKind.reportTitle());
                publishScope(() -> {
                    publishActions(validation, actions);
                    publishScreenshot(validation, target, title, base64Png, uiStatus, "UI assertion", capturePoint);
                    validation.assertions(uiAssertions);
                    validation.complete(defaultStatus(uiStatus, AtfReportStatus.PASS));
                }, validation::close);
            }
            if (hasApiValidation) {
                var validation = request.startValidation(API_VALIDATION);
                publishScope(() -> {
                    apiEvidence.publish(validation, apiValidation);
                    validation.complete(apiValidation.status());
                }, validation::close);
            }
            request.complete(AtfReportStatus.worst(defaultStatus(uiStatus, AtfReportStatus.PASS),
                    hasApiValidation ? apiValidation.status() : AtfReportStatus.INFO));
        }, request::close);
    }

    /** Publishes the buffered phase as one Gherkin proposition with grouped evidence. */
    void publishUnifiedFlow(String scenarioTitle, String phaseName,
                            List<UiUnifiedFlowCheckpoint> checkpoints,
                            AtfReportStatus phaseStatus) {
        UiUnifiedFlowProjection.forPhase(scenarioTitle, phaseName, checkpoints, phaseStatus, screenshotPolicy)
                .ifPresent(this::publishUnifiedFlow);
    }

    /** Keeps every phase's verdict and causal API evidence inside one scenario proposition. */
    void publishCrossPhaseUnifiedFlow(String scenarioTitle,
                                      List<UiScenarioLifecycle.PhaseCheckpoint> entries,
                                      AtfReportStatus finalStatus) {
        UiUnifiedFlowProjection.acrossPhases(scenarioTitle, entries, finalStatus, screenshotPolicy)
                .ifPresent(this::publishUnifiedFlow);
    }

    private void publishUnifiedFlow(UiUnifiedFlowProjection projection) {
        var flow = phase.startRequest(projection.title(), "", "");
        publishScope(() -> {
            flow.detail(AtfReportEvidenceKeys.EVIDENCE_TYPE, AtfReportEvidenceKeys.UNIFIED_UI_FLOW);
            flow.detail(AtfReportEvidenceKeys.FLOW_MODE, ReportEvidenceFlowMode.UNIFIED_FLOW.configValue());
            if (projection.compact()) {
                flow.detail(AtfReportEvidenceKeys.FLOW_PRESENTATION, AtfReportEvidenceKeys.COMPACT_UI_ONLY);
            }
            if (hasText(projection.scenario())) {
                flow.detail(AtfReportEvidenceKeys.FLOW_SCENARIO, projection.scenario());
            }
            if (!projection.sources().isEmpty() || hasText(projection.phases())) {
                flow.detail(AtfReportEvidenceKeys.FLOW_PHASE, projection.phases());
            }
            int index = 0;
            for (var source : projection.sources()) {
                String prefix = AtfReportEvidenceKeys.flowCheckpoint(++index);
                flow.detail(prefix + ".phase", source.phase());
                flow.detail(prefix + ".phaseStatus", source.phaseStatus().displayValue());
                flow.detail(prefix + ".step", source.step());
                flow.detail(prefix + ".status", source.status().displayValue());
                source.validations().forEach(validation -> publishFlowValidation(flow, validation));
            }
            projection.validations().forEach(validation -> publishFlowValidation(flow, validation));
            flow.complete(projection.status());
        }, flow::close);
    }

    private void publishFlowValidation(AtfReportPorts.Request flow, UiUnifiedFlowProjection.Validation evidence) {
        var validation = flow.startValidation(evidence.title());
        publishScope(() -> {
            switch (evidence) {
                case UiUnifiedFlowProjection.UiValidation ui -> {
                    publishActions(validation, ui.actions());
                    for (var capture : ui.captures()) {
                        requireTargetForScreenshot(capture.target());
                        if (capture.media()) validation.mediaScreenshot(capture.title(), capture.base64Png());
                        else validation.screenshot(capture.title(), capture.base64Png());
                    }
                    validation.assertions(ui.assertions());
                }
                case UiUnifiedFlowProjection.ApiValidation api -> apiEvidence.publish(validation, api.evidence());
            }
            validation.complete(evidence.status());
        }, validation::close);
    }

    /** Publishes an explicit standalone API trace with nested exchange evidence. */
    void publishApiTrace(String keyword, String title, String target,
                         UiApiValidationEvidence apiValidation,
                         AtfReportStatus status) {
        String sourceStep = stepTitle(keyword, title);
        AtfReportStatus effectiveStatus = AtfReportStatus.worst(
                defaultStatus(status, AtfReportStatus.PASS), apiValidation.status());
        // Keep the trace node as an exact Gherkin sibling. The evidence type,
        // parent-step detail and TRACE method already identify its role; a
        // second visible prefix would make the step noisy and non-semantic.
        var request = phase.startRequest(sourceStep, "TRACE", hasText(target) ? target : "network");
        publishScope(() -> {
            request.detail(AtfReportEvidenceKeys.EVIDENCE_TYPE, AtfReportEvidenceKeys.API_TRACE);
            request.detail("trace.parent.step", sourceStep);
            request.detail("trace.position", "causal sibling published immediately after UI step");
            var validation = request.startValidation(API_VALIDATION);
            publishScope(() -> {
                apiEvidence.publish(validation, apiValidation);
                validation.complete(apiValidation.status());
            }, validation::close);
            request.complete(effectiveStatus);
        }, request::close);
    }

    /**
     * Projects each API exchange into a request child of one semantic
     * {@code API validation}. This is deliberately the same typed request /
     * response / execution pipeline used by direct API reports: one exchange
     * owns one request node, its captured payloads and attempt history. A
     * terminal exchange without a response retains its execution diagnostics.
     * The parent trace carries only causal context.
     */

    private static final class ApiEvidencePublisher {
        void publish(AtfReportPorts.Validation validation, UiApiValidationEvidence apiValidation) {
            validation.evidenceOwner(ReportEvidenceOwner.API);
            validation.assertions(apiValidation.assertions());
            int number = 0;
            for (var exchange : apiValidation.exchanges()) {
                publishExchange(validation, exchange, ++number);
            }
        }

        private void publishExchange(AtfReportPorts.Validation validation, UiApiValidationEvidence.Exchange exchange, int number) {
            ReportExecutionEvidence evidence = exchange.evidence();
            var apiRequest = evidence.request();
            var request = validation.startRequest("Exchange " + number, apiRequest.method(), apiRequest.path());
            publishScope(() -> {
                request.detail("trace.exchange", "#" + number);
                ApiExchangeEvidence.publish(request, evidence);
                if (!exchange.assertions().isEmpty()) {
                    var checks = request.startValidation("API assertions");
                    publishScope(() -> {
                        checks.evidenceOwner(ReportEvidenceOwner.API);
                        checks.assertions(exchange.assertions());
                        checks.complete(exchange.status());
                    }, checks::close);
                }
                request.complete(exchange.status());
            }, request::close);
        }
    }

    void publishUiValidationAsMedia(String title, String target, String base64Png,
                                        Collection<AtfAssertion> assertions,
                                        Collection<AtfUiActionRecord> actions,
                                        AtfReportStatus status) {
        publishUiValidationAsMedia(title, target, base64Png, assertions, actions,
                ReportScreenshotPolicy.CapturePoint.CHECKPOINT, status);
    }

    void publishUiValidationAsMedia(String title, String target, String base64Png,
                                        Collection<AtfAssertion> assertions,
                                        Collection<AtfUiActionRecord> actions,
                                        ReportScreenshotPolicy.CapturePoint capturePoint,
                                        AtfReportStatus status) {
        String stepTitle = stepTitle(AtfGherkinKeyword.THEN.text(), title);
        var request = phase.startRequest(stepTitle, "", "");
        publishScope(() -> {
            request.detail("request.action", stepTitle);
            detailTarget(request, target);
            request.detail(AtfReportEvidenceKeys.EVIDENCE_TYPE, AtfReportEvidenceKeys.UI_VALIDATION);
            request.detail(AtfReportEvidenceKeys.EVIDENCE_POLICY,
                    "one visible Base64 image inside one safe clickable link; policy="
                    + screenshotPolicy.configValue());
            var validation = request.startValidation(UI_VALIDATION);
            publishScope(() -> {
                publishActions(validation, actions);
                if (shouldPublish(base64Png, capturePoint)) {
                    requireTargetForScreenshot(target);
                    validation.mediaScreenshot("UI screenshot — " + title + " — "
                            + defaultStatus(status, AtfReportStatus.PASS), base64Png);
                }
                validation.assertions(assertions);
                validation.complete(defaultStatus(status, AtfReportStatus.PASS));
            }, validation::close);
            request.complete(defaultStatus(status, AtfReportStatus.PASS));
        }, request::close);
    }

    void publishFailure(String title, String target, Collection<AtfUiActionRecord> actions,
                        Throwable failure, String base64Png) {
        publishFailure(title, target, actions, failure, base64Png, false);
    }

    void publishFailure(String title, String target, Collection<AtfUiActionRecord> actions,
                        Throwable failure, String base64Png, boolean reportedCheckpoint) {
        new UiFailureEvidencePublisher(phase, screenshotPolicy, detailsMode)
                .publish(title, target, actions, failure, base64Png, reportedCheckpoint);
    }

    private void publishActions(AtfReportPorts.Validation validation,
                                       Collection<AtfUiActionRecord> actions) {
        validation.evidenceOwner(ReportEvidenceOwner.UI);
        validation.uiActionDetailsMode(detailsMode);
        if (actions != null && !actions.isEmpty()) validation.uiActions(actions);
    }

    private void publishScreenshot(AtfReportPorts.Validation validation, String target,
                                   String title, String base64Png, AtfReportStatus status,
                                   String prefix, ReportScreenshotPolicy.CapturePoint capturePoint) {
        if (shouldPublish(base64Png, capturePoint)) {
            requireTargetForScreenshot(target);
            validation.screenshot(prefix + " — " + title + " — "
                    + defaultStatus(status, AtfReportStatus.PASS), base64Png);
        }
    }

    private boolean shouldPublish(String base64Png, ReportScreenshotPolicy.CapturePoint capturePoint) {
        return hasText(base64Png) && screenshotPolicy.captures(capturePoint);
    }

    boolean acceptsScreenshot(String base64Png,
                              ReportScreenshotPolicy.CapturePoint capturePoint) {
        return shouldPublish(base64Png, capturePoint);
    }

    private static void requireTargetForScreenshot(String target) {
        if (!hasText(target)) {
            throw new IllegalArgumentException(
                    "A screenshot target is required when screenshot evidence is published");
        }
    }

    private static void detailTarget(AtfReportPorts.Request request, String target) {
        if (hasText(target)) request.detail(AtfReportEvidenceKeys.REQUEST_TARGET, target);
    }

    private static String stepTitle(String keyword, String title) {
        return ((keyword == null ? "" : keyword.trim()) + " "
                + (title == null ? "" : title.trim())).trim();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static AtfReportStatus defaultStatus(AtfReportStatus status, AtfReportStatus fallback) {
        return status == null ? fallback : status;
    }

}
