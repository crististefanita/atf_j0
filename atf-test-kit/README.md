# ATF Test Kit

`atf-test-kit` oferă clasificare JUnit, lifecycle și comparații neutre. J0 deține codul și testele native. Fiecare proiect consumator declară și verifică perechea JAR/POM selectată.

Consumatorii dețin execuția, oracolele de business și publicarea. Kit se folosește în scope `test`; suportul de test din main necesită `compile` justificat, iar Console păstrează `optional compile`. [Contractul bibliotecii](../docs/architecture/ATF_Test_Kit_Library.md) definește distribuirea și acceptanța independentă.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

**Trasee rapide:** [Layer și ownership](#clasificare) · [Assert auditabil](#comparații-junit-cu-dovadă-neutră) · [Scope Maven](#dependențe) · [Probă locală](#verificare-rapidă)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    ModuleTests[teste module] -->|declară| Kit[atf-test-kit]
    Kit -->|clasifică| Levels[straturi de testare]
    Kit -. nu intră .-> Production[runtime business]
```

<details>
<summary><strong>Legendă — contractul transversal al testelor</strong></summary>

- Adnotările declară patru niveluri executabile: unit, componentă, integrare și E2E. Suportul este cod auxiliar.
- Kit rezolvă declarațiile fără resurse, execuție de business sau randare de rapoarte.
- Muchia punctată exclude Kit din runtime-ul de business. Adaptorul JUnit Console folosește `optional compile` fără propagare tranzitivă implicită; [arhitectura](../docs/architecture/ATF_Architecture.md#harta-modulelor-platformă-și-consumatori) și POM-ul său definesc excepția.

</details>

| Conține | Nu conține | Gate |
|---|---|---|
| adnotări de nivel/canal/console/output/setup/docs/UI evidence, resolvere neutre | renderer, mock, browser | teste Test Kit; clasificarea globală în `atf-tests` |
| comparații JUnit și fapte de observație scoped pe fază | verdict derivat din facts, reguli business, publicare Extent | teste Test Kit; adaptori la ownerul consumerului |
| clasificare test | business flow | fiecare clasă are un singur nivel |
| reguli transversale | business runtime dependency | fail-closed la drift |

<a id="real-junit-launch-plan"></a>
<a id="planul-real-al-lansării-junit"></a>
## Planul real al lansării JUnit

Pachetul `atf.testkit.launch` observă sesiunea launcherului prin SPI-ul public `LauncherSessionListener`. Nu execută teste și nu deschide resurse consumer. `TestLaunchContext.capture(context)` returnează un `Optional<TestLaunchSnapshot>` imuabil pentru invocarea curentă: selectorii cererii, inventarul filtrat din `TestPlan`, numărul descoperit inițial și înregistrările dinamice la captură.

- Asocierea cererii folosește identitatea configurației planului; o cerere
  străină sau indisponibilă nu înlocuiește proveniența planului executat.
- Suitele transmit contextul exterior numai descendenților reali. Lansările
  independente, repetate și concurente își păstrează scope-ul și cleanup-ul.
- Numărul descoperit include teste dezactivate și exclude înregistrările
  dinamice ulterioare; nu reprezintă numărul de teste trecute sau executate.
- Dacă observerul SPI este dezactivat, captura este absentă. Pentru un plan
  descoperit într-o altă sesiune, inventarul și numărul rămân disponibile, iar proveniența selectorilor spune explicit că cererea nu este disponibilă.
- Dependența `junit-platform-launcher` este opțională; consumerul care lansează
  testele o furnizează. Biblioteca nu depinde de Reporting, UI sau consumeri.

`TestLaunchPlanComponentTest` probează selecții directe și filtrate, scope-uri imbricate/concurente, planuri executate ulterior, teste dezactivate, înregistrări dinamice și absența punții.

<a id="classification"></a>
<a id="clasificare"></a>
## Clasificare

Fiecare clasă executabilă declară exact un nivel:

```text
@AtfUnitTest        → @Tag("unit")
@AtfComponentTest   → @Tag("component")
@AtfIntegrationTest → @Tag("integration")
@AtfE2eTest         → @Tag("e2e")
```

<a id="what-checks-governance"></a>
<a id="ce-verifică-guvernanța"></a>
### Ce verifică guvernanța

- `AtfTestLayerArchitectureTest`, din `atf-tests` și suita whole-ATF, folosește
  inventarul comun `AtfJavaSourceInventory`: rădăcina Maven implicită sau `testSourceDirectory` declarat în POM, inclusiv layout-ul `src/test` Shop;
- verifică adnotarea, package-ul, importurile interzise și izolarea `support`;
- rezolvă din surse și adnotările compuse, prin import sau același package,
  inclusiv compoziția imbricată; ciclurile nu inventează un nivel;
- regula este fail-closed: o clasă fără nivel sau cu mai multe niveluri oprește
  build-ul, inclusiv când nivelurile provin din adnotări compuse.
- Nivelul aparține clasei executabile, nu numelui fișierului sau profilului
  raportului; fixture-urile de meta-adnotări sunt separate de ownerul executabil.
- Probele Reporting care folosesc direct Playwright rămân la ownerul component UI,
  în `atf.ui.tests.extent.component`; un contract API randat nu justifică o excepție.

<a id="composition-checks"></a>
<a id="verificări-de-compoziție"></a>
### Verificări de compoziție

- `AtfModuleTest`/`AtfModuleTestCondition` rămân specifice suitei
  `atf-reporting-tests`, în `atf.reporting.test`;
- un modul lipsă poate produce `SKIPPED` prin gate-ul dedicat;
- kit-ul nu introduce o booleană UI paralelă.

<a id="infrastructure-annotations-implemented"></a>
<a id="adnotări-de-infrastructură-implementate"></a>
### Adnotări de infrastructură implementate

| Pachet | API | Aplicare |
|---|---|---|
| `atf.testkit.channel` | `AtfTestChannel`, `TestChannelPlan`, resolver | canal UI/API/UI_API, separat de tag-ul JUnit al nivelului |
| `atf.testkit` + `.console` | `AtfConsoleMessages`, `AtfConsoleMessagePolicyResolver` | politică typed de consolă; `atf-console` o aplică fără sink/formatter duplicat |
| `atf.testkit.reporting` | `AtfReportPath`, `AtfReportPathPolicyResolver` | opt-in separat pentru calea raportului publicat |
| `atf.testkit.output` | adnotările de director și `ReportOutputDirectory` | ancoră UI prin adnotare sau path project-relative validat pentru un artifact |
| `atf.testkit.setup.api` | `ApiScenarioSetup`, `ApiTestRef` | declarații; catalogul și executarea rămân la consumator |
| `atf.testkit.documentation` | `DocumentationTarget`, ghiduri pe JAR | selecție și compilare izolată; oracole la owner |
| `atf.testkit.evidence` | `AtfUiEvidence`, `AtfUiEvidencePlan`, `AtfUiEvidenceResolver` și enum-urile axelor | rezolvă independent flow-ul, capturile și detaliile acțiunilor; adaptorii consumer le mapează în profilul Reporting |
| `atf.testkit.lifecycle` | `TestRunInitialization`, `CloseOnceResource`, `ArmedCleanup`, `FailureAwareCleanup`, `FailureEvidenceCleanup`, `AtfE2eActivationPolicy`, `ScopedAcceptanceRun` | achiziție/rollback, cleanup, activare E2E și lansare scoped; fără API UI/Reporting |
| `atf.testkit.scope` | `TestRunScope`, `ScopedTestValue<T>`, `ScopedTestResource<T>` | ownership explicit în Store-ul JUnit, fără cache static sau resurse UI |
| `atf.testkit.assertions` | fațadă/recorder, display injectat și protocol componentă | comparații JUnit cu dovadă neutră pe faze și invocări; fără renderer sau reguli business |
| `atf.testkit.timing` | `InvocationTimer` | intervale monotone per owner, snapshot imutabil și acumulare fără renderer sau JUnit |
| `atf.testkit.recovery` | `AtfUiRecovery`, plan și resolver | restricție per invocare pentru politica BE; fără YAML, browser sau renderer |
| `atf.testkit.governance` | `AtfSourceLanguageScanner` | guard lexical determinist Java/JS pentru identificatori, comentarii și diagnostice recunoscute; fără inventar de fișiere sau politică de proiect |

Scannerul oferă verificarea lexicală; fiecare consumer deține inventarul și gate-ul.

- Diagnosticul indică fișierul, linia, construcția și tokenul găsit.
- Textele UI localizate și valorile obișnuite din fixture-uri sunt excluse.
- Mesajele de excepție, log, consolă și aserțiune JUnit sunt inspectate.
- Lexiconul românesc revizuit este un guard cu precizie ridicată, nu un clasificator general de engleză.

`atf.testkit.lifecycle` este un pachet al modulului existent `atf-test-kit`, nu un modul nou. Nu introduce dependențe către UI sau Reporting.

| Contract | Comportament și probă |
|---|---|
| Inițializare | `TestRunInitialization.create(...)` primește factory-uri pentru resursă → scenariu → fază → run; la eșec execută callback-urile inverse pentru handle-urile returnate. `TestRunInitializationTest` verifică succesul, fiecare punct de eșec, `Error` și erorile `suppressed`. |
| Închidere unică | `CloseOnceResource` păstrează handle-ul și încearcă close o singură dată, inclusiv dacă acesta eșuează; `closeAfter(primary)` păstrează cauza inițială fără self-suppression. |
| Compensare | `ArmedCleanup.arm()` se apelează înainte de mutație; succesul dezarmează, iar eșecul păstrează posibilitatea unui retry explicit. Nu reprezintă cleanup automat retry și nu știe ce este un cont. |
| Cleanup | `FailureAwareCleanup` încearcă toate etapele, păstrează prima eroare și atașează restul ca `suppressed`; resursele se închid invers. |
| Failure evidence | `FailureEvidenceCleanup` capturează înaintea cleanup-ului care poate schimba pagina; consumerul deține callback-urile. Ambele primitive sunt probate în `FailureAwareCleanupTest`. |
| Activare | `AtfE2eActivationPolicy`: override JVM → opt-in configurat → fallback IDE → dezactivare; extensiile citesc semnalele, iar `AtfE2eActivationPolicyTest` verifică precedența și respingerea valorilor invalide. |
| Acceptanță scoped | `ScopedAcceptanceRun` aplică override-ul numai callback-ului sincron, restaurează valoarea anterioară inclusiv la `Error`, apoi colectează fișierele selectate de caller; `ScopedAcceptanceRunTest` probează cauza identică, filtrul și eroarea colectării. |
| Integrare | Guvernanța whole-ATF verifică limitele Shop/AutoEx; kit-ul nu citește YAML și nu pornește browserul. |

- API, precedență și probe: [adnotările de infrastructură](../docs/practices/ATF_Test_Infrastructure_Annotations.md).
- Verificarea manuală IntelliJ pentru output project-relative:
  [ghidul suitei Extent](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md#rulare-directă-din-intellij).

<a id="scoped-launch-of-acceptance"></a>
<a id="lansarea-scoped-a-acceptanței"></a>
### Lansarea scoped a acceptanței

[ScopedAcceptanceRun](src/main/java/atf/testkit/lifecycle/ScopedAcceptanceRun.java) aplică o setare temporară JVM pe durata unui apel sincron. Restaurează valoarea anterioară înainte de a colecta fișierele selectate.

| Domeniu | Responsabilitate |
|---|---|
| Adaptor JUnit | Shop și AutoEx selectează testele, furnizează configurația și verifică rezultatele de business. |
| Eșec și dovezi | Fiecare adaptor păstrează selecția, numărul de containere și teste și rapoartele finalizate din directorul rulării. O eroare ulterioară de colectare sau publicare rămâne atașată cauzei inițiale. |
| Clasă în paralel | Testele clasei partajează o resursă. Fiecare invocare publică propriul audit. |
| Suită în paralel | Testele din clasele selectate partajează o resursă. Fiecare invocare publică propriul audit. |
| Setare JVM | Apelurile care folosesc același mecanism se execută pe rând. Alți cititori din JVM pot vedea valoarea temporară pe durata apelului. |

[Teste pentru domeniul apelului și restaurare](src/test/java/atf/testkit/lifecycle/ScopedAcceptanceRunTest.java)

<a id="neutral-declaration-for-recovery-be"></a>
<a id="declarația-neutră-pentru-recuperare-be"></a>
### Declarația neutră pentru recuperare BE

`atf.testkit.recovery.AtfUiRecovery` și resolverul ei nu cunosc YAML, Playwright, operații business sau renderer. Extensia consumerului rezolvă planul per invocare înaintea resurselor, apoi restrânge politica UI încărcată din YAML.

| Mod | Efect |
|---|---|
| CONFIGURED | păstrează plafoanele și allowlist-ul YAML |
| DISABLED | interzice recuperarea pentru owner |
| READ_ONLY | declară intenția; YAML OFF rămâne OFF |

Clasa cea mai apropiată cu declarație directă sau compusă stabilește baza. Metoda poate restrânge; READ_ONLY nu redeschide o clasă DISABLED, iar CONFIGURED pe metodă păstrează restricția clasei.

Un CONFIGURED explicit pe clasa apropiată reia baza YAML în locul clasei părinte. Conflictele READ_ONLY/DISABLED la același nivel sunt respinse; ciclurile meta-adnotărilor nu inventează o politică.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Class["Clasă apropiată + compoziție"] -->|stabilește baza| Plan["Plan per invocare"]
    Method["Metodă"] -->|restrânge| Plan
    Plan -->|limitează| Runtime["Politica YAML a consumerului"]
```

<details>
<summary><strong>Legendă — declarație fără resurse</strong></summary>

- `AtfUiRecoveryResolver.resolve(owner, method)` întoarce mod și sursă;
  nu deschide browserul și nu extinde bugete sau operații.
- Metoda moștenită folosește declarația metodei efective; un Method străin
  ownerului este respins.
- `AtfUiRecoveryResolverTest` probează precedența, compoziția, conflictele și
  izolarea rezolvărilor paralele.

</details>

Contractul runtime este la [UI](../atf-ui/README.md#recuperare-be-prin-observație-pasivă); exemplele sunt în [ghidul adnotărilor](../docs/practices/ATF_Test_Infrastructure_Annotations.md#recuperare-be-declarată).

<a id="comparison-junit-with-neutral-evidence"></a>
<a id="comparații-junit-cu-dovadă-neutră"></a>
### Comparații JUnit cu dovadă neutră

`AuditedAssertions` și `RecordedAssertions`, în `src/main/java`, deleagă o singură dată comparația JUnit. Rândul `Check(name, expected, actual, passed)` este păstrat înainte ca eroarea originală să ajungă la apelant; preview-ul nu decide verdictul.

`RecordedAssertions.observe(ComponentAuditObservation)` înregistrează fapte typed pentru faza curentă, separat de lista `Check` și de coverage-ul cerut. Un fact singur nu satisface cerința de assertion a `ComponentAssertionAudit`; adaptorul consumerului decide cum îl mapează în `ReportObservation`, iar Kit-ul nu importă Reporting și nu publică un renderer.

- `AssertionValueDisplay` primește politica de redactare a consumerului și o
  aplică pe textul complet, apoi limitează afișarea la 240 de caractere inclusiv `…` implicit. Limita pozitivă este configurabilă, iar expandarea nu o anulează.
- Adaptorul consumerului primește bugetul efectiv de la ownerul raportului,
  înaintea colectării; Kit nu citește YAML și nu depinde de Reporting. [Contractul Reporting](../atf-reporting/README.md#proiecția-sigură-a-aserțiunilor) definește configurarea și valoarea afișată în System.
- Proiecția defectă folosește `<display unavailable>`; nu reapelăm `toString()`
  în handler și nu înlocuim eroarea originală a comparației. Mesajele JUnit furnizate leneș rămân leneșe.
- `assertThrows` și `assertDoesNotThrow` suprimă verificările interne atât ale
  fațadei, cât și ale recorderului explicit; raportul păstrează verificarea așteptării, nu un FAIL business artificial.
- Un recorder creat explicit în scope alimentează și colectorul invocării;
  fiecare colector își aplică propria politică de afișare pe valoarea integrală. `checks()` returnează snapshot-uri imutabile.

`ComponentAuditExtension` implementează protocolul JUnit comun, iar `ComponentAuditAdapter` permite compoziția cu factory-ul consumerului. `ComponentAssertionAudit` deține numai faze, comparații și politica rezultatului.

| Caz | Contract |
|---|---|
| `@BeforeEach` / metoda testului / `@AfterEach` | recorder distinct în `SETUP` / `TEST BODY` / `TEARDOWN`; moștenirea și invocările template păstrează izolarea |
| FAIL capturat printr-un `catch` simplu | eroarea auditată neconsumată este propagată la final; JUnit și raportul rămân FAIL |
| Handler JUnit care înghite o excepție | eroarea capturată la ieșirea callback-ului rămâne FAIL; un abort rămâne SKIP, iar traducerea unei erori în abort nu ascunde eroarea inițială |
| PASS fără verificări evaluate | guard explicit; nu se inventează rânduri |
| assumption respinsă | rezultat `ABORTED`, proiectat de consumer ca SKIP cu motiv real |
| eșec de publicare/close | toate etapele sunt încercate; cauza inițială rămâne primară și celelalte sunt `suppressed` |

Factory-ul și mapping-ul sunt ale consumerului; Kit nu importă Reporting, Validation, Core sau Playwright și nu alege pași ori capturi.

- `ComponentAuditExtension.scoped(...)` partajează numai resursa de publicare;
  colectorul, fazele și publication-ul rămân per invocare.
- Erorile `@BeforeAll` / `@AfterAll` primesc diagnostic de clasă, fără comparații inventate.

`AssertionProjectionTest` și `ComponentAuditExtensionComponentTest` probează aceste limite; Extent/fallback sunt verificate în Reporting Tests.

<a id="time-of-execution-by-component-phases"></a>
<a id="timpul-execuției-pe-faze-componente"></a>
### Timpul execuției pe faze componente

`InvocationTimer`, în `src/main/java/atf/testkit/timing`, măsoară intervale monotone în nanosecunde. `ComponentAuditExtension` înconjoară fiecare callback JUnit executat; `PhaseResult.timing()` transportă snapshot-ul imutabil și numărul intervalelor. Mai multe metode moștenite din aceeași fază se cumulează fără golurile dintre ele.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Invoke["Callback"] -->|măsoară| Timer["Timer"]
    Timer -->|îngheață| Snapshot["Timing"]
    Snapshot -->|transportă neutru| Result["PhaseResult"]
    Result -->|după execuție| Publisher["Publisher"]
    Invoke -->|păstrează eroarea| Result
    Handler["Handler"] -->|nu șterge captura| Result
```

<details>
<summary><strong>Legendă — interval măsurat și limite</strong></summary>

- Sunt măsurate `@BeforeEach`, metoda simplă/template și `@AfterEach`, inclusiv
  ieșirile FAIL/SKIP; un callback neexecutat nu produce durată.
- Achiziția resursei, crearea instanței, rezolvarea parametrilor și
  publicarea/închiderea raportului sunt în afara intervalului.
- Intervalul înconjoară `Invocation.proceed()`; include eventualii interceptori
  interiori. Callback-urile de extensie din afara acestui apel sunt excluse.
- `@BeforeAll` / `@AfterAll` alimentează timing-ul diagnosticului când eșuează;
  fixture-urile de clasă reușite nu sunt distribuite artificial între scenarii.
- Zero măsurat este valid; absența timing-ului rămâne necunoscută.
  Ceasul injectabil folosește nanosecunde și nu este ceas calendaristic.
- `InvocationTimerTest` și `ComponentPhaseTimingExtensionComponentTest` probează
  acumularea, izolarea, erorile de lifecycle și excluderea costurilor publicării. Kit nu cunoaște Extent și nu modifică plafonul valorilor sau verdictul JUnit.
- `HandledComponentFailureComponentTest` verifică reconcilierea după handler,
  cauza inițială și timing-ul fiecărei faze. Runnerul reunește excepțiile la propagare; auditul nu atașează încă o copie a abortului la aceeași cauză.
- O comparație reușită rămâne PASS dacă un callback eșuează ulterior.
  Excepția primește diagnostic separat; nu se inventează o comparație FAIL. Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Callback | Callback JUnit |
| Timer | Timer per fază / invocare |
| Timing | Durată + număr intervale |
| Publisher | Publicare consumer |
| Handler | Handler JUnit |
| măsoară | măsoară în finally |

</details>

<details>
<summary><strong>Limita invocării JUnit</strong></summary>

- Scope-ul este explicit pe thread-ul invocării; nu se propagă implicit în worker threads.
- Sunt acoperite metodele și invocările template, inclusiv parametrizarea consumerilor;
  o fabrică de teste dinamice necesită un adaptor propriu per test dinamic.
- O selecție dezactivată înaintea invocării nu fabrică o execuție sau aserțiuni.
- Erorile originale JUnit sunt păstrate; redactarea se aplică dovezii ATF,
  nu rescrie obiectul excepției deținut de runner.

</details>

<a id="policy-for-the-path-of-the-published-report"></a>
<a id="politica-pentru-calea-raportului-publicat"></a>
### Politica pentru calea raportului publicat

`@AtfReportPath` controlează notificarea după publicare; Kit nu creează raportul.

- Absență: `DISABLED`; adnotarea fără valoare: `ENABLED`.
- La cel mai apropiat nivel de clasă, declarația directă suprascrie meta-politicile,
  inclusiv `DISABLED` peste markerul E2E.
- Fără declarație directă, meta-politicile opuse eșuează fail-fast; fără politică
  locală se caută superclass-ul, apoi se aplică default-ul.
- Agregatorul Console primește fiecare owner prin `AtfReportPathOptIn.include(owner)`;
  cel puțin un owner activ cere notificarea artifactului comun.
- Politica aparține clasei Jupiter, inclusiv la lansarea unei metode; adnotarea
  pe `@Suite` nu se moștenește de către clasele selectate.

Precedența de mai sus este specifică `AtfReportPath`. Contractul complet este în [ghidul adnotărilor](../docs/practices/ATF_Test_Infrastructure_Annotations.md#opt-in-pentru-calea-raportului).

<a id="wealth-values-per-class-or-execution"></a>
<a id="valori-cu-ownership-per-clasă-sau-execuție"></a>
### Valori cu ownership per clasă sau execuție

`TestRunScope.selected(context)` citește parametrul JUnit `atf.test.run.scope`; valorile invalide opresc configurarea.

| Valoare | Responsabil | Utilizare |
|---|---|---|
| `class` implicit | Store-ul clasei concrete | metodele clasei împart valoarea; alte clase au valori distincte |
| `suite` explicit | Store-ul root al execuției | clasele aceleiași execuții pot reutiliza valoarea |

- Suita declară `@ConfigurationParameter(key = "atf.test.run.scope", value = "suite")`;
  ordinea și paralelismul sunt decizii separate ale consumerului.
- `value(context, owner, name, type)` izolează cheile și scope-urile.
  Două lansări în aceeași JVM nu împart valori, chiar cu ID-uri JUnit identice.
- `ScopedTestValue.getOrCreate(...)` execută factory-ul o dată și întoarce
  valoarea plus indicatorul `created`; o achiziție eșuată blochează retry-ul implicit și păstrează cauza inițială.
- `close()` este idempotent și uită referința, inclusiv după un eșec;
  nu închide obiectul stocat și nu șterge resursa remote împrumutată.
- Reprezentările `toString()` nu includ valoarea. Consumerul deține politica
  de redactare și orice operație externă de cleanup.
- `resource(context, owner, name, type)` folosește un `ScopedTestResource<T>`
  distinct de `value(...)`: închide obiectul achiziționat la ownerul class/suite, o singură dată, inclusiv când close eșuează. Nu reia factory-ul eșuat.

`ScopedTestValueTest` verifică stările și concurența; `TestRunScopeComponentTest` lansează Jupiter real pentru metode, clase, execuții repetate, setup/body eșuat și eliberare la închiderea Store-ului. Launcher-ul și engine-ul Jupiter sunt dependențe numai de test ale Kit. `ScopedTestResourceTest` și `ScopedComponentAuditExtensionComponentTest` verifică disposal-ul, izolarea invocărilor, failure-ul de clasă și publicarea eșuată după abort.

<a id="liability-limits"></a>
<a id="limite-de-responsabilitate"></a>
### Limite de responsabilitate

- `AtfUiEvidence` deține numai vocabularul declarat: `CONFIGURED` lasă fiecare
  axă la configurația consumerului, iar o valoare explicită este intenția clasei; kit-ul nu citește YAML și nu creează profil Reporting;
- fiecare consumer aplică precedența și mapează valorile în profilul său:
  configurația furnizează baza, iar valoarea explicită din adnotare suprascrie numai axa declarată. AutoEx și Shop aplică toate cele trei axe; izolarea profilelor între scenarii dintr-un raport partajat rămâne responsabilitatea lifecycle-ului consumerului, nu a Test Kit;
- `AtfUiEvidenceResolver` analizează declarațiile directe și compuse ale celei
  mai apropiate clase din ierarhie. Axele explicite complementare se combină; valori explicite diferite pentru aceeași axă eșuează cu owner și numele axei. O declarație locală complet `CONFIGURED` revine la configurație, fără să moștenească override-urile părintelui. Resolverul nu compune automat harness-uri;
- capture source, publisherul, lifecycle-ul browserului și flow-urile Practice
  Shop rămân la ownerii lor; Test Kit nu depinde de `atf-reporting` sau Playwright;
- resolverul `AtfReportPathPolicyResolver` gestionează separat meta-adnotările,
  ierarhia claselor și conflictele politicii de output.

<a id="e2e-common-support-limit"></a>
<a id="limita-suportului-e2e-comun"></a>
### Limita suportului E2E comun

Nu se creează un modul UI nou și nu se mută harness-urile consumerilor ca atare.

| Contract | Owner / limită |
|---|---|
| `FailureAwareCleanup`: închiderea inversă a resurselor dobândite și agregarea eșecurilor | implementat în `atf-test-kit`; probat direct și prin adaptoarele Shop/AutoEx, fără API UI/Reporting |
| Store, adnotări, extensie JUnit și wiring către primitivele Kit | adaptorul `src/test` al consumerului |
| Runtime-ul browser/report specific aplicației | poate fi în main cu inputuri/porturi explicite, fără JUnit/Kit; nu intră în Test Kit |
| Configurație, captură și mapping specifice aplicației fără JUnit/Kit | runtime-ul `src/main` al consumerului; browserul generic rămâne în UI, rendererul în Reporting |
| Lifecycle-ul sau extensia JUnit UI | rămân locale până când ambele consumatoare demonstrează același contract; `atf-ui` consumă deja Test Kit în test scope, deci dependența inversă ar crea ciclu |
| Scope-ul Shop pentru Test Kit | importurile și dependența Maven sunt în `test` scope; verificat de `ConsumerModuleArchitectureGovernanceTest` din `atf-tests` |
| Clasificare, evidence și instalare | `@AtfE2eTest` și `@AtfTestChannel` clasifică testul; `@AtfUiEvidence` declară forma dovezii; extensia și resursele rămân la consumer. Contractul adnotărilor este în [documentația infrastructurii de test](../docs/practices/ATF_Test_Infrastructure_Annotations.md), iar alegerea layer-ului în [ghidul de testare](../docs/execution/ATF_TestingStrategy.md). |
| Activare E2E | `AtfE2eActivationPolicy` rezolvă semnalele deja colectate de extensia consumerului; nu citește YAML sau proprietăți de sistem și nu pornește browserul |

<a id="re-use-without-a-new-support-module"></a>
<a id="reutilizare-fără-un-nou-modul-de-suport"></a>
### Reutilizare fără un nou modul de suport

Ținta este eliminarea infrastructurii duplicate din consumeri, nu mutarea browserului sau raportului în Kit. Primitivele din `lifecycle` există deja.

- Scope-ul neutru există în `atf.testkit.scope`; Shop îl consumă pentru
  referința contului, păstrând înregistrarea și autentificarea la ownerul aplicației. Un adaptor JUnit suplimentar cere un contract comun demonstrat.
- Runtime-ul specific aplicației se separă în consumer; fixture-urile și
  oracolele artificiale nu devin API-uri main numai pentru a goli `src/test`.
- AutoEx folosește `AutoExRunFactory` și `AutoExRunLifecycleAdapter` în test
  pentru a lega runtime-ul main de inițializarea și cleanup-ul Kit. Shop păstrează deocamdată contextul browser/report în test; nu impunem o mutare mecanică pentru simetrie.
- Nu introducem dependențe Playwright/Reporting sau un modul UI nou;
  configurația și declarațiile sunt rezolvate înainte de achiziția resurselor.
- `@AtfUiEvidence` declară intenția, nu garantează că adaptorul citește o cheie
  YAML pentru fiecare axă; starea efectivă este documentată de consumer.

Deciziile despre primitivele existente și ownership sunt în [atlas](../docs/architecture/ATF_Context_Atlas.md#reutilizare-fără-mutarea-politicii-aplicației); [acceptanța business a consumerilor](../docs/execution/ATF_TestingStrategy.md#acceptanța-business-individual-și-prin-suită) descrie probele business și limitele interpretării lor.

<a id="dependencies"></a>
<a id="dependențe"></a>
## Dependențe

```text
module tests → atf-test-kit (test scope)
atf-test-kit -X-> production
atf-console --optional--> atf-test-kit (JUnit policy bridge only)
reporting composition test scope → atf.reporting.test
atf-reporting-tests --test--> atf-reporting production
```

Modulele rămân ownerii semantic ai testelor lor. Kit-ul doar normalizează vocabularul și enforce-uiește ierarhia; nu preia aserțiuni business, fixtures, locators, CSS, JavaScript sau flow-uri între module. Săgeata `--test-->` este intenționată: compoziția poate consuma librăria reporting în test scope, în timp ce `atf-reporting/src/main` rămâne fără dependențe ATF.

<a id="rule-for-promoting-reusable-tests"></a>
<a id="regula-de-promovare-a-testelor-reutilizabile"></a>
### Regula de promovare a testelor reutilizabile

Se aplică [regula comună de ownership a testelor](../docs/execution/ATF_TestingStrategy.md#owner-ul-testului-business-adaptor-sau-infrastructură); această secțiune delimitează API-urile și probele specifice Test Kit.

| Contractul testat | Responsabil | Rămâne în afara ownerului |
|---|---|---|
| Adnotări, clasificare și primitive neutre de lifecycle/path | `atf-test-kit` | teste de business și harness-uri UI ale consumerilor |
| Model, publisher, markup, CSS/JS, disclosure și randare | `atf-reporting-tests` | maparea semantică specifică Shop/AutoEx |
| Maparea unui contract de aplicație către porturile ATF | consumerul respectiv | reguli de renderer generic |

Test Kit deține și probele componentă pentru primitivele sale; nu este un depozit pentru teste extrase din Shop/AutoEx doar pentru a elimina dubluri. Nu primește dependențe de `atf-reporting`, `atf-ui` sau modulele consumerilor.

AutoEx avea o validare locală a directoarelor API raport, fără verificare a reparse-point-urilor. Criteriul generic a fost promovat în `ReportOutputDirectory.resolveProjectRelative(...)` și este probat aici; AutoEx păstrează numai alegerea default-ului și path-ului său configurat. Nu a rezultat o bibliotecă de harness UI: `AtfE2eActivationPolicy`, cleanup-ul și adnotările evidence sunt comune, iar profilele Reporting, captura browserului, corelarea traficului și redactarea identității au proprietari diferiți sau reguli dependente de consumer.

- `FailureAwareCleanupTest.partiallyAcquiredResourcesCloseInReverseAndKeepAcquisitionFailurePrimary`
  este proba neutră pentru închiderea inversă și păstrarea cauzei primare.
- Handle-urile lipsă, mai multe erori de close și repropagarea cauzei primare
  fără self-suppression sunt probate în aceeași clasă neutră.
- Copia directă Shop a fost eliminată; `ShopE2eFailureBoundaryTest` păstrează
  publicarea failure-ului prin adaptorul propriu.
- Inițializarea cu factory-uri și probele sale neutre sunt aici, nu în AutoEx.
  Consumerul furnizează callback-urile browser/report; Kit-ul nu le implementează.
- Factory-ul rămâne responsabil pentru resursele dobândite intern înainte de
  returnarea unui handle; succesul transferă cleanup-ul normal către run.
- `ConsumerModuleArchitectureGovernanceTest` respinge recrearea copiei AutoEx,
  dependențele Kit către UI/Reporting și importurile consumer în probele neutre.

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

| Decizie | Sursă și limită |
|---|---|
| Comparație JUnit și dovadă neutră per invocare | [sursa ownerului](src/main/java/atf/testkit/assertions/ComponentAuditExtension.java); probă: [ComponentAuditExtensionComponentTest](src/test/java/atf/testkit/assertions/ComponentAuditExtensionComponentTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Rendererul, browserul și regula business aparțin ownerilor consumatori. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-test-kit -am "-Dtest=ComponentAuditExtensionComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară trecerea întregului modul. Rendererul, browserul și regula business aparțin ownerilor consumatori.

</details>

### Suite native

Suitele Jupiter declară explicit contextul de suită și rulează separat etichetele unit și component. Testele unitare verifică configurarea, aserțiunile, căile și regulile de măsurare a timpului. Testele de componentă verifică ciclul Jupiter real, închiderea resurselor și propagarea eșecurilor.

```powershell
mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitUnitSuite,KitComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Fixture-urile cu eșec intenționat se rulează prin testele care le dețin. Califică perechea JAR/POM instalată în fiecare proiect consumator. [Suita unitară](src/test/java/atf/testkit/suites/KitUnitSuite.java) · [Suita de componentă](src/test/java/atf/testkit/suites/KitComponentSuite.java)

Testul de [integrare a selecției](src/test/java/atf/testkit/standalone/KitSuiteSelectionIntegrationTest.java) lansează întâi clasa de audit direct și apoi ambele suite native în aceeași JVM. El verifică dacă suita de componentă execută din nou oracolul de publicare a eșecului și dacă starea fixture-ului rămâne izolată.

Rulează regresia direct → suită din rădăcina proiectului.

```powershell
mvn -B -ntp -pl atf-test-kit -am "-Dtest=KitSuiteSelectionIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="audited-numerical-tolerance"></a>
<a id="toleranță-numerică-auditată"></a>
### Toleranță numerică auditată

`AuditedAssertions.assertEquals(expected, actual, delta, message)` pentru `double` execută JUnit o singură dată și publică expected ± delta, actual și mesajul în assertion-step-ul standard. Nu reduce comparația la true/true; preview-ul rămâne 240, iar verdictul și cauza JUnit sunt păstrate.

<a id="optional-full-projection"></a>
<a id="proiecția-integrală-opțională"></a>
### Proiecția integrală opțională

- `AssertionValueDisplay.retainingComparisons(limit, sanitizer)` păstrează ambele valori redactate în rândul comparației. Folosește-l când previzualizarea aparține publicării, de exemplu la [un checkpoint UI](../docs/reporting/ATF_Reporting_Contract.md#assertion-value-budget).
- Afișarea implicită păstrează rânduri scurte și poate notifica un observator `Projection`.
- JUnit evaluează valorile originale o singură dată.

<a id="required-audit-in-test-body"></a>
<a id="audit-obligatoriu-în-corpul-testului"></a>
## Audit obligatoriu în corpul testului

`ComponentAssertionAudit.AssertionRequirement` este politică neutră, fără Reporting ori reguli de domeniu. Constructorii existenți și publicațiile existente păstrează `ANY_PHASE`; consumerul poate alege explicit `TEST_BODY` prin `ComponentAuditExtension.Publication.assertionRequirement()`.

| Situație cu TEST_BODY | Rezultat |
|---|---|
| Setup/teardown au checks, corpul nu are | FAIL; setup-ul nu înlocuiește dovada corpului |
| JUnit direct ori numai observație în corp | FAIL dacă nu există comparație Kit evaluată |
| Corp cu o comparație Kit reală | verdictul evaluat, fără reevaluare de renderer |
| Failure original sau abort | cauza și FAIL/SKIP rămân primare; fără corp inventat după setup abort |
| Handler JUnit consumă eroarea sau comparația e prinsă | failure-ul auditat rămâne FAIL |

Un succes fără comparație publică rândul structural `Audited assertion coverage / TEST BODY`: expected `at least 1 evaluated assertion`, actual `0`, verdict FAIL. Acesta diagnostichează lipsa dovezii, nu inventează o verificare business. Preview-ul rămâne 240; evaluarea folosește valorile complete.

Probele permanente `TestBodyAssertionRequirementTest` și `TestBodyAssertionRequirementComponentTest` verifică politica, lifecycle-ul JUnit real și izolarea invocărilor template. Adoptarea strictă se decide în adaptorul fiecărui consumer; unit-urile obișnuite nu primesc această cerință.

<a id="regressions"></a>
<a id="regresii-assertion-requirement"></a>
### Regresii assertion requirement

| Responsabilitate | Owner al probei |
|---|---|
| politica neutră ANY_PHASE / TEST_BODY | src/test/java/atf/testkit/assertions/requirement; aceleași zece cazuri, prin API-ul public |
| eșecul controlat al fixture-urilor | Launcher explicit; nested fixtures nu sunt selectate independent prin wildcard |
| coeziune | cele opt clase generale rămân în assertions, iar cele două probe de requirement au subpachet propriu |

<a id="fitness-of-displayed-values"></a>
<a id="fidelitatea-valorilor-afișate"></a>
## Fidelitatea valorilor afișate

`RecordedAssertions` compară inputurile originale și stochează preview-ul redactat, limitat implicit la 240 de unități UTF-16.

- Trunchierea păstrează perechile surrogate întregi și nu depășește bugetul.
- Valorile așteptate/actuale stocate sunt proiecții limitate, nu copii integrale.
- Un mismatch aflat doar după preview păstrează FAIL; dovada sigură integrală
  trebuie capturată înainte de trunchiere pentru a putea fi publicată ulterior.
- Sanitizarea precedă preview-ul, comparația se execută o singură dată, iar
  cauza JUnit rămâne deținută de granița aserțiunii.

Regresia Unicode este în [AssertionProjectionTest](src/test/java/atf/testkit/assertions/AssertionProjectionTest.java).

<a id="configuration-layout"></a>
## Amplasarea configurației

Descoperirea verifică directorul cel mai apropiat și subdirectorul său `config` înainte de a urca; fișierul din rădăcină are prioritate la același nivel. Căile JVM/mediu explicite își păstrează prioritatea.

Căile existente rămân relative la YAML; `testKit.baseDirectory: project` selectează părintele lui `config` pentru surse/resurse. Ieșirea din această bază rămâne invalidă.
