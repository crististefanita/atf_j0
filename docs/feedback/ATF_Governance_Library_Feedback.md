# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

Verificările pentru GOV-006 sunt închise în [registrul de acceptanță nativă](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance). [Harta reutilizării](../governance/Shared_Governance_Reuse_Map.md) identifică regulile comune și responsabilitățile fiecărui proiect.

- ATF_AI a furnizat cazurile pentru lansare, surse și identificarea testelor. Vezi [harta responsabilităților](../governance/Shared_Governance_Reuse_Map.md).
- Proprietarul proiectului selectează cazurile obligatorii și verifică intrarea respinsă și remedierea.

<details>
<summary>Controlul modificărilor pentru instrumentele de calitate</summary>

```yaml
testChanges:
  - id: GOV-QUALITY-TOOLS-20261203
    status: ACTIVE
    base: 98a18310e4d0337bdf07ed6f31134192ad3b3972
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
