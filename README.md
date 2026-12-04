<a id="atf-java--modular-testing-and-auditable-results"></a>
<a id="atf--platformă-modulară-pentru-testare-și-rezultate-verificabile"></a>
# ATF Java — modular testing and auditable results

ATF Java is a Java 21/Maven framework for API and browser testing with auditable Extent/fallback reports. J0 owns seven reusable libraries, their tests and Shop/AutoEx reference integrations.

`Execute → validate → collect evidence → publish → inspect`

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

[Workspace rules](docs/execution/ATF_Workspace_Rules.md) define source ownership, feedback and isolated execution.

Shared configuration lives in [config/atf.yaml](config/atf.yaml); direct IntelliJ runs discover it from the reactor or module directory.

The 13-module reactor separates execution, verdicts, publication and verification:

| Area | Modules | Responsibility |
|---|---|---|
| Foundation | `atf-test-kit`, `atf-core` | Test declarations, neutral models, lifecycle and transport ports |
| Execution and verdict | `atf-mock`, `atf-validation`, `atf-console` | Deterministic exchanges, semantic checks and diagnostics |
| Reports and browser support | `atf-reporting`, `atf-ui`, `atf-debug-ui` | HTML artifacts, browser actions and read-only inspection |
| Reference integrations | `atf-reporting-tests`, `atf-test-practice-shop`, `atf-test-auto-ex` | Reporting verification and application-owned journeys |
| Governance | `atf-governance-kit`, `atf-tests` | Reusable algorithms, local reactor contracts and documentation |

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Technology stack — runtime, reporting and verification</strong></summary>

| Technology | Purpose in ATF | Owner or declaration |
|---|---|---|
| Java 21 | Typed contracts, HTTP transport and loopback serving | [Core](atf-core/pom.xml), [Debug UI](atf-debug-ui/pom.xml) |
| Maven | Reactor builds, tests and JAR/POM packaging | [Root POM](pom.xml) |
| JUnit 5 / JUnit Platform | Tests, suites and audit extensions | [Test Kit](atf-test-kit/pom.xml), [governance](atf-tests/pom.xml) |
| Jackson · JSON/YAML | Configuration and structured data | [Core](atf-core/pom.xml), [Reporting](atf-reporting/pom.xml) |
| ExtentReports · Spark | Extent HTML rendering | [Reporting](atf-reporting/pom.xml) |
| FreeMarker | Spark template customization | [Reporting](atf-reporting/pom.xml) |
| Jsoup | Static HTML inspection and report contracts | [Reporting](atf-reporting/pom.xml) |
| HTML / CSS / JavaScript | Embedded report views, tables and evidence viewers | [Reporting assets](atf-reporting/src/main/resources/atf/reporting) |
| Playwright for Java | Browser actions, screenshots and rendered-report checks | [UI](atf-ui/pom.xml), [Reporting Tests](atf-reporting-tests/pom.xml) |
| Markdown / Mermaid | Guides, architecture diagrams and legends | [Documentation standard](docs/practices/README_Atf_DocumentationBestPractices.md) |
| Node.js | Documentation edition checks and regression tests | [Comparator](atf-tests/tools/documentation-editions.mjs), [tests](atf-tests/tools/documentation-editions.test.mjs) |

Reporting renders supplied evidence; UI integration and browser checks use Playwright. The linked POMs declare dependency versions and scopes.

</details>

<a id="verify"></a>
<a id="verificare"></a>
## Verify

With JDK 21 and Maven, prepare an owned TMP checkout using the [safe execution protocol](docs/execution/ATF_Build_And_Execution_Safety.md). Start with reactor governance, then select the relevant module tests:

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -pl atf-tests -am test '-Dtest=WholeAtfGovernanceSuiteTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Governance checks project contracts; application execution and rendered-report acceptance require their own tests.

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Core diagram

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Consumers]
    Contract[Test contract]
    Runtime[Runtime]
    Verdict[Verdict]
    Reporting[Reporting]
    Artifact[HTML artifact]
    Audit[Browser audit]
    Governance[Governance]
    Consumers -->|declares| Contract
    Contract -->|configures| Runtime
    Runtime -->|supplies| Reporting
    Runtime -->|feeds| Verdict
    Verdict -->|supplies| Reporting
    Reporting -->|publishes| Artifact
    Artifact -->|exposes| Audit
    Governance -. protects .-> Contract
    Governance -. protects .-> Reporting
