# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

- **GOV-006.** [Registrul de acceptanță](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance) consemnează închiderea. [Harta reutilizării](../governance/Shared_Governance_Reuse_Map.md) identifică responsabilii.
- **M‑020.** [Versiunea g2-t3](../../lib/README.Governance.md#publication-evidence) a livrat [cititorii nativi](../../atf-governance-kit/toolkit/README.md#profiles-and-native-checks) pentru rezultatele TAP, contoarele Surefire și invocările TestNG repetate. Fiecare consumator verifică versiunea adoptată.
- **Instrumentele de calitate.** ATF_AI a furnizat cazurile pentru lansare, surse și identificarea testelor. ATF_AI și Whist folosesc [profilul PMD și Checkstyle](../../atf-governance-kit/toolkit/README.md) cu pachetul de cuplare ales de fiecare proiect.
- **Acceptanța consumatorului.** Proiectul verifică intrarea respinsă, remedierea și rapoartele originale ale analizorului.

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
