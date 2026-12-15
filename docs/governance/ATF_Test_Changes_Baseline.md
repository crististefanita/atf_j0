<a id="atf--test-change-control-register"></a>
<a id="atf--registrul-de-control-al-schimbărilor-de-teste"></a>
# ATF — test change control register

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

The register covers verified changes to producer libraries, generic Reporting regressions and their governance.

- **Consumer ownership.** J1 owns Shop and AutoEx journeys, application UI acceptance, and the shared UI and Validation modules.
- **Historical controls.** Audit the original scope in `docs/ATF_Test_Changes_Baseline.md` at `caf798e7f1ee453efca75e72129beea0ef925ba2` (EN) or `472d53ede58d480be5a3d7ddb474140d950f6113` (RO).

| Reader question | Where to find the answer |
|---|---|
| What behavior still needs correction? | [Feedback register](../feedback/README.md): requirement, gap, criterion, and missing evidence |
| What test change is still in progress? | ACTIVE blocks in owner feedback, indexed in the [feedback register](../feedback/README.md) |
| Which verified difference still needs follow-up through integration? | [Verified technical controls](#verified-technical-controls): only VERIFIED |
| How does governance verify it? | [ATF Tests README](../../atf-tests/README.md#test-change-governance): schema, executable rules, and CI |

<a id="business-purpose"></a>
<a id="scop-business"></a>
## Business purpose

Changing a test must preserve confidence in the behavior it verifies. The technical control links the change to its requirement and reproducible evidence.

| Objective | Intended result | Acceptance criterion |
|---|---|---|
| Regression confidence | changes preserve the contract or explain its change | explicit requirement and relevant evidence, including negative cases |
| Clear review | reason, scope, and evidence can be traced together | one eligible control per path and baseline |
| Current documentation | readers distinguish delivered behavior from remaining work | owner contract, gaps in feedback, temporary Git control |

These objectives provide context for the register. Concrete functional requirements and their priority remain with the domain owner and are indexed in the [feedback register](../feedback/README.md).

<a id="context-and-responsibilities"></a>
<a id="context-și-responsabilități"></a>
## Context and responsibilities

| Layer | Question | Responsible owner and outcome |
|---|---|---|
| Business need | Why is this behavior needed? | product/consumer owner: desired outcome and priority |
| Requirement / contract | What must the system do? | domain owner: criteria in feedback, then a stable contract in its documentation |
| Rule | Which invariant must be preserved? | module/governance owner: documented rule and executable guard |
| Acceptance test | How do we demonstrate the behavior? | test owner: suitable unit, component, integration, or E2E test |
| Change control | Which Git difference do we cover? | change author: baseline, exact paths, reason, expiry, and Maven command |
| Integration | When do we remove the entry? | integrator: checks the diff against the new base and keeps the contract with its owner |

A single person may fill several roles; decisions and evidence remain distinct. VERIFIED describes verification of the technical increment, while business acceptance is decided separately against the requirement criteria.

<a id="usage-rules"></a>
<a id="reguli-de-folosire"></a>
## Usage rules

| Rule | Application |
|---|---|
| Exact scope | a control covers only declared paths and the resolved Git base; deletions require allowDelete: true |
| Single transfer | when moving to VERIFIED, move the entry from owner feedback into this baseline; keep its ID and avoid duplicate eligible owners |
| Native evidence | The selected original reports must contain the refusal and the accepted review. The verified control points to their external digest. |
| Local status | verifying an increment allows its promotion; the functional requirement remains open while any criteria are unmet |
| Removal from register | remove the control when the diff against the gate base no longer contains the covered changes; a new commit alone is insufficient |
| Reconciliation | expiry or a different baseline requires review of the control and evidence; do not extend or rebase it automatically |

- An ACTIVE control lists both paths for a rename and permits deletion of the old path.
- A VERIFIED control keeps the exact paths and Git base.
- The command identifies the native selection. The digest binds the original reports to the reviewed source.

The field schema and exact file protection are defined once in [test change governance](../../atf-tests/README.md#test-change-governance). The parser reads testChanges blocks from every Markdown document in docs/feedback and this baseline; active controls stay with the owner feedback rather than in a separate register.

<a id="lifecycle"></a>
<a id="ciclul-de-viață"></a>
## Lifecycle

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Need["Requirement"] -->|defines| Active["ACTIVE"]
    Active -->|verifies| Proof["Tests"]
    Proof -->|promotes| Docs["Documentation"]
    Proof -->|transfers| Verified["VERIFIED"]
    Verified -->|diff is in base| Remove["Removal"]
```

<details>
<summary><strong>Legend — acceptance, transfer, and removal</strong></summary>

- ACTIVE tracks work in progress in the owner document feedback.
- Relevant tests verify the change scope; promote the demonstrated contract
  before removing the corresponding feedback gap.
- VERIFIED retains only a verified increment control that still appears
  in the diff; transfer does not automatically close the entire functional requirement.
- If the diff no longer requires the control, remove the entry directly;
  VERIFIED is not a required archive stage.
- Stable documentation remains with the owner after the technical entry is removed.

The short labels shall be kept as follows:

| In diagram | Full meaning |
|---|---|
| Requirement | Requirement and criterion |
| ACTIVE | ACTIVE control in owner feedback |
| Tests | Relevant tests |
| Documentation | Owner documentation |
| VERIFIED | VERIFIED control |
| Removal | Removal from the register |
| verifies | verifies the increment |
| promotes | promotes the contract |
| transfers | transfers the control |

</details>

<a id="verified-technical-controls"></a>
## Verified technical controls <a id="controale-tehnice-verificate"></a>

<details>
<summary><strong>Technical control — DOC-ROOT-OVERVIEW-20261121</strong></summary>

```yaml
testChanges:
  - id: DOC-ROOT-OVERVIEW-20261121
    status: VERIFIED
    base: 97d0968854326bb266be98a80791b49b86008234
    expires: 2026-11-30
    reason: "Government executive presentation and J0-J7 routes from README root."
    proof: >-
      mvn -pl atf-test-auto-ex,atf-test-practice-shop,atf-tests -am
      "-Dtest=AutoExBackendRecoveryComponentTest,ShopBackendRecoveryComponentTest,WholeAtfGovernanceSuiteTest"
      "-Datf.governance.testChanges.baseRef=97d0968854326bb266be98a80791b49b86008234"
      "-Datf.test.heap.max=384m"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
```

</details>

<details>
<summary><strong>YAML register — VERIFIED controls and their exact scopes</strong></summary>

```yaml
testChanges:
  - id: CONSUMER-SHOP-API-TEST-11
    status: VERIFIED
    base: 9b0860bfc734df570c7512b76aa5dbb559527b7d
    expires: 2026-11-25
    reason: "Move the two API contracts and the fixture into the canonical namespaceul api.network, keeping the 19 methods and decoding the query. The fixture introduces observations via the public inspector; a new large distinguishes the query drawn up at the capture of the pathogen and the converted value query. Runtime record be made private; the face of the map converts observations and executions Core without exposing the internal callback or alias. The suite keeps the selection and governance protects the new border; it takes the uniform guard from CONSUMER-AUTOEX-RUNTIME-10 to the same base."
    proof: mvn -pl atf-test-practice-shop,atf-tests -am "-Dtest=ShopComponentSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9b0860bfc734df570c7512b76aa5dbb559527b7d" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
  - id: CONSUMER-ACCOUNT-SCOPE-02
    status: VERIFIED
    base: 9b0860bfc734df570c7512b76aa5dbb559527b7d
    expires: 2026-11-26
    reason: "Deploy the explicit scope and move the required runtime factories directly into feedback; keep the entire previous contract ConsumerModuleArchitectureGovernanceTest and take over its unique control ownership, keep Shop account samples, add the actual lifecycle Jupiter and strengthen the main without JUnit / Kit, without relaxing the thresholds or external eighty-inus."
    proof: mvn -pl atf-test-kit,atf-test-practice-shop,atf-tests -am "-Dtest=ScopedTestValueTest,TestRunScopeComponentTest,ShopComponentSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9b0860bfc734df570c7512b76aa5dbb559527b7d" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-kit/pom.xml
      - atf-test-kit/src/test/java/atf/api/testkit/scope/ScopedTestValueTest.java
      - atf-test-kit/src/test/java/atf/api/testkit/scope/TestRunScopeComponentTest.java
  - id: REPORT-BODY-AUDITOR-OWNER-09
    status: VERIFIED
    base: 9b0860bfc734df570c7512b76aa5dbb559527b7d
    expires: 2026-11-24
    reason: "Explicit review of the body auditor against the common live base 9b0860b; distinguishes the confirmed absence of missing catch and literal null, covers JSON fallback without relaxing controls. The three existing ObservedRequestEvidenceComponentTest, ObservedRequestFixture and UiApiVerdictProjectionProbe keep the unique REPORT-OBSERVED-OWNER-LIVE-08 owner and include reinforcements for QUERY, retry and real headers."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=AtfReportingUnitSuite,AtfReportingComponentSuite,AtfReportingIntegrationSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9b0860bfc734df570c7512b76aa5dbb559527b7d" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/request/ObservedBodyAuditComponentTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/contract/ApiReportContractAuditorTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/support/request/LiveClientHeaderProbe.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/html/contract/HtmlReportStaticContractTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/audit/section/CategoriesAndEvidenceSectionValidatorTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/api/ApiJsonEvidenceAuditor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/mock/MockReportContractAuditor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportEvidenceLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportUiLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/ApiJsonEvidenceExtractor.java
  - id: REPORT-INVALID-CAPTURE-03
    status: VERIFIED
    base: b9b1325c28d665be6289bb2cf9286666513e7a05
    expires: 2026-11-24
    reason: "Add invalid and non-PNG payloads64 to the Extent / fallback matrix without removing cases integrated in parallel; check for lack of false links and preserve the original cause."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=UiAuditLifecycleTest,ReportEvidenceProfileIntegrationTest,ReportScreenshotTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/UiAuditLifecycleTest.java
  - id: REPORT-CLIENT-METADATA-01
    status: VERIFIED
    base: a23c76e662516504f55a4369c58ca98bbf2f26ec
    expires: 2026-10-30
    reason: "Check that the Generic System Client alternative remains neutral when consumer metadata is missing."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=ReportEnvironmentSnapshotTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/configuration/ReportEnvironmentSnapshotTest.java
  - id: REPORT-ASSET-CLEANUP-LOCK-05
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-24
    reason: "Probe both forms of Windows lock, boaded exhaustion and interruption, without changing the ceiling of the cleanup or ignoring publication errors. The exact review of the file confirms the same basic content in 5eb3fd3 and b9b1325; control uses the common base of the gate without expanding the paths; promotion follows the execution of the samples."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=ExtentReportAssetCleanupTest,AtfReportingComponentSuite,UiFailureReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/markup/ExtentReportAssetCleanupTest.java
  - id: REPORT-FAILURE-CLIENT-COMPONENT-04
    status: VERIFIED
    base: 7b365028ac8356960614e35023556e757311e633
    expires: 2026-11-24
    reason: "Keep original and parallel cases; add the policy matrix, Extent / fallback snapshots and the no-action case, keeping the Client exactly once and the state of the catch in a typed vocabulary."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/UiAuditLifecycleTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/extent/session/ExtentReportSessionContractTest.java
  - id: UI-API-TYPED-ONLY-01
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-23
    reason: "Direct request for the removal of horses legacy UI_API; mechanical migration of samples and component / guard test for the unique typed model without relaxing contracts."
    proof: mvn -pl atf-reporting-tests,atf-test-practice-shop,atf-test-auto-ex,atf-tests -am "-Dtest=UiApiValidationContractComponentTest,AtfReportingComponentSuite,ShopComponentSuite,AutoExComponentSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=5eb3fd3cb099fc67b49be3c17de564db63755db7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/validation/UiApiValidationFixtures.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/profile/ReportEvidenceProfileIntegrationTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/ExtentReportUiEvidencePublishingTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/ScrollableTableReportFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ExtentReportDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/auth/ApiAuthenticationSchemaContractTest.java
  - id: REPORT-OPEN-GAPS-COMPONENT-03
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-23
    reason: "Keep all the Network cases at the UI component, reclassify the publication of HTML as a component sample and check the reason for the capture and client neutral or explicitly redacted. The deletion of the old path Network is already authorised by UI-NETWORK-CAPTURE-PROOFS-01."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingComponentSuite,ExtentReportUiFailureEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/network/NetworkCaptureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/network/ReportNetworkCaptureLocators.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/UiAuditLifecycleTest.java
  - id: REPORT-NATIVE-CLOCK-LAYER-03
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-23
    reason: "Accurate the ReportingTimestampComponentTest native sample in the finished standalone inventory without allowing any further imports or expanding the browser allowlist."
    proof: mvn -pl atf-test-kit -am test
    paths:
      - atf-test-kit/src/test/java/atf/api/testkit/AtfTestLayerArchitectureTest.java
      - atf-reporting/src/test/java/atf/api/reporting/standalone/ReportingTimestampComponentTest.java
  - id: API-BODY-SECURITY-COMPONENT-02
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-23
    reason: "Check live samples for multipart editing and whitespace fidelity at the Reporting host, with common neutral fixture, without eliminating or relaxing existing assertions."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=ApiMultipartBodyComponentTest,ApiWhitespaceBodyComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/evidence/ApiBodyArtifactFixture.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/evidence/ApiMultipartBodyComponentTest.java
  - id: CONSUMER-PROOF-CONSOLIDATION-01
    status: VERIFIED
    base: 0f6a95265024a78c20754d5c18937d24434a2d2d
    expires: 2026-11-23
    reason: "Complete neutral evidence and negative cases without doubling the live-based consolidated contracts; keep DTO-uri and consumer artifact safety."
    proof: mvn -pl atf-test-kit,atf-reporting-tests,atf-test-practice-shop,atf-test-auto-ex,atf-tests -am -Dtest=FailureAwareCleanupTest,TestRunInitializationTest,ApiRetryProjectionContractTest,ApiManualReplayProjectionTest,ReportPhaseDiagnosticPublicationComponentTest,ApiAuthenticationSchemaContractTest,ReportEvidenceProfileTest,ShopComponentSuite,AutoExComponentSuite,AtfReportingComponentSuite,WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=0f6a95265024a78c20754d5c18937d24434a2d2d -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-kit/src/test/java/atf/api/testkit/lifecycle/FailureAwareCleanupTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/auth/ApiAuthenticationSchemaContractTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/diagnostic/ReportPhaseDiagnosticPublicationComponentTest.java
  - id: CORE-HTTP-VOCABULARY-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Existing samples for the common HTTP vocabulary extracted in parallel; verification without modification of implementation or tests."
    proof: mvn -pl atf-core -am -Dtest=ApiUrisTest,HttpHeaderProfilesTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-core/src/test/java/atf/api/core/http/protocol/ApiUrisTest.java
      - atf-core/src/test/java/atf/api/core/http/protocol/HttpHeaderProfilesTest.java
  - id: REPORT-AUDIT-RECONCILIATION-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Strict rebuilding of fields and query, phase navigation, historical retention of capture and opening of image, replenished with the collapsed source."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ApiReportContractAuditorTest,ApiReportRenderedEvidenceComponentTest,ExtentReportDisclosureBrowserComponentTest,ReportAssetSizeBudgetTest,SelectedApiTestsReportUiTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/contract/ApiReportContractAuditorTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/ApiReportRenderedEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/ApiReportRenderedEvidenceProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportEvidenceLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportTreeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/api/ApiReportContractValidation.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/EvidenceSectionExtractor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditContext.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/lifecycle/UiAuditFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/module/ExtentSectionAuditModule.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ExtentReportDisclosureBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ExtentReportDisclosureProbe.java
  - id: CONSOLE-DEFAULTS-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Default details of UI / API console with YAML override and verifiable wiring."
    proof: mvn -pl atf-console,atf-reporting-tests,atf-tests,atf-test-practice-shop -am -Dtest=AtfConsoleConfigurationLoaderTest,AtfConsoleReporterTest,ReportingTestConsoleTest,ApiModuleFactoryTest,ConsoleDefaultsGovernanceTest,ShopConsoleTelemetryTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-console/src/test/java/atf/api/console/AtfConsoleConfigurationLoaderTest.java
      - atf-console/src/test/java/atf/api/console/AtfConsoleReporterTest.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/console/ReportingTestConsole.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/console/ReportingTestConsoleTest.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/junit/ApiTestFixture.java
      - atf-reporting-tests/src/test/java/atf/api/execution/ApiModuleFactory.java
      - atf-reporting-tests/src/test/java/atf/api/execution/ApiModuleFactoryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportAuditSetup.java
      - atf-tests/src/test/java/atf/api/tests/governance/console/ConsoleDefaultsGovernanceTest.java
  - id: TEST-CHANGE-GOVERNANCE-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Explicit governance of changes in tests and negative political evidence."
    proof: mvn -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=521135291e642194294f9734ee1410ede0f19ef6 -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeRequest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChanges.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChangesTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
  - id: REPORT-AUDIT-INPUT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Checking the existing changes for the selection of the UI audit input."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ReportAuditInputsTest,AtfTestLayerArchitectureTest,FailureEvidenceFlowTest,ReportNavigationAggregationFlowTest,StaticUiExtentReportContractTest,DeclarativeUiTestArchitectureTest,UiTestLayerArchitectureTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/FailureEvidenceFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/navigation/ReportNavigationAggregationFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditInputs.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/uireport/browser/UiReportContractFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/ReportAuditInputsTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/uireport/browser/UiReportContractInputFactory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportScreenValidationLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/ScreenValidationSectionExtractor.java
  - id: REPORT-EVIDENCE-STATIC-GATE-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The structural contract must reject UI / API areas even if the selectors exist in CSS."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ReportEvidenceStyleContractTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/evidence/ReportEvidenceStyleContractTest.java
  - id: UI-CHECKPOINT-CONTEXT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The internal context of UI checkpoint shall not be published as a synthetic HTTP quest."
    proof: mvn -pl atf-reporting-tests -am -Dtest=UiCheckpointEvidenceProjectionTest,ExtentReportUiEvidencePublishingTest,ExtentReportDisclosureBrowserComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/contract/UiCheckpointEvidenceProjectionTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/ExtentReportUiEvidencePublishingTest.java
  - id: TEST-LAYER-COMPOSITION-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The inventory recognizes the canonical layer by compound annotations without relaxing the uniqueness."
    proof: mvn -pl atf-test-kit -am -Dtest=AtfTestLayerArchitectureTest test
    paths:
      - atf-test-kit/src/test/java/atf/api/testkit/AtfTestLayerArchitectureTest.java
  - id: REPORT-DISCLOSURE-CONTRACT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The static guard needs to check the live helper for all direct panels."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ExtentReportInteractionContractTest,ExtentReportDisclosureBrowserComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/extent/session/ExtentReportInteractionContractTest.java
  - id: REPORT-TABLE-ALLOCATION-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Reconciliation of the integrated budget reuses the canvas and the classification of headers; the guard checks the new mechanism without relaxed thresholds."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ReportAssetSizeInventoryTest,ReportAssetSizeBudgetTest,ValidationTableLayoutComponentTest,TableViewportBrowserComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/ValidationTableLayoutComponentTest.java
  - id: TABLE-VIEWPORT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The common view policy for any data table, including SETUP and assertions."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ReportTableViewportComponentTest,TableViewportBrowserComponentTest,AtfReportEvidenceCssTest,AtfReportOverviewCssTest,CategoryCardinalityBrowserFixtureTest,ReportApiViewportParityComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/markup/table/ReportTableViewportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/theme/css/AtfReportOverviewCssTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/table/TableViewportBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportReportFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/table/TableViewportLocators.java
  - id: REPORT-UI-OUTPUT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Separating the UI output configuration for the eight-class limit without changing the behavior or validars E2E."
    proof: mvn -pl atf-reporting-tests,atf-tests -am -Dtest=UiReportSubdirectoryTest,SelectedApiTestsReportUiTest,WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=521135291e642194294f9734ee1410ede0f19ef6 -Dsurefire.failIfNoSpecifiedTests=false test
    allowDelete: true
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/UiReportSubdirectory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/UiReportSubdirectoryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/ReportingTestResources.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/output/UiReportSubdirectory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/output/UiReportOutputDirectory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/output/UiReportSubdirectoryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/configurable/CategoryCardinalityBrowserFixtureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/UiFailureReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/section/SelectedApiTestsReportUiTest.java
  - id: REPORT-EXCHANGE-PARITY-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Global semantic expansion and same projection of API capture with explicit unknown durations."
    proof: mvn -pl atf-reporting-tests,atf-test-practice-shop -am -Dtest=ReportBulkDisclosureComponentTest,ReportTransportTimingTest,ApiExchangeParityComponentTest,ApiReplayRedactionBoundaryTest,ShopComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportBulkDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ReportBulkDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/disclosure/ReportBulkDisclosureLocators.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/timing/ReportTransportTimingTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/evidence/ApiReplayRedactionBoundaryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ApiExchangeParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/parity/ApiExchangeParityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/parity/ApiExchangeParityLocators.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/acceptance/ApiAcceptancePublisher.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/support/CoreReportPortsAdapter.java
  - id: REPORT-DISCLOSURE-ARIA-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The Java native discards must synchronize the open and the area-expanded including in the selected copy."
    proof: mvn -pl atf-reporting-tests -am -Dtest=EvidenceDisclosureAriaComponentTest,ExtentReportDisclosureBrowserComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/EvidenceDisclosureAriaComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/EvidenceDisclosureAriaProbe.java
  - id: API-AUTH-SCHEMA-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "The common auth scheme must keep the profile and mechanism distinct after redaction."
    proof: mvn -pl atf-reporting-tests,atf-test-practice-shop -am -Dtest=ApiAuthenticationSchemaContractTest,ReportAuthObservationTest,ExtentReportUiEvidencePublishingTest,ShopComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/auth/ApiAuthenticationSchemaContractTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/api/ReportAuthObservationTest.java
  - id: REPORT-API-UNIFORMITY-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Technical control for the cutting of API / UI evidence, the ownerships of verdicts and common interactions."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ReportPhaseDiagnosticTest,ReportPhaseAuditBrowserComponentTest,ExtentReportRuntimeTestsComponentTest,HtmlReportViewsTest,AtfReportMarkupTest,ExtentReportRuntimeScriptTest,ExtentReportRuntimeNavigationComponentTest,ExtentReportDisclosureBrowserComponentTest,ReportApiViewportParityComponentTest,AtfReportEvidenceCssTest,ReportEvidenceMarkupTest,ExtentReportSessionContractTest,HtmlReportSessionTest,AtfReportSemanticSnapshotTest,ExtentReportUiEvidenceRenderingTest,ExtentReportUiFailureEvidenceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/html/HtmlReportViewsTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/markup/AtfReportMarkupTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/runtime/tests/ExtentReportRuntimeTestsComponentTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/runtime/section/ExtentReportRuntimeNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportApiViewportParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/viewport/ReportApiViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/disclosure/ReportDisclosureLocators.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/theme/evidence/AtfReportEvidenceCssTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/evidence/markup/ReportEvidenceMarkupTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/extent/session/ExtentReportSessionContractTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/html/HtmlReportSessionTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/semantic/AtfReportSemanticSnapshotTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/ExtentReportUiEvidenceRenderingTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/ui/ExtentReportUiFailureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/diagnostic/ReportPhaseDiagnosticTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportPhaseAuditBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/diagnostic/ReportPhaseAuditProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/diagnostic/ReportPhaseAuditLocators.java
  - id: ANN-INFRA-EXTRACTION-01
    status: VERIFIED
    base: da4327b5dea8476b719779da055d445d8b2d4e48
    expires: 2026-11-21
    reason: "Extract the setup output and document targets in TestKit with solving and integration samples; the filesystem boundary is checked by symlink or junction."
    proof: mvn -pl atf-test-kit,atf-reporting-tests,atf-tests -am -Dtest=ReportOutputDirectoryTest,AtfUiConfigurationLoaderTest,UiReportSubdirectoryTest,WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=da4327b5dea8476b719779da055d445d8b2d4e48 -Dsurefire.failIfNoSpecifiedTests=false test
    allowDelete: true
    paths:
      - atf-test-kit/src/test/java/atf/api/testkit/output/ReportOutputDirectoryTest.java
      - atf-test-kit/src/test/java/atf/api/testkit/output/ReportOutputSymlinkFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/AtfUiConfigurationLoaderTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/output/UiReportSubdirectoryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/uireport/browser/UiReportContractInputFactory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/failure/UiFailureReportFactory.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditContext.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/runtime/SectionAuditPreconditions.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/ApiScenarioSetupCatalog.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportSetupDeclarations.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/plan/ApiSelectionMockPublisherComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/plan/ApiScenarioManifestTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/architecture/DeclarativeUiTestArchitectureTest.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/ApiScenarioSetupCatalogTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/UiConfiguration.java
  - id: ANN-CONSOLE-MESSAGES-01
    status: VERIFIED
    base: da4327b5dea8476b719779da055d445d8b2d4e48
    expires: 2026-11-22
    reason: "It implements the AtfConsoleMessages-typed policy and applies one-time single-link to Shop UI / API and Reporting API tests."
    proof: mvn "-pl=atf-test-kit,atf-console,atf-reporting-tests,atf-test-practice-shop,atf-tests" -am "-Dtest=AtfConsoleMessagePolicyResolverTest,AtfConsoleMessagePolicyTest,AtfConsoleTestExtensionIntegrationTest,UsersApiTests,RequestVariantsApiTests,ApiHeadersAndEdgeCasesTests,ShopApiContractReportComponentTest,ShopPurchaseE2eTest,ShopUiOnlyPurchaseE2eTest,ShopUiOnlySingleFlowPurchaseE2eTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=da4327b5dea8476b719779da055d445d8b2d4e48" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-console/pom.xml
      - atf-test-kit/src/test/java/atf/api/testkit/console/AtfConsoleMessagePolicyResolverTest.java
      - atf-console/src/test/java/atf/api/console/junit/AtfConsoleMessagePolicyTest.java
      - atf-reporting-tests/src/test/java/atf/api/tests/api/headers/ApiHeadersAndEdgeCasesTests.java
      - atf-reporting-tests/src/test/java/atf/api/tests/api/requests/RequestVariantsApiTests.java
      - atf-reporting-tests/src/test/java/atf/api/tests/support/junit/ApiResourceTestBase.java
      - atf-console/src/test/java/atf/api/console/junit/AtfConsoleTestLifecycleTest.java
      - atf-console/src/test/java/atf/api/console/junit/AtfConsoleTestExtensionIntegrationTest.java
  - id: REPORTING-LIVE-SURFACE-01
    status: VERIFIED
    base: da4327b5dea8476b719779da055d445d8b2d4e48
    expires: 2026-11-22
    reason: "Check the live area of evidence failure, locators and component tests of the reporting without separating the implementation from the observable browser contract."
    proof: mvn -pl atf-reporting-tests,atf-tests -am -Dtest=ExtentReportRuntimeEvidenceComponentTest,ExtentReportUiFailureEvidenceTest,FailureEvidenceFlowTest,CategoryCardinalityBrowserFixtureTest,ReportUiLocatorsTest,ApiReportRenderedEvidenceComponentTest,WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=da4327b5dea8476b719779da055d445d8b2d4e48 -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-reporting-tests/src/test/java/atf/api/reporting/runtime/evidence/ExtentReportRuntimeEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/configurable/CategoryCardinalityBrowserFixtureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/failure/UiFailureReportDynamicEngine.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/UiFailureReportInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportScreenValidationLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportEvidenceLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportTreeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportUiLocators.java
  - id: REPORT-LARGE-ARTIFACT-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Checking the JVM budget configurably and the integrity of the evidence from bulky reports."
    proof: mvn -pl atf-reporting-tests -am -Dtest=ExtentReportFinalizerBoundaryTest,LargeReportPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - pom.xml
      - atf-reporting-tests/src/test/java/atf/api/reporting/extent/session/ExtentReportFinalizerBoundaryTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/extent/publication/LargeReportPublicationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/api/reporting/support/publication/LargeReportPublicationProbe.java
  - id: ANN-CHANNEL-01
    status: VERIFIED
    base: 521135291e642194294f9734ee1410ede0f19ef6
    expires: 2026-11-21
    reason: "Channel typed solved and applied to Shop adapters with neutral test and preflight."
    proof: mvn -pl atf-test-kit,atf-test-practice-shop,atf-reporting-tests,atf-tests -am -Dtest=AtfTestChannelResolverTest,ShopE2eTestSupportTest,ShopArchitectureTest,UiThenDisclosureSanityTest,WholeAtfGovernanceSuiteTest -Datf.governance.testChanges.baseRef=521135291e642194294f9734ee1410ede0f19ef6 -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-test-kit/src/test/java/atf/api/testkit/channel/AtfTestChannelResolverTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/sanity/UiThenDisclosureSanityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/ExtentReportingE2eSuite.java
```

</details>

<details>
<summary><strong>Verified controls — Timeline and duration inspection</strong></summary>

```yaml
testChanges:
  - id: REPORT-TIMELINE-PROJECTION-21
    status: VERIFIED
    base: 77a297d9273eae12934c0d62a5a11784deeffe85
    expires: 2026-11-26
    reason: "Component samples for the total and the Timeline chart of the canonical durations of classes, with native values outdated, zero, fallback, duplicate names and refresh idempotent; keep existing cases and revised bases, without relaxing the lasting contract."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=OverviewDurationProjectionComponentTest,ExtentReportDurationRuntimeComponentTest,ExtentReportRuntimeScriptTest,ReportAssetSizeBudgetTest,ApiReportRenderedEvidenceComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=77a297d9273eae12934c0d62a5a11784deeffe85" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportDurationRuntimeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/duration/OverviewDurationProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/OverviewDurationProjectionProbe.java
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.html
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.js
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/ApiReportDurationProjectionAuditor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/ApiReportDurationDomInspector.java
      - atf-reporting-tests/src/test/resources/atf/reporting/inspection/duration-projections.js
  - id: REPORT-TIMELINE-REVIEW-22
    status: VERIFIED
    base: 490a0f274d71ec4bb288b01655e60f768daa74ba
    expires: 2026-11-26
    reason: "Component samples for the total and the Timeline chart of the canonical durations of classes, with native values outdated, zero, fallback, duplicate names and refresh idempotent; keep existing cases and revised bases, without relaxing the lasting contract."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=OverviewDurationProjectionComponentTest,ExtentReportDurationRuntimeComponentTest,ExtentReportRuntimeScriptTest,ReportAssetSizeBudgetTest,ApiReportRenderedEvidenceComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=490a0f274d71ec4bb288b01655e60f768daa74ba" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportDurationRuntimeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/duration/OverviewDurationProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/OverviewDurationProjectionProbe.java
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.html
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.js
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/ApiReportDurationProjectionAuditor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/ApiReportDurationDomInspector.java
      - atf-reporting-tests/src/test/resources/atf/reporting/inspection/duration-projections.js
  - id: REPORT-TIMELINE-MIGRATION-23
    status: VERIFIED
    base: 9d444354620b904f736302a2217f35e38ee5a875
    expires: 2026-11-26
    reason: "Component samples for the total and the Timeline chart of the canonical durations of classes, with native values outdated, zero, fallback, duplicate names and refresh idempotent; keep existing cases and revised bases, without relaxing the lasting contract."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=OverviewDurationProjectionComponentTest,ExtentReportDurationRuntimeComponentTest,ExtentReportRuntimeScriptTest,ReportAssetSizeBudgetTest,ApiReportRenderedEvidenceComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9d444354620b904f736302a2217f35e38ee5a875" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/duration/OverviewDurationProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/OverviewDurationProjectionProbe.java
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.html
      - atf-reporting-tests/src/test/resources/atf/reporting/fixtures/overview-duration.js
      - atf-reporting-tests/src/test/resources/atf/reporting/inspection/duration-projections.js
```

</details>

<details>
<summary><strong>Verified controls — namespaces and consumer separation</strong></summary>

```yaml
testChanges:
  - id: GOV-NAMESPACE-MATCH-02
    status: VERIFIED
    base: 490a0f274d71ec4bb288b01655e60f768daa74ba
    expires: 2026-11-26
    reason: "Negative evidence on controlled sources for imports, qualified types, file shifting and Unicode Java escapes; keeps the restrictions boundary, exclude only examples from and literal comments and reject sources with invalid escape."
    proof: mvn -pl atf-core,atf-reporting-tests,atf-tests -am "-Dtest=AtfJavaSourceReferencesTest,ArchitectureModuleBoundaryTest,ApiTestBoundaryArchitectureTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=490a0f274d71ec4bb288b01655e60f768daa74ba" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/files/AtfJavaSourceReferencesTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/tests/architecture/ApiTestBoundaryArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
  - id: GOV-NAMESPACE-REVIEW-16
    status: VERIFIED
    base: 9d444354620b904f736302a2217f35e38ee5a875
    expires: 2026-11-25
    reason: "Negative executable samples for Java namespaces, normal import / static / wildcard, packaging, FQCN and moves. Comments and literals are examples, not dependencies; the actual adjacent reference remains prohibited. The business guard is reinforced, without new exceptions or thresholds."
    proof: mvn -pl atf-test-auto-ex,atf-test-practice-shop,atf-reporting-tests,atf-tests -am "-Dtest=AutoExComponentSuite,ShopComponentSuite,AtfReportingUnitSuite,AtfReportingComponentSuite,AtfReportingIntegrationSuite,WholeAtfGovernanceSuiteTest,AtfUiEvidenceResolverTest,AtfJavaSourceReferencesTest" "-Datf.governance.testChanges.baseRef=9d444354620b904f736302a2217f35e38ee5a875" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.test.heap.max=768m" test
    paths:
      - atf-core/src/test/java/atf/core/files/AtfJavaSourceReferencesTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/tests/architecture/ApiTestBoundaryArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfPackageCohesionGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
  - id: REPORTING-LAUNCHER-REVIEW-18
    status: VERIFIED
    base: 9d444354620b904f736302a2217f35e38ee5a875
    expires: 2026-11-26
    reason: "Review the new discovery sample against the original migration base; the existing alias is already covered by migration control, and the parallel laser control remains at its base. The sample does not open the browser or modify E2E selections."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingUiLauncherSelectionTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9d444354620b904f736302a2217f35e38ee5a875" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/governance/ReportingUiLauncherSelectionTest.java
  - id: REPORT-PREVIEW-LIVE-REVIEW-06
    status: VERIFIED
    base: e311d1d4305ba850876ae54faf1dbe0acec62bc0
    expires: 2026-11-26
    reason: "Explicit the four samples added live after snapshot; maintain their original control with 3219 base without re-bazaar. The samples pass on the reconciled composition, including 240/18, secret above limit, editorial, Fails and full verdict; do not change oracles, selections or guards-."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingPreviewBudgetTest,LegacyPreviewBudgetComponentTest,UiFailureCorrelationComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=e311d1d4305ba850876ae54faf1dbe0acec62bc0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/evidence/markup/ReportingPreviewBudgetTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/preview/LegacyPreviewBudgetComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/preview/LegacyPreviewBudgetProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/preview/ReportPreviewLocators.java
  - id: DOC-LINK-ANCHOR-01
    status: VERIFIED
    base: 3219ef1ff546369d00a006cfc7434644251c6f9a
    expires: 2026-11-26
    reason: "Reinforce the resolution of README links without relaxing existing rules; add negative evidence for missing fragment, Unicode, duplicates and fenced examples."
    proof: mvn -pl atf-tests -am "-Dtest=DocumentationAnchorGovernanceTest,DocumentationTargetGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=3219ef1ff546369d00a006cfc7434644251c6f9a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/MarkdownAnchorIndex.java
  - id: UI-FRAME-POINTER-METADATA-01
    status: VERIFIED
    base: 490a0f274d71ec4bb288b01655e60f768daa74ba
    expires: 2026-11-26
    reason: "The Reporting probe asserts the viewport and CSS scale actually resolved through overrides; this metadata does not imply repaired pointer coordinates inside an iframe."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=UiReportEnvironmentSnapshotFactoryTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=490a0f274d71ec4bb288b01655e60f768daa74ba" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/config/UiReportEnvironmentSnapshotFactoryTest.java
  - id: REPORT-RAW-PREVIEW-05
    status: VERIFIED
    base: 3219ef1ff546369d00a006cfc7434644251c6f9a
    expires: 2026-11-26
    reason: "Add samples for direct UI ports and the Fails projection in Extent / fallback. The budget includes ellipsis, previous redaction limitation, 240/18 limits are propagated through discords and the full verdict and budget JSON are kept; do not alter existing samples or the ceilings of the assets."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingPreviewBudgetTest,LegacyPreviewBudgetComponentTest,HtmlReportSessionTest,ExtentReportSessionLifecycleTest,ReportEvidenceJsonFormatterTest,ComponentAssertionStepReportTest,UiFailureCorrelationComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=3219ef1ff546369d00a006cfc7434644251c6f9a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/evidence/markup/ReportingPreviewBudgetTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/preview/LegacyPreviewBudgetComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/preview/LegacyPreviewBudgetProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/preview/ReportPreviewLocators.java
  - id: REPORT-NARROW-READABILITY-02
    status: VERIFIED
    base: 3219ef1ff546369d00a006cfc7434644251c6f9a
    expires: 2026-11-26
    reason: "Add nominal and negative samples for cells labelled to the width of the panel; keep the limits of the scroll, lack of overflow and values. Repeated labels on the mobile surface only replace the sticky visual header, and the existing check requires the label of each cell; the desktop keeps the sticky header."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=NarrowEvidenceReadabilityComponentTest,ReportTableViewportComponentTest,ReportApiViewportParityComponentTest,TableViewportBrowserComponentTest,ReportAssetSizeInventoryTest,ComponentAssertionStepReportTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=3219ef1ff546369d00a006cfc7434644251c6f9a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/readability/NarrowEvidenceReadabilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/NarrowEvidenceReadabilityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/NarrowEvidenceFailureFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/viewport/ReportApiViewportProbe.java
  - id: REPORT-ASSET-ASSERTION-DISCLOSURE-01
    status: VERIFIED
    base: 466a045e95a7336b183a7d75e0b369f8deb3082c
    expires: 2026-11-26
    reason: "It explicitly rebudgets only the ceilings exceeded by the source inventory and the typed assertion dissent; it keeps CSS and the total native and it proves the publication compacted."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportAssetSizeInventoryTest,ComponentAssertionStepReportTest,ExtentReportDisclosureBrowserComponentTest,WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
  - id: REPORT-COMPONENT-ASSERTION-STEP-01
    status: VERIFIED
    base: 466a045e95a7336b183a7d75e0b369f8deb3082c
    expires: 2026-11-26
    reason: "Check Extent discoloration for empty phases and nodes with evidence, plus the typed step of assertions in Extent and fallback; FAIL keeps the component owner, exact values and the Deeplink to the table, without the synthetic HTTP quest."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ComponentAssertionStepReportTest,ExtentReportDisclosureBrowserComponentTest,WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ExtentReportDisclosureBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ExtentReportDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/ComponentAssertionStepReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/diagnostic/ReportPhaseAuditLocators.java
  - id: REPORTING-LAUNCHER-06
    status: VERIFIED
    base: 490a0f274d71ec4bb288b01655e60f768daa74ba
    expires: 2026-11-26
    reason: "Declare ExtentReportingE2eSuite as canonical UI gate and keep the old launcher as a compatible alias; the discovery sample compares methods and temples that are parametric without browser or reduction of selection."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingUiLauncherSelectionTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=490a0f274d71ec4bb288b01655e60f768daa74ba" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingUiAuditSuite.java
      - atf-reporting-tests/src/test/java/atf/reporting/governance/ReportingUiLauncherSelectionTest.java
  - id: REPORT-UNIFIED-TABLES-01
    status: VERIFIED
    base: 9d444354620b904f736302a2217f35e38ee5a875
    expires: 2026-11-26
    reason: "Add only new component samples for aggregation UI-only cross-phase, Extent / fallback parity, terminal catch, police without catch and failure regression / UI + API; existing tests remain intact."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=UiCrossPhaseCompactFlowComponentTest,ReportEvidenceProfileIntegrationTest,ExtentUnifiedFlowMultipleScreenshotTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9d444354620b904f736302a2217f35e38ee5a875" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseCompactFlowComponentTest.java
  - id: REPORT-UI-FAILURE-CORRELATION-10
    status: VERIFIED
    base: 9b0860bfc734df570c7512b76aa5dbb559527b7d
    expires: 2026-11-25
    reason: "Correlate explicitly through the UI assertion identity published in the current scenario. Neutral checks cover direct/wrapped propagation, independent exceptions, equal-text identities, distinct channels and cleanup, retaining every earlier case. Main runtime retains AutoEx correlation; consumer moves and checks are tracked separately by CONSUMER-AUTOEX-RUNTIME-10."
    proof: mvn -pl atf-reporting-tests,atf-test-auto-ex,atf-tests -am "-Dtest=AtfReportingUnitSuite,AtfReportingComponentSuite,AtfReportingIntegrationSuite,AutoExComponentSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9b0860bfc734df570c7512b76aa5dbb559527b7d" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/failure/UiCheckpointFailureTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/failurecorrelation/UiFailureCorrelationFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiFailureCorrelationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportUiFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/UiFailureCorrelationComponentTest.java
  - id: REPORT-LIVE-CONTROL-04
    status: VERIFIED
    base: b9b1325c28d665be6289bb2cf9286666513e7a05
    expires: 2026-11-24
    allowDelete: true
    reason: "Explicit the current diffs of Network Relocation with all five cases and the facade of locators, Client sample and the final standalone inventory. Do not change the guards; reexecute the samples for the current base without automatically rebasing previous controls."
    proof: mvn -pl atf-reporting-tests,atf-test-kit -am "-Dtest=AtfReportingComponentSuite,AtfTestLayerArchitectureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportSessionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/network/NetworkCaptureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/network/NetworkCaptureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/network/ReportNetworkCaptureLocators.java
      - atf-test-kit/src/test/java/atf/testkit/AtfTestLayerArchitectureTest.java
  - id: SHOP-CAPTURE-01
    status: VERIFIED
    base: 0f6a95265024a78c20754d5c18937d24434a2d2d
    expires: 2026-10-30
    reason: "Probe Shop, API, and failure of the setup case without body or end screen shot."
    proof: mvn -pl atf-reporting-tests,atf-test-practice-shop -am "-Dtest=ShopComponentSuite,ReportEvidenceProfileIntegrationTest,ExtentUnifiedFlowMultipleScreenshotTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/ReportEvidenceProfileIntegrationTest.java
  - id: REPORT-ADJACENT-ORACLES-07
    status: VERIFIED
    base: 3219ef1ff546369d00a006cfc7434644251c6f9a
    expires: 2026-11-26
    reason: "It aligns three existing samples with live implementation without changing production for oracles. Unknown times and execution / publication sources keep structural gatecaps; values, precedence and lack of duplication are proven in the browser. Fails index keeps DURATION exclusively for API by common helper; CSS protects container, common legible font and zero border without redundant declarations, rejecting The other cases, budgets and controls remain intact."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=AtfReportingUnitSuite,ExtentReportSessionContractTest,ReportPhaseTimingComponentTest,OverviewDurationProjectionComponentTest,NarrowEvidenceReadabilityComponentTest,LegacyPreviewBudgetComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=3219ef1ff546369d00a006cfc7434644251c6f9a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/theme/evidence/AtfReportEvidenceCssTest.java
  - id: COMPONENT-EXECUTION-DIAGNOSTIC-08
    status: VERIFIED
    base: e311d1d4305ba850876ae54faf1dbe0acec62bc0
    expires: 2026-11-26
    reason: "Add evidence for errors and hidden approaches to JUnit handlers with the same cause and duration measured. The output separates the diagnosis from PASS comparisons, omits the HTTP fields without quest and keeps the empty phases without expansion, 42 from accessible rows and 240 ceiling in Extent / fallback. Check the real adapters too. Shop / AutoEx individually and through the suite; do not relax the previous samples."
    proof: mvn -pl atf-test-kit,atf-reporting-tests,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dtest=HandledComponentFailureComponentTest,ComponentExecutionDiagnosticReportTest,AutoExComponentPhaseTimingComponentTest,ShopComponentPhaseTimingComponentTest,AutoExComponentReportScopeComponentTest,ShopComponentReportScopeComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=e311d1d4305ba850876ae54faf1dbe0acec62bc0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/HandledComponentFailureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ComponentExecutionDiagnosticReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/diagnostic/ComponentDiagnosticLocators.java
  - id: CONSUMER-COHESION-INVENTORY-01
    status: VERIFIED
    base: 466a045e95a7336b183a7d75e0b369f8deb3082c
    expires: 2026-11-26
    reason: "Updates the exact inventory of AutoEx Journey package with AutoExAccountJourney already present in the main sources; keeps the cohesion limit and checks of all packages."
    proof: mvn -pl atf-tests -am "-Dtest=AtfPackageCohesionGovernanceTest,WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfPackageCohesionGovernanceTest.java
  - id: REPORT-TEST-README-STYLE-11
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: >-
      Preserve Mermaid style reconciliation and the test README inventory.
      Clarify timeout surfaces: captured context in Fails and the native
      redacted message in Audit observations in Tests, preserving identity and backlink.
      Do not change Java tests, selections, or governance rules.
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=UiFailureReportContractTest,UiTimeoutReportComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
  - id: REPORT-VERDICT-RECONCILIATION-12
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: >-
      Reconcile FAIL/SKIP/INFO/WARNING evidence with caller status,
      nested requests, the snapshot, and both renderers without reevaluation.
      Add only the explicitly requested standalone component and its name to the finite
      inventory, preserving other names, the boundary with no ATF dependencies, and all
      guards. New browser tests preserve 240, disclosures, and Fails,
      including UNIFIED_FLOW across phases. Invalidate a deferred open callback
      after newer navigation, pointer, or keyboard input, preserving asset budgets.
      Normalize terminal execution selectors
      already present in live to attribute form without changing selected elements;
      preserve the locator guard and do not relax existing oracles. TerminalExecutionLocators
      retains the exact CORE-TERMINAL-EXECUTION-EVIDENCE-02 control;
      do not duplicate eligible ownership for the same base.
      Transfer exact Layer inventory control to CODE-SOURCE-READABILITY-03,
      preserving the finite standalone names verified by the same whole-ATF suite.
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingStandaloneVerdictComponentTest,ReportingVerdictProjectionComponentTest,AtfReportSemanticSnapshotTest,ComponentAssertionStepReportTest,LegacyPreviewBudgetComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/ReportingVerdictProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/verdict/VerdictReportLocators.java
  - id: REPORT-TIMEOUT-CONTRACT-ALIGNMENT-13
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: "Align the timeout oracle with the existing contract: typed context in the action and Fails, native message and redaction in Audit observations. Preserve timeout and credential checks, extend secret absence checks to the full HTML, and add Extent/fallback component tests at 240/18 for cause/suppressed, measured time distinct from the native deadline, owner, backlink, keyboard, and negative oracle. Do not relax selections or caps."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=UiFailureReportContractTest,UiTimeoutReportComponentTest,UiFailureContextComponentTest,UiFailureContextTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/UiFailureReportInspector.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/failurecontext/UiTimeoutReportFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiTimeoutReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiTimeoutReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurecontext/ReportFailureContextLocators.java
  - id: REPORT-FAILURE-CONTEXT-04
    status: VERIFIED
    base: e311d1d4305ba850876ae54faf1dbe0acec62bc0
    expires: 2026-11-26
    reason: "Place the first UI FAIL evidence context before the long diagnostic and preserve the Throwable, causes/suppressed, and verdict. Add named and negative tests plus browser Extent/fallback checks at 240/18, including phase diagnostic, Fails, and backlink. UiAuditLifecycleTest requires exactly three rows instead of two: action, the new primary INFO diagnostic, and the existing capture; UiFallbackFailureEvidenceTest requires action/target/time in Fails while preserving checks for the original message in Tests and redaction. Do not relax caps or selections."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=UiFailureContextTest,UiFailureContextReportTest,UiFailureContextComponentTest,UiAuditLifecycleTest,UiFallbackFailureEvidenceTest,UiApiVerdictProjectionComponentTest,LegacyPreviewBudgetComponentTest,ReportAssetSizeInventoryTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=e311d1d4305ba850876ae54faf1dbe0acec62bc0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/failurecontext/UiFailureContextFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/failurecontext/UiFailureContextReportTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/failure/UiFailureContextTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiFailureContextComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiFailureContextProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurecontext/ReportFailureContextLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiAuditLifecycleTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiFallbackFailureEvidenceTest.java
  - id: REPORT-ASSET-CLEANUP-COMPONENT-06
    status: VERIFIED
    base: 5eb3fd3cb099fc67b49be3c17de564db63755db7
    expires: 2026-11-24
    reason: "Add only Spark offline fixture for two component cases of the publication pipeline.Existing samples of the cleanup and session keep their exact controls without doubling the owner or automatic re-baiting."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=ExtentReportAssetCleanupTest,ExtentReportSessionContractTest,UiTimeoutReportComponentTest,UiFailureReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/support/publication/CleanupPublicationFixture.java
  - id: CODE-SOURCE-READABILITY-03
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: >-
      Unify the main/test inventory declared in the POM, including Shop layouts,
      without relaxing levels, standalone names, or existing exceptions.
      Extend invocation detection to current ATF namespaces with the shared lexer
      and test configured/default roots, overlaps, excluded output,
      invalid paths, constructors, multiline calls, comments, and literals.
      The four call-site adjustments use normal imports, without changing oracles.
      The Layer file has sole ownership for the current base, transferred from
      the verdict control; TerminalExecutionProjectionTest retains the
      CORE-TERMINAL-EXECUTION-EVIDENCE-02 control and receives only a normal import.
    proof: mvn -pl atf-test-practice-shop,atf-reporting-tests,atf-tests -am "-Dtest=ShopOrderValidationComponentTest,ShopCheckoutOrderCorrelationComponentTest,ShopCheckoutPaymentCorrelationComponentTest,ShopApiAssertionsTest,ShopApiNetworkJournalTest,ShopCheckoutFlowComponentTest,StaticUiExtentReportContractTest,UiFailureReportContractTest,TerminalExecutionProjectionTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/navigation/ReportNavigationFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/runtime/SectionAuditFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/FailureFlowInspector.java

  - id: CODE-SOURCE-READABILITY-04
    status: VERIFIED
    base: 9c13cdb004b8f00d275c239fea3856af529b3cf0
    expires: 2026-11-28
    reason: >-
      Separately review the remaining delta after the live commit of terminal evidence and verdicts.
      Preserve CODE-SOURCE-READABILITY-03 at its original base; do not rebase it.
      Cover the same shared inventory and readability lexer, preserving standalone names,
      exceptions, and existing oracles. The five Reporting call sites
      use normal imports; TerminalExecutionProjectionTest changes no comparisons.
    proof: mvn -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=9c13cdb004b8f00d275c239fea3856af529b3cf0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/navigation/ReportNavigationFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/runtime/SectionAuditFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/FailureFlowInspector.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/execution/terminal/TerminalExecutionProjectionTest.java

  - id: REPORT-SCOPE-ATOMICITY-14
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: "Add regression through public ports Extent / fallback for repeated completions, late mutations, open children, ideal close, FAIL to incomplete scopes and best- effort console. Refusing keeps snapshots and allows publication; does not relax oracles or ceilings."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportScopeAtomicityComponentTest,AtfReportSemanticSnapshotTest,ExtentReportSessionLifecycleTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/lifecycle/ReportScopeAtomicityComponentTest.java
  - id: REPORT-REQUEST-UI-EVIDENCE-16
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: "Probe the set through Extent / fallback to 240/18 in the browser. The actions, comparisons and capture are inspectable; the wording precedes the ceiling, the verdict assessed beyond the preview remains FAIL even with the PASS caller, and the keyboard and the absence of HTTP manufactured are checked."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=UiSetupFallbackParityComponentTest,AtfReportSemanticSnapshotTest,ReportScopeAtomicityComponentTest,UiAuditLifecycleTest,LegacyPreviewBudgetComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupFallbackParityComponentTest.java
  - id: REPORT-E2E-PHASE-TIMING-15
    status: VERIFIED
    base: f5214994b4516c5ad1ecdad2e36b4866ee0d2a70
    expires: 2026-11-28
    reason: "Add controlled clock samples for UI phases, excluding catches / publication and propagation through UI facade. Only the existing Shop lifecycle adapter, keeping business narrative, oracles, number of modules and limit 240."
    proof: mvn -pl atf-reporting-tests,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dtest=UiPhaseExecutionTest,UiPhaseTimingLifecycleComponentTest,ReportPhaseTimingComponentTest,AutoExRuntimeBoundaryComponentTest,ShopE2eContextEvidenceProfileTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=f5214994b4516c5ad1ecdad2e36b4866ee0d2a70" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/timing/UiPhaseExecutionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/timing/UiPhaseTimingLifecycleComponentTest.java
  - id: REPORT-LIFECYCLE-CURRENT-BASE-17
    status: VERIFIED
    base: 9c13cdb004b8f00d275c239fea3856af529b3cf0
    expires: 2026-11-28
    reason: >-
      Review the four new tests against the current live commit without rebasing
      controls 14/15/16. Preserve refusal without mutation, recoverable close,
      explicit timing, and Extent/fallback setup at 240/18; keep the oracles and
      module count unchanged. The Shop adapter retains its documented testChanges
      exception and is verified separately.
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportScopeAtomicityComponentTest,UiPhaseExecutionTest,UiPhaseTimingLifecycleComponentTest,UiSetupFallbackParityComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=9c13cdb004b8f00d275c239fea3856af529b3cf0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/lifecycle/ReportScopeAtomicityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/timing/UiPhaseExecutionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/timing/UiPhaseTimingLifecycleComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupFallbackParityComponentTest.java

  - id: REPORT-SCOPE-RECOVERY-15
    status: VERIFIED
    base: 9c13cdb004b8f00d275c239fea3856af529b3cf0
    expires: 2026-11-28
    reason: >-
      Add complementary tests after live reconciliation: refusal without mutations in Extent/fallback,
      invalid payload, open copies, FAIL on close, best-effort console, publication errors, and
      aggregate replacement without drift. Preserve existing controls and the 240 limit.
    proof: mvn -pl atf-reporting-tests,atf-test-practice-shop,atf-tests -am "-Dtest=ReportingScopeAtomicityComponentTest,ReportScopeAtomicityComponentTest,ExtentReportSessionLifecycleTest,UiAuditLifecycleTest,ReportingCoverageMatrixTest,ReportingVerdictProjectionComponentTest,ReportPhaseTimingComponentTest,LegacyPreviewBudgetComponentTest,ShopOrderEvidenceComponentTest,ShopCheckoutOrderCorrelationComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=9c13cdb004b8f00d275c239fea3856af529b3cf0" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/lifecycle/ReportingScopeAtomicityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/lifecycle/ScopeAtomicityFixture.java
  - id: REPORT-README-NAVIGATION-22
    status: VERIFIED
    base: 0a0998e2b5ba584a6cc97c30f4bb2b12074ab22e
    expires: 2026-11-12
    reason: "Improve the protected Extent README navigation, ownership wording, live-source proof links and measured column-allocation contract without changing tests or governed rules."
    proof: 'mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=0a0998e2b5ba584a6cc97c30f4bb2b12074ab22e" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md

  - id: REPORT-TABLE-COLUMNS-21
    status: VERIFIED
    base: 0a0998e2b5ba584a6cc97c30f4bb2b12074ab22e
    expires: 2026-11-28
    reason: "Keep visible headers and cells in the columns according to explicit user correction. Replace the vertical oracle with accessible local columns geometry and scroll, keeping fonts, values, ceiling, verdict and evidence negative."
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=EvidenceColumnSizingComponentTest,ValidationTableLayoutComponentTest,TableViewportBrowserComponentTest,NarrowEvidenceReadabilityComponentTest,ReportApiViewportParityComponentTest,AtfReportEvidenceCssTest,ReportAssetSizeInventoryTest,ComponentAssertionStepReportTest,LegacyPreviewBudgetComponentTest,WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/NarrowEvidenceReadabilityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/viewport/ReportApiViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/ScrollableTableViewportBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/theme/evidence/AtfReportEvidenceCssTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/ValidationTableLayoutComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/ValidationTableLayoutInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceColumnSizingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/EvidenceColumnSizingProbe.java

  - id: QUERY-CONTRACT-SAFETY-24
    status: VERIFIED
    base: 7e36b49c67d7a8035bbf4e75c53a812cd4ff3e90
    expires: 2026-11-12
    reason: "Preserve query multiplicity and reject contradictory request evidence; associate the selected contract with its exact source without changing report display or layout."
    proof: 'mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportQueryContractComponentTest,MockQueryAssociationComponentTest,ApiReportContractAuditorTest,ReportModelAdaptersTest,QueryFailureReportComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=7e36b49c67d7a8035bbf4e75c53a812cd4ff3e90" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/api/query/ReportQueryContractComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/query/MockQueryAssociationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/mock/MockReportContractAuditor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/QueryFailureReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/query/QueryFailureReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/query/QueryReportLocators.java

  - id: REPORT-PUBLISHED-TABLE-AUDIT-26
    status: VERIFIED
    base: 7e36b49c67d7a8035bbf4e75c53a812cd4ff3e90
    expires: 2026-11-28
    reason: >-
      Add component tests for UI/API/UI+API publications, exact inventory,
      values and independent verdicts, geometry, and negative controls across all
      data surfaces, including the Fails rail and technical headers transformed
      visually by CSS. Preserve the accepted allocation, 240 limit, and 12 modules.
    proof: mvn -pl atf-reporting-tests,atf-tests -am "-Dtest=PublishedEvidenceTableComponentTest,EvidenceColumnSizingComponentTest,NarrowEvidenceReadabilityComponentTest,TableViewportBrowserComponentTest,AtfReportFailsThemeTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=7e36b49c67d7a8035bbf4e75c53a812cd4ff3e90" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/PublishedEvidenceTableComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableOracle.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableMeasurements.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/table/PublishedEvidenceTableLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/theme/AtfReportFailsThemeTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableMutation.java

  - id: PROMOTION-PREFLIGHT-SAFETY-28
    status: VERIFIED
    base: 0baa54b3ec94a74352ecc190cef4dba78e3158a4
    expires: 2026-11-12
    reason: "Dismisses an approved but incomplete staging plan before any live writing, keeping conflict checks and atomicity per file."
    proof: mvn -B -pl atf-core,atf-tests -am "-Dtest=AtfPromotionPreflightTest,AtfPromotionGuardTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=0baa54b3ec94a74352ecc190cef4dba78e3158a4" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/sync/AtfPromotionPreflightTest.java

```

</details>

<a id="reporting-publication-and-failure-navigation"></a>
<a id="publicarea-rapoartelor-si-navigarea-esecurilor"></a>
### Reporting publication and failure navigation

These controls tie independent tests for readiness, resource cleanup, and return to the original comparison to the exact review scope.

<details>
<summary><strong>YAML register — indivisible attachment and extended boundary tests</strong></summary>

```yaml
testChanges:
  - id: REPORT-PUBLICATION-ACQUISITION-38
    status: VERIFIED
    base: ddba3dee4dd4ecd544a8b1c22d31bae226eed5cf
    expires: 2026-11-29
    reason: "Extend public matrix to delegated failure, acquisition of each scope, same error court and distinct errors of child / parent cleanup. Keep direct cases and common live protocol without parallel implementation."
    proof: mvn -B -pl atf-ui,atf-test-auto-ex,atf-reporting-tests,atf-test-practice-shop,atf-tests -am "-Dtest=UiNetworkLifecycleComponentTest,AutoExCustomerIdentityObservationComponentTest,UiPublicationFailureComponentTest,UiFailurePublicationComponentTest,AutoExComponentReportScopeComponentTest,ShopComponentReportScopeComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=ddba3dee4dd4ecd544a8b1c22d31bae226eed5cf" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/publication/UiPublicationFailureComponentTest.java
```

</details>

<details>
<summary><strong>YAML register — VERIFIED controls for the three priorities</strong></summary>

```yaml
testChanges:
  - id: REPORT-FAILURE-OWNERSHIP-NAVIGATION-37
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-06
    reason: "Protect the default editor directly and delegate through ports without cleanup in cascade and accurate navigation in SETUP / TEST BODY / TEARDOWN for UI / API / component, including negative controls and keyboard. Extend navigation to diagnostics typed without comparison and fallback with diagnostics intercalated, configured preview, reload and negative oracles. Reconciliation keeps the public procurement / cleanup matrix extended live, checked and at the basis of this audit."
    proof: mvn "-Dtest=AutoExCustomerIdentityObservationComponentTest,AutoExCheckoutUiGateComponentTest,UiNetworkLifecycleComponentTest,UiFailurePublicationComponentTest,UiPublicationFailureComponentTest,PublishedFailureNavigationComponentTest,PublishedFailureNavigationEdgeComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/publication/UiPublicationFailureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/publication/UiFailurePublicationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationComponentTest.java
```

</details>

<a id="core-promotion-and-reporting-exchange"></a>
<a id="promovare-core-si-schimburi-reporting"></a>
## Core promotion and Reporting exchange

<details>
<summary><strong>Technical control — destination parents in preflight</strong></summary>

```yaml
testChanges:
  - id: CORE-PROMOTION-PARENTS-41
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Extend the public preflight sample with parent file existing or changed after the catch, including intermediate ancestor; keep all sources and files live at refusal, without creating parents in preflight or transaction claimed for the lot."
    proof: mvn -B -pl atf-core,atf-test-practice-shop,atf-tests -am "-Dtest=AtfPromotionPreflightTest,AtfPromotionGuardTest,ShopLegacyMarkerComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/sync/AtfPromotionPreflightTest.java
```

</details>

<details>
<summary><strong>YAML control — terminal verdict and nested evidence</strong></summary>

```yaml
testChanges:
  - id: REPORT-TERMINAL-EXCHANGE-39
    status: VERIFIED
    base: ddba3dee4dd4ecd544a8b1c22d31bae226eed5cf
    expires: 2026-11-13
    reason: "Refuse an unanswered and unexplicit verdict or assessed assertions. Negative evidence detects the implicit success and loss of child API; Extent and fallback keep the diagnosis, history, neighbors PASS and budget configured through all UI pathways."
    proof: mvn -B -pl atf-reporting-tests,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dtest=ReportingStandaloneVerdictComponentTest,UiTerminalExchangeReportComponentTest,UiApiValidationContractComponentTest,TerminalExecutionProjectionTest,TerminalApiExecutionReportTest,AutoExComponentReportScopeComponentTest,ShopComponentReportScopeComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=ddba3dee4dd4ecd544a8b1c22d31bae226eed5cf" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/execution/UiTerminalExchangeFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/UiTerminalExchangeReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/execution/UiTerminalExchangeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/execution/UiTerminalExchangeProbe.java
```

</details>

<details>
<summary><strong>YAML control — terminal verdict at the review base</strong></summary>

```yaml
testChanges:
  - id: REPORT-TERMINAL-EXCHANGE-39-REVIEW
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "Refuse an unanswered and unexplicit verdict or assessed assertions. Negative evidence detects the implicit success and loss of child API; Extent and fallback keep the diagnosis, history, neighbors PASS and budget configured through all UI pathways."
    proof: mvn -B -pl atf-reporting-tests,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dtest=ReportingStandaloneVerdictComponentTest,UiTerminalExchangeReportComponentTest,UiApiValidationContractComponentTest,TerminalExecutionProjectionTest,TerminalApiExecutionReportTest,AutoExComponentReportScopeComponentTest,ShopComponentReportScopeComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/execution/UiTerminalExchangeFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/UiTerminalExchangeReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/execution/UiTerminalExchangeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/execution/UiTerminalExchangeProbe.java
```

</details>

<a id="verified-technical-control--documentation-anchors"></a>
<a id="control-tehnic-verificat--ancorele-documentației"></a>
## Verified technical control — documentation anchors

<details>
<summary><strong>Technical control — atlas and document anchors</strong></summary>

```yaml
testChanges:
  - id: DOC-ATLAS-LINKS-42
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Extend the verification of links and fragments to all docs documents, renamed and excluded negative proven outputs; keep Unicode parser and include the samples in the whole- ATF suite."
    proof: mvn -B -pl atf-tests -am "-Dtest=DocumentationLinkGovernanceTest,DocumentationAnchorGovernanceTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLinkGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLocalLinks.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

<a id="navigation-selector-control"></a>
<a id="controlul-selectorilor-de-navigare"></a>
## Navigation selector control

<details>
<summary><strong>Technical control — selected cells under the locator owner</strong></summary>

```yaml
testChanges:
  - id: REPORT-CONSUMER-SELECTORS-52
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "Replace the selection of cells from the inspector with the facade of the existing locators, keeping exactly the turn, verdict, geometry and negative controls. The guard is not relaxed; binary consumption keeps the same evidence."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=UiSelectorBoundaryArchitectureTest,PublishedFailureNavigationComponentTest,PublishedFailureNavigationEdgeComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationProbe.java
```

</details>

<a id="determinism-readiness-and-documentation-contracts"></a>
<a id="determinism-readiness-și-contracte-documentare"></a>
## Determinism, readiness, and documentation contracts

<details>
<summary><strong>Technical control — CORE-CANCELLATION-TEST-51</strong></summary>

```yaml
testChanges:
  - id: CORE-CANCELLATION-TEST-51
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Confirm entry of the transport through the barrier and transfer any result / error of the workshop via FutureTask to JUnit. Keep API 2s and the 1s bounded joint; check separately zerodiscath, cancelled future and terminal snapshots without sleep sync."
    proof: mvn -B -pl atf-core -am "-Dtest=ExecutionResilienceTest,ApiTerminalExecutionEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/ExecutionResilienceTest.java
```

</details>

<details>
<summary><strong>Technical control — DOC-FACTUAL-CONTRACT-35</strong></summary>

```yaml
testChanges:
  - id: DOC-FACTUAL-CONTRACT-35
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Add a narrow guard for the declared number of modules and Kit scope in the architecture matrix, independently compared to actual POM. Mutants only modify the document, including lack and duplication of statement. Extend the suite of whole- ATF without relaxing existing guards- and take the suite's exact path from DOC-ATLAS-LINKS-42 control to the same base."
    proof: mvn -B -pl atf-tests -am "-Dtest=DocumentedBuildContractTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

<a id="reporting-jar-quality-and-failure-navigation"></a>
<a id="calitate-jar-reporting-si-navigarea-esecurilor"></a>
## Reporting JAR quality and failure navigation

<details>
<summary><strong>Technical control — REPORT-JAR-QUALITY-54</strong></summary>

```yaml
testChanges:
  - id: REPORT-JAR-QUALITY-54
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "The explicit requirement to correct Reporting and Reporting tests in the manufacturer and synchronize the binary consumer.Keeps all oracles; the source audit is performed native to the manufacturer, and the Maven runtime and consumer uses actual JAR. Fix the manufacturer's refusal, selection of proof and fixtures without relaxing the thresholds or excluding the tests."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=AtfReportingUnitSuite,AtfReportingComponentSuite,AtfReportingIntegrationSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/table/PublishedEvidenceTableLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/audit/section/FailsSectionValidatorTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/ApiReportStructureExtractor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/FailureFlowInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurenavigation/FailureJourneyLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/module/FailsSectionAuditModule.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceTableVisibilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/FailureLinkIdentity.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/FailureLinkIdentityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiApiVerdictProjectionProbe.java
      - atf-reporting/pom.xml
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/diagnostic/ReportPhaseAuditLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportConstructionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeModuleTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportDurationRuntimeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/theme/css/AtfReportThemeCompositionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiExtentReportSessionCompositionTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/source/ReportingSourceArchitectureTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/source/ReportingModuleSource.java
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneDependencyTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/section/architecture/DomInspectorMigrationBoundaryTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportingDistributionProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportingLibraryDistributionIntegrationTest.java
      - atf-reporting-tests/src/test/resources/atf/reporting/distribution/JarConsumer.java.txt
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/ReportingTestResources.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/AtfUiConfigurationLoaderTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/support/ReportingTestResourcesIdeLaunchTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportFailureProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/section/ExtentReportRuntimeNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/UiFallbackFailureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiScreenshotContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiFailureCorrelationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/diagnostic/ReportPhaseAuditProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ComponentExecutionDiagnosticReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/verdict/VerdictReportLocators.java
```

</details>

<details>
<summary><strong>Technical control — REPORT-METADATA-PLACEMENT-J3</strong></summary>

```yaml
testChanges:
  - id: REPORT-METADATA-PLACEMENT-J3
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    allowDelete: true
    reason: "Separate the two existing oracles for the displayed metadata of the class from the samples of the session mutations. Keeps the contents of the tests and the discovery through the united suite; the released place allows the private packageof the contractor's refusal without the exception of cohesion."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=AtfReportingUnitSuite,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportClassMetadataTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/metadata/ExtentReportClassMetadataTest.java
```

</details>

<details>
<summary><strong>Technical control — REPORT-NAVIGATION-RECONCILIATION-47</strong></summary>

```yaml
testChanges:
  - id: REPORT-NAVIGATION-RECONCILIATION-47
    status: VERIFIED
    base: ddba3dee4dd4ecd544a8b1c22d31bae226eed5cf
    expires: 2026-11-13
    reason: "Follow the difference from its own base for typed and diagnostic navigation. Public markers, backlink parsing and explicit locators protect the identity of proof; 47 criteria keep separate diagnoses, multiple seizures and fallback isolation still unfully demonstrated."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=PublishedFailureNavigationComponentTest,PublishedFailureNavigationEdgeComponentTest,ReportUiLocatorsTest,ExtentReportSessionContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/support/failurecorrelation/FailureNavigationFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurenavigation/FailureNavigationLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
```

</details>

<details>
<summary><strong>Technical control — REPORT-ORIGINAL-ROW-ORDINAL-J4</strong></summary>

```yaml
testChanges:
  - id: REPORT-ORIGINAL-ROW-ORDINAL-J4
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "Reproduces on AutoEx report that the 2 ordinal selects the derivative copy of the first error. Add two groups UI with one FAIL each, without comparison PASS to prevent the creation of the summary; check the original proof, reverse order, reload and 18/240 budgets. Do not extend the time or thresholds."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=PublishedFailureNavigationComponentTest,PublishedFailureNavigationEdgeComponentTest,ReportAssetSizeInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/support/failurecorrelation/FailureNavigationFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurenavigation/FailureNavigationLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
```

</details>

<a id="control-tehnic-verificat--atf-governance-perimeter-61"></a>
## Verified technical control — ATF-GOVERNANCE-PERIMETER-61

<details>
<summary><strong>YAML control — same source suite and JAR</strong></summary>

```yaml
testChanges:
  - id: ATF-GOVERNANCE-PERIMETER-61
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-20
    reason: "The explicit requirement synchronizes from J1 source / binary governance and keeps the manufacturer's controls. Fix the documentary targets and the numeric mutant, check the manifest / POM / CodeSource and the actual dependencies of JAR, with negative samples for altered modules / artifacts and the same whole- ATF selection."
    proof: mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Datf.test.heap.max=384m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
```

</details>

<details>
<summary><strong>Technical control — CONSUMER-ACCEPTANCE-SCOPE-58</strong></summary>

```yaml
testChanges:
  - id: CONSUMER-ACCEPTANCE-SCOPE-58
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Only extract the scaled override and the collection of artifacts after CLI-XQ characterization Shop / AutoEx. The caller keeps the launcher, filter and business policy; Kit does not receive Launcher / Reporting / Playwright dependencies. Unitary samples for success, same RuntimeException / Error, restoration Present / absent and collection failure without drained property."
    proof: mvn -B -pl atf-test-kit,atf-test-auto-ex,atf-test-practice-shop,atf-tests -am "-Dtest=ScopedAcceptanceRunTest,PlaywrightUiSessionTest,AutoExBusinessFaultComponentTest,ShopBusinessFaultComponentTest,WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Datf.test.heap.max=256m" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java
```

</details>

<a id="control-tehnic-verificat--report-unified-body-61"></a>
## Verified technical control — REPORT-UNIFIED-BODY-61

<details>
<summary><strong>YAML control — body-only projection and regressions JAR</strong></summary>

```yaml
testChanges:
  - id: REPORT-UNIFIED-BODY-61
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "The explicit requirement to reproduce Shop ratio single- flow in the manufacturer, with component and contract tests, then validate and distribute a new JAR in the flat consumption. Keeps the catches at FAIL, all oracles, thresholds and previewdefault 240; add the body-only matrix and the geometric diagnosis of the observed fallback regression."
    proof: mvn -B -pl atf-reporting-tests,atf-test-practice-shop,atf-tests -am "-Dtest=UiCrossPhaseCompactFlowComponentTest,BodyOnlyUnifiedFlowComponentTest,ShopE2eContextEvidenceProfileTest,PublishedFailureNavigationEdgeComponentTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseCompactFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/flow/BodyOnlyUnifiedFlowFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/BodyOnlyUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/BodyOnlyUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/flow/BodyOnlyUnifiedFlowLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
```

</details>

<a id="control-tehnic-verificat--report-flat-consumer-62"></a>
## Verified technical control — REPORT-FLAT-CONSUMER-62

<details>
<summary><strong>YAML control — flat distribution governance</strong></summary>

```yaml
testChanges:
  - id: REPORT-FLAT-CONSUMER-62
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-13
    reason: "The suite of the Hole-ATF is taken over by DOC-UI-GEOMETRY-62 at the same base; the deployment selection is kept. The explicit request delivers JAR / POM directly into lib and retracts Reporting from J1 after the gate. It keeps the full source, all the provenance and dependent controls and negative oracles; Accept only the explicit final catalogue and the declared temporary harness."
    proof: mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureOwnershipBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ConstantsOwnershipGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/console/ConsoleDefaultsGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingHarnessOwnership.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingHarnessOwnershipTest.java
```

</details>

<details>
<summary><strong>Technical control — DOC-UI-GEOMETRY-62</strong></summary>

```yaml
testChanges:
  - id: DOC-UI-GEOMETRY-62
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-30
    reason: "Extend selective factual prevention to UI and YAML geometry, without universal parser or dependence to Reporting Tests. Compare the generic implicit with the executable model and configuration delivered with live YAML; negative evidence only changes the document and keeps the source, line, declared and observed in diagnosis. Extend canonical suite, keep the selection of deployment already delivered and takes the exact path of the suite to the current base without duplicate eligible controls. It does not relax any existing gates."
    proof: mvn -B -pl atf-tests -am "-Dtest=DocumentedUiGeometryContractTest,DocumentedBuildContractTest,WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=addd434eaeec7a67fa58eb85256b843ae30c3db5" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContractTest.java
```

</details>

<a id="control-tehnic-verificat--report-flow-context-65"></a>
## Verified technical control — REPORT-FLOW-CONTEXT-65

<details>
<summary><strong>Verified control — REPORT-FLOW-CONTEXT-65</strong></summary>

```yaml
testChanges:
  - id: REPORT-FLOW-CONTEXT-65
    status: VERIFIED
    base: addd434eaeec7a67fa58eb85256b843ae30c3db5
    expires: 2026-11-20
    reason: "The explicit request reanalyses Reporting live and keeps regression in the manufacturer prior to distribution JAR. It independently characterizes the context UI per phase, HTTP real, PASS / FAIL and expansion of assertions; reproduces the container of the fallback titles and retains negative control that restores the nowrap. Use locators in the shape of the attributes required by the governance and API sample with conflicting and compact markers. It does not relax thresholds, times, 240 preview or existing inventory."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=UnifiedFlowProvenanceFieldsTest,PhaseUnifiedFlowContextComponentTest,PhaseUnifiedFlowComponentTest,FallbackLongTitleComponentTest,UiSelectorBoundaryArchitectureTest,ReportUiLocatorsTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/evidence/UnifiedFlowProvenanceFieldsTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/flow/PhaseUnifiedFlowFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/FallbackLongTitleFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/PhaseUnifiedFlowContextComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/PhaseUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/FallbackLongTitleComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/PhaseUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/navigation/FallbackLongTitleProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/navigation/FallbackLongTitleLocators.java
```

</details>

<a id="control-tehnic-verificat--j0-reference-governance-76"></a>
## Verified technical control — J0-REFERENCE-GOVERNANCE-76

<details>
<summary><strong>YAML control — J0 reference keeps the minimum distribution</strong></summary>

```yaml
testChanges:
  - id: J0-REFERENCE-GOVERNANCE-76
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-20
    reason: "The explicit requirement moves the reference from demo2 to atf_j0. The copy J0 omitted the lean increment already checked in J1; the synchronisation of the five classes and README keeps the hashes JAR / POM, the native catalogue in single provenance, POM emedded, CodeSource, jdeps and all negative samples. Includes the two new cases for the minimum pair and missing catalogue after rehash; no erasers, reduced selections or relaxed oracles."
    proof: mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Datf.governance.testChanges.baseRef=9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/BinaryReportingFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurfaceTest.java
```

</details>

<a id="control-tehnic-verificat--j0-core-consumers-sync-78"></a>
## Verified technical control — J0-CORE-CONSUMERS-SYNC-78

<details>
<summary><strong>YAML control — reconciled Core and explicit foundation profile</strong></summary>

```yaml
testChanges:
  - id: J0-CORE-CONSUMERS-SYNC-78
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-20
    reason: "The explicit requirement reconciles Core and preserves J2 without Shop / AutoEx on its existing Git. Foundation profile is declared in POM with 8 modules and 9 only for TMP harness; default profile Journeys remains with 10/11, and 12 manufacturer. Unknown profile, source override, missing common module, shadow directories and namespaces. Guards keep all evidence of the declared modules; explicit exclusions are validated and mutants of suites, scoops and geometry remain active through independent fixtures in TMP. The literal mask and comparison FAIL prior to the preview have regression to the owner. Do not remove tests and do not relax selections, thresholds, timeouts or oracles."
    proof: mvn -B -pl atf-core,atf-tests,atf-test-auto-ex,atf-test-practice-shop,atf-reporting-tests -am "-Dtest=RedactionStrategiesTest,CoreContractTest,WholeAtfGovernanceSuiteTest,AutoExInvoiceComponentTest,ShopConfigurationTest,ShopApiBodyRedactionReportTest,CoreRedactionPublicationComponentTest" "-Datf.governance.testChanges.baseRef=9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfPackageCohesionGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/console/ConsoleDefaultsGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-core/src/test/java/atf/core/security/RedactionStrategiesTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/security/CoreRedactionPublicationComponentTest.java
```

</details>

<details>
<summary><strong>Technical control — DEBUG-URI-IMPLEMENTATION-81</strong></summary>

```yaml
testChanges:
  - id: DEBUG-URI-IMPLEMENTATION-81
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-30
    reason: "Keep the crossing denied and add distinct identities plus / space / percent, GET and HEAD, malformed target and unique decoding. The fixture no longer writes an outside.txt common in TMP; the bounded timer belongs only to the sample sock."
    proof: mvn -B -pl atf-core,atf-mock,atf-validation,atf-debug-ui,atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,RedactionStrategiesTest,QuotedAuthorizationRedactionTest,MediaTypesTest,HttpClientRequestHeadersTest,AuthProfilesTest,ResponseContractRuleSetTest,MockMediaTypeContractTest,DebugUiServerTest" "-Datf.governance.testChanges.baseRef=9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-debug-ui/src/test/java/atf/debugui/DebugUiServerTest.java
```

</details>

<details>
<summary><strong>Technical control — GOV-SOURCE-INVENTORY-80</strong></summary>

```yaml
testChanges:
  - id: GOV-SOURCE-INVENTORY-80
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-30
    reason: "Separate POM discovery from Java source and explicitly reconcile the oracle that hid legal packageuri. The sample compiles four sources, requires exact set and four detected breaches; the module output remains excluded without relaxing thresholds or selections."
    proof: mvn -B -pl atf-core,atf-mock,atf-validation,atf-debug-ui,atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,RedactionStrategiesTest,QuotedAuthorizationRedactionTest,MediaTypesTest,HttpClientRequestHeadersTest,AuthProfilesTest,ResponseContractRuleSetTest,MockMediaTypeContractTest,DebugUiServerTest" "-Datf.governance.testChanges.baseRef=9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
```

</details>

<details>
<summary><strong>Technical control — CORE-LIB-C1-J0</strong></summary>

```yaml
testChanges:
  - id: CORE-LIB-C1-J0
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-30
    reason: "Published Core parent C1 with the source and natives kept in J0; consumers check the current binary and retinal negative evidence, catalogues and ownership controls."
    proof: mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureOwnershipBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/ConstantsOwnershipGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurfaceTest.java
```

</details>

<details>
<summary><strong>Technical control — CORE-DEADLINE-OWNERSHIP-C1</strong></summary>

```yaml
testChanges:
  - id: CORE-DEADLINE-OWNERSHIP-C1
    status: VERIFIED
    base: 9dd12b4bc195691bd99e2bb01e4bbfaf93aff7d6
    expires: 2026-11-30
    reason: "Replace the assumption of disconnect in a wallclock budget with two deterministic samples on the existing seam; keep the cancellation of the owned futureand the refusal of cancellation of the unclaimed, plus snapshot, deadline and zero invented response."
    proof: mvn -B -pl atf-core -am "-Dtest=ExecutionResilienceTest,ApiTerminalExecutionEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/ExecutionResilienceTest.java
      - atf-core/src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java
```

</details>

<details>
<summary><strong>Verified technical control — REPORT-OBSERVATION-J7</strong></summary>

```yaml
testChanges:
  - id: REPORT-OBSERVATION-J7
    status: VERIFIED
    base: dfce0ac2162bfe13ba654d97ccaa765cb25aa7f0
    expires: 2026-11-30
    reason: "Enter neutral non-transport observations, preview 240 and editorial; probes Extent / fallback, independent inked glyphs, keyboard and complete scroll, plus gate on JAR physically. Do not relax assertions or verdicts."
    proof: 'mvn -pl atf-reporting-tests -am "-Dtest=ReportObservationBrowserComponentTest,ReportObservationComponentTest,ReportBulkDisclosureComponentTest,AssertionAuditStepComponentTest,AssertionPreviewBudgetTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneObservationTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/audit/ReportObservationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/audit/ReportObservationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/observation/ObservationBrowserProbe.java
      - atf-reporting-tests/src/test/resources/atf/reporting/distribution/JarConsumer.java.txt
```

</details>

<details>
<summary><strong>Technical control — REPORT-PROFILE-LABELS-20261112</strong></summary>

```yaml
testChanges:
  - id: REPORT-PROFILE-LABELS-20261112
    status: VERIFIED
    base: a47003af3ab3ca57ef0fe38111a95a70ec7dd9b0
    expires: 2026-11-30
    reason: "Probe literal titles, multi-line label profiles, the whole body and the 240 preview verdict in Extent and fallback."
    proof: >-
      mvn -B -pl atf-reporting-tests -am "-Dtest=ReportProfileLabelsComponentTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/artifact/ReportProfileLabelsComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — API fallback disclosure</strong></summary>

```yaml
testChanges:
  - id: REPORT-FALLBACK-VALIDATION-DISCLOSURE-99
    status: VERIFIED
    base: 79f1575e2e87319ce8935f9486d5392859009c5f
    expires: 2026-11-30
    reason: "Reproduces J7 API fallback without disclosure and retains neutral mock regressions: PASS/FAIL/WARNING, individual/aggregate, Fails, keyboard, preview 240 and owner-specific mutants; reassociating a media verdict to a row is rejected. Extent retains its validation control, without Eventuate code in the renderer. The JS baseline admits only the measured 394-byte ARIA cost; fallback has an explicit limit and rejects a one-byte mutant."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=ApiValidationDisclosureComponentTest,ReportingStandalone*Test,ReportAssetSizeInventoryTest,TestChangeGovernanceTest,AtfTestLayerArchitectureTest" "-Datf.governance.testChanges.baseRef=79f1575e2e87319ce8935f9486d5392859009c5f" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.test.heap.max=384m" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/validation/ApiValidationDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ApiValidationDisclosureFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/disclosure/ApiValidationDisclosureLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/validation/ReportingStandaloneValidationDisclosureTest.java
```

</details>

<details>
<summary><strong>Verified control — Reporting J8 after live reconciliation</strong></summary>

```yaml
testChanges:
  - id: REPORT-J8-LIVE-ATF-J0
    status: VERIFIED
    base: 28c98a4bd0b1ef852e9aed2a91bc6f2bad61ca6a
    expires: 2026-11-30
    reason: "Revalidates J8 changes after the consumer's competing commission, keeping historical controls at the original bases. The finite catalogue includes Observation and ValidationDisclosure, without the wildcard; J2 fixture prepares the payload before the unchanged Dadline of 250 ms. Assertions, 240 preview, the modules and governance thresholds are maintained."
    proof: mvn -B -pl atf-tests -am "-Dtest=TestChangeGovernanceTest,AtfTestLayerArchitectureTest,Documentation*Test" "-Datf.governance.testChanges.baseRef=28c98a4bd0b1ef852e9aed2a91bc6f2bad61ca6a" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/validation/ApiValidationDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ApiValidationDisclosureFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/disclosure/ApiValidationDisclosureLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/validation/ReportingStandaloneValidationDisclosureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

</details>

<details>
<summary><strong>Verified control — KIT-BODY-J0</strong></summary>

```yaml
testChanges:
  - id: KIT-BODY-J0
    status: VERIFIED
    base: 3237d2b363a98e08949ab0426551e010e014a3a4
    expires: 2026-11-30
    reason: "Add neutral policy to the 18-in TEST BODY, with current structural comparison = 0 to the audit; keep implicitly ANY_PHASE, FAIL / SKIP, the original cause and preview 240. The permanent natives are at the owner Kit, without Reporting or ASR."
    proof: 'mvn -B -ntp -pl atf-test-kit test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/TestBodyAssertionRequirementTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/TestBodyAssertionRequirementComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — Core JSON and C2 regressions</strong></summary>

```yaml
testChanges:
  - id: CORE-JSON-C2-REGRESSION
    status: VERIFIED
    base: 3237d2b363a98e08949ab0426551e010e014a3a4
    expires: 2026-11-30
    reason: "Reproduces incomplete documents and numerical loss / duplicates on Core C1 prior to C2 correction. Keep the policy separate, POST / PUT JSON prior to the submission and explicit form / text re-quests; the natives are checked by source and JAR without relaxed thresholds."
    proof: mvn -B -pl atf-core -am "-Dtest=JsonCompleteDocumentTest,JsonRedactionFidelityTest,JsonWriteBoundaryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-core/src/test/java/atf/core/json/JsonCompleteDocumentTest.java
      - atf-core/src/test/java/atf/core/security/json/JsonRedactionFidelityTest.java
      - atf-core/src/test/java/atf/core/http/request/json/JsonWriteBoundaryTest.java
```

</details>

<details>
<summary><strong>Verified control — MOCK-JSON-C2-CONTRACT</strong></summary>

```yaml
testChanges:
  - id: MOCK-JSON-C2-CONTRACT
    status: VERIFIED
    base: 3237d2b363a98e08949ab0426551e010e014a3a4
    expires: 2026-11-30
    reason: "Reconcile the J2 strict samples to the common host and add independently expected for numerical accuracy and YAML scalar. Keep syntactic null, gender equality and body wire; no relaxed thresholds."
    proof: mvn -B -pl atf-mock -am "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-mock/src/test/java/atf/mock/json/MockJsonFixtureComponentTest.java
      - atf-mock/src/test/java/atf/mock/json/MockJsonCatalogComponentTest.java
      - atf-mock/src/test/java/atf/mock/json/MockNumericContractComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — REPORT-JSON-J9-CONTRACT</strong></summary>

```yaml
testChanges:
  - id: REPORT-JSON-J9-CONTRACT
    status: VERIFIED
    base: 3237d2b363a98e08949ab0426551e010e014a3a4
    expires: 2026-11-30
    reason: "Native samples and browser for numerical and duplicate tokens, Extent and individual / aggregate fallback, independent preview verdicts 240 and mouse / Enter / Space operation. Oracle refuses mutants rounding or loss of field; no expected results from formatter."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=ReportingStandaloneJsonFidelityTest,JsonEvidenceFidelityComponentTest,ApiValidationDisclosureComponentTest,AtfTestLayerArchitectureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/json/ReportingStandaloneJsonFidelityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/json/JsonEvidenceFidelityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/json/JsonEvidenceFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/json/JsonEvidenceLocators.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

</details>

<details>
<summary><strong>Verified control — Kit assertion requirement</strong></summary>

```yaml
testChanges:
  - id: KIT-REQUIREMENT-COHESION-ATF-J0
    status: VERIFIED
    base: 3237d2b363a98e08949ab0426551e010e014a3a4
    expires: 2026-11-30
    reason: "Semantically separate the regression assessment requirement by API public Kit, keeping the ten cases and negative fixtures controlled by Launcher. The eighth threshold is not relaxed; the names of the classes and the final selections remain stable."
    proof: mvn -B -pl atf-test-kit -am test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementTest.java
      - atf-test-kit/src/test/java/atf/testkit/assertions/requirements/TestBodyAssertionRequirementComponentTest.java
```

</details>

<details>
<summary><strong>Reporting J10 - local discourse and governance</strong></summary>

Regression refuses J9 and checks source / JAR J10. Stable contracts are at [Reporting](../../atf-reporting/README.md#taguri-și-compatibilitate-binară) and [harness](../../atf-reporting-tests/README.md#disclosure-and-binary-compatibility-regressions).

```yaml
testChanges:
  - id: REPORT-SIBLING-GOVERNANCE-J10
    status: VERIFIED
    base: ac9b5f608378ed1b0f73ab45080dab22c24f003e
    expires: 2026-11-30
    allowDelete: true
    reason: "Reproduces the resetting of the neighbors on J9, semantically moves the observation evidence without altering the assertions, governs separately the binary facade depressed by accurate and negative inventory for any additional class. Do not increase threshold eight or remove API publicly."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=SiblingDisclosureStateComponentTest,ReportingStandaloneTagCompatibilityTest,AtfPackageCohesionGovernanceTest,AtfSourceReadabilityGovernanceTest,TestChangeGovernanceTest,AtfTestLayerArchitectureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/tags/ReportingTagBinaryCompatibilityTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/section/ExtentReportRuntimeNavigationComponentTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/tags/ReportingStandaloneTagCompatibilityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/disclosure/SiblingDisclosureStateComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/disclosure/SiblingDisclosureLocators.java
      - atf-reporting-tests/src/test/java/atf/reporting/audit/ReportObservationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/observation/ReportObservationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/audit/ReportObservationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/observation/ReportObservationBrowserComponentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfPackageCohesionGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

</details>

<details>
<summary><strong>Reporting J11 - System and Fallback index</strong></summary>

```yaml
testChanges:
  - id: REPORT-FALLBACK-PRESENTATION-J11
    status: VERIFIED
    base: 6455454ce4a1dd5063e68f38fb832bcab813068d
    expires: 2026-11-30
    reason: "Neutral permanent samples for System parity and fallback index with visible DOM oracles, contrast, keyboard and mutants refused; without Android, ASR or HTTP fictitious."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=ReportSystemMetadataComponentTest,FallbackIndexPresentationComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/presentation/PresentationReportFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/ReportSystemMetadataComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/FallbackIndexPresentationComponentTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneEnvironmentSnapshotTest.java
```

</details>

<details>
<summary><strong>Reporting J12 - inspector, timing and assertions</strong></summary>

```yaml
testChanges:
  - id: REPORT-INSPECTION-TIMING-J12
    status: VERIFIED
    base: 6455454ce4a1dd5063e68f38fb832bcab813068d
    expires: 2026-11-30
    reason: "Permanent regression for explicit profile, refusal of incomplete inspection results, timing captured separately and visible indicator; without relaxing the nominations or limit 240."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=ReportArtifactProfileComponentTest,RecordedPublicationTimingComponentTest,AssertionIndicatorComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-reporting/pom.xml
      - atf-reporting/src/test/java/atf/reporting/standalone/artifact/ReportingStandaloneInspectionResultTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/timing/ReportingStandaloneTransportTimingTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/artifact/ReportingStandaloneArtifactProfileTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ReportArtifactProfileComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/ArtifactProfileFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/RecordedPublicationTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/AssertionIndicatorComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — CORE-C3-NATIVE-128</strong></summary>

```yaml
testChanges:
  - id: CORE-C3-NATIVE-128
    status: VERIFIED
    base: 17ee3e6a12226e580ef46e987dc86283217f3501
    expires: 2026-11-30
    reason: "Adopt the explicit profile and required Core corrections, keeping the oracles independent, nominations and negative controls; no relaxed thresholds or Shadow sources."
    proof: mvn -B -f atf-core/pom.xml test
    paths:
      - atf-core/src/test/java/atf/core/http/ApiExecutorConsoleRedactionTest.java
      - atf-core/src/test/java/atf/core/http/transport/HttpClientCancellationTest.java
      - atf-core/src/test/java/atf/core/http/transport/HttpClientReadCancellationTest.java
      - atf-core/src/test/java/atf/core/security/json/JsonPublicStringRedactionTest.java
```

</details>

<details>
<summary><strong>Verified control — CORE-C3-REPORTING-PROJECTION-129</strong></summary>

```yaml
testChanges:
  - id: CORE-C3-REPORTING-PROJECTION-129
    status: VERIFIED
    base: 17ee3e6a12226e580ef46e987dc86283217f3501
    expires: 2026-11-30
    reason: "Adopt the explicit profile and required Core corrections, keeping the oracles independent, nominations and negative controls; no relaxed thresholds or Shadow sources."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=CoreConsoleProjectionComponentTest,CoreRedactionPublicationComponentTest,JsonEvidenceRedactionComponentTest,JsonEvidenceFidelityComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/security/CoreConsoleProjectionComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — Reporting J13</strong></summary>

```yaml
testChanges:
  - id: REPORT-PUBLICATION-FULL-VALUES-J13
    status: VERIFIED
    base: 17ee3e6a12226e580ef46e987dc86283217f3501
    expires: 2026-11-30
    reason: "Reproduction OOM at captured volume and loss of ACTION / OBSERVE scalars after preview; keep all PNG, existing verdicts, thresholds and limit 240. Source / JAR permanent samples, neutral without replay consumer; default streaming oracle and assertions bound separated from complete ACTION cell."
    proof: mvn -B -pl atf-reporting-tests,atf-tests -am "-Dtest=UiFullValueComponentTest,UiFullValueBrowserComponentTest,UiPhaseObservationComponentTest,CapturedVolumePublicationComponentTest,ReportingStandaloneInlinePayloadTest,BoundedFailureEvidenceComponentTest,AtfTestLayerArchitectureTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/publication/ReportingStandaloneInlinePayloadTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/preview/BoundedFailureEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/values/UiFullValueComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiFullValueBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/values/UiPhaseObservationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/values/UiFullValueFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/publication/CapturedVolumeProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/publication/VolumeEvidenceSnapshot.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/publication/CapturedVolumePublicationComponentTest.java
```

</details>

<details>
<summary><strong>Verified control — Reporting J14</strong></summary>

```yaml
testChanges:
  - id: REPORT-UI-ROW-FIDELITY-J14
    status: VERIFIED
    base: 17ee3e6a12226e580ef46e987dc86283217f3501
    expires: 2026-11-30
    reason: "It reproduces the loss of whitespace and divergent editorial policy; refactores only the joint UI projection, with the preview 240, verdict / ordinary and preserved screenshot, without business reassessment."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=ReportingStandaloneContractTest,UiRowProjectionComponentTest,UiRowProjectionBrowserComponentTest,UiFullValueComponentTest,UiFullValueBrowserComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/values/UiRowProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/values/UiRowEvidenceFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiRowProjectionBrowserComponentTest.java
```

Source evidence / JAR and audit of the two renderings: Reporting J14 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — Reporting J15</strong></summary>

```yaml
testChanges:
  - id: REPORT-SELF-CONTAINED-AUDIT-136
    status: VERIFIED
    base: e077ed643f2167b56e711a0acdf9ad6619833a0d
    expires: 2026-11-30
    reason: "Features public composition without reference to files, with neutral source / JAR and browser samples, without business revaluation, change of verdict or relaxation of the 240 preview."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=SelfContainedAuditComponentTest,SelfContainedAuditBrowserComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneObservationTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/composition/SelfContainedAuditFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/composition/SelfContainedAuditOracle.java
      - atf-reporting-tests/src/test/java/atf/reporting/observation/SelfContainedAuditComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/composition/SelfContainedAuditBrowserComponentTest.java
```

Prohibitions and limits: Reporting J15 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — Reporting J16 viewer</strong></summary>

```yaml
testChanges:
  - id: REPORT-SCREENSHOT-VIEWER-J16
    status: VERIFIED
    base: e077ed643f2167b56e711a0acdf9ad6619833a0d
    expires: 2026-11-30
    reason: "It keeps neutral regressions for full viewport and the context of PNG induplicated, bytes / caption accurate, keyboard, resize and legal scroll; explicit budgets for the two new assets only, without relaxing the verdicts, the preview- 240 or the fallback owner."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=ScreenshotReferenceComponentTest,ScreenshotViewerBrowserComponentTest,ReportAssetSizeInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/observation/ScreenshotReferenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/screenshot/ScreenshotViewerFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/screenshot/ScreenshotViewerBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
```

Reporting J16 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — Reporting J17 navigation</strong></summary>

```yaml
testChanges:
  - id: REPORT-LARGE-NAVIGATION-139
    status: VERIFIED
    base: f1bfc261e40a08cdfc3e411a2fd4ef1525970147
    expires: 2026-11-30
    reason: "Reproduces the blockage of the dense ratio, checks the navigation and bytes / assertions originals, layout lazy and invalidation of the timeout between the aggregation; replaces the stale suffix of the algorithm and individually cap measured assets, without changing the verdicts or previewul 240."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=LargeReportNavigationBrowserComponentTest,EvidenceTableVisibilityComponentTest,RecordedPublicationTimingComponentTest,ValidationTableLayoutComponentTest,ReportAssetSizeInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/LargeReportNavigationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/LargeNavigationFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceTableVisibilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/RecordedPublicationTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/ValidationTableLayoutComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetSizeInventoryTest.java
```

Reporting J17 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — Reporting J18 cold startup</strong></summary>

```yaml
testChanges:
  - id: REPORT-COLD-READINESS-141
    status: VERIFIED
    base: f1bfc261e40a08cdfc3e411a2fd4ef1525970147
    expires: 2026-11-30
    reason: "Reproduce duplicate startup activations and false readiness after normalization failure; preserve cold readiness/action deadlines, PNG payloads, comparisons and preview 240, with at most two explicitly selected bulk owners."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=ColdStartReadinessComponentTest,LargeReportNavigationBrowserComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/ColdStartReadinessComponentTest.java
```

Reporting J18 acceptance (historical execution record). Existing navigation/visibility changes remain under control 139 at the same real base; no path is claimed twice.

</details>

<details>
<summary><strong>Verified control — Reporting J18 native timeline labels</strong></summary>

```yaml
testChanges:
  - id: REPORT-TIMELINE-TITLE-142
    status: VERIFIED
    base: f1bfc261e40a08cdfc3e411a2fd4ef1525970147
    expires: 2026-11-30
    reason: "Reproduce invalid native timeline keys with full quoted multiline and Unicode labels, preserve exact caller text and clocks, and reject browser errors without relaxing deadlines."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=TimelineTitleEncodingComponentTest,ReportingTimestampComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/TimelineTitleEncodingComponentTest.java
```

Reporting J18 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — REPORT-NEUTRAL-UI-ACTIONS-20261104</strong></summary>

```yaml
testChanges:
  - id: REPORT-NEUTRAL-UI-ACTIONS-20261104
    status: VERIFIED
    base: a31fefd9ebab4356327f1b887870b444565b5aa1
    expires: 2026-11-30
    reason: "Replace the default false assignment of the driver and include UI failures captured in Fails fallback without invented assertions; keep rows, PNG and populations of independent comparisons."
    proof: mvn -B -pl atf-reporting-tests -am "-Dtest=UiActionAttributionComponentSuite,UiFailureContextComponentTest,ReportAssetSizeInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/markup/AtfReportMarkupTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiEvidencePublishingTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiEvidenceRenderingTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiFailureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiActionAttributionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiFailureCatalogueContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiReportArtifactContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/ReportEvidenceProfileIntegrationTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/provenance/UiActionAttributionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/provenance/UiActionAttributionComponentSuite.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/diagnostic/ReportPhaseAuditProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiFailureContextProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/provenance/UiActionAttributionFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/provenance/UiFailureCatalogueFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/UiValidationSectionExtractor.java
```

Reporting J20 acceptance (historical execution record).

</details>

<details>
<summary><strong>Verified control — library contract documentation in the governance namespace</strong></summary>

```yaml
testChanges:
  - id: DOC-LIBRARY-CONTRACTS-20261104
    status: VERIFIED
    base: 89c5b026de84042b032216e035e0008a5e7532c7
    expires: 2026-11-30
    reason: "The direct user application shall remove the outdated Core release labels from official documentation; this README- change does not change the Java test, affirmation, category or oracle."
    proof: mvn -B -pl atf-tests -am "-Dtest=DocumentationTargetGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
```

This control covers only the documentation path above. Historical controls and their real Git bases are unchanged.

</details>


<details>
<summary><strong>CONSOLE-MOCK-LIBRARIES-J0 — source ownership and binary acceptance</strong></summary>

```yaml
testChanges:
  - id: CONSOLE-MOCK-LIBRARIES-J0
    status: VERIFIED
    base: 3ca79cb239db2122b41a42a4b3bce89b7181159b
    expires: 2026-11-30
    reason: "Centralize identical Console and Mock implementation/native tests in J0; retain independent source/JAR oracles, physical CodeSource, negative integrity checks and consumer-specific governance. Native consumer deletions retain the complete matching J0 catalog and TMP recovery copies."
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: false
    paths:
      - atf-console/pom.xml
      - atf-mock/pom.xml
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/ConstantsOwnershipGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

Package verification retains the complete native source/JAR gates and independent consumer results, including unresolved J1 UI/layer findings. Historical controls keep their original bases.

</details>


<details>
<summary><strong>LIBRARY-OWNERSHIP-README-J0 - dedicated documentation and joint owner</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-OWNERSHIP-README-J0
    status: VERIFIED
    base: f09384a37b7a689f155d7e67d4a2c6f289cdd2dd
    expires: 2026-11-30
    reason: "Require exactly four flat JAR/POM pairs plus the dedicated README and J0 ownership of library source and feedback; preserve physical binary identity, independent negative oracles and consumer acceptance."
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

Negative controls reject a missing README, additional documents, a directory in place of the README, and assignment of code or feedback to a consumer. Distributed libraries retain their coordinates and hashes.

</details>


<details>
<summary><strong>Library guides — short index and one guide per library</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-USAGE-GUIDES-J0
    status: VERIFIED
    base: f5ffc9e307b582f06ae73951c479eaecf546300e
    expires: 2026-11-30
    reason: "Keep the exact inventory of flat binaries and require only the index plus the four user guides named; keep independent negative checks for gaps, directories and additional files, physical CodeSource and source / feedback ownership."
    proof: 'mvn -B -ntp -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest,LibraryDocumentationExampleTest,LibraryDocumentationInventoryTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/LibraryDocumentationInventoryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

Examples are extracted from READMEs and verified on the physical JARs. The change preserves the published pairs and existing oracles.

</details>

<details>
<summary><strong>Technical control — REPORT-UNIT-BASELINE-149-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-UNIT-BASELINE-149-CONTROL
    status: VERIFIED
    base: 5e89e77064a1c57e340c101847f89998395f8197
    expires: 2026-11-25
    reason: "Reporting- 149 explicit request. Keeps all eight original methods and canonical unit suite; only replaces oracles dependent on the script text with motivated structural checks and independent browser behavior with negative mutants. No increased thresholds, retry or test elimination."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingUnitSuite,UnitBaselineBehaviorComponentTest,ColdStartReadinessComponentTest,TableViewportBrowserComponentTest,ScreenshotViewerBrowserComponentTest,PublishedFailureNavigationComponentTest" "-Datf.governance.testChanges.baseRef=5e89e77064a1c57e340c101847f89998395f8197" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/pom.xml
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/html/HtmlReportNavigationScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportFailureProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/section/ExtentReportRuntimeNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiScreenshotContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/NavigationScriptContract.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/screenshot/ScreenshotLinkContract.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/regression/UnitBaselineReportFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/regression/UnitBaselineBehaviorComponentTest.java
```

</details>


<details>
<summary><strong>Technical control — REPORT-149-LIVE-BASE-RECONCILIATION</strong></summary>

```yaml
testChanges:
  - id: REPORT-149-LIVE-BASE-RECONCILIATION
    status: VERIFIED
    base: 2f33813701b47e362b8091c6aca7c1c2b602727d
    expires: 2026-11-25
    reason: "The live commit integrated Core and Kit without changing the Reporting verified inputs. The new exclusive control for the Reporting-149 delta remains; the historical bases and evidence are not rebased."
    proof: mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingUnitSuite,UnitBaselineBehaviorComponentTest,ColdStartReadinessComponentTest,TableViewportBrowserComponentTest,ScreenshotViewerBrowserComponentTest,PublishedFailureNavigationComponentTest" "-Datf.governance.testChanges.baseRef=2f33813701b47e362b8091c6aca7c1c2b602727d" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/asset/ReportAssetContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/html/HtmlReportNavigationScriptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportFailureProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/section/ExtentReportRuntimeNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiScreenshotContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/navigation/NavigationScriptContract.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/screenshot/ScreenshotLinkContract.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/regression/UnitBaselineReportFixture.java
```

</details>

Maven profile and transferred paths are reviewed by REPORT-BROWSER-LIFECYCLE-154-CONTROL control; historical controls retain their actual bases.

<details>
<summary><strong>Technical control — REPORT-TEST-SETUP-153-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-TEST-SETUP-153-CONTROL
    status: VERIFIED
    base: 2f33813701b47e362b8091c6aca7c1c2b602727d
    expires: 2026-11-25
    reason: "The explicit request 153. Ivoises the browser setup and the clanopar in an exclusive process, without changing existing thresholds or matrix oracles. Add non-cooperative and diagnostic factories of the original cause, permanently on source and JAR."
    proof: mvn -pl atf-reporting-tests -Preporting-release test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeFailure.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ArtifactProfileBrowserProbe.java
```

</details>

<details>
<summary><strong>Technical control — CORE-API-LIFECYCLE-20261108</strong></summary>

```yaml
testChanges:
  - id: CORE-API-LIFECYCLE-20261108
    status: VERIFIED
    base: 1dcbd03e0fc02564e565ddeb24c6a60124e3a4ee
    expires: 2026-11-30
    reason: "It maintains the permanent regression for phase order, the original cause and the final verdict of API lifecycle in Core."
    proof: 'mvn -B -o -f <TMP>\pom.xml -pl atf-core -am "-Dtest=ApiScenarioPhaseExecutorTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-core/src/test/java/atf/core/lifecycle/ApiScenarioPhaseExecutorTest.java
```

</details>

<details>
<summary><strong>Technical control — REPORT-TEST-LIFECYCLE-20261108</strong></summary>

```yaml
testChanges:
  - id: REPORT-TEST-LIFECYCLE-20261108
    status: VERIFIED
    base: 1dcbd03e0fc02564e565ddeb24c6a60124e3a4ee
    expires: 2026-11-30
    reason: "Keep the API lifecycle, terminal projection, browser insulation, empty selection and Extent / fallback evidence without relaxing the deadlines or oracles."
    proof: 'mvn -B -o -f <TMP>\pom.xml -pl atf-reporting-tests -am "-Dtest=ApiScenarioLifecycleRunnerTest,ExtentReportFailureProjectionContractTest,BrowserBoundaryContractTest,PublishedFailureNavigationEdgeComponentTest,ApiScenarioLifecycleReportComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/api/execution/ApiScenarioLifecycleRunnerTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserBoundaryContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeDiagnostics.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportFailureProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/CoreReportPortsAdapter.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/failurecorrelation/FailureNavigationFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportUiFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/FailureFlowInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurenavigation/FailureNavigationLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/section/extract/ApiReportStructureExtractor.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/ApiScenarioLifecycleReportComponentTest.java
```

</details>

<details>
<summary><strong>Technical control — LIB-DISTRIBUTION-GUIDE-20261108</strong></summary>

```yaml
testChanges:
  - id: LIB-DISTRIBUTION-GUIDE-20261108
    status: VERIFIED
    base: 1dcbd03e0fc02564e565ddeb24c6a60124e3a4ee
    expires: 2026-11-30
    reason: "Keep the Maven distribution document and the example of consumption by JAR published in relation to live governance."
    proof: 'mvn -B -o -f <TMP>\pom.xml -pl atf-tests -am "-Dtest=Documentation*Test,LibraryDocumentationInventoryTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
```

</details>

<details>
<summary><strong>Technical control — KIT-UNICODE-PREVIEW-20261108</strong></summary>

```yaml
testChanges:
  - id: KIT-UNICODE-PREVIEW-20261108
    status: VERIFIED
    base: 1dcbd03e0fc02564e565ddeb24c6a60124e3a4ee
    expires: 2026-11-30
    reason: "Keep the 240 preview limit without breaking the surrogate pairs; the oracles check the source and the compilated consumper against the physical JAR."
    proof: 'mvn -B -o -Plibrary-guides -f <TMP>\pom.xml -pl atf-test-kit -am "-Datf.guide.bundle=<TMP>\consumer\lib" "-Dtest=AssertionProjectionTest,KitLibraryGuideIT" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/AssertionProjectionTest.java
      - atf-test-kit/src/test/resources/atf/testkit/documentation/guides/oracle.java.txt
```

</details>

<details>
<summary><strong>Technical control — REPORT-NAV-DRIVER-20261108</strong></summary>

```yaml
testChanges:
  - id: REPORT-NAV-DRIVER-20261108
    status: VERIFIED
    base: 6c6cdc94e6a09951054d12afe403d932df9ecabb
    expires: 2026-11-30
    reason: "Delegates selection of the four tabs without duplicate handlers and prepares the Playwright CLI once in the host, outside the worker deadline. Retains the 30 s setup deadline and rendering oracles."
    proof: >-
      mvn -B -o -f <TMP>\pom.xml -pl atf-reporting-tests,atf-tests -am
      -Preporting-release "-Dtest=AtfReportingUnitSuite,TestChangeGovernanceTest,AtfPackageCohesionGovernanceTest,DocumentationAnchorGovernanceTest"
      "-Datf.governance.testChanges.baseRef=6c6cdc94e6a09951054d12afe403d932df9ecabb"
      "-Dsurefire.failIfNoSpecifiedTests=false" test; mvn -B -o -f <TMP>\pom.xml
      -pl atf-reporting-tests -am -Preporting-release
      "-Dtest=ReportingLibraryDistributionIntegrationTest,ExtentReportNavigationContractTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test; mvn -B -o -f <TMP>\pom.xml
      -pl atf-reporting-tests -am -Preporting-release
      "-Dtest=NavigationSelectionBrowserComponentTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/runtime/BrowserDriverRuntime.java
      - atf-reporting-tests/src/test/java/atf/reporting/extent/session/ExtentReportNavigationContractTest.java
      - atf-reporting-tests/src/test/resources/atf/reporting/distribution/JarConsumer.java.txt
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/BrowserProbeProcessComponentTest.java
```

</details>

<details>
<summary><strong>Technical control — REPORT-EVIDENCE-PORTABILITY-20261112</strong></summary>

```yaml
testChanges:
  - id: REPORT-EVIDENCE-PORTABILITY-20261112
    status: VERIFIED
    base: 076a8508cf158dfe01ffebeee99367598d566d6e
    expires: 2026-11-30
    reason: "Ties Extent proof and rolling fallback, SHA-256 of the report and JAR. Probes the movement, missing report, replacement and foreign Receipt with the historical verdict preserved."
    proof: >-
      mvn -B -pl atf-reporting-tests -am
      "-Dtest=ReportEvidenceReceiptTest,ReportingLibraryDistributionIntegrationTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test;
      mvn -B -pl atf-reporting-tests,atf-tests -am
      "-Dtest=ReportEvidenceReceiptTest,ReportingLibraryDistributionIntegrationTest,WholeAtfGovernanceSuiteTest"
      "-Datf.governance.testChanges.baseRef=076a8508cf158dfe01ffebeee99367598d566d6e"
      "-Dsurefire.failIfNoSpecifiedTests=false" package
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportEvidenceReceipt.java
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportEvidenceReceiptTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportingDistributionProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/distribution/ReportingLibraryDistributionIntegrationTest.java
      - atf-reporting-tests/src/test/resources/atf/reporting/distribution/JarConsumer.java.txt
```

</details>


<details>
<summary><strong>Technical control — ATF-WORKSPACE-MAINTENANCE-COLLECTION-CONTROL</strong></summary>

```yaml
testChanges:
  - id: ATF-WORKSPACE-MAINTENANCE-COLLECTION-CONTROL
    status: CLOSED
    base: 58177a8c1e04103f1d160f04eca4b466d2da8381
    expires: 2026-12-21
    reason: "Ties the suite to maintenance, process documentation and inspection of consumer artifacts to a single reproducible gate."
    proof: >-
      mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite"
      "-Datf.maintenance.j0=$env:ATF_MAINTENANCE_J0"
      "-Datf.maintenance.j1=$env:ATF_MAINTENANCE_J1"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceProcessDocumentationGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceWorkspacePairGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceWorkspacePairSuite.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfWorkspaceMaintenanceSuite.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

</details>



<details>
<summary><strong>Technical control — KIT-PHASE-OBSERVATION-COMPONENT-CONTROL</strong></summary>

```yaml
testChanges:
  - id: KIT-PHASE-OBSERVATION-COMPONENT-CONTROL
    status: CLOSED
    base: 58177a8c1e04103f1d160f04eca4b466d2da8381
    expires: 2026-12-21
    reason: "Check the keeping of distinct assertions and coverages in the audit of Test Kit components."
    proof: >-
      mvn -B -ntp -pl atf-test-kit -am "-Dtest=ComponentAuditExtensionComponentTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ComponentAuditExtensionComponentTest.java
```

</details>


<details>
<summary><strong>Technical control — REPORT-OBSERVATION-DISCLOSURE-COMPONENT-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-OBSERVATION-DISCLOSURE-COMPONENT-CONTROL
    status: CLOSED
    base: 58177a8c1e04103f1d160f04eca4b466d2da8381
    expires: 2026-12-21
    reason: "Keep the browser publication and interaction sample for phase-scaled observations in the Extent report."
    proof: >-
      mvn -B -ntp -pl atf-reporting-tests -am
      "-Dtest=AssertionAuditPublicationComponentTest,AssertionAuditObservationDisclosureComponentTest"
      "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditPublicationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditObservationDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/assertions/AssertionAuditObservationDisclosureProbe.java
```

</details>


<details>
<summary><strong>Technical control - Documentary editions</strong></summary>

```yaml
testChanges:
  - id: J0-DOCUMENTATION-EDITIONS-20261122
    status: VERIFIED
    base: 8881e0a172049fb47fd21f171f667700a8edd1f4
    expires: 2026-12-22
    reason: "Add EN / RO editions and keep the same factual controls, negative examples and executable relationships in both languages."
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" "-Datf.maintenance.j0=<source-workspace>" "-Datf.maintenance.j1=<consumer-workspace>" "-Datf.governance.testChanges.baseRef=8881e0a172049fb47fd21f171f667700a8edd1f4" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationDiagramGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguagePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageRules.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceProcessDocumentationGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-test-kit/src/test/README.md
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
```

</details>


<details>
<summary><strong>Editorial governance control</strong></summary>

```yaml
testChanges:
  - id: J0-DOC-EDITORIAL-GUARD-20261122
    status: VERIFIED
    base: d8f7a0bef15bb64ee5e563e2f1017c989c816255
    expires: 2026-12-22
    reason: "Reject observed translation artifacts while preserving literal code, links, matching fence types and existing style checks."
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" "-Datf.maintenance.j0=<source-workspace>" "-Datf.maintenance.j1=<consumer-workspace>" "-Datf.governance.testChanges.baseRef=d8f7a0bef15bb64ee5e563e2f1017c989c816255" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationStyleGovernanceTest.java
```

</details>

<details>
<summary><strong>Documentation lifecycle governance control</strong></summary>

```yaml
testChanges:
  - id: J0-DOC-LIFECYCLE-GUARD-20261122
    status: VERIFIED
    base: 61d6d69f627e475e1d6a9efc1e75983394d1641e
    expires: 2026-12-22
    reason: "Prevent consumer delivery receipts and completed backlog entries from polluting maintained documentation; preserve owner contracts, open criteria and executable historical controls."
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" "-Datf.maintenance.j0=<source-workspace>" "-Datf.maintenance.j1=<consumer-workspace>" "-Datf.governance.testChanges.baseRef=61d6d69f627e475e1d6a9efc1e75983394d1641e" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/hygiene/DocumentationLifecycleGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
```

</details>

<details>
<summary><strong>Root overview and workspace navigation control</strong></summary>

```yaml
testChanges:
  - id: J0-DOC-WORKSPACE-INDEX-20261122
    status: VERIFIED
    base: 8f9e3e4556765683b1975d79eece56d265a0c58c
    expires: 2026-12-22
    reason: "Move cross-workspace orientation to its dedicated README, require local root orientation and one final index link, and retain offline path/fragment checks for portable owned GitHub routes."
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" "-Datf.maintenance.j0=<source-workspace>" "-Datf.maintenance.j1=<consumer-workspace>" "-Datf.governance.testChanges.baseRef=8f9e3e4556765683b1975d79eece56d265a0c58c" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLinkGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/WorkspaceDocumentationLinks.java
```

</details>

<details>
<summary><strong>Verified control — Debug UI producer and first consumer</strong></summary>

```yaml
testChanges:
  - id: J0-DEBUG-UI-CATALOG-20261124
    status: VERIFIED
    base: 287c7ae8c8906f669ea278c68d51e5f507a44ae7
    expires: 2026-12-24
    reason: Register the Debug UI producer artifact and its J1-first consumer boundary, preserving the six flat library pairs, owner routes, native-test ownership and the explicit non-adoption of J2–J7.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" "-Datf.maintenance.j0=<source-workspace>" "-Datf.maintenance.j1=<consumer-workspace>" "-Datf.governance.testChanges.baseRef=287c7ae8c8906f669ea278c68d51e5f507a44ae7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/LibraryDocumentationInventoryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceWorkspacePairGovernanceTest.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

</details>

<details>
<summary><strong>Verified control — source-language governance</strong></summary>

```yaml
testChanges:
  - id: SOURCE-LANGUAGE-GOVERNANCE-20261124
    status: VERIFIED
    base: 287c7ae8c8906f669ea278c68d51e5f507a44ae7
    expires: 2026-12-24
    reason: Add the shared Test Kit source-language scanner and enroll negative, localized-data, inventory, package-cohesion, documentation, and whole-suite checks.
    proof: mvn -o -B -ntp -pl atf-tests,atf-test-kit -am "-Dtest=TestChangeGovernanceTest" "-Datf.governance.testChanges.baseRef=287c7ae8c8906f669ea278c68d51e5f507a44ae7" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-test-kit/src/test/java/atf/testkit/governance/AtfSourceLanguageScannerTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
```

</details>

<a id="configuration-layout-test-control"></a>
<details>
<summary><strong>Verified control — configuration layout and direct IDE execution</strong></summary>

```yaml
testChanges:
  - id: CONFIG-LAYOUT-20261130
    status: VERIFIED
    base: 99138a20102776984edcfde99676c898c107e877
    expires: 2026-12-07
    reason: "Support config-folder discovery and an explicit project output anchor while preserving root-file precedence, explicit overrides, containment and direct IDE execution."
    proof: >-
      mvn -pl atf-reporting-tests,atf-tests -am test
      "-Dtest=AtfTestKitConfigurationLoaderTest,AtfUiConfigurationLoaderTest,AtfConfigurationFilesTest,AtfConsoleConfigurationLoaderTest,ReportConfigurationLayoutTest,AtfReportConfigurationLoaderTest,ConfigurationLayoutIntegrationTest,WholeAtfGovernanceSuiteTest"
      "-Datf.governance.testChanges.baseRef=99138a20102776984edcfde99676c898c107e877"
      "-Dsurefire.failIfNoSpecifiedTests=false"
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-test-kit/src/test/java/atf/testkit/config/AtfTestKitConfigurationLoaderTest.java
      - atf-core/src/test/java/atf/core/config/source/AtfConfigurationFilesTest.java
      - atf-console/src/test/java/atf/console/AtfConsoleConfigurationLoaderTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/configuration/ReportConfigurationLayoutTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/configuration/AtfReportConfigurationLoaderTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/configuration/ConfigurationLayoutIntegrationTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/config/AtfUiConfigurationLoader.java
```

</details>

<a id="j8-documentation-route-control"></a>
<details>
<summary><strong>Verified control — J8 library documentation routes</strong></summary>

```yaml
testChanges:
  - id: J8-LIBRARY-ROUTES-20261130
    status: VERIFIED
    base: e24dc8470867687f326bd154a8972831609f9db8
    expires: 2026-12-07
    reason: "Extend owned route validation to the reporting-only J8 consumer with permanent positive, missing-target and checkout-link probes."
    proof: >-
      mvn -pl atf-tests -am test "-Dtest=WholeAtfGovernanceSuiteTest"
      "-Datf.governance.testChanges.baseRef=e24dc8470867687f326bd154a8972831609f9db8" "-Dsurefire.failIfNoSpecifiedTests=false"
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLinkGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/WorkspaceDocumentationLinks.java
```

</details>

## GOV-LIBRARY-ADOPTION-20261202 — shared governance, native qualification

Portable algorithms are supplied by the common library; wrappers, inventories and project rules remain local. Qualification retains negative controls and native identities.

<details>
<summary><strong>Verified control — Git base and exact paths</strong></summary>

```yaml
testChanges:
  - id: GOV-LIBRARY-ADOPTION-20261202
    status: VERIFIED
    base: 88631b23a6a0b4e24b49978a53b7541237facc49
    expires: 2026-12-16
    reason: Replace duplicated portable governance with shared algorithms while preserving native controls and local policies.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/BinaryConsumerTest.java
      - atf-governance-kit/src/test/java/atf/governance/GovernanceKitTest.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationDiagramGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationProseGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationStyleGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/LibraryDocumentationInventoryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/DocumentationLocalLinks.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/MarkdownAnchorIndex.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/source/ProjectSourceScopeGovernanceTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - pom.xml
```

</details>

<a id="gov-006-native-acceptance"></a>
## GOV-006 — Batch analysis and implementation ownership

Batch analysis preserves the measured inventory and verdicts in all five projects. The [g2 benchmark](../../atf-governance-kit/tools/Source_Analysis_Benchmark.md) records elapsed time and memory separately.

| J0 acceptance | Result |
|---|---|
| GovKit g3 producer | 128 passing native tests, seven publisher checks and byte-identical independent rebuild |
| Project native suite | 244 passing tests in 36 reports, zero skipped |

The tests admit declared facades and reject copied implementations, including renamed copies. The [reuse map](Shared_Governance_Reuse_Map.md) describes the detector boundary and each project’s retained policies.

<details>
<summary><strong>Verified control — source, native fixtures and publication</strong></summary>

```yaml
testChanges:
  - id: GOV-SHARED-HARDENING-20261202
    status: VERIFIED
    base: 52541c6641504551cd14978d0e2d6e840f648f57
    expires: 2026-12-16
    reason: Share batch source admission, lexical mechanisms, Maven facts and publication validation while retaining producer and consumer native authority.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - atf-governance-kit/src/test/resources/atf/governance/legacy-method-spacing.java.fixture
      - atf-governance-kit/src/test/resources/atf/governance/legacy-maven-rules.java.fixture
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-core/src/test/java/atf/core/files/AtfJavaLexicalRegionsTest.java
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/BinaryConsumerTest.java
      - atf-governance-kit/src/test/java/atf/governance/GovernanceKitTest.java
      - atf-governance-kit/src/test/java/atf/governance/MavenDependencyRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/PublishedLibraryPairTest.java
      - atf-governance-kit/src/test/java/atf/governance/SourceInventoryTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/diagram/DiagramProfilesTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/html/EditionRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/links/MarkdownLinkSyntaxTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/DocumentationOwnerRegistryTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/ProfiledDocumentationTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/readability/ReadabilityRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java
      - atf-governance-kit/src/test/java/atf/governance/graph/DirectedGraphsTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaLexicalFactsTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaSourceContextTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaSourceRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaTestDeclarationsTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/NamespaceOwnershipRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/layers/JavaLayerRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/references/JavaReferenceFactsTest.java
      - atf-governance-kit/src/test/java/atf/governance/markdown/MarkdownCodeSpansTest.java
      - atf-governance-kit/src/test/java/atf/governance/maven/MavenPolicyRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/ownership/LegacyImplementationRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/packages/PackageCohesionRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeAnalyzerReportsTest.java
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeTestReportsTest.java
      - atf-governance-kit/src/test/java/atf/governance/xml/XmlDocumentsTest.java
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/api/tests/governance/ArchitectureModuleBoundaryTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerModuleArchitectureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraph.java
      - atf-tests/src/test/java/atf/api/tests/governance/consumers/ConsumerAuditSourceGraphTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/DeploymentFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/ReportingGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/BinaryCoreFixture.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurface.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/ConsumerSuiteCoverageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PublicationPairAcceptance.java
      - pom.xml
```

</details>

<a id="gov-007-native-quality"></a>
## GOV-007 — Native code and test quality

- The g6 producer passed 137 native cases and seven publication controls. An independent build from the Romanian edition reproduced the JAR. The comparison with g3 retained 1,315 signatures across 207 class entries.
- The selected J0 wrappers recorded 244 passing tests with zero skips. Consumer integration has its own native receipts. The [reuse map](Shared_Governance_Reuse_Map.md) identifies the policy owner for each report.
- Qualified J0 source commits — EN `bc80c1f26aba0fe20c000a0bafc4db93ad1ac176` · RO `0f4b1708d26c92c406308c74ae88c2043d67170a`.

<details>
<summary><strong>Change control for the shared quality tools</strong></summary>

```yaml
testChanges:
  - id: GOV-QUALITY-TOOLS-20261203
    status: VERIFIED
    base: db44704c0adeaf20f6306db4664486b89b24c84f
    expires: 2026-12-17
    reason: Preserve the original native controls while sharing report interpretation, diagram diagnostics and physical pair verification.
    proof: mvn -B -ntp -pl atf-tests -am test -Dtest=WholeAtfGovernanceSuiteTest,PlatformLibraryIntegrityTest,PlatformLibraryContractTest,ConsumerAuditSourceGraphTest -Dsurefire.failIfNoSpecifiedTests=false
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/PublishedLibraryPairTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/diagram/DiagramProfilesTest.java
      - atf-governance-kit/src/test/java/atf/governance/reports/QualityEvidenceContractsTest.java
      - atf-governance-kit/src/test/java/atf/governance/packages/PackageCohesionRulesTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - pom.xml
```

</details>

## Method projection native acceptance

```yaml
testChanges:
  - id: GOV-METHOD-PROJECTION-20261204
    status: VERIFIED
    base: b695967009aa1db9c5daac8f73b8bb8c3df5b605
    expires: 2026-12-18
    reason: Qualify the shared source method projection and the transferred generic native report parser probes in the sealed producer build.
    proof: mvn -B -ntp -f atf-governance-kit/pom.xml clean verify
    paths:
      - pom.xml
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/jvm/tests/ReviewedMethodProjectionTest.java
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeTestReportsTest.java
```

## Shared governance consolidation

```yaml
testChanges:
  - id: GOV-SHARED-OWNERSHIP-20261204
    status: VERIFIED
    base: 4e2605e5e3d7d5beaa54619521b329d788355ce2
    expires: 2026-12-18
    reason: Qualify the moved documentation, Java and evidence probes as native producer cases while retaining project integration tests.
    proof: mvn -B -ntp -f atf-governance-kit/pom.xml clean verify
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/documentation/links/MarkdownLinkSyntaxTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/DiagramSupportRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/EditionParityRulesTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/ProfiledDocumentationTest.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/OrderedExecutionEvidenceTest.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/SourceCitationsTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaDeclarationSpacingTest.java
      - atf-governance-kit/src/test/java/atf/governance/jvm/JavaSourceRulesTest.java
      - pom.xml
```

## Java source ownership in the Maven reactor

```yaml
testChanges:
  - id: GOV-MAVEN-SOURCES-20261204
    status: VERIFIED
    base: dd52cd8ac5e9c3129c1489f0e64ce82ff2bc979e
    expires: 2026-12-18
    reason: Move the required Java roots and their refusal and repair probe from J8. J8 retains module selection and package checks.
    proof: mvn -B -ntp -f atf-governance-kit/pom.xml clean verify
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/sources/MavenSourceOwnershipTest.java
      - pom.xml
```

<details>
<summary><strong>Verified control — J0 documentation and standalone test inventory</strong></summary>

The organization gate rejects a ninth entry and missing indexes. Link ownership, Git controls, localized fixtures and the finite inventory of independent producer tests passed their targeted checks.

```yaml
testChanges:
  - id: J0-DOCUMENTATION-LAYOUT-20261204
    status: VERIFIED
    base: caf798e7f1ee453efca75e72129beea0ef925ba2
    expires: 2026-12-11
    reason: Enforce the existing eight-entry documentation layout and reconcile exact paths without weakening documentation or Git controls.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/profiled/EditionParityRulesTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
      - atf-test-kit/src/test/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeploymentTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/core/CoreGovernanceSurfaceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationGovernanceSupport.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContracts.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/hygiene/DocumentationLifecycleGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/structure/DocumentationOrganizationGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceProcessDocumentationGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/maintenance/AtfMaintenanceWorkspacePairGovernanceTest.java
```

</details>

<details>
<summary><strong>Verified control — producer test register scope</strong></summary>

```yaml
testChanges:
  - id: J0-PRODUCER-TEST-REGISTER-20261204
    status: VERIFIED
    base: caf798e7f1ee453efca75e72129beea0ef925ba2
    expires: 2026-12-11
    reason: Guarantee that the verified producer register covers library and producer governance paths only.
    proof: mvn -o -B -ntp -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeGovernanceTest.java
```

</details>

## Markdown evidence tables

```yaml
testChanges:
  - id: GOV-009-20261204
    status: VERIFIED
    base: 7b3b5bfa1125788c540aefd80e5ab9ef266d66fa
    expires: 2026-12-18
    reason: Qualify shared checks for table rows and evidence sources. The consumer retains its inventory and table policy.
    proof: mvn -B -ntp -f atf-governance-kit/pom.xml clean verify
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/documentation/tables/EvidenceTableRulesTest.java
      - pom.xml
```


<details>
<summary><strong>Verified control — selection evidence qualification</strong></summary>

```yaml
testChanges:
  - id: J0-SELECTION-EVIDENCE-20261204
    status: VERIFIED
    base: 4978f2def4a8bbcf0426e2e085af2e793cd2b3e5
    expires: 2026-12-31
    reason: Qualify the reusable selection receipt through original Surefire identity, published Extent bytes and repaired negative controls.
    proof: mvn -o -B -ntp -f atf-governance-kit/pom.xml clean verify
    paths:
      - pom.xml
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeTestReportsTest.java
```

</details>

<details>
<summary><strong>Technical control — workspace map governance</strong></summary>

```yaml
testChanges:
  - id: J0-WORKSPACE-MAP-20261204-EN
    status: VERIFIED
    base: 4500aee7d39da079a2e95926347c1f1a6d33c55e
    expires: 2026-12-31
    reason: Route README navigation and documentation governance to the synchronization map, with one published documentation link per project through J8.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=4500aee7d39da079a2e95926347c1f1a6d33c55e test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/WorkspaceDocumentationLinks.java
  - id: J0-WORKSPACE-MAP-20261204-RO
    status: VERIFIED
    base: 4927b2e2f93820216c9de94c2b20790b62d4ecea
    expires: 2026-12-31
    reason: Route README navigation and documentation governance to the synchronization map, with one published documentation link per project through J8.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=4927b2e2f93820216c9de94c2b20790b62d4ecea test
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/links/WorkspaceDocumentationLinks.java
```

</details>

## Shared test-change gate

<details>
<summary><strong>Native evidence for both editions</strong></summary>

```yaml
testChanges:
  - id: GOV-010-G12-PUBLISHED-EN
    status: VERIFIED
    base: a9f9516cd5a826650705ba62c1dfa2a06d22ebe4
    expires: 2027-01-03
    reason: Integrate shared test-change admission and native receipts with the published selection-evidence producer.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: true
    evidenceSha256: 18550459ce3fb8ce22d42488891b79c0ebeb5842c3112ed92dc202fd7d3aa92e
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/GitChangeSnapshot.java
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeControl.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeGate.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeReceipts.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/test/java/atf/governance/changes/NativeChangeReportsTest.java
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChanges.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChangesTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeRequest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - docs/governance/test-change-roots.txt
      - pom.xml
  - id: GOV-010-G12-PUBLISHED-RO
    status: VERIFIED
    base: 37a2582d4b63dfda1325ae9f94bcc56c7b9dd49b
    expires: 2027-01-03
    reason: Integrate shared test-change admission and native receipts with the published selection-evidence producer.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: true
    evidenceSha256: 8184b11954cc4500ede4fb5ef77150cbc916de0e5cb9665a12bd7794d6327f6e
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/GitChangeSnapshot.java
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeControl.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeGate.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeReceipts.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/test/java/atf/governance/changes/NativeChangeReportsTest.java
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/FeedbackTestChangeRequests.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChanges.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/GitTestChangesTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicy.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangePolicyTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/changes/TestChangeRequest.java
      - atf-tests/src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java
      - docs/governance/test-change-roots.txt
      - pom.xml
```

</details>

<details>
<summary><strong>Producer Surefire receipts for pytest support</strong></summary>

```yaml
testChanges:
  - id: GOV-PYTEST-G17-EN
    status: VERIFIED
    base: 5cff02b2c970b758d4679f07fc996f16e53b116f
    expires: 2027-01-03
    reason: Publish and qualify original scoped pytest acceptance and rejection receipts.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    evidenceSha256: 564d61d50f1c45bfa812f5997b1991e15b9063ce4cd32c17d5fe88d5f616db7b
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/main/java/atf/governance/reports/NativeTestDocument.java
      - atf-governance-kit/src/test/java/atf/governance/changes/NativeChangeReportsTest.java
      - pom.xml
  - id: GOV-PYTEST-G17-RO
    status: VERIFIED
    base: f443503a36ba403a62cdb6c00359e59fa85c772c
    expires: 2027-01-03
    reason: Publish and qualify original scoped pytest acceptance and rejection receipts.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    evidenceSha256: 652092305b1c9faf832bc5eb9b833c70e40bab2d77f080d930cdb8f57ce9fe44
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/main/java/atf/governance/reports/NativeTestDocument.java
      - atf-governance-kit/src/test/java/atf/governance/changes/NativeChangeReportsTest.java
      - pom.xml
```

</details>

<details>
<summary><strong>Surefire receipts for Console ownership and documentation</strong></summary>

```yaml
testChanges:
  - id: GOV-CLI-OUTPUT-G18-EN
    status: VERIFIED
    base: 5c1ac08f7e574408bf896ec9bff1c2f1818f0c95
    expires: 2027-01-03
    reason: Move protected-change and evidence streams to Console and preserve native verdicts.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    evidenceSha256: 23620bbdcc230ee6f0b5e7f71f09b47dd9e0f34d8bc3552ec638d795d60ab91c
    paths:
      - atf-console/pom.xml
      - atf-console/src/test/java/atf/console/governance/GovernanceProcessTest.java
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/reports/SelectionEvidenceCli.java
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeTestReportsTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageRules.java
      - pom.xml
  - id: GOV-CLI-OUTPUT-G18-RO
    status: VERIFIED
    base: e35b0f6d650771f2add31b647b4c50f9394bb43d
    expires: 2027-01-03
    reason: Move protected-change and evidence streams to Console and preserve native verdicts.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    evidenceSha256: 460626c34af569066fb4b137aa70caa12c98673899bc33e2d2ab600abc6ca140
    paths:
      - atf-console/pom.xml
      - atf-console/src/test/java/atf/console/governance/GovernanceProcessTest.java
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/reports/SelectionEvidenceCli.java
      - atf-governance-kit/src/test/java/atf/governance/reports/NativeTestReportsTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/language/DocumentationLanguageRules.java
      - pom.xml
```

</details>

## J0-DOC-DIRECTORY-20261209

```yaml
testChanges:
  - id: J0-DOC-DIRECTORY-20261209-EN
    status: VERIFIED
    evidenceSha256: a4422f696c889118540d1fe6a4b93dbd126e86139720b02f4bbc1f96c97735ff
    base: b16ce4f63bf861dce2355a18a64abf8d8c6019bf
    expires: 2027-03-09
    reason: Select the canonical guides after moving test design and declaration into engineering practices.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=DocumentationOrganizationGovernanceTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: J0-DOC-DIRECTORY-20261209-RO
    status: VERIFIED
    evidenceSha256: aa3a114cc3b5f47b2d15cead4e9060ba4555407a388301fef8fc1b45bdf93c03
    base: d7a311db748345711fb46f06a9df162c38835462
    expires: 2027-03-09
    reason: Selectează căile canonice ale ghidurilor despre proiectarea și declararea testelor după mutare.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=DocumentationOrganizationGovernanceTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

<a id="documentation-target-parity"></a>

<details>
<summary><strong>Documentation target parity</strong></summary>

```yaml
testChanges:
  - id: DOC-EDITION-TARGET-ORDER-RO
    status: VERIFIED
    base: e4671ab52b4bc8e02cc8de7d31aff179d441178f
    expires: 2027-01-03
    reason: Match the shared documentation target registration order across the English and Romanian editions.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    evidenceSha256: 74b895bb2c33a56327fbd2eaf02fb89de7680530f0ec883bbd28e034b2e958c5
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

<a id="complete-ui-comparisons"></a>

<details>
<summary><strong>Complete UI comparisons</strong></summary>

```yaml
testChanges:
  - id: REPORT-UI-COMPARISONS-EN
    status: VERIFIED
    evidenceSha256: d480edc5be83801ebe8e4ff8690ed362e36bb353dd21a0d486a74e2f657b981e
    base: 548082ec0a6f22d493000d40bfa7bf4cadc6c019
    expires: 2027-01-03
    reason: Capture complete sanitized UI operands and qualify their owned disclosure and rejection controls.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/AssertionProjectionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/values/UiFullValueFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/values/UiFullValueComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiFullValueBrowserComponentTest.java
  - id: REPORT-UI-COMPARISONS-RO
    status: VERIFIED
    evidenceSha256: 414a2cbd10e6df9e1b270c3304fa0a6e79029000dbd481f14eee908a3d0fd011
    base: 9683d7e5210f4bdb7fcf5c501ee9ad6a069e6f7e
    expires: 2027-01-03
    reason: Capture complete sanitized UI operands and qualify their owned disclosure and rejection controls.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/AssertionProjectionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/values/UiFullValueFixture.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/values/UiFullValueComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiFullValueBrowserComponentTest.java
```

</details>

<a id="external-observation-owner"></a>

<details>
<summary><strong>External observation owner</strong></summary>

```yaml
testChanges:
  - id: REPORT-EXTERNAL-OBSERVATION-EN
    status: VERIFIED
    evidenceSha256: 93c83facc0ff55662c243e7d047a9b6b2275bfd198200e60bf28097c0f0f29cc
    base: c45c84c74733d6b499c5931b45a5d7a0d53a456d
    expires: 2027-01-03
    reason: Select the original phase-owned observation and exercise its independent rejection.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/assertions/AssertionAuditObservationDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditObservationDisclosureComponentTest.java
  - id: REPORT-EXTERNAL-OBSERVATION-RO
    status: VERIFIED
    evidenceSha256: a00fe4860828905ed9ff1c6fc298305fb34602e47fa49dbfc8160198a6ac6fa9
    base: d3fd1e6d39d1d335e5730e53c469e08e04ee90b1
    expires: 2027-01-03
    reason: Select the original phase-owned observation and exercise its independent rejection.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/assertions/AssertionAuditObservationDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditObservationDisclosureComponentTest.java
```

</details>

<a id="source-admission-control"></a>
<a id="controlul-admiterii-surselor"></a>

[Source admission verification](../../release/source-admission/README.md)

<details>
<summary><strong>Source admission checks</strong></summary>

```yaml
testChanges:
  - id: KIT-SOURCE-ADMISSION-EN
    status: VERIFIED
    evidenceSha256: 16f883697a7e85b82cc2aca3f56cbb4953c014377dc9fba5a2d83130dc011867
    base: d9f02f1b9d4f164d1b767bdab88cca2cdd088406
    expires: 2027-01-05
    reason: Require authored Java and declared Reporting test sources before native source review.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AtfSourceReadabilityGovernanceTest,ProjectSourceScopeGovernanceTest,SourceLanguageGovernanceTest,ReportingHarnessOwnershipTest,GovernanceDeploymentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/source/ProjectSourceScopeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
  - id: KIT-SOURCE-ADMISSION-RO
    status: VERIFIED
    evidenceSha256: be4053106be9f03703865c5872887187f4417d86c29a1ae4f5d3f41aac0f4981
    base: f3927670f1a5178f4bba94851331fc598afbac23
    expires: 2027-01-05
    reason: Require authored Java and declared Reporting test sources before native source review.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AtfSourceReadabilityGovernanceTest,ProjectSourceScopeGovernanceTest,SourceLanguageGovernanceTest,ReportingHarnessOwnershipTest,GovernanceDeploymentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/source/ProjectSourceScopeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
```

</details>

<a id="test-kit-parallel-acceptance-control"></a>

<details>
<summary><strong>Parallel acceptance checks</strong></summary>

```yaml
testChanges:
  - id: KIT-PARALLEL-ACCEPTANCE-EN
    status: VERIFIED
    evidenceSha256: c6538fe98ce850636bc149c3d1d709f0f21aabd4718ddc3f6e33432a6123e472
    base: 79d7b14077e0fc9862f0b5efe9e6417fee34d097
    expires: 2027-01-05
    reason: Qualify parallel class and suite ownership and verify scoped restoration after an injected error.
    proof: 'mvn -B -ntp -pl atf-test-kit,atf-tests -am -Dtest=ScopedComponentAuditExtensionComponentTest,ScopedAcceptanceRunTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
      - atf-test-kit/src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java
  - id: KIT-PARALLEL-ACCEPTANCE-RO
    status: VERIFIED
    evidenceSha256: 6c0482bda905f9e442aad979100e4018c590d3d15c67b314361ea1a2784d7f1b
    base: d12af7162520126bd215f650599863bd7325bfc2
    expires: 2027-01-05
    reason: Qualify parallel class and suite ownership and verify scoped restoration after an injected error.
    proof: 'mvn -B -ntp -pl atf-test-kit,atf-tests -am -Dtest=ScopedComponentAuditExtensionComponentTest,ScopedAcceptanceRunTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
      - atf-test-kit/src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java
```

</details>

<a id="failure-evidence-return-focus"></a>

<details>
<summary><strong>Failure evidence audit and return focus</strong></summary>

```yaml
testChanges:
  - id: REPORT-FAILURE-AUDIT-EN
    status: VERIFIED
    evidenceSha256: 9f50f3678add7e30153e7659ab321077be5498cf78dbd4da742cb4e9474d7d41
    base: 585c39e54fd0cd6c3b1ff648fae7884f45b48e21
    expires: 2027-01-03
    reason: Prove each owned failure mutation and the original link focus on return to Fails.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiFailureMutationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
  - id: REPORT-FAILURE-AUDIT-RO
    status: VERIFIED
    evidenceSha256: 652fa142f7eda3affb957afb3116ac1c322da46b196eba785ee61a05d0af3f9c
    base: d8b81d11a96f16a07cc7554deefc505e9fb3d20f
    expires: 2027-01-03
    reason: Prove each owned failure mutation and the original link focus on return to Fails.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiFailureMutationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
```

</details>

<a id="reporting-public-api-admission"></a>
## Reporting public API admission

[Verification in release](../../release/reporting-public-api/README.md)

<details>
<summary><strong>Reporting public API admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-PUBLIC-API-CONTRACT-EN
    status: VERIFIED
    evidenceSha256: 01f59d09cc9727cb97ceae68ba16507950623c8839702936d79017bae8696035
    base: 234775920cfaa71999dd154040aee3bb942d913c
    expires: 2027-01-05
    reason: Bind the supported Reporting API to executable obligations and validate the external client.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-tests -am -Dtest=ReportingAdapterCapabilitiesTest,ReportingPublicApiContractTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingAdapterCapabilitiesTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingPublicApiContractTest.java
      - atf-reporting/src/test/resources/atf/reporting/standalone/contract/PublicApiClient.java.txt
  - id: REPORT-PUBLIC-API-CONTRACT-RO
    status: VERIFIED
    evidenceSha256: 9c4dd87446336ff120f7b5c470474e12c262f37ea497718953a0dc2a1b1ff51c
    base: 2367218a7c373433465e10e5de189b6ab48c4613
    expires: 2027-01-05
    reason: Bind the supported Reporting API to executable obligations and validate the external client.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-tests -am -Dtest=ReportingAdapterCapabilitiesTest,ReportingPublicApiContractTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingAdapterCapabilitiesTest.java
      - atf-reporting/src/test/java/atf/reporting/standalone/contract/ReportingPublicApiContractTest.java
      - atf-reporting/src/test/resources/atf/reporting/standalone/contract/PublicApiClient.java.txt
```

</details>

<a id="reporting-scenario-duration-admission"></a>
## Reporting scenario timing admission

[Verification in release](../../release/reporting-scenario-duration/README.md)

<details>
<summary><strong>Reporting scenario timing admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-SCENARIO-CLOCK-EN
    status: VERIFIED
    evidenceSha256: 225e3faa1abcda692475ae22d4cb9470dcb89589eab8a159843fe21d4732edc4
    base: fd54271adf210b7e4195fcc37ca5f4008852936e
    expires: 2027-01-05
    reason: Verify scenario elapsed time and measured steps in both renderers.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ScenarioDurationComponentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ScenarioDurationComponentTest.java
  - id: REPORT-SCENARIO-CLOCK-RO
    status: VERIFIED
    evidenceSha256: 051af9329a549d8d6f590a6626ddc2f0a8f0467730e8ba412d1cb47eb24cde7a
    base: ddac4892203c9139d73f0750f5c8eee81e0f02c7
    expires: 2027-01-05
    reason: Verify scenario elapsed time and measured steps in both renderers.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ScenarioDurationComponentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ScenarioDurationComponentTest.java
```

</details>

<a id="reporting-observed-png-admission"></a>
## Reporting observed PNG admission

[Verification in release](../../release/reporting-observed-png/README.md)

<details>
<summary><strong>Reporting observed PNG admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-OBSERVED-PNG-EN
    status: VERIFIED
    evidenceSha256: a71b29344294e8d1d06bd04ff8624cdd44c0128cf9bf833ca279df2ea03bb1d1
    base: 48d41a6559a286dbe2cafb4d7b7191f4fd089471
    expires: 2027-01-05
    reason: Verify action, validation owner, caption and PNG identity on the published report.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ObservedScreenshotProfileComponentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ObservedScreenshotProfileComponentTest.java
  - id: REPORT-OBSERVED-PNG-RO
    status: VERIFIED
    evidenceSha256: f65e0ffe1e247436d8125d51846b7e6721e85a5f887aa90ab20d17af0309c7c2
    base: 6e0aa6d7a0f460bee5179bbf96b600931590bee7
    expires: 2027-01-05
    reason: Verify action, validation owner, caption and PNG identity on the published report.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=ObservedScreenshotProfileComponentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ObservedScreenshotProfileComponentTest.java
```

</details>

<a id="reporting-result-badge-admission"></a>
## Reporting RESULT geometry admission

[Verification in release](../../release/reporting-result-badge/README.md)

<details>
<summary><strong>Reporting RESULT geometry admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-RESULT-BADGE-EN
    status: VERIFIED
    evidenceSha256: 010f206702f77022efcb1dfdbe21d98962b11e6c6dfcb02ec9e9ceff65ac6eed
    base: 7b568008f2a855c62928971bfbe941d73dd6d4a6
    expires: 2027-01-05
    reason: Verify RESULT geometry in both renderers and preserve the original comparison and verdict.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=NarrowEvidenceReadabilityComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/readability/NarrowEvidenceReadabilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/ResultBadgeGeometryProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportReportFixture.java
  - id: REPORT-RESULT-BADGE-RO
    status: VERIFIED
    evidenceSha256: 65c9653d7f8067b7c6c6ebcc5a7aff83bfbe89ef13f050e54cc92e84bb437eb6
    base: 373b96a98482736c655271fecba1fcd82d0f8ec3
    expires: 2027-01-05
    reason: Verify RESULT geometry in both renderers and preserve the original comparison and verdict.
    proof: 'mvn -B -ntp -pl atf-reporting-tests,atf-tests -am -Dtest=NarrowEvidenceReadabilityComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/readability/NarrowEvidenceReadabilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/ResultBadgeGeometryProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportReportFixture.java
```

</details>

<a id="reporting-flow-projection-admission"></a>
## Reporting unified flow admission

[Verification in release](../../release/reporting-flow-projection/README.md)

<details>
<summary><strong>Reporting unified flow admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-FLOW-PROJECTION-EN
    status: VERIFIED
    evidenceSha256: 062daf8dc7426ff1f6db7fbf342547022c7fcb73757d3acf36c6ee72c694e625
    base: 3c5806075242394097c3ffe76b8e5000f8eaa783
    expires: 2027-01-05
    reason: Verify typed flow projection, report scope behavior and equivalent renderer evidence.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=UiUnifiedFlowProjectionTest,UiCrossPhaseProjectionComponentTest,UiCrossPhaseCompactFlowComponentTest,ExtentUnifiedFlowMultipleScreenshotTest,BodyOnlyUnifiedFlowComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseCompactFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentUnifiedFlowMultipleScreenshotTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/BodyOnlyUnifiedFlowProbe.java
  - id: REPORT-FLOW-PROJECTION-RO
    status: VERIFIED
    evidenceSha256: a27e9c98cc2b83a49ee7f0b1f3a893559856d9a868899430557baa511f55c265
    base: d2baef91e225c9b4452654c62db5bcd298d3fdfe
    expires: 2027-01-05
    reason: Verify typed flow projection, report scope behavior and equivalent renderer evidence.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=UiUnifiedFlowProjectionTest,UiCrossPhaseProjectionComponentTest,UiCrossPhaseCompactFlowComponentTest,ExtentUnifiedFlowMultipleScreenshotTest,BodyOnlyUnifiedFlowComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/ui/UiUnifiedFlowProjectionTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/profile/UiCrossPhaseCompactFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentUnifiedFlowMultipleScreenshotTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/BodyOnlyUnifiedFlowProbe.java
```

</details>

<a id="reporting-basic-redaction-admission"></a>
## Reporting Basic redaction admission

[Verification in release](../../release/reporting-basic-redaction/README.md)

<details>
<summary><strong>Reporting Basic redaction admission</strong></summary>

```yaml
testChanges:
  - id: REPORT-BASIC-REDACTION-EN
    status: VERIFIED
    evidenceSha256: 81f31838cb30d9df1d790fef9814b605dfa9f07b0b324e3b38105b52291bc674
    base: ffa420a92ad5d044d44020dee563414e7e66bc1c
    expires: 2027-01-05
    reason: Prove original Basic labels and masked credentials in both physical renderer outputs.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=ReportingStandaloneContractTest,AssertionAuditPublicationComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditPublicationComponentTest.java
  - id: REPORT-BASIC-REDACTION-RO
    status: VERIFIED
    evidenceSha256: f784c0f34a8e297b94447c55a351f39dc8c3767f1934370dd72a1298dac865d4
    base: 28a47ff257ef569cf2ad44c6971a0d3b5f2fa20b
    expires: 2027-01-05
    reason: Prove original Basic labels and masked credentials in both physical renderer outputs.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=ReportingStandaloneContractTest,AssertionAuditPublicationComponentTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditPublicationComponentTest.java
```

</details>

<a id="governance-kit-distribution-layout-admission"></a>
## Governance Kit distribution layout admission

[Published library guide](../../lib/README.Governance.md#governance-kit)

<details>
<summary><strong>Governance Kit distribution layout admission</strong></summary>

```yaml
testChanges:
  - id: GOV-PACKAGE-FOLDER-EN
    status: VERIFIED
    evidenceSha256: 5c92883191b408a46b3e6f122a534ab8c4359dfc9a3b2d16c8d7667dd36c509d
    base: c107d9de782c0320bcbe61913ad13f3db3ffcba0
    expires: 2027-01-05
    reason: Verify the declared adjacent Governance Kit pair, loaded class origin and documentation links after grouping the producer delivery.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationTargetGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
  - id: GOV-PACKAGE-FOLDER-RO
    status: VERIFIED
    evidenceSha256: c3034bac7aa105a59a18b4b5fce9d0f1387af976ac1debe182ac489d3f10356d
    base: 0d6d6712caf2909631ca9e98b1834e58f7c9734d
    expires: 2027-01-05
    reason: Verify the declared adjacent Governance Kit pair, loaded class origin and documentation links after grouping the producer delivery.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationTargetGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/README.md
```

</details>

<a id="essential-governance-proof-admission"></a>
## Essential governance proof admission

[What essential tests prove](ATF_Governance_Library.md#essential-rule-proofs)

<details>
<summary><strong>Essential governance proof admission</strong></summary>

```yaml
testChanges:
  - id: GOV-RULE-PROOFS-EN
    status: VERIFIED
    evidenceSha256: 6c0e04919f365d5cee59486081cbfab92c94d4df86f154ded5cfd8a40abb3ce9
    base: b95615ddf733660987c62ee0b1a3f51570d469db
    expires: 2027-01-05
    reason: Prove immutable receipt ancestry and required native wrapper selection.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=TestChangeGateTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDiagramGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
  - id: GOV-RULE-PROOFS-RO
    status: VERIFIED
    evidenceSha256: 122854404d71aa2a2245ecc3803a9ed2773c89f9b323f3347467347ff3b9af52
    base: 7cc94272ca74401bf4fae43cc0fbb769a7212d55
    expires: 2027-01-05
    reason: Prove immutable receipt ancestry and required native wrapper selection.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=TestChangeGateTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDiagramGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>
