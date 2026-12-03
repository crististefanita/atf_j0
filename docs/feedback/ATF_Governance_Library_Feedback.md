# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

## GOV-006 — analiza surselor în loturi

Reperul inițial crea câte un context javac per fișier. [Receiptul r2 complet](../governance/evidence/GOV-006/benchmark.json) păstrează inventarele native întregi și surse stabile. Profilul neutru produce digest-uri identice ale faptelor/constatărilor, cu task-uri N→1; acceptanța nativă locală rămâne în așteptare.

| Proiect | Fișiere | Per fișier → lot (s) |
|---|---:|---:|
| J0 | 1949 | 75.316 → 17.358 |
| J1 | 626 | 25.949 → 7.056 |
| J4 | 1065 | 40.521 → 17.049 |
| J8 | 123 | 6.360 → 6.432 |
| AI | 643 | 20.378 → 6.233 |

- În J8, analiza în lot a durat 6,432 secunde, iar cea per fișier a durat 6,360 secunde.
- În loturile mari, suma vârfurilor de memorie aproape s-a dublat. `heapPoolPeakSumBytes` însumează vârfuri care pot apărea în momente diferite.
- Timpii descriu rulările măsurate. [Ghidul dovezilor](../governance/evidence/GOV-006/README.md) păstrează amprenta arhivei brute.

| Prioritate / 100 | Maturitate / 100 | Criteriu de închidere |
|---:|---:|---|
| 74 | 84 | Reutilizarea API-ului comun de parsare în loturi, cu aceleași fișiere admise, poziții și verdicte |

- Comparați separat timpul și memoria, pe același inventar și aceeași selecție nativă.
- Păstrați refuzul inventarului gol, raportarea fișierului invalid și fixture-urile negative/reparate.
- Nu reduceți inventarul obligatoriu pentru a obține un timp mai mic; nu este necesară extinderea scenariilor aplicației.

## Întărirea mecanismelor comune

Candidatul înlocuiește motoarele locale reutilizabile cu mecanisme comune profilate. Controalele native invalide/reparate, responsabilitatea producătorului și acceptanța sursă/binar rămân obligatorii. Acceptanța este în așteptare; nu se afirmă o nouă reușită a consumatorilor.

<details>
<summary>Control — surse, fixture-uri native și publicare</summary>

```yaml
testChanges:
  - id: GOV-SHARED-HARDENING-20261202
    status: ACTIVE
    base: d19c083efada14a46a226d2c4aeed3066a976074
    expires: 2026-12-16
    reason: Partajează admiterea surselor în lot, mecanismele lexicale, faptele Maven și validarea publicării, păstrând autoritatea nativă a producătorului și consumatorilor.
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
