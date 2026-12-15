<a id="atf-reporting-html---renderer-fallback-and-semantic-population"></a>
<a id="atf-reporting-html--rendererul-fallback-și-populația-semantică"></a>
# ATF Reporting HTML — fallback rendering and shared semantics

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Fallback derives views from one immutable execution model. Shared semantic snapshots compare facts and verdicts across renderers, while browser probes check the visible fallback layout.

[Atlas](../README.md) · [Models](../model/README.md) · [Extent](../extent/README.md)

| Boundary | Source | Responsibility |
|---|---|---|
| session and output | [HtmlReportSession](HtmlReportSession.java) | render, flush and close |
| conditions under construction | [HtmlReportSemanticDocument](HtmlReportSemanticDocument.java) | ID, orders and execution snack |
| lifecycle | [scope](scope) | Ports of scenario / phase / request / validation |
| views | [Tests](HtmlReportTestsView.java), [Overview](HtmlReportOverviewView.java), [Fails](HtmlReportFailsView.java) | projections above the same model |
| evidence | [HtmlReportEvidenceView](evidence/HtmlReportEvidenceView.java) | Marup and common display policy |
| shell and navigation | [HtmlReportShell](HtmlReportShell.java), [script](script/HtmlReportNavigationScript.java) | Fallback document and interactions |

<a id="from-status-to-document"></a>
<a id="de-la-stare-la-document"></a>
## From status to document

- The mutable document builds an immutable `ReportExecutionModel`. The semantic recorder retains a renderer-neutral snapshot.
- Rendering checks that the population matches before building its views.
- Tests, Categories, Fails and Overview derive from that execution. Phase diagnostics retain their technical context.
- Unified UI flows use the shared projection. Each validation has its own initially collapsed assertions disclosure.
- Scenario and class titles retain their text and identity. The narrow layout stacks navigation above the article.

<details>
<summary><strong>Differences to be explicitly read</strong></summary>

- `flush()` writes the fallback file directly. `close()` flushes and then closes the session.
- The producer uses the supplied output path. Consumers serialize access to a fallback session.
- Navigation is an injectable port. Replacing it leaves lifecycle and verdict ownership with the same callers.
- Verify controls and disclosures in the renderer that publishes them.

</details>

<a id="evidence-and-contract-of-the-session"></a>
<a id="probe-și-contractul-sesiunii"></a>
## Evidence and contract of the session

[HtmlReportSessionTest](../../../../../../../atf-reporting-tests/src/test/java/atf/reporting/html/HtmlReportSessionTest.java) and [AtfReportSemanticSnapshotTest](../../../../../../../atf-reporting-tests/src/test/java/atf/reporting/semantic/AtfReportSemanticSnapshotTest.java) check model and parity; [UiFallbackFailureEvidenceTest](../../../../../../../atf-reporting-tests/src/test/java/atf/reporting/ui/UiFallbackFailureEvidenceTest.java) keeps the cause and isolation of scenarios. Browser and responsive samples are at [Reporting Tests](../../../../../../../atf-reporting-tests/README.md).

Semantics flush / publication / path / thread is declared in [contract of the session](../../../../../../README.md#publicare-și-ieșire). The consumer waits for the publication moment of the chosen renderer and serializations fallback access; the common port does not promise competitive access.