```

<details>
<summary><strong>Legend — execution, evidence and inspection</strong></summary>

- **Consumers and contract:** the test declares its intent, configuration, fixtures and layer.
- **Runtime and verdict:** transport returns observations; consumer-composed validation produces verdicts and diagnostics.
- **Reporting and artifact:** supplied evidence becomes inspectable HTML/CSS/JavaScript in Extent or fallback.
- **Audit and governance:** browser tests check DOM, tables, filters and rendering; architecture gates protect dependency boundaries.

</details>

<a id="module-map"></a>
<a id="harta-modulelor"></a>
## Module map

The consumption view shows application composition; the verification view separates the Reporting harness from reactor governance. Arrows describe these roles; [architecture](docs/architecture/ATF_Architecture.md) and POMs define dependencies.

<a id="consumption"></a>
<a id="consum"></a>
### Consumption

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Shop + AutoEx]
    Reporting[Reporting]
    Platform[Shared platform]
    Consumers -->|consume| Reporting
    Consumers -.->|reuse| Platform
```

<details>
<summary><strong>Legend — consumers and shared modules</strong></summary>

- **Consumers:** Shop and AutoEx retain their configuration, selectors, expected results and journeys.
- **Reporting:** the shared `atf-reporting` library publishes the evidence they supply.
- **Platform:** the seven other shared modules supply reusable contracts and mechanics.

</details>

<a id="verification-and-governance"></a>
<a id="verificare-și-guvernanță"></a>
### Verification and governance

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    ReportingTests[Reporting tests]
    Governance[Governance]
    Reporting[Reporting]
    Platform[Shared platform]
    Reactor[Reactor]
    ReportingTests -->|verifies| Reporting
    ReportingTests -.->|tests| Platform
    Governance -.->|protects| Reactor
```

<details>
<summary><strong>Legend — ownership, boundaries and verification</strong></summary>

`atf-reporting-tests` verifies Reporting and consumes shared modules only in `test` scope. `atf-tests` protects all 13 modules. The table identifies each owner's responsibility, boundary and representative verification layers.

| Module | Owns | Boundary | Representative checks |
|---|---|---|---|
| `atf-test-kit` | Annotations, neutral resolvers and guards | Consumer owns execution and business fixtures | Unit / architecture |
| `atf-core` | Request/response models, lifecycle, transport and ports | No HTML, Extent or business services | Unit |
| `atf-governance-kit` | Portable documentation and source algorithms | Product policy and wrappers remain local | Unit / binary component |
| `atf-mock` | Fake transport and deterministic route catalog | No live HTTP or business verdicts | Component |
| `atf-validation` | Response contracts, verdicts and evidence | No transport or HTML | Unit / component |
| `atf-console` | Diagnostic output and formatting | No report UI or transport | Unit |
| `atf-reporting` | Semantic document, renderer, assets and artifact | Independent of ATF runtime, Mock and browser modules | Standalone unit / component |
| `atf-ui` | Playwright sessions and browser policies | Consumer owns product page objects | Component |
| `atf-debug-ui` | Read-only serving of generated HTML | Does not generate or modify reports | Component |
| `atf-reporting-tests` | Reporting composition, fixtures and rendering checks | Test harness, not a production runtime or live application | Component / integration / E2E |
| `atf-test-practice-shop` | Practice Shop configuration, pages and journeys | Application scope | Component / E2E |
| `atf-test-auto-ex` | Automation Exercise configuration, pages and journeys | Independent of Shop | Component / E2E |
| `atf-tests` | Reactor graph and boundary gates | No application YAML, pages or purchase flows | Component / architecture |

</details>

<a id="test-layer-map"></a>
<a id="harta-straturilor-de-test"></a>
## Test layer map

A Test Kit annotation declares the layer; the folder name does not. Layer, channel and evidence policy are separate choices for API, UI and Reporting tests.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Question[Question]
    Layer[Annotation]
    Scope[Boundary]
    Proof[Proof]
    Question -->|selects| Layer
    Layer -->|declares| Scope
    Scope -->|produces| Proof
```

<details>
<summary><strong>Legend — choosing the smallest sufficient layer</strong></summary>

The test question determines the annotation and controlled boundary; the evidence must demonstrate that contract. Support supplies inputs, locators, fixtures, flows and assertion helpers without an independent test verdict.

| Layer | Annotation | Controlled boundary | Required evidence |
|---|---|---|---|
| Unit | `@AtfUnitTest` | Pure rule, model, markup, CSS/JS or asset | Deterministic behavior without an external boundary |
| Component | `@AtfComponentTest` | Renderer, loader, auditor, locator or fixture | Component contract and resulting evidence |
| Integration | `@AtfIntegrationTest` | Collaborating modules and transport/mock | Composition and resulting artifact |
| E2E | `@AtfE2eTest` | Complete observable flow; report audits use a browser | Journey outcome or rendered DOM, tabs, filters and disclosures |
| Support | — | Reusable inputs and helpers | Contributes to tests; is not an executable layer |

