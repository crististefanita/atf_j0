<a id="source-admission-verification"></a>
<a id="verificarea-admiterii-surselor"></a>
# Source admission verification

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

`KIT-SOURCE-ADMISSION` qualifies the inputs used by the J0 source checks.

| Case | Expected verdict |
|---|---|
| Unknown project root | Refused by the native entry point |
| Java inventory empty, even when scripts exist | Refused by the source language check |
| Reporting harness contains only production or generated sources | Refused by the test source check |
| Authored sources restored | Accepted after the selected rules run |
| Binary consumer declares the harness external | Accepted under its declared deployment |

The [owner guide](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md) explains the policy. The [test-change record](../../docs/governance/ATF_Test_Changes_Baseline.md#source-admission-control) identifies the native selections and binds the passing and refused controls for each edition.

<a id="cross-run-receipt-admission"></a>
## Cross-run receipt admission

The producer run records a Surefire receipt from the original reports for acceptance and refusal. An independent review run restores the artifact by producer run ID and admits the exact reviewed change.

[Verification record](verification.json) · [Producer run](https://github.com/crististefanita/atf_j0/actions/runs/49635280928) · [Review run](https://github.com/crististefanita/atf_j0/actions/runs/49635679503)
