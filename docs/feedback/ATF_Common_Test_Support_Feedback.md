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

[Test Kit contract](../../atf-test-kit/README.md#scoped-launch-of-acceptance) · [Verification in release](../../release/test-kit-acceptance/README.md)

<a id="comparison-retention---coordination-with-reporting"></a>
<a id="retenția-comparațiilor--coordonare-cu-reporting"></a>
## Capture ownership

The [Test Kit capture contract](../../atf-test-kit/README.md#optional-full-projection) defines how UI publishers receive the complete redacted operands. API `ValidationTable` retention remains an independent consumer criterion.

<a id="kit-phase-observation---facts-per-phase-independent-verdict"></a>
<a id="kit-phase-observation--fapte-pe-fază-verdict-independent"></a>

[Phase observation contract](../../atf-test-kit/README.md) owns immutable facts separate from assertions and verdict; runner-specific acceptance remains with the consumer.

<a id="kit-concurrency-152---parallel-jupiter-qualification"></a>
<a id="kit-concurrency-152--calificare-jupiter-paralelă"></a>

[Test Kit contract](../../atf-test-kit/README.md#scoped-launch-of-acceptance) · [Verification in release](../../release/test-kit-acceptance/README.md)

<a id="kit-launch-plan---neutral-context-for-actual-selection"></a>
<a id="kit-launch-plan--context-neutru-pentru-selecția-reală"></a>

[Launch selection contract](../../atf-test-kit/README.md) defines the neutral context and its limits; adoption belongs to each consumer.

<a id="kit-source-admission"></a>
<a id="kit-source-admission--populated-and-explicit-governance-inputs"></a>
<a id="kit-source-admission--intrări-explicite-și-nevide-pentru-guvernanță"></a>

[Source admission policy](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md) · [Verification in release](../../release/source-admission/README.md)
