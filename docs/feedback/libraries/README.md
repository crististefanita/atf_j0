<a id="libraries-and-maintenance"></a>
<a id="biblioteci-și-mentenanță"></a>
# Library feedback and maintenance

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Find who owns a shared issue. Use the [feedback standard](../../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise) to record the trigger, observed result and smallest reproducing check with that owner.

<a id="core"></a>
<a id="core-urlconnection-cancel-126--body-subscription-and-dispatch-ownership"></a>
<a id="core-console-redaction-124--sanitize-every-emitted-console-channel"></a>
<a id="core-transport-cancel-125--retain-ownership-of-the-upstream-http-future"></a>
## Core

J0 owns transport execution and cancellation, shared redaction and file publication. [Core contract](../../../atf-core/README.md#proiecția-console-și-anularea-transportului) · [Consumer guide](../../architecture/ATF_Core_Consumer.md)

<a id="test-kit"></a>
<a id="kit-acceptance-diagnostics-123--reuse-scope-preserve-causes"></a>
<a id="kit-acceptance-diagnostics-123--reutilizează-scope-ul-și-păstrează-cauzele"></a>
## Test Kit

J0 owns the neutral assertion, scope and lifecycle primitives. Each consumer qualifies the published pair and owns its runner adapter. [Test Kit contract](../../../atf-test-kit/README.md) · [Scoped acceptance](../../../atf-test-kit/README.md#scoped-launch-of-acceptance)

<details>
<summary><strong>Staging test-change control for Test Kit</strong></summary>

```yaml
testChanges:
  - id: KIT-J0-02-FIXTURE-ISOLATION-EN
    status: ACTIVE
    base: ba190ce868684f91ce690ad0ffb39b95727df452
    expires: 2027-01-15
    reason: Allocate setup and body failures per launch while preserving their identities and the exact suppressed publication error.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitSuiteSelectionIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
  - id: KIT-J0-02-FIXTURE-ISOLATION-RO
    status: ACTIVE
    base: 3a9a401318ae166eef59ce22b408ba5a50b7209c
    expires: 2027-01-15
    reason: Alocă erorile de pregătire și execuție pentru fiecare lansare. Păstrează identitatea cauzelor și eroarea de publicare suprimată.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitSuiteSelectionIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
  - id: KIT-NATIVE-DIRECT-SUITE-EN
    status: ACTIVE
    base: ba190ce868684f91ce690ad0ffb39b95727df452
    expires: 2027-01-15
    reason: Execute the scoped audit directly and through real native suites in the same JVM.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitSuiteSelectionIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/standalone/KitSuiteSelectionIntegrationTest.java
  - id: KIT-NATIVE-DIRECT-SUITE-RO
    status: ACTIVE
    base: 3a9a401318ae166eef59ce22b408ba5a50b7209c
    expires: 2027-01-15
    reason: Execute the scoped audit directly and through real native suites in the same JVM.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitSuiteSelectionIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/standalone/KitSuiteSelectionIntegrationTest.java
```

</details>

<a id="console"></a>
## Console

J0 owns the shared console output and formatting. [Console contract](../../../atf-console/README.md)

<a id="mock"></a>
## Mock

J0 owns catalog loading, route selection and offline responses. The consuming project owns retry, cancellation and evidence for its test scenarios.

[Mock contract](../../../atf-mock/README.md) · [JAR/POM guide](../../../lib/README.Mock.md) · [Decision on shared failure fixtures](../../../release/mock-fault-scope/README.md)

<a id="workspace-maintenance"></a>
## Workspace maintenance

The workspace protocol defines approval order and independent consumer acceptance. Record functional gaps with the project that owns the behavior.

[Maintenance protocol](../../execution/ATF_Workspace_Synchronization.md#maintenance-increment-protocol) · [When to evaluate LangGraph](../../execution/ATF_Workspace_Synchronization.md#orchestration-runtime-decision) · [Maintenance tests](../../../atf-tests/README.md#mentenanța-perechii-j0j1)

<a id="ai-evaluation"></a>
## AI evaluation

J1 owns open evaluator and workflow criteria in its `docs/feedback/README_AI_Evaluation.md`. J0 documents the delivered comparison contract.

[ATF Validation](../../../atf-validation/README.md)

[Feedback registry](../README.md) · [Feedback standard](../../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
