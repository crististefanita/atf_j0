# Documentation feedback — source-owned contracts

## At a glance

J0 owns documentation for its source libraries and Reporting regressions. Shared consumer criteria remain with J1; transferring a finding does not prove implementation.

<a id="doc-reporting-prose--remaining-detailed-section-review"></a>
<a id="doc-reporting-prose--revizia-rămasă-a-secțiunilor-detaliate"></a>
<a id="joint-documentation---owner-j1"></a>
<a id="documentație-comună--owner-j1"></a>
<a id="doc-context-deployment-111--prioritate-81"></a>
## Ownership and retained contracts

| Boundary | Owner and authority |
|---|---|
| source-library prose and examples | module README, code and native tests in J0 |
| house style and edition parity | [Documentation standard](../practices/README_Atf_DocumentationBestPractices.md#maintained-language-editions), with a CI verdict for the published pair |
| consumer scenarios and shared nonlibrary criteria | J1; independent acceptance remains with each consumer |

<a id="doc-testing-guide-native-admission"></a>
## DOC-TESTING-GUIDE — native admission and publication

**Open · Governance Kit.** The current producer uses native acceptance and refusal for protected changes. The remaining proof is the Windows checkout boundary and guide selection in both editions.

- Exercise empty staged diff, NUL-delimited paths, binary diff and bounded staging in a private Git index. Verify that exit status and protected paths survive each case.
- Close with original acceptance and refusal results for the same scope and a valid pair of documentation editions.

[Testing guide](../execution/ATF_TestingStrategy.md) · [Test-change baseline](../governance/ATF_Test_Changes_Baseline.md)

<details>
<summary><strong>Protected documentation target changes</strong></summary>

```yaml
testChanges:
  - id: DOC-TESTING-STRATEGY-EN
    status: ACTIVE
    base: be8223a8812012b5c1bbae8b281e3272af3c1447
    expires: 2027-01-15
    reason: Retarget the documentation checks to the strategy that owns the moved contracts. Keep the reader-map mutation and the deployment fallback.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=be8223a8812012b5c1bbae8b281e3272af3c1447 test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
  - id: DOC-TESTING-STRATEGY-RO
    status: ACTIVE
    base: f7f136ba256de3fa335af74375e81d960dd4382b
    expires: 2027-01-15
    reason: Retarget the documentation checks to the strategy that owns the moved contracts. Keep the reader-map mutation and the deployment fallback.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=WholeAtfGovernanceSuiteTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.governance.testChanges.baseRef=f7f136ba256de3fa335af74375e81d960dd4382b test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/distribution/GovernanceDeployment.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

## DOC-MODULE-README — document every maintained module

**Open · Governance Kit.** Reachability of a source directory can pass even when its module has no README. Resolve maintained modules from the project’s build declarations and explicit shared-source owners.

Close with a module added after the initial inventory and independent refusals for a missing README, an empty README and a source redirect. Qualify Chess as an adopter and a second module layout as a portability check.

<a id="doc-guide-prose--remaining-maintenance-terminology"></a>
<a id="doc-guide-prose--terminologia-rămasă-a-mentenanței"></a>

[Scoped Test Kit acceptance](../../atf-test-kit/README.md#scoped-launch-of-acceptance) and the [workspace protocol](../execution/ATF_Workspace_Synchronization.md#delivered-changes) describe launcher ownership, package adoption and local acceptance.

<a id="source-language-english-2026-11-24"></a>
<a id="source-language-en-2026-11-24--english-source-and-comments"></a>
<a id="source-language-en-2026-11-24--sursă-și-comentarii-în-engleză"></a>
## Source-language contract

The [source-language rule](../practices/README_Atf_CodeBestPractices.md#source-language-rule) defines the maintained contract and scanner ownership.

<a id="source-language-adoption-2026-11-24"></a>
<a id="source-language-adoption"></a>

## Source-language adoption in ATF consumers

**Status: Open.** J0/J1 establish the shared Java/MJS rule. Other ATF owners need a verified local gate before the rule can be called universal.

- Inventory maintained languages and source roots for each applicable module; exclude generated output explicitly.
- Adopt the Test Kit scanner where syntax is supported. For other languages, extend it with fixtures or define an equivalent parser-aware owner gate; do not apply a Java/MJS lexical check to unsupported syntax.
- Preserve the same EN/RO documentation meaning and byte-identical source between language branches.
- Add the gate to each module's normal governance suite with negative source examples and positive localized-data examples.

Close per consumer only after its source inventory, diagnostics, suite enrollment, and documentation governance pass.

<a id="doc-entrypoint-focus--concise-orientation-and-exact-prose"></a>
## DOC-ENTRYPOINT-FOCUS — concise orientation and exact prose

**Status: Open. Owner:** source-library documentation.

- Separate project/module orientation from detailed contracts; retain useful commands and a clear owner route without reducing contracts to unverifiable summaries.
- Close when the Reporting and execution guides use consistent terms for scope, assertions and publication in both editions. Keep stable anchors, working examples, diagrams and documentation checks.

[Standard](../practices/README_Atf_DocumentationBestPractices.md) · [Reporting guide](../../atf-reporting/README.md)

<a id="doc-diagram-bold-legend"></a>
<a id="doc-diagram-bold-legend--canonical-summary-markup"></a>
<a id="doc-diagram-bold-legend--marcajul-standard-al-legendei"></a>

[Legend markup contract](../practices/README_Atf_DocumentationBestPractices.md#legend-summary-markup)

<details>
<summary><strong>Architecture reader routes</strong></summary>

```yaml
testChanges:
  - id: DOC-ARCH-READER-EN
    status: ACTIVE
    base: f4f3d79fd99fb3545096d80f81c73ae3700fd882
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
  - id: DOC-ARCH-READER-RO
    status: ACTIVE
    base: 1dc1227c5ca9970424283dd1a4fbe1093b05b28e
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

<details>
<summary><strong>Library feedback navigation</strong></summary>

```yaml
testChanges:
  - id: DOC-LIBRARY-FEEDBACK-EN
    status: ACTIVE
    base: e5b95a86a92b4a15ea3cbe143d27e127eb0a794f
    expires: 2027-01-15
    reason: Exercise the canonical library feedback page after folding its four routing pages into it.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
  - id: DOC-LIBRARY-FEEDBACK-RO
    status: ACTIVE
    base: 6a1b8591b6c9f6789120fd7887899465da7e7157
    expires: 2027-01-15
    reason: Exercise the canonical library feedback page after folding its four routing pages into it.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>

<details>
<summary><strong>README editorial controls</strong></summary>

```yaml
testChanges:
  - id: DOC-TEST-KIT-GUIDE-EN
    status: ACTIVE
    base: cbc079aea99625c4b06581686c04a2f92aa38ef6
    expires: 2027-01-15
    reason: Fold the test-tree README into the module Quick check while retaining both Jupiter selections and their limits.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitUnitSuite,KitComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    allowDelete: true
    paths:
      - atf-test-kit/src/test/README.md
  - id: DOC-TEST-KIT-GUIDE-RO
    status: ACTIVE
    base: 98c5b8dc39a414b454cdd8db24ccf9878f5bfab5
    expires: 2027-01-15
    reason: Fold the test-tree README into the module Quick check while retaining both Jupiter selections and their limits.
    proof: 'mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitUnitSuite,KitComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test'
    allowDelete: true
    paths:
      - atf-test-kit/src/test/README.md
  - id: DOC-REPORTING-FIXTURE-ORIENTATION-EN
    status: ACTIVE
    base: cbc079aea99625c4b06581686c04a2f92aa38ef6
    expires: 2027-01-15
    reason: Clarify the role of fixture preparation and artifact inspection in the English Reporting Tests guide.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md
```

</details>
