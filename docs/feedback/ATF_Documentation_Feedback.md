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
| house style and edition parity | [documentation standard](../practices/README_Atf_DocumentationBestPractices.md#technical-prose-review), documentation governance and the commit-pinned edition comparator |
| consumer scenarios and shared nonlibrary criteria | J1; independent acceptance remains with each consumer |

<a id="doc-testing-guide-native-admission"></a>
## DOC-TESTING-GUIDE — native admission and publication

**Status: Open. Owner:** ATF Governance Kit.

- Qualify guide discovery and the test matrix in both editions. Keep the original admission and refusal reports for the same scope. Withhold only the active control in the refusal run and require `TEST-CHANGE-REQUIRED` for the protected paths.
- Exercise the real Windows checkout. Cover empty output from `git diff --cached`, NUL-delimited paths, the binary diff and the bounded `git add -A` in the private index. Keep the original scope and exit checks.
- Verify both receipts against the exact source, close the controls as `VERIFIED` and check EN/RO parity before publishing the rule. [Testing guide](../execution/ATF_TestingGuide.md) · [Test-change baseline](../governance/ATF_Test_Changes_Baseline.md)

## DOC-MODULE-README — document every maintained module

**Status: Open. Owner:** ATF Governance Kit documentation checks.

- Chess exposed the gap: the architecture and link checks accepted a reachable source directory while its owning `chess-core/README.md` was missing.
- Resolve the module inventory from the project's build declarations and accept explicit owner paths for shared source areas. Require a module-local `README.md` with ownership, entry points and verification guidance. Report the exact missing or incomplete path and exclude generated output.
- Cover a module added after the initial inventory, a missing or empty README, and a source link or redirect standing in for module documentation. Keep branch-specific headings configurable and verify the check in the default governance suite.
- Use the Chess consumer check as the first adoption case and exercise the shared check on a fixture with a different module layout.

## DOC-GUIDE-PROSE — remaining maintenance terminology

**Status: Open.** Review launcher/scope terminology in [active Test Kit feedback](ATF_Common_Test_Support_Feedback.md) and consumer/synchronization wording in the [workspace protocol](../execution/ATF_Workspace_Synchronization.md) against Romanian peers and live owners.

- Preserve unresolved criteria, executable commands and original test-change bases; remove closed-result narration rather than translating it.
- Close after the selected passages read naturally, preserve the same contract in both editions and pass documentation governance.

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

## DOC-DIAGRAM-BOLD-LEGEND — canonical summary markup

The Governance Kit diagram rule reads a plain legend title. Whist uses a compatibility adapter while it consumes the pinned kit.

- Accept one `<strong>` wrapper around a valid `Legend` or `Legendă` title.
- Keep rejecting missing titles, unmatched tags, misplaced legends and bodies without list items.
- Add positive and negative fixtures at the library boundary. Remove the Whist adapter after it consumes the verified library.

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
<summary><strong>Documentation target parity</strong></summary>

```yaml
testChanges:
  - id: DOC-EDITION-TARGET-ORDER-RO
    status: ACTIVE
    base: e4671ab52b4bc8e02cc8de7d31aff179d441178f
    expires: 2027-01-03
    reason: Match the shared documentation target registration order across the English and Romanian editions.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>
