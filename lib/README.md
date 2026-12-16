<a id="atf-libraries---j0-source-and-maintenance"></a>
<a id="biblioteci-atf--sursă-și-mentenanță-j0"></a>
# ATF libraries - J0 source and maintenance

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

J0 maintains Core, Reporting, Console, Mock, Test Kit, Debug UI and Governance Kit: implementation, APIs, tests, packaging and feedback. Consumers use verified Maven pairs or the optional Governance Tools package.

<a id="library-layout"></a>
## Read the library directory

| What you see | How to read it |
|---|---|
| JAR and POM with the same name stem | One Maven package. Its manifest identifies the version selected by the build. |
| A `-sources.jar` or `-javadoc.jar` | A companion to the runtime pair. |
| `lib/atf-governance-kit/` | Governance Kit JAR/POM and the optional Node toolkit. The manifest selects each package by path. |
| [Active provenance](library-provenance.json) | Selects the pairs and toolkit kept in this directory. |
| [Package history](../release/library-distribution/README.md) | Identifies earlier releases. |

The [library layout check](../.github/workflows/library-layout.yml) verifies selected files, Maven coordinates and the POM embedded in each JAR. Its run summary groups files by role, and its JSON verdict records the hashes.

<a id="usage-guidelines"></a>
<a id="ghiduri-de-utilizare"></a>
## Usage guidelines

| Library | Capability | Use |
|---|---|---|
| [Core](README.Core.md) | HTTP, configuration, JSON, redaction and lifecycle | Common mechanisms and neutral adapters. |
| [Governance Kit](README.Governance.md) | Documentation and source algorithms | Local profiles and wrappers. |
| [Reporting](README.Reporting.md) | Extent/fallback, assertions and UI/API evidence | Auditable reports from consumer observations. |
| [Console](README.Console.md) | Configurable events and diagnostics | Run diagnostics in Maven and IntelliJ. |
| [Mock](README.Mock.md) | Deterministic HTTP transport | Offline components and contracts with a local catalog. |
| [Test Kit](README.TestKit.md) | `atf-test-kit` · audit and a neutral JUnit lifecycle | Classification, comparisons and test support. |
| [Debug UI](README.DebugUi.md) | `atf-debug-ui` · read-only loopback access to an existing HTML artifact | Inspect generated reports in a local browser; it does not create reports or certify journeys. |

<a id="maintenance-and-feedback"></a>
<a id="mentenanță-și-feedback"></a>
## Maintenance and feedback

