<a id="console-and-mock--library-ownership"></a>
<a id="console-și-mock--ownership-ul-bibliotecilor"></a>
# Console and Mock feedback

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="delivered-ownership-contract"></a>
<a id="contractul-de-ownership-livrat"></a>
## At a glance

J0 owns the shared source and native tests. Start with the [Console guide](../../../atf-console/README.md) or the [Mock guide](../../../atf-mock/README.md) for the current contracts.

<a id="mock-fault-script-111--compare-the-two-existing-failure-fixtures-before-extracting"></a>
<a id="mock-fault-script-111--comparați-cele-două-fixture-uri-de-eșec-existente-înaintea-extracției"></a>
## MOCK-FAULT-SCRIPT-111 — shared failure fixture behavior

**78/100 · Mock.** J2’s TerminalFailureFixtures and ConvergenceFailureFixtures repeat finite transport sequencing, dispatch counting and exceptional completion. Compare their requirements before extracting a shared primitive.

- If the behavior is shared, keep an immutable plan, invocation-local state and a fresh exception per execution. Distinguish dispatched attempts, matched routes and completed responses.
- Preserve method, MIME, authentication, query, JSON and numeric matching, strict order and exhaustion failure. Verify original causes, suppressed failures and failing sinks.
- Close with native contract probes and both J2 matrices on the physical JAR. J2 owns its SQL, saga and OrderContract oracles.
