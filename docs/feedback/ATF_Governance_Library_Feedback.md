# Governance Kit — active feedback

## At a glance

Portable algorithms and their distribution are maintained by the producer. The [library contract](../ATF_Governance_Library.md) retains delivered rules; the [verified baseline](../ATF_Test_Changes_Baseline.md) closes adoption control without duplicating resolved criteria.

GOV-006 is closed in the [native acceptance register](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance). The [reuse map](../governance/Shared_Governance_Reuse_Map.md) identifies shared rules and each project’s responsibilities.

M‑020’s producer scope is delivered in the [g2-t3 tools release](../../lib/README.Governance.md#publication-evidence). The [reader contract](../../atf-governance-kit/toolkit/README.md#profiles-and-native-checks) covers actual TAP outcomes, Surefire counter reconciliation and repeated TestNG invocations. Each consumer qualifies its own pinned adoption.

- ATF_AI contributed launcher, source and test identity cases. See the [ownership map](../governance/Shared_Governance_Reuse_Map.md).
- Each project selects its required cases and verifies the rejected input and its repair.

ATF_AI and Whist contributed the Checkstyle and PMD configurations. The [shared profile](../../atf-governance-kit/toolkit/README.md) generates them from the same rules and the project-selected coupling package. Each project verifies analyzer execution against its own native reports.

<details>
<summary>Change control for the shared quality tools</summary>

```yaml
testChanges:
  - id: GOV-QUALITY-TOOLS-20261203
    status: ACTIVE
    base: db44704c0adeaf20f6306db4664486b89b24c84f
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
