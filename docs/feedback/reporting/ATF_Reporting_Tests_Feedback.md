<a id="atf-reporting-tests---independent-oracles-and-source-acceptance--jar"></a>
<a id="atf-reporting-tests--oracole-independente-și-acceptanță-sursăjar"></a>
# Reporting Tests feedback

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

This register owns gaps in the test fixtures and their oracles. The [module guide](../../../atf-reporting-tests/README.md) lists the permanent checks. The [library register](../ATF_Reporting_Feedback.md) owns implementation gaps.

<a id="report-test-sql-steps-116--probe-dedicate-sql"></a>
## REPORT-TEST-SQL-STEPS-116 — SQL regression matrix

**88/100 · Reporting Tests.** The [proposed SQL contract](../ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) needs neutral fixtures that consume already captured facts. J2 owns application execution and adoption.

<a id="concrete-inputs-for-j0-components---2026-11-01"></a>
<a id="intrări-concrete-pentru-componentele-j0--2026-11-01"></a>
| Check | Required cases |
|---|---|
| Identity | Repeated titles, wrong phase or execution ID and evidence reassigned to a neighbor |
| Data | Empty, partial and populated results, duplicate columns and rows, NULL, exact decimals and long values |
| Limits and masking | Just below, at and above each limit, invalid settings, escaped text, cumulative load and a scan of all publication channels |
| Verdict and lifecycle | Expected SQL error under PASS, original FAIL cause, partial capture, failed setup or cleanup and publication without replay |
| Browser | Keyboard, narrow panel, last row and column, reload and exact return to the source execution |

Close with independent negative controls, Extent and fallback on source and physical JAR, and a receipt that binds the case, phase, execution and active limits.

<a id="android-observation-routes"></a>
<a id="observation-routes-and-large-publication-follow-up"></a>
<a id="rute-de-observație-și-urmărirea-publicațiilor-mari"></a>
## Android evidence — observation routes

**Open · Reporting Tests.** Compare an explicit media capture, THEN without comparisons and OBSERVE-only input in individual and unified flows. The neutral probe must distinguish which route publishes an image and a verdict and which route refuses unsupported input.

