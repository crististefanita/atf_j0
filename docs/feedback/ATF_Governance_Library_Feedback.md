# Governance Kit — feedback activ

## Pe scurt

Producătorul deține algoritmii comuni și distribuirea lor. Consemnează fiecare abatere, remedierea minimă și testul nativ necesar pentru închidere.

[Contractul bibliotecii](../governance/ATF_Governance_Library.md) documentează regulile livrate. [Registrul verificat](../governance/ATF_Test_Changes_Baseline.md) păstrează rezultatele calificării.

- **GOV-008 · Legende Chess.** [Profilul strict g6](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) din J0 respinge un punct din ghidul web Chess care începe pe rândul următor cu `View`.
  - **Acceptanță.** Acceptă fragmentul de cod inline și linkul care urmează. Respinge textul separat printr-un rând gol și semnalează delimitatorul real al unui bloc la linia lui din sursă.

- **GOV-011 · Selecție nativă și admitere timpurie.** Califică admiterea timpurie la producător și păstrează dovezile native originale ale reviziei.

- **GOV-EVIDENCE-ADOPTION · Integrarea în ceilalți consumatori.** Probele pilot anterioare de rulare și publicare au păstrat verdictele native și au respins dovezile cu legături simbolice.
  - **Acceptanță.** Promovează fiecare pilot rămas în proiectul responsabil. Compară recipisa publicată cu verdictul nativ, căile relative, dimensiunile în octeți și amprentele.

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

## Livrat

- **GOV-CLI-OUTPUT · Console deține fluxurile procesului.** Biblioteca primește fluxurile apelantului și întoarce codul de ieșire. J0 califică ambele lansatoare cu teste de proces. [Comenzile Console](../../atf-console/README.md)

- **GOV-DOC-EXTENDED · Lizibilitate și verificarea edițiilor.** Scurtează secțiunile dense și păstrează motivele aprobate din YAML. Diagrama incrementului indică J1 drept consumator de referință. [Protocolul incrementului](../execution/ATF_Workspace_Synchronization.md#increment-protocol)

- **GOV-PYTEST · Recipise pytest originale.** Governance Kit g17 verifică sursa și cazul xunit1, amprenta suitei și mesajul nativ de respingere. [Revizia producătorului](../governance/ATF_Test_Changes_Baseline.md)

- **GOV-EVIDENCE-ADOPTION · Toolkit și ATF_TS.** [Publicația g2-t5](../../lib/README.Governance.md) a trecut 34 de verificări la producător în fiecare ediție. Arhivele sunt identice octet cu octet. Încărcătorul izolat a măsurat inventarul împachetat și a respins dovezile cu legături simbolice.
  - **Dovada consumatorului.** ATF_TS folosește arhiva fixată la calificarea Shop și la reverificare. Perechea acceptată păstrează cele cinci verdicte originale de trecere și trei fișiere măsurate per motor. [Catalogul de rapoarte al consumatorului](https://github.com/crististefanita/atf_ts/tree/main/artifacts/reports)

- **GOV-KIT-LAYER.** Inventarul exact al suitei autonome include `EvidenceTableRulesTest`, `NativeChangeReportsTest` și `TestChangeGateTest`. Cele 185 de teste ale producătorului și verificările nivelurilor din reactor au trecut cu inventarul reconciliat.

- **GOV-012 · Dovezi native Node.** Califică raportul `node:test` original, amprenta rulării, cazul exact și calea respinsă prin controlul Git comun. ATF_TS deține dovada consumatorului.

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


- **GOV-010.** Governance Kit 1.0.0-g12 combină admiterea schimbărilor Git și dovada nativă a controalelor cu dovezile de selecție publicate. [Registrul producătorului](../governance/ATF_Test_Changes_Baseline.md#controlul-comun-pentru-schimbarea-testelor) identifică refuzul și aprobarea native în fiecare ediție. Adaptoarele Java și .NET folosesc aceeași versiune și își stabilesc căile protejate și selecțiile native.
  - **Calibrare.** J0 și J1 admit modificările Git și citesc registrul în propriile module de teste. Publică mecanismul comun în Governance Kit, calibrat după registrul J1 și dovada de execuție legată de surse.
  - **Domeniul producătorului.** Rezolvă baza Git imuabilă și căile modificate. Validează unicitatea controalelor, domeniul, expirarea și tratarea explicită a ștergerii sau redenumirii. Leagă controlul verificat de sursa exactă și rezultatele native originale pentru selecția rulată. Refolosește mecanismele Git și de raportare publicate.
  - **Acceptanță.** Demonstrează respingerea și remedierea pentru o bază greșită sau lipsă, un control duplicat sau expirat, o ștergere neautorizată și o dovadă lipsă sau depășită. Califică perechea JAR/POM. Demonstrează adoptarea cu profiluri de căi distincte în J1 și J8. Fiecare consumator răspunde de căile testelor, cazurile de acceptanță și istoricul registrului.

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
