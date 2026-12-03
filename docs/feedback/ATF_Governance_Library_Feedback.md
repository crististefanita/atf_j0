# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

Verificările pentru GOV-006 sunt închise în [registrul de acceptanță nativă](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance). [Harta reutilizării](../governance/Shared_Governance_Reuse_Map.md) identifică regulile comune și responsabilitățile fiecărui proiect.

Partea producătorului pentru M‑020 este livrată în [publicația de instrumente g2-t3](../../lib/README.Governance.md#publication-evidence). [Contractul cititorului](../../atf-governance-kit/toolkit/README.md#profiles-and-native-checks) acoperă rezultatele TAP reale, reconcilierea contoarelor Surefire și invocările repetate TestNG. Fiecare consumator își califică adoptarea versiunii fixate.

- ATF_AI a furnizat cazurile pentru lansare, surse și identificarea testelor. Vezi [harta responsabilităților](../governance/Shared_Governance_Reuse_Map.md).
- Proprietarul proiectului selectează cazurile obligatorii și verifică intrarea respinsă și remedierea.

ATF_AI și Whist au furnizat configurațiile Checkstyle și PMD. [Profilul comun](../../atf-governance-kit/toolkit/README.md) le generează din aceleași reguli, cu pachetul de cuplare ales de proiect. Execuția analizoarelor se verifică prin rapoartele native ale fiecărui proiect.

<details>
<summary>Controlul modificărilor pentru instrumentele de calitate</summary>

```yaml
testChanges:
  - id: GOV-QUALITY-TOOLS-20261203
    status: ACTIVE
    base: f93a1e41a26f7580c19d572c44a67bb2924c60d2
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