| Library | Code maintained in J0 | Canonical backlog in J0 |
|---|---|---|
| Core | [atf-core](../atf-core/README.md) | [Feedback](../docs/feedback/libraries/README.md#core) |
| Reporting | [atf-reporting](../atf-reporting/README.md) | [Feedback](../docs/feedback/ATF_Reporting_Feedback.md) |
| Console | [atf-console](../atf-console/README.md) | [Feedback](../docs/feedback/libraries/README.md#console) |
| Mock | [atf-mock](../atf-mock/README.md) | [Feedback](../docs/feedback/libraries/README.md#mock) |
| Test Kit | [atf-test-kit](../atf-test-kit/README.md) | [Feedback](../docs/feedback/libraries/README.md#test-kit) |
| Governance Kit | [atf-governance-kit](../atf-governance-kit/README.md) | [Feedback](../docs/feedback/ATF_Governance_Library_Feedback.md) |
| Debug UI | [atf-debug-ui](../atf-debug-ui/README.md) | [Feedback index](../docs/feedback/README.md#biblioteci-comune) |

The [library feedback index](../docs/feedback/README.md#biblioteci-comune) routes shared findings. Generic Reporting composition and rendering regressions belong to [atf-reporting-tests](../atf-reporting-tests/README.md); other native tests stay beside their library implementation.

<a id="working-flow"></a>
<a id="fluxul-de-lucru"></a>
## Maintenance flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["J0 <br/>code · tests · feedback"] -->|pack| Pair["Qualified candidate<br/>Package and evidence"]
    Pair -->|synchronize| Consumer["ATF <br/>adaptors + acceptance"]
    Consumer -.->|library feedback| Owner
```

<details>
<summary><strong>Legend - joint implementation, separate acceptance</strong></summary>

- Solid arrows describe candidate delivery; the dotted arrow returns findings to J0.
- J0 owns shared fixes and permanent regressions. Each consumer supplies a reproducer and verifies binary integration in its own domain.
- Diagram edges describe responsibility and delivery; they add no Maven modules or copied library source to consumers.

</details>

<a id="only-one-requirement-with-evidence"></a>
<a id="o-singură-cerință-cu-dovezi"></a>
## One finding with evidence

- Record the project, exact coordinates and hashes, selection/profile, expected and observed result, minimal reproducer and retained evidence in J0.
- If ownership is unclear, keep one unconfirmed finding in J0 until it is isolated; avoid duplicating the checklist across projects.
- Business rules, Android capture, ASR models and broker infrastructure belong to the consumer. Move a confirmed local finding to that owner, leaving a short reference at the original criterion.
- Close a finding after its negative control, regression and relevant acceptance pass. Keep the durable contract in documentation; remove completed ToDos and release chronology.

<a id="timing-and-governance"></a>
<a id="sincronizare-și-guvernanță"></a>
## Synchronization and governance

1. Compare live code and local changes before editing; preserve each project's Git base and configuration.
2. Fix the source owner in J0 and add a permanent regression; build and verify source/JAR behavior in owned TMP staging.
3. Deliver the same candidate to affected consumers: one current pair per library, updated provenance and preserved package history.
4. Revalidate each consumer independently and promote selectively through the Core guard. J1 acceptance supplies no automatic evidence for J2, J3 or J4.

| Control | Contract |
|---|---|
| Consumer inventory | The build, physical pair and guide must agree for each role. Record separate roles when a bridge and a test reactor need different versions. |
| Dependencies | Immutable Console c3 and Mock m3 retain Core c5 in their POMs. Local governance admits only their reviewed c5→c6 substitution; changing a publication still requires a new JAR/POM pair, never editing its POM alone. |
| Identity | The build pins and active local provenance agree with the physical JAR/POM and the embedded POM. |
| Loading | CodeSource identifies the physical JAR; parallel library source and the native harness stay outside the consumer. |
| Tests | [Executable JAR/POM examples](../docs/architecture/ATF_Platform_Libraries.md#ghiduri-executabile-pe-publicația-binară) in J0; local consumer acceptance. |
| Reporting | Default preview of 240 characters, auditable collapsible assertions and complete frames; a mock/component probe does not qualify a real device, broker or ASR. |

This directory indexes library maintenance; source modules own implementation and build outputs stay in TMP. The [technical contract](../docs/architecture/ATF_Platform_Libraries.md) and [workspace protocol](../docs/execution/ATF_Workspace_Synchronization.md) describe publication.

Project entry points are collected in the [workspace map](../docs/execution/ATF_Workspace_Synchronization.md#workspace-map).

<a id="consumer-guides"></a>

## Consumer documentation

Open the consumer guide for selected versions and usage. J0 qualifies each package. Each consumer verifies the exact installed bytes and runs its native checks.

| Need | Start here |
|---|---|
| J0 bootstrap packages | [Local provenance](library-provenance.json) for Core and Governance Kit |
| A qualified Reporting pair | [Producer distribution and receipt](../release/reporting/README.md) |
| Governance toolkit assets | [Toolkit commands and storage contract](../atf-governance-kit/toolkit/README.md) |
| A qualified Governance Tools ZIP and loader | [Producer identity and executable entry points](../release/library-distribution/README.md#tools-identity) |
| Direct JVM consumers, Shop bridges and labs | [Atlas project map](https://github.com/crististefanita/atlas#architecture) |
| A consumer’s selected libraries | [Workspace map](../docs/execution/ATF_Workspace_Synchronization.md#workspace-map) and the consumer’s catalog |
