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
## KIT-ACCEPTANCE-DIAGNOSTICS-123 — reutilizează scope-ul și păstrează cauzele

**P2 · Test Kit J0.** Consumatorii răspund de lansarea testelor și de rezultatele așteptate. În J2, `SqlReportAcceptance` poate raporta eroarea generică `DefaultFailure`. Eventuate repetă salvarea și restaurarea configurației. J3 repetă gestionarea contextului de lansare și poate pierde diagnosticul procesului eșuat. `ScopedAcceptanceRun` restaurează valoarea anterioară a proprietății și la eșec. Colectarea artefactelor urmează după o execuție reușită. `FailureAwareCleanup` păstrează cauza principală în timpul curățării.

- [ ] Califică două adaptoare înainte de a extinde API-ul. Verifică dacă rezultatul neutru păstrează cauza inițială, numărul de containere și teste, selecția explicită și referințele de diagnostic limitate. Verifică restaurarea după `Error`, publicare eșuată și colectare eșuată.
- [ ] Acoperă rularea cu zero teste, un container eșuat, eșecul așteptat al unei aserțiuni, o excepție neașteptată și scrierea eșuată a diagnosticului. Păstrează eroarea principală și atașează erorile de captură și curățare ca excepții suprimate.
- [ ] Păstrează lansarea JUnit în fiecare adaptor. Reutilizează mecanismele ciclului de viață în domeniul lor actual. Randarea, Kafka, JDBC și ASR rămân la responsabilii lor. `BoundedProcess` și `CleanupRegistry` își păstrează propriile contracte de producție.

<a id="comparison-retention---coordination-with-reporting"></a>
<a id="retenția-comparațiilor--coordonare-cu-reporting"></a>
## Responsabilitatea capturii

[Contractul de captură Test Kit](../../atf-test-kit/README.md#optional-full-projection) arată cum primesc publicatorii UI valorile integrale redactate. Păstrarea valorilor API în `ValidationTable` rămâne un criteriu separat la consumator.

<a id="kit-phase-observation---facts-per-phase-independent-verdict"></a>
<a id="kit-phase-observation--fapte-pe-fază-verdict-independent"></a>

[Contractul observațiilor pe fază](../../atf-test-kit/README.md) deține faptele imuabile separate de aserțiuni și verdict; acceptanța specifică runnerului rămâne la consumer.

<a id="kit-concurrency-152---parallel-jupiter-qualification"></a>
<a id="kit-concurrency-152--calificare-jupiter-paralelă"></a>
## KIT-CONCURRENCY-152 — calificare Jupiter paralelă

**P2 · J0 răspunde de calificare. J4 răspunde de adopția Android.** `ScopedComponentAuditExtensionComponentTest` dezactivează execuția paralelă în Jupiter. Califică extensia cu clase și metode paralele, pe lângă testele existente pentru mecanismele individuale.

- [ ] Verifică dacă fiecare responsabil creează și închide resursele o singură dată. Păstrează auditul separat pentru fiecare invocare și cauza inițială dacă pregătirea sau publicarea eșuează. Verifică separat responsabilitățile clasei și suitei.
- [ ] Rulează `ScopedAcceptanceRun` cu un cititor extern concurent și o eroare injectată. Verifică restaurarea și arată când proprietatea temporară a JVM este vizibilă în afara apelurilor care cooperează.


<a id="kit-launch-plan---neutral-context-for-actual-selection"></a>
<a id="kit-launch-plan--context-neutru-pentru-selecția-reală"></a>

[Contractul selecției de lansare](../../atf-test-kit/README.md) definește contextul neutru și limitele sale; adopția aparține fiecărui consumer.

## KIT-SOURCE-ADMISSION — intrări explicite și nevide pentru guvernanță

**Stare:** deschis. **Responsabili:** apelanții nativi ai guvernanței surselor.

- Revizia sursei a găsit un mecanism de rezervă pentru localizarea proiectului și apelanți care pot admite un inventar obligatoriu gol. Reproduce selecția producătorului înainte de a declara calificarea.
- Închide după ce rădăcinile greșite și intrările obligatorii goale sunt respinse, modulele omise legitim rămân explicit în afara domeniului, iar probele native de refuz și remediere protejează admiterea.

[Domeniul apelanților](../../atf-tests/src/test/java/atf/api/tests/governance/AtfGovernanceTestSupport.java) · [Controlul lizibilității](../../atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java)

<details>
<summary><strong>Controalele de admitere a surselor</strong></summary>

```yaml
testChanges:
  - id: KIT-SOURCE-ADMISSION-EN
    status: ACTIVE
    base: d9f02f1b9d4f164d1b767bdab88cca2cdd088406
    expires: 2027-01-05
    reason: Require authored Java and declared Reporting test sources before native source review.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AtfSourceReadabilityGovernanceTest,ProjectSourceScopeGovernanceTest,SourceLanguageGovernanceTest,ReportingHarnessOwnershipTest,GovernanceDeploymentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/source/ProjectSourceScopeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
  - id: KIT-SOURCE-ADMISSION-RO
    status: ACTIVE
    base: f3927670f1a5178f4bba94851331fc598afbac23
    expires: 2027-01-05
    reason: Require authored Java and declared Reporting test sources before native source review.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AtfSourceReadabilityGovernanceTest,ProjectSourceScopeGovernanceTest,SourceLanguageGovernanceTest,ReportingHarnessOwnershipTest,GovernanceDeploymentTest,DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/layers/AtfJavaSourceInventory.java
      - atf-tests/src/test/java/atf/api/tests/governance/library/README.md
      - atf-tests/src/test/java/atf/api/tests/governance/source/ProjectSourceScopeGovernanceTest.java
      - atf-tests/src/test/java/atf/api/tests/governance/source/SourceLanguageGovernanceTest.java
```

</details>
