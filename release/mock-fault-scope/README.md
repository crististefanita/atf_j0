# Mock fault scope

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Both Eventuate fixture families were exercised on the published Mock pair. They already share the same J2 transport for finite sequences. J2 owns the remaining differences in the scenario oracles.

| Behavior | Owner and observed contract |
|---|---|
| Matching and response | J0 Mock filters routes and builds the offline response. |
| Sequence, mismatch and exhaustion | J2 ScriptedApiTransport consumes only the expected route and delegates the response to Mock. |
| Terminal outcome | The API fixture drives timeout, cancellation, retry and the original exception. |
| Convergence | The convergence fixture drives clock, reads, snapshot and sink. |

- 36 terminal and 24 convergence reports exercise Extent and fallback. The oracles check failure identity, declared invocations and report mutations.
- 28 unit and component cases exercise terminal evidence, convergence evidence and the two owning scenarios.
- [Package and execution receipt](mock-scope-verification.json) · [Terminal matrix](terminal-native-acceptance.json) · [Convergence matrix](convergence-native-acceptance.json)

[Mock module contract](../../atf-mock/README.md) describes the reusable transport. Match the retained receipt to the native J2 output when reviewing the HTML reports.
