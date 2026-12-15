<a id="atf-reporting-model---immeasurable-facts-and-common-projections"></a>
<a id="atf-reporting-model--fapte-imutabile-și-proiecții-comune"></a>
# ATF Reporting model — immutable facts and shared views

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

This package models execution facts and evidence. The semantic recorder and fallback document collect observations into immutable snapshots for rendering.

[Atlas](../README.md) · [API and adapters](../api/README.md) · [Typed contracts](../contract/AtfReportPorts.java)

| Model or mechanism | Source | Essential context |
|---|---|---|
| Observed HTTP exchange | [ReportExecutionEvidence](ReportExecutionEvidence.java) | Response availability, timing, diagnostic traces and terminal cause remain distinct. |
| tree fallback immutable | [ReportExecutionModel](ReportExecutionModel.java) | population from which all views are obtained |
| secondary projections | [ReportExecutionProjections](projection/ReportExecutionProjections.java) | Overview, Categories and Fails of the same population |
| joint snapshot | [AtfReportSemanticSnapshot](../semantic/AtfReportSemanticSnapshot.java) | renderer-neutral equality without HTML / CSS |
| Semantic construction | [recorder](../semantic/AtfReportSemanticRecorder.java), [state](../semantic/AtfReportSemanticState.java) | Envelope mutation and immutable snapshot |
| durations | [timing](timing) | measured durations and availability, separately from publication |

<a id="identity-status-and-availability"></a>
<a id="identitate-status-și-disponibilitate"></a>
## Identity, status and availability

- Class and scenario IDs tie each result to its owner. Titles and previews are display values.
- Rendering reconciles the caller status with its evidence according to the Reporting contract. Comparison results are already evaluated.
- A response-free exchange keeps its response unavailable and uses the caller’s verdict or evaluated assertions. A missing duration remains unavailable.
- Overview counts PASS and WARNING as pass-like. WARNING stays visible on its own and is excluded from Fails.
- [ReportExecutionFailure](diagnostic/ReportExecutionFailure.java) represents the transport cause. Failure indexing follows the request verdict.

<details>
<summary><strong>Types easily confused</strong></summary>

- `ReportJsonBody` maintains direction and format; historical name JSON no
  It restricts all courts to the `application/json` replies.
- `ReportScreenshot` carries a payload Base64. PNG signature check
  is not a browser catch and does not prove that image corresponds to the business moment.
- Semantic model and execution model are read models; internal status
  The mutable is not exposed to be altered by a view.
- A time field absent is not measured zero. Lifecycline timings and
  the amount of the evidence has different sources and meanings.

</details>

<a id="verification"></a>
<a id="verificare"></a>
## Verification

[AtfReportSemanticSnapshotTest](../../../../../../../atf-reporting-tests/src/test/java/atf/reporting/semantic/AtfReportSemanticSnapshotTest.java) compares renderers' populations; [ReportingStandaloneVerdictComponentTest](../../../../../test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java) maintains local verdict, and [ReportTransportTimingTest](../../../../../../../atf-reporting-tests/src/test/java/atf/reporting/api/timing/ReportTransportTimingTest.java) checks the availability of durations.

The samples are related from [plugin](../../../../../../README.md#verificare-rapidă) and [Reporting Tests](../../../../../../../atf-reporting-tests/README.md).

The terminal input contract and Extent / fallback sample are at [unanswered execution owner](../../../../../../README.md#execuție-api-terminată-fără-răspuns).
