# Governance Kit — active feedback

## At a glance

The producer owns the shared algorithms and their distribution. Record each failure, the smallest repair and the native test that will close it.

The [library contract](../governance/ATF_Governance_Library.md) documents delivered rules. The [verified baseline](../governance/ATF_Test_Changes_Baseline.md) records qualification.

- **GOV-008 · Wrapped legend bullets.** The [strict legend parser](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) treats an indented continuation starting with an inline code span as invalid prose.
  - **Acceptance.** Accept the code span and following link in the same bullet. Keep rejecting detached text and report a real code fence on its source line.

- **GOV-011 · Native selection and early admission.** Qualify early admission in the producer and retain the original native review evidence.

- **GOV-EVIDENCE-ADOPTION · Remaining consumer rollout.** Earlier runner and release pilots retained native verdicts and refused linked evidence.
  - **Acceptance.** Promote each remaining pilot in its owning project. Compare its published receipt with the native verdict, relative paths, byte counts and digests.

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


- **GOV-010.** Governance Kit 1.0.0-g12 combines Git admission and native test-change proof with published selection evidence. The [producer register](../governance/ATF_Test_Changes_Baseline.md#shared-test-change-gate) identifies the native refusal and approval in each edition. Java and .NET wrappers use the same release and own their protected paths and native selections.
  - **Calibration.** J0 and J1 run Git change admission and register parsing inside their test modules. Publish a common gate in the Governance Kit using the J1 register and its source-bound execution proof as the calibration.
  - **Producer scope.** Resolve the immutable Git base and changed paths. Validate unique controls, scope, expiry and explicit delete or rename handling. Bind a verified control to the exact source and the selected original native report results. Reuse the published Git and report primitives.
  - **Acceptance.** Prove rejection and repair for a wrong or missing base, duplicate or expired control, unauthorized deletion and missing or stale proof. Qualify the JAR/POM. Demonstrate adoption with distinct J1 and J8 path profiles. Each consumer owns its test paths, acceptance cases and register history.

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
