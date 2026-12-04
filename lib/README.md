<a id="atf-libraries---j0-source-and-maintenance"></a>
<a id="biblioteci-atf--sursă-și-mentenanță-j0"></a>
# ATF libraries - J0 source and maintenance

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

J0 maintains Core, Reporting, Console, Mock, Test Kit, Debug UI and Governance Kit: implementation, APIs, tests, packaging and feedback. Source code stays in this project; consumers use verified JAR/POM pairs.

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
| Core | [atf-core](../atf-core/README.md) | [Feedback](../docs/feedback/ATF_Core_Feedback.md) |
| Reporting | [atf-reporting](../atf-reporting/README.md) | [Feedback](../docs/feedback/ATF_Reporting_Feedback.md) |
| Console | [atf-console](../atf-console/README.md) | [Feedback](../docs/feedback/libraries/ATF_Console_Mock_Feedback.md) |
| Mock | [atf-mock](../atf-mock/README.md) | [Feedback](../docs/feedback/libraries/ATF_Console_Mock_Feedback.md) |
| Test Kit | [atf-test-kit](../atf-test-kit/README.md) | [Feedback](../docs/feedback/ATF_Common_Test_Support_Feedback.md) |
| Governance Kit | [atf-governance-kit](../atf-governance-kit/README.md) | [Feedback](../docs/feedback/ATF_Governance_Library_Feedback.md) |
| Debug UI | [atf-debug-ui](../atf-debug-ui/README.md) | [Feedback index](../docs/feedback/README.md#biblioteci-comune) |

The [library feedback index](../docs/feedback/README.md#biblioteci-comune) routes shared findings. Generic Reporting composition and rendering regressions belong to [atf-reporting-tests](../atf-reporting-tests/README.md); other native tests stay beside their library implementation. J1 is the first binary Debug UI consumer; J2–J7 retain their existing local library catalogs until a separately reviewed delivery and local acceptance.

<a id="working-flow"></a>
<a id="fluxul-de-lucru"></a>
## Maintenance flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["J0 <br/>code · tests · feedback"] -->|pack| Pair["Controlled candidate <br/> JAR + POM"]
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
| Consumer inventory | J1 selects seven JAR/POM pairs, this index, and seven usage guides directly in `lib`; other consumers retain their own selected catalogs. No extra versions, nested repository or release notes. |
| Dependencies | Immutable Console c3 and Mock m3 retain Core c5 in their POMs. Local governance admits only their reviewed c5→c6 substitution; changing a publication still requires a new JAR/POM pair, never editing its POM alone. |
| Identity | POM coordinates, hashes and root provenance agree; the embedded POM matches the published pair. |
| Loading | CodeSource identifies the physical JAR; parallel library source and the native harness stay outside the consumer. |
| Tests | [Executable JAR/POM examples](../docs/architecture/ATF_Platform_Libraries.md#ghiduri-executabile-pe-publicația-binară) in J0; local consumer acceptance. |
| Reporting | Default preview of 240 characters, auditable collapsible assertions and complete frames; a mock/component probe does not qualify a real device, broker or ASR. |

This directory indexes library maintenance; source modules own implementation and build outputs stay in TMP. The [technical contract](../docs/architecture/ATF_Platform_Libraries.md) and [workspace protocol](../docs/execution/ATF_Workspace_Synchronization.md) describe publication.

Project entry points are collected in the [workspace map](../docs/execution/ATF_Workspace_Synchronization.md#workspace-map).

<a id="consumer-guides"></a>

## Consumer guides

[J1 · Shop / AutoEx](https://github.com/crististefanita/atf_j1/blob/main/lib/README.md) ·
[J2 · Kafka / messaging](https://github.com/crististefanita/atf_j2/blob/HEAD/lib/README.md) ·
[J3 · audio](https://github.com/crististefanita/atf_j3/blob/main/lib/README.md) ·
[J4 · Whist](https://github.com/crististefanita/whist/blob/main/lib/README.md) ·
[J5 · Rentz](https://github.com/crististefanita/rentz/blob/main/lib/README.md) ·
[J6 · Hold’em](https://github.com/crististefanita/atf_j6/blob/main/lib/README.md) ·
[J7 · Chess](https://github.com/crististefanita/chess/blob/main/lib/README.md) ·
[J8 · JUnit](https://github.com/crististefanita/atf_j8/blob/HEAD/lib/README.md)

Each guide describes its project’s library integration; versions, provenance and acceptance remain local.
