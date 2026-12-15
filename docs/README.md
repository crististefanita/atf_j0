<a id="atf-java-documentation"></a>
<a id="documentația-atf-java"></a>
# ATF Java documentation

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

J0 maintains shared libraries, their contracts and producer tests. Choose a route by what you need to understand or change.

| If you need to… | Start here |
|---|---|
| Find the owner of a module or behavior | [Reactor map](architecture/ATF_Architecture.md) · [Context atlas](architecture/ATF_Context_Atlas.md) |
| Write or run a test | [Testing strategy](execution/ATF_TestingStrategy.md) · [Runnable selections](execution/ATF_TestingGuide.md) · [API test design](practices/ATF_Api_Test_Guide.md) |
| Understand a report or capture | [Reporting semantics](reporting/ATF_Reporting_Contract.md) · [Display contract](reporting/ATF_Reporting_Display_Contract.md) · [Evidence capture](reporting/ATF_Evidence_Capture_Contract.md) |
| Adopt a published library | [Library catalog](../lib/README.md) · [Distribution contract](architecture/ATF_Platform_Libraries.md) |
| Check a rule or report a gap | [Engineering standards](practices/README_Atf_BestPractices.md) · [Governance Kit](governance/ATF_Governance_Library.md) · [Feedback registry](feedback/README.md) |

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## From change to evidence

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Change["Change"] -->|identify| Owner["Owning module"]
    Owner -->|select| Check["Smallest test"]
    Check -->|retain| Evidence["Retained evidence"]
```

<details>
<summary><strong>Legend — owner, verification and evidence</strong></summary>

- **Owner:** the reactor map and module guide identify who maintains the behavior.
- **Verification:** choose the smallest test that demonstrates the change. Use browser checks when the claim concerns rendered behavior.
- **Evidence:** retain native verdicts in the execution checkout and qualified dossiers in release. Record remaining gaps with the owner.

</details>

<a id="recommended-reading-order"></a>
<a id="ordinea-recomandată-de-lectură"></a>
## Contracts and deeper reading

| Topic | Owning documents |
|---|---|
| Architecture and library boundaries | [Architecture index](architecture/README.md) · [Project README](../README.md) |
| Execution and staging | [Execution index](execution/README.md) · [Workspace map](execution/ATF_Workspace_Synchronization.md#workspace-map) |
| Reporting source and contracts | [Reporting index](reporting/README.md) · [Portable library context](../atf-reporting/docs/README.md) · [Reporting code atlas](../atf-reporting/src/main/java/atf/reporting/README.md) |
| Practices and test changes | [Engineering practices](practices/README.md) · [Governance index](governance/README.md) |
| AI evaluation | [Design proposal](architecture/ATF_AI_Evaluation_Design.md) · [Implemented comparator](../atf-validation/README.md#ai-comparator--implemented-contract) · [Open evaluator criteria](https://github.com/crististefanita/atf_j1/blob/main/docs/feedback/README_AI_Evaluation.md#gap-uri-rămase-pentru-evaluator) |

<a id="change-workflow-for-every-change"></a>
<a id="regula-de-lucru-pentru-orice-schimbare"></a>
<a id="promotional-rule"></a>
<a id="regula-de-promovare"></a>
## Working on a change

Review the published contract and code, then work in isolated staging. Qualify the change with the owner’s tests. Place the stable result in the owner’s guide and retain the evidence with the qualified package or run.

[Workspace rules](execution/ATF_Workspace_Rules.md) · [Safe execution](execution/ATF_Build_And_Execution_Safety.md) · [Evidence retention](execution/ATF_Workspace_Synchronization.md#release-evidence-retention)

<a id="documentation-rules"></a>
<a id="reguli-de-documentație"></a>
<a id="how-do-you-check-the-index"></a>
<a id="cum-verifici-indexul"></a>
### Documentation checks

The documentation standard defines naming, layout, diagrams and feedback ownership. Reactor governance checks links, anchors and README structure.

[Documentation standard](practices/README_Atf_DocumentationBestPractices.md) · [Run the governance checks](../atf-tests/README.md#verificare-rapidă)

<a id="mandatory-verification-for-the-rated-ui-ratio"></a>
<a id="verificare-obligatorie-pentru-raportul-ui-randat"></a>
<a id="mandatory-verification-of-the-rendered-ui-report"></a>
<a id="short-vocabulary"></a>
<a id="vocabular-scurt"></a>
### Rendered reports

Use a real browser to verify changes to DOM, layout, disclosures and visible evidence. Read the semantic contract for scenario, phase, validation and evidence ownership.

[Reporting semantics](reporting/ATF_Reporting_Contract.md) · [Browser fixture](execution/ATF_TestingGuide.md#run-a-selection)

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
<a id="library-distribution-contracts"></a>
### Distribution

J0 qualifies each JAR/POM. Each consumer verifies the pair it loads and retains its own acceptance.

[Core consumer contract](architecture/ATF_Core_Consumer.md) · [Release evidence](../release/README.md)
