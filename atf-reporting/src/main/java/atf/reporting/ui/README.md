<a id="atf-reporting-ui---from-checkpoint-to-renderer-ports"></a>
<a id="atf-reporting-ui--de-la-checkpoint-la-porturile-rendererului"></a>
# ATF Reporting UI - from checkpoint to renderer ports

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

The consumer supplies actions, comparisons and captures. Reporting preserves their provenance and publishes the evidence through the chosen renderer.

[Reporting atlas](../README.md) · [Unified flow contract](../../../../../../README.md#unified-flow-projection)

| Responsibility | Code owner |
|---|---|
| Public facade and profile | [UiExtentReportSession](UiExtentReportSession.java), [UiExtentReportOptions](UiExtentReportOptions.java) |
| Scenario and phase lifecycle | [UiScenarioLifecycle](UiScenarioLifecycle.java), [UiPhaseLifecycle](UiPhaseLifecycle.java) |
| Flow projection, verdicts and eligible captures | [UiUnifiedFlowProjection](UiUnifiedFlowProjection.java) |
| Scope protocol and API exchange publication | [UiEvidencePublisher](UiEvidencePublisher.java), [UiApiValidationEvidence](validation/UiApiValidationEvidence.java) |
| Original cause and failure evidence | [UiFailureEvidencePublisher](failure/UiFailureEvidencePublisher.java) |

<a id="route-of-change"></a>
<a id="traseul-unei-modificări"></a>
## Route of change

Phase timing belongs to the lifecycle. The projection groups checkpoints and retains their source order. The publisher writes that plan through report ports, closing each acquired scope once and keeping the original failure cause.

An API-only checkpoint has API ownership. A response-free exchange keeps its explicit verdict, diagnostics and attempts under its own request.

<a id="active-evidence-and-criteria"></a>
<a id="probe-și-criterii-active"></a>
## Verification

[Unified flow and renderer probes](../../../../../../../atf-reporting-tests/README.md#unified-flow-verification) · [Publication failure protocol](../../../../../../README.md#cauza-publicării-și-scope-urile-deținute)

<a id="neutral-observations-on-uiphase"></a>
<a id="observații-neutre-pe-uiphase"></a>
## Neutral observations on UiPhase

[UiPhase](UiExtentReportSession.java) exposes observation and supportsObservations through existing lifecycle.

- [UiPhaseLifecycle](UiPhaseLifecycle.java) validates the status, delegates the phase port and separates the publication from the measured timer.
- [ReportObservation](../model/ReportObservation.java) keeps facts typed, without demands or assertions invented.
- Observations use the configured body limit. Expected and observed ACTION/OBSERVE values retain a 240-character preview and a redacted full value in the same cell.
