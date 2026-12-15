# Governance Kit — active feedback

## At a glance

The [Governance Kit guide](../governance/ATF_Governance_Library.md) owns the delivered rules. The [technical baseline](../governance/ATF_Test_Changes_Baseline.md) owns verified test-change controls.

| Open criterion | Closing proof |
|---|---|
| **GOV-008** | Accept an indented continuation starting with inline code and a following link. Reject detached prose and report real fences at the delimiter. [Parser](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) |
| **GOV-011** | Qualify the producer-level early admission route and its original native evidence. [Windows and guide cases](ATF_Documentation_Feedback.md#doc-testing-guide-native-admission) |
| **GOV-EVIDENCE-ADOPTION** | Each remaining consumer reconciles its receipt with the native verdict, relative paths, size and digest. Qualify distinct path profiles in J1 and J8. |
| **GOV-NEGATIVE-CONTROLS** | Extend the accepted, refused and repaired fixture pattern to remaining mandatory consumer profiles. Use the actual CI selector and assert the rule diagnostic. |
| **GOV-NATIVE-ENROLLMENT** | Admit the protected diff at an immutable review base distinct from the candidate in consumer CI. Record the selected test, original report and receipt; start with documented wrappers outside the live selection. |
| **GOV-BASELINE-REPLAY** | Identify historical controls and recover original receipts for controls still used at their declared base. Requalify a control if its original evidence is unavailable. |
| **GOV-TOOLS-IDENTITY** | Qualify a producer archive for the remaining toolkit variants. The same version must identify the same entrypoints and bytes. [Distribution evidence](../../release/library-distribution/README.md) |

<details>
<summary><strong>Local project documentation checks</strong></summary>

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

Delivered contracts and their qualification are indexed in the [Governance Kit guide](../governance/ATF_Governance_Library.md), the [Console guide](../../atf-console/README.md) and the [pinned package record](../../lib/README.Governance.md).

<details>
<summary><strong>Native Node test evidence</strong></summary>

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


The [shared test-change control](../governance/ATF_Test_Changes_Baseline.md#shared-test-change-gate) records the verified GOV-010 producer contract. Follow GOV-EVIDENCE-ADOPTION for remaining consumer acceptance.

<details>
<summary><strong>Native selection and early admission</strong></summary>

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
<summary><strong>Native process cleanup</strong></summary>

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
<summary><strong>Visible table reference review</strong></summary>

```yaml
testChanges:
  - id: GOV-TABLE-FIT-REFERENCES-EN
    status: ACTIVE
    base: 1c7e544650f53236efabf5be5f49ff380c75e968
    expires: 2027-01-03
    reason: Measure resolved reference labels and retain diagnostics for visible long text.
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
    reason: Measure resolved reference labels and retain diagnostics for visible long text.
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
<summary><strong>Technical control for Governance Kit legend markup</strong></summary>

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
<summary><strong>Technical control for the selected producer pair</strong></summary>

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
<summary><strong>Technical control for essential governance proofs</strong></summary>

```yaml
testChanges:
  - id: GOV-RULE-PROOFS-EN
    status: ACTIVE
    base: b95615ddf733660987c62ee0b1a3f51570d469db
    expires: 2027-01-05
    reason: Prove immutable receipt ancestry and required native wrapper selection.
    proof: 'mvn -B -ntp -pl atf-governance-kit,atf-tests -am -Dtest=TestChangeGateTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest,DocumentationLinkGovernanceTest,DocumentationDiagramGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java
```

</details>
