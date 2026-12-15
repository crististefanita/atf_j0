<a id="libraries-and-maintenance"></a>
<a id="biblioteci-și-mentenanță"></a>
# Library feedback and maintenance

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Find who owns a shared issue. [Core feedback](../ATF_Core_Feedback.md) · [Test Kit feedback](../ATF_Common_Test_Support_Feedback.md)

<a id="console"></a>
## Console

J0 owns the shared console output and formatting. [Console contract](../../../atf-console/README.md)

<a id="mock"></a>
## Mock

J0 owns catalog loading, route selection and offline responses. The consuming project owns retry, cancellation and evidence for its test scenarios.

[Mock contract](../../../atf-mock/README.md) · [JAR/POM guide](../../../lib/README.Mock.md) · [Decision on shared failure fixtures](../../../release/mock-fault-scope/README.md)

<a id="workspace-maintenance"></a>
## Workspace maintenance

The workspace protocol defines approval order and independent consumer acceptance. Record functional gaps with the project that owns the behavior.

[Maintenance protocol](../../execution/ATF_Workspace_Synchronization.md#maintenance-increment-protocol) · [When to evaluate LangGraph](../../execution/ATF_Workspace_Synchronization.md#orchestration-runtime-decision) · [Maintenance tests](../../../atf-tests/README.md#mentenanța-perechii-j0j1)

<a id="ai-evaluation"></a>
## AI evaluation

J1 owns open evaluator and workflow criteria. J0 documents the delivered comparison contract.

[J1 evaluator feedback](https://github.com/crististefanita/atf_j1/blob/main/docs/feedback/README_AI_Evaluation.md#gap-uri-rămase-pentru-evaluator) · [ATF Validation](../../../atf-validation/README.md)

[Feedback registry](../README.md) · [Feedback standard](../../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
