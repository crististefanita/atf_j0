<a id="atf---j0-reference-and-consumption-synchronisation"></a>
<a id="atf--referința-j0-și-sincronizarea-consumerilor"></a>
<a id="atf--j0-reference-and-consumer-synchronization"></a>
# ATF — J0 reference and consumer synchronization

[Ownership, feedback and synchronization](../../lib/README.md) describes the shared-library contract; this page owns the workspace protocol.

<a id="workspace-map"></a>
<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

J0 maintains Core, Reporting, Console, Mock, Test Kit, Debug UI and Governance Kit. Each consumer owns its adapters, configuration and acceptance.

| Surface | Owner | Evidence |
|---|---|---|
| Source and native tests | J0 | [Source atlas](../architecture/ATF_Context_Atlas.md) |
| Publication | J0 | [Library contract](../../lib/README.md) |
| Integration and acceptance | Consumer | Installed package provenance and local acceptance |

Each consumer owns its settings, evidence and pending changes. Reconciliation checks the local base before promotion.

<a id="delivery-direction"></a>
<a id="direcția-livrării"></a>
## Delivery direction

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>Shared libraries"] -->|verifies| Candidate["Candidate<br/>Package and evidence"]
    Candidate -->|deliver| Adoption["Consumer<br/>Local provenance + acceptance"]
```

<details>
<summary><strong>Legend - candidate, distinct acceptances</strong></summary>

- The source includes implementation, assets, native samples and regressions with mock / browser.
- Build the candidate from the verified source and deliver the same bytes to each adopting consumer.
- A Maven publication ships as JAR and POM. Governance Tools ships as ZIP and loader with a pinned descriptor.
- Each consumer verifies its installed package and runs native acceptance for its direct or bridge integration.
- The edges are deliveries and samples, not Maven dependencies or additional modules.

</details>

<a id="choosing-a-workspace"></a>
<a id="alegerea-workspace-ului"></a>
## Choosing a workspace

| Change | Owner and limit |
|---|---|
| Reporting renderers, assets and generic regressions | J0 keeps the native tests and fixtures beside the implementation. |
| Application scenarios, fixtures and adapters | The consumer owns its domain contracts and oracles |
| Shared infrastructure | The owner and affected consumers reconcile only the approved changes. |

<a id="delivered-changes"></a>
<a id="ce-se-propagă"></a>
## Delivered changes

| Change in reference | Delivery to each consumer | Required evidence |
|---|---|---|
| Reporting source, assets, API or POM | New JAR/POM version with provenance and adoption guide | Native regressions and tests against the physical JAR |
| Core source, API or POM | New JAR/POM version with provenance | Native tests, physical JAR and acceptance by each affected consumer |
| Reporting regression | J0 keeps the test harness and checks the affected version | Reproducer and acceptance on the affected binary |
| Test Kit, Console or Mock | Adopting consumers receive the pair. J0 keeps source and native tests. | Native tests, JAR contract checks and consumer acceptance |
| Governance Tools | Verified ZIP, loader and descriptor for the selected profile | Package identity, entry points and local probes |
| Debug UI | J0 owns source, native tests and shared feedback. Consumers verify the standalone pair. | Producer tests, package provenance, scope and consumer documentation |
| Validation, UI, Shop or AutoEx adapters | Select source and fixtures that apply to the consumer. | Reconcile local changes and run the responsible module's tests. |
| Documentation or moved reference | Update the affected contracts and links. | Run documentation governance. |

- Keep one selected Maven pair per role and pin the Node toolkit in its own descriptor. The [J0 provenance manifest](../../lib/library-provenance.json) shows both forms.
- Keep reactor POMs, `.git`, `testChanges` bases, local configuration,
  caches, outputs and reports with their own checkout.
- J0 owns shared library feedback. Consumer feedback covers local integration and product acceptance.
  Each delivery identifies its consumers. J0 records producer verification. Each consumer records acceptance against the installed package.

<a id="maintenance-increment-protocol"></a>

<a id="increment-protocol"></a>
<a id="protocolul-fiecărui-increment"></a>
## Increment protocol

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Feedback["Feedback<br/>trigger + criterion"] -->|delimited| Owner["Owner<br/>J0 source"]
    Owner -->|isolate| Stage["TMP stage"]
    Stage -->|Probe| OwnerTests["Owner<br/>native tests"]
    OwnerTests -->|gate local| Gate["Whole J0 <br/>governance"]
    Gate -->|without JAR| Reconcile["Code + docs + <br/>feedback reconciled"]
    Gate -->|New JAR| Package["<br/> JAR + POM"]
    Package -->|boundary| Pair["Source and binary<br/>acceptance"]
    Pair -->|on adoption| Consumer["Native checks<br/>J1 as reference"]
    Consumer -->|reconciliation| Reconcile
    Reconcile -->|promote| Origin["Origin"]
    OwnerTests -.->|gap| Feedback
    Gate -.->|gap| Feedback
    Pair -.->|gap| Feedback
    Consumer -.->|gap| Feedback
```

<details>
<summary><strong>Legend - a traceable increment with separate acceptance</strong></summary>

- The module responsible for the behavior owns the reproducer and closure criterion.
- Run the focused check in isolated staging and reconcile source, tests and documentation before publishing.
- A library change produces a new JAR/POM pair. The producer qualifies the package and each consumer verifies it after adoption.
- Dashed arrows return unmet criteria to the feedback register.
- `Origin` receives only approved and reconciled files without outputs
  generated from staging.

The short labels shall be kept as follows:

