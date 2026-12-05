# Governance Kit — feedback activ

## Pe scurt

Producătorul deține algoritmii comuni și distribuirea lor. Consemnează fiecare abatere, remedierea minimă și testul nativ necesar pentru închidere.

[Contractul bibliotecii](../governance/ATF_Governance_Library.md) documentează regulile livrate. [Registrul verificat](../governance/ATF_Test_Changes_Baseline.md) păstrează rezultatele calificării.

- **GOV-008 · Legende Chess.** [Profilul strict g6](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) din J0 respinge un punct din ghidul web Chess care începe pe rândul următor cu `View`.
  - **Acceptanță.** Acceptă fragmentul de cod inline și linkul care urmează. Respinge textul separat printr-un rând gol și semnalează delimitatorul real al unui bloc la linia lui din sursă.

- **GOV-CLI-OUTPUT · Responsabilitatea fluxului de ieșire.** [SelectionEvidenceCli](../../atf-governance-kit/src/main/java/atf/governance/reports/SelectionEvidenceCli.java) scrie rezumatul prin `System.out`.
  - **Acceptanță.** Direcționează rezumatul prin modulul Console. Păstrează dovada de execuție și codul de ieșire. Treci controlul nativ al fluxului și verifică JAR-ul împachetat.

- **GOV-KIT-LAYER · Calificarea producătorului.** [EvidenceTableRulesTest](../../atf-governance-kit/src/test/java/atf/governance/documentation/tables/EvidenceTableRulesTest.java) lipsește din inventarul explicit al testelor autonome.
  - **Acceptanță.** Califică testul ca probă autonomă a producătorului. Verifică inventarul exact și regula stratului unic în suita completă J0.

- **GOV-011 · Selecție nativă și admitere timpurie.** Califică admiterea timpurie la producător și păstrează dovezile native originale ale reviziei.

## Livrat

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
  - **Calibrare.** J0 și J1 admit modificările Git și citesc registrul în propriile module de teste. Publică mecanismul comun în Governance Kit, calibrat după [registrul J1](https://github.com/crististefanita/atf_j1/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md) și dovada de execuție legată de surse.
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
