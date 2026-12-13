<a id="test-kit-acceptance-and-parallel-ownership"></a>
<a id="acceptanța-test-kit-și-responsabilitățile-în-paralel"></a>
# Test Kit acceptance and parallel ownership

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

| Probe | Acceptance criterion |
|---|---|
| Shop | Preserve empty selections, container failures and the original assertion when publication fails. |
| AutoEx | Restore configuration when collection fails and retain the original error with its diagnostic. |
| Parallel Jupiter | Close each class or suite resource once and retain each invocation's audit. |
| External property reader | Observe the temporary value and verify restoration after an injected error. |

The [verification record](verification.json) identifies the native results. The [Test Kit contract](../../atf-test-kit/README.md#scoped-launch-of-acceptance) describes the scope and ownership rules.

[Admission checks for both editions](../../docs/governance/ATF_Test_Changes_Baseline.md#test-kit-parallel-acceptance-control)