| In the scheme | Full meaning |
|---|---|
| Native Owner Tests | proof of behaviour and the criterion in feedback |
| Whole J0 Governance | architectural controls, source ownership and reactor documentation |
| No JAR | change without binary publication, e.g. tests or documentation |
| New JAR | new version with POM published and verified provenance |
| Source and binary acceptance | source / binary boundary and JAR / POM pairs; consumer documents libraries |
| Native consumer tests | local behaviour when a new version is adopted |
| Reconciliation | Code revision / doc / feedback, Git bases and exact set of files |

</details>

1. Capture the J0 snapshot and each destination’s base; inventory local changes
   separately. Declaring a destination does not establish that it exists as a project.
2. Create owned TMP staging. For links between checkouts, retain the sibling
   names `atf_j0`, `atf_j1` and `atf_j2`. Use a separate TMP Maven cache for each binary consumer when running in parallel.
3. Fix the behavior at its owner and keep a permanent regression. A generic
   rendering, verdict or expansion defect receives a probe in `atf-reporting-tests`.
4. For a Reporting candidate, build and verify the pinned snapshot; run the
   harness against the physical JAR in the TMP consumer. Do not rebuild neighboring source to satisfy the binary contract.
5. Verify each consumer separately: Maven/IDE bootstrap, transitives,
   CodeSource/hash, governance and affected adapters. Report changes require Extent/fallback, timing, collapsible assertions, expansions and the 240 preview limit.
6. Promote only files reconciled via [guard-ul Core](../../atf-core/README.md#manifest-și-promovare-guarded).
   If a target differs from baseline, stop that promotion and revalidate the difference.
7. Reread the delivered files and record independent acceptance for each destination. Treat each file promotion as a local operation.

<a id="provenance-and-relocation"></a>

<a id="proveniență-și-relocare"></a>
## Provenance and relocation

| Information | Storage rule |
|---|---|
| current owner | `maintenanceReference` indicates J0 and maintenance targets |
| existing build | `producerDirectory`, commit, hashes and acceptance describe the original execution; never rewrite them as if that execution ran in J0 |
| next build | Record the J0 snapshot and the acceptance checks that actually ran. |
| CRLF / LF differences | Use the hashes of the physical artifact and its published inputs. |
| Git controls | actual bases per checkout; historical checks are not based on text replacement |

The building and promotion follow [isolated process](ATF_Build_And_Execution_Safety.md). The inventory contract is at [Owner of governance](../../atf-tests/README.md#inventarul-comun-al-surselor-java).

| Boundary joint | Contract and limit |
|---|---|
| Core | literal masking and quoted/truncated Authorization diagnostics; complete comparison precedes redaction and preview |
| MIME and headers | Distinguishing negative, single dispatch; each destination checks its own snapshot |
| source versus binary | Core acceptance does not rewrite the provenance of Reporting and does not certify the actual broker |

Infrastructure setup and application acceptance need separate evidence from the consumer.

<a id="j2-without-browser-modules---distinct-perimeter"></a>
<a id="j2-fără-module-browser--perimetru-distinct"></a>
## J2 without browser modules - distinct perimeter

Messaging consumers own their bootstrap and acceptance. The declared reactor and local provenance determine which libraries they use.

Do not restore browser modules via sync. Atlas, README and feedback remain adapted to the domain of each deployment; joint contracts are selectively reconciled and the Reporting and web backlog remain with the J0 / J1 owners.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core as library - owner and deployment

The [Core contract](../architecture/ATF_Core_Consumer.md) records the producer’s source and native tests, plus the independent binary acceptance in each consumer.

<a id="release-evidence-retention"></a>
<a id="păstrarea-dovezilor-de-release"></a>
## Release evidence retention

- Project README files, atlases and `docs` describe current contracts and ownership; they do not accumulate per-release library improvement narratives or verification notes.
- Keep the current verification beside the library package and the original run in owned staging. The [Reporting release catalog](../../release/reporting/README.md) binds the published pair to source, native verdicts and consumer acceptance.
- Each consumer records coordinates, hashes, `buildStage` and `currentAcceptance.evidence` in `library-provenance.json`. Its [library guide](../../lib/README.md#consumer-guides) identifies the selected pairs.
- Superseded notes are retired after their durable contracts have been reconciled. Historical build/test facts and original evidence paths remain provenance, explicitly marked as retired; they are not current document targets or fresh acceptance.

Each current note is retained with its matching package; its coordinate and JAR/POM hashes must match the distributed pair. Documentation maintenance alone neither rebuilds a library nor repeats its recorded tests.

<a id="orchestration-runtime-decision"></a>

<a id="when-should-langgraph-be-considered"></a>
<a id="când-merită-evaluat-langgraph"></a>
### When should LangGraph be considered?

The finite branches `with JAR` and `without JAR` are already covered by suites
and feedback; by themselves, they do not justify a new runtime. Reconsider an
orchestrator when the process needs durable state across interruptions, human approval or controlled resumption of a dynamic route. Maven/JUnit remains the
authority for test verdicts.

```mermaid
flowchart LR
    Increment["ATF increment"] -->|evaluates| RuntimeNeed{"Needs durable state,<br/>resumption or human approval?"}
    RuntimeNeed -->|no| MavenGates["Maven/JUnit<br/>test verdict gates"]
    RuntimeNeed -->|yes| LangGraph["Evaluate LangGraph<br/>as orchestrator"]
    LangGraph -->|runs gates| MavenGates
```

<details>
<summary><strong>Legend — when orchestration has an operational purpose</strong></summary>

- Existing suites cover the finite branches; Mermaid explains the flow.
- Durable state, review or resumption can justify evaluating an orchestrator; the diagram does not introduce it as a dependency.
- Any orchestrator runs the same Maven/JUnit gates; ATF tests retain their verdict authority.

</details>
