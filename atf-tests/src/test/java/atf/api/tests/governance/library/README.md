# Shared governance — local policy

## At a glance

The library owns common algorithms; the local module owns the required inventory,
documentation profile and JUnit selection. Every wrapper retains native proofs
and project-specific rules.

```mermaid
flowchart LR
    Library["Shared algorithms"] -->|provides| Wrapper["Local wrapper"]
    Policy["Local policy"] -->|configures| Wrapper
    Wrapper -->|produces| Finding["Useful finding"]
```

<details>
<summary>Legend — one rule, explicit responsibilities</summary>

- The library implements portable parsing and rules.
- Local policy declares required files, language and reviewed exceptions.
- The wrapper retains JUnit selection and diagnostics with file, line, rule and fix.

</details>

## Ownership boundary

| Contract | Owner | Native evidence |
|---|---|---|
| style, density, structure, diagrams and links | `atf-governance-kit` | documentation wrappers and retained fixtures |
| included files, language and README orientation | consumer | `DocumentationGovernanceSupport`, language policy |
| declared modules and source/binary publication | consumer | `GovernanceDeployment`, adoption test |
| application, library and UI claims | local owner | existing factual and architecture tests |
| valid root and populated mandatory sources | consumer | `ProjectSourceScopeGovernanceTest` |

## Extensions and refusals

- A reusable rule enters the library with an invalid and repaired fixture.
- A local rule stays with its owner: document its reason, inventory, diagnostic and suite selection.
- An explicit profile may configure language or legend style; it must not conceal a missing document or disabled gate.
- The source producer retains workspace-index navigation; consumers retain their own narrative, module inventory and consumed-library claims.
- Source checks require a recognized project root and authored Java. The language check also reads module scripts.
- The Reporting import check requires test sources when the reactor owns the harness. A binary consumer may omit it through the declared deployment.

The current source-producer profile is `ADJACENT`: it preserves reviewed legend bodies while
requiring an immediate collapsed legend. The consumer uses `COMPOSITE`, with flat bullets
and bounded prose; other callers use `BULLET_ONLY`. Tightening an approved profile requires
its own invalid/repaired proofs, rather than an accidental migration change.

## Diagnostic and repair

| Symptom | Meaning | Action |
|---|---|---|
| `DOC-STYLE-*`, `DOC-PROSE-*` | document violates a common rule | repair the content; retain its negative fixture |
| `DOC-DIAG-*`, `DOC-LEGEND-*` | diagram or legend violates the declared profile | simplify relations and explain the legend beside the diagram |
| `GOV-ROOT`, `SOURCE-INVENTORY-EMPTY` | gate lacks a valid project and sources to inspect | repair root and inputs without implicit exclusions |
| `GOV-CODESOURCE`, `GOV-PUBLICATION` | loaded code differs from the selected publication | restore its JAR/POM pair and provenance |

The adoption test executes an invalid and repaired input through the imported
engine, verifies physical class origin and refuses parallel implementations in
the common namespace. These proofs complement native regressions; rendering
and application outcomes retain their own acceptance tests.

## Guides

- [Common-library contract](../../../../../../../../../docs/governance/ATF_Governance_Library.md)
- [Selected publication](../../../../../../../../../lib/README.Governance.md)
- [Governance module](../../../../../../../../README.md)
