<a id="atf-reporting-tests---independent-oracles-and-source-acceptance--jar"></a>
<a id="atf-reporting-tests--oracole-independente-și-acceptanță-sursăjar"></a>
# Feedback Reporting Tests

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Acest registru urmărește lacunele din fixture-uri și oracole. [Ghidul modulului](../../../atf-reporting-tests/README.md) enumeră probele permanente. [Registrul bibliotecii](../ATF_Reporting_Feedback.md) urmărește lacunele de implementare.

<a id="report-test-sql-steps-116--probe-dedicate-sql"></a>
## REPORT-TEST-SQL-STEPS-116 — Matricea de regresie SQL

**88/100 · Reporting Tests.** [Contractul SQL propus](../ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) cere fixture-uri neutre care primesc fapte deja capturate. J2 deține execuția aplicației și adopția.

<a id="concrete-inputs-for-j0-components---2026-11-01"></a>
<a id="intrări-concrete-pentru-componentele-j0--2026-11-01"></a>
| Probă | Cazuri necesare |
|---|---|
| Identitate | Titluri repetate, fază ori ID greșit și dovadă mutată la un vecin |
| Date | Rezultate goale, parțiale și populate, coloane și rânduri duplicate, NULL, zecimale exacte și valori lungi |
| Limite și mascare | Sub, la și peste fiecare limită, setări invalide, text escapat, încărcare cumulată și scanarea tuturor canalelor de publicare |
| Verdict și ciclu de viață | Eroare SQL așteptată sub PASS, cauză FAIL originală, captură parțială, setup ori cleanup eșuat și publicare fără reluarea execuției |
| Browser | Tastatură, panou îngust, ultimul rând și ultima coloană, reîncărcare și revenire la execuția sursă exactă |

Închiderea cere cazuri negative independente, Extent și fallback pe sursă și JAR fizic și o recipisă care leagă cazul, faza, execuția și limitele active.

<a id="android-observation-routes"></a>
<a id="observation-routes-and-large-publication-follow-up"></a>
<a id="rute-de-observație-și-urmărirea-publicațiilor-mari"></a>
## Dovezi Android — rute de observație

**Deschis · Reporting Tests.** Compară o captură media explicită, THEN fără comparații și intrarea doar cu OBSERVE, în fluxuri individuale și unificate. Proba neutră trebuie să distingă rutele care publică imaginea și verdictul de cele care refuză intrarea nesuportată.

J0 califică publicarea pe sursă și JAR. J4 răspunde de captura pe dispozitiv și de acceptanța aplicației. [Contractul capturii și al vizualizatorului](../../reporting/ATF_Inline_Audit_Contract.md#full-image-viewer-target)

<a id="report-test-audit-60---identifiable-evidence-for-each-scenario"></a>
<a id="report-test-audit-60--o-dovadă-identificabilă-pentru-fiecare-scenariu"></a>
<a id="proof-required-for-handoff"></a>
<a id="dovada-cerută-pentru-handoff"></a>
## Verificarea responsabilității dovezilor

[Probe permanente pe sursă și JAR](../../../atf-reporting-tests/README.md#reporting-evidence-ownership-probes) · [Dovezi de eșec în release](../../../release/reporting-failure-audit/README.md)

<a id="report-test-fallback-result-width-101-cell-geometry-result"></a>
<a id="report-test-fallback-result-width-101--geometria-celulei-result"></a>
[Proba indicatorului RESULT](../../../atf-reporting-tests/README.md#probe-de-lizibilitate-a-panoului) · [Dovezi în release](../../../release/reporting-result-badge/README.md)

<a id="public-adapter-and-api-client-boundary"></a>
<a id="limita-adaptorului-public-și-a-clientului-api"></a>
<a id="report-unit-baseline-149--restore-the-complete-existing-unit-gate"></a>
<a id="report-test-controls-150--reconcile-existing-java-changes-at-the-real-review-base"></a>
<a id="report-test-setup-153--inițializare-browser-cu-termen-propriu"></a>
[Verificarea API-ului și a adaptoarelor](../../../release/reporting-public-api/README.md) · [Setup și verdict în browser](../../../atf-reporting-tests/README.md#setup-browser-și-verdict-terminal) · [Controale verificate](../../governance/ATF_Test_Changes_Baseline.md)

Controlul tehnic păstrează revizia originală a ciclului de viață al browserului. O schimbare nouă se verifică împreună cu baza Git și dovezile ei.

<details>
<summary><strong>Control tehnic — REPORT-BROWSER-LIFECYCLE-154-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-BROWSER-LIFECYCLE-154-CONTROL
    status: ACTIVE
    base: 2f33813701b47e362b8091c6aca7c1c2b602727d
    expires: 2026-11-25
    reason: "Izoleaza selectia originala si lifecycle-ul SDK. Executa un singur plan Jupiter si clasifica discovery in bugetul de verificare. Confirma iesirea arborelui Chromium detinut de worker pe Windows. Pastreaza asertiunile si pragurile originale, inclusiv cleanup-ul global legacy."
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
[Catalogul de release Reporting](../../../release/reporting/README.md) · [Durata scenariului](../../../release/reporting-scenario-duration/README.md) · [Pornirea la rece a browserului](../../../release/reporting-browser-startup/README.md)

<details>
<summary><strong>Control tehnic pentru resursele runtime Reporting</strong></summary>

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
<summary><strong>Înlocuirea raportului și păstrarea dovezii de eșec</strong></summary>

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
<summary><strong>Responsabilitatea pentru probele Reporting de compatibilitate și proiecție</strong></summary>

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
