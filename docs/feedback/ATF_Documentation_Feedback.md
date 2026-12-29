# Feedback documentație — contracte deținute în sursă

## Pe scurt

J0 deține documentația bibliotecilor sursă și a regresiilor Reporting. Criteriile comune ale consumerilor rămân în J1; transferul unei constatări nu demonstrează implementarea.

<a id="doc-reporting-prose--remaining-detailed-section-review"></a>
<a id="doc-reporting-prose--revizia-rămasă-a-secțiunilor-detaliate"></a>
<a id="joint-documentation---owner-j1"></a>
<a id="documentație-comună--owner-j1"></a>
<a id="doc-context-deployment-111--prioritate-81"></a>
## Ownership și contracte păstrate

| Limită | Owner și autoritate |
|---|---|
| proză și exemple ale bibliotecilor sursă | README-ul modulului, codul și testele native din J0 |
| stil comun și paritatea edițiilor | [Standardul documentar](../practices/README_Atf_DocumentationBestPractices.md#maintained-language-editions), cu verdict în CI pentru perechea publicată |
| scenarii ale consumerilor și criterii comune din afara bibliotecilor | J1; acceptanța independentă rămâne la fiecare consumer |

<a id="doc-testing-guide-native-admission"></a>
## DOC-TESTING-GUIDE — admitere nativă și publicare

**Deschis · Governance Kit.** Producătorul folosește admiterea și refuzul nativ pentru schimbările protejate. Rămân de calificat limita checkout-ului Windows și selecția din ghid în ambele ediții.

- Exercită diff-ul staged gol, căile delimitate cu NUL, diff-ul binar și staging-ul cu termen limită în indexul Git privat. Verifică statusul procesului și căile protejate în fiecare caz.
- Închide cu rezultatele originale de admitere și refuz pentru același perimetru și cu o pereche validată de ediții.

[Ghidul de testare](../execution/ATF_TestingStrategy.md) · [Baseline pentru schimbări de teste](../governance/ATF_Test_Changes_Baseline.md)

<details>
<summary><strong>Modificările protejate ale țintelor documentare</strong></summary>

```yaml
testChanges:
  - id: DOC-TESTING-STRATEGY-EN
    status: ACTIVE
    base: be8223a8812012b5c1bbae8b281e3272af3c1447
    expires: 2027-01-15
    reason: Retarget the documentation checks to the strategy that owns the moved contracts. Keep the reader-map mutation and the deployment fallback.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=be8223a8812012b5c1bbae8b281e3272af3c1447 test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
  - id: DOC-TESTING-STRATEGY-RO
    status: ACTIVE
    base: f7f136ba256de3fa335af74375e81d960dd4382b
    expires: 2027-01-15
    reason: Retarget the documentation checks to the strategy that owns the moved contracts. Keep the reader-map mutation and the deployment fallback.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=f7f136ba256de3fa335af74375e81d960dd4382b test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

## DOC-MODULE-README — documentează fiecare modul întreținut

**Deschis · Governance Kit.** Un director sursă accesibil poate trece verificarea chiar dacă modulului îi lipsește README-ul. Identifică modulele întreținute din declarațiile de build și responsabilii expliciți pentru sursele comune.

Închide cu un modul adăugat după inventarul inițial și refuzuri independente pentru un README lipsă, un README gol și o redirecționare către sursă. Califică adopția în Chess și verifică portabilitatea pe o a doua structură de module.

<a id="doc-guide-prose--remaining-maintenance-terminology"></a>
<a id="doc-guide-prose--terminologia-rămasă-a-mentenanței"></a>

[Acceptanța Test Kit în scope](../../atf-test-kit/README.md#scoped-launch-of-acceptance) și [protocolul copiilor de lucru](../execution/ATF_Workspace_Synchronization.md#delivered-changes) descriu cine lansează testele, cum se adoptă pachetul și ce verifică local consumatorul.

<a id="source-language-english-2026-11-24"></a>
<a id="source-language-en-2026-11-24--english-source-and-comments"></a>
<a id="source-language-en-2026-11-24--sursă-și-comentarii-în-engleză"></a>
## Contractul limbii sursei

[Regula limbii sursei](../practices/README_Atf_CodeBestPractices.md#source-language-rule) definește contractul întreținut și ownership-ul scannerului.

<a id="source-language-adoption-2026-11-24"></a>
<a id="source-language-adoption"></a>

## Adoptarea regulii de limbă la consumatorii ATF

**Stare: Deschis.** J0/J1 stabilesc regula comună Java/MJS. Ceilalți owneri ATF au nevoie de un gate local verificat înainte ca regula să fie declarată universală.

- Inventariază limbajele și rădăcinile sursă întreținute în fiecare modul; exclude explicit sursele generate.
- Adoptă scannerul Test Kit acolo unde sintaxa este suportată. Pentru alte limbaje, extinde-l cu fixture-uri sau definește un gate echivalent, conștient de limbaj; nu aplica verificarea lexicală Java/MJS la sintaxă nesuportată.
- Păstrează aceeași semnificație în documentațiile EN/RO și sursa identică între ramurile lingvistice.
- Include gate-ul în suita obișnuită de guvernanță a fiecărui modul, cu exemple negative de cod și exemple pozitive de date localizate.

Închide per consumer numai după trecerea inventarului surselor, diagnosticelor, includerii în suită și guvernanței documentației.

<a id="doc-entrypoint-focus--concise-orientation-and-exact-prose"></a>
## DOC-ENTRYPOINT-FOCUS — orientare concisă și formulări precise

**Stare:** deschis. **Responsabil:** documentația bibliotecilor sursă.

- Separă orientarea în proiect și module de contractele detaliate. Păstrează comenzile utile și traseul către responsabil, cu criterii de verificare pentru contracte.
- Închide când ghidurile de raportare și execuție folosesc termeni consecvenți pentru perimetru, aserțiuni și publicare în ambele ediții. Păstrează ancorele stabile, exemplele executabile, diagramele și verificările.

[Standard](../practices/README_Atf_DocumentationBestPractices.md) · [Ghidul Reporting](../../atf-reporting/README.md)

<a id="doc-diagram-bold-legend"></a>
<a id="doc-diagram-bold-legend--canonical-summary-markup"></a>
<a id="doc-diagram-bold-legend--marcajul-standard-al-legendei"></a>

[Contractul pentru marcajul legendelor](../practices/README_Atf_DocumentationBestPractices.md#legend-summary-markup)

<details>
<summary><strong>Rutele de lectură ale arhitecturii</strong></summary>

```yaml
testChanges:
  - id: DOC-ARCH-READER-EN
    status: ACTIVE
    base: f4f3d79fd99fb3545096d80f81c73ae3700fd882
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
  - id: DOC-ARCH-READER-RO
    status: ACTIVE
    base: 1dc1227c5ca9970424283dd1a4fbe1093b05b28e
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

<details>
<summary><strong>Library feedback navigation</strong></summary>

```yaml
testChanges:
  - id: DOC-LIBRARY-FEEDBACK-EN
    status: ACTIVE
    base: e5b95a86a92b4a15ea3cbe143d27e127eb0a794f
    expires: 2027-01-15
    reason: Exercise the canonical library feedback page after folding its four routing pages into it.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: DOC-LIBRARY-FEEDBACK-RO
    status: ACTIVE
    base: 6a1b8591b6c9f6789120fd7887899465da7e7157
    expires: 2027-01-15
    reason: Exercise the canonical library feedback page after folding its four routing pages into it.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

<details>
<summary><strong>README editorial controls</strong></summary>

```yaml
testChanges:
  - id: DOC-TEST-KIT-GUIDE-EN
    status: ACTIVE
    base: cbc079aea99625c4b06581686c04a2f92aa38ef6
    expires: 2027-01-15
    reason: Fold the test-tree README into the module Quick check while retaining both Jupiter selections and their limits.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitUnitSuite,KitComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    allowDelete: true
    paths:
      - atf-test-kit/src/test/README.md
  - id: DOC-TEST-KIT-GUIDE-RO
    status: ACTIVE
    base: 98c5b8dc39a414b454cdd8db24ccf9878f5bfab5
    expires: 2027-01-15
    reason: Fold the test-tree README into the module Quick check while retaining both Jupiter selections and their limits.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitUnitSuite,KitComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    allowDelete: true
    paths:
      - atf-test-kit/src/test/README.md
  - id: DOC-REPORTING-FIXTURE-ORIENTATION-EN
    status: ACTIVE
    base: cbc079aea99625c4b06581686c04a2f92aa38ef6
    expires: 2027-01-15
    reason: Clarify the role of fixture preparation and artifact inspection in the English Reporting Tests guide.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
```

</details>
