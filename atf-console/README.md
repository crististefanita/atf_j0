<a id="atf-console--diagnostic-projection"></a>
<a id="atf-console--proiecție-diagnostică"></a>
# ATF Console — proiecție diagnostică

`atf-console` formatează evenimente ATF neutre ca diagnostic configurabil în stdout/stderr. Politicile YAML și JUnit controlează vizibilitatea; apelantul furnizează verdictele, iar publicarea rapoartelor rămâne separată.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

**Trasee rapide:** [Configurare](#configurație-yaml) · [Integrare JUnit](#integrare) · [Copii dinamici](#testare) · [Probă locală](#verificare-rapidă)

`AtfConsoleTestExtension` aplică politica Test Kit `@AtfConsoleMessages` peste `ConsoleSettings`/YAML. Testele dinamice folosesc helperul explicit; probele JUnit Platform acoperă concurența și lifecycle-ul. [Contractul adnotărilor](../docs/practices/ATF_Test_Infrastructure_Annotations.md) definește precedența.

| Intrare | Ieșire | Graniță |
|---|---|---|
| `AtfConsoleEvent` + `ConsoleSettings` | Diagnostic stdout/stderr | Fără artifact HTML |
| Execuție lifecycle | Evenimente | Apelantul furnizează verdictul |
| YAML `reporting.console` | Detalii configurabile | Execuția rămâne neschimbată |
| `@AtfConsoleMessages` | Politică de clasă, inclusiv meta/moștenire | Nu reactivează consola dezactivată global |

Notificarea căii raportului este opt-in și independentă de detaliile testului:

- `REPORT_PUBLISHED` poartă calea absolută a artifactului Extent confirmat; `AtfConsoleReporter` o afișează numai cu opt-in explicit pentru cale.
- Fabricile standard și `configuredStdout()` lasă notificarea căii oprită; `reporting.console.enabled: false` o suprimă.
- `@AtfConsoleMessages` controlează detaliile, nu notificarea căii. Rapoartele comune agregă politica implementată a ownerilor; vezi [contractul adnotărilor Test Kit](../docs/practices/ATF_Test_Infrastructure_Annotations.md#opt-in-pentru-calea-raportului).

| Simptom | Verifică întâi | Graniță |
|---|---|---|
| Lipsesc mesajele/detaliile | [YAML](#configurație-yaml), [integrarea](#integrare) | Vizibilitatea nu calculează verdicte |
| HTML-ul există, dar calea nu este anunțată | [Notificarea căii](#calea-raportului-publicat) | Opt-in separat după publicare |
| Copilul dinamic pierde contextul părinte | [Restaurarea scope-ului](#restaurarea-contextelor-imbricate) | Helperul și extensia au probe de formatter separate |

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Core["Evenimente"] -->|formatează| Console["Console"]
    Config["YAML"] -->|configurează| Console
    Console -->|publică| Output["stdout / stderr"]
    Reporting["Reporting"] -->|transmite| Bridge["Compoziție"]
    Bridge -->|publică| Core
```

<details>
<summary><strong>Legendă — proiecția de consolă</strong></summary>

- Core deține `AtfConsoleEvent` și portul său; Console formatează evenimentele conform `reporting.console`.
- Compoziția de test mapează câmpurile evenimentelor Reporting prin fabrica neutră Core; Console și Reporting nu depind unul de celălalt.
- Extensia JUnit Console consumă Test Kit prin `optional compile`, fără propagare tranzitivă implicită.
- Adaptorul deține diagnosticul, fără Extent, lifecycle de raport sau calcularea verdictului.

</details>

<a id="liability-limits"></a>
<a id="limite-de-responsabilitate"></a>
## Limite de responsabilitate

Compozițiile de test conectează sursele externe la portul Core prin `AtfConsoleEvent.fromExternalEnums(...)`; reporterul consumă evenimente Core și configurația proprie. Adaptorul JUnit folosește separat Test Kit prin dependența `optional compile` declarată în POM.

```text
atf-core       definește AtfConsoleEvent și AtfConsoleSink
atf-core        publică evenimente prin sink-ul opțional
atf-console    formatează evenimentele și citește reporting.console din YAML
atf-console    include lifecycle-ul și extension-ul JUnit opțional
consumer test  adaptează câmpurile evenimentului extern către fabrica Core
atf-reporting  produce numai artifacte HTML/Extent
```

<a id="consumer-contracts"></a>
<a id="contracte-de-consum"></a>
### Contracte de consum

- `AtfConsoleReporter` consumă doar `AtfConsoleEvent` din `atf-core` și
  `ConsoleSettings` din propriul modul;
- Core deține conversia neutră a enumurilor prin `fromExternalEnums(...)`;
  compozițiile test-scoped leagă porturile și păstrează politica per rulare;
- consola și detaliile sunt active implicit, inclusiv când YAML-ul lipsește;
- `reporting.console.detailsEnabled: false` ascunde detaliile și body-urile;
  `reporting.console.enabled: false` oprește întreaga proiecție;
- consola proiectează diagnosticul; calculul verdictului rămâne la ownerul testului.

<a id="liability-on-output-flows"></a>
<a id="responsabilitatea-asupra-fluxurilor-de-ieșire"></a>
### Responsabilitatea asupra fluxurilor de ieșire

- `atf-console` deține singur referințele la `System.out`/`System.err` și
  singurul `println` din proiecția de consolă;
- launcher-ele și test-kit-ul nu primesc `PrintStream` și nu scriu direct;
- consumatorii folosesc `AtfConsoleReporter.configuredStdout()` sau un
  `AtfConsoleSink` injectat;
- `AtfDebugUiLauncher` folosește `info(...)` pentru bootstrap;
- raportarea HTML rămâne renderer-neutrală.

<a id="oop-responsibilities"></a>
<a id="responsabilități-oop"></a>
### Responsabilități OOP

- `AtfConsoleReporter` — adaptor thread-safe către `PrintStream`;
- `AtfConsoleFormatter` — renderer pur al unui eveniment;
- `ConsoleOutputStyle` — glyph-uri în funcție de stream;
- `ConsoleLifecycleState` — nesting și numai nesting;
- niciuna dintre componente nu calculează verdicturi și nu cunoaște HTML/Extent.

Formatterul păstrează secvența:

```text
scenario → phase → request → validation → complete(status, duration-ms)
```

Pentru stream-uri UTF-8 sunt folosite glyph-urile `▶`, `•` și statusurile vizuale. Pentru `System.out` pe Windows/IDE se folosește fallback ASCII (`>`, `-`, `PASS`, `FAIL`, `WARNING`) când encoding-ul real nu poate reda glyph-urile. Body-urile trebuie să fie deja redacted înainte de publicare.

<a id="yaml-configuration"></a>
<a id="configurație-yaml"></a>
## Configurație YAML

Loaderul `AtfConsoleConfigurationLoader` citește numai secțiunea consolei din `atf.yaml`; nu parsează `reporting.extent` și nu are dependență către `atf-reporting`:

```yaml
reporting:
  console:
    enabled: true
    detailsEnabled: true
```

Ordinea de rezolvare este explicită: context injectat, proprietatea `atf.report.config`, variabila `ATF_REPORT_CONFIG`, apoi căutare ascendentă după `atf.yaml`/`atf.yml`. Configurația este citită o singură dată la bootstrap și devine `AtfConsoleConfiguration` immutable.

Lansarea din Maven și IntelliJ folosește aceeași politică. Nu sunt necesare VM options pentru detalii; fișierele temporare ori testele de renderer care cer liniște pot injecta explicit un sink `noOp`. Body-urile publicate trebuie să fie deja redactate înainte să ajungă la formatter.

- `ConsoleDefaultsGovernanceTest` din `atf-tests` protejează fallback-ul,
configurația rezolvată din directoarele modulelor și composition root-urile UI/API. Testele modulului verifică efectiv output-ul și override-ul `false`.

<a id="integration"></a>
<a id="integrare"></a>
## Integrare

Un composition root injectează explicit sink-ul:

```java
var settings = AtfConsoleConfigurationLoader.load().settings();
var console = AtfConsoleReporter.configuredStdout();
var module = ApiModuleFactory.create(config, console);
```

Suportul JUnit este opțional și se află în subpachetul `atf.console.junit` din același artefact; folosește loaderul consolei și nu importă `atf-reporting`. `HtmlReportSession` și `ExtentReportSession` acceptă în continuare un `AtfConsoleSink` explicit, dar constructorii lor impliciți folosesc `noOp`.

<a id="path-of-the-published-report"></a>
<a id="calea-raportului-publicat"></a>
### Calea raportului publicat

`@AtfReportPath` din `atf-test-kit` controlează separat mesajul final cu calea raportului. Extension-ul JUnit rezolvă declarațiile directe, meta-adnotările și moștenirea.

- Fără opt-in, calea nu este afișată.
- Mesajul apare numai după închiderea sesiunii Reporting și verificarea fișierului final.
- `reporting.console.enabled` rămâne autoritar; `@AtfConsoleMessages` nu activează opt-in-ul pentru cale și `OFF` nu îl suprimă.
- Lifecycle-ul obișnuit și `dynamicTest(owner, ...)` păstrează aceeași separare a politicilor.
- Calea este cea absolută, normalizată, emisă de sesiune; mesajul o păstrează integral, inclusiv spații și Unicode. Plafonul de 240 aparține preview-urilor aserțiunilor.

Pentru un artifact partajat, fiecare owner trebuie înregistrat într-un `AtfReportPathOptIn` înainte de publicare.

- Oricare owner activ cere o singură notificare, indiferent de ordine.
- `ShopE2eTestSupport` compune raportul suitei; `AutoExRunFactory` deține resursa E2E root.
- Sink-ul final este separat de mesajele lifecycle ale primei metode.
- Generarea raportului și verdictul testului nu depind de notificare.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["Owneri"] -->|declară| Policy["Policy Kit"]
    Policy -->|include| Sink["Console sink"]
    Session["Reporting close"] -->|publică| Final["Publicat"]
    Final -->|calea sesiunii| Sink
    Yaml["YAML Console"] -->|permite| Sink
    Sink -->|o singură dată| Output["Cale absolută"]
```

<details>
<summary><strong>Legendă — notificare la ownerul final</strong></summary>

- Ownerii Jupiter declară politica Kit; componenta asociază sincronizarea clasei cu sesiunea deținută.
- Rapoartele comune agregă opțiunile tuturor ownerilor: cel puțin un owner activ trebuie să solicite notificarea căii.
- Numai publicarea finală verificată emite `REPORT_PUBLISHED`; `flush()` nu anunță finalizarea. YAML controlează în continuare vizibilitatea.
- Sink-ul Console afișează calea absolută o dată per artifact. Wrapperele dinamice transmit evenimentul resursei explicite fără raport per copil.

</details>

Pentru probele launcherelor, `AtfConsoleOutputCapture.capture(action, observer)` ține observarea fluxului de proces în Console și îl restaurează inclusiv la excepție.

- Helperul observă sincron liniile `println` la emitere și returnează output-ul capturat.
- Capturile cooperante sunt serializate; rulările fără legătură nu trebuie să scrie concurent.
- Consumerii verifică artifactul și politica, fără să preia ownership-ul `stdout`.

<a id="testing"></a>
<a id="testare"></a>
## Comenzi de guvernanță

| Comandă | Lansator Console | Rezultat |
|---|---|---|
| Modificări protejate ale testelor | [`TestChangeMain`](src/main/java/atf/console/governance/TestChangeMain.java) | Verdictul, amprenta sau reporterul nativ pe stdout. Respingerea merge pe stderr cu codul 1. |
| Dovezi pentru selecție | [`SelectionEvidenceMain`](src/main/java/atf/console/governance/SelectionEvidenceMain.java) | Rezumatul recipisei pe stdout. O rulare validă, dar necalificată, iese cu codul 2. |

Pune Console și Governance Kit g18 pe classpath-ul lansatorului J0. Păstrează argumentele comenzilor. La migrarea de la g17, consumatorii pot transmite fluxurile proprii metodelor `run` și prelua codul returnat în lansator.

## Testare

<a id="restoration-of-nested-contexts"></a>
<a id="restaurarea-contextelor-imbricate"></a>
### Restaurarea contextelor imbricate

Extensia JUnit și `AtfConsoleTestContext.dynamicTest(...)` salvează binding-ul thread-ului înaintea copilului și îl restaurează în finally. După PASS, FAIL sau SKIP, corpul părintelui folosește același lifecycle și sink; după ownerul exterior binding-ul revine la absență. Lansarea Jupiter imbricată respectă aceeași regulă, fără fallback global în mijlocul testului.

[NestedConsoleContextIntegrationTest](src/test/java/atf/console/junit/NestedConsoleContextIntegrationTest.java) probează nesting-ul dinamic și extensia reală; probele existente păstrează izolarea paralelă și independența notificării de path față de politica mesajelor.

Testarea este împărțită după responsabilitate:

- `AtfConsoleReporterTest` — nesting, statusuri, durată (`ms` până la `300 ms`,
  apoi `s`), redaction boundary, pretty-print, detalii și fallback ASCII/UTF-8;
- `ConsoleLifecycleStateTest` — tranziții de nesting și completarea defensivă
  la adâncime zero;
- `AtfConsoleMessagePolicyResolverTest` și `AtfConsoleMessagePolicyTest` —
  rezolvare, precedență și maparea policy-ului la `ConsoleSettings`;
- `AtfConsoleConfigurationLoaderTest` — descoperire, precedență și rezolvarea căilor
  și validarea boolean-urilor;
- `AtfConsoleTestExtensionIntegrationTest` — `@AtfIntegrationTest`, callback-uri
  Jupiter reale prin `EngineTestKit`, inclusiv invocări dinamice și concurente;
- `AtfReportPathPolicyResolverTest` din Test Kit și `AtfReportPathOptInTest`
  din Console — `@AtfUnitTest`, politici locale, conflicte și agregare indiferent de ordinea ownerilor;
- testele de execuție — publicarea separată a evenimentelor.
- `AtfReportPathLifecycleIntegrationTest` — lifecycle obișnuit/dinamic cu `OFF`,
  opt-out și întrerupătorul global, păstrând calea completă.

- Jupiter nu rulează `BeforeEachCallback`/`TestWatcher` pentru fiecare copil din `@TestFactory`.
- Pentru verdict și lifecycle per copil, folosește `AtfConsoleTestContext.dynamicTest(owner, displayName, body)`.
- Factory-ul nu primește un start/end fals; helperul finalizează fiecare copil cu PASS, SKIP sau FAIL.
- Copiii construiți direct cu `DynamicTest.dynamicTest` nu au proiecție console per-copil.

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

| Decizie | Sursă și limită |
|---|---|
| Proiecție de diagnostic din evenimente typed | [sursa ownerului](src/main/java/atf/console/AtfConsoleReporter.java); probă: [AtfConsoleReporterTest](src/test/java/atf/console/AtfConsoleReporterTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Output-ul consolei nu constituie verdict ori dovadă de publicare HTML. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-console -am "-Dtest=AtfConsoleReporterTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară trecerea întregului modul. Output-ul consolei nu constituie verdict ori dovadă de publicare HTML.

</details>


## Library publication

J0 păstrează implementarea și catalogul complet de teste native. J1–J6 folosesc același JAR publicat și POM fără părinte direct în lib, fără modul sursă paralel.

[Consumul bibliotecilor platformei](../docs/architecture/ATF_Platform_Libraries.md) definește fixarea versiunii Core, puntea Kit opțională Console, bootstrap-ul Maven/IntelliJ și acceptanța JAR fizică. Dovezile pachetului rămân lângă artefactul producătorului în TMP propriu.

<a id="configuration-layout"></a>
## Descoperirea fișierului de configurare

Console folosește `AtfConfigurationFiles` din Core: YAML-ul din rădăcină înaintea folderului `config` la fiecare nivel, cu prioritate pentru scope-ul apropiat. `atf.report.config` și `ATF_REPORT_CONFIG` suprascriu în continuare descoperirea; un fișier explicit lipsă produce eșec, fără fallback la valori implicite.
