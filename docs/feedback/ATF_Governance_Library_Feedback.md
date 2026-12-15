# Governance Kit — feedback activ

## Pe scurt

[Ghidul Governance Kit](../governance/ATF_Governance_Library.md) deține regulile livrate. [Baseline-ul tehnic](../governance/ATF_Test_Changes_Baseline.md) deține controalele verificate pentru schimbările de teste.

| Criteriu deschis | Probă de închidere |
|---|---|
| **GOV-008** | Acceptă o continuare indentată care începe cu cod inline, urmat de un link. Respinge proza desprinsă de listă și indică delimitatorul blocului de cod. [Parser](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) |
| **GOV-011** | Califică admiterea timpurie la producător și dovezile native originale. [Cazurile Windows și ghidul](ATF_Documentation_Feedback.md#doc-testing-guide-native-admission) |
| **GOV-EVIDENCE-ADOPTION** | Fiecare consumator rămas reconciliază recipisa cu verdictul nativ, căile relative, dimensiunile și amprentele. Califică profilurile distincte de căi în J1 și J8. |
| **GOV-NEGATIVE-CONTROLS** | Extinde probele de acceptare, refuz și reparare la profilurile obligatorii rămase. Folosește selecția din CI și verifică diagnosticul regulii. |
| **GOV-NATIVE-ENROLLMENT** | Admite diferența protejată față de o bază Git imuabilă distinctă de candidat, în CI-ul consumatorului. Înregistrează testul selectat, raportul original și recipisa; începe cu verificările documentate care lipsesc din selecția live. |
| **GOV-BASELINE-REPLAY** | Identifică controalele istorice și recuperează recipisele originale pentru cele încă folosite la baza declarată. Recalifică un control dacă dovada sa originală lipsește. |
| **GOV-TOOLS-IDENTITY** | Califică o arhivă de producător pentru variantele rămase. Aceeași versiune trebuie să identifice aceleași puncte de intrare și aceiași octeți. [Dovezi de distribuție](../../release/library-distribution/README.md) |

<details>
<summary><strong>Verificările documentației locale</strong></summary>

```yaml
testChanges:
  - id: GOV-LIVE-SYNC-EN
    status: ACTIVE
    base: 4e4af40d4ae974b391d62265600174622f290ad4
    expires: 2027-01-03
    reason: Reconcile independent project references and admit the exact standalone producer test inventory.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentationReadmeStructureGovernanceTest,AtfTestLayerArchitectureTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
  - id: GOV-LIVE-SYNC-RO
    status: ACTIVE
    base: fd8e607eadea21b9e6ad4c145860e201ec917461
    expires: 2027-01-03
    reason: Reconcile independent project references and admit the exact standalone producer test inventory.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentationReadmeStructureGovernanceTest,AtfTestLayerArchitectureTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
```

</details>

<a id="delivered"></a>
<a id="livrat"></a>

Contractele livrate și calificarea lor sunt indexate în [ghidul Governance Kit](../governance/ATF_Governance_Library.md), [ghidul Console](../../atf-console/README.md) și [fișa pachetului publicat](../../lib/README.Governance.md).

<details>
<summary><strong>Dovezile native ale testelor Node</strong></summary>

```yaml
testChanges:
  - id: GOV-012-EN
    status: ACTIVE
    base: ee39a9462f4ead9f73453903431af1b7074a590d
    expires: 2027-01-03
    reason: Admit native Node results with the shared source binding and preserve the existing runner contracts.
    proof: 'mvn -B -ntp -pl atf-governance-kit -Dtest=NodeChangeReportTest test'
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/reports/node/NativeNodeTestDocument.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangePreflight.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeReceipts.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/main/resources/atf/governance/changes/node-proof-reporter.mjs
      - atf-governance-kit/src/test/java/atf/governance/changes/NodeChangeReportTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - pom.xml
  - id: GOV-012-RO
    status: ACTIVE
    base: 73bd450115f1dd7dfb671a462d1e48fc05dcae4c
    expires: 2027-01-03
    reason: Admit native Node results with the shared source binding and preserve the existing runner contracts.
    proof: 'mvn -B -ntp -pl atf-governance-kit -Dtest=NodeChangeReportTest test'
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/NativeChangeReports.java
      - atf-governance-kit/src/main/java/atf/governance/reports/node/NativeNodeTestDocument.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangePreflight.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeReceipts.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeRegister.java
      - atf-governance-kit/src/main/resources/atf/governance/changes/node-proof-reporter.mjs
      - atf-governance-kit/src/test/java/atf/governance/changes/NodeChangeReportTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfTestLayerArchitectureTest.java
      - pom.xml
```

</details>


[Controlul comun pentru schimbarea testelor](../governance/ATF_Test_Changes_Baseline.md#controlul-comun-pentru-schimbarea-testelor) consemnează contractul verificat la producător pentru GOV-010. Acceptanța rămasă la consumatori este urmărită în GOV-EVIDENCE-ADOPTION.

<details>
<summary><strong>Selecție nativă și admitere timpurie</strong></summary>

```yaml
testChanges:
  - id: GOV-011-EN
    status: ACTIVE
    base: e46ee6a3282bcc215315cf334f2367807fa8e585
    expires: 2027-01-03
    reason: Verify exact protected changes and native selectors before the framework starts building.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest test'
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangePreflight.java
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
  - id: GOV-011-RO
    status: ACTIVE
    base: c8a3e78c215a81f4b4635e17633c7faa3921288f
    expires: 2027-01-03
    reason: Verify exact protected changes and native selectors before the framework starts building.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=atf.api.tests.governance.changes.TestChangeGovernanceTest test'
    paths:
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangeCli.java
      - atf-governance-kit/src/main/java/atf/governance/changes/TestChangePreflight.java
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
```

</details>

<details>
<summary><strong>Oprirea proceselor native</strong></summary>

```yaml
testChanges:
  - id: GOV-NATIVE-PROBE-EN
    status: ACTIVE
    base: 2d6efcf851c025eff4470e94d047eaccc2e0818b
    expires: 2027-01-03
    reason: Use one bounded cleanup for a native timeout and a Git launcher that already exited.
    proof: 'mvn -B -ntp -pl atf-governance-kit -Dtest=EvidenceChecksTest test'
    paths:
      - atf-governance-kit/src/main/java/atf/governance/evidence/GitPinnedFiles.java
      - atf-governance-kit/src/main/java/atf/governance/evidence/OwnedProcesses.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java
      - pom.xml
  - id: GOV-NATIVE-PROBE-RO
    status: ACTIVE
    base: 64e3f7ecdd28952d14f26f9e4b9dde7bb6be00c7
    expires: 2027-01-03
    reason: Use one bounded cleanup for a native timeout and a Git launcher that already exited.
    proof: 'mvn -B -ntp -pl atf-governance-kit -Dtest=EvidenceChecksTest test'
    paths:
      - atf-governance-kit/src/main/java/atf/governance/evidence/GitPinnedFiles.java
      - atf-governance-kit/src/main/java/atf/governance/evidence/OwnedProcesses.java
      - atf-governance-kit/src/test/java/atf/governance/evidence/EvidenceChecksTest.java
      - pom.xml
```

</details>

<details>
<summary><strong>Controlul referințelor vizibile din tabele</strong></summary>

```yaml
testChanges:
  - id: GOV-TABLE-FIT-REFERENCES-EN
    status: ACTIVE
    base: 1c7e544650f53236efabf5be5f49ff380c75e968
    expires: 2027-01-03
    reason: Măsoară etichetele referințelor rezolvate și păstrează diagnosticul pentru textul vizibil prea lung.
    proof: 'mvn -B -ntp -pl atf-console -am -Dtest=MarkdownTableFitTest,GovernanceProcessTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-console/pom.xml
      - atf-governance-kit/pom.xml
      - pom.xml
      - atf-governance-kit/src/main/java/atf/governance/documentation/links/MarkdownLinkSyntax.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownReferences.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownSource.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownTableFit.java
      - atf-governance-kit/src/test/java/atf/governance/markdown/MarkdownTableFitTest.java
  - id: GOV-TABLE-FIT-REFERENCES-RO
    status: ACTIVE
    base: bc7fd084466cf8b1082479284501a236a9df8b4a
    expires: 2027-01-03
    reason: Măsoară etichetele referințelor rezolvate și păstrează diagnosticul pentru textul vizibil prea lung.
    proof: 'mvn -B -ntp -pl atf-console -am -Dtest=MarkdownTableFitTest,GovernanceProcessTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-console/pom.xml
      - atf-governance-kit/pom.xml
      - pom.xml
      - atf-governance-kit/src/main/java/atf/governance/documentation/links/MarkdownLinkSyntax.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownReferences.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownSource.java
      - atf-governance-kit/src/main/java/atf/governance/markdown/MarkdownTableFit.java
      - atf-governance-kit/src/test/java/atf/governance/markdown/MarkdownTableFitTest.java
```

</details>

<details>
<summary><strong>Control tehnic pentru marcajul legendelor Governance Kit</strong></summary>

```yaml
testChanges:
  - id: GOV-BOLD-LEGEND-EN
    status: ACTIVE
    base: d8ee59f448b4d8f95e277d66f233235e9836b63d
    expires: 2027-01-04
    reason: Verify native legend acceptance, negative controls and admission of the selected Maven pair.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=DiagramProfilesTest,TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
      - atf-console/pom.xml
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/documentation/diagram/DocumentationLegendRules.java
      - atf-governance-kit/src/main/java/atf/governance/documentation/diagram/WordLegendRules.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/diagram/DiagramProfilesTest.java
  - id: GOV-BOLD-LEGEND-RO
    status: ACTIVE
    base: f94d5e762cec941d913a69c0b9e6cc5ac71cf39e
    expires: 2027-01-04
    reason: Verify native legend acceptance, negative controls and admission of the selected Maven pair.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=DiagramProfilesTest,TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
      - atf-console/pom.xml
      - atf-governance-kit/pom.xml
      - atf-governance-kit/src/main/java/atf/governance/documentation/diagram/DocumentationLegendRules.java
      - atf-governance-kit/src/main/java/atf/governance/documentation/diagram/WordLegendRules.java
      - atf-governance-kit/src/test/java/atf/governance/documentation/diagram/DiagramProfilesTest.java
```

</details>

<details>
<summary><strong>Control tehnic pentru perechea selectată la producător</strong></summary>

```yaml
testChanges:
  - id: GOV-PRODUCER-PAIR-EN
    status: ACTIVE
    base: 2528fb1c411a46283784302be80900ec82c29244
    expires: 2027-01-04
    reason: Prevent producer source mode from skipping verification of its selected binary distribution.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
  - id: GOV-PRODUCER-PAIR-RO
    status: ACTIVE
    base: 64ab1411bf412653ae3c635202a7629e109b3a02
    expires: 2027-01-04
    reason: Prevent producer source mode from skipping verification of its selected binary distribution.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>

<details>
<summary><strong>Control tehnic pentru probele esențiale de guvernanță</strong></summary>

```yaml
testChanges:
  - id: GOV-RULE-PROOFS-RO
    status: ACTIVE
    base: 7cc94272ca74401bf4fae43cc0fbb769a7212d55
    expires: 2027-01-05
    reason: Prove immutable receipt ancestry and required native wrapper selection.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=TestChangeGateTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDiagramGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>
