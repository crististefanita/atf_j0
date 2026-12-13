<a id="test-kit---shared-library-owner-j0"></a>
<a id="test-kit--bibliotecă-comună-owner-j0"></a>
# Test Kit — bibliotecă comună, owner J0

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

<a id="kit-library-151--distribuție-unică-fără-surse-paralele"></a>

J0 răspunde de sursa, API-ul, testele native și pachetul Test Kit. Fiecare consumator instalează perechea JAR/POM verificată și își testează integrarea. [Contractul bibliotecii](../architecture/ATF_Test_Kit_Library.md)

<a id="kit-assertion-overloads--compatibilitatea-capturii-cu-aserțiunea-originală"></a>

[Contractul aserțiunilor](../../lib/README.TestKit.md#scope-și-integrare) descrie semantica JUnit, diagnosticul calculat la cerere și responsabilitatea adaptorului.

<a id="kit-acceptance-diagnostics-123--reuse-scope-preserve-causes"></a>
<a id="kit-acceptance-diagnostics-123--reutilizează-scope-ul-și-păstrează-cauzele"></a>

[Contractul Test Kit](../../atf-test-kit/README.md#scoped-launch-of-acceptance) · [Verificarea în release](../../release/test-kit-acceptance/README.md)

<a id="comparison-retention---coordination-with-reporting"></a>
<a id="retenția-comparațiilor--coordonare-cu-reporting"></a>
## Responsabilitatea capturii

[Contractul de captură Test Kit](../../atf-test-kit/README.md#optional-full-projection) arată cum primesc publicatorii UI valorile integrale redactate. Păstrarea valorilor API în `ValidationTable` rămâne un criteriu separat la consumator.

<a id="kit-phase-observation---facts-per-phase-independent-verdict"></a>
<a id="kit-phase-observation--fapte-pe-fază-verdict-independent"></a>

[Contractul observațiilor pe fază](../../atf-test-kit/README.md) deține faptele imuabile separate de aserțiuni și verdict; acceptanța specifică runnerului rămâne la consumer.

<a id="kit-concurrency-152---parallel-jupiter-qualification"></a>
<a id="kit-concurrency-152--calificare-jupiter-paralelă"></a>

[Contractul Test Kit](../../atf-test-kit/README.md#scoped-launch-of-acceptance) · [Verificarea în release](../../release/test-kit-acceptance/README.md)

<a id="kit-launch-plan---neutral-context-for-actual-selection"></a>
<a id="kit-launch-plan--context-neutru-pentru-selecția-reală"></a>

[Contractul selecției de lansare](../../atf-test-kit/README.md) definește contextul neutru și limitele sale; adopția aparține fiecărui consumer.

<a id="kit-source-admission"></a>
<a id="kit-source-admission--populated-and-explicit-governance-inputs"></a>
<a id="kit-source-admission--intrări-explicite-și-nevide-pentru-guvernanță"></a>

[Politica de admitere a surselor](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md) · [Verificarea în release](../../release/source-admission/README.md)
