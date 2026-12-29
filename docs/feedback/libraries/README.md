<a id="libraries-and-maintenance"></a>
<a id="biblioteci-și-mentenanță"></a>
# Feedback și mentenanță pentru biblioteci

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Găsești aici responsabilul unei probleme comune. Folosește [standardul de feedback](../../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise) ca să notezi la responsabil declanșatorul, rezultatul observat și cea mai mică probă de reproducere.

<a id="core"></a>
<a id="core-urlconnection-cancel-126--body-subscription-and-dispatch-ownership"></a>
<a id="core-console-redaction-124--sanitize-every-emitted-console-channel"></a>
<a id="core-transport-cancel-125--retain-ownership-of-the-upstream-http-future"></a>
## Core

J0 răspunde de execuția și anularea transportului, mascarea comună și publicarea fișierelor. [Contractul Core](../../../atf-core/README.md#proiecția-console-și-anularea-transportului) · [Ghidul consumatorului](../../architecture/ATF_Core_Consumer.md)

<a id="test-kit"></a>
<a id="kit-acceptance-diagnostics-123--reuse-scope-preserve-causes"></a>
<a id="kit-acceptance-diagnostics-123--reutilizează-scope-ul-și-păstrează-cauzele"></a>
## Test Kit

J0 întreține mecanismele neutre de aserțiune, delimitare și ciclu de viață. Fiecare consumator califică perechea publicată și răspunde de adaptorul său de execuție. [Contractul Test Kit](../../../atf-test-kit/README.md) · [Acceptanța delimitată](../../../atf-test-kit/README.md#scoped-launch-of-acceptance)

<details>
<summary><strong>Control de staging pentru schimbarea testului din Test Kit</strong></summary>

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
## Consolă

J0 întreține afișarea și formatarea comună în consolă. [Contractul Console](../../../atf-console/README.md)

<a id="mock"></a>
## Mock

J0 întreține încărcarea catalogului, alegerea rutei și răspunsul offline. Proiectul consumator răspunde de reîncercări, anulare și dovezile propriilor scenarii.

[Contractul Mock](../../../atf-mock/README.md) · [Ghidul JAR/POM](../../../lib/README.Mock.md) · [Decizia privind simularea eșecurilor](../../../release/mock-fault-scope/README.md)

<a id="workspace-maintenance"></a>
## Mentenanța spațiilor de lucru

Protocolul stabilește ordinea aprobărilor și verificarea independentă în fiecare proiect consumator. Înregistrează lacunele la proiectul responsabil de comportament.

[Protocolul de mentenanță](../../execution/ATF_Workspace_Synchronization.md#maintenance-increment-protocol) · [Când evaluăm LangGraph](../../execution/ATF_Workspace_Synchronization.md#orchestration-runtime-decision) · [Teste de mentenanță](../../../atf-tests/README.md#mentenanța-perechii-j0j1)

<a id="ai-evaluation"></a>
## Evaluare AI

J1 răspunde de criteriile deschise ale evaluatorului și ale fluxului de lucru în propriul `docs/feedback/README_AI_Evaluation.md`. J0 documentează contractul de comparare livrat.

[ATF Validation](../../../atf-validation/README.md)

[Registrul de feedback](../README.md) · [Standardul de feedback](../../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
