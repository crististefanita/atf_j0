<a id="atf-reporting--independent-extent-artifact-library"></a>
<a id="atf-reporting--bibliotecă-autonomă-pentru-artefacte-extent"></a>
# ATF Reporting — bibliotecă autonomă pentru artefacte Extent

`atf-reporting` randează dovezi tipizate și verdicte ale consumatorului ca HTML Extent/fallback auditabil. Deține modelele semantice, resursele și publicarea, independent de execuția API, browser și fixture-uri de aplicație.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

**Trasee rapide:** [Adopție JAR](#consumarea-bibliotecii-ca-jar) · [Arbore și ownership](#contractul-raportului) · [Aserțiuni și buget](#proiecția-sigură-a-aserțiunilor) · [Timing](#timing-e2e-la-ownerul-runtime) · [Tabele](#lizibilitatea-dovezilor-în-panouri-înguste) · [Verificare și limite](#verificare-rapidă)

- **Publicare:** consumatorii furnizează date tipizate, verdicte și politica de output; biblioteca deține contractele, modelele semantice, rendererii, CSS/JavaScript-ul inclus și artifactele finale.
- **Adopție:** [consumatorul binar minim](docs/README.md#minimal-binary-consumer) folosește JAR-ul fizic și dependențele runtime declarate, fără Core, Kit sau sursele producătorului.
- **Verificare:** testele native protejează contractele standalone; [Reporting Tests](../atf-reporting-tests/README.md) deține compoziția API/mock și acceptanța browser.

[Contracte și feedback](#contracte-și-feedback) direcționează regulile semantice/de afișare; [atlasul de cod](src/main/java/atf/reporting/README.md) mapează intrările, invariantele, sursele și probele.

<a id="consular-use-of-the-library-as-jar"></a>
<a id="consumarea-bibliotecii-ca-jar"></a>
## Consumarea bibliotecii ca JAR

[Contextul portabil al bibliotecii](docs/README.md) leagă intrările consumate, limitele și probele extracției folosind numai destinații din modul. Acesta este un punct de pornire pentru sursa extrasă; pregătirea release-ului rămâne separată.

Biblioteca se compilează pentru **Java 21**. Artefactul Maven este un JAR thin:

- aplicația îl consumă împreună cu dependențele runtime rezolvate din POM;
- compiler, Surefire și pluginul JAR au versiuni explicite; timestamp-ul
  artifactului este normalizat pentru build-uri reproductibile;
- FreeMarker este dependență directă a adaptorului Spark, cu versiune fixată;
- Jsoup 1.23.2 parsează local artifactul pentru inspecție; nu execută JavaScript și nu accesează rețeaua;
- `atf-reporting-tests` rămâne modul intern de verificare, fără a intra în
  dependențele runtime ale aplicației.

```xml
<dependency>
    <groupId>atf.api</groupId>
    <artifactId>atf-reporting</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

| Intrare | Responsabilitate |
|---|---|
| `AtfReportPorts` și modelele typed | consumerul furnizează observațiile și verdictul; biblioteca conservă și publică dovezile |
| `ExtentReportSession` | rendererul Extent și publicarea finală la `close()` |
| `HtmlReportSession` | rendererul fallback; are propriul lifecycle de publicare |
| `UiExtentReportOptions` / `UiExtentReportSession` | profilul de evidence și compoziția checkpoint-urilor, fără browser sau executor HTTP |

<details>
<summary><strong>Exemplu Java — raport din observație furnizată de aplicație</strong></summary>

```java
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import java.nio.file.Path;
import java.util.List;

public final class ReportExample {
    public static void main(String[] args) {
        if (args.length != 2) throw new IllegalArgumentException("Expected: output.html observed-state");
        String expected = "ready";
        String actual = args[1];
        boolean passed = expected.equals(actual);
        var status = passed ? AtfReportStatus.PASS : AtfReportStatus.FAIL;
        try (var session = new ExtentReportSession(Path.of(args[0]), ReportingSettings.defaults());
             var scenario = session.startScenario("ConsumerExample", "the observed state is ready", List.of("component"));
             var phase = scenario.startPhase("TEST BODY");
             var checks = phase.startAssertionStep("Component assertions")) {
            checks.assertions(List.of(new AtfAssertion("Observed state", expected, actual, passed)));
            checks.complete(status);
            phase.complete(status);
            scenario.complete(status);
        }
        if (!passed) throw new AssertionError("Observed state differs; inspect the generated report");
    }
}
```

- Observația și comparația sunt ale aplicației; exemplul nu execută un test
  business în interiorul bibliotecii și nu are nevoie de module ATF suplimentare.
- Scope-urile sunt închise copil → părinte; artifactul final Extent este
  disponibil după închiderea sesiunii. `flush()` nu înlocuiește acel `close()`.
- Coordonatele descriu versiunea de dezvoltare din POM; publicarea unei versiuni
  release și garanțiile de compatibilitate cer criteriile de mai jos.

</details>

JAR-ul autonom are un [API public declarat](#supported-public-api). [Reporting Tests](../docs/feedback/reporting/ATF_Reporting_Tests_Feedback.md) deține probele independente pe JAR și în browser.

<a id="reporting-publication"></a>
<a id="publicarea-reporting"></a>
### Publicarea Reporting

| Rută | Calificare |
|---|---|
| Producător | Temurin 21 pe Windows x64, două builduri curate cu JAR și POM identice octet cu octet |
| Consumator Maven pe JAR fizic | Temurin 21 și Microsoft OpenJDK 21 pe Windows x64, cu aceeași pereche Maven |
| Compatibilitate | Rulează clientul compilat cu JAR-ul anterior și apoi recompilat cu noul JAR. Verifică perechea în J1. |

~~~mermaid
flowchart LR
A["Sursă fixată în Git"] -->|intră în| B["Două builduri curate"]
B["Două builduri curate"] -->|produc| C["JAR și POM"]
C["JAR și POM"] -->|alimentează| D["Consumatori independenți"]
B["Două builduri curate"] -->|confirmă| E["Octeți identici"]
D["Consumatori independenți"] -->|emit| F["Recipisă de release"]
~~~

<details>
<summary><strong>Legendă pentru publicare</strong></summary>

- Octeții identici califică producătorul.
- Rezultatele consumatorilor susțin recipisa de release.

</details>

J0 publică două fișiere, JAR-ul subțire și POM-ul autonom. Recipisa indică sursa din Git, iar acest ghid este referința API. Câmpul de licență rămâne necompletat în POM.

La schimbarea versiunii Java sau a unui furnizor, repetă buildurile curate cu instrumentele declarate, rulează toate probele de consum și consemnează acoperirea în dosarul de release. [Pachetul curent, operatorul și dovezile](../release/reporting/README.md)

<a id="supported-public-api"></a>
<a id="api-public-sustinut"></a>
## API public susținut

[Manifestul versionat](src/main/resources/META-INF/atf/reporting-api-v1.txt) enumeră semnăturile JVM susținute și este inclus în JAR.

| Graniță | Contract |
|---|---|
| Puncte de intrare | Folosește sesiunile Extent sau HTML, fațada de audit al aserțiunilor și opțiunile UI tipizate. Apelantul deține datele, configurația și verdictul. |
| Extensii | Porturile neutre primesc dovezi tipizate. Apelează `requireCapabilities(...)` pe portul care deține dovada obligatorie înainte de publicare. Refuzul `UnsupportedOperationException` enumeră capabilitățile lipsă. |
| Punți de compatibilitate | Fabricile UI existente, JSON legacy, `execution(Object)` și constructorul `Failures` cu patru argumente își păstrează semnăturile. Pentru clienți noi folosește opțiuni UI și date de execuție tipizate. |
| Modele | Manifestul include semnăturile modelelor publicate. `JourneyAggregate` păstrează numele binar existent. La recompilare, un record pattern urmează numărul și ordinea componentelor declarate. |
| Implementarea rendererului | Manifestul delimitează compatibilitatea pentru consumatori. Compoziția randării, resursele și integrarea cu furnizorii evoluează odată cu implementarea. |

| Port Extent și fallback | Dovezi opționale |
|---|---|
| Fază | Durata execuției, observație, pas de aserțiuni și diagnostic de execuție |
| Cerere | Captură, acțiuni UI, execuția cererii și agregat de rețea |
| Validare | Captură, captură multimedia, acțiuni UI și cerere imbricată |

Un adaptor simplu pornește cu capabilitățile opționale nedeclarate și păstrează suportul existent pentru observații. Califică fiecare capabilitate declarată în HTML-ul final, pe profilul selectat.

[Verificarea perechii](../atf-tests/tools/reporting-api-compatibility.ps1) rulează clientul deja compilat și îl recompilează pe candidat. O livrare păstrează semnăturile susținute și punțile versiunii anterioare. O rupere planificată cere versiune explicită de contract și rută de migrare înainte de livrare.

<a id="choose-adoption-route"></a>
<a id="alege-traseul-de-adopție"></a>
## Alege traseul de adopție

| Cititor | Intrare | Dovada de urmărit |
|---|---|---|
| aplicație care consumă JAR-ul | [context portabil](docs/README.md) → [exemplu minim](#consumarea-bibliotecii-ca-jar) | input typed, verdict și artifact disponibil după close |
| maintainer de semantică | [modele și proiecții](#modelele-semantice-și-proiecția-comună) | aceeași populație în Tests, Fails și Overview |
| maintainer de publicare | [lifecycle](#publicare-și-ieșire) și [atlas local](src/main/java/atf/reporting/README.md) | ownership, cauza primară și output anterior protejat |
| autor de probe | [Reporting Tests](../atf-reporting-tests/README.md) | sursa izolată, JAR-ul fizic și browserul au gate-uri distincte |

Linkurile spre `../docs` și modulele vecine descriu integrarea în reactorul ATF. Intrarea portabilă folosește destinații interne bibliotecii; migrarea întregii documentații și livrarea ei în distribuție rămân criterii de release.

Compilarea izolată, consumul JAR-ului fizic și randarea au verificări distincte. [Contractul API public](#supported-public-api) definește garanțiile fiecărui punct de intrare susținut.

<a id="limits-of-the-autonomous-library-and-the-canonical-consumer"></a>
<a id="limitele-librăriei-autonome-și-consumatorul-canonic"></a>
## Limitele librăriei autonome și consumatorul canonic

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumer[consumer] -->|consumă| Contract[public contract]
    Contract -->|expune| Model[semantic model]
    Model -->|alimentează| Renderer[renderer]
    Renderer -->|publică| Artifact[Extent / HTML]
    Vendor[biblioteci externe] -. runtime .-> Renderer
```

<details>
<summary><strong>Legendă — boundary-ul standalone</strong></summary>

- `Contract → Model → Renderer → Artifact` este traseul de publicare al bibliotecii; apelanții furnizează date tipizate și verdicte.
- `atf-reporting-tests` este consumatorul canonic pentru compoziția ATF. Orice aplicație poate folosi API-ul public.
- Jackson, ExtentReports, FreeMarker și Jsoup sunt dependențe externe declarate în POM-ul standalone.
- Execuția API/mock, controlul browserului, orchestrarea JUnit și fixture-urile aplicațiilor rămân în afara producției.

</details>

| Suprafață | Responsabilitate | Limită |
|---|---|---|
| `src/main` | librăria producție și artifactul publicat | fără dependențe către module ATF, browser sau fixture de business |
| `src/test` | guard-uri, contracte standalone și auditul sursei Java | fără mock, Playwright sau endpoint live; compoziția este la Reporting Tests |
| `atf-reporting-tests` | consumatorul canonic pentru component/integration API și UI/E2E | nu intră în JAR-ul reporting |
| alte module | pot consuma API-ul public pentru normalizarea modelelor la boundary-ul propriu; nu înlocuiesc composition root-ul canonic | policy-ul rămâne în consumer, iar cuplajele test-scope se urmăresc separat în feedback |

<details>
<summary><strong>Dovadă standalone, adopție și limită de decuplare</strong></summary>

- POM-ul fără părinte `atf-reporting/pom.xml` nu necesită parent-ul reactorului sau artifacte ATF la runtime. Contractele native din `src/test` rămân în afara JAR-ului.
- Contractele tipizate, înregistrările imutabile, porturile și snapshot-urile alimentează rendererul. Clasele publice `atf.reporting.*` includ și implementare; inventarul API susținut are [criteriu separat](../docs/feedback/ATF_Reporting_Feedback.md#report-public-api-43--suprafață-susținută-și-ownership).
- `ReportModelAdapters` normalizează prin reflecție cererea, execuția/retry/proveniența, aserțiunile, acțiunile UI și statusurile fără dependență compile de `atf-core`. `ReportQueryParameters` deține decodarea URI.
- `CoreReportPortsAdapter`, exclusiv de test/compoziție, reutilizează maparea. Consumatorii de producție pot folosi adaptoarele publice la granița de normalizare; execuția, verdictele, acțiunile UI și contextul aplicației rămân la ownerii lor.
- Urmărește cuplajele de test din afara compoziției canonice în [feedback-ul activ](../docs/feedback/README.md).
- Controalele native localizează modulul din propriul CodeSource, independent de numele checkout-ului sau directorul de lucru.
- `ReportingLibraryDistributionIntegrationTest` copiază modulul în TMP nou, îl împachetează cu testele native și consumă JAR/POM-ul efectiv din alt proiect Maven. Verifică hash-ul încărcat, dependențele tranzitive și refuzul ambilor rendereri pentru un JAR fără o resursă.
- Compoziția completă și oracolele browser rămân în `atf-reporting-tests`.

</details>

<a id="the-reliability-of-the-query-contract"></a>
<a id="fidelitatea-contractului-query"></a>
## Fidelitatea contractului query

`ReportQueryParameters` păstrează perechile și numărul aparițiilor. Conversia unui model extern citește colecția `values()` înaintea view-ului legacy `asMap()`; un accessor defect este refuzat explicit. `asMap()` păstrează numai ultima valoare pe nume și este destinat compatibilității, nu validării.

- `ReportRequest.queryParameters()` și builderul typed păstrează perechile
  complete, inclusiv prin `toBuilder()` și adaptorul Core/reflection. `query()` rămâne view-ul legacy last-value; constructorii existenți rămân disponibili.
- Semnătura sortează numele, păstrează ordinea aparițiilor aceluiași nume și
  maschează valorile sensibile conform politicii existente. Este identitate de grupare a dovezii sigure, fără autoritate pentru selecție business ori replay.
- Când UI elimină toate valorile query, captura păstrează numai o amprentă
  opacă. `ReportRequest.queryFingerprint()` conservă această identitate prin mapper, `toBuilder()` și trace; HTML-ul ascunde digestul și declară query-ul necapturat, fără un parametru `redacted-query` fabricat. Inputul legacy care a pierdut deja identitatea nu poate fi reconstruit.

- Potrivirea este un subset cu multiplicitate: `tag=red&tag=blue` cere ambele
  perechi, iar două apariții identice cer două apariții observate.
- Parametrii suplimentari și permutările sunt acceptați. Decodarea URI păstrează
  valorile goale, Unicode și delimitatorii codificați; separatoarele goale sunt ignorate.
- Auditorul verifică query-ul și fără metadate randate. Un candidat păstrat
  pentru diagnostic nu devine conform când query-ul lipsește sau este greșit. Alegerea după status nu elimină această încălcare.
- Contractele fără query păstrează compatibilitatea cu URL-ul absent. Eticheta
  `key()` este lizibilă; adaptoarele păstrează separat asocierea cu sursa.

Probele sunt în [Reporting Tests](../atf-reporting-tests/README.md#fidelitatea-query-ului-și-asocierea-mock), inclusiv proiecția FAIL în Extent și fallback. Acest contract nu schimbă layout-ul raportului.

<a id="typed-model"></a>
<a id="modelul-tipizat"></a>
## Modelul tipizat

Regula permanentă este:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Vocabulary[vocabulary]
    Runtime[typed model]
    Serialize[builders + assets]
    Audit[contract audit]
    Publish[publication adapters]
    Vocabulary -->|definește| Serialize
    Runtime -->|alimentează| Serialize
    Serialize -->|trece prin| Audit
    Audit -->|publică prin| Publish
```

<details>
<summary><strong>Legendă — vocabular, modele și renderer</strong></summary>

- enum-urile și constantele dețin vocabularul finit: tag, class, attribute, view, status și token;
- `AtfReportHtmlVocabulary.element(...)` și `voidElement(...)` compun elementele fără
  a reintroduce tag-uri raw în view-uri; `HtmlReportShell` deține exclusiv shell-ul fallback (`html/head/body/meta/title/style/script`);
- POJO-urile/record-urile immutable dețin datele runtime: request, JSON, evidence și checks;
- builder-ele și renderer-ele transformă modelul în HTML/CSS/JavaScript;
- validatorii verifică output-ul, iar adapterele îl publică; valorile dinamice nu devin enum-uri artificiale.
</details>

| Tip de informație | Responsabil | Regulă |
|---|---|---|
| tag, clasă, atribut, element, vedere, status | `AtfReportHtmlVocabulary`, `HtmlReportShell`, `AtfReportAsset`, `ExtentReportRuntimeVocabulary`, `AtfReportStatus` | enum/constant unic; `element(...)`/`voidElement(...)` păstrează forma HTML; `displayValue()` produce valoarea lowercase pentru CSS/filter; fără literali distribuiți |
| culori și geometrie | `AtfReportColors`, `AtfReportCssSelectors`, theme tokens | token stabil; output CSS determinist |
| CSS evidence | `AtfUiEvidenceCss` și providerii theme/evidence | selectorii și token-urile sunt typed; stylesheet-ul este asset CSS nativ, iar valorile dinamice sunt doar placeholder-e de compoziție |
| module JavaScript | `HtmlReportScriptModule`, builders și runtime section modules | ordine și ownership explicite |
| fields, body JSON, screenshot, checks | `ReportField`, `ReportJsonBody`, `ReportScreenshot`, `ReportCheck` | records/POJO immutable; serializerul legacy este boundary |
| scenarii și faze | `ReportExecutionModel`, `AtfReportSemanticSnapshot` | arbore semantic, nu markup |
| propoziții, URL-uri, payload-uri, valori de test | input runtime | nu se transformă artificial în enum-uri |

<details>
<summary><strong>Politica tag-urilor și adnotărilor</strong></summary>

- **normalizare** — `trim` → eliminare valori goale/null → lowercase cu
  `Locale.ROOT` → deduplicare în ordinea primei apariții;
- **proiecție** — lista canonicală ajunge în categoriile Extent, snapshot-ul
  semantic și filtrele JavaScript legacy;
- **publisher** — trece prin `ReportTagNormalizer`; nu apelează direct
  `assignCategory` cu input brut;
- **statusuri** — `PASS`, `FAIL`, `WARNING`, `SKIP` și `INFO` sunt verdicturi
  typed în `AtfReportStatus`; `CLEAR` rămâne filtru UI separat;
- **proof** — testele component/integration ale acestei politici aparțin
  [consumerului specializat](../atf-reporting-tests/README.md), nu sunt duplicate în README-ul bibliotecii.

</details>

<a id="semantic-models-and-common-projection"></a>
<a id="modelele-semantice-și-proiecția-comună"></a>
## Modelele semantice și proiecția comună

<details>
<summary><strong>Modelele semantice și proiecția comună</strong></summary>

Codul păstrează două modele immutable cu responsabilități locale distincte, legate printr-o proiecție comună. Astfel nu este nevoie să forțăm rendererul Extent și fallback-ul să împartă aceeași structură internă:

| Model | Rol |
|---|---|
| `AtfReportSemanticSnapshot` | populația lifecycle-ului Extent: class → scenario → phase → node |
| `ReportExecutionModel` | arborele fallback: scenario → phase → request/validation și proiecțiile `Overview`, `Categories`, `Failures` |

`AtfReportSemanticSnapshot.from(ReportExecutionModel)` este adaptorul comun:

- fallback-ul îl folosește pentru `semanticSnapshot()`;
- sesiunea eșuează înainte de render dacă snapshot-ul derivat din arbore diferă
  de recorderul lifecycle;
- proiecția păstrează package-ul, metadata request/response JSON, validations și
  numărul de acțiuni/screenshot-uri;
- testul semantic compară Extent și fallback pe arborele
  `class → scenario → phase → request → validation`;
- modelele rămân separate: `Overview/Categories/Fails` sunt specifice fallback-ului,
  iar snapshot-ul este contractul comun renderer-neutral.

`ReportExecutionModel.projections()` colectează aceeași populație într-o singură traversare renderer-neutrală și returnează `ReportExecutionProjections`.

- fațadele `overview()`, `categories()` și `failures()` rămân pentru
  compatibilitate;
- composition roots și validatorii noi pot transmite agregatul complet, fără
  să aleagă proiecții din surse diferite;
- agregatul este pur: nu deține lifecycle state și nu modifică arborele immutable;
- recorderul mutabil și proiecția rămân responsabilități separate.

<a id="time-displayed-and-file-timestamp"></a>
<a id="ora-afișată-și-timestamp-ul-fișierului"></a>
### Ora afișată și timestamp-ul fișierului

[Durata scenariului și suma pașilor](../docs/reporting/ATF_Large_Report_Navigation.md#scenario-duration)

- Ora vizibilă folosește `HH:mm:ss`, fără `AM/PM`, în navbar, Overview, Tests,
  loguri și Categories; data/ora completă folosește `yyyy-MM-dd HH:mm:ss`.
- `ExtentReportTimestampReporter` adaptează numai prezentarea Spark, inclusiv
  expresia Categories a vendorului, în memorie. Nu schimbă JAR-ul, instanții, fusul orar, duratele sau payload-urile.
- `ReportingTimestampComponentTest`, în `atf-reporting-tests`,
  verifică miezul nopții, prânzul, orele de după prânz și sesiunea canonică. Este probă `@AtfComponentTest`; biblioteca standalone rămâne independentă de Test Kit; proba browser nu intră în inventarul finit al testelor standalone.
- Politica numelui fișierului este separată de ora afișată; opțiunile sale sunt în
  [contractul de output](../docs/reporting/ATF_Reporting_Contract.md#numele-raportului-și-diferențierea-rulărilor).

<a id="zoom-for-overview--system"></a>
<a id="instantaneu-tipizat-pentru-overviewsystem"></a>
### Instantaneu tipizat pentru Overview/System

Configurația relevantă a unui run se publică printr-un snapshot allowlist-uit, nu prin dump-ul arbitrar al YAML-ului:

```java
var environment = ReportEnvironmentSnapshot.builder()
        .put(ReportEnvironmentField.ENVIRONMENT, "LOCAL")
        .put(ReportEnvironmentField.PROFILE, "users-posts")
        .put(ReportEnvironmentField.UI_TIMEOUT, "20 s")
        .build();
```

`ReportUiEnvironment` din `configuration.ui` formatează câmpurile operaționale comune AutoEx/Shop: browser, țintă, timeouts și politici efective de evidence. Consumerul furnizează valori rezolvate și adaugă numai semantica sa API; formatterul nu citește YAML, JVM, Playwright sau adnotări JUnit.

Regulile snapshot-ului typed sunt explicite:

- `ReportEnvironmentField` deține vocabularul și clasificarea semantică:
  `Run`, `Targets`, `Browser`, `Time`, `Flow`, `Auth`, `Network`, `Evidence` și `Reporting`. Grupurile sunt metadate, nu headere vizuale.
- `Overview/System` afișează o listă plată de perechi label/value. `Client` este
  metadata operațională din grupul `Browser`; `Suite` și alte detalii contextuale nu ajung în această secțiune.
- Fallback-ul generic pentru `Client` este `Configured per execution`; Reporting
  nu presupune că orice run folosește ApiTransport. Composition root-ul declară valoarea concretă (de exemplu browserul UI) numai când cunoaște canalul efectiv.
- `ReportEnvironmentSnapshot` este immutable, ignoră valorile goale și separă
  `displayValues()` (context typed) de `systemDisplayValues()` (allowlist-ul operațional pentru `Overview/System`). `ReportEnvironment` aplică redaction la boundary-ul Extent.
- Pentru o sesiune partajată, composition root-ul apelează
  `includeScenarioEnvironment(snapshot)` cu datele rezolvate ale fiecărui scenariu. `ReportEnvironmentSnapshot.common(...)` păstrează valorile comune; diferențele sau câmpurile absente la un frate devin `Mixed — varies by scenario`. Primul scenariu nu reprezintă implicit întreaga suită.
- `ReportEvidenceProfile.actionDetailsMode` se transmite până la scope-ul care
  publică acțiunile, inclusiv setup, unified flow și failure. Frații pot alege independent `included-collapsed` și `summary-only`; modelele fallback de validation păstrează aceeași politică. Selectarea summary-ului nu șterge acțiunile înregistrate și nu elimină screenshot-ul permis.
- Overload-urile vechi cu `Map<String,String>` rămân pentru compatibilitate și
  migrare. Codul nou preferă snapshot-ul typed, evitând chei arbitrare, duplicate și valori tehnice neacționabile în `System/Environment`.
- Snapshot-ul nu înlocuiește evidence-ul observat: request/response, retry,
  screenshot și verdictul rămân în `TEST BODY`; `Overview/System` descrie numai configurația operațională efectivă a run-ului.
- `Suite`, `Test package`, `Flow`, `Fixture`, `Checkout` și payload-ul business
  nu se publică în `Overview/System`.

`ReportGherkinSequence` este o primitivă opțională de compoziție pe scenariu. Ea transformă o ancoră repetată în `AND`, păstrează `AND`/`BUT` explicite și lasă consumerul să declare grupurile business; rendererul nu rescrie narațiunea. AutoEx transmite rezultatul unic atât checkpoint-ului, cât și corelării lui.

Un consumer nou folosește contractele publice la nivelul la care există datele:

| Date furnizate de consumer | Contract typed | Publicare |
|---|---|---|
| configurație operațională per run | `ReportEnvironmentSnapshot` | `ExtentReportSession` sau `UiExtentReportOptions.environment(...)`; System primește doar câmpurile allowlist-uite și redacted |
| cauzalitate per exchange | `ReportTraceMetadata` în `ReportExecutionEvidence` | `AtfReportPorts.Request.execution(...)`; request/response/execution rămân împreună în pasul care le-a cauzat |

Consumerul construiește valorile la composition root; rendererul nu deduce business facts din titlu sau YAML. Cele două contracte nu sunt reunite într-un provider de sesiune: trace-ul poate varia la fiecare exchange, în timp ce snapshot-ul System este stabil pe durata raportului. Contractul combinat este verificat cu un consumer sintetic în `ReportTraceMetadataRenderingTest`.

</details>

<a id="atomic-start-of-scenarios-and-phases"></a>
<a id="pornirea-atomică-a-scenariilor-și-fazelor"></a>
## Pornirea atomică a scenariilor și fazelor

- Tag-urile caller-owned și profilul scenariului sunt validate înainte de
  crearea nodurilor; un argument invalid nu lasă un nod fără handle utilizabil.
- Dacă pornirea semantică eșuează după crearea nodului Extent, compensarea
  retrage scenariul/faza și rădăcina de clasă nouă rămasă goală. Cauza inițială rămâne primară; un eșec secundar de compensare este păstrat ca `suppressed`.
- Sink-ul Console este diagnostic best-effort: excepțiile runtime la notificare
  nu întrerup lifecycle-ul și nu inventează verdicturi sau exchange-uri HTTP.
- `TestRunInitialization` închide doar resursele pentru care a primit handle;
  atomicitatea internă Reporting nu este delegată consumerului sau Test Kit-ului.

`ExtentReportSessionLifecycleTest` și `ReportEvidenceProfileIntegrationTest` protejează argumentele invalide, eșecul injectat după mutația Extent, compensarea secundară și reutilizarea sesiunii. Probele sunt locale și deterministe; nu necesită endpoint extern sau journey de produs.

<a id="the-commission-shall-adopt-implementing-acts-laying-down-the-rules-for-the-application-of-this-regulation"></a>
<a id="cauza-publicării-și-scope-urile-deținute"></a>
## Cauza publicării și scope-urile deținute

Publicarea directă și `UiFailureEvidencePublisher` folosesc același protocol `ReportPublicationScope`: cauza inițială este păstrată când închiderea dovezii eșuează. Proiecția exchange-urilor aparține colaboratorului intern `ApiEvidencePublisher`; fațada, modelele și API-ul consumerilor rămân aceleași.

| Situație | Cauză propagată | Închidere |
|---|---|---|
| Body sau complete eșuează | aceeași instanță inițială, inclusiv `Error` | fiecare scope achiziționat se închide o dată |
| Body/complete și close eșuează | inițiala cu eroarea close în suppressed | fără reluarea publicării |
| Numai close eșuează | aceeași eroare close | fără complete suplimentar |
| Close aruncă aceeași instanță ca body | inițiala, fără self-suppression | o singură încercare close |
| Achiziția copilului eșuează | aceeași eroare de achiziție | se închide părintele deținut, fără close pe copilul neobținut |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":6,"diagramPadding":20}}}%%
flowchart LR
    Body["Publicare"] -->|succes| Complete["Complete"]
    Body -->|eșec| Primary["Cauză inițială"]
    Complete -->|succes| Close["Close unic"]
    Complete -->|eșec| Primary
    Primary -->|cleanup| Close
    Close -->|atașează eroarea secundară| Result["Cauză propagată"]
    Primary -->|păstrează identitatea| Result
```

<details>
<summary><strong>Legendă — ownership, ordine și proiecție API</strong></summary>

- Protocolul comun de publicare închide request-ul și validările create,
  inclusiv UI validation standard/media și API assertions.
- Diagrama descrie protocolul comun de închidere. Publisherul de failure
  deține separat request-ul și validarea; copilul se închide înaintea părintelui, inclusiv după eșec la assertions sau complete.
- Un copil defect se închide înaintea părintelui; body-ul și complete-ul nu
  sunt reexecutate pentru a compensa o eroare close.
- Colaboratorul API primește `UiApiValidationEvidence` și porturi Reporting.
  Păstrează ownerul API, exchange-urile și aserțiunile evaluate la consumer.
- Colaboratorii rămân implementare internă: fără extinderea fațadei consumerilor,
  dependență browser/JUnit, modul nou sau relaxarea limitei de tipuri pe pachet.
- Gruparea flow-ului, politicile screenshot, timing-ul și preview-ul configurat
  păstrează contractele existente; cleanup-ul nu reevaluează comparații.

</details>

Proba `UiPublicationFailureComponentTest` injectează erori prin fațada publică, în outcome, setup, checkpoint, media, trace API, flow unificat în/peste faze și failure delegat. Matricea verifică și achiziția copilului, `Error` identic și erori multiple de cleanup, cu închidere copil înaintea părintelui.

`UiFailurePublicationComponentTest` probează independent publisherul de failure, direct și prin fațadă: porturi fără cleanup în cascadă, achiziție parțială, body/complete/close și aceeași instanță `RuntimeException`/`Error`. Cauza business raportată rămâne separată de eroarea de publicare; comparațiile nu se reevaluează.

Regula comună de verificare este în [ghidul de testare](../docs/execution/ATF_TestingStrategy.md#proba-fiecărui-owner-de-resurse).

<a id="unified-flow-projection"></a>
### Proiecția fluxului unificat

Reporting grupează dovezile deja colectate într-o fază sau în scenariu. Alege enunțul, păstrează separat verdictele UI și API și aplică politica de captură înainte de publicare.

```mermaid
flowchart LR
    Inputs["Checkpointuri ordonate și verdicte pe faze"] -->|alimentează| Plan["Proiecția fluxului"]
    Policy["Politica de captură"] -->|filtrează| Plan
    Plan -->|ghidează| Publish["Publicarea prin scope-uri"]
    Publish -->|scrie| Extent["Extent"]
    Publish -->|scrie| Fallback["Fallback"]
```

<details>
<summary>Legendă pentru fluxul unificat</summary>

- Un checkpoint reține pasul observat, comparațiile și captura deja colectată, dacă există.
- Publicarea scrie planul prin rendererul ales și închide fiecare cerere sau validare deschisă.

</details>

| Regulă | Ce păstrează raportul |
|---|---|
| Într-o fază | Un enunț cu validări UI și API cu ownership distinct. |
| Peste faze | Faza sursă, pasul, verdictul și ordinea comparațiilor. Un parcurs UI reușit poate folosi o singură validare dacă politica lasă cel mult o captură finală din TEST BODY. |
| Publicare | Captura originală și valorile comparațiilor ajung în renderer. Erorile de publicare urmează protocolul existent al scope-urilor. |

[Responsabilități în cod](src/main/java/atf/reporting/ui/README.md#pe-scurt) · [Strategia de verificare](../atf-reporting-tests/README.md#unified-flow-verification)


<a id="contract-of-the-report"></a>
<a id="contractul-raportului"></a>
## Contractul raportului

<details>
<summary><strong>Contractul raportului</strong></summary>

Regulile canonice pentru ierarhia vizibilă, glyph-ul inline, disclosure-uri, viewport, responsive layout și verificarea browser sunt în [Contractul de display și layout](../docs/reporting/ATF_Reporting_Display_Contract.md). Secțiunea de mai jos păstrează numai contractul semantic și limitele specifice implementării librăriei.

```text
TestCase
├── SETUP (opțional; precondiții / dobândire și verificare fixture)
├── TEST BODY (acțiunea și validarea)
│   ├── Request
│   │   ├── Request details + body (JSON / form / text / absent)
│   │   ├── Response details + body (numai pentru response capturat)
│   │   ├── Execution evidence
│   │   └── Contract validation (când este evaluat un contract al răspunsului)
│   │       └── aggregate assertion table
└── TEARDOWN (opțional; cleanup / read-back)
```

| Regula | Contract |
|---|---|
| ownership API direct | response contract validation este copilul request-ului care deține schimbul; tabelul de assertions aparține validation-ului  Extent colapsează nodul validation; fallback învelește tabelul nevid în disclosure-ul standard `Assertions · n`, închis inițial. Click, Enter/Space și backlink-ul Fails păstrează ownerul, rândurile și PASS/FAIL/WARNING; validarea goală nu inventează tabel sau disclosure. |
| setup evidence | tabelul `CHECK / EXPECTED / ACTUAL / RESULT` rezumă precondiția; exchange-urile reale rămân `API validation` distinctă sub același checkpoint `SETUP`. Un PNG atașat explicit poate fi publicat singur la acel checkpoint. |
| format body | request/response păstrează formatul capturat (JSON, form sau text); un contract JSON este cerut de validatorul consumerului, nu dedus din metoda HTTP |
| body absent | request/response details rămân prezente; `ABSENT` și `NOT_CAPTURED` au explicații distincte, fără payload inventat; numai JSON literal `null` capturat devine document JSON |
| fază fără evidence copil | o fază fără conținut publicat rămâne nod terminal: rendererul nu afișează `＋/−`, nu o face focusabilă și nu inventează pași din aserțiunile JUnit; conținutul real publicat sub fază rămâne disclosure interactiv |
| aserțiuni de componentă | `Phase.startAssertionStep` publică un copil tipizat în faza owner (`SETUP`, `TEST BODY` ori `TEARDOWN`), fără request HTTP; rândurile `AtfAssertion` folosesc tabelul, redacția și statusurile comune în Extent și fallback. Pasul există numai când testul publică aserțiuni evaluate efectiv. |
| UI evidence | SETUP își păstrează rolul de pregătire; în TEST BODY, acțiunile, observațiile, aserțiunile și verdictul UI aparțin unui singur nod de validare UI, cu titlul implicit `UI validation` |
| aserții în flow UI | Extent și fallback păstrează propriul disclosure `Assertions · n`, colapsat inițial, atât pentru flow-ul unificat per fază, cât și pentru prezentarea compactă peste faze. Toate rândurile originale, preview-ul configurat, Enter/Space și reload-ul au probe la [Reporting Tests](../atf-reporting-tests/README.md#regresia-permanentă-a-fiecărui-defect-reporting). |
| contextul flow-ului | `UI flow context · n fields` prezintă metadatele agregării per fază. `UI flow provenance · n checkpoints` păstrează proveniența checkpoint-urilor peste faze. Identitatea typed decide secțiunea; câmpurile HTTP/custom și exchange-urile reale își păstrează request/response/execution evidence. |
| UI `UNIFIED_FLOW` pe una sau mai multe faze | Consumerul apelează `UiScenario.unifyAcrossPhases()` înainte de prima fază și `UiPhase.completeFinal(status)` la faza terminală. Un singur `TEST BODY` este eligibil, inclusiv cu pregătirea declarată în acel body. Pe succes UI-only, Reporting publică o singură validare UI cu un tabel ACTION, unul OBSERVE (dacă există observații) și unul assertions (dacă există aserțiuni), păstrând toate rândurile în ordine. Captura `FINAL` permisă apare sub tabelul Playwright, înaintea auditului; fazele/checkpoint-urile și verdictele sunt în `UI flow provenance`, separat de răspunsurile HTTP. UI+API, setup eșuat și politicile explicite cu capturi multiple păstrează validările pe checkpoint. `completeFinal(FAIL)` în `SETUP` nu creează `TEST BODY` sau o captură finală. Fără opt-in, comportamentul existent per fază rămâne valabil. |
| layout | `＋/−` este inline înaintea propoziției; Request details, Response details și Execution evidence sunt disclosures surori în request; Contract validation este copilul lui; UI/API validations sunt copii surori ale aceluiași checkpoint Gherkin |
| responsive evidence | antetul și coloanele rămân vizibile semantic și aliniate la orice lățime a panoului; spațiul insuficient produce scroll orizontal local, fără overflow al paginii, celule verticale sau micșorarea fontului |
| tabele cu derulare | containerele folosesc `height:auto` și `max-height:var(--atf-table-scroll-height)`, derivat din `AtfReportThemeTokens.TABLE_SCROLL_HEIGHT` (`500px` în prezent); conținutul scurt nu rezervă spațiu gol, conținutul lung derulează sub antetul fix. Ultimul rând și ultima coloană rămân accesibile. Panourile JSON/cod nu intră în acest contract |
| politica comună de viewport | `ReportTableViewport` și asset-ul `table-viewport.css` sunt comune Extent/fallback; builderul învelește implicit orice tabel de date, inclusiv setup, execution și familii viitoare. Regula nu depinde de titlu, contor, fază sau părinte `validation`; wrapperul este focusabil pentru scroll din tastatură |
| limitele viewportului | un singur wrapper per tabel; tabelele de layout `Status / Details`, copiii și screenshot-urile nu intră în viewport. Normalizarea legacy verifică numai părintele direct al tabelului candidat și reutilizează wrapperul existent |
| scroll local la input | `table-viewport.js` izolează rotița și navigarea din tastatură de panoul gazdă; inputurile, linkurile, summary-urile și panourile de cod își păstrează comportamentul. Există un singur binding delegat, fără scanări la fiecare gest |
| `TECHNICAL TRACE` | toate tabelele `helm-trace-table` sunt învelite de markup-ul comun `atf-trace-table-wrap`; wrapperul folosește `height:auto`, `max-height:var(--atf-table-scroll-height)`, scroll vertical și header sticky. Se aplică în Extent și fallback, strict tabelului, nu disclosure-ului exterior sau JSON-ului |
| Request details / retry history | tabelul de metadate `helm-request-table` și tabela `retry-history-table` folosesc wrapperul `atf-api-table-wrap`, plafonul comun și header sticky în Extent și fallback; Request JSON rămâne în afara wrapperului și disclosure-ul exterior nu derulează tabelul |
| etichete de cardinalitate | `AtfReportLabels` este sursa comună Extent/fallback: `1 field/check/attempt/entry`, respectiv plural pentru zero și mai multe; publisherii nu compun etichete local |
| action number | fiecare acțiune afișează `#n` într-un token dedicat, `atf-ui-action-number`, compact (`inline-block`/`max-content`); nu se reutilizează clasa extensibilă `atf-ui-action-sequence` |
| screenshot | link inline cu emoji-ul curent; payload Base64 pentru prima apariție sau referință locală bounded (`screenshot-n`) pentru o stare deduplicată; fingerprint-ul rămâne intern și nu este afișat în locul linkului |
| action table | acțiunile relevante includ `getText`/text extraction; timpul apare numai pentru acțiuni |
| failures | `Setup`, `UI action`, `Audit observation` și `Assertion` au cauze distincte și `Open in Tests` |
| navigation | `Tests`, `Category`, `Fails`, `Overview` au nume accesibile; o tranziție păstrează un singur link `active` și `aria-current="page"`, aliniat cu view-ul vizibil |

Această ierarhie API nu trebuie confundată cu raportarea UI: acolo `UI validation` și `API validation` sunt copii semantici ai aceluiași checkpoint Gherkin, iar fiecare `API validation` își deține exchange-urile. Verdictul unei metode JUnit nu este un request API și nu trebuie introdus ca metodă `ASSERT`/rută sintetică.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    J["Comparație JUnit"] -->|înregistrează| R["AtfAssertion"]
    R -->|alimentează| S["AssertionStep"]
    S -->|publică| E["Extent"]
    S -->|publică| H["Fallback HTML"]
    E -->|afișează| V["Tabel auditat"]
    H -->|afișează| V
```

<details>
<summary><strong>Legendă — dovada de componentă</strong></summary>

- JUnit decide verdictul metodei; rândul raportat descrie aceeași comparație.
- `AssertionStep` aparține fazei și nu intră în numărul de request-uri API.
- Cele două randări păstrează aceeași dovadă și același status.

</details>

`AssertionStep` este un tip de nod distinct de `Request` și `Validation`.

- Statusul său intră în statusul fazei și al scenariului, iar un rând FAIL apare
  în `Fails` cu owner `component` și câmpul `STEP`.
- Valorile comparației rămân exacte, inclusiv numere care seamănă cu statusuri
  HTTP; nu apar request ori durată de răspuns inventate.
- Validările UI/API rămân sub checkpoint-ul sau exchange-ul lor.

- Compactarea este o proiecție de prezentare pentru flow-ul UI-only reușit,
  cu una sau mai multe faze declarate; modelul reține obiectele originale de acțiune/aserțiune, proveniența și verdictul. Detaliile tehnice ale request-urilor API rămân în canalul lor; prezentarea adaptivă este normată în [panouri înguste](#lizibilitatea-dovezilor-în-panouri-înguste).

<a id="phase-context-and-execution-diagnosis"></a>
<a id="context-de-fază-și-diagnostic-de-execuție"></a>
### Context de fază și diagnostic de execuție

[ReportFailureDescription](src/main/java/atf/reporting/evidence/diagnostic/ReportFailureDescription.java) formează sumarul sigur al unei excepții existente: cel mult patru obiecte distincte, cauză și suppressed în ordine breadth-first, cu identitate pentru cicluri. Redactarea precede limita totală de 240 de caractere, inclusiv elipsa. Graful original și verdictul nu se modifică; sumarul nu este dovadă de request.

AutoEx și Shop adaptează sumarul la faza și exchange-ul propriu. Probe generice de graf și publicare Extent/fallback sunt în [Reporting Tests](../atf-reporting-tests/README.md#diagnosticul-neutru-al-excepțiilor); compoziția și regulile business rămân verificate în modulele aplicațiilor.

| Intrare | Owner și proiecție |
|---|---|
| `Phase.detail` | Context intern; nu publică `Audit details`, tabel de log sau wrapper gol în fază |
| `Phase.diagnostic(Kind, message)` | Diagnostic explicit al scenariului, redactat; nu creează request sau aserțiune business |
| Request / validation | Păstrează dovezile HTTP și contractele efectiv evaluate |

`ReportPhaseDiagnostic` delimitează compatibilitatea pentru `Failure cause`, `JUnit failure` și `API contract association`. Restul detaliilor de fază nu devin diagnostic prin deducție. `ReportPhaseDiagnosticMarkup` este proiecția comună Extent/fallback; Fails păstrează cauza reală a fazelor eșuate.

- În Extent, `extent-scenarios.js` include diagnosticul în panoul scenariului
  și elimină wrapper-ul vendor; închiderea îl ascunde, normalizarea nu îl dublează.
- Fără exchange-uri nu se inventează HTTP sau PASS contractual; un diagnostic
  de asociere nu schimbă singur verdictul JUnit.
- Modelul păstrează statusul fazei sursă; Fails nu atribuie unui eșec notele
  dintr-o fază care nu a eșuat.
- `Setup evidence` și inspectorul agregat rămân canale distincte.

<a id="api-evidence-attached-to-a-ui-step"></a>
<a id="dovezi-api-atașate-unui-pas-ui"></a>
### Dovezi API atașate unui pas UI

Un consumer poate atașa unul sau mai multe `ReportExecutionEvidence` la același checkpoint UI prin overload-ul `UiExtentReportSession.step(...)`. Reporting nu creează un test artificial și nu recalculează verdictul; proiectează schimbul în contractul existent al request-ului:

```text
UI checkpoint
├── UI validation → actions, observations, assertions și screenshot inline
└── API validation (numai când există exchange-uri selectate)
    └── HTTP exchange
        ├── Request details → method/path/url/auth/headers/transport/replay + REQUEST JSON
        ├── Response details → status/content-type + RESPONSE JSON (numai pentru response capturat)
        └── Execution evidence → attempts/retries/duration/outcome
```

- `request.action`, `request.target`, `evidence.type` și `evidence.policy` sunt
  context intern al checkpoint-ului: rămân în model și în diagnosticul configurat, dar nu se publică în tabelele request/response. `EvidenceTableFormatter` aplică aceeași proiecție Extent, fallback și legacy, cu potrivire exactă a cheilor, indiferent de casing;
- tipul `ui-validation` delimitează filtrarea politicii; contractele explicite
  `api-trace`/`unified-ui-flow` și diagnosticul capturii `ui-failure` rămân neschimbate;
- checkpoint-ul UI nu primește `Request details`, `Response details` sau un
  tabel introductiv `Status / Details / Info` pentru identitate ori politică. Fără câmpuri/payload publice, rendererul nu creează un log gol;
- țintele acțiunilor Playwright, screenshot-urile și aserțiunile rămân în
  `UI validation`; câmpurile HTTP reale rămân publice la exchange-ul API;
- disclosures sunt închise by default și aparțin exchange-ului API;
- în consumerul UI, forma țintă este `un singur pas Gherkin → UI validation +
  API validation → exchange disclosures`; cele două validation nodes sunt copii semantici ai aceluiași pas și au statusuri proprii;
- `UiApiValidationEvidence` este unicul input API pentru checkpoint, setup,
  captură finală, trace și bufferul flow-ului unificat. Intrările cu liste brute de exchange-uri sunt eliminate, fără overload sau fallback. UI-only folosește explicit `UiApiValidationEvidence.empty()`; o observație fără checks rămâne un exchange typed, fără a moșteni verdictul UI;
- publisher-ul tipizat `UiApiValidationEvidence` separă aserțiunile UI de cele
  API: corelările sunt atașate validării API, iar fiecare exchange își păstrează assertions/status propriu. Statusul de checkpoint se agregă în sus, fără să recoloreze copiii sau exchange-urile frate. Verdictul de business este explicit în assertion, nu dedus numai din statusul HTTP;
- `apiTrace(...)` nu trebuie să producă un al doilea card vizibil cu același
  titlu Gherkin ca checkpoint-ul UI. Dacă un consumer are API evidence pentru aceeași propoziție, publisher-ul trebuie să atașeze validation-ul la nodul existent sau să folosească o compoziție echivalentă fără duplicare;
- `Exchange n` este identificator local în `API validation`; nu se revine la
  chei flat `API n · ...` și nu se multiplică propoziția Gherkin pentru request-uri diferite;
- `Execution evidence · 1 attempt` nu poate rămâne un titlu repetat fără
  context: exchange-ul trebuie identificat prin disclosure-ul părinte sau printr-un label semantic per exchange;
- `API network inspector` acceptă numai exchange-uri HTTP și checkpoint-urile
  lor cauzale; nu există un canal generic pentru console/page diagnostics;
- `Technical diagnostics` este derivat numai din exchange-uri HTTP eșuate și
  rămâne transport evidence, nu un pas Gherkin sau o validare de business;
- nodurile tehnice folosesc accentul vizual comun, dar nu inventează un verdict
  sau un status pentru un exchange;
- copiii tehnici ai acestor noduri moștenesc aceeași familie vizuală, fără să
  primească un verdict artificial sau un card Gherkin nou;
- proiecția UI folosește aceeași semantică și redaction policy ca raportul API
  direct: headerele browserului și response headers volatile sunt filtrate, iar response headers stabile sunt opționale;
- body-urile folosesc limita consumerului `reporting.bodyMaxDisplayCharacters`;
- redaction-ul precedă render-ul; default-ul este `100`, iar `0` dezactivează
  limita pentru body preview;
- renderer-ul nu introduce o limită hardcodată;
- consumerul furnizează datele typed, iar `atf-reporting` publică numai
  contractul semantic și layout-ul verificabil, independent de mock, browser și aplicație.

Execuția și validarea furnizează verdictul business; Reporting agregă statusurile primite fără a substitui decizia business.

<a id="api-execution-completed-unanswered"></a>
<a id="execuție-api-terminată-fără-răspuns"></a>
### Execuție API terminată fără răspuns

`ReportExecutionEvidence` poate avea response absent și metadata typed `Termination`; acestea aparțin execuției, separat de HTTP. `ApiExchangeEvidence.publish` păstrează request-ul cunoscut, istoricul și diagnosticul inclusiv fără response. `publishFailure` permite și URL-ul rezolvat cunoscut de caller; niciuna dintre intrări nu decide verdictul consumerului.

`UiApiValidationEvidence.Exchange` cere request capturat. Fără response, statusul explicit diferit de INFO ori aserțiunile evaluate furnizează verdictul; absența ambelor este refuzată prin `IllegalArgumentException` înaintea publicării. INFO singur este observație, nu verdict. Un canal API gol rămâne valid și INFO.

Un request FAIL terminal este indexat în Fails și fără assertions, prin `ReportExecutionFailure`. Contextul, cererea și timpul disponibil provin din același execution evidence; vecinii PASS nu furnizează fallback-uri de identitate.

- Backlink-ul deschide originalul Execution evidence, inclusiv după reload.
  Extent păstrează tipul `execution` și ordinalul său; fallback urmează ordinea proiecției comune. Tipurile diferite au identități de navigare distincte.
- O eroare de transport așteptată și judecată PASS nu este indexată. Cauza
  terminală și o comparație business FAIL rămân dovezi distincte, fiecare o singură dată; textul scurtat nu este cheie de deduplicare.
- În Fails, aserțiunea și diagnosticul de execuție rămân intrări distincte și
  sunt etichetate în listă. Lanțul ordonat al cauzelor apare într-o singură intrare de diagnostic per scenariu; rândurile originale rămân în Tests, iar backlink-ul deschide rândul sursă al diagnosticului.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Snapshot["Snapshot"] -->|validează| Verdict["Verdict explicit"]
    Verdict -->|publică| Evidence["Execution evidence"]
    Evidence -->|proiectează| History["Încercări"]
    Evidence -->|separă| Diagnostic["Diagnostic"]
    History -->|afișează| Missing["Indisponibil"]
    Diagnostic -->|FAIL| Index["Fails"]
    Index -->|deschide originalul| Evidence
```

<details>
<summary><strong>Legendă — paritate Extent/fallback și compatibilitate</strong></summary>

- Seam-ul legacy `ReportModelAdapters.partialExecution` cere disponibilitate
  explicită prin Optional; constructorii Reporting existenți rămân disponibili. Modelele Core nu intră în classpath-ul librăriei standalone.
- Sentinelul fără răspuns devine Unavailable în istoricul afișat; nu se
  inventează status, body ori response duration pentru încercarea terminală.
- Terminarea și diagnosticul stau în disclosure-ul Execution evidence.
  În lipsa răspunsului nu apare un disclosure Response details fabricat.
- Fiecare exchange valid rămâne copil API în setup, checkpoint, validare finală,
  trace și flow unificat, inclusiv între faze. Lipsa response-ului nu filtrează exchange-ul și nu renumerotează vecinii. FAIL/SKIP din aserțiuni domină PASS transmis de caller; PASS pentru un eșec așteptat cere verdictul său explicit.
- Un URL rezolvat necunoscut rămâne gol; ruta nu devine un URL inventat sau
  o comandă replay. Terminarea absentă nu primește o cauză presupusă.
- Zero dispatch-uri păstrează transportul selectat, fără afirmația că rețeaua
  a fost executată ori că replay-ul manual ar fi verificat.
- Textul complet este redactat înaintea plafonului integral de 240 de
  caractere, inclusiv elipsa; bugetul personalizat se aplică la proiecție.
- `TerminalExecutionProjectionTest` și `TerminalApiExecutionReportTest`
  verifică modelul, Extent/fallback, redacția, tastatura și ultimul rând.
- `ReportingStandaloneVerdictComponentTest` protejează boundary-ul standalone, iar
  `UiTerminalExchangeReportComponentTest` verifică arborele UI/API, diagnosticul, încercările, totalurile și disclosure-ul în Extent/fallback, cu buget implicit și personalizat. Probele folosesc snapshot-uri locale, fără dispatch HTTP.
- Totalul pass-like din Overview este PASS + WARNING în ambele renderere;
  verdictul WARNING rămâne distinct în arbore și nu devine failure în Fails.

Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Instantaneu | Snapshot consumer |
| Verdict explicit | status caller diferit de INFO sau aserțiuni evaluate ale exchange-ului fără response |
| Execution evidence | Execution evidence + Termination |
| Încercări | Încercări în ordine |
| Diagnostic | Diagnostic de execuție |
| Indisponibil | Unavailable, fără HTTP inventat |
| Fails | index al cauzei typed, cu salt la dovada originală și identitate de navigare păstrată |
| afișează | afișează absența |

</details>

<a id="be-decisions-without-default-success-verdict"></a>
<a id="decizii-be-fără-verdict-de-succes-implicit"></a>
### Decizii BE fără verdict de succes implicit

Adaptoarele AutoEx/Shop publică deciziile recuperării prin observații INFO, cu politica și bugetul în Expected, iar decizia, motivul și timpii în Observed. Aceste rânduri nu reprezintă clickuri repetate și nu rescriu un FAIL publicat. Receipt-ul și sursa politicii, operația, încercarea și timpii probe/backoff/total sunt observații auditabile; corpul HTTP și credentialele nu sunt capturate.

Proiecția păstrează disclosure-urile și limitele configurate după redactarea textului complet. [Feedback-ul auditului de recuperare](../docs/feedback/ATF_Reporting_Feedback.md#ui-recovery-audit-01--încercări-inspectabile-în-extent) separă acceptanța specifică fiecărui consumer de criteriile comune rămase; publicarea INFO nu demonstrează singură matricea UI/UI_API completă.

<a id="background-to-error-prior-to-technical-diagnosis"></a>
<a id="contextul-erorii-înaintea-diagnosticului-tehnic"></a>
### Contextul erorii înaintea diagnosticului tehnic

`UiFailureContext` proiectează prima dovadă FAIL în ordinea `sequence`: tipul excepției, operația și numărul, ținta, timpul măsurat și așteptarea. Aceeași proiecție apare în `Failure cause`, în Observed și în Fails. O acțiune PASS nu devine cauza unei excepții ulterioare; lipsa unei acțiuni eșuate ori a excepției este explicită, iar sursa OBSERVE rămâne observație.

- Mesajul nativ al unui timeout aparține diagnosticului separat din Tests.
- `elapsed` este timpul acțiunii capturat, fără deducerea deadline-ului din excepție.

`UiFailureEvidencePublisher` deține publicarea acestei dovezi prin porturile neutre Reporting; `UiEvidencePublisher` îi deleagă failure-path-ul, fără JUnit, browser sau reevaluarea verdictului business.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Captured["Throwable + dovezi"] -->|selectează| Context["Prima dovadă FAIL"]
    Captured -->|păstrează| Diagnostic["Diagnostic"]
    Context -->|acțiune sigură| Tests["Tests"]
    Context -->|rezumat sigur| Fails["Fails"]
    Diagnostic -->|observații sigure| Tests
    Fails -->|backlink| Tests
```

<details>
<summary><strong>Legendă — context, relații și limite</strong></summary>

- Contextul folosește numai evidence capturat; nu parsează un stack pentru
  a inventa dispatch, răspuns HTTP, navigare confirmată sau recuperare.
- Diagnosticele `INFO` din Audit observations păstrează tipul și mesajul
  excepției primare, cauzele și suppressed, cu relații numerotate. Referințele comune și ciclurile sunt finite; Throwable-ul și rândurile originale rămân intacte.
- Redactarea întregii valori precede plafonul configurat, implicit 240 inclusiv
  elipsa, și pentru fiecare diagnostic. Expandarea nu publică text brut nelimitat.
- Muchiile „sigură/sigure” includ redactarea și plafonul; separarea suprafețelor
  nu creează o cale secundară pentru publicarea valorilor brute.
- Fails preferă contextul aserțiunii UI față de diagnosticul tehnic al fazei;
  diagnosticul rămâne în Tests. API își păstrează lanțul cauzal și ownerul propriu.
- Verdictul FAIL, corelarea prin identitate și politica fără replay rămân
  responsabilități distincte de această proiecție.

</details>

| Suprafață | Contract observabil |
|---|---|
| Tests → UI action sequence | operația, ținta, durata măsurată și contextul primei dovezi FAIL |
| Tests → Audit observations | diagnostice INFO distincte: tip/mesaj primar, cauze, suppressed și observația originală; fiecare respectă bugetul |
| Fails → Cause | context compact; mesajul nativ și markerul de redactare nu sunt obligatorii în acest rezumat |
| Open in Tests | scenariul și ordinalul comparației eșuate deschid calea originală în Extent; faza, request-ul/pasul, validarea și disclosure-ul devin vizibile fără `Expand all` |

`UiFailureReportContractTest` verifică suprafețele prin fațada UI reală; `UiTimeoutReportComponentTest` verifică Extent/fallback la 240 și 18, redactarea întregului HTML, relațiile diagnosticului, izolarea și backlink-ul. Probele negative detectează eliminarea diagnosticului nativ și expunerea unei credențiale în DOM.

<a id="capture-at-the-fault"></a>
<a id="captura-la-failure"></a>
### Captura la failure

- Adaptorul aruncă `UiCheckpointFailure(message, assertions)` cu instanțele
  exacte ale aserțiunilor UI FAIL publicate în scenariul curent.
- În Fails rămâne aserțiunea originală; diagnosticul de propagare și captura
  finală rămân în `Failure evidence` din Tests, inclusiv în flow unificat.
- Nu se compară titluri sau mesaje. Excepțiile obișnuite, instanțele diferite
  cu același conținut, eșecurile API și cleanup/acțiunile independente rămân separate.

`Failure evidence` păstrează acțiunile executate și cauza inițială. `UiFailureScreenshotState` evaluează politica înaintea payload-ului:

| Stare | Condiție | Link imagine |
|---|---|---|
| `DISABLED_BY_POLICY` | Politica exclude captura la failure | absent |
| `UNAVAILABLE` | Payload null, gol sau whitespace | absent |
| `INVALID` | Base64 incorect ori semnătură non-PNG | absent |
| `CAPTURED` | Captură permisă, encoding Base64 și semnătură PNG acceptate | inline, cu emoji |

- `ReportScreenshot.hasPngSignature(...)` verifică encoding-ul și semnătura PNG;
  nu decodează pixelii și nu garantează integritatea completă a imaginii.
- Observația `Screenshot` are sursa `OBSERVE` și statusul `INFO`; nu devine
  aserțiune business și nu creează un al doilea checkpoint.
- Extent și fallback păstrează conținutul acțiunilor și capturilor publicate,
  nu numai contoarele; pasul UI nu primește metadate HTTP fictive.

<a id="terminal-audit-in-ui-validation"></a>
<a id="audit-terminal-în-ui-validation"></a>
### Audit terminal în UI validation

- Validarea contractului terminal publică exact o observație `Audit screen
  contract` în `Audit observations`, în aceeași validare cu acțiunile, aserțiunile și captura; nu creează un al doilea Gherkin checkpoint.
- Observația are sursa `OBSERVE`, nu devine acțiune Playwright sau aserțiune
  duplicată. Se înregistrează înainte de drenarea secvenței pentru publicare.
- Observația identifică obiectul, verdictul contractului, numărul aserțiunilor,
  starea capturii și URL-ul sigur; nu copiază body-uri ori secrete.
- Screenshot-ul este în afara viewportului tabelului de acțiuni, imediat după
  acesta, conform profilului efectiv. Calea fără captură declară explicit absența; un payload invalid nu este prezentat drept PNG valid.
- Aserțiunile rămân sursa verdictului; o captură nu dovedește singură `PASS`.
  `FINAL_ONLY` nu inventează starea finală după un setup eșuat.

`ExtentReportUiEvidenceRenderingTest` verifică DOM-ul generic și separarea `ACTION`/`OBSERVE`; probele terminale Shop/AutoEx verifică mapping-ul local, unicitatea și ordinea `record → drain`. Verificarea browser a unui layout schimbat rămâne distinctă de aceste probe automate.

`UiAuditLifecycleTest` verifică separat failure-ul, inclusiv payload gol, politica dezactivată și lipsa acțiunilor executate. Starea vizibilă este observație în `Failure evidence`; metadatele interne rămân filtrate din HTTP.

<a id="aggregated-ui--api-flow-inspector"></a>
<a id="inspector-agregat-pentru-flux-uiapi"></a>
### Inspector agregat pentru flux UI/API

`ReportNetworkInspector.JourneyAggregate` este proiecția semantică a journey-ului; nu este un al doilea trace și nu înlocuiește evidence-ul canonical al unui exchange.

Contractul pentru un summary solicitat este:

- lifecycle-ul îl publică o singură dată, după checkpoint-urile UI/API și failure evidence, chiar înainte de închiderea fazei;
- summary-ul este ultimul nod tehnic al `TEST BODY`, fără checkpoint sau dovadă de eșec după el;
- o cerere explicită fără exchange-uri produce `0 exchanges`; profilul UI-only îl omite prin necerere;
- summary-ul rămâne informativ (`PASS`); verdictul aparține checkpoint-urilor și scenariului.

Overload-ul `networkInspector(..., ReportNetworkCaptureStatus)` adaugă `Capture coverage`: scope, accepted/retained/excluded/dropped, capturi în curs, plafon și separarea setup/causal. `Complete within scope` cere zero pierderi și zero capturi în curs la snapshot; nu promite trafic viitor. Fără metadatele opționale, API-ul anterior nu inventează completitudinea.

| Situație | Ce exprimă raportul | Ce nu deduce |
|---|---|---|
| Zero exchange-uri, captură completă | nu există trafic cauzal în scope la snapshot | absența întregului trafic browser |
| Captură cu overflow sau în curs | `Incomplete within scope`, cu totalurile explicite | verdict business FAIL sau request-uri fabricate |
| Setup + trafic cauzal | setup rămâne la precondiție; agregatul numără numai causal | dublarea precondiției în totalul cauzal |

`uiValidation(..., apiEvidence, capturePoint, status)` păstrează exchange-urile terminale alături de ecranul final, ca frați ai validării UI, fără repetarea propoziției Gherkin. Probe: `NetworkCaptureEvidenceTest` în `atf-reporting-tests`, inclusiv artifact și browser local.

`NetworkInspectorSummaryRoleTest` verifică ordinea în ambele moduri de randare.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Checkpoint["Checkpoint Gherkin"] -->|păstrează| Ui["UI validation"]
    Checkpoint -->|păstrează| Api["API validation"]
    Api -->|păstrează| Evidence["Schimb HTTP"]
    Checkpoint -->|indexează| Aggregate["Inspector agregat"]
    Aggregate -->|grupează| Facts["Context transport"]
```

<details>
<summary><strong>Legendă — ce intră în aggregate și ce rămâne local</strong></summary>

- `authentication` grupează numai method/source/status/count; semantica este
  `observed`, nu validarea tokenului, issuerului sau claims-urilor; prezența unui Cookie nu certifică identitatea sau autentificarea utilizatorului;
- `correlation` păstrează legătura dintre checkpoint și exchange-urile cauzate;
- `transport` numără observations, success/failure, attempts, retries și
  provenance live/mock/unknown;
- `signatures` grupează signature-ul safe cu count și statusuri și îl afișează
  o singură dată ca un card compact cu method, route, authentication, evidence source și phase;
- `diagnostics` deduplicatează eșecurile HTTP după method/route/status/reason și
  păstrează `count` și sursa de transport; semnalele browser fără un exchange asociat nu sunt colectate și nu pot intra în aggregate;
- body-urile JSON, headerele sensibile și execution details rămân în disclosure-ul
  canonical al exchange-ului; nu se copiază în sumar;
- indexul atașat request-ului de inspector conține numai trei facts bounded:
  numărul de exchange-uri canonice, numărul de pași Gherkin și numărul de semnături unice; pașii compleți apar numai în `Scenario correlation`, iar request-urile numai în `Unique request signatures`;
- semnătura request-ului și digesturile body-ului rămân identitate internă pentru
  grouping/retry; HTML-ul public afișează doar `body=present|absent` și markerul bounded `internal digest hidden`;
- consumerul selectează evidence-ul înainte de publisher, prin contract typed;
  renderer-ul nu decide ce request-uri intră;
- `Overview → System` nu este owner pentru trace, auth, diagnostic sau body;
  acestea aparțin inspectorului/evidence-ului.

</details>

Contractul de trace se citește astfel:

- bridge-ul generic publică aggregate-ul într-un singur nod collapsed `TRACE`,
  cu disclosure-uri nested pentru auth, correlation, transport, signatures și diagnostics;
- pentru checkpoint-uri cu mai multe exchange-uri, pipeline-ul lower-level
  păstrează `API validation → Exchange → request → response → execution`, fără JSON duplicat; retry-ul rămâne în evidence-ul aceluiași exchange;
- consumerul atașează API validation la același nod Gherkin cu `UI validation`;
  diagnosticul tehnic de transport provine din exchange și nu introduce o propoziție Gherkin suplimentară.

Testul [`keepsUiAndApiValidationUnderOneGherkinCheckpoint`](../atf-reporting-tests/src/test/java/atf/reporting/ui/ExtentReportUiEvidencePublishingTest.java) protejează un singur titlu Gherkin cu validări UI/API și dovezile exchange-urilor sub el; un card Gherkin duplicat încalcă această ierarhie.

</details>

<a id="production-structure"></a>
<a id="structura-producției"></a>
## Structura producției

<details>
<summary><strong>Inventarul maintainerului — pachete, resurse și ownership</strong></summary>

[Atlasul pachetelor](src/main/java/atf/reporting/README.md) este intrarea pentru o revizie locală; inventarul de mai jos permite apoi găsirea detaliilor concrete.


| Boundary | Owner principal | Output verificabil |
|---|---|---|
| semantic/model | `semantic`, `model`, `contract` | snapshot, execution tree, status și assertions |
| markup/render | `markup`, `html`, `extent` | Extent nodes și fallback HTML |
| asset/theme | `asset`, `theme`, `runtime` | CSS/JavaScript native, vocabulary și manifest |
| audit/publication | `ui/audit`, `artifact`, `publication` | contracte, inspector, workspace și artifact final |
| input/config | `api`, `configuration`, `evidence` | request/response/evidence typed și policy de output |

<details>
<summary><strong>Detaliu — harta internă și split-ul CSS/JavaScript</strong></summary>

```text
atf.reporting
├── semantic/       snapshot, recorder facade, lifecycle orchestrator și state aggregate mutation intern
├── model/          execution tree și evidence POJO
├── markup/         Extent nodes, assets și vocabulary bridge
├── html/            fallback document și script builder
├── theme/           tokens, CSS selectors, theme/evidence providers
├── runtime/         JavaScript Extent split pe responsabilități
├── ui/              contracte, audit și UI lifecycle
│   └── model/       evidence rows tipizate pentru acțiuni UI
├── api/             acceptance/report contract și JSON evidence audit
├── artifact/        inspector și contracte ale artifactului
├── publication/     workspace, coordinator, finalizer
├── configuration/   reporting settings și environment
└── evidence/        transport/UI evidence și style contract
```

Split-ul CSS/JavaScript este semantic, nu cosmetic. `ExtentReportRuntimeBehaviour` compune core/tests/overview/evidence/navigation/duration/failure; providerii theme/evidence dețin CSS-ul aferent. Nu se mai creează clase doar pentru a reduce numărul de linii.

Pentru navigare, limita este explicită și verificabilă: `ExtentReportRuntimeNavigation` compune trei asset-uri JavaScript native — DOM contract, disclosure și controller — prin `ReportAssetComposer`. Fațadele Java rămân doar owneri semantici și nu mai rețin corpuri inline; testele de componentă verifică atât funcțiile publicate, cât și manifestul asset-urilor. `Scenarios`, `Categories`, fragmentele de evidence și Overview CSS respectă aceeași limită; `AtfReportOverviewCss` compune acum asset-uri native separate pentru layout, tag audit, category tables și category status. Aceeași limită este aplicată și theme-ului Extent: responsive, base, category/category-status, Fails layout/status, navigation, scenario și detail sunt asset-uri CSS native, iar fațadele Java rezolvă doar token-uri și seam-urile de compoziție. Evidence interaction/table/disclosure/stack și fallback theme folosesc aceeași graniță. Navigarea HTML publicată nu mai include `onclick` inline; linkurile cu hash sunt contractul static, iar controllerul nativ le activează prin hash.

Geometria disclosure-urilor este un contract comun în Extent și fallback: summary-urile obișnuite API/UI folosesc `34px`, padding-ul `9px 12px` și line-height-ul comun. Rândurile `Unique request signatures` și `Technical diagnostics` din Network Inspector păstrează aceeași înălțime compactă `34px`, collapsed implicit; stilul de summary dublu nu se aplică rândurilor aggregate și nu lasă spațiu vertical gol când titlul încape pe un rând. La viewport îngust, textul poate curge natural fără să schimbe înălțimea implicită a cazului obișnuit.

Înălțimea zonei tabelului este un contract separat: `TABLE_SCROLL_HEIGHT` (`500px`) este plafonul comun, publicat ca `--atf-table-scroll-height`. Containerele au `height:auto` și `max-height` comun, astfel conținutul scurt nu rezervă spațiu gol, iar conținutul lung derulează în interiorul aceluiași plafon. Header-ele rămân fixe; contractul acoperă Overview, audit, dovezile UI, agregatele API și tabelul `TECHNICAL TRACE` din `Response details`, plus request metadata și retry history în `atf-api-table-wrap`. Markup-ul trace și CSS-ul viewportului sunt comune rendererelor Extent și fallback; proba browser verifică API direct și trace-ul API publicat ca frate cauzal al unui checkpoint UI.

</details>

<details>
<summary><strong>Detaliu — runtime Overview, Scenarios, Categories și Fails</strong></summary>

Fallback navigation și boot-ul documentului Extent urmează aceeași regulă: `fallback-navigation.js` și `runtime-boot.js` sunt asset-uri native, iar `HtmlReportNavigationScript` și `ExtentReportRuntimeBehaviour` sunt doar fațade/publication seams typed. Modulele JavaScript Extent sunt injectate în placeholder-ul de boot fără ca Java să reconstruiască funcții sau expresii executabile.

Aceeași limită este aplicată acum și familiei `ExtentReportRuntimeOverview`: `Audit`, `Labels`, `Charts` și `Cleanup` sunt asset-uri native distincte, iar enum-ul `Fragment` rămâne composition root-ul ordinii. Java nu mai conține corpurile funcțiilor; le expune prin fațade testabile și `ReportAssetComposer`.

`ExtentReportRuntimeScenarios` și `ExtentReportRuntimeCategories` folosesc aceeași graniță: `extent-scenarios.js` și `extent-categories.js` dețin funcțiile browser, iar Java păstrează doar facade-ul public și vocabularul typed. Astfel filtrarea, adnotările de scenariu și deep-link-urile către Categories pot fi verificate componentar fără să reintroducem literali JavaScript în clasele runtime.

Evidence are aceeași separare: `ExtentReportRuntimeEvidenceDisclosure`, `ExtentReportRuntimeEvidenceFailures` și `ExtentReportRuntimeEvidenceTableLayout` sunt fațade Java mici peste `extent-evidence-disclosure.js`, `extent-evidence-failures.js` și `extent-evidence-table-layout.js`. Primul normalizează disclosure-urile pentru request/response/JSON/assertions, al doilea proiectează failure evidence UI, iar al treilea măsoară valorile reale și publică lățimi de coloane deterministe. Nu se amestecă layout-ul cu semantica evidence și nu se introduce un al doilea owner al aceleiași funcții.

Invariantele de implementare ale acestor asset-uri sunt documentate aici, nu în payload-ul JavaScript: `table-viewport.js` gestionează tastele doar când viewport-ul are focus (fără să fure tastele controalelor imbricate) și captează rotița înaintea handlerelor vendor pentru a păstra scroll-ul local. Evidence disclosure reutilizează linkul media canonic pentru referințe și ascultă `toggle` în capture deoarece evenimentul nu bubble-uiește; disclosure-ul JSON își păstrează ownership-ul și nu este confundat cu trace-ul vecin. Normalizarea scenariilor mută doar diagnosticele explicite în panel și elimină wrapper-ul de log vendor. Alocarea comună păstrează lățimea măsurată a coloanelor tehnice și distribuie numai cererea de spațiu rămasă a conținutului flexibil. Adapterul legacy inspectează părintele imediat al tabelului; viewport-urile noi sunt deținute de markup-ul Java.

`appendUiFailureEvidence` rulează pe nodurile typed `request` și `validation`: request-ul deține failure API, iar validarea UI deține eșecul Playwright/audit/assertion. Leaf-ul `Fail` este atașat tabelului de evenimente al aceluiași owner, cu cauza UI concretă; UI-only nu primește disclosures Request/Response inventate. `ExtentReportRuntimeEvidenceLifecycle` deține ordinea acestei normalizări.

La nivelul markup-ului Java, `ReportEvidenceDisclosure` este modelul typed al unei zone colapsabile, iar `ReportEvidenceMarkup` este shell-ul comun pentru disclosure-uri și badge-ul de status. `AtfReportMarkup.tableHtml` este builder-ul canonical pentru tabelele key/value, iar `ReportEvidenceJsonFormatter` deține politica comună label → redaction → pretty print → display-limit. Renderer-ul Extent și fallback-ul HTML primesc aceeași listă typed de `ReportField` și același JSON display policy; diferența rămasă este numai adaptorul de publicare (Markup Extent versus document HTML). Paritatea este protejată prin teste component/unit, nu printr-un E2E suplimentar.

`AtfReportStatus` este și owner-ul unic pentru markerul inline, label-ul uman și rezultatul compact; rendererele nu își definesc switch-uri locale pentru emoji sau text de status, iar fallback-ul HTML folosește aceeași prezentare typed ca evidence-ul UI.

Și proiecția `Fails` este acum separată pe responsabilități native: detection, context, cause-chain și projection au câte un asset JS și o fațadă Java proprie. `ExtentReportFailureRuntime` compune ordinea stabilă, fără să dețină corpuri de funcții; astfel testele pot verifica independent cauza, contextul și randarea failure fără browser, iar testul E2E verifică deep-link-ul către testul exact.

Auditul final al vocabularului/builder-ului CSS și al seam-urilor mici de publicare este acoperit de contractele component și de gate-ul fresh standard/responsive. Schimbările cer aceeași dovadă. `AtfUiEvidenceCss` este facade typed peste `ui-evidence.css`, iar `Duration` și `RuntimeCore` sunt compuse din asset-uri JavaScript native; niciuna dintre aceste familii nu mai asamblează corpuri mari în Java. `ScenarioCss` este facade typed peste `theme-scenario.css`, iar `ExtentReportNavigationView` publică numai markup și hash links; nu mai generează JavaScript executabil inline. `ExtentReportCategoryMarkup` folosește aceeași construcție semantică pentru shell-ul Category: vocabularul typed guvernează tag-uri, clase, atribute și empty-state, iar markerul vendor `atf-fails-view` este păstrat doar ca boundary de inserare documentat. `ExtentReportCategoryMarkupTest` verifică separat idempotency, ordinea în DOM și contractul CSS/accessibility. `HtmlReportFailsView` folosește aceleași primitive pentru fallback-ul Fails, inclusiv statusul semantic, deep-link-ul scenariului și empty-state-ul; astfel paritatea dintre Extent și fallback este verificabilă prin teste lower-level. `HtmlReportTestsView` și `ExtentReportPublicationPipeline` folosesc aceeași graniță pentru scenarii, phase/request nodes, theme și view identifiers. `ExtentReportScreenshotDeduplicator` păstrează fingerprint-ul doar intern, pentru deduplicare; în raport rămâne linkul inline cu emoji-ul curent, nu un hash afișat. `HtmlReportScriptBuilder` rămâne numai infrastructură generică pentru porturi typed/custom și teste; nu mai este folosit pentru a construi navigation sau boot în producție. Regula de formatare este explicită: fișierele `.js`/`.css` din classpath rămân multiline și ușor de revizuit, iar `ReportAssetCompactor` compactează numai copia injectată în HTML.

</details>

<details>
<summary><strong>Detaliu — ownership-ul funcțiilor și durata</strong></summary>

Migrarea următoare se face incremental, cu contract component echivalent, reconciliere live și raport fresh; nu se transformă mecanic toate constantele Java în token-uri dacă asta ar ascunde contractul sau ar îngreuna debugging-ul.

Funcțiile JavaScript generate au aceeași regulă de ownership: fiecare funcție publicată are un singur owner runtime și o singură definiție autoritativă. Funcția de orchestrare nu este rebinding-uită ulterior de un alt string; citirea DOM-ului, derivarea datelor și proiecția în DOM sunt helperi separați și numiți după responsabilitate. `ExtentReportFailureRuntime` păstrează un singur `failureContext` și un singur `renderFails`.

Durata este emisă de seams cu owner unic, compuse de facade-ul public `ExtentReportDurationRuntime`:

| Seam | Responsabilitate | Dovadă componentă |
|---|---|---|
| `ExtentReportDurationParsing` | citire, normalizare și formatare a duratelor | funcții de parsing declarate o singură dată |
| `ExtentReportDurationDom` | traversare DOM, selectori și identitate de nod | selectorii/atributele nu sunt literali împrăștiați |
| `ExtentReportDurationMemory` | memorarea măsurătorilor și lookup-ul de durată | precedence între marker, path și node id |
| `ExtentReportDurationAggregation` | copii, evidence transport și agregare de noduri | durată directă vs. agregată |
| `ExtentReportDurationProjectionLookup` | rezolvarea cardului de scenariu | lookup separat de randare |
| `ExtentReportDurationProjectionViews` | Categories, Overview, Fails și proiecții | fiecare view își păstrează ownerul |
| `ExtentReportDurationProjectionPublication` | badge-uri, summary și publicarea class duration | output consistent în toate tab-urile |
| `ExtentReportDurationScheduling` / `Lifecycle` | scheduling, click hooks, observer și boot | activare idempotentă și ready marker |
| `ExtentReportDurationVocabulary` | contract typed pentru atribute, selectori și funcții | cardinalitate și unicitate verificate static |

- Overview proiectează duratele canonice ale claselor în total, model și barele
  Timeline; nu folosește totalul nativ al unei clase deja încheiate în timpul suitei.
- `OverviewDurationProjectionComponentTest` execută asset-ul real și verifică
  zero, fallback, nume identice, refresh și izolarea graficelor de status.

Navigation are și un asset separat, `extent-navigation-performance.js`, compus prin `ExtentReportRuntimeNavigationPerformance`. El nu decide verdictul și nu scrie conținut de business; expune doar un snapshot diagnostic opțional prin `window.__atfReportPerformance`, cu numărul/durata normalizărilor, burst-urile relevante, toggle-urile, readiness-ul, încărcarea, primul toggle și long-task-urile disponibile browserului. Valorile sunt oglindite și pe `html` prin atribute `data-atf-performance-*`, astfel încât un adapter MCP/component să poată observa aceeași dovadă fără acces direct la `window`. Controllerul consumă acest seam prin funcții mici (`atfPerformanceStart/End`, `atfPerformanceBeginReadiness`, `atfPerformanceMarkReady`, `atfPerformanceRecordDisclosureToggle`), astfel încât testele component pot verifica ownership-ul și ordinea fără browser, iar testele MCP pot audita costul efectiv al unui artifact fresh. Boundary-ul Java typed este `ReportRuntimePerformanceSnapshot` + `ReportRuntimePerformanceBudget`: snapshot-ul poate fi construit din mapa returnată de browser, iar bugetul este configurabil pentru fiecare fixture și produce numai violări tehnice, nu verdict business. Asset-ul nativ rămâne formatat, iar publisher-ul îl compactează împreună cu celelalte `.js`.

`ReportArtifactInspectorTest` și contractele runtime verifică unicitatea și prezența acestor seams în HTML-ul publicat. Stringurile dinamice se compun local, prin fragmente mici și `String.join`; enum-urile tipizează protocolul browser, nu datele runtime. Orice funcție rămasă mixtă se justifică în feedback printr-un contract semantic concret, nu printr-un split cosmetic de linii.

</details>

<details>
<summary><strong>Detaliu — composition root și contractele component</strong></summary>

Registrul `ExtentReportRuntimeModule` este singurul composition root pentru runtime-ul injectat. El mapează fiecare controller la un singur `HtmlReportScriptModule` și îl publică în ordinea semantică `CORE → TESTS → OVERVIEW → EVIDENCE → NAVIGATION → DURATION → FAILURES → FAILURE_CAUSE`. `ExtentReportRuntimeBehaviour` doar orchestrează boot/ready și iterează registrul; nu mai repetă manual lista claselor. Astfel `Duration`, `Evidence`, `Overview`, `Navigation`, `Tests` și failure projection pot fi testate independent ca module component, iar integrarea verifică doar compoziția și ordinea.

| Controller | Boundary deținut | Contract component principal |
|---|---|---|
| `ExtentReportRuntimeCore` | vocabular DOM, query, identitate și status | primitive tipizate, declarații unice |
| `ExtentReportRuntimeTests` | filtre Tests/Categories și proiecția scenariilor | filtre de status/etichetă și linkuri de categorie |
| `ExtentReportRuntimeOverview` | audit, summary, chart și procentaje | proiecție Overview fără evidence fals |
| `ExtentReportRuntimeEvidence` | roluri, disclosure și evidence failure | request/response/assertion/UI evidence |
| `ExtentReportRuntimeNavigation` | hash, tab, collapse și deep-link | navigare și `＋/−` inline |
| `ExtentReportDurationRuntime` | parsing, măsurare, agregare și publicare | duration precedence și clone parity |
| `ExtentReportFailureRuntime` | failure state, rows și cause chain | un owner pentru Fails și diagnostic |

`ExtentReportRuntimeModuleTest` verifică non-empty source, owner-ul de publicare, ordinea modulelor și faptul că o funcție JavaScript nu este declarată de două module. Este un contract de coeziune, nu o verificare cosmetică a numărului de linii; comportamentul browserului rămâne verificat separat prin ATF Debug și Playwright MCP.

</details>

<details>
<summary><strong>Vocabularul runtime</strong></summary>

- **owner unic** — `ExtentReportRuntimeVocabulary` deține numele funcțiilor
  injectate, selectorii DOM, atributele `data-atf-*`, clasele CSS semantice și valorile finite de status;
- **emisie** — `ExtentReportRuntimeCore` publică primitivele în ordine stabilă,
  prin emitătoare mici; protocolul nu este reconstruit în concatenări de stringuri;
- **compoziție** — `ExtentReportRuntimeModule` păstrează ordinea semantică și
  mapează fiecare controller la un singur asset/module;
- **boundary** — vocabularul, modelul și asset-urile rămân responsabilități ale
  librăriei; fixture-urile și browserul aparțin consumerului;
- **proof extern** — matricea component/integration/E2E, contractele de test și
  limita de coeziune sunt documentate în [README-ul `atf-reporting-tests`](../atf-reporting-tests/README.md).

</details>

<details>
<summary><strong>Consumerul de compoziție</strong></summary>

`atf-reporting-tests` compune Mock, execuție, validare, fixture-uri API, Playwright și ATF Debug. [README-ul](../atf-reporting-tests/README.md) și [ghidul testelor Extent](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md) dețin structura pachetelor, adnotările Test Kit, YAML-ul mock, locatorii, setup-ul, fixture-urile și rădăcinile compoziției.

Testele consumatorilor pot folosi contractele Reporting fără dependențe inverse ale bibliotecii. Selecția unit/componentă/integrare/E2E rămâne la harness.

</details>


</details>

<a id="input-and-configuration-in-the-library"></a>
<a id="intrări-și-configurare-în-bibliotecă"></a>
## Intrări și configurare în bibliotecă

<details>
<summary><strong>Intrări și configurare în bibliotecă</strong></summary>

Producția `atf-reporting` deține numai configurația necesară publicării: `ReportingSettings`, `ExtentReportConfiguration`, contextul de pornire și loaderul YAML. Consumatorul furnizează configurația; reporting-ul validează limitele, output directory, numele fișierului, timestamp policy și politica typed de captură înainte de publication.

YAML-ul gol/null și secțiunile absente/null păstrează defaults. Rădăcina și secțiunile `reporting` / `reporting.extent`, când au conținut, trebuie să fie obiecte. Bugetele cer numere integrale în intervalul `int`: assertions strict pozitiv, body nenegativ; zero dezactivează numai plafonul body. Fracțiile și stringurile numerice sunt refuzate, fără conversie sau trunchiere implicită.

Cheile necunoscute sunt refuzate în cele două secțiuni deținute. Celelalte secțiuni rădăcină și conținutul `reporting.console` aparțin altor owneri. `extent.enabled` este încărcat în configurație; callerul decide dacă deschide sesiunea. Constructorul direct al rendererului publică explicit, indiferent de acest flag.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Input[typed input] -->|alimentează| Model[semantic model]
    Model -->|intră în| Render[renderer]
    Render -->|folosește| Assets[CSS + JavaScript]
    Assets -->|formează| Output[configured artifact]
```

<details>
<summary><strong>Legendă — ce configurează reporting-ul și ce nu</strong></summary>

- reporting-ul poate citi configurația de output și limitele de display;
- politica de screenshot este browser-neutral și poate fi setată prin
  `reporting.extent.screenshotPolicy`; mock-ul, endpoint-ul și browserul aparțin consumerului;
- output-ul este configurabil, iar documentația nu păstrează nume sau căi de run;
- un status este primit semantic de la execution/validation și doar publicat.
</details>

Pentru body-uri și assertions, `null` rămâne diferit de string gol; redaction-ul se aplică înainte de render, iar limitele sunt typed și configurabile. `POST` și `PUT` pot avea request/response JSON; `GET`, `204` și `304` păstrează explicit absența body-ului.

<a id="policy-typed-for-catch-evidence"></a>
<a id="politică-tipizată-pentru-dovezile-de-captură"></a>
### Politică tipizată pentru dovezile de captură

`ReportScreenshotPolicy` este contractul public pentru politica de publicare a capturilor UI. Nu se pasează booleene sau string-uri arbitrare prin publisher; se alege o valoare enum, iar punctul de captură este explicit atunci când un flow marchează o stare finală:

Contractul transversal — inclusiv diferența dintre flow mode, screenshot policy, capture source și publisher — este în [`docs/reporting/ATF_Evidence_Capture_Contract.md`](../docs/reporting/ATF_Evidence_Capture_Contract.md). Acest README păstrează numai partea deținută de `atf-reporting`: enum-ul de publication policy, validarea target-ului și proiecția în artifact.

| Valoare YAML/API | `CapturePoint` publicat | Utilizare |
|---|---|---|
| `each-checkpoint` | checkpoint, final, failure | compatibil cu comportamentul implicit; păstrează evidence pentru fiecare stare |
| `final-only` | final | un flow lung publică numai starea finală declarată explicit |
| `failure-only` | failure | raport compact, orientat pe diagnostic |
| `final-and-failure` | final, failure | starea de succes și dovada de regresie sunt păstrate |
| `none` | niciunul | flow fără screenshot, păstrând acțiunile și assertions |

- `UiExtentReportSession` expune overload-ul cu `ReportScreenshotPolicy`;
- `UiPhase` expune overload-ul cu `ReportScreenshotPolicy.CapturePoint.FINAL`;
- `UiEvidencePublisher` verifică target-ul numai când payload-ul va fi publicat;
- un target lipsă nu poate produce un screenshot orfan;
- contractul este verificat în `atf-reporting-tests` prin teste unitare și
  integration pe HTML local, fără browser și fără Practice Shop;
- seam-ul typed pentru configurare extinsă este `ReportEvidenceProfile`;
- profilul compune `ReportEvidenceFlowMode`, `ReportScreenshotPolicy`,
  `ReportEvidenceCaptureSource` și `ReportUiActionDetailsMode`;
- `ReportUiActionDetailsMode` selectează `INCLUDED_COLLAPSED` sau `SUMMARY_ONLY`;
  schimbă numai disclosure-ul acțiunilor Playwright, nu capturarea, aserțiunile sau verdictul;
- `ReportEvidenceCaptureProvider` este seam-ul public pentru browser sau mock;
  `ReportEvidenceProfile.capture(...)` aplică policy înainte de provider, verifică source-ul și validează encoding-ul/semnătura prin `ReportScreenshot.hasPngSignature(...)` când captura este permisă;
- `flowMode` este aplicat de lifecycle-ul reporting, nu doar păstrat ca metadata;
- `SCREEN_CHECKPOINTS` publică fiecare propoziție Gherkin independent, ca înainte;
- `UNIFIED_FLOW` publică un singur request Gherkin pentru fază: preferă ultimul
  checkpoint `THEN` (altfel ultimul checkpoint) și păstrează titlul scenariului separat ca metadata, fără duplicate Gherkin sau `Checkpoint N`;
- acțiunile și assertions UI sunt agregate într-o singură validare UI; exchange-urile
  API selectate sunt grupate într-o singură validare API, soră cu validarea UI sub același checkpoint Gherkin, în ordinea execuției;
- screenshot policy rămâne independentă de flow mode: capturile permise se
  publică în validarea UI comună, iar `FINAL_ONLY` include doar captura marcată `FINAL`;
- profilul se construiește prin builder sau `fromConfig(...)` și se pasează în
  `UiExtentReportSession.openConfigured(..., profile)`;
- profilul descrie policy și proveniență, nu execută browserul; mock-ul și
  Playwright rămân în consumer/test scope;
- entry point-ul preferat pentru sesiunea UI este
  `UiExtentReportOptions.builder(outputDirectory)`;
- builder-ul grupează `fileName`, `AtfConsoleSink`, `ReportEvidenceProfile` și
  `timestampEnabled`, iar overload-urile istorice rămân delegări de compatibilitate;
- configurația se încarcă o singură dată, iar `openConfiguredResolved` poate
  dezactiva timestamp-ul fără a reconstrui o a doua configurație.

<a id="json-evidence-and-ui-rendering-components"></a>
<a id="dovezi-json-și-componentele-de-randare-ui"></a>
### Dovezi JSON și componentele de randare UI

Contractul body-ului HTTP separă direcția de format, inclusiv pentru trafic extern non-JSON:

- `ReportJsonBody` păstrează payload-ul, `Direction.REQUEST/RESPONSE` și
  `Format.JSON/FORM/TEXT`; numele istoric nu impune formatul JSON;
- `AtfReportPorts.Request.body(...)` este canalul tipizat; Extent și fallback
  grupează după direcție, nu după textul etichetei;
- constructorul cu două argumente și portul `json(label, body)` păstrează
  convenția JSON istorică; direcția legacy se deduce o singură dată la intrare din prefixul `REQUEST`, altfel este `RESPONSE`;
- adaptorii legacy care implementează numai `json(...)` rămân compatibili prin
  delegarea implicită a `body(...)`; pentru păstrarea metadatelor tipizate implementează explicit canalul nou;
- `ApiExchangeEvidence` clasifică form-urlencoded/multipart ca `FORM`, documentul
  JSON valid ca `JSON` chiar dacă MIME-ul este `text/html`, iar restul ca `TEXT`; MIME-ul upstream nu este rescris;
- etichetele sunt `REQUEST/RESPONSE JSON`, `REQUEST/RESPONSE FORM BODY` sau
  `REQUEST/RESPONSE BODY`, numai pentru body `AVAILABLE`; `ABSENT` explică lipsa confirmată a body-ului, iar `NOT_CAPTURED` explică lipsa dovezii. Niciuna dintre aceste două stări nu publică un document JSON. Textul capturat `null` rămâne JSON disponibil, distinct de ambele stări.

<a id="fidelity-of-the-request-and-the-assertion-owner"></a>
<a id="fidelitatea-request-ului-și-ownerul-aserțiunilor"></a>
#### Fidelitatea request-ului și ownerul aserțiunilor

| Input tipizat | Publicare |
|---|---|
| `ReportRequestHeaders.observed(captured)` | headerele observate sunt autoritative; filtrarea browser noise și redacția nu adaugă `Accept` sau `Content-Type` |
| `ReportRequestHeaders.configured(defaults, overrides)` | composition root-ul declară default-urile efective; override-ul înlocuiește cheia case-insensitive |
| `ReportRequest.builder(method, path)` | observație fără headere implicite; `body(text, availability)` păstrează separat conținutul și disponibilitatea |
| `ReportRequest.toBuilder()` | copiere imutabilă, cu sursa headerelor, autentificarea și disponibilitatea păstrate |
| constructorii existenți `ReportRequest(...)` | compatibilitate pentru clientul API JSON ATF; nu reprezintă capturi browser |

Request details și manual replay consumă aceeași proiecție de headere. MIME-ul response-ului nu completează MIME-ul request-ului. Portul legacy `json(...)` poate primi explicit valoarea JSON `null`; el nu dovedește că un body HTTP a fost capturat și nu înlocuiește `ReportBodyAvailability`.

| Owner / caz | Contract Fails |
|---|---|
| `ReportEvidenceOwner.UI/API` | aparține validării și snapshot-ului; `data-atf-evidence-owner` are prioritate față de euristicile legacy, nu este dedus din titlul liber |
| UI FAIL | `STEP`, fără propagarea statusului către API PASS |
| API FAIL | `REQUEST`, validarea, cauza și checkpoint-ul Gherkin proprietar; UI PASS rămâne independent |
| corelare API FAIL, exchange-uri PASS | `API correlation`, nu request-ul-soră PASS sau durata lui |

<a id="fidelitatea-json"></a>

Proiecția JSON păstrează token-urile numerice publice și toate câmpurile duplicate la redactare și pretty-print. Fiecare valoare sensibilă este mascată integral. Proiecția precedă preview-ul configurat fără a rescrie corpul brut sau verdictul capturat.

Formatarea comună nu modifică request-ul executat:

- redaction-ul se aplică primul; numai `Format.JSON` folosește pretty-print-ul
  determinist comun `ReportJsonBodyFormatter`;
- form/text păstrează conținutul redactat fără conversie în JSON; limita
  `bodyMaxDisplayCharacters` se aplică după formatarea pentru afișare;
- markerul de truncare arată prefixul și lungimea totală; `0` publică body-ul
  complet;
- obiectele, array-urile, scalarul și `null` sunt păstrate;
- payload-ul invalid rămâne neschimbat pentru diagnostic și nu este transformat
  artificial în JSON; escaping-ul HTML protejează și secvențe precum `</textarea>`;
- `ApiBodyMediaComponentTest` din `atf-reporting-tests` verifică media/capture,
  redacția și escaping-ul în Extent, fallback și UI+API, plus direcția independentă de eticheta vizibilă.

Protecții comune pentru body-uri deja implementate:

- `MultipartEvidenceRedactor` redactează valorile sensibile înainte de display,
  replay și console, inclusiv multiline, delimitări incomplete și aliasuri; datele publice și delimitările rămân auditabile.
- `AVAILABLE` whitespace rămâne text capturat și apare în replay; nu este
  confundat cu `ABSENT`, JSON literal `null` sau `NOT_CAPTURED`.
- Semnătura body-ului text păstrează whitespace-ul; canonicalizarea JSON și
  portul JSON legacy au contract separat.
- `ApiMultipartBodyComponentTest` și `ApiWhitespaceBodyComponentTest` verifică
  Extent, fallback și UI+API cu date sintetice; proba nu cere cont sau site real.

`ExtentUiEvidenceRenderer` este orchestration-only:

- markup-ul este împărțit în `ExtentUiActionRenderer`,
  `ExtentUiObservationRenderer` și `ExtentUiAssertionRenderer`;
- escaping/status/publication sunt primitive comune în `ExtentUiEvidenceMarkup`;
- fiecare fragment poate fi testat componentar, iar testele de session verifică
  compoziția reală și screenshot-ul inline;
- shell-ul semantic pentru disclosure-uri este reutilizat de Extent și fallback
  HTML prin `ReportEvidenceMarkup`;
- începutul, titlul accesibil, glyph-ul și închiderea nu se copiază în fiecare
  renderer;
- body-ul rămâne responsabilitatea renderer-ului concret: Extent poate publica
  markup vendor-specific, iar fallback-ul păstrează `<pre>`.

<a id="normalization-of-evidence-in-the-artifact"></a>
<a id="normalizarea-dovezilor-în-artefact"></a>
### Normalizarea dovezilor în artefact

Normalizarea este un boundary de publicare, nu o a doua sursă de evidence:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Java[renderer Java] -->|publică| Canonical["Disclosure canonic"]
    Canonical -->|păstrează| Dom["Request / response / trace"]
    Legacy[JavaScript legacy] -->|completează| Dom
```

<details>
<summary><strong>Legendă — cine scrie și cine doar completează</strong></summary>

- renderer-ul Java publică disclosure-ul canonical și metadata typed;
- JavaScript-ul completează numai rândurile vendor legacy care lipsesc;
- un disclosure existent nu este înlocuit și nu se reserializează inutil;
- request JSON, response JSON și execution trace rămân împreună în DOM;
- idempotența este verificată în `atf-reporting-tests`, inclusiv pe artifact HTML.

</details>

</details>

<a id="publication-and-output"></a>
<a id="publicare-și-ieșire"></a>
## Publicare și ieșire

Output-ul este configurabil prin `reporting.extent.outputDirectory` și `fileName`; runtime-ul UI folosește separat directorul UI configurat de test. Documentația descrie numai politica și pattern-ul de output, nu nume concrete de rapoarte generate.

`ExtentReportSession.close()` deține finalizarea și confirmarea publicării:

Argumentele și metadatele constructorului sunt validate înaintea achiziției. Dacă inițializarea rendererului sau încărcarea assets eșuează după achiziție, sesiunea eliberează workspace-ul și păstrează cauza primară, inclusiv pentru `Error`.

| Lifecycle | Extent | Fallback HTML |
|---|---|---|
| `flush()` | actualizează starea staged; raportul anterior rămâne public | scrie snapshot-ul curent la destinație |
| `close()` | finalizează și publică; eliberează workspace-ul | publică ultimul snapshot |
| thread | sesiune confinată thread-ului care a creat-o | fără guard; consumerul serializează accesul |
| path | absolut și normalizat la deschidere | păstrează path-ul primit; preferați o cale absolută |

Portul comun nu promite că `flush()` este commit. Scope-urile se închid copil → părinte înaintea sesiunii.

O eroare după începerea finalizării lasă sesiunea marcată închisă; un nou close nu reîncearcă publicarea. Refuzul Extent pentru thread greșit precede finalizarea și nu închide sesiunea. Callerul verifică rezultatul înainte să anunțe artifactul.

- finalizează nodurile, face flush, publică artifactul staged și confirmă
  existența fișierului final;
- numai după confirmare trimite sink-ului `REPORT_PUBLISHED` cu calea absolută
  normalizată;
- reînchiderea nu emite un duplicat, iar publicarea eșuată nu anunță succes;
- sink-ul este diagnostic: eșecul lui nu schimbă verdictul testului;
- afișarea și opt-in-ul la consolă aparțin
  [ATF Console](../atf-console/README.md); evenimentul nu activează automat fiecare consumer.

Cleanup-ul asset-urilor Spark tratează bounded atât `AccessDeniedException`, cât și celelalte `FileSystemException`: maximum patru încercări, cu 50 ms între ele. O eroare I/O de alt tip nu este reîncercată; epuizarea limitei se propagă, iar întreruperea oprește cleanup-ul și păstrează flag-ul thread-ului.

<a id="delayed-navigation-and-explicit-interaction"></a>
<a id="navigare-amânată-și-interacțiune-explicită"></a>
### Navigare amânată și interacțiune explicită

- `atfOpenTest` asociază deschiderea amânată cu generația navigării curente.
- Un salt nou sau o interacțiune explicită în Tests invalidează callback-ul anterior.
  O închidere prin mouse, Enter sau Space rămâne în vigoare.
- La fiecare tranziție, taburile își resetează starea, iar destinația vizibilă
  primește `active` și `aria-current="page"`. Deep-link-ul urmează aceeași cale.
- Linkurile cu pictogramă includ eticheta în numele accesibil.

<a id="return-to-failed-comparison"></a>
<a id="revenirea-la-comparația-eșuată"></a>
#### Revenirea la comparația eșuată

În Extent, Fails păstrează tipul dovezii și ordinalul ei în scenariul original, alături de clasa și indexul scenariului. Identificatorul este păstrat în hash, inclusiv după reload; textul trunchiat nu este folosit pentru identificare.

Auditul distinge cauzele de scenariile care le dețin:

| Fapt | Semnificație și expected |
|---|---|
| `failureCount` | rânduri atomice Fails; un scenariu poate avea mai multe cauze |
| `failedScenarioCount` | identități distincte owner + index de scenariu; se compară cu statusurile manifestului independent |
| constructorul legacy cu patru argumente | păstrează formatul cu un rând de sumar per scenariu; extracția atomică transmite explicit și numărul scenariilor |
| record pattern Java | deconstrucția folosește cele cinci componente; constructorul legacy păstrat nu implică aceeași aritate pentru pattern-uri la recompilare |

Documentul pornește colapsat. Backlink-ul dezvăluie dovada exactă și toți strămoșii ei; restul arborelui rămâne închis.

- Ordinalul numără numai comparațiile originale. Sumarul vizual derivat nu
  adaugă o cauză și nu poate deplasa destinația după normalizarea HTML-ului.
- Grupurile cu aceeași etichetă păstrează fiecare comparația și cauza proprie;
  navigarea inversă și reload-ul folosesc aceeași identitate typed.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Index["Fails"] -->|identifică| Scenario["Scenariu + tip + ordinal"]
    Scenario -->|deschide| Path["Fază / pas / validare"]
    Path -->|arată| Row["Dovada originală"]
```

<details>
<summary><strong>Legendă — cale exactă și probă independentă</strong></summary>

- `openScenarioFailurePath` rezolvă rândul indexat și deschide numai ancestorii
  săi, inclusiv assertion-step și disclosure-urile native. SETUP, TEST BODY și TEARDOWN folosesc aceeași cale; un checkpoint ulterior nu deschide primul pas.
- `PublishedFailureNavigationComponentTest` verifică UI/API/component, panouri
  înguste și desktop, tastatură, reload și navigare repetată. Etichetele repetate și preview-urile identice nu pot substitui identitatea comparației.
- Oracolul verifică vizibilitatea înaintea oricărei expandări asistate și
  respinge faza închisă sub un scenariu vizibil. Vecinul PASS rămâne colapsat; verdictul și coloanele comparației originale se păstrează.
- Un FAIL fără comparații indexează diagnosticele de execuție existente, pe
  faze, cu tip explicit. Fails arată DIAGNOSTIC și EVIDENCE; nu fabrică expected, actual, validări contractuale sau identitate HTTP. Extent agregă lanțul într-o singură intrare Fails, iar Tests păstrează disclosure-ul fiecărei faze; fallback păstrează câte o intrare Fails navigabilă per fază. Cauza respectă bugetul configurat.
- Fallback-ul păstrează ordinalul proiecției semantice: diagnosticele fazei, apoi
  comparațiile copiilor în ordinea arborelui. Backlink-ul deschide disclosure-ul original și păstrează ruta la reload, inclusiv când diagnosticele sunt intercalate. Ruta deține scroll-ul: restaurează după inițializarea documentului și layout-ul coloanelor, fără restaurarea automată concurentă a poziției de către browser.
- `PublishedFailureNavigationEdgeComponentTest` verifică separat aceste margini,
  preview-uri configurate, tastatură, scroll și control negativ pentru ancestor ascuns. Deschiderea legacy și cea exactă reutilizează aceeași funcție de reveal.

</details>

<a id="prosperity-of-visual-evidence"></a>
<a id="prospețimea-dovezii-vizuale"></a>
### Prospețimea dovezii vizuale

Un HTML generat înainte de recompilarea claselor sau a resurselor reporting este un artifact istoric, nu dovadă pentru codul curent. Pentru orice audit vizual:

- regenerează raportul după build-ul care conține schimbarea;
- verifică întâi testele component/integration, apoi raportul proaspăt;
- nu redeschide un ToDo dintr-un artifact vechi dacă rendererul actual are deja
  contractul și testul corespunzător;
- dacă artifactul vechi contrazice contractul curent, marchează-l stale și nu-l
  copia în feedback sau README.

Digesturile folosite intern pentru grouping nu devin evidence umană: HTML-ul public proiectează numai starea bounded (`body=present|absent`, `internal digest hidden`).

`ReportPublicationCoordinator` are următoarele responsabilități:

- protejează publication path, lock-ul și concurența;
- poate folosi identitatea/hash-ul intern pentru ownership și deduplicare, fără
  să-l afișeze în HTML ca înlocuitor pentru evidence-ul uman;
- aplică retry bounded după tentativa atomică pe filesystem-uri care pot păstra
  temporar fișierul deschis;
- aplică aceeași regulă pentru raportul final, decorarea Extent și dovezile UI inline. Numai `AtomicMoveNotSupportedException` permite o înlocuire neatomică;
- propagă eroarea persistentă după ultima încercare;
- păstrează retry-ul în production publication boundary, nu în test-kit și nu în
  browser.

Un refuz al mutării atomice propagă eroarea originală și lasă raportul anterior la destinație. Eșecul mutării de rezervă păstrează diagnosticul lipsei suportului atomic, iar eșecul curățării temporarului rămâne atașat erorii de publicare. [Martorii publicării](../atf-reporting-tests/src/test/java/atf/reporting/publication/ReportPublicationCoordinatorTest.java)

<a id="verification-for-contributions"></a>
<a id="verificare-pentru-contribuții"></a>
## Verificare pentru contribuții

Gate-ul nativ `mvn -f atf-reporting/pom.xml test` selectează explicit pachetul `atf.reporting.standalone` și implicit eșuează dacă nu descoperă teste. Un `BUILD SUCCESS` fără clase/cazuri executate nu dovedește contractul librăriei.

| Control | Contract de păstrat |
|---|---|
| [Release Reporting Tests](../atf-reporting-tests/README.md) | profilul `reporting-release`: suita unitară completă și probele browser pe sursă/JAR, cu CodeSource înregistrat; gate-ul nativ rămâne separat |
| Controale negative | request-ul și durata fazei corecte, inițializare unică și PNG original |
| Host Fails | clasă proprie, separată de `.detail-body` nativ; hash/reload și selecția Tests păstrează diagnosticul; arborele complet se deschide prin backlink |

[ReportingStandaloneVerdictComponentTest](src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java) este proba de componentă nativă pentru lifecycle, status și snapshot, cu JUnit `@Tag("component")`, fără importuri ATF externe sau browser. Proiecția browser este verificată separat în [ReportingVerdictProjectionComponentTest](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/ReportingVerdictProjectionComponentTest.java).

În selecția reactorului, `-Dsurefire.failIfNoSpecifiedTests=false` permite omiterea modulelor fără testul selectat; nu califică gate-ul nativ.

```text
cod live curent
  → staging extern nou (target/artifacts excluse)
  → test focalizat
  → gate unit/component/integration
  → gate E2E dacă se schimbă DOM/layout/interacțiunea
  → ATF Debug + Playwright/Chromium headless
  → reconciliere live ↔ staging
  → sync selectiv și README owner actualizat
```

Checklist-ul de aici este doar harta rapidă. Checklist-ul normativ, cu reguli obligatorii/condiționale și pași de explorare manuală, este în [`../atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md`](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/README.md).

<details>
<summary><strong>Checklist browser — responsabilitatea consumerului</strong></summary>

- Verifică `Tests`, `Overview`, `Categories`, `Fails` și linkurile directe.
- Verifică expandările implicit colapsate, exceptând cerințele explicite ale contractului.
- Inspectează `＋/−` inline, capturile, acțiunile, observațiile de audit și aserțiunile.
- Verifică `scrollWidth <= clientWidth`, wrapping-ul și stilurile calculate.
- Refuză `<hr>` decorative, erori console/page și resurse defecte.
- Reconciliază JSON-ul request/response publicat, statusul și proveniența mock.
- Folosește ATF Debug cu Chromium/Playwright MCP; păstrează rulările active și evită browserul Windows nativ.

</details>

<a id="contracts-and-feedback"></a>
<a id="contracte-și-feedback"></a>
## Contracte și feedback

- contract semantic: [`docs/reporting/ATF_Reporting_Contract.md`](../docs/reporting/ATF_Reporting_Contract.md);
- contract display/layout: [`docs/reporting/ATF_Reporting_Display_Contract.md`](../docs/reporting/ATF_Reporting_Display_Contract.md);
- arhitectură: [`docs/architecture/ATF_Architecture.md`](../docs/architecture/ATF_Architecture.md);
- bune practici: [`docs/practices/README_Atf_BestPractices.md`](../docs/practices/README_Atf_BestPractices.md);
- feedback activ: [`docs/feedback/README.md`](../docs/feedback/README.md).

README-ul păstrează contractele validate, limitele și criteriile de testare; starea gap-urilor rămâne în [registrul de feedback](../docs/feedback/README.md). O regulă intră aici numai după ce este confirmată de codul și testele live; până atunci rămâne feedback auditabil, nu documentație stabilă.

<details>
<summary><strong>Detaliu — asset-uri browser native și guvernare Java</strong></summary>

CSS-ul și JavaScript-ul livrat în HTML se păstrează în `src/main/resources`, în fișiere mici, grupate după responsabilitate (`theme`, `overview`, `evidence`, `navigation`, `filters`, `runtime-core`, `duration`). Overview-ul folosește separat `overview-layout.css`, `overview-tag-audit.css`, `overview-category-tables.css` și `overview-category-status.css`, iar scenariile folosesc `theme-scenario.css`; nu există o regulă CSS duplicată în facade-ul Java. `ReportAsset` este vocabularul unic al asset-urilor, iar `ReportAssetManifest.production()` este inventarul validat și ordonat folosit de publication boundary. Manifestul respinge duplicate de asset/path/owner, resurse din afara namespace-ului reporting, extensii incompatibile cu formatul și asset-uri lipsă. `ReportAssetLoader` citește resursa din classpath, iar `ReportAssetComposer` rezolvă token-urile Java (inclusiv culorile finite) și produce corpul final păstrând identitatea typed a asset-ului; ordinea efectivă de compoziție rămâne explicită în facade-urile runtime. Aceeași graniță este folosită de cele nouă asset-uri `duration-*.js` și de cele trei asset-uri `runtime-core-*.js`; fragmentele JavaScript păstrează ownership-ul semantic, iar facade-urile Java păstrează doar ordinea de compoziție.

Sursele native `.css` și `.js` rămân formatate pe mai multe linii în classpath, pentru review, depanare și teste component. `ReportAssetLoader.load(...)` și `render(...)` expun această sursă lizibilă; `loadForPublication(...)` și `renderForPublication(...)` trec numai copia destinată HTML-ului prin `ReportAssetCompactor`. Compactorul elimină whitespace-ul și comentariile sigure în afara valorilor quoted, păstrează spațiile semnificative din text, selectorii și expresiile JS/CSS și nu modifică fișierele native. Astfel HTML-ul Extent nu primește enter-uri de indentare inutile, iar sursa rămâne ușor de întreținut și de testat separat.

`ReportAssetSizeInventory` măsoară separat bytes pentru fiecare sursă nativă și copia publicată, agregat pe format și owner. El este un instrument de diagnostic și contract test. `ReportAssetSizeBudget` primește limitele din configurația consumerului pentru total, format și owner și produce doar încălcările observate; nu are baseline hardcodat. Bundle-ul HTML/evidence se bugetează în consumer, unde există artifactul complet, nu în biblioteca standalone. Astfel o optimizare poate fi verificată fără să transforme numele sau hash-ul artifactului în API.

Sursele native JavaScript/CSS folosesc LF, guvernat de `.gitattributes` al modulului; bugetele rămân comparabile în checkout-uri Windows/Linux. Compactarea modifică numai copia publicată.

Facade-urile Java (`AtfFallbackTheme`, `AtfReportOverviewCss`, facades-urile CSS theme/evidence, `HtmlReportNavigationScript`, `ExtentReportRuntimeEvidenceRoles` și `ExtentReportRuntimeTestFilters`) rămân API-ul de integrare. Ele nu reconstruiesc corpul scriptului prin concatenări mari; Java guvernează doar asset-ul, token-urile și ordinea de compoziție. `ExtentReportRuntimeTestsVocabulary.Template` guvernează placeholder-ele asset-ului, iar funcțiile comune (`aggregateClassDurations`, `captureDomContract`) provin din vocabularul runtime central, nu din string-uri izolate în facade. Contractul se verifică separat prin teste de asset, component și browser E2E.

</details>

<a id="consistency-of-the-status-transmitted-by-the-caller"></a>
<a id="consistența-statusului-transmis-de-caller"></a>
## Consistența statusului transmis de caller

<details>
<summary><strong>Consistența statusului transmis de caller</strong></summary>

`ReportStatusAggregator.resolve(...)` reconciliază statusul callerului cu rezultatele efective ale rândurilor și scope-urilor copil. Evaluarea business rămâne la consumer; Reporting nu compară din nou expected cu actual.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Rows["Rânduri evaluate"] -->|reconciliază| Verdict["Status efectiv"]
    Verdict -->|închide| Scope["Scope + părinți"]
    Scope -->|proiectează| Views["Snapshot + vederi"]
```

<details>
<summary><strong>Legendă — aceeași politică în Extent, fallback și recorder</strong></summary>

- Severitatea efectivă nu poate fi redusă prin `complete(PASS)` sau
  `complete(SKIP)` când există un rând ori copil FAIL.
- `AtfAssertion.resultStatus` păstrează politica evaluată; `passed=false` cu
  `resultStatus=PASS` este respins înaintea publicării. Un SKIP explicit este valid.
- Statusul de închidere absent contribuie INFO; observația INFO nu inventează un verdict
  business. O excepție așteptată este evaluată înaintea raportării și poate produce PASS.
- Console, Tests, Categories, Fails și Overview primesc verdictul reconciliat;
  comparația SKIP nu devine cauza FAIL a unui request imbricat.
- Apelurile `assertions(...)` repetate înlocuiesc setul încă nepublicat, inclusiv
  numele și verdictul din recorder. Snapshot-ul păstrează request-urile imbricate, fără a stoca valorile integrale ale comparației în populația semantică.
- Bufferul UI păstrează verdictul checkpoint-ului înaintea publicării
  UNIFIED_FLOW, inclusiv peste faze. Fiecare scenariu-soră își păstrează rezultatul.
- Bugetul redactat rămâne implicit 240 inclusiv elipsa; statusul nu se calculează
  din preview, badge sau HTML.

</details>

<a id="evidence-ui-and-setup-in-fallback"></a>
<a id="evidence-ui-și-setup-în-fallback"></a>
### Evidence UI și setup în fallback

`ReportRequestUiEvidence` păstrează acțiunile, capturile și modul de disclosure în snapshot-ul fallback; contoarele nu înlocuiesc conținutul auditabil. `ReportSetupEvidenceMarkup` proiectează aceleași comparații setup în ambele renderere.

- Expected/actual sunt redactate integral înaintea plafonului configurat,
  implicit 240 inclusiv elipsa; un FAIL dincolo de preview rămâne FAIL.
- `publishSetup` păstrează statusul aserțiunilor deja evaluate, chiar dacă
  apelantul furnizează PASS; Reporting nu reevaluează comparația din textul afișat.
- Un request cu acțiuni ACTION acceptă cel mult o captură inline distinctă.
  Galeriile fără acțiuni și validările media își păstrează comportamentul; inputul incompatibil este refuzat înaintea mutației, cu starea validă recuperabilă.
- `UiSetupFallbackParityComponentTest` verifică 240/18, captura inspectabilă,
  Enter/Space, verdictul și absența unui HTTP fictiv în Extent/fallback.

<a id="the-astronomical-nature-of-the-scope-transitions"></a>
<a id="atomicitatea-tranzițiilor-de-scope"></a>
### Atomicitatea tranzițiilor de scope

Recorderul semantic validează tranziția înaintea mutației modelului, nodurilor, contoarelor sau notificărilor. Extent și fallback folosesc aceeași decizie; un apel respins păstrează snapshot-ul și permite publicarea stării valide.

| Operație | Contract |
|---|---|
| `complete(status)` valid | o singură tranziție; dovezile copiilor păstrează politica FAIL/SKIP/INFO/WARNING |
| completare repetată sau părinte cu copii deschiși | refuz fără efecte; copiii pot fi închiși, apoi părintele completat normal |
| `close()` după completare | idempotent; fără notificări ori publicare duplicate |
| `close()` înainte de completare, fără copii deschiși | completează FAIL; nu inventează un rezultat business PASS |
| `close()` cu copii deschiși | refuz fără abandonarea părintelui ori decrementarea contoarelor |
| scriere după completare/închiderea sesiunii | refuz înaintea mutației; snapshot-ul rămâne inspectabil |
| eroare la închiderea/publicarea sesiunii | cauza se propagă; sesiunea se închide, iar al doilea close nu reîncearcă publicarea |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Caller["Apel"] -->|validează| Decision["Decizie semantică"]
    Decision -->|acceptă| State["Stare"]
    State -->|proiectează| Renderer["Extent / fallback"]
    Decision -->|refuză| Intact["Stare intactă"]
```

<details>
<summary><strong>Legendă — lifecycle validat înaintea efectelor</strong></summary>

- Refuzul de protocol nu creează noduri, evidence, statusuri sau evenimente parțiale.
- Închiderea implicită FAIL păstrează verdictul sigur al unui scope incomplet;
  închiderea copiilor este explicită, fără rollback ori retry ascuns în renderer.
- Consola este best-effort în ambele renderere; eroarea diagnostică nu întrerupe
  tranziția și nu schimbă verdictul. Compozitorul UI are [protocolul propriu de publicare](#cauza-publicării-și-scope-urile-deținute): aceeași cauză inițială și erori close secundare în suppressed.
- Colecțiile de aserțiuni sunt capturate o singură dată înaintea actualizării
  modelului și recorderului; un element null nu șterge rândurile valide anterioare.
- Agregatul de rețea ocupă un singur slot semantic, indiferent de înlocuire sau
  de detaliile adăugate ulterior; null este no-op pe un request încă deschis.
- `ReportingScopeAtomicityComponentTest` adaugă probe pentru payload invalid,
  input schimbător, agregat înlocuit și erori de publicare, fără comparații business.
- `ReportScopeAtomicityComponentTest` verifică porturile publice, mutațiile tardive,
  request-urile imbricate, refuzul recuperabil, sesiunea închisă și notificarea unică.

</details>

</details>

<a id="safe-projection-of-assertions"></a>
<a id="proiecția-sigură-a-aserțiunilor"></a>
## Proiecția sigură a aserțiunilor

Checkpoint-urile UI păstrează valorile lungi Expected și Actual în rândurile lor. Capturează valorile redactate complet înainte de previzualizare. Reporting gestionează previzualizarea și extinderea în Extent și fallback. [Contractul de afișare al aserțiunilor](../docs/reporting/ATF_Reporting_Contract.md#assertion-value-budget)

<details>
<summary><strong>Proiecția sigură a aserțiunilor</strong></summary>

`AssertionAuditReport` publică faze și pași de aserțiuni prin `AtfReportPorts.Session`; nu depinde de JUnit, Test Kit sau Validation. Consumerul îi furnizează identitatea, rândurile evaluate, statusul fazei și diagnosticul.

`AssertionAuditReport.publishStep` publică și un grup non-HTTP într-o fază deținută de caller, fără să o închidă. Refolosește agregarea statusurilor typed; un FAIL evaluat nu poate fi slăbit de un PASS cerut, iar un grup gol nu fabrică pași.

`ReportAssertionSummary` deține sumarele neutre de expected și failure folosite de consumeri. Redactează după numele câmpului înaintea bugetului integral de 240, inclusiv elipsa; rândurile complete și decizia business rămân la caller.

JSON-ul valid este redactat semantic înaintea formatării: cheile Unicode, valorile sensibile scalare/array/obiect și câmpurile duplicate sunt tratate fără pierderea câmpurilor nesensibile. Canalul JSON explicit omite documentul invalid; textul liber și sintaxa locatorilor păstrează redactorul textual, fără parsare impusă.

Fazele acestui publisher se deschid după evaluare. Overload-ul cu `ReportPhaseTiming` primește separat durata execuției deja măsurate și numărul callback-urilor; publicarea snapshot-ului nu înlocuiește timpul metodei.

Bugetul se configurează în YAML-ul Reporting și se capturează la deschiderea sesiunii. Implicitul este 240; sunt acceptate numai valori întregi pozitive:

```yaml
reporting:
  assertionMaxDisplayCharacters: 240
```

`Overview → System` afișează `Assertion preview = N characters`, din setarea efectivă a rendererului, inclusiv în fallback. Metadata consumerului și agregarea scenariilor nu pot suprascrie acest fapt. O sesiune comună păstrează același buget pe durata ei; modificarea configurației cere o sesiune nouă.

`AssertionAuditRun.assertionMaxDisplayCharacters()` furnizează același buget adaptoarelor componentelor AutoEx/Shop, înaintea colectării. Astfel o valoare configurată peste 240 nu este tăiată prematur la implicit. `bodyMaxDisplayCharacters` și limitele de captură HTTP sunt politici separate.

<details>
<summary><strong>Harta bugetelor — setare de sesiune sau helper diagnostic</strong></summary>

| Suprafață | Sursă | Semnificație |
|---|---|---|
| rânduri de aserțiuni și valoarea din System | [ReportingSettings](src/main/java/atf/reporting/configuration/ReportingSettings.java) | `assertionMaxDisplayCharacters` este pozitiv, implicit 240; se capturează per sesiune |
| afișare body | aceeași configurație | `bodyMaxDisplayCharacters` este independent, implicit 100; 0 dezactivează numai plafonul de afișare body |
| sumar diagnostic al excepției | [ReportFailureDescription](src/main/java/atf/reporting/evidence/diagnostic/ReportFailureDescription.java) | helperul redactează și plafonează la constanta implicită 240; nu citește setarea sesiunii |
| sumar diagnostic al comparațiilor | [ReportAssertionSummary](src/main/java/atf/reporting/evidence/diagnostic/ReportAssertionSummary.java) | aceeași limită proprie implicită; sumarul nu recalculează verdictul |

Extinderea limitei unui rând nu extinde automat sumarul diagnostic ori captura HTTP. Probele acestor helperi sunt la [Reporting Tests](../atf-reporting-tests/README.md#diagnosticul-neutru-al-excepțiilor); limita de afișare nu autorizează publicarea unui secret sau a valorii brute.

</details>

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Raw[Valori integrale] -->|evaluează| Verdict[Verdict]
    Raw -->|redactează| Safe[Text sigur]
    Safe -->|proiectează| Preview[Preview limitat]
    Budget[Buget rezolvat] -->|limitează| Preview
    Budget -->|afișează| System[Overview · System]
    Verdict -->|păstrează| Row[Rând auditat]
    Preview -->|completează| Row
```

<details>
<summary><strong>Legendă — redactare înaintea plafonului</strong></summary>

- Diagrama descrie datele la runtime, nu dependențe Maven.
- Bugetul rezolvat configurează colectorul și rendererul; System arată valoarea
  aceleiași sesiuni, fără un implicit copiat în metadata consumerului.
- Colectorul primește o politică de afișare la composition root; JSON-ul complet
  este redactat înainte de tăiere, astfel încât un secret lung să nu piardă contextul cheii.
- Valoarea integrală decide verdictul; raportul primește numai text sigur și limitat,
  implicit 240 de caractere inclusiv `…`. Expandarea nu publică un dump nelimitat.
- Aserțiunile directe E2E și valorile acțiunilor folosesc același buget total
  în Extent și fallback, inclusiv Fails; marcajul `…` intră în limită.
- Fails prioritizează acțiunea eșuată și timpul măsurat înaintea headline-ului
  excepției; un stack multiline nu consumă contextul de triere.
- `AssertionPreviewBudgetTest` și `BoundedFailureEvidenceComponentTest` verifică
  limita decodată, redacția completă și absența dump-ului brut; proba contextului este în `UiSetupFailureEvidenceComponentTest`.
- `ReportingPreviewConfigurationComponentTest` verifică YAML implicit/configurat,
  System în ambele renderere, metadata contradictorie și refuzul valorilor nepozitive. Probele de scope ale consumerilor verifică 18/240/480 individual și prin suită.
- `LegacyPreviewBudgetComponentTest` verifică în browser porturile UI directe,
  limitele 240/18, secrete peste granița tăierii și verdictul diferit dincolo de preview. Fails și backlink-ul folosesc limita capturată de scenariu.
- `Component assertions` rămâne colapsat inițial în Extent și fallback; un diagnostic
  fără comparații nu inventează un pas sau un request HTTP.
- Întreruperea prin assumption păstrează `SKIP` și diagnosticul `Abort reason`;
  un eșec real al unei aserțiuni neconsumate păstrează `FAIL`.
- `AssertionAuditPublicationComponentTest` protejează redacția în ambele renderere;
  `ComponentAssertionStepReportTest` protejează interacțiunea, ultimul rând și Fails → Tests.

</details>

<a id="diagnosis-without-failed-comparison"></a>
<a id="diagnostic-fără-comparație-eșuată"></a>
### Diagnostic fără comparație eșuată

O excepție apărută după verificări reușite sau înaintea primei comparații produce un diagnostic de execuție. `Fails` păstrează cauza fazei și legătura spre test; nu selectează un rând PASS drept comparație eșuată.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Checks["Comparații"] -->|păstrează| Tests["Tests"]
    Error["Excepție"] -->|păstrează cauza| Diagnostic["Diagnostic fază"]
    Diagnostic -->|identifică| Fails["Fails → Tests"]
```

<details>
<summary><strong>Legendă — comparații și excepții cu dovezi distincte</strong></summary>

- `AssertionStep` identifică dovada componentă. Fără un pas de aserțiuni,
  diagnosticul fără transport rămâne `execution`; nu este dedus un owner API.
- Indexul omite `REQUEST` și durata HTTP când nu există un request asociat;
  nu publică `No response duration recorded` pentru o eroare de componentă.
- `failureValidationCandidate` selectează numai comparații eșuate; un tabel
  anterior cu PASS rămâne disponibil în Tests, fără a deveni cauza erorii.
- Clasificarea folosește metadata verdictului sau celula `RESULT`; un `❌`
  din expected/actual este o valoare auditată, nu o comparație eșuată.
- Fazele executate fără comparații păstrează durata, inclusiv zero măsurat.
  Metadatele interne nu creează un control de expandare fără conținut.
- `ComponentExecutionDiagnosticReportTest` verifică Extent/fallback, diagnosticul
  fără comparații, cele 42 de rânduri colapsabile, tastatura și plafonul de 240.

</details>

<a id="timing-measured-prior-to-publication"></a>
<a id="timing-măsurat-înaintea-publicării"></a>
### Timing măsurat înaintea publicării

`AtfReportPorts.Phase.executionTiming(...)` acceptă o singură valoare tipizată pentru fază. Extent și fallback o păstrează în snapshot-ul semantic; constructorii și publisherii fără timing explicit își păstrează comportamentul existent.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Execution["Execuție"] -->|furnizează| Timing["ReportPhaseTiming"]
    Timing -->|proiectează| Phase["Fază"]
    Phase -->|însumează| Scenario["Totaluri"]
    Publication["Publicare"] -->|explică| Detail["Tooltip"]
    Capture["Capturi"] -->|explică| Detail
```

<details>
<summary><strong>Legendă — execuție, publicare și agregare</strong></summary>

- Badge-ul fazei folosește execuția, inclusiv comparațiile din callback.
  Tooltip-ul indică numărul callback-urilor și costul publicării snapshot-ului. Explicația provine din același formatter Java pentru Extent și fallback; JavaScript proiectează textul primit în metadate.
- Metadatele typed păstrează nanosecundele originale; afișarea rotunjește în sus
  la milisecundă, apoi aplică formatarea comună. Zero nu devine durată pozitivă.
- Scenariul însumează fazele directe, iar clasa scenariile directe. Timpul
  publicării și badge-ul tehnic al pasului `Component assertions` nu se adaugă peste execuția inclusivă a fazei. Expandarea nu schimbă sursa sau totalul.
- Aceste sume reprezintă timp executat cumulat, nu wall-clock al suitei;
  execuțiile paralele se pot suprapune. Fallback publică suma numai când toate fazele au timing cunoscut. Nu înlocuiește informația absentă cu zero.
- În Extent, metadatele interne sunt mutate în fază și rândul tehnic este eliminat;
  nu apare un eveniment public suplimentar sau request HTTP fictiv.
- Publicarea este măsurată separat la nivel de fază; nu include flush-ul final
  al sesiunii. Console lifecycle continuă să descrie scope-ul publicării.
- Capturile UI instrumentate au măsurare proprie; timpul lor nu se adaugă
  execuției și nu este folosit ca latență HTTP.
- `ReportPhaseTimingComponentTest` verifică paritatea semantică, Tests/Overview,
  valorile zero, totalurile fără dublare și redeschiderea cu tastatura.

</details>

<a id="synthetic-payment-data-from-the-demo-fixture"></a>
<a id="date-payment-sintetice-din-fixture-ul-demo"></a>
### Date payment sintetice din fixture-ul demo

Pentru fixture-ul demo AutoEx, valorile sintetice `card_number` și `cvc` rămân vizibile în body-ul HTTP și în cURL. Acesta este comportamentul acceptat al probei, fără cerință deschisă de redactare pentru aceste date de test.

Mascarea acțiunilor UI și bugetul configurat al aserțiunilor, implicit 240, se păstrează.

<a id="timing-e2e-at-runtime-owner"></a>
<a id="timing-e2e-la-ownerul-runtime"></a>
### Timing E2E la ownerul runtime

`UiPhase.executionTiming(...)` propagă o valoare deja măsurată; `UiPhase.measureExecution()` deschide măsurarea explicită deținută de runtime. Cele două opțiuni sunt exclusive pentru aceeași fază.

`UiExtentReportSession.adaptScenario(...)` compune aceeași fațadă UI peste un port de scenariu Extent sau fallback. Hostul păstrează ownership-ul sesiunii și al flush-ului; profilul și izolarea scenariilor rămân explicite.

| Interval | Ce măsoară și unde se închide |
|---|---|
| execuție | timp monoton între deschiderea fazei și completare, fără capturile/publicarea instrumentate |
| capturi | `UiPhaseExecution.capture(...)`; inclusiv captura eșuată, distinct de latența HTTP |
| publicarea dovezilor | publisherii UI, flow-ul amânat și proiecția fazei până la snapshot; nu se adaugă peste execuție |
| cleanup și resurse | runtime-ul oprește execuția înaintea cleanup-ului final și eliberării browserului |
| flush HTML | sesiunea îl finalizează separat; nu intră în execuție sau în costul publicării înainte de snapshot |
| sursă legacy fără timing | rămâne `aggregated`; timpul necunoscut nu devine zero măsurat |

AutoEx oprește TEST BODY înaintea lifecycle-ului final; Shop măsoară SETUP și TEST BODY distinct și nu inventează un body pentru setup incomplet. Capturile ambilor consumeri trec prin același boundary reutilizabil Reporting, fără JUnit sau dependență Test Kit în runtime-ul main.

<details>
<summary><strong>Metadate, totaluri și probe</strong></summary>

- `ReportPhaseTiming` păstrează execuția, numărul intervalelor și opțional
  `ReportPhaseEvidenceTiming`; constructorul legacy cu două argumente rămâne compatibil.
- `data-atf-execution-duration-ms`, `data-atf-capture-duration-ms` și
  `data-atf-publication-duration-ms` descriu surse distincte; captura absentă ca măsurare nu este publicată ca zero cunoscut.
- Tests, Category și Overview folosesc execuția typed o singură dată. Expandarea,
  timestamp-urile native Extent și publicarea în faza terminală nu o înlocuiesc.
- `UiPhaseExecutionTest` păstrează cauza primară și probează ceasul controlat;
  `UiPhaseTimingLifecycleComponentTest` verifică succes/FAIL/SKIP, setup incomplet, teardown eșuat și flow unificat peste faze în Extent/fallback.
- Timing-ul componentelor rămâne la adaptorul Kit; durata HTTP necapturată
  rămâne necunoscută. Totalurile cumulative nu reprezintă wall-clock-ul suitei.

</details>

<a id="common-session-of-components"></a>
<a id="sesiunea-comună-a-componentelor"></a>
### Sesiunea comună a componentelor

`AssertionAuditRun` deține sesiunea, iar `open(identity)` întoarce un `AssertionAuditReport` care împrumută sesiunea și deține numai scenariul său. Constructorul public `AssertionAuditReport(session, ...)` păstrează ownership-ul sesiunii pentru publisherii standalone și fixture-urile existente.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Scope["Clasă / suită"] -->|deține| Run["AssertionAuditRun"]
    Run -->|publică| Worker["Thread raport"]
    Invocation["Invocări JUnit"] -->|păstrează| Audit["Audit izolat"]
    Audit -->|alimentează| Scenario["Scenarii"]
    Worker -->|grupează| Scenario
    Worker -->|închide| Artifact["Extent HTML"]
```

<details>
<summary><strong>Legendă — ownership și thread-ul real al sesiunii</strong></summary>

- `extent(...)` capturează configurația și creează sesiunea pe thread-ul de raport;
  operațiile de scenariu și close se execută sincron pe același thread.
- Testele și comparațiile JUnit rămân pe thread-urile lor. Publicarea nu reexecută
  business-ul și nu relaxează guard-ul de thread din `ExtentReportSession`.
- O invocare închide numai scenariul împrumutat; ownerul class/suite închide
  sesiunea și workerul, inclusiv după o eroare de publicare.
- Titlurile identice nu înlocuiesc identitatea scenariilor; fazele și aserțiunile
  unei invocări nu pot fi împrumutate de altă invocare.
- Lucrul deja trimis se finalizează o singură dată; un caller întrerupt își
  păstrează indicatorul de interrupt. Configurația căii și politica notificării sunt capturate înaintea publicării și notificarea urmează artifactul final existent.

</details>

`AssertionAuditRunComponentTest` verifică ownership-ul, cauzele și concurența; probele consumerilor verifică scope-ul Jupiter și politica notificării finale. Bugetul configurat al sesiunii și pasul `Component assertions` colapsat se păstrează.

<a id="lizability-of-evidence-in-narrow-panels"></a>
<a id="lizibilitatea-dovezilor-în-panouri-înguste"></a>
### Lizibilitatea dovezilor în panouri înguste

Lățimea ferestrei și lățimea disponibilă tabelului sunt măsurători diferite. Indentarea Extent poate lăsa un panou îngust chiar într-o fereastră desktop. `table-viewport.css` păstrează tabelul, antetul vizibil și celulele pe coloane; nu transformă rândurile în carduri la un breakpoint.

Alocatorul comun măsoară antetele și conținutul din tabelul randat. Textul este măsurat cu fontul, transformarea și padding-ul celulei. Tabelul ocupă întreaga lățime disponibilă; coloanele tehnice rămân compacte, iar spațiul se distribuie întâi cererii de conținut nesatisfăcute, apoi proporțional coloanelor flexibile.

Politica acoperă setup, assertions, Actions/Audit, dovezile API și tabelele Overview/Category/System. Acestea din urmă își reutilizează containerul, iar totalurile numerice rămân compacte; colgroup-urile existente urmează alocarea comună. Tabelele de failure adăugate ulterior de runtime primesc aceeași politică, inclusiv viewport-ul comun când markup-ul lor inițial nu are un container.

Tabelul scenariilor din Categories primește același viewport; `Status` și `Timestamp` sunt coloane tehnice compacte. Adaptarea tabelelor structurale `Status/Details` nu se aplică tabelelor de date, inclusiv în panouri înguste. Pe ecran îngust, indexul și detaliile Fails încep după bara de navigare vizibilă; absența overflow-ului documentului nu dovedește singură această accesibilitate.

În fallback, grila permite panoului de conținut să se restrângă fără a lărgi documentul. Cardurile Fails împart mesajele lungi pe rânduri și folosesc lățimea containerului pentru a așeza valoarea observată sub identificarea erorii.

| Situație | Prezentare |
|---|---|
| Date scurte în toate coloanele | tabel pe întreaga lățime, fără margine artificială la dreapta; surplusul revine coloanelor de conținut |
| Unele valori sunt lungi | coloanele respective primesc spațiul rămas; statusul și timpul păstrează lățimea măsurată |
| Un verdict are badge inline | Coloana de rezultat rezervă cel puțin lățimea badge-ului randat și padding-ul celulei. |
| Panoul nu permite nici antetele și baza lizibilă | scroll orizontal local, cu antet și toate coloanele accesibile |
| Redimensionare, text nou sau redeschidere | invalidare incrementală și recalculare, fără reevaluarea aserțiunilor |

<a id="result-indicator-width"></a>

Tabelul păstrează simbolul Extent sau badge-ul textual fallback în celula comparației. Când coloanele au nevoie de mai mult spațiu, folosește [derularea locală a tabelului](../docs/reporting/ATF_Reporting_Display_Contract.md#restabilirea-prezentării-tabelare-a-dovezilor).

Antetul sticky, fontul comun și plafonul vertical se păstrează; un tabel scurt ocupă numai înălțimea conținutului său. Nu există lățimi minime de tabel impuse după numărul coloanelor.

Maximele textului în pixeli nu sunt plafonate: două mesaje lungi rămân diferențiabile, inclusiv la același număr de caractere. Gutter-ul nu rezervă spațiu gol la dreapta; numai scrollbar-ul cerut de conținut reduce lățimea utilă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Width["Lățime panou"] -->|decide| Layout{"Spațiu util"}
    Layout -->|suficient| Columns["Coloane pe lățimea completă"]
    Layout -->|insuficient| Rows["Scroll orizontal local"]
    Rows -->|păstrează| Columns
    Columns -->|păstrează| Evidence["Antet + valori + verdicte"]
    Evidence -->|derulează local| Audit["Scroll local"]
```

<details>
<summary><strong>Legendă — coloane păstrate, scroll local auditabil</strong></summary>

- Antetele publicate și ordinea coloanelor rămân aceleași în Extent/fallback;
  fiecare celulă se aliniază cu propriul antet, fără repetarea lui în body.
- Panourile înguste reduc indentarea rendererului; în fallback, lista și
  conținutul se așază vertical când containerul nu permite două coloane.
- Preview-ul aserțiunilor este redactat înaintea plafonului configurat, implicit 240 de caractere;
  rearanjarea CSS nu modifică textul sau verdictul.
- `NarrowEvidenceReadabilityComponentTest` verifică viewport-uri 1803/1280/591/392 px
  și panouri 591/392/719/720/721 px într-un viewport desktop. Verifică lățimea utilă, fontul, antetul, ultima coloană, rândul final și redeschiderea cu tastatura, alături de proiecția negativă și backlink-ul Fails → Tests.
- `TableViewportBrowserComponentTest` respinge antetul ascuns, celulele verticale
  și scroll-ul orizontal blocat, pe lângă probele existente pentru plafon și clipping.
- `EvidenceColumnSizingComponentTest` compară geometria cu lățimea fizică
  disponibilă, inclusiv setup, dashboard, colgroup, texte concurente și gutter gol; un marker de layout prezent nu certifică singur randarea.
- `PublishedEvidenceTableComponentTest` verifică publicații UI/API/UI+API în
  ambele renderere, cu inventar și valori independente, 12/40 de rânduri și proiecțiile Tests/Overview/Categories/Fails. Controalele negative acoperă și suprapunerea navigării peste Fails și ruperea antetelor tehnice pe litere; procentele unei coloane nu sunt oracol estetic.

</details>

</details>

<a id="identical-previews-with-fail"></a>
<a id="previzualizări-identice-cu-fail"></a>
### Previzualizări identice cu verdict FAIL

Pentru o aserțiune Test Kit, [RecordedAssertions](../atf-test-kit/src/main/java/atf/testkit/assertions/RecordedAssertions.java) evaluează operanzii originali înainte ca [AssertionValueDisplay](../atf-test-kit/src/main/java/atf/testkit/assertions/AssertionValueDisplay.java) să pregătească textul sigur. O diferență dincolo de previzualizare poate lăsa previzualizările Expected și Actual identice, iar Extent și fallback păstrează FAIL.

[ReportingSettings](src/main/java/atf/reporting/configuration/ReportingSettings.java) furnizează bugetul de previzualizare al aserțiunilor pentru sesiune. [Contractul valorilor aserțiunilor](../docs/reporting/ATF_Reporting_Contract.md#assertion-value-budget) definește ce valori pot fi extinse și cum se aplică redactarea. [Reporting Tests](../atf-reporting-tests/README.md#identical-preview-fail-proof) deține selecția focalizată pe sursă și limitele dovezii.

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

| Decizie | Sursă și limită |
|---|---|
| Snapshot semantic și verdict coerent standalone | [sursa ownerului](src/main/java/atf/reporting/extent/session/ExtentReportSession.java); probă: [ReportingStandaloneVerdictComponentTest](src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Proba locală nu demonstrează randarea în browser; aceasta aparține Reporting Tests. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-reporting -am "-Dtest=ReportingStandaloneVerdictComponentTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comanda selectează proba numită și construiește dependențele; nu declară trecerea întregului modul. Proba locală nu demonstrează randarea în browser; aceasta aparține Reporting Tests.

</details>

<a id="inspection-timing-and-distribution-boundaries"></a>
<a id="limitele-inspecției-timing-ului-și-distribuției"></a>
## Limitele inspecției, timing-ului și distribuției

| Suprafață | Limită și owner |
|---|---|
| generic inspector | callerul declară profilul artefactului și rendererul prin [intenția inspecției](#inspecția-artifactului-cu-intenție-explicită); un default HTTP legacy nu certifică orice structură de raport |
| captured/publication timing | [durate înregistrate](#originea-duratelor-sub-o-fază-capturată) separă execuția, transportul și publicarea; un verdict corect nu certifică atribuirea duratei |
| API și distribuție | [contractul de publicare](#publicarea-reporting) rămân distincte de compilarea ori consumarea candidatului JAR |

Contractele livrate sunt descrise în secțiunile ownerilor. Lacunele rămân în feedback, cu [regresii permanente](../atf-reporting-tests/README.md#regresia-permanentă-a-fiecărui-defect-reporting) înaintea corecției și a unui nou JAR.
<a id="public-comments-without-transport"></a>
<a id="observații-publice-fără-transport"></a>
## Observații publice fără transport

Observațiile tipizate publică fapte fără transport printr-o proiecție comună Extent/fallback.

`AssertionAuditReport.phase(..., observations)` publică faptele furnizate de caller în aceeași fază cu `Component assertions`, ca noduri INFO independente. Lista este opțională; o observație nu devine assertion, request sau verdict. Un renderer fără capabilitate de observations refuză publicarea, iar statusul fazei rămâne cel rezolvat de owner.

| Limită | Contract |
|---|---|
| Port și model | `Phase.supportsObservations()`, `Phase.observation(ReportObservation)`; model imuabil cu titlu, câmpuri, corpuri TEXT/JSON și referințe |
| Verdict | INFO fără request/validation inventat; nu slăbește FAIL/SKIP; adaptorul fără capabilitate refuză publicarea |
| Context | `Phase.detail` rămâne intern; snapshot-ul semantic păstrează etichetele, fără valori/corpuri ori căi de artifact |
| Proiecție | redacție înainte de escaping/preview, disclosure colapsat și corp accesibil cu tastatura până la final |
| Bugete | câmpuri/assertions implicit 240; body implicit 100 standalone, configurat independent de fiecare consumer; evaluarea primește input integral |
| URI | file/http/https sunt referințe fără fetch; credential/query/fragment și scheme active refuzate; locația redactată nu persistă în href |
| Compatibilitate | `ObservationStep`/`ObservationSnapshot` extind arborii sealed; simbolurile binare susținute și switch-urile exhaustive la sursă cer verificări separate la evoluția arborilor |
| Randare | glyph-ul depinde de summary/open propriu; End/Home/PageUp/PageDown folosesc scroll-ul comun `atf-observation-body`; bulk expand păstrează starea locală a dovezilor |
| Responsabil | raw complet la caller; regresii native, compoziție/browser și gate JAR fizic la J0 |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":28,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Caller["Caller"] -->|date typed| Observation["Observație INFO"]
    Observation -->|proiecție comună| Extent["Extent"]
    Observation -->|proiecție comună| Html["Fallback"]
    Observation -->|referință, fără fetch| Raw["Artifact extern"]
```

<details>
<summary><strong>Legendă — informație și verdict</strong></summary>

- Câmpul observat nu este assertion și nu inventează transport.
- Rendererele împart escaping, redacție, preview și disclosure.
- Callerul păstrează evaluarea, raw-ul și politica de retenție.

</details>

<a id="local-state-of-expansion"></a>
<a id="starea-locală-a-expandărilor"></a>
## Starea locală a expandărilor

| Acțiune | Contract |
|---|---|
| click / Enter / Space pe scenariu Extent | schimbă numai scenariul acționat; fazele sale se resetează conform contractului local |
| scenariu vecin deschis | fazele, request-urile, validările și dovezile lui păstrează starea și vizibilitatea |
| Expand all / Collapse all | acțiune explicită asupra arborelui ownerului activ; disclosure-urile dovezilor rămân controale locale |
| fallback | fiecare disclosure nativ rămâne independent, inclusiv mouse și keyboard |
| assertion | valoare și verdict originale, preview implicit 240; DOM ascuns nu certifică dovada vizibilă |

<a id="binary-tags-and-compatibility"></a>
<a id="taguri-și-compatibilitate-binară"></a>
## Taguri și compatibilitate binară

Normalizarea are owner semantic în ReportTags: elimină null/blank, aplică trim și Locale.ROOT, păstrează ordinea primei apariții și returnează o listă imuabilă.

| Suprafață | Regula de mentenanță |
|---|---|
| atf.reporting.semantic.tags.ReportTags | implementarea unică; rendererele și snapshot-urile folosesc acest owner |
| atf.reporting.model.ReportTagNormalizer | fațadă deprecated fără angajament de eliminare; păstrează exact semnătura publică veche |
| model | opt contracte active plus unica punte binară, nouă fișiere fizice inventariate explicit |
| guvernanță | pragul general opt rămâne; o a zecea clasă ori substituirea unui contract este refuzată, chiar cu același număr fizic |
| ABI | client compilat separat împotriva semnăturii vechi, apoi executat cu implementarea reală; stub-ul nu intră în classloader |

Normalizarea nu deține reguli business sau starea rendererului. Puntea nu este un allow-list pentru creșterea pachetului și nu adaugă un modul.

<a id="background-system-and-fallback-index"></a>
<a id="context-system-și-index-fallback"></a>
## Context System și index fallback

Ambele renderere publică Environment, Runtime, OS, Client, Reporting și Assertion preview. Facts de host sunt capturate la deschiderea sesiunii; lipsa valorii nu inventează un client, endpoint sau transport. Clientul implicit este Configured per execution.

| Suprafață | Contract |
|---|---|
| HtmlReportSession.updateEnvironment | merge typed prin allowlist și redacție; update null/după close este refuzat înaintea mutației |
| suprascrie | Environment, Client și câmpurile opționale explicite sunt păstrate; snapshot-ul callerului rămâne imuabil |
| fapte calculate | fallback publică propria identitate; preview-ul efectiv este al ReportingSettings, implicit 240 |
| index fallback | titlu și clasă integrale în culori neutre; Pass/Fail/Skip în badge separat, cu același href și ID original |
| acces | wrapping fără ascundere/trunchiere, focus vizibil și Enter către scenariul original |

Probele permanente verifică datele din tabelul System vizibil, contrastul textului de minimum 4,5:1 și lipsa overflow-ului la 1280 și 392 px. Mutanții elimină numai un fact sau reintroduc badge-ul pe linkul întreg; sunt refuzați.

<a id="inspection-of-the-explicit-intent-artifact"></a>
<a id="inspecția-artifactului-cu-intenție-explicită"></a>
## Inspecția artifactului cu intenție explicită

Declarați un [ReportArtifactProfile](src/main/java/atf/reporting/artifact/ReportArtifactProfile.java) cu renderer, scenarii, faze și dovezi obligatorii. `ReportArtifactInspector.inspect(path, profile)` și overload-ul `inspectFresh` păstrează profilul în `ProfileInspection`. Varianta fără profil păstrează contractul strict Extent/HTTP; un raport legitim fără HTTP folosește overload-ul explicit.

| Responsabilitate | Contract |
|---|---|
| intenția callerului | identitatea clasei/scenariului, faze, statusuri, observation fields/bodies, assertion rows ori exchange și canale HTTP obligatorii |
| inspectorul | DOM original, inventar exact și verdict; aceeași politică de resurse operative pentru Extent/fallback și profilul declarat |
| rezultatul public | inventar complet, diagnostice unice și consistente; un rezultat gol, parțial sau contradictoriu este neconform |
| comparația business | expected/actual și evaluarea integrală aparțin callerului; profilul nu recalculează valori business din preview |
| browserul | vizibilitatea, tastatura, geometria și deep-link-ul rămân probe distincte de inspecția statică |

- Fără HTTP fictiv; eliminarea unui request obligatoriu este neconformă.
- Verdicturile și API-ul legacy se păstrează; reconstruirea folosește `ProfileInspection`.
- Resursele și dovezile operative externe sunt refuzate, cu owner/atribut/referință în diagnostic; căile text și linkurile de documentare rămân valide. PNG-urile deduplicate cer o țintă inline unică.

Pentru un PNG observat, declară `UiObservation` cu titlul checkpointului, titlul validării, verdictul și comparațiile originale. `ObservedScreenshot` declară ordinalul acțiunii, operația, ținta, legenda și SHA-256 al octeților PNG. [Contractul de ownership al PNG-ului](../docs/reporting/ATF_Inline_Audit_Contract.md#observed-png-ownership)

<a id="titles-and-profile-labels"></a>
<a id="titluri-și-etichete-ale-profilului"></a>
### Titluri și etichete ale profilului

| Intrare | Contract Extent și fallback |
|---|---|
| Titluri și etichete | Text literal în HTML. Spark codifică separat cheile din scriptul Timeline. |
| Etichete multiline | Profilul acceptă textul original. `ReportArtifactProfile.visibleLabel` proiectează LF, CRLF, tab, NBSP și spațiile repetate la textul comparat în DOM. |
| Valori și corpuri | Aserțiunile își păstrează verdictul evaluat integral și preview-ul implicit 240. Corpurile urmează bugetul lor și păstrează whitespace-ul capturat. |

[Proba permanentă](../atf-reporting-tests/README.md#probe-inspector-timing-și-indicator-assertions) verifică ambele renderere și refuză titlul convertit în marcaj, chiar dacă textul vizibil coincide.

<a id="origin-of-durations-under-a-captured-phase"></a>
<a id="originea-duratelor-sub-o-fază-capturată"></a>
### Originea duratelor sub o fază capturată

| Nivel | Valoare și etichetă |
|---|---|
| faza cu timing explicit | execuția furnizată, etichetată Execution; copiii nu sunt însumați peste ea |
| request cu execuții typed | totalul de transport furnizat, etichetat Transport, inclusiv zero real |
| scope Extent creat la publicare | ceasul publicării, etichetat Publication; nu reprezintă transport sau execuție business |
| assertion-step fallback sub faza capturată | etichetă Publication fără valoare numerică inventată |
| timing absent | comportamentul legacy se păstrează; necunoscut nu devine zero |

Validarea fallback fără ceas propriu nu primește o durată numerică fabricată.

Assertions folosesc disclosure-ul comun cu indicator vizibil plus/minus, stare ARIA și acces mouse/Enter/Space. Tabelul rămâne colapsat implicit, cu aceleași patru coloane și preview implicit 240. Regresiile permanente sunt în [Reporting Tests](../atf-reporting-tests/README.md#probe-inspector-timing-și-indicator-assertions).

<a id="publication-of-png-at-large-volume"></a>
<a id="publicarea-png-la-volum-mare"></a>
## Publicarea PNG la volum mare

Payload-urile PNG mari rămân în spool-ul privat al sesiunii, până la publicarea atomică.

| Etapă | Contract |
|---|---|
| captură internă | PNG complet pe disc; aceeași identitate pentru payload-uri identice |
| transformare | assets/navigation operează pe structura HTML compactă, fără copiile UTF-16 ale PNG-urilor |
| restaurare | buffere fixe scriu Base64 integral în fișierul atomic; HTML-ul final este autonom |
| cleanup | spool închis și eliminat la succes/eșec; destinația se înlocuiește numai după restaurare completă |
| limită | modelul Extent/Spark și textul încă folosesc heap proporțional cu dovezile; nu există un plafon universal |

Contractul duratelor capturate separă durata publicării, alocările și memoria observată de intervalul de execuție capturat.

<a id="action--observe---preview-and-complete-values"></a>
<a id="actionobserve--preview-și-valori-complete"></a>
## ACTION/OBSERVE — preview și valori complete

INCLUDED_COLLAPSED păstrează expected/observed integral, redactat și cu escaping HTML, în aceeași celulă.

| Suprafață | Politică |
|---|---|
| preview | implicit 240; summary compact într-un rând vizual, cu textul disponibil în DOM |
| valoare completă | disclosure inițial închis, newline/Unicode/ordine/ultimul scalar conservate |
| securitate și verdict | redacție înaintea ambelor proiecții; verdictul capturat nu se reevaluează |
| tastatură | Enter/Space pentru fiecare disclosure; End/Home și scroll în viewport-ul focusabil existent |
| SUMMARY_ONLY | păstrează omisiunea explicită a detaliilor ACTION |
| limita de afișare a corpului | controlează corpurile, independent de aceste celule |
| observații pe fază | UiPhase.observation(ReportObservation) deleagă portului neutru; supportsObservations() expune capabilitatea |
| lifecycle | refuz după completare și publicare exclusă din timing-ul măsurat; zero request-uri sau assertions inventate |

Pentru afișarea valorilor integrale, apelantul păstrează operanzii mascați înainte de preview. [Contractul de afișare a aserțiunilor](../docs/reporting/ATF_Reporting_Contract.md#assertion-value-budget)

<a id="fitness-of-the-ui-line-and-drafting-policy"></a>
<a id="fidelitatea-rândului-ui-și-politica-de-redactare"></a>
<a id="fitness-of-the-ui-line-and-redaction-policy"></a>
## Fidelitatea rândului UI și politica de redactare

| Limită | Contract |
|---|---|
| AtfUiActionRecord | operation/target sunt metadate normalizate; expected/observed păstrează whitespace-ul capturat, inclusiv LF/CRLF/CR; null rămâne șir gol |
| proiecție comună | UiEvidenceRowMarkup deține identitatea și celulele ACTION/OBSERVE; rendererul adaugă numai coloana TIME și structura specifică sursei |
| fallback | transmite recordurile originale și aceeași instanță SensitiveDataRedactor, fără reconstrucție sau a doua politică implicită |
| metadate publicate | operation, target și titlul PNG inline sunt redactate înainte de escaping HTML |
| valori complete | preview 240 plus disclosure; CR este encodat ca referință numerică, iar LF inițial este protejat de regula parserului HTML pentru pre |
| invariabile | ordinal, status, bytes PNG, screenshot policy și SUMMARY_ONLY se păstrează; comparațiile nu se reevaluează |

Un replacement custom este verificat exact, inclusiv când nu este idempotent. Apelantul rămâne responsabil pentru textul capturat înaintea modelului Reporting; biblioteca nu reconstruiește informația deja eliminată de un adapter.

<a id="full-evidence-in-the-same-html"></a>
<a id="dovezi-complete-în-același-html"></a>
### Dovezi complete în același HTML

[Contractul inline](../docs/reporting/ATF_Inline_Audit_Contract.md) separă datele capturate, comparațiile evaluate și randarea.

| Compoziție | Regula publicării |
|---|---|
| fără fișiere externe | artifacts gol; contextul necesar deciziei se publică prin fields/bodies |
| componentă | assertions standard și stare completă; PNG opțional |
| UI | aceeași structură, plus PNG original la checkpoint |
| text PRE | LF inițial, CR/LF și whitespace final conservate după redacție/limitare |

Preview-ul 240 și bugetul corpului rămân distincte. Callerul nu înlocuiește comparațiile cu statusuri citite din XML și nu cere rendererului să deducă verdictul.

<a id="screenshot-viewer-and-independent-readers"></a>
<a id="viewer-de-capturi-și-cititori-independenți"></a>
## Viewer de capturi și cititori independenți

Dovada PNG se deschide într-un viewer comun Extent/fallback, folosind viewport-ul disponibil. Potrivirea păstrează imaginea integrală și proporțiile; dimensiunea originală este un mod explicit. Închiderea sau Escape restaurează checkpoint-ul, focusul, disclosure-ul și poziția de citire.

- Capturile deduplicate rezolvă octeții originali fără click sau selectarea ownerului canonic; caption-ul local rămâne legat de checkpoint-ul apăsat.
- Mouse, Enter și Space deschid același viewer; resize-ul recalculează potrivirea, iar controalele rămân accesibile din tastatură fără fullscreen browser/OS.
- Producătorul furnizează scopul testului, setup-ul/intrările efective, expected-uri independente și limite clare ale dovezilor; hash-urile și dump-urile brute nu stabilesc corectitudinea business.

[inline contract](../docs/reporting/ATF_Inline_Audit_Contract.md) separă conținutul principal de audit de proveniența tehnică opțională. [reference contracts](../atf-reporting-tests/src/test/java/atf/reporting/observation/ScreenshotReferenceComponentTest.java) și [trasee în browser](../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/screenshot/ScreenshotViewerBrowserComponentTest.java) neutre permanente acoperă viewport-ul și revenirea; captura/oracolele Android rămân la consumer.

<a id="large-report-navigation"></a>
<a id="navigarea-rapoartelor-mari"></a>
## Navigarea rapoartelor mari

[The incremental navigation contract](../docs/reporting/ATF_Large_Report_Navigation.md) păstrează toate aserțiunile și PNG-urile originale cu preview 240. Procesarea tabelelor ascunse este amânată, actualizările DOM sunt agregate, iar căutarea markerilor de execuție este cache-uită numai pentru o trecere de agregare.

[navigation contract](../docs/reporting/ATF_Large_Report_Navigation.md) distinge acceptanța browser de o execuție business/device nouă; regresiile neutre permanente rămân în Reporting Tests.

Tests, Category, Fails și Overview folosesc un singur contract de navigare: vederea selectată, singurul link curent accesibil și fragmentul URL identifică același panou. `NavigationSelectionBrowserComponentTest` verifică cele patru tranziții în Chromium.

<a id="cold-startup-and-readiness"></a>
<a id="pornire-la-rece-și-readiness"></a>
## Pornire la rece și readiness

Bootstrap-ul navigării respectă o singură dată vederea cerută între DOMContentLoaded și load. Durata încărcării se actualizează independent; normalizarea reușită publică readiness, iar eroarea păstrează ciclul nepregătit. Observerii conținutului dinamic și schimbările explicite ale vederii rămân active.

[The cold-start contract](../docs/reporting/ATF_Large_Report_Navigation.md) păstrează limitele browserului nou de 10 s pentru readiness/acțiune și 45 s pentru navigare, payload-urile PNG canonice, comparațiile și preview-ul 240. Acceptanța bulk selectează cel mult doi owneri sursă.

<a id="native-timeline-labels"></a>
<a id="etichete-native-pentru-timeline"></a>
## Etichete native pentru timeline

Adaptorul de prezentare Spark encodează cheile cronologiei ca string-uri JSON, păstrând etichetele și duratele capturate integral. Expresia vendor fixată este verificată înaintea publicării; un template schimbat este refuzat explicit.

[native timeline contract](../docs/reporting/ATF_Large_Report_Navigation.md#native-timeline-labels) acoperă JSON citat și multiline, backslash-uri și Unicode, păstrând ceasul de 24 ore.

<a id="neutral-ui-attribution-and-failure-ownership"></a>
<a id="atribuire-ui-neutră-și-ownership-ul-eșecurilor"></a>
## Atribuire UI neutră și ownership-ul eșecurilor

`AtfUiActionRecord` capturează operația, ținta, rezultatul observat și durata. Canalul ACTION/OBSERVE identifică tipul dovezii.

- Publicarea implicită folosește **UI action sequence** și **UI action**, fără a deduce driverul.
- Numele capturate ale uneltelor rămân intacte; callerii Android, web și mock folosesc același contract neutru.

| Evidence | Audit boundary |
|---|---|
| ACTION | operația expediată efectiv, rezultatul capturat și secvența originală; succesul expedierii nu certifică starea UI rezultată |
| OBSERVE | observație read-only capturată; un checkpoint exclusiv de observație nu fabrică un tabel ACTION |
| comparison | expected/actual/result evaluate independent; înregistrările UI nu cresc artificial populația aserțiunilor |
| Fails | ACTION, OBSERVE, comparație sau diagnostic de execuție eșuat capturat; navigarea vizează ownerul și rândul originale |
| screenshot | PNG original complet și ownership-ul checkpoint-ului; deduplicarea păstrează fiecare link sursă |

Fallback proiectează eșecurile UI ale request-ului și validării în ordinea randată ACTION/OBSERVE/comparație. Fails nativ păstrează ordinalele UI și ale aserțiunilor; linkurile arată rândul ACTION/OBSERVE original fără o a doua expandare sau comparație sintetică.

- O excepție terminală contribuie cu o intrare în index prin rândul său original de eșec. Tests păstrează și contextul diagnosticului.
- Dacă rândul terminal lipsește sau este ascuns de modul sumar al acțiunilor, excepția furnizează propria cauză navigabilă.
- Comparațiile independente își păstrează intrările chiar dacă eticheta coincide cu un diagnostic.

- Preview-ul rămâne de 240 caractere; publicarea nu evaluează business-ul și nu deduce driverul.
- Etichetele și cauzele eșecurilor folosesc aceeași limită de redactare ca dovada originală.
- Constantele publice legacy și cheile verificărilor rămân compatibile; titlurile publicate folosesc formulări neutre.

Contractele permanente sursă și pe JAR fizic aparțin Reporting Tests. Expedierea Android, extragerea ierarhiei și oracolele aplicației rămân în J4.

<a id="configuration-layout"></a>
## Amplasarea configurației și baza output-ului

Descoperirea automată caută `atf.yaml`, `atf.yml`, apoi `config/atf.yaml`, `config/atf.yml` la fiecare nivel. Configurarea explicită prin proprietate/mediu își păstrează prioritatea.

`reporting.extent.outputDirectoryBase` are implicit `configuration`, păstrând căile relative la YAML. Setează `project` numai pentru YAML aflat direct în `config`: output-ul este limitat atunci de părintele acelui director, identic pentru sursa explicită sau descoperită. Ieșirea din baza selectată este refuzată.

```yaml
reporting:
  extent:
    outputDirectoryBase: project
    outputDirectory: artifacts/reports
```
