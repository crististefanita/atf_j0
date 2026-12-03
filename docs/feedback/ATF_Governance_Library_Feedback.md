# Governance Kit — active feedback

## At a glance

Portable algorithms and their distribution are maintained by the producer. The [library contract](../ATF_Governance_Library.md) retains delivered rules; the [verified baseline](../ATF_Test_Changes_Baseline.md) closes adoption control without duplicating resolved criteria.

- **GOV-006.** The [acceptance register](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance) records closure. The [reuse map](../governance/Shared_Governance_Reuse_Map.md) identifies the owners.
- **M‑020.** The [g2-t3 release](../../lib/README.Governance.md#publication-evidence) delivered [native readers](../../atf-governance-kit/toolkit/README.md#profiles-and-native-checks) for TAP outcomes, Surefire counters and repeated TestNG invocations. Each consumer qualifies its pinned version.
- **Quality tools.** ATF_AI contributed launcher, source and test identity cases. ATF_AI and Whist use the [PMD and Checkstyle profile](../../atf-governance-kit/toolkit/README.md) with their own coupling packages.
- **Consumer acceptance.** The project verifies rejected inputs, repairs and original analyzer reports.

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