The same report can have unit asset checks, component contracts and browser E2E checks. E2E coverage complements the internal unit/component combinations.

</details>

<a id="model-of-evolution-and-verification"></a>
<a id="model-de-evoluție-și-verificare"></a>
## Model of evolution and verification

Strengthen the existing owner and retain a reproducible path from requirement to evidence.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Need[Requirement]
    Inspect[Live code]
    Layer[Minimum layer]
    Change[Change]
    Verify[Proof]
    Harden[Contract]
    Need -->|guides| Inspect
    Inspect -->|selects| Layer
    Layer -->|bounds| Change
    Change -->|produces| Verify
    Verify -->|reveals gap| Change
    Verify -->|confirms| Harden
```

<details>
<summary><strong>Legend — from live inspection to a stable contract</strong></summary>

- **Live code:** inspect implementation, POMs, tests and documentation before treating a ToDo as active.
- **Minimum layer and change:** modify the responsible owner; reuse vocabulary, configuration, fixtures and renderer logic.
- **Proof:** run the smallest sufficient test and inspect HTML/UI when produced. A real gap returns to the owner.
- **Contract:** promote stable, reproducible behavior after sufficient evidence.

A regression may strengthen a boundary or report projection without adding business functionality; its fixture remains with the owner.

</details>

<a id="api-executive-sequence--report--audit"></a>
<a id="secvența-executivă-api--raport--audit"></a>
## API execution → report → audit

This controlled composition uses Mock; live journeys select their own transport. The consumer composes execution, validation and publication.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px","actorFontSize":"15px","messageFontSize":"12px","noteFontSize":"12px"},"themeCSS":".actor { font-size: 15px !important; } .messageText, .labelText, .loopText, .noteText { font-size: 12px !important; }","sequence":{"actorFontSize":15,"messageFontSize":12,"noteFontSize":12,"width":120,"height":42,"actorMargin":40,"messageMargin":24,"mirrorActors":false,"wrap":true,"wrapPadding":6}}}%%
sequenceDiagram
    participant T as Consumer test
    participant C as atf-core
    participant M as atf-mock
    participant V as atf-validation
    participant R as atf-reporting
    participant B as Browser audit
    T->>C: Typed request + setup
    C->>M: Deterministic exchange
    M-->>C: Response + provenance
    C-->>T: Execution result
    T->>V: Response + expectations
    V-->>T: Verdict + evidence
    T->>R: Publish semantic snapshot
    R-->>T: Extent/fallback HTML
    T->>B: Inspect DOM, tables and disclosures
    B-->>T: Rendering verdict + captures
```

<details>
<summary><strong>Legend — API execution, report and audit</strong></summary>

- The test supplies typed setup, request intent and expectations.
- Core executes the selected transport; Mock returns a deterministic response and provenance.
- Validation returns a verdict and evidence to the consumer; Core does not invoke it.
- Reporting renders the supplied semantic snapshot. Browser acceptance checks the resulting DOM, tables, filters, disclosures and captures.
- Bodies, headers, sections, screenshots, CSS and tables follow the [Reporting contract](docs/reporting/ATF_Reporting_Contract.md); the Reporting harness verifies their rendering.

</details>

<a id="consistency-and-governance-changes"></a>
<a id="coerență-și-modificări-guvernate"></a>
## Consistency and governance changes

Owner READMEs and gates define stable contracts. Feedback tracks remaining gaps and changes as live evidence develops.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Request[Requirement]
    Baseline[Baseline]
    Owner[Owner]
    Gate[Gate]
    Evidence[Proof]
    Review[Review]
    Sync[Documentation]
    Feedback[Feedback]
    Request -->|defines| Baseline
    Baseline -->|identifies| Owner
    Owner -->|selects| Gate
    Gate -->|produces| Evidence
    Evidence -->|informs| Review
    Review -->|promotes| Sync
    Gate -. drift / failure .-> Feedback
    Feedback -->|reopens| Owner
