<a id="test-kit---shared-library-owner-j0"></a>
<a id="test-kit--bibliotecă-comună-owner-j0"></a>
# Test Kit — bibliotecă comună, owner J0

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

J0 deține codul, API-ul, testele native, împachetarea și feedback-ul Test Kit. J1–J7 păstrează integrarea și oracolele lor; consumă perechea verificată din lib, fără surse ori native Kit paralele. [Contractul bibliotecii](../architecture/ATF_Test_Kit_Library.md) descrie distribuția și acceptanțele distincte.

<a id="kit-library-151--distribuție-unică-fără-surse-paralele"></a>

[Contractul bibliotecii](../architecture/ATF_Test_Kit_Library.md) păstrează distribuția, scope-urile, ghidul local și acceptanțele independente. Codul, nativele și guvernanța implementării rămân în J0; consumerii verifică binarul și oracolele proprii.

<a id="kit-assertion-overloads--compatibilitatea-capturii-cu-aserțiunea-originală"></a>

[Contractul aserțiunilor](../../lib/README.TestKit.md#scope-și-integrare) păstrează semantica JUnit, diagnosticul lazy și scope-ul adaptorului; regresiile native aparțin J0.

<a id="kit-acceptance-diagnostics-123--reuse-scope-preserve-causes"></a>
<a id="kit-acceptance-diagnostics-123--reutilizează-scope-ul-și-păstrează-cauzele"></a>
## KIT-ACCEPTANCE-DIAGNOSTICS-123 — reutilizează scope-ul și păstrează cauzele

**P2 · Test Kit J0; launcherele și oracolele rămân la consumeri.** J2 SqlReportAcceptance afișează unele erori ca DefaultFailure; Eventuate repetă save/restore, iar J3 repetă scope-uri și poate pierde diagnosticul procesului eșuat. ScopedAcceptanceRun și FailureAwareCleanup sunt mecanismele existente; primul scopează o proprietate și colectează artifacte numai după return normal.

- [ ] Demonstrați două adaptoare concrete înainte de extindere: rezultat neutru cu cauza originală, număr de containere/teste, selecție explicită și referințe diagnostice limitate; restaurare exactă inclusiv la Error, publicare și colectare eșuate.
- [ ] Păstrați controale pentru zero teste, container eșuat, assertion așteptat, excepție neașteptată și sink diagnostic eșuat. Eroarea primară rămâne aceeași; capturarea și cleanup-ul sunt secundare.
- [ ] JUnit launching rămâne la adaptor; nu introduceți renderer, Kafka/JDBC, ASR, context global mutabil sau modul nou doar pentru reutilizarea unei bucle. BoundedProcess și CleanupRegistry rămân primitive de producție cu alte contracte.

<a id="comparison-retention---coordination-with-reporting"></a>
<a id="retenția-comparațiilor--coordonare-cu-reporting"></a>
## Retenția comparațiilor — coordonare cu Reporting

`RecordedAssertions` stochează proiecția limitată și primește un `AssertionValueDisplay` cu observer opțional pentru valorile `Projection` redactate integral. O eroare de captură păstrează cauza și verdictul pe fază. `ValidationTable` și politica de retenție a consumerului au criterii distincte.

- [ ] Coordonați [dovada integrală Reporting](reporting/ATF_Android_UI_Reporting_Feedback.md#report-ui-assertion-full-evidence-133--valori-lungi-capturate-înainte-de-preview): captură sigură înaintea trunchierii, limite integrale explicite, fără comparație dublă și fără modificarea preview-ului 240. Controlul negativ are preview-uri identice și un sufix diferit.

<a id="kit-phase-observation---facts-per-phase-independent-verdict"></a>
<a id="kit-phase-observation--fapte-pe-fază-verdict-independent"></a>

[Contractul observațiilor pe fază](../../atf-test-kit/README.md) deține faptele imuabile separate de aserțiuni și verdict; acceptanța specifică runnerului rămâne la consumer.

<a id="kit-concurrency-152---parallel-jupiter-qualification"></a>
<a id="kit-concurrency-152--calificare-jupiter-paralelă"></a>
## KIT-CONCURRENCY-152 — calificare Jupiter paralelă

**P2 · owner J0; adopție Android la J4.** Proba ScopedComponentAuditExtensionComponentTest dezactivează paralelismul Jupiter; controalele concurente ale primitivelor nu califică singure ciclul real. Criteriul este preluat din J4, fără declararea unei implementări noi.

- [ ] Clase și metode Jupiter concurente: creare/închidere o singură dată per owner, audit distinct per invocare, cauză originală păstrată la pregătire/publicare eșuată. Păstrați separat proprietarii clasă și suită.
- [ ] ScopedAcceptanceRun serializează numai apelurile sale; proba cu cititor extern concurent și eroare injectată trebuie să arate restaurarea și limita izolării proprietăților globale. Nu promiteți izolare globală printr-un monitor local.


<a id="kit-launch-plan---neutral-context-for-actual-selection"></a>
<a id="kit-launch-plan--context-neutru-pentru-selecția-reală"></a>

[Contractul selecției de lansare](../../atf-test-kit/README.md) definește contextul neutru și limitele sale; adopția aparține fiecărui consumer.

## KIT-SOURCE-ADMISSION — intrări explicite și nevide pentru guvernanță

**Stare:** deschis. **Responsabili:** apelanții nativi ai guvernanței surselor.

- Revizia sursei a găsit un mecanism de rezervă pentru localizarea proiectului și apelanți care pot admite un inventar obligatoriu gol. Reproduce selecția producătorului înainte de a declara calificarea.
- Închide după ce rădăcinile greșite și intrările obligatorii goale sunt respinse, modulele omise legitim rămân explicit în afara domeniului, iar probele native de refuz și remediere protejează admiterea.

[Domeniul apelanților](../../atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java) · [Controlul lizibilității](../../atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java)
