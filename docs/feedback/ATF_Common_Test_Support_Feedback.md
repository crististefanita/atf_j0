<a id="test-kit---shared-library-owner-j0"></a>
<a id="test-kit--bibliotecă-comună-owner-j0"></a>
# Test Kit - shared library, owner J0

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

<a id="kit-library-151--distribuție-unică-fără-surse-paralele"></a>

J0 owns the Test Kit source, API, native tests and package. Each consumer installs the verified JAR/POM pair and tests its own integration. [Library contract](../architecture/ATF_Test_Kit_Library.md)

<a id="kit-assertion-overloads--compatibilitatea-capturii-cu-aserțiunea-originală"></a>

[Assertion contract](../../lib/README.TestKit.md#scope-și-integrare) covers JUnit semantics, deferred diagnostics and adapter responsibilities.

<a id="kit-acceptance-diagnostics-123--reuse-scope-preserve-causes"></a>
<a id="kit-acceptance-diagnostics-123--reutilizează-scope-ul-și-păstrează-cauzele"></a>
## KIT-ACCEPTANCE-DIAGNOSTICS-123 — reuse scope, preserve causes

**P2 · Test Kit J0.** Consumers own test launchers and expected results. J2 `SqlReportAcceptance` can report a generic `DefaultFailure`. Eventuate repeats configuration save and restore. J3 repeats launch scope handling and can lose the failed process's diagnostic. `ScopedAcceptanceRun` restores the previous property value even when execution fails and collects artifacts after a successful callback. `FailureAwareCleanup` preserves the primary cause during cleanup.

- [ ] Qualify two adapters before extending the API. Check that the neutral result preserves the original cause, container and test counts, explicit selection and bounded diagnostic references. Verify restoration after `Error`, failed publication and failed collection.
- [ ] Cover zero tests, a failed container, an expected assertion failure, an unexpected exception and a failed diagnostic sink. Preserve the primary error and record capture and cleanup errors as suppressed exceptions.
- [ ] Keep JUnit launching in each adapter. Reuse the existing lifecycle primitives within their current scope. Rendering, Kafka, JDBC and ASR stay with their owners. `BoundedProcess` and `CleanupRegistry` retain their own production contracts.

<a id="comparison-retention---coordination-with-reporting"></a>
<a id="retenția-comparațiilor--coordonare-cu-reporting"></a>
## Capture ownership

The [Test Kit capture contract](../../atf-test-kit/README.md#optional-full-projection) defines how UI publishers receive the complete redacted operands. API `ValidationTable` retention remains an independent consumer criterion.

<a id="kit-phase-observation---facts-per-phase-independent-verdict"></a>
<a id="kit-phase-observation--fapte-pe-fază-verdict-independent"></a>

[Phase observation contract](../../atf-test-kit/README.md) owns immutable facts separate from assertions and verdict; runner-specific acceptance remains with the consumer.

<a id="kit-concurrency-152---parallel-jupiter-qualification"></a>
<a id="kit-concurrency-152--calificare-jupiter-paralelă"></a>
## KIT-CONCURRENCY-152 - parallel Jupiter qualification

**P2 · J0 owns qualification. J4 owns Android adoption.** `ScopedComponentAuditExtensionComponentTest` disables Jupiter parallel execution. Qualify the extension with parallel classes and methods as well as the existing tests of the individual primitives.

- [ ] Verify that each owner creates and closes resources once. Keep a separate audit per invocation and preserve the original cause when preparation or publication fails. Check class and suite ownership separately.
- [ ] Run `ScopedAcceptanceRun` with a concurrent external reader and an injected error. Verify restoration and show when the temporary JVM property is visible outside cooperating calls.


<a id="kit-launch-plan---neutral-context-for-actual-selection"></a>
<a id="kit-launch-plan--context-neutru-pentru-selecția-reală"></a>

[Launch selection contract](../../atf-test-kit/README.md) defines the neutral context and its limits; adoption belongs to each consumer.

<a id="kit-source-admission"></a>
<a id="kit-source-admission--populated-and-explicit-governance-inputs"></a>
<a id="kit-source-admission--intrări-explicite-și-nevide-pentru-guvernanță"></a>

[Source admission policy](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md) · [Verification in release](../../release/source-admission/README.md)

<details>
<summary><strong>Parallel acceptance checks</strong></summary>

```yaml
testChanges:
  - id: KIT-PARALLEL-ACCEPTANCE-EN
    status: ACTIVE
    base: 79d7b14077e0fc9862f0b5efe9e6417fee34d097
    expires: 2027-01-05
    reason: Qualify parallel class and suite ownership and verify scoped restoration after an injected error.
    proof: 'mvn -B -ntp -pl atf-test-kit,atf-tests -am -Dtest=ScopedComponentAuditExtensionComponentTest,ScopedAcceptanceRunTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
      - atf-test-kit/src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java
  - id: KIT-PARALLEL-ACCEPTANCE-RO
    status: ACTIVE
    base: d12af7162520126bd215f650599863bd7325bfc2
    expires: 2027-01-05
    reason: Qualify parallel class and suite ownership and verify scoped restoration after an injected error.
    proof: 'mvn -B -ntp -pl atf-test-kit,atf-tests -am -Dtest=ScopedComponentAuditExtensionComponentTest,ScopedAcceptanceRunTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-kit/src/test/java/atf/testkit/assertions/ScopedComponentAuditExtensionComponentTest.java
      - atf-test-kit/src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java
```

</details>
