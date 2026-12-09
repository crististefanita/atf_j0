<a id="atf-core---neutral-kernel-and-ports"></a>
<a id="atf-core--kernel-neutru-și-porturi"></a>
# ATF Core — kernel neutru și porturi

`atf-core` oferă contracte neutre HTTP, de configurare și lifecycle. Consumatorii furnizează scenariile de business și randarea rapoartelor; Core deține mecanismele reutilizabile de execuție.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

**Trasee rapide:** [Eroare și istoric](#istoric-la-eroare-terminală) · [Sync sigur](#manifest-și-promovare-guarded) · [Probă locală](#verificare-rapidă)

| Deține | Consumatori | Limită |
|---|---|---|
| lifecycle, ports, HTTP vocabulary și module IDs | validation, mock, UI și guvernanță | nu publică HTML |
| snapshot-uri și politici neutre | composition roots | nu deține scenarii concrete |

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[validation · mock · UI · tests] --> Core[atf-core]
```

<details>
<summary><strong>Legendă — poziția kernelului</strong></summary>

- Săgeata indică o dependență de Core; Core nu depinde de consumatorii săi.
- Core deține modele și mecanisme neutre. Fixture-urile concrete, execuția browser, integrarea JUnit și randarea rămân la consumatori.

</details>

<details>
<summary><strong>Harta de lectură</strong></summary>

- [responsabilități](#responsabilități) și
  [lifecycle](#ciclu-de-viață-generic-și-reutilizabil) — boundary-ul kernelului;
- [vocabular HTTP](#coeziune-și-responsabilitate-pentru-vocabularul-http) și
  [decuplare](#regula-de-decuplare) — ownership și direcția dependențelor;
- [selecție API](#contractul-reutilizabil-pentru-selecția-api),
  [catalog live](#catalogul-live-explicit) și [promovare guarded](#manifest-și-promovare-guarded);
- [determinism](#determinism-și-concurență) și
  [teste](#teste) — protecțiile executabile.

</details>

<a id="choose-integration-boundary"></a>
<a id="alege-boundary-ul-de-integrare"></a>
## Alege boundary-ul de integrare

| Intenție | Intrare și dovadă | Consumerul păstrează |
|---|---|---|
| execută HTTP cu deadline comun | [ApiExecutor](src/main/java/atf/core/http/execution/ApiExecutor.java) → [istoric terminal](#istoric-la-eroare-terminală) | endpoint-ul, operația și verdictul business |
| selectează transport live | [catalog explicit](#catalogul-live-explicit) | opt-in-ul și autentificarea |
| rulează cleanup LIFO | [CleanupRegistry](src/main/java/atf/core/lifecycle/CleanupRegistry.java) | dobândirea resurselor și politica erorilor |
| inspectează surse ori promovează fișiere | [referințe Java](#responsabilități) / [manifest guarded](#manifest-și-promovare-guarded) | root-urile și lista aprobată |

Contractele Core și cele din biblioteca Reporting au owneri separați. Adaptorul consumerului face conversia explicită; similaritatea numelor nu creează o dependență runtime Reporting → Core.

`CleanupRegistry` colectează `RuntimeException` și continuă acțiunile LIFO. Contractul său nu promite agregarea oricărui `Throwable`; un adaptor de browser trebuie să-și probeze separat achiziția parțială și cauza primară.

- Contextul redactării este în [harta pachetului security](src/main/java/atf/core/security/README.md):
  input original, strategie, fallback și limita dintre redactare și preview.

<a id="liabilities"></a>
<a id="responsabilități"></a>
## Responsabilități

| Zonă | Owner în `atf-core` | Nu face |
|---|---|---|
| HTTP | `ApiRequest`, `ApiResponse`, `ApiTransport`, `ApiExecutor` | nu definește scenarii sau assertions |
| routing neutru | `ApiPathTemplate`, `ApiRoute`, `ApiUrlBuilder` | nu deține serviciile Users/Posts sau rutele concrete |
| timp și retry | `ApiExecutionClock`, `ApiExecutionDeadline`, `ApiRetryWaiter`, `RetryPolicy` | nu decide verdictul testului |
| configurație typed | `AtfConfiguration`, `AtfRuntimeSnapshot`, `ApiSettings`, `ReportingSettings` și snapshot-uri | nu recitește configurația în fiecare request |
| source adapters | `config.source.ApiBootstrapConfigurationLoader`, `ApiEnvironment` | nu execută request-uri și nu deține catalogul Users/Posts |
| statusuri | `AtfReportStatus`, `ReportStatusAggregator` | nu randă badge-uri |
| file/source discovery | `AtfPathLocator`, `AtfJavaSourceReferences` | rezolvă căi din rădăcinile callerului, fără căi de workstation hardcodate; nu confundă literalii cu dependențe Java |
| reporting ports | `AtfReportPorts`, `ValidationSink`, `ReportStepScope`, `AtfConsoleEvent`, `AtfConsoleSink` | nu importă Extent, HTML, `System.out` sau implementarea `atf-console` |
| redaction | `Redactor`, `RedactionContext`, strategiile de redaction | nu modifică input-ul original |
| selecție API neutră | `ApiScenarioSelection` | declarațiile test-only `ApiScenarioSetup` și `ApiTestRef` aparțin TestKit; catalogul rămâne la consumator |
| live transport adapter | `ApiLiveTransportCatalog` și `ApiTransportPolicy` | nu activează rețeaua din URL, default sau un flag implicit |
| guarded sync | `AtfPromotionManifest`, `AtfPromotionGuard` | nu promovează fișiere în afara manifestului și nu șterge surse |
| reactor vocabulary | `config.module.AtfModuleIds` | nu orchestrează modulele și nu introduce dependențe în sus |

`AtfConsoleEvent.fromExternalEnums(...)` primește explicit câmpurile unui eveniment și convertește enumurile compatibile după nume. Core păstrează validarea statusului, duratei și căii publicate, fără reflection sau dependențe către sursa externă; compoziția de test transmite câmpurile evenimentului Reporting.

`AtfPathLocator.locateSourceFile(...)` rezolvă un fișier relativ din source root-uri candidate, fie când testul pornește din directorul modulului, fie din reactor. Validarea respinge căi absolute și traversal; caller-ul declară explicit layout-ul acceptat în loc să reproducă bucla de ancestor-walk în fiecare test.

- `AtfJavaSourceReferences.containsNamespace(...)` caută referințe Java reale,
  cu delimitarea exactă a identificatorilor.
- Traduce escape-urile Unicode înainte de a exclude comentariile și literalii;
  un escape invalid este respins.
- `codeOnly(...)` oferă aceiași tokeni lexicali guard-urilor de adnotări și tipuri;
  textul documentar nu poate declara sau exclude o clasă executabilă.
- Guard-urile de arhitectură îl refolosesc; [probele controlate](src/test/java/atf/core/files/AtfJavaSourceReferencesTest.java)
  acoperă importuri, nume calificate și prefixe asemănătoare.
- `AtfJavaSourceReferences.annotationArguments(...)` citește adnotarea reală a
  ownerului, păstrând literalii argumentelor și ignorând comentariile, exemplele string/text block și declarațiile nested; escape-urile Unicode sunt traduse înaintea analizei.
- `regions(...)` întoarce proiecții aliniate pentru cod, comentarii și literali, după o singură traducere Unicode și o singură scanare lexicală.
- `containsCodeNamespace(...)` folosește o proiecție de cod existentă. Guvernanța pe loturi o reutilizează fără să rescaneze fișierul pentru fiecare namespace.

<a id="generic-and-reusable-life-cycle"></a>
<a id="ciclu-de-viață-generic-și-reutilizabil"></a>
## Ciclu de viață generic și reutilizabil

Pachetul `atf.core.lifecycle` deține mecanica neutră a scenariului:

- plan și orchestration: `ApiScenarioPlan`, `ApiScenarioLifecycleRunner`,
  `ApiScenarioPhaseExecutor`;
- rezultat: `ApiScenarioOutcome` și `ApiScenarioSkipException`;
- ordine: `SETUP → TEST BODY → TEARDOWN`, cu precedence pentru cauze și
  `PASS/WARNING/SKIP/FAIL`;
- boundary: fără servicii Users/Posts, rute concrete, YAML, Extent sau JUnit.

Pentru un port de raportare, `Phase.supportsDetails()` declară dacă `detail` reține dovezile; defaultul `false` păstrează compatibilitatea adaptorului legacy. Acest default nu pretinde că diagnosticul a fost publicat.

- Erorile de `detail`, interogarea capabilității, `complete` și `close` nu
  întrerup cleanup-ul fazei.
- Prima cauză de business rămâne primară; erorile ulterioare sunt `suppressed`
  în ordinea apariției.
- Dacă faza nu poate fi deschisă, runnerul înregistrează FAIL și continuă
  teardown-ul.
- Eșecul de lifecycle devine FAIL când nu există o cauză primară; runnerul
  încearcă `scenario.close()` și păstrează precedence-ul planului.

Contractul este protejat de [testele Core](src/test/java/atf/core/lifecycle/ApiScenarioPhaseExecutorTest.java) și [testele de contract](../atf-reporting-tests/src/test/java/atf/reporting/api/execution/ApiScenarioLifecycleRunnerTest.java). Randarea Extent și fallback, inclusiv disclosure-ul colapsat al assertions și cauza din Fails, este verificată de [proba browser permanentă](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/ApiScenarioLifecycleReportComponentTest.java).

```text
test adapter / library consumer
             ↓
core lifecycle ports + immutable outcome
             ↓
execution service | reporting publisher | another consumer
```

Boundary-ul lifecycle-ului se citește astfel:

- `CleanupRegistry` rămâne în core ca mecanism generic;
- fixture-urile concrete (`ApiModule`, servicii, `RoutePaths`) și adapter-ele
  lor rămân în test scope-ul `atf-reporting-tests`;
- orice consumer API/UI poate reutiliza lifecycle-ul fără a importa fixture-uri
  în production;
- `atf-reporting` rămâne standalone și nu depinde de core;
- un lifecycle nou intră în core numai dacă este endpoint-neutral și are teste
  unitare fără browser sau transport real.

<a id="cohesion-and-responsibility-for-http-vocabulary"></a>
<a id="coeziune-și-responsabilitate-pentru-vocabularul-http"></a>
## Coeziune și responsabilitate pentru vocabularul HTTP

Pachetele de producție grupează o singură responsabilitate. Guvernanța folosește pragul de revizie de opt clase, cu excepții explicite revizuite, precum vocabularul comun al răspunsului HTTP.

| Pachet | Deține |
|---|---|
| `http.request` | forma request-ului: `ApiRequest`, `ApiPathTemplate`, `ApiRoute`, `ApiUrlBuilder`, `HttpMethod`, `HttpHeader`, `MediaTypes` |
| `http.response` | rezultatul response-ului, politica JSON și diagnosticul neutru `ApiBodyEvidence` pentru corpuri indisponibile |
| `http.auth` | autentificarea, tipurile standard și numele normalizate de profil prin `AuthProfiles` |
| `http.protocol` | URI-uri absolute și profile reutilizabile de headere, fără host-uri de produs |
| `http.execution` | execuția și rezultatul ei |
| `http.transport` | boundary-ul transportului |
| `diagnostics` | mesaje de excepție compacte și bounded, independente de Playwright sau produs |

`ApiPathTemplate` face join, validare și rezolvare sigură a segmentelor; nu este catalogul de rute al unui produs.

<a id="concrete-catalogues-and-direction-of-dependence"></a>
<a id="cataloge-concrete-și-direcția-dependency-ului"></a>
### Cataloge concrete și direcția dependency-ului

- `atf-reporting-tests` deține `RoutePaths`, `ApiRoutes` și serviciile Users/Posts
  în test scope;
- `atf-mock` deține `MockRoutePaths` pentru fixture-ul built-in;
- reporting production nu deține endpoint-uri și nu devine dependent de un catalog
  de business;
- `ApiPaths` a fost eliminat din core pentru a nu prezenta un catalog concret ca
  platformă generică;
- direcția corectă este `consumer → atf-core`, iar reporting rămâne standalone.

```text
ApiPathTemplate (core, generic)
        ├── RoutePaths / ApiRoutes (reporting-tests, concrete API fixtures)
        ├── MockRoutePaths (mock, built-in fixture)
        └── reporting tests consume semantic references; no raw URL literals
```

<a id="vocaular-and-guardines"></a>
<a id="vocabular-și-guard-uri"></a>
<a id="vocaular-and-guards"></a>
### Vocabular și guard-uri

- **HTTP vocabulary** — verbe, headere, media type-uri, scheme URI și profile
  auth sunt constante/enum-uri cu owner semantic; `ApiUris`, `HttpHeaderProfiles` și `AuthProfiles` elimină copiile din consumatori;
- **diagnostics** — `ThrowableDiagnostics` produce mesaje single-line bounded;
  consumatorul decide unde sunt publicate și nu mută politica de business în core;
- **fără bucket global** — nu se introduce un `AtfConstants` global;
- **scrie cereri** — `HttpHeader.CONTENT_TYPE`,
  `MediaTypes.APPLICATION_JSON`, `HttpMethod.POST` și `HttpMethod.PUT` sunt folosite de request, mock și validare; contractul JSON este verificat la transport și în raport;
- **reactor** — `AtfModuleIds` deține string-urile Maven, `REACTOR_MODULES`
  reprezintă modulele root POM, iar `SOURCE_GOVERNED_MODULES` reprezintă modulele inspectate de guardul global;
- **test-kit** — rămâne în reactor și își guvernează separat test-layer-ul;
- **taste configurează** — enum-ul `AtfModule` rămâne separat pentru cheile logice;
- **package cohesion** — `AtfPackageCohesionGovernanceTest` verifică inventarul
  de producție și source-set-urile; peste 8 clase înseamnă separare după responsabilitate, iar excepțiile rămân explicite;
- **descoperire controlată** — `AtfPathLocator` caută în directoarele părinte și
  rezolvă source root-ul numai când markerul relativ există;
- **single owner** — `locateAtfTestSourceRoot(...)` păstrează candidatele
  suportate într-un singur loc; testele și composition roots nu repetă traversal-ul;
- **relocatabilitate** — utilitarul nu expune root-ul în evidence și nu introduce
  căi locale în raport.

<a id="uncoupling-rule"></a>
<a id="regula-de-decuplare"></a>
## Regula de decuplare

```text
ApiRequest / ApiResponse / ValidationResult / Report ports
                         ↓
              modulele de execuție și reporting
```

Core poate defini porturi și source adapters fail-closed, dar nu implementează Extent, HTML, CSS, JavaScript, formatarea consolei, scrierea în `System.out`, JUnit sau servicii de business. Un port trebuie să fie mic, semantic și testabil cu fake-uri în memorie.

Configurația de execuție este typed și immutable:

- `config.source` citește o singură dată YAML, properties sau environment;
- loaderul produce snapshot-ul validat și nu intră în transport;
- fiecare sesiune păstrează propriile timeout, retry, auth și redaction policy;
- rulările paralele nu își pot suprascrie configurația reciproc.

Exemple de direcții corecte:

```text
ApiExecutor → ApiExecutionResult
Validator    → ValidationResult
Reporting   → AtfReportPorts
```

Direcții interzise:

```text
core → ExtentTest
core → JUnit
core → HTML/CSS
core → UsersService / PostsService
```

<a id="reusable-contract-for-api-selection"></a>
<a id="contractul-reutilizabil-pentru-selecția-api"></a>
## Contractul reutilizabil pentru selecția API

Modelul `ApiScenarioSelection` din `atf-core` este neutru față de consumer:

- declarațiile `@ApiScenarioSetup` și `@ApiTestRef` sunt în `atf.testkit.setup.api`, consumate în test scope;
- `ApiScenarioSelection` transmite snapshot-ul immutable către composition root;
- UI testele, acceptance runner-ele și alți consumatori pot reutiliza contractul;
- catalogul concret al testelor nu intră în `atf-core`.

```text
consumer annotation
  → ApiScenarioSetup / ApiTestRef (TestKit)
  → consumer catalog resolves owner + method
  → ApiScenarioSelection
  → API/reporting composition root
```

| Responsabilitate | Responsabil |
|---|---|
| mapping `UsersApiScenarios`, `PostsApiScenarios`, `LifecycleApiScenarios` | composition scope-ul `atf-reporting-tests` |
| loader generic pentru `atf.yaml` | `config.source` din core |
| catalog concret, YAML mock, JUnit și orchestration | modulele consumatoare |

Catalogul de servicii este compoziție de produs, nu platformă generică. Contractul adnotărilor este în [documentația de infrastructură](../docs/practices/ATF_Test_Infrastructure_Annotations.md); Core main nu depinde de TestKit.

`RecordingApiTransport` este decoratorul generic pentru evidence:

- capturează ultimul `ApiRequest` și delegă execuția;
- nu cunoaște reporting, mock sau JUnit;
- poate fi reutilizat pentru API report, component tests și replay, fără a copia
  fixture-uri din test scope.

<a id="explicit-live-catalogue"></a>
<a id="catalogul-live-explicit"></a>
## Catalogul live explicit

`ApiLiveTransportCatalog` este adaptorul public pentru request-uri reale; regulile sale sunt:

- ține endpoint-uri numite;
- produce un `ApiTransport` numai după `ApiTransportPolicy` cu profil `LIVE` și
  opt-in explicit;
- politica `ACCEPTANCE` nu consultă catalogul;
- placeholder-ul acceptance (`ApiEnvironment.MOCK_BASE_URI`) este respins chiar
  dacă operatorul a activat opt-in-ul.

```text
ApiBootstrapConfiguration
  → ApiTransportPolicy.LIVE + explicit opt-in
  → ApiLiveTransportCatalog.open(endpoint)
  → ApiBootstrap.live / ApiTransportBinding.live
  → ApiExecutor
```

Catalogul aplică limitele de siguranță înainte de a crea transportul:

- acceptă numai `http/https` și profile endpoint neambigue;
- limitează fiecare transport la originea endpoint-ului numit;
- delegă autentificarea la `ApiAuthenticator` și nu expune token-uri;
- nu construiește cURL sau HTML; redaction-ul replay-ului aparține reporting-ului;
- factory-ul injectabil permite verificarea contractului fără rețea reală.

Mock-ul rămâne default-ul sigur și este compus separat prin `atf-mock`. Faptul că o configurație conține `baseUri` nu este niciodată suficient pentru a deschide network-ul.

<a id="manifest-and-guaranteed-promotion"></a>
<a id="manifest-și-promovare-guarded"></a>
## Manifest și promovare guarded

`AtfPromotionManifest` fixează baseline-ul fișierelor aprobate înainte de staging:

- căile sunt relative; fișierele existente păstrează dimensiunea și SHA-256;
- o intrare absentă aprobă crearea acelui fișier și detectează crearea paralelă;
- rădăcina checkout-ului nu este persistată, iar manifestul nu ajunge în HTML.

Promovarea reutilizabilă:

```text
live root + approved relative files
  → AtfPromotionManifest.capture(...)
  → build/test în staging extern
  → AtfPromotionGuard.promote(staging, live, baseline)
  → verificare drift + copiere atomică numai a fișierelor aprobate
```

Guard-ul verifică întregul baseline live înaintea primei copieri și revalidează destinația înaintea fiecărui fișier. Lock-ul extern per rădăcină coordonează promotorii cooperanți; sursele staging rămân păstrate, fără ștergeri implicite.

- Atomicitatea privește înlocuirea unui fișier, nu întregul lot.
- Guard-ul construiește planul complet înaintea primei scrieri: fiecare sursă
  aprobată trebuie să fie fișier regulat, eligibil și deschizabil pentru citire. O sursă ulterioară absentă sau director refuză întregul plan fără modificări live.
- Părinții existenți ai fiecărei destinații trebuie să fie directoare. Preflight-ul
  refuză un fișier intermediar, inclusiv apărut după capturarea manifestului, înaintea oricărei copieri. Părinții absenți sunt permiși și se creează numai la execuție.
- Execuția revalidează baseline-ul per destinație. Un eșec I/O sau un drift
  apărut după prevalidare poate lăsa un lot parțial; operatorul recitește starea efectivă înainte de reluare. Preflight-ul nu promite o tranzacție pentru lot.
- `AtfPromotionPreflightTest` probează refuzul înaintea oricărei scrieri,
  crearea concurentă, părinții direcți/intermediari neeligibili și promovarea exclusiv a fișierelor aprobate. Refuzul păstrează sursele și nu creează părinți.
- Baseline-ul urmărește conținutul fișierelor aprobate; părintele invalid este
  o verificare structurală separată. Ea și refuzul symlink-urilor sunt reluate înaintea copierii fiecărui fișier, fără a elimina posibilitatea unui eșec I/O ulterior.
- Manifestul JSON portabil este audit al procesului, fără evidence în HTML
  sau sincronizare ca output generat.

<a id="isolation-of-the-execution-diagnosis"></a>
<a id="izolarea-diagnosticului-de-execuție"></a>
## Izolarea diagnosticului de execuție

`ApiExecutor` deține câte un `AtfConsoleDiagnostics` per invocare. Un `RuntimeException` al sink-ului la START, DETAIL, CODE sau COMPLETE nu oprește dispatch-ul și nu înlocuiește rezultatul. La eroare funcțională, cauzele diagnostice distincte sunt atașate ca suppressed aceleiași excepții cu snapshot; nu se republică prin sink-ul defect și nu se folosește stdout de rezervă.

Politica este best-effort pentru erori runtime ale diagnosticului. `Error` rămâne fatal; nu este convertit în succes.

- Timeout-ul, anularea și retry-ul păstrează deadline-ul, încercările și proveniența execuției.

[ApiDiagnosticIsolationTest](src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java) probează aceste limite prin portul public, fără Console sau Reporting în producție.

<a id="terminally-incorrect-history"></a>
<a id="istoric-la-eroare-terminală"></a>
## Istoric la eroare terminală

`ApiExecutionException.snapshot()` expune un `ApiExecutionSnapshot` imutabil pentru transport eșuat, timeout și întrerupere. Anularea rămâne `CancellationException`, prin subtipul `ApiExecutionCancelledException`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Dispatch["Dispatch"] -->|măsoară| History["Istoric"]
    History -->|eroare terminală| Snapshot["Snapshot"]
    Snapshot -->|convertește| Adapter["Adaptor"]
    Adapter -->|publică| Report["Dovezi"]
```

<details>
<summary><strong>Legendă — execuție observată, fără răspuns fabricat</strong></summary>

- `ApiExecutionFailure.find(error)` caută snapshot-ul pe lanțul cauzei primare,
  cu protecție la cicluri; o eroare suppressed de cleanup nu poate furniza evidence pentru altă operație.
- Snapshot-ul păstrează request-ul, URL-ul rezolvat, proveniența declarată,
  durata monotonă totală, încercările, retry-urile planificate și terminarea. Listele sunt copii imutabile, iar încercările au ordine contiguă.
- `response()` este Optional; lipsa răspunsului terminal nu reutilizează 503-ul
  unei încercări anterioare. Un răspuns capturat înaintea unei erori de policy rămâne distinct de absența răspunsului.
- `ApiAttemptRecord.httpStatus()` este gol pentru sentinelul legacy zero;
  acesta nu reprezintă HTTP 0. Core păstrează constructorii existenți.
- Anularea înaintea dispatch-ului are zero încercări. Oprirea în backoff
  păstrează retry-ul planificat, fără a inventa următorul apel.
- Cauza, stack-ul și suppressed rămân păstrate; întreruperea păstrează flag-ul
  thread-ului și anulează future-ul pending.
- Deadline-ul și politica de retry sunt cele originale. Capturarea ori
  publicarea snapshot-ului nu retrimite request-ul.

Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Dispatch | Dispatch efectuat |
| Istoric | Încercări + retry-uri planificate |
| Instantaneu | Snapshot imutabil + cauză |
| Adaptor | Adaptor consumer |
| Dovezi | Execution evidence |
| convertește | convertește la owner |
| publică | publică fără replay |

</details>

Un răspuns final, inclusiv non-2xx, continuă să întoarcă `ApiExecutionResult`. Outcome-ul legacy SUCCESS al unei încercări înseamnă răspuns final primit, fără a declara succesul business.

`ApiTerminalExecutionEvidenceTest` folosește transport și ceas controlate pentru 503 → eroare/timeout, anulare, întrerupere și eroare la primul apel. Redactarea și verdictul raportului rămân la consumer și Reporting, fără dependență a Core către renderer.

<a id="determinism-and-competition"></a>
<a id="determinism-și-concurență"></a>
## Determinism și concurență

Probele concurente de anulare confirmă intrarea transportului prin barieră, apoi verifică rezultatul workerului în threadul JUnit prin `FutureTask`. Un sleep nu dovedește dispatch-ul, iar o aserțiune pierdută în worker nu este verdict JUnit.

- Înainte de dispatch, transportul nu este apelat și future-ul nepredat rămâne neanulat.
- După dispatch, future-ul predat este anulat, iar snapshot-ul păstrează încercarea
  și categoria `CANCELLED`; eroarea workerului este observată de caller.
- Cleanup-ul semnalizează anularea, întrerupe și face join bounded inclusiv la
  eșecul probei; limitele API și ale join-ului nu se măresc pentru sincronizare.

`ExecutionResilienceTest` verifică threadul real, iar `ApiTerminalExecutionEvidenceTest` verifică separat deadline-ul și snapshot-urile cu clock controlat. Testele unitare Core păstrează categoria fără raport HTML.

Istoricul din `ApiExecutionResult` este disponibil când execuția întoarce un răspuns final. La eroare terminală, [snapshot-ul parțial](#istoric-la-eroare-terminală) păstrează încercările observate și cauza, fără a retrimite operația.

- **snapshot și timp** — fiecare execuție primește setări snapshot-uite;
- **clock injectabil** — timpul monotonic, deadline-ul request-ului și delay-ul
  de retry nu cer timp real în teste;
- **modele immutable** — obiectele ieșite din core nu expun colecții mutabile și
  nu păstrează state static de rulare;
- **contracte de scriere** — `ApiRoute.request(...)` respinge `POST` și `PUT` fără
  body, iar `requestBody(...)` cere JSON valid, ne-gol și normalizează `Content-Type: application/json`;
- **verdict observabil** — invariantă aparține construcției transportului și este
  verificată din nou de publisher/auditor în evidence;
- **redaction** — `RedactionContext` immutable păstrează masca literală și encodează numai valoarea ei la boundary-ul regex; strategiile păstrează grupurile structurale. JSON-ul și câmpurile nominale folosesc masca brută, fără să modifice request-ul, response-ul sau assertion-ul original. [Harta security](src/main/java/atf/core/security/README.md#masca-și-protocolul-replacement) delimitează comparația, redactarea și preview-ul.

<a id="tests"></a>
<a id="teste"></a>
## Teste

Testele din `atf-core` verifică separat:

- request/response și autentificare;
- timeout, cancellation, retry și `Retry-After` cu clock injectabil;
- snapshot-uri și precedence-ul configurației;
- status aggregation și precedența `FAIL > SKIP > WARNING > PASS`;
- redaction pe JSON, headers, query, path și PII;
- referințe namespace Java reale față de exemple în comentarii/literali;
- contractele porturilor fără Extent concret.
- `ApiScenarioSelection` și contractele de annotation fără JUnit/browser;

Un test core nu generează raport HTML. Dovada vizuală și scenariile end-to-end ale raportării aparțin composition scope-ului `atf-reporting-tests`. `atf-tests` deține guvernanța whole-reactor; numai selecțiile legacy documentate păstrează rolul de compatibilitate.

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

Contractul concurent păstrează [distincția înainte/după dispatch](#determinism-și-concurență).

| Decizie | Sursă și limită |
|---|---|
| Execuție, deadline și istoric terminal | [sursa ownerului](src/main/java/atf/core/http/execution/ApiExecutor.java); probă: [ApiTerminalExecutionEvidenceTest](src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Nu calculează verdictul business și nu publică HTML. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-core -am "-Dtest=ApiTerminalExecutionEvidenceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară trecerea întregului modul. Nu calculează verdictul business și nu publică HTML.

</details>

<a id="average-type-heads-and-protocol-vocabulary"></a>
<a id="media-type-headere-și-vocabular-de-protocol"></a>
## Media type, headere și vocabular de protocol

| Boundary | Contract verificat |
|---|---|
| `MediaTypes.isJson` | clasifică numai tipul/subtipul concret, fără parametri; acceptă JSON și sufixul `+json`, independent de casing |
| tip și payload | un MIME corect nu repară JSON invalid; `json` numai într-un parametru sau într-un subtip asemănător nu este suficient |
| headere efective | default-uri → headere request → profilul de autentificare selectat; înlocuirea este case-insensitive, fără valori reziduale pentru același header |
| profil `NONE` | păstrează headerul furnizat de caller; un profil selectat deține numai headerele pe care le declară |
| transport | construiește și expediază o singură cerere; nu compensează headerele prin replay |
| vocabular | numele auth/policy se normalizează cu `Locale.ROOT`, separat de textul business |

[MediaTypesTest](src/test/java/atf/core/http/request/MediaTypesTest.java), [headerele request-ului real construit](src/test/java/atf/core/http/transport/HttpClientRequestHeadersTest.java) și [profilele auth](src/test/java/atf/core/http/auth/AuthProfilesTest.java) păstrează nominalele și negativele. Proba loopback verifică separat ambele transporturi, valorile complete, body-ul și o singură expediere, fără serviciu extern.

## Core distribution

J0 păstrează sursa și toate testele native. POM-ul Core este parentless, cu Java 21 și dependențe runtime Jackson explicite; Test Kit și JUnit sunt doar pentru teste și nu intră în tranzitivele de producție.

J1–J6 consumă aceeași pereche Core JAR/POM direct în lib, lângă perechea Reporting versionată independent. [contract de publicare și consum](../docs/architecture/ATF_Core_Consumer.md) definește bootstrap-ul Maven/IntelliJ, proveniența și acceptanța fără sursa Core.

<a id="timeout-and-ownership-in-native-samples"></a>
<a id="timeout-și-ownership-în-probele-native"></a>
### Timeout și ownership în probele native

Contractul distinge expirarea înainte de dispatch de timeout-ul unui future preluat: numai al doilea poate fi anulat de executor. Probele folosesc clock-ul injectabil existent și verifică numărul de dispatch-uri, durata, outcome-ul și absența unui răspuns inventat, fără presupuneri de scheduling într-un buget real de 30 ms.

<a id="deadline-evidence-and-future-ownership"></a>
<a id="probele-deadline-ului-și-ownership-ul-future-ului"></a>
## Probele deadline-ului și ownership-ul future-ului

Un deadline poate expira înainte ca transportul să fie apelat. Probele native verifică separat cele două stări, fără să mărească bugetul de execuție.

| Boundary | Criteriu executabil |
|---|---|
| înainte de dispatch | clock controlat 11 ms pentru buget 10 ms; zero apeluri, zero attempts/history, fără răspuns și future-ul callerului rămâne incomplet |
| după dispatch | clock controlat consumă exact 10 ms prin get; un apel/attempt, o singură anulare, TIMED_OUT și fără răspuns inventat |
| diagnostice pe clock real | 20 repetări la 10 ms; calls observate decid ownership-ul, iar anularea, istoricul și snapshot-ul trebuie să corespundă acelei stări |
| cauză | TimeoutException și diagnosticul original suppressed rămân vizibile; expirarea trebuie confirmată de durata snapshot-ului |
| protecția probei | failsafe JUnit 5 s previne o probă blocată; nu schimbă deadline-ul produsului de 10 ms |

[ApiTerminalExecutionEvidenceTest](src/test/java/atf/core/http/execution/ApiTerminalExecutionEvidenceTest.java) forțează ambele stări; [ApiDiagnosticIsolationTest](src/test/java/atf/core/http/diagnostics/ApiDiagnosticIsolationTest.java) verifică integrarea diagnosticului. Probele externe refuză mutații fără cancel, fără verificare înainte de dispatch și fără atașarea diagnosticului.

HttpClientTransport păstrează operația upstream; UrlConnectionTransport deține subscription-ul body, workerul virtual și conexiunea. Un body întârziat nu poate expedia după anulare sau deadline-ul original. [Contractul Core](../docs/feedback/ATF_Core_Feedback.md#core-urlconnection-cancel-126--body-subscription-and-dispatch-ownership) păstrează probele independente ale transporturilor; anularea nu dovedește rollback pe server.

<a id="full-json-document-and-accurate-record"></a>
<a id="document-json-complet-și-evidence-fidel"></a>
## Document JSON complet și evidence fidel

| Limită | Contract |
|---|---|
| JsonDocuments | un document complet, fără trailing content sau chei duplicate, inclusiv nested; reader imuabil, arbore nou per apel |
| sintaxă și write | scalarii și literalul null sunt JSON; fabrica POST/PUT JSON refuză null înainte ca request-ul să poată fi expediat |
| request explicit | căile form/text rămân disponibile; executorul nu deduce JSON doar din metoda HTTP |
| egalitate Mock | decimale BigDecimal fără narrowing; număr/string și integer/decimal păstrează distincțiile existente; raw body rămâne intact |
| redactare Core | tokenuri numerice și câmpuri publice duplicate păstrate; fiecare valoare sensibilă este mascată integral |
| display Reporting | proiecție streaming autonomă, fără dependență Core; numerele și duplicatele se păstrează înaintea truncării configurate |
| assertions | expected/actual se redactează separat; verdictul callerului rămâne independent de preview-ul implicit 240 |

- Parserul strict refuză documentul ambiguu pentru decizii; proiecția evidence păstrează toate aparițiile câmpurilor.
- Mock acceptă literalul null ca sintaxă, separat de interdicția fabricii write.
- JSON invalid de diagnostic nu devine payload valid.

Nativele Core și regresiile generice Reporting rămân numai în J0. Harness-urile temporare verifică JAR-urile fizice, fără surse de implementare shadow.

<a id="projection-of-consoles-and-cancellation-of-transport"></a>
<a id="proiecția-console-și-anularea-transportului"></a>
## Proiecția console și anularea transportului

| Limită | Contract |
|---|---|
| lifecycle START/COMPLETE | numele complet method/path este redactat înaintea emisiei; transportul păstrează inputul original |
| CODE JSON | câmpurile sensibile sunt mascate structural; string-urile publice decodate folosesc regulile text configurate |
| fidelitate | numerele păstrează tokenul exact, câmpurile duplicate rămân distincte, iar vecinii nesensibili rămân vizibili |
| cancel după dispatch | future-ul expus transmite o singură cerere best effort upstream, cu același interrupt flag |
| competiție cu finalizarea | primul rezultat terminal câștigă; cancel după succes/eșec nu anulează retroactiv operația |
| URLConnection înainte de dispatch | operația deține subscription-ul body, workerul virtual și conexiunea; body-ul întârziat nu poate relansa un request terminal |
| deadline URLConnection | body, connect și read împart bugetul monoton original; cleanup-ul deadline-ului este independent de carrierii virtuali, fără retry implicit |
| cleanup refuzat/eșuat | anularea callerului rămâne terminală; excepția cleanup este suppressed, fără pretenție de rollback server-side |

[HttpClientCancellationTest](src/test/java/atf/core/http/transport/HttpClientCancellationTest.java) controlează succesul, eșecul, anularea și cursele fără rețea. [HttpClientReadCancellationTest](src/test/java/atf/core/http/transport/HttpClientReadCancellationTest.java) verifică separat un GET local blocat: un dispatch, CANCELLED și fără răspuns inventat.

[UrlConnectionCancellationTest](src/test/java/atf/core/http/transport/UrlConnectionCancellationTest.java) și [UrlConnectionDeadlineTest](src/test/java/atf/core/http/transport/UrlConnectionDeadlineTest.java) verifică subscription întârziat, deadline propriu și caller de 250 ms, publisher blocat, cauză/suppressed și curse; anularea după dispatch nu dovedește rollback.

[Izolarea deadline-ului](src/test/java/atf/core/http/transport/UrlConnectionDeadlineIsolationTest.java) verifică într-un JVM separat progresul cu un singur carrier virtual blocat.

[Proiecția console](src/test/java/atf/core/http/ApiExecutorConsoleRedactionTest.java) verifică absența canary-ului în fiecare canal, păstrând request/response originale. [Politica string-urilor JSON](src/test/java/atf/core/security/json/JsonPublicStringRedactionTest.java) acoperă enabled/disabled și măști literale; redactarea nu este detecție universală de secrete.

<a id="configuration-layout"></a>
## Descoperirea fișierului de configurare

`AtfConfigurationFiles` oferă politica comună Core/API/module/Console: la fiecare director caută `atf.yaml`, `atf.yml`, apoi `config/atf.yaml`, `config/atf.yml`, înainte de a trece la părinte. Scope-ul cel mai apropiat câștigă; proprietățile explicite de configurare își păstrează precedența. Execuția directă din IntelliJ poate porni din modul fără override pentru directorul de lucru.