J0 qualifies publication on source and JAR. J4 owns device capture and application acceptance. [Capture and viewer contract](../../reporting/ATF_Inline_Audit_Contract.md#full-image-viewer-target)

<a id="report-test-audit-60---identifiable-evidence-for-each-scenario"></a>
<a id="report-test-audit-60--o-dovadă-identificabilă-pentru-fiecare-scenariu"></a>
<a id="proof-required-for-handoff"></a>
<a id="dovada-cerută-pentru-handoff"></a>
## Evidence ownership checks

[Permanent source and JAR probes](../../../atf-reporting-tests/README.md#reporting-evidence-ownership-probes) · [Failure evidence in release](../../../release/reporting-failure-audit/README.md)

<a id="report-test-fallback-result-width-101-cell-geometry-result"></a>
<a id="report-test-fallback-result-width-101--geometria-celulei-result"></a>
[Result indicator probe](../../../atf-reporting-tests/README.md#probe-de-lizibilitate-a-panoului) · [Release evidence](../../../release/reporting-result-badge/README.md)

<a id="public-adapter-and-api-client-boundary"></a>
<a id="limita-adaptorului-public-și-a-clientului-api"></a>
<a id="report-unit-baseline-149--restore-the-complete-existing-unit-gate"></a>
<a id="report-test-controls-150--reconcile-existing-java-changes-at-the-real-review-base"></a>
<a id="report-test-setup-153--inițializare-browser-cu-termen-propriu"></a>
[Public API and adapter checks](../../../release/reporting-public-api/README.md) · [Browser setup and verdict](../../../atf-reporting-tests/README.md#setup-browser-și-verdict-terminal) · [Verified controls](../../governance/ATF_Test_Changes_Baseline.md)

The retained technical record identifies the original browser lifecycle review. Review a new change against its own Git base and evidence.

<details>
<summary><strong>Control tehnic — REPORT-BROWSER-LIFECYCLE-154-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-BROWSER-LIFECYCLE-154-CONTROL
    status: ACTIVE
    base: 2f33813701b47e362b8091c6aca7c1c2b602727d
    expires: 2026-11-25
    reason: "It provides the original selection and the SDK lifecycle. It executes a single Jupiter plan and classifies the discourse in the verification budget. It confirms the output of Chromium's worker tree on Windows. It keeps the original assertions and thresholds, including the global legal cleanup."
    proof: >-
      mvn -pl atf-reporting-tests -am -Dsurefire.failIfNoSpecifiedTests=false -Dtest=AtfReportingUnitSuite,AtfReportingBrowserSuite test;
      mvn -pl atf-reporting-tests -Preporting-release -Datf.reporting.test.version=1.0.0-j23 -Dtest=AtfReportingUnitSuite,AtfReportingBrowserSuite test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportEvidenceLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/api/ApiReportContractValidation.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/table/PublishedEvidenceTableLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportTreeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportUiFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/UiFailureReportInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurecontext/ReportFailureContextLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/verdict/VerdictReportLocators.java
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java
      - atf-reporting-tests/pom.xml
      - atf-reporting-tests/src/test/java/atf/reporting/api/request/ObservedBodyAuditComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/request/ObservedRequestEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/StaticHtmlScreenshotAdapter.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/StaticHtmlScreenshotAdapterTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserBoundaryContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserPhaseChannelContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserPhaseDeadlineContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserProcessInventoryContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserResourcesContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserLifecycleGovernanceTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserReachabilityContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserSourceInventory.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserClassRun.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserSelection.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserTestBoundary.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/JunitBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/ReportBrowserTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserLease.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeBudget.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeDiagnostics.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeScope.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeWorker.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserPhaseChannel.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserPhaseDeadline.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserProcessInventory.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/OwnedChromiumProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/OwnedChromiumProcessContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/playwright/ReportingBrowserSession.java
      - atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingBrowserSuite.java
      - atf-reporting-tests/src/test/java/atf/reporting/observation/ReportObservationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/observation/ObservationBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/request/ObservedRequestFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/ComponentAssertionStepReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/ApiReportRenderedEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/CategoryOutcomeFlowAuditorTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/UiApiVerdictProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/UiFailureCorrelationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/composition/SelfContainedAuditBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/TerminalApiExecutionReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/UiTerminalExchangeReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/TerminalFailureNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiFailureContextComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiTimeoutReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/BodyOnlyUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/PhaseUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ApiExchangeParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/EvidenceDisclosureAriaComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ExtentReportDisclosureBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportApiViewportParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportBulkDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportPhaseAuditBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/disclosure/SiblingDisclosureStateComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/duration/OverviewDurationProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/json/JsonEvidenceFidelityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/network/NetworkCaptureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ReportArtifactProfileComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/SelfContainedArtifactOfflineComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/retry/ApiRetryProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/table/TableViewportBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/validation/ApiValidationDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceColumnSizingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceTableVisibilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/FallbackLongTitleComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/PublishedEvidenceTableComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/BrowserProbeProcessComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupFallbackParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/ColdStartReadinessComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/LargeReportNavigationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/TimelineTitleEncodingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/AssertionIndicatorComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/FallbackIndexPresentationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/ReportSystemMetadataComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/preview/LegacyPreviewBudgetComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/provenance/UiActionAttributionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/readability/NarrowEvidenceReadabilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/recovery/BackendRecoveryObservationReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/regression/UnitBaselineBehaviorComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/screenshot/ScreenshotViewerBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/section/contract/SectionAuditRegistryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ComponentExecutionDiagnosticReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/RecordedPublicationTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ReportPhaseTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiFullValueBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiRowProjectionBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/QueryFailureReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/ReportingVerdictProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/configurable/CategoryCardinalityBrowserFixtureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/FailureEvidenceFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/UiFailureReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/navigation/ReportNavigationAggregationFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/sanity/UiThenDisclosureSanityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/section/SelectedApiTestsReportUiTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditContext.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/query/QueryFailureReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/diagnostic/ReportPhaseAuditProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/EvidenceDisclosureAriaProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ExtentReportDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ReportBulkDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/OverviewDurationProjectionProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/execution/UiTerminalExchangeProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiFailureContextProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiTimeoutReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/TerminalFailureIndexProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/BodyOnlyUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/PhaseUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/EvidenceColumnSizingProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/navigation/FallbackLongTitleProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/parity/ApiExchangeParityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/preview/LegacyPreviewBudgetProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/NarrowEvidenceReadabilityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/ApiReportRenderedEvidenceProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiApiVerdictProjectionProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiFailureCorrelationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableMutation.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/viewport/ReportApiViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/lifecycle/BrowserResources.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/lifecycle/SinglePageBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/readability/ReportReadabilityLocators.java
      - atf-reporting-tests/src/test/resources/META-INF/services/org.junit.platform.launcher.LauncherDiscoveryListener
      - atf-reporting-tests/src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener
```

</details>

<a id="reporting-scenario-duration-verification"></a>
<a id="report-qualified-release-dossier-2026-11-24"></a>
<a id="report-qualified-release-dossier"></a>
<a id="report-browser-sdk-handshake"></a>
[Reporting release catalog](../../../release/reporting/README.md) · [Scenario duration](../../../release/reporting-scenario-duration/README.md) · [Cold browser startup](../../../release/reporting-browser-startup/README.md)

<details>
<summary><strong>Technical control for Reporting runtime assets</strong></summary>

```yaml
testChanges:
  - id: REPORT-ASSET-REGRESSION-EN
    status: ACTIVE
    base: a8cab867aa63e801f19cbdd2ab289b57eedcf421
    expires: 2027-01-04
    reason: Reconcile the Report asset guards with the qualified package and verify the owner-specific limit.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=ReportAssetSizeInventoryTest,ReportAssetContractTest,ExtentReportRuntimeScriptTest,ExtentReportRuntimeEvidenceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/evidence/ExtentReportRuntimeEvidenceComponentTest.java
  - id: REPORT-ASSET-REGRESSION-RO
    status: ACTIVE
    base: b93a082e0fd1a91a394ac2ed23660b29fbf161c7
    expires: 2027-01-04
    reason: Reconcile the Report asset guards with the qualified package and verify the owner-specific limit.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=ReportAssetSizeInventoryTest,ReportAssetContractTest,ExtentReportRuntimeScriptTest,ExtentReportRuntimeEvidenceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/evidence/ExtentReportRuntimeEvidenceComponentTest.java
```

</details>

<details>
<summary><strong>Setup media publication checks</strong></summary>

```yaml
testChanges:
  - id: REPORT-SETUP-MEDIA-EN
    status: ACTIVE
    base: 58450fe624e06a469bf7ba342535682337eddf1e
    expires: 2027-01-15
    reason: Exercise standalone setup PNG ownership, masking and viewer return in both reporting renderers.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=UiSetupMediaOnlyComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupMediaOnlyComponentTest.java
  - id: REPORT-SETUP-MEDIA-RO
    status: ACTIVE
    base: 686e63f13ce9c9daad5f51818dc64b646c5c40bc
    expires: 2027-01-15
    reason: Exercise standalone setup PNG ownership, masking and viewer return in both reporting renderers.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=UiSetupMediaOnlyComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupMediaOnlyComponentTest.java
```

</details>

<details>
<summary><strong>Report replacement and preserved failure evidence</strong></summary>

```yaml
testChanges:
  - id: REPORT-FILE-REPLACEMENT-EN
    status: ACTIVE
    base: 9da0a8940396d70f32f8c31325bda618ad674cd4
    expires: 2027-01-12
    reason: Exercise atomic support, access refusal, previous report identity and secondary publication diagnostics.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=ReportPublicationCoordinatorTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/publication/ReportPublicationCoordinatorTest.java
  - id: REPORT-FILE-REPLACEMENT-RO
    status: ACTIVE
    base: 54a61368a67fa171179293bb815355079c8d0151
    expires: 2027-01-12
    reason: Exercise atomic support, access refusal, previous report identity and secondary publication diagnostics.
    proof: 'mvn -B -ntp -pl atf-reporting-tests -am -Dtest=ReportPublicationCoordinatorTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/publication/ReportPublicationCoordinatorTest.java
```

</details>

<details>
<summary><strong>Ownership of the Reporting compatibility and projection tests</strong></summary>

```yaml
testChanges:
  - id: REPORTING-GOVERNANCE-OWNERSHIP-EN
    status: ACTIVE
    base: 9da0a8940396d70f32f8c31325bda618ad674cd4
    expires: 2027-01-12
    reason: Register native Reporting contract witnesses, keep the compatibility result as evidence, and run the projection under the unit gate.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ReportingPublicApiContractTest,ReportingAdapterCapabilitiesTest,UiUnifiedFlowProjectionTest,WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingPublicApiContractTest.java
      - atf-reporting/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: REPORTING-GOVERNANCE-OWNERSHIP-RO
    status: ACTIVE
    base: 54a61368a67fa171179293bb815355079c8d0151
    expires: 2027-01-12
    reason: Register native Reporting contract witnesses, keep the compatibility result as evidence, and run the projection under the unit gate.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ReportingPublicApiContractTest,ReportingAdapterCapabilitiesTest,UiUnifiedFlowProjectionTest,WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingPublicApiContractTest.java
      - atf-reporting/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

</details>