```

<details>
<summary><strong>Legend — controlled changes and reconciliation</strong></summary>

- **Requirement and baseline:** establish authorized scope from live code, POMs, tests, READMEs and feedback.
- **Owner and gate:** preserve module boundaries. Changing a normative document or existing gate requires an explicit requirement, approval, reason and new evidence.
- **Failure and feedback:** investigate the gap; keep assertions intact. Update, narrow or close feedback only when code and tests justify it; stable rules belong in the owner's documentation.
- **Review and documentation:** verify the change, inspect new HTML/UI evidence when applicable, then reconcile owner documentation and feedback before selective promotion.

The [execution protocol](docs/execution/ATF_Build_And_Execution_Safety.md) owns staging, active-process protection and drift checks.

</details>

<a id="module-and-contract-guides"></a>
<a id="aprofundare-pe-module-și-contracte"></a>
## Module and contract guides

Use the owning README for API and execution details; [the documentation index](docs/README.md) routes cross-cutting topics.

<details>
<summary><strong>Module guides — choose a contract</strong></summary>

| Area | Owning document | Reader's question |
|---|---|---|
| Test declarations | [Test Kit](atf-test-kit/README.md), [annotations](docs/execution/ATF_Test_Infrastructure_Annotations.md) | How are layer, channel, output and setup declared? |
| Foundation | [Core](atf-core/README.md) | Which models, lifecycle and ports are neutral? |
| Deterministic transport | [Mock](atf-mock/README.md) | How are API exchanges reproduced? |
| Semantic verdict | [Validation](atf-validation/README.md) | How is a response checked? |
| Diagnostics | [Console](atf-console/README.md) | How are neutral events formatted? |
| Standalone reports | [Reporting](atf-reporting/README.md) | How is HTML published without other ATF modules? |
| Browser runtime | [UI](atf-ui/README.md), [locators](atf-ui/README.md#convenții-pentru-locatori-ui) | How are sessions and selectors controlled without product logic? |
| Read-only inspection | [Debug UI](atf-debug-ui/README.md) | How is an existing HTML report inspected? |
| Reporting harness | [Reporting Tests](atf-reporting-tests/README.md) | How are API/mock composition and browser rendering verified? |
| Shop consumer | [Practice Shop](atf-test-practice-shop/README.md) | How does an application compose ATF infrastructure? |
| AutoEx consumer | [Automation Exercise](atf-test-auto-ex/README.md) | How are UI E2E journeys composed with Test Kit? |
| Reactor governance | [Governance](atf-tests/README.md) | What protects module and dependency boundaries? |

</details>

<a id="regulatory-references"></a>
<a id="referințe-normative"></a>
## Regulatory references

| Topic | Owner |
|---|---|
| Architecture and dependencies | [Architecture](docs/architecture/ATF_Architecture.md) |
| Reporting, evidence and rendering | [Reporting contract](docs/reporting/ATF_Reporting_Contract.md), [display contract](docs/reporting/ATF_Reporting_Display_Contract.md) |
| Build, staging and MCP inspection | [Safe execution](docs/execution/ATF_Build_And_Execution_Safety.md) |
| OOP, naming and test layers | [Best practices](docs/practices/README_Atf_BestPractices.md) |
| READMEs and diagrams | [Documentation standard](docs/practices/README_Atf_DocumentationBestPractices.md) |
| Active gaps and closure criteria | [Feedback](docs/feedback/README.md) |

Internal lifecycle, complete YAML schemas, class contracts, CSS and run evidence remain with their owners.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core as library — owner and deployment

Core source and native tests remain in J0. The [consumer contract](docs/architecture/ATF_Core_Consumer.md) separates publication from each consumer's independent acceptance.

<a id="reporting-library-and-audit-contracts"></a>
<a id="biblioteca-reporting-și-contractele-de-audit"></a>
## Reporting library and audit contracts

J0 owns Reporting source and permanent mock, contract and browser regressions.

| Topic | Owner contract |
|---|---|
| Neutral ACTION/OBSERVE, failures and assertions | [Reporting API](atf-reporting/README.md#neutral-ui-attribution-and-failure-ownership) |
| Complete PNGs, redacted inline evidence and 240-character previews | [Inline audit](docs/reporting/ATF_Inline_Audit_Contract.md) |
| Incremental navigation, cold readiness and original deadlines | [Navigation](docs/reporting/ATF_Large_Report_Navigation.md) |
| Latest verification note beside its producer package | [Evidence retention](docs/execution/ATF_Workspace_Synchronization.md#release-evidence-retention) |

Library acceptance does not establish a new business, device, broker or acoustic ASR execution. Release notes stay beside the package, outside project documentation and consumer `lib`.

## Reusable governance

The [library contract](docs/governance/ATF_Governance_Library.md) and [integration guide](lib/README.Governance.md) separate shared rules from local policies. Project JUnit wrappers retain selection, negative fixtures and additional requirements.

<a id="atf-java--executive-overview"></a>
<a id="atf-java--prezentare-executivă"></a>
<a id="workspace-connections"></a>
<a id="legături-între-workspace-uri"></a>
## Workspace connections

The [workspace map](docs/execution/ATF_Workspace_Synchronization.md#workspace-map) leads to each project’s documentation.
[Library maintenance](lib/README.md) defines publication and feedback ownership.
