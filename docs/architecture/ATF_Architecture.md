<a id="atf-java-architecture"></a>
<a id="arhitectura-atf-java"></a>
# ATF Java architecture

J0 owns the reusable Java platform. Shop and AutoEx exercise it through separate application contracts. The reactor retains exactly 13 existing modules.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

| Question | Start here | What you will find |
| --- | --- | --- |
| Where does a responsibility live? | [Module ownership](#liabilities) | Find the source module and its consumers. |
| How does a scenario reach a verdict? | [Execution and evidence](#flow-of-an-application) | Follow configuration, observation, validation and reporting. |
| What should I run after a change? | [Testing strategy](../execution/ATF_TestingStrategy.md#choosing-the-level) | Select the verification lane that can observe the change. |
| How do I adopt a library? | [Platform libraries](ATF_Platform_Libraries.md) | Check source ownership, distribution and consumer acceptance. |

<a id="plugin-map-platform-and-consumers"></a>
<a id="harta-modulelor-platformă-și-consumatori"></a>
<a id="reusable-platform-relative-to-the-composition-point"></a>
<a id="platforma-reutilizabilă-față-de-punctul-de-compunere"></a>
<a id="liabilities"></a>
<a id="responsabilități"></a>
## Platform and module ownership

| Module | Responsibility |
| --- | --- |
| [atf-core](../../atf-core/README.md) | Typed configuration, request execution, transport ports and runtime policy. |
| [atf-validation](../../atf-validation/README.md) | Compare observations with expectations and publish a neutral verdict. |
| [atf-mock](../../atf-mock/README.md) | Provide a deterministic transport and response catalogue. |
| [atf-console](../../atf-console/README.md) | Format status and diagnostic events for the console. |
| [atf-reporting](../../atf-reporting/README.md) | Build report sessions, neutral audit models and HTML. Production has zero ATF dependencies. |
| [atf-ui](../../atf-ui/README.md) | Provide Playwright sessions and neutral UI and network observations. |
| [atf-debug-ui](../../atf-debug-ui/README.md) | Serve an existing HTML artifact read-only for browser inspection. |
| [atf-test-kit](../../atf-test-kit/README.md) | Own test annotations, acquisition, rollback and cleanup support. |
| [atf-governance-kit](../../atf-governance-kit/README.md) | Own reusable source, documentation and change-policy checks. |
| [atf-test-practice-shop](../../atf-test-practice-shop/README.md) | Own Shop product flows, fixtures and application scenarios. |
| [atf-test-auto-ex](../../atf-test-auto-ex/README.md) | Own AutoEx product flows, fixtures and application scenarios. |
| [atf-tests](../../atf-tests/README.md) | Verify framework boundaries, suite classification and repository governance. |
| [atf-reporting-tests](../../atf-reporting-tests/README.md) | Verify reporting composition and browser inspection using controlled fixtures. |

### Direct Maven dependencies

The scopes below are direct dependencies of each application module. Reactor governance inspects sources and POMs from its own verification lane.

| Consumer | `compile` | `test` |
| --- | --- | --- |
| Shop | Core, Console, Reporting, UI | Test Kit |
| AutoEx | Core, Reporting, UI | Console, Test Kit |

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
<a id="shared-platform-libraries"></a>
<a id="bibliotecile-comune-ale-platformei"></a>
### Library distribution

J0 owns the source and native verification. Each consumer qualifies its adopted binary with its own scenarios and configuration. See the [Core contract](ATF_Core_Consumer.md), [platform library contract](ATF_Platform_Libraries.md) and [Test Kit contract](ATF_Test_Kit_Library.md).

<a id="flow-of-an-application"></a>
<a id="fluxul-unei-cereri"></a>
## Execution and evidence

A scenario supplies the expected result. The executor supplies the observed facts. Validation compares them, and reporting preserves the resulting verdict and evidence.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Input["Typed configuration"] -->|selects| Execution["Scenario execution"]
    Execution -->|records| Facts["Observed facts"]
    Intent["Expected outcome"] -->|defines| Check["Contract validation"]
    Facts -->|supplies| Check
    Check -->|publishes| Report["Report evidence"]
```

<details>
<summary><strong>Legend — execution and evidence</strong></summary>

- Configuration selects transport and supplies independent runtime settings.
- Observation captures executed requests or browser state. Expectations come from the scenario contract.
- Validation publishes the comparison and verdict. Reporting renders the recorded evidence.

</details>

<details>
<summary><strong>References — execution and evidence</strong></summary>

[API execution](../practices/ATF_Api_Test_Guide.md) · [Capture contract](../reporting/ATF_Evidence_Capture_Contract.md) · [Reporting contract](../reporting/ATF_Reporting_Contract.md)

</details>

<a id="consignee-and-acceptance-boundary-profiles"></a>
<a id="profile-de-transport-și-boundary-ul-acceptance"></a>
<a id="roundtrack-vocabulary"></a>
<a id="vocabularul-rutelor"></a>
<a id="configuration-and-snapshot"></a>
<a id="configurație-și-snapshot"></a>
### Configuration and transport

- Owner loaders validate YAML and explicit overrides at composition time. Runtime components receive immutable typed settings.
- `acceptance` is the default transport policy and uses controlled mock data. Live API execution requires an explicit opt-in and a named base URI.
- `Paths` holds route vocabulary. The scenario catalogue owns operation and authentication intent, and the executor receives the composed request.

See the [bootstrap loader](../../atf-core/src/main/java/atf/core/config/source/ApiBootstrapConfigurationLoader.java) and the [API test guide](../practices/ATF_Api_Test_Guide.md).

<a id="liability-limits-of-api-tests-and-audit-ui"></a>
<a id="limitele-de-responsabilitate-ale-testelor-api-și-auditului-ui"></a>
<a id="ui-traffic-capture-and-selection"></a>
<a id="capturarea-și-selecția-traficului-ui"></a>
### UI observations and report audits

- `atf-ui` owns capture and selection primitives. The application supplies causal criteria and owns the expected outcome.
- `UI_ONLY` uses observed UI state. `UI_API` adds eligible browser exchanges correlated to the action and selected by the consumer.
- Report audit reads an existing artifact. Reporting composition uses independent fixtures, expectations and DOM observations.

See the [UI module](../../atf-ui/README.md#inspectorul-de-rețea--limită-generică-de-responsabilitate), the [AutoEx causal contract](../../atf-test-auto-ex/README.md#boundary-ul-cauzal-pentru-ui_api) and the [inline audit contract](../reporting/ATF_Inline_Audit_Contract.md).

<a id="lifetime-cycle-and-responsibilities"></a>
<a id="ciclu-de-viață-și-responsabilități"></a>
## Scenario lifecycle

Test Kit coordinates acquisition and reverse-order cleanup. The lifecycle owns verdict precedence and the renderer displays recorded outcomes.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Setup["Setup"] -->|prepares| Body["Test body"]
    Body -->|supplies| Verdict["Observed verdict"]
    Verdict -->|records| Evidence["Report evidence"]
    Body -->|releases| Cleanup["Cleanup"]
    Setup -.->|owns| Cleanup
```

<details>
<summary><strong>Legend — lifecycle and ownership</strong></summary>

- Setup records its own preconditions and any captured exchanges. UI validation belongs to the test body.
- Direct API contract validation is attached to the request it evaluates. UI and API observations can share one application checkpoint.
- Acquired resources are released in reverse order, including after a failure.

</details>

<details>
<summary><strong>References</strong></summary>

[Lifecycle support](../../atf-test-kit/README.md) · [Evidence capture](../reporting/ATF_Evidence_Capture_Contract.md)

</details>

<a id="architectural-contracts-checked-in-live-code"></a>
<a id="contracte-de-arhitectură-verificate-în-codul-live"></a>
<a id="namespaces-and-source-roots"></a>
<a id="namespace-uri-și-rădăcini-de-surse"></a>
<a id="oop-rules"></a>
<a id="reguli-oop"></a>
## Design rules and verification

- Keep transport, validation and rendering behind separate responsibilities. Compose adapters at the application or test boundary.
- Use interfaces for a concrete boundary such as transport, reporting, time or cleanup. Keep execution state local to the session and scenario.
- Read source roots from each POM and identify owners through declared packages. Verify callers, resources and suite classification after a move.

<a id="semantic-parity-between-renderers-e"></a>
<a id="parity-semantică-între-renderer-e"></a>
<a id="controlled-evolution-and-reopening"></a>
<a id="evoluție-controlată-și-redeschidere"></a>
<a id="consumer-support-and-main-selections"></a>
<a id="suport-consumer-și-selecții-principale"></a>
<a id="testabilitate"></a>
### Choose the proof for the change

| Change | Evidence owner |
| --- | --- |
| Typed policy or module boundary | [Framework tests](../../atf-tests/README.md) and the owning module. |
| Renderer parity or report interaction | [Semantic snapshots](../../atf-reporting-tests/src/test/java/atf/reporting/semantic/AtfReportSemanticSnapshotTest.java), then inspect the produced artifact for an interaction change. |
| Product behaviour | [Shop](../../atf-test-practice-shop/README.md) or [AutoEx](../../atf-test-auto-ex/README.md), through its declared suite. |

Use the [testing guide](../execution/ATF_TestingStrategy.md#inventarul-executabil-după-mutări-și-reclasificare) for exact selectors. If a change crosses a verified boundary, update the owner contract and show a focused failure and repair. Keep [code practices](../practices/README_Atf_CodeBestPractices.md) and the [change baseline](../governance/ATF_Test_Changes_Baseline.md) with their owners.
