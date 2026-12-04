<a id="ui-test-kit-for-extent"></a>
<a id="kit-de-testare-ui-pentru-extent"></a>
# Kit de testare UI pentru Extent

Acest pachet din `atf-reporting-tests` testează rendererul Extent produs de ATF. Nu testează aplicația UI și nu introduce teste de API de business. API-ul este folosit aici doar ca setup declarativ, atunci când trebuie generat un raport pe care îl inspectăm read-only în browser.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

| Intrare | Flow | Evidence |
|---|---|---|
| API report + mock contract | setup read-only → navigare UI → validatoare | actions, audit, assertions, screenshot |
| UI YAML | selectors, viewport, zoom și output policy | configurabil, fără flag redundant |
| HTML generat | Chromium/Playwright MCP | DOM/CSS/console și artifact fresh |

<details>
<summary><strong>Harta de lectură</strong></summary>

- [Setup API versus validare UI](#pregătirea-prin-api-față-de-validarea-ui) și
  [Overview versus pași](#prezentarea-generală-față-de-pașii-de-validare) — separarea semantică a evidence-ului;
- [contracte E2E](#contracte-e2e-specializate) și
  [configurație](#configurație-gestionată-de-atf-reporting) — cum se compune raportul verificat;
- [rulare din IntelliJ](#rulare-directă-din-intellij) — execuție manuală;
- [contractul de randare](#contractul-e2e-al-randării),
  [guard-uri](#guard-uri-pentru-contribuții) și [viewport-urile tabelelor](#tabele-de-evidență-cu-resize-content-aware) — dovada vizuală și protecțiile de regresie.

</details>

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Root[Extent test kit]
    Root -->|conține| Component[component]
    Root -->|conține| E2E[e2e]
    E2E -->|folosește| Support[support]
    Component -. read-only contracts .-> Support
```

<details>
<summary><strong>Legendă — separarea testelor Extent</strong></summary>

- `component` verifică inputul, modelul, markup-ul și politicile; componentele browser folosesc fixture-uri locale determinate;
- `e2e` verifică journey-ul de audit al artifactului și integrarea setup/browser;
- `support` reutilizează setup, locatori și validatori, dar nu este test root;
- browserul și locatorii sunt adaptați în `support`; layer-ul se alege după boundary-ul verificat.
</details>

Regula este intenționat strictă:

| Zonă | Responsabilitate | Poate conține Playwright? | Se rulează implicit? |
|---|---|---:|---:|
| `component` | contracte, modele, politici, validatori și fixture-uri browser locale | da, prin `support`, numai pentru fixture locală | da |
| `e2e` | scenarii browser și validarea randării reale | da, prin `support` | numai explicit |
| `support` | cod reutilizabil pentru testele de mai sus | da, când este adaptor browser | nu ca test root |

Un journey complet de audit aparține lui `e2e`; o componentă browser izolată verifică numai fixture-ul local și boundary-ul declarat. Un flow, locator, fixture, inspector sau dynamic engine aparține lui `support`. `component` nu are voie să devină un depozit pentru helper-e.

Nivelul, canalul și output-ul se declară prin [adnotările TestKit](../../../../../../../../docs/execution/ATF_Test_Infrastructure_Annotations.md).

<a id="api-preparation-against-ui-validation"></a>
<a id="pregătirea-prin-api-față-de-validarea-ui"></a>
## Pregătirea prin API față de validarea UI

Un raport API generat din `atf-mock.yaml` este o precondiție read-only pentru testele UI, nu o validare de ecran. Înainte de browser se verifică în component sau integration: request/response JSON, provenance-ul mock, structura HTML, CSS/JavaScript, vocabulary, proiecțiile și contractele dintre secțiuni. În E2E rămân numai comportamentele care cer randare reală:

```text
mock + API setup
      ↓
API report read-only
      ↓
component/integration: contract, JSON, markup, CSS/JS
      ↓
E2E: tab, click, collapse, computed-style, wrapping, screenshot, consolă
```

`SelectedApiTestsReportUiTest` este composition root-ul configurabil:

- selectează metodele prin `@ApiTestRef` și construiește fixture-ul;
- deleagă secțiunile către engine/publisher;
- nu clonează testul per tab și nu introduce `Page` în `atf.reporting.api.tests.api`;
- aserțiunile fără efect de browser rămân la component/integration pentru
  rulare rapidă și deterministă.

Acesta este singurul README al test-kit-ului Extent. Pachetele `e2e/uireport` și `e2e/failure` nu au README-uri locale: contractele lor sunt documentate mai jos, împreună cu regulile comune, pentru ca arhitectura să fie citită într-un singur loc și să nu apară documentație divergentă.

<a id="general-presentation-of-validation-steps"></a>
<a id="prezentarea-generală-față-de-pașii-de-validare"></a>
## Prezentarea generală față de pașii de validare

Titlul fiecărei secțiuni este produs de `ExtentSectionGherkin` și este folosit identic de dynamic test și de Extent. Titlul este un overview normal și concis:

```text
Request evidence includes request JSON, response JSON and execution evidence
```

`Overview` și pașii nested au responsabilități distincte:

- `Overview` numește suprafața verificată și rezultatul observabil;
- pașii nested publică dovada detaliată;
- faza fără pași/evidence copil este terminală și nu primește affordance de
  expandare; aserțiunile JUnit ale unui test de configurație nu devin pași inventați;
- validatorii păstrează assertions distincte pentru fiecare criteriu relevant;
- `Tests` publică projection și owners/scenarios;
- `Categories` publică counts și filters;
- `Fails` publică causes și deep links;
- `Evidence` publică request/response JSON și execution evidence;
- `THEN` poate apărea în pasul nested care publică validarea;
- GIVEN/WHEN/THEN nu se repetă drept titlu al testului.

<a id="current-structure"></a>
<a id="structura-curentă"></a>
## Structura curentă

<details>
<summary><strong>Harta pachetelor și regulile de coeziune</strong></summary>

```text
component/
├── architecture/       guard-uri pentru limitele de pachet și selector
├── audit/               teste pentru așteptări și rezultate de audit
├── inspection/         politici pure și teste de proiecție
├── locators/            testul limitei de locator
├── plan/                manifest/spec de scenariu
└── section/
    ├── architecture/
    └── contract/

e2e/
├── ExtentReportingE2eSuite.java
├── configurable/       scenarii configurabile de cardinalitate
├── failure/             raport de failure și evidența Playwright
├── navigation/          traversare și agregare între tab-uri
├── sanity/              verificări mici de disclosure și layout
├── section/             secțiuni generate din setup/API
└── uireport/            contractul static al unui raport existent

support/
├── api/                 setup, profiluri, flow-uri și declarații API
├── audit/               context, validatori și adaptoare browser
├── config/              resursele autonome ale modulului
├── failure/             fixture/factory/engine pentru failure
├── inspection/          inspectori DOM și responsive
├── lifecycle/           lifecycle browser și captură de evidence
├── locators/            singura zonă care compune selectori Playwright
├── navigation/          flow-uri semantice de navigare
├── section/             extractoare, module, publisher și runtime
└── uireport/            fixture, contract input și inspectori de tab-uri
```

În `support/section`, runtime-ul de compoziție este separat explicit în `runtime/SectionAuditDynamicEngine` și `runtime/SectionAuditFixture`; astfel package-ul `support.section` nu devine un container mixt. În mod similar, `support/uireport/browser` poate folosi doar facade-ul din `support/locators`, nu selectorii Playwright direct.

`ReportUiLocators` este fațada publică stabilă pentru consumatorii existenți, nu owner-ul tuturor selectorilor. Implementarea este împărțită pe boundary-uri coezive: `ReportLocatorSupport` pentru compoziție comună, `ReportPageLocators` pentru pagină și tab-uri, `ReportTreeLocators` pentru disclosure/card tree și `ReportUiValidationLocators` pentru suprafețele DOM/CSS de UI validation. `ReportEvidenceLocators`, `ReportCategoryLocators` și `ReportFailureLocators` rămân verticale dedicate. Astfel testele și flow-urile depind de fațadă/flow, iar schimbarea unei familii de selectori nu mai obligă modificarea unei clase monolitice.

Locatorii noi preferă CSS semantic în forma `element[attribute=value]`, de exemplu `button[data-atf-action='expand']`, `div[data-atf-node-role='scenario']` sau `table[class~='helm-validation-table']`. Pentru clase se folosește operatorul `~=` deoarece `class` este o listă de token-uri; pentru identități se folosește `[id='...']`. Shorthand-ul `.class` rămâne permis în asset-ul CSS, dar nu în locatorii Playwright ai testelor de reporting.

`nth(...)`, `:scope`, filtrele de text și XPath rămân detalii interne ale ownerului din `support/locators`, doar când markup-ul generat nu expune un atribut contractual mai bun. Valorile dinamice sunt validate de helper-ul comun înainte de compunere, printr-un singur `Pattern` compilat la nivelul `ReportLocatorSupport`; nu se recompilă regex-ul la fiecare locator dinamic. Nici testul, nici flow-ul, nici auditorul nu repetă selectorul sau politica de validare.

Subpachetele sunt deliberate: limita principală este `component/e2e/support`, iar subpachetele separă verticalele fără să reintroducă un pachet rădăcină cu responsabilități amestecate. Niciun pachet principal nu trebuie să treacă de limita de opt clase; dacă o face, se extrage o responsabilitate coerentă, nu se mută arbitrar fișiere.

</details>

<a id="specialised-e2e-contracts"></a>
<a id="contracte-e2e-specializate"></a>
## Contracte E2E specializate

<a id="static-ui-report"></a>
<a id="raport-ui-static"></a>
### Raport UI static

`StaticUiExtentReportContractTest` verifică rendererul Extent pe un artifact HTML deja produs:

- inputul este read-only;
- verdictul privește numai contractul raportului: tab-uri, navigare,
  disclosure-uri, CSS, text, evidence și comportamentul observabil;
- aplicația de business nu este testată aici;
- adaptoarele browser sunt în `support/uireport/browser`;
- inputul este în `support/uireport/contract`;
- validatorii puri rămân în producția `atf-reporting`.

```text
previous UI HTML report
        ↓
ATF Debug / loopback read-only
        ↓
Playwright: tab + disclosure + DOM/computed-style
        ↓
static contract validator
        ↓
Extent assertion / evidence
```

- Schimbă inputul prin `-Datf.ui.report=<report.html>`; nu este necesară o cale
  absolută sau un checkout hardcodat.
- Gate-ul verifică Overview, Tests, Categories și Fails, plus/minus inline,
  screenshot `📷` ca link inline, acțiunile inclusiv `getText`, lipsa `<hr>` și a overflow-ului, disclosure-uri închise implicit și consola fără erori.
- `TIME` apare numai în tabelul acțiunilor Playwright; observațiile statice nu
  primesc o durată artificială.
- Pentru arborele UI, `UI validation` este singurul titlu public; markerul
  intern `ui-validation` poate identifica evidence-ul vizual fără să creeze o a doua etichetă în raport.
- Contractul de densitate este comun: API exchange/aggregate și UI evidence au
  summary de `34px`, padding `9px 12px` și glyph inline de `18px` în Extent și fallback; `500px` se aplică numai viewport-urilor de tabele lungi.
- `AtfReportEvidenceCssTest`/`AtfReportThemeTokensTest` verifică tokenii și
  paritatea CSS; `UiValidationSectionExtractor` măsoară computed height, padding, glyph, badge și gap-ul dintre acțiuni/observații/assertions pe raportul randat. E2E/static contract + Browser MCP confirmă vizual aceeași geometrie la viewport normal și îngust.

<a id="failed-report"></a>
<a id="raport-de-eșec"></a>
### Raport de eșec

`UiFailureReportContractTest` folosește un fixture negativ controlat pentru a verifica faptul că un failure este localizabil prin ierarhie, fără dublări și fără a marca o fază drept failed atunci când doar un detaliu informativ este prezent. Suprafețele obligatorii sunt distincte și auditabile:

```text
SETUP              input / raport / fixture disponibil
PLAYWRIGHT_ACTION  contextul acțiunii și diagnosticul original separat
AUDIT_OBSERVATION  ce a fost găsit în DOM și computed-style
ASSERTION          expected / actual / verdict reutilizabil
```

Contractul failure este schematic:

- acțiunea are `TARGET`;
- cauza este publicată în zona care a produs-o;
- `Tests` și `Fails` indică aceeași identitate;
- timeout-ul nativ și redactarea se verifică în Audit observations din Tests;
  Fails păstrează contextul compact, cu timpul măsurat și backlink;
- screenshot-ul este evidence inline cu `📷`:
  - PNG Base64 direct; sau
  - link inline deduplicat către ancora PNG canonică, cu referință locală bounded
    (`screenshot-n`), nu cu fingerprint-ul intern;
- un hash izolat fără link și marker vizibil nu este evidence;
- `Setup evidence` rămâne setup;
- `UI validation` apare în `TEST BODY` după acțiunile browser și inspecția
  DOM/style;
- disclosure-urile sunt colapsate implicit;
- rama fiecărei zone își închide marginile indiferent de numărul de rânduri.

Aceste contracte sunt documentate aici deoarece sunt responsabilități distincte ale test-kit-ului, nu pentru că ar necesita câte un README de pachet.

<a id="atf-reporting-managed-configuration"></a>
<a id="configurație-gestionată-de-atf-reporting"></a>
## Configurație gestionată de `atf-reporting`

`atf-reporting-tests/src/test/resources/atf-reporting-ui.yaml` este configurația UI internă pentru contractele acestui modul. Secțiunea `ui:` a fost scoasă din `atf.yaml`; proiectul păstrează acolo doar configurația comună API și reporting. Astfel, schimbarea setup-ului UI al raportării nu modifică bootstrap- ul proiectului și nu creează o cheie booleană artificială de tip `ui.enabled`.

Pentru screenshot-uri mai încăpătoare, configurația folosește explicit `ui.zoomPercent: 70`. `UiViewportScale` păstrează ieșirea cerută și derivă viewport-ul CSS și DPR native; nu injectează zoom CSS în document ori iframe. În imagine intră mai multe rânduri prin geometria contextului, iar screenshot-ul și metadata configurată rămân dovezi distincte.

- Cheia este configurabilă per YAML, acceptă `25..200`, iar lipsa ei înseamnă `100`.
- [Contractul și proba nativă](../../../../../../../../atf-ui/README.md#geometria-nativă-a-contextului)
  dețin relația dintre ieșire, layout CSS, DPR și pointer.

Ownership-ul codului este la fel de strict ca ownership-ul YAML-ului:

```text
atf-ui
  UiBrowserConfiguration
  UiScreenValidationConfiguration
  PlaywrightUiSession / acțiuni / capture PNG
        ↓ politici runtime generice
atf-reporting-tests composition scope
  support/config/UiConfiguration
  support/config/UiAuditSuiteConfiguration
  support/config/AtfUiConfigurationLoader + Context
  support/config/UiConfigurationYamlReader
  ReportingTestResources → Extent output / audit input / API setup
```

Clasele din `support/config` nu sunt infrastructură generică de browser: ele modelează exclusiv testarea raportului Extent, outputul UI, suitele de audit și legătura setup API → raport. De aceea nu se mută în `atf-ui` și nu se publică din `src/main` al unui modul generic. Un consumer Playwright fără Extent poate folosi politicile runtime din `atf-ui` fără să depindă de aceste clase.

`atf-reporting-tests/src/test/resources/atf-mock.yaml` este catalogul mock folosit de testele autonome ale raportării. Este o copie controlată a catalogului proiectului, iar `atf-mock` rămâne proprietarul loader-ului și al schemei. Testele raportării nu mai depind implicit de directorul din care a fost pornit Maven sau IntelliJ. `ReportingTestResources` aplică următoarea prioritate:

1. `-Datf.ui.config=...` pentru o configurație UI explicită;
2. configurația internă `atf-reporting-ui.yaml`;
3. artifactele UI în `${ATF_REPORT_OUTPUT_DIR}` sau subdirectorul UI configurat;
4. `-Datf.ui.report=...` doar pentru inputul unui raport existent.

Mock-ul intern este încărcat explicit din classpath-ul modulului. Pentru un test API/UI care folosește setup-ul de raportare, se utilizează `ReportingTestResources.mockConfiguration()` sau `.mockTransport()`, nu `AtfMockTransport.fromProjectConfiguration()`.

Lanțul este auditabil:

```text
atf-reporting-ui.yaml
        ↓
setup API declarativ / colecție selectată
        ↓
atf-reporting-tests/src/test/resources/atf-mock.yaml
        ↓
raport Extent API
        ↓
e2e Playwright read-only
        ↓
validări pe Tests, Overview, Categories, Fails, Evidence și UI validation
```

<a id="direct-run-from-intellij"></a>
<a id="rulare-directă-din-intellij"></a>
## Rulare directă din IntelliJ

Pentru suita browser-backed se rulează clasa:

```text
atf.ui.tests.extent.e2e.ExtentReportingE2eSuite
```

În IntelliJ: Run/Debug pe clasă, cu working directory fie rădăcina proiectului `atf`, fie modulul `atf-reporting`. Nu este necesară copierea manuală a YAML-ului și nu se oprește niciun server sau proces existent.

La modificări ale resolverului de output, ale compoziției root-ului sau ale configurației IDE, execută smoke-testul:

- rulează suita separat cu working directory la root-ul reactorului și la
  `atf-reporting`; ambele rulări trebuie să treacă;
- confirmă că fiecare run creează un raport nou în
  `<reactor>/artifacts/reports/ui/e2e` și că run-ul din `atf-reporting` nu creează o copie sub `atf-reporting/artifacts/reports/ui/e2e`;
- deschide raportul curent cu ATF Debug / Playwright MCP și verifică proveniența
  lui; testele automate simulează working directory-ul, dar nu lansează IntelliJ.

Acesta este un control operațional la schimbări relevante, nu un ToDo permanent.

Echivalent Maven, din rădăcina staging-ului extern:

```text
mvn -pl atf-reporting-tests -am \
  -Dtest=ExtentReportingE2eSuite \
  -DforkCount=0 -DreuseForks=false test
```

Pentru un artifact UI existent:

```text
mvn -pl atf-reporting-tests -am \
  -Dtest=StaticUiExtentReportContractTest \
  -Datf.ui.report=<configured-ui-report> \
  -DforkCount=0 -DreuseForks=false test
```

În debug, raportul final se verifică prin ATF Debug și Playwright MCP. Nu se folosește browserul Windows real. Verdictul nu este complet până când HTML-ul nu este deschis, tab-urile sunt inspectate, screenshot-urile sunt vizibile, nu există overflow orizontal, iar consola nu raportează erori.

<a id="rating-contract-verified"></a>
<a id="contract-de-randare-verificată"></a>
## Contract de randare verificată

Testele E2E trebuie să publice propoziții scurte, dar explicite: `GIVEN` pentru setup/input, `WHEN` pentru acțiunea Playwright și `THEN` pentru verdictul de display. `Setup evidence` este setup, nu `UI validation`; validarea UI trebuie să apară sub `TEST BODY` și să numească tab-ul/suprafața verificată.

În fiecare raport verificat se păstrează:

- plus/minus inline, mereu în fața propoziției;
- screenshot relevant ca link inline cu emoji-ul curent;
- tabelul Playwright cu acțiunile relevante, inclusiv `getText`/text extraction;
- numărul fiecărei acțiuni este un badge compact `#n`, cu lățime naturală; nu
  poate moșteni lățimea zonei colapsabile și nu poate întinde delimitarea pe viewport;
- request/response JSON pentru API setup când raportul îl expune;
- fără `<hr>` și fără delimitări artificiale între zonele unei secțiuni;
- inputul raportului ca evidence auditabil, fără hash-uri SHA-256 afișate ca
  substitut pentru linkul către artifact.

<a id="contributions-guardours"></a>
<a id="guard-uri-pentru-contribuții"></a>
<a id="contributions-guards"></a>
## Guard-uri pentru contribuții

- Testele E2E rămân puține și configurabile; nu se clonează un test pentru
  fiecare familie API. Se aleg scenarii concrete prin adnotări/profiluri.
- Locatori Playwright se compun numai în `support/locators`; testele și flow-
  urile folosesc facade-uri semantice.
- Fixture-urile nu devin clase `*Test`; testele rămân scurte și exprimă doar
  intenția, setup-ul și verdictul.
- Validarea DOM/Style se împarte în extractare, snapshot/policy și publicare;
  partea pură rămâne testabilă fără browser.
- API POST/PUT din mock trebuie să aibă body JSON și response JSON, iar
  perechea trebuie să fie vizibilă în raportul Extent.
- Orice refactor de CSS/JavaScript/HTML cere build extern în `${ATF_STAGING_ROOT}`,
  sincronizare controlată în codul live și verificare vizuală a unui raport proaspăt.

<a id="e2e-contract-for-labels"></a>
<a id="contract-e2e-pentru-etichete"></a>
## Contract E2E pentru etichete

`ReportNavigationAggregationFlowTest` este flow-ul configurabil pentru filtrarea dinamică a tab-ului `Tests`. El trebuie să dovedească în raport, nu doar în cod, următoarea succesiune: owneri baseline → `Pass` → primul tag → al doilea tag → `Clear` → `Categories` → `Overview`.

Pentru fiecare execuție se verifică:

- `aria-pressed` și numele opțiunilor;
- scenariile vizibile și starea restaurată;
- tranziția `tag1 → tag2`;
- `active=1` și `replaced=true`;
- `owners=3, tags=0` după `Clear`;
- numărul de checkpoint-uri în antetul colapsabil;
- detaliile complete în tabelul de audit;
- artifactul final deschis în ATF Debug/browser MCP înainte de promovare.

<a id="liability-limits-for-ui-evidence-and-reporting-providers"></a>
<a id="limitele-de-responsabilitate-pentru-dovezile-ui-și-furnizorii-de-raportare"></a>
## Limitele de responsabilitate pentru dovezile UI și furnizorii de raportare

Regula transversală pentru captură configurabilă este în [documentul dedicat](../../../../../../../../docs/reporting/ATF_Evidence_Capture_Contract.md). Acest README deține doar auditul browserului și contractele observabile ale artifactului; nu deține flow mode-ul sau mapping-ul YAML al unui consumer.

| Contract | Responsabil | Ce rămâne în test |
|---|---|---|
| vocabular HTML și atribute stabile | `AtfReportHtmlVocabulary` | verificarea contractului DOM public |
| culori și geometrie | `atf-reporting/.../theme/tokens` | verificarea computed style și a randării |
| stilul evidence UI | `theme/evidence/AtfUiEvidenceCss` | verificarea capturii, pașilor și tabelului |
| datele fiecărui run | records/POJO-uri immutable | input runtime; nu string-uri împrăștiate sau enum-uri dinamice |

E2E verifică browserul și raportul observabil; nu reimplementează CSS sau HTML în clasele de test.

Ordinea de acoperire este:

- unit — token-uri, markup și provideri;
- component — secțiuni și contracte de evidence;
- integrare — asamblarea raportului și asset manifest;
- E2E — browser, randare, click-uri, expand/collapse, link-uri inline și tab-uri.

Reguli de execuție:

- orice schimbare se verifică în ATF Debug cu Playwright/Chromium headless;
- browserul Windows real nu face parte din validare;
- `＋/−` rămâne inline înaintea propoziției;
- disclosure-urile sunt închise implicit când nu fac parte din scenariu;
- nu există separatoare `<hr>` sau overflow orizontal;
- legăturile inline pentru capturi se păstrează;
- CSS-ul/JavaScript-ul se separă după responsabilitate semantică;
- providerii noi primesc identificatori tipizați și token-uri;
- testul verifică output-ul public rezultat.

<a id="the-e2e-ranking-contract"></a>
<a id="contractul-e2e-al-randării"></a>
## Contractul E2E al randării

Acesta este gate-ul normativ pentru orice extragere sau schimbare care poate modifica raportul. Un gate nu validează un HTML istoric și nu validează doar substring-uri în sursă: folosește raportul generat de run-ul curent sau un input static ales explicit prin configurație. Numele, timestamp-ul și calea unui artifact generat nu se păstrează în README-uri.

<a id="rules-that-always-apply"></a>
<a id="reguli-care-se-aplică-întotdeauna"></a>
### Reguli care se aplică întotdeauna

- ✅ Raportul este deschis prin ATF Debug/Chromium headless și este verificat în
  browser MCP; browserul Windows real nu face parte din gate.
- ✅ E2E-ul verifică efectul observabil: DOM, stil calculat, navigare, click,
  expand/collapse, link-uri și randare. Nu reimplementează providerul sau regulile de contract deja testate la nivel inferior.
- ✅ Datele dinamice ale run-ului — nume de teste, locatori, body-uri JSON,
  durate, asset-uri și rezultate — rămân runtime data în modele/fixture-uri; nu sunt mutate în enum-uri sau constante doar pentru a scurta testul.
- ✅ Vocabularul stabil — tab-uri, operații, chei de contract și clase publice —
  poate fi tipizat în constante/enumerări, cu un singur owner.
- ✅ Promovarea folosește un artifact fresh și un manifest de asset-uri
  reconciliat; un raport vechi poate servi doar la investigație locală.
- ✅ Geometria se măsoară în browserul real: viewport CSS, DPR și containment.
  `ui.viewport.width/height` descriu ieșirea cerută, iar `ui.zoomPercent` determină scala contextului nativ; snapshot-ul System nu substituie măsurătoarea.

<a id="the-secondary-audit-contract-in-overview"></a>
<a id="contractul-auditului-secundar-din-overview"></a>
### Contractul auditului secundar din Overview

Cele două disclosures ATF — `#atf-execution-metadata` și `#atf-tag-audit` — se verifică pe același scenariu E2E existent, fără o clasă nouă. Validatorul nu se oprește la atributul `open` și nici la un număr generic de elemente:

```text
stare inițială închisă
        ↓
expandare prin acțiuni Playwright
        ↓
metrici + tabele + headere + rânduri populate
        ↓
assertions semantice
        ↓
închidere și verificare fără corp vizibil
```

Contractul semantic este:

- 6 metrici de execuție: clase, scenarii, pass, fail, skipped, warnings;
- exact 3 tabele de audit: `atf-audit-scenarios`, `atf-audit-packages`,
  `atf-audit-tags`;
- fiecare tabel are headere nenule, cel puțin un rând și celule populate;
- ambele corpuri devin vizibile la expandare și dispar efectiv la închidere;
- valorile dinamice rămân extrase din DOM; doar vocabularul structural este
  constantizat.

Proof-ul este împărțit pe niveluri:

- `OverviewSecondaryContractValidatorTest` verifică regulile pure;
- `SelectedApiTestsReportUiTest` le execută pe raportul real;
- scenariul trebuie să arate `Audit observations · 6` și `Assertions · 7`, cu
  rânduri verzi și fără overflow;
- deep-link-ul este `#test-id=48&scenario-index=6&expand=ui-validation`;
  restul raportului rămâne închis implicit.

Ordinea evidence-ului este strictă și semantică:

```text
Playwright actions: navigate → wait → open Overview → expand ATF zones
        ↓
Screenshot: capturat cât timp ambele zone sunt deschise
        ↓
Assertions: conținut metrici, tabele, vizibilitate și restore closed
```

Ordinea din artifact rămâne:

- `Playwright action sequence (7 entries)`;
- `Screenshot` ca ultim checkpoint vizual, imediat după acțiunile care au produs
  starea verificată;
- `Assertions · 7` după captură.

Click-urile de restore sunt cleanup tehnic: nu se publică drept acțiuni ale flow-ului după captură.

<a id="native-assetas-and-filtering-tests"></a>
<a id="asset-uri-native-și-filtrarea-tests"></a>
### Asset-uri native și filtrarea Tests

Asset-urile `.js`/`.css` sunt output public, verificate la ambele limite:

- `atf-reporting` verifică resource loader-ul și composer-ul;
- testele UI verifică efectul în DOM și randare;
- `ExtentReportRuntimeTestFilters` este o fațadă Java peste
  `extent-tests-filters.js`; vocabularul stabil este typed, algoritmul rămâne JavaScript nativ;
- orice modificare cere component contract și gate E2E pe raport fresh.

<a id="executable-checklist-for-e2e-gate"></a>
<a id="checklist-executabil-pentru-un-gate-e2e"></a>
### Checklist executabil pentru un gate E2E

Fiecare bifă de mai jos trebuie să fie `✅` în rezultatul run-ului sau marcată explicit `N/A` cu motiv. Un gate nou nu este valid dacă lasă o verificare obligatorie neexecutată.

<a id="1-input-and-navigation"></a>
<a id="1-input-și-navigare"></a>
#### 1. Input și navigare

- ☐ inputul este raportul run-ului curent sau inputul static indicat în
  configurație;
- ☐ gate-ul rulează la viewport-ul configurat și, pentru responsive, la o lățime
  cu cel mult 25% mai mică; o lățime sub această limită este exploratorie și trebuie raportată separat ca `known issue`, nu confundată cu verdictul gate-ului;
- ☐ pagina se încarcă fără erori de navigare, asset-uri lipsă sau resurse
  externe obligatorii;
- ☐ `Tests`, `Overview`, `Categories` și `Fails` sunt accesibile, iar deep-link
  -ul activează view-ul corect;
- ☐ `Tags` este verificat când este publicat de raportul respectiv;
- ☐ tab-ul activ, titlul și link-ul de revenire rămân coerente după navigare și
  refresh.

<a id="2-hierarchy-and-discharsuri-in-tests"></a>
<a id="2-ierarhia-și-disclosure-urile-din-tests"></a>
<a id="2-hierarchy-and-disclosures-in-tests"></a>
#### 2. Ierarhia și disclosure-urile din `Tests`

- ☐ `＋/−` este inline, înaintea titlului, și rămâne aliniat vertical cu titlul;
- ☐ `SETUP` este distinct de `TEST BODY` și `TEARDOWN` apare numai când există
  în lifecycle;
- ☐ scenariul și fazele relevante se pot deschide/închide prin click sau
  tastatură, fără să schimbe ordinea sau proprietarul conținutului;
- ☐ după expandare se văd `THEN` și `UI validation` atunci când scenariul
  este susținut de UI;
- ☐ în `UI validation` se pot urmări acțiunile în ordinea executată,
  inclusiv target, expected, observed, rezultat și durată;
- ☐ `Audit observations` și `Assertions` sunt secțiuni distincte, lizibile și
  raportate după acțiunile pe care le explică;
- ☐ screenshot-ul sau link-ul inline este vizibil când este parte din contract;
  un link deduplicat trebuie să aibă markerul `📷 base64 img`, `data-atf-screenshot-ref` și să ducă la un PNG canonic valid care se poate deschide.

<a id="3-api-contract-and-evidence-when-applicable"></a>
<a id="3-contractul-api-și-al-dovezilor-când-se-aplică"></a>
#### 3. Contractul API și al dovezilor (când se aplică)

- ☐ request-ul și response-ul JSON sunt afișate ca evidence separată, inclusiv
  body JSON, headers/status și provenance mock;
- ☐ execution evidence leagă request-ul de testul, ruta și rezultatul care l-au
  produs;
- ☐ un failure indică cauza și oferă `Open in Tests` fără să piardă testul
  original;
- ☐ raportul UI care folosește setup API poate fi reconciliat cu raportul API
  selectat de configurația run-ului: mock → API → UI → validare.

<a id="4-dom-css-and-console"></a>
<a id="4-dom-css-și-consolă"></a>
#### 4. DOM, CSS și consolă

- ☐ pentru document, root-ul raportului și container-ele declarate
  fără scroll, `scrollWidth <= clientWidth` la viewport-ul susținut;
- ☐ wrapping-ul păstrează vizibile coloanele și acțiunile fără overflow
  orizontal ascuns;
- ☐ nu există `<hr>` decorative; delimitările sunt realizate prin componente
  semantice și CSS-ul lor;
- ☐ `＋/−`, badge-urile, tabelul, screenshot link-ul și secțiunile colapsabile
  au computed-style coerent cu tema și contrast lizibil;
- ☐ nu există console errors, page errors, request failures sau imagini
  nefuncțional;
- ☐ este capturată o imagine a stării finale pentru audit, dar imaginea este
  evidence a run-ului, nu nume de fișier hardcodat în documentație.

<a id="atf-debug-manual-exploration-steps--mcp-browser"></a>
<a id="pașii-de-explorare-manuală-atf-debug--browser-mcp"></a>
### Pașii de explorare manuală ATF Debug / browser MCP

Aceștia sunt pașii recomandabili când un gate schimbă structura, layout-ul sau flow-ul, nu o listă de assertions care dublează toate testele unitare:

1. Deschide artifactul ales de configurația run-ului și pornește din `Tests`.
2. Selectează un test care are setup și test body; verifică mai întâi starea
   colapsată și apoi deschide scenariul, `SETUP`, `TEST BODY`, `THEN` și `UI validation`.
3. Urmărește acțiunile de la primul `Navigate/Wait` până la ultima validare;
   pentru fiecare verifică target-ul, expected-ul și observed-ul, nu doar textul operației.
4. Deschide separat request evidence, response evidence, execution evidence,
   `Audit observations` și `Assertions`; verifică legătura dintre fiecare disclosure și rândul pe care îl explică.
5. Repetă navigarea pentru `Overview`, `Categories`, `Fails` și, dacă există,
   `Tags`. Pentru un raport API perechea UI/API se deschide în tab-uri MCP separate și se reconciliază prin manifestul run-ului, nu printr-un nume scris în README.
6. Rulează verificarea DOM/CSS/consolă și capturează starea finală numai după
   ce toate disclosure-urile relevante au fost verificate. Dacă suprafața browser MCP este mai îngustă decât limita suportată, notează observația ca explorare suplimentară; nu o folosi pentru a promova sau respinge run-ul configurat.

<a id="implementation-of-the-gate--and-evidence-of-coverage"></a>
<a id="implementarea-gate-ului-și-dovada-de-acoperire"></a>
### Implementarea gate-ului și dovada de acoperire

Contractul este executat pe trei seams, fără duplicarea selectorilor sau a regulilor:

| Seam | Responsabil | Dovadă executabilă |
|---|---|---|
| raport static ales explicit | `StaticUiExtentReportContractTest` + `UiReportContractDynamicEngine` | toate cele patru tab-uri, click/collapse în Tests, UI validation, screenshot, style/render boundary |
| raport generat din setup API | `SelectedApiTestsReportUiTest` + `SectionAuditRegistry` | mock → API, POST/PUT request/response JSON, owner/scenario/phase, Categories/Overview/Fails/Evidence și render-health pe toate tab-urile |
| browser render health | `UiReportStyleValidator` + `ReportAuditContext` | overflow de document/body/element fără scroll, zero `<hr>`, imagini, glyph `＋/−` și diagnostice console/page/request |

`UiValidationSectionExtractor` verifică explicit:

- zone pentru Playwright actions, Audit observations și Assertions;
- un link PNG Base64 valid, direct sau deduplicat prin referință;
- markerul `📷 base64 img` și alinierea verticală a linkului;
- prezența reală a zonelor, nu doar numărul de carduri;
- `UI validation` pe artifactul UI care produce evidence; un al doilea titlu
  vizibil pentru aceeași categorie este respins pe artifactele generate curent;
- `N/A` pentru UI validation absentă într-un raport API pur, cu render-health API obligatoriu;
- zoom-ul configurat de `PlaywrightUiSession` fără dereferențiere înaintea
  existenței `documentElement`;
- teste component și gate-uri E2E complementare pe artefacte reale.

Disclosure-urile secundare Overview au acest ciclu verificabil:

- **fresh:** `#atf-execution-metadata` și `#atf-tag-audit` sunt închise;
- **expand:** click pe `summary` afișează corpul direct;
- **collapse:** al doilea click ascunde corpul;
- **owner:** `OverviewSecondaryContractValidator.validateExpansion(...)`
  reutilizează scenariul existent, fără clasă E2E nouă.

Deep-link-ul pentru dovada completă:

```text
#test-id=48&scenario-index=6&expand=ui-validation
```

Acesta deschide `TEST BODY → THEN ATF metadata sections expansion → Screen validation` și extinde `Playwright action sequence`, `Audit observations` și `Assertions`. La închiderea scenariului, disclosure-urile revin colapsate; component testele verifică și această tranziție.

<a id="ui-retests-public-policy-default-stop-at-uncertainty"></a>
<a id="reîncercări-ui-politică-publică-oprire-implicită-la-incertitudine"></a>
### Reîncercări UI: politică publică, oprire implicită la incertitudine

Retry-ul Playwright este policy de acțiune, nu replay de test. `UiRetryPolicy` are implicit un singur attempt și niciun operation eligibil. YAML poate activa doar operații enumerate, disponibile numai în citire (`navigate`, `wait-for-visible`, `wait-for-text`, `wait-for-enabled`, `wait-for-state`, `wait-for-disclosure`):

```yaml
ui:
  retry:
    maxAttempts: 2
    backoff: PT0S
    eligibleOperations: [wait-for-visible]
    reason: "DOM stabilization"
```

`click`, `fill` și `select-option` nu sunt eligibile prin design. Fiecare retry este rând `Info` în tabelul Playwright cu tentativa și motivul bounded; acțiunea finală păstrează verdictul real. Loader-ul, recorder-ul și renderer-ul au teste component/unitare, iar E2E verifică numai efectul browser observabil.

<a id="content-aware-tables"></a>
<a id="tabele-de-evidență-cu-resize-content-aware"></a>
### Tabele de evidență cu resize content-aware

Tabelele de evidență din raport nu trebuie să folosească o împărțire uniformă când `EXPECTED`, `OBSERVED`, `VALUE` sau `REASON` conțin diagnostice lungi. Assetul `extent-evidence-table-layout.js` aplică aceeași politică plug-and-play pe UI și API pentru acțiuni Playwright, audit observations, assertions, setup, request/response details, execution, retry history și technical trace:

```text
maximum rendered text width per column → reserve RESULT/TIME/STATUS
                 → bounded min/max allocation → publish width diagnostics
                 → render without overflow
```

Regulile sunt dinamice și comune Extent/fallback:

- măsoară antetele și maximele textului vizibil, cu fontul, padding-ul și
  bordurile efective; păstrează maximele reale în pixeli, fără plafon artificial;
- păstrează coloanele scurte, inclusiv status/timp/attempt, la lățimea măsurată;
  spațiul disponibil se distribuie proporțional cererii rămase a textului lung;
- tabelul ocupă întreaga lățime disponibilă; surplusul revine proporțional
  coloanelor de conținut, păstrând compacte coloanele tehnice;
- scade numai scrollbar-ul necesar conținutului, nu rezervă gutter pentru un
  tabel scurt; proba compară lățimea fizică a containerului, nu numai `clientWidth`;
- `VALUE` nu primește o cotă fixă peste un `FIELD` cu text mai lung;
- păstrează antetul și celulele în coloane; scroll-ul orizontal apare numai în
  wrapper dacă suma minimelor lizibile nu încape în panou;
- publică `data-atf-content-column-max-px` și `data-atf-content-column-widths`
  în aceeași ordine; markerii legacy validation și field/value rămân disponibili;
- face o normalizare inițială, apoi folosește fingerprint-ul textului/fontului/
  lățimii și un singur frame pentru tabelele afectate de mutații ori resize;
- `ResizeObserver`, schimbarea textului, `hidden → visible` și deschiderea
  părintelui invalidează local; cache-ul este actualizat după noua geometrie;
- selectorul comun include tabelele din `ReportTableViewport`, inclusiv o
  familie nouă; nu depinde de titlul cazului, endpoint sau lungimea fixture-ului.

`EvidenceColumnSizingComponentTest` verifică în browser text lung în coloane diferite, coloane tehnice scurte, tabel pe întreaga lățime, redimensionare, mutație, redeschidere și familie adăugată ulterior. Include setup, texte cu același număr de caractere dar lățimi diferite și cereri concurente peste vechiul plafon. Familia de failure inserată ulterior este probată și fără wrapper inițial.

Oracolul măsoară dreptunghiurile reale și respinge lățimi egale artificiale, gutter gol ori celule verticale chiar dacă atributele de audit sunt încă prezente.

Tabelele agregate Overview, Category și System folosesc același allocator în containerele lor existente, fără viewport imbricat suplimentar. Totalurile numerice păstrează lățimea măsurată; coloana de conținut primește surplusul. Colgroup-urile existente se sincronizează cu antetul și body-ul; tabelele vendor pentru layout/evenimente nu reprezintă tabele de date.

<a id="verification-contract"></a>
<a id="contractul-de-verificare"></a>
### Contractul de verificare

- `ValidationTableLayoutComponentTest` — contractul minim pentru politică;
- `ValidationTableLayoutInspector` — adapter OOP folosit de
  `UiValidationSectionExtractor` pentru toate familiile UI/API de evidence tables; noua probă de sizing verifică separat geometria fără a avea încredere numai în markeri;
- metrică — compară `data-atf-content-column-max-px` cu cea mai lată coloană
  flexibilă și verifică suma lățimilor plus overflow-ul;
- E2E/MCP — verifică la `1440×900` și `1280×900`:
  - `data-atf-content-column-widths` este prezent;
  - fiecare coloană este aliniată cu antetul și ultima coloană este accesibilă;
  - documentul și body-ul nu au overflow;
- captura de audit — arată `OBSERVED/EXPECTED` mai largi când valorile sunt mai
  lungi și păstrează `RESULT` compact.

<a id="liability-by-levels"></a>
<a id="responsabilitatea-pe-niveluri"></a>
### Responsabilitatea pe niveluri

| Nivel | ✅ Verifică | ❌ Nu înlocuiește |
|---|---|---|
| unit | modele, parser-e, vocabular, politici și token-uri | browser și randare reală |
| component | provider, markup public, CSS/JS contract și section module | flow complet și asset publication |
| integration | raport asamblat, mock → execution → validation, output și asset manifest | click-uri și computed-style |
| E2E | efectul real în Chromium: tab-uri, click/collapse, evidence, layout, link-uri și consolă | regulile statice ale providerului |

`N/A` este permis numai pentru o suprafață care nu este publicată de acel artifact (de exemplu `UI validation` într-un raport API pur). Nu este permis pentru o verificare care există în DOM, dar nu a fost explorată.

<a id="acceptance-criterion"></a>
<a id="criteriu-de-acceptare"></a>
### Criteriu de acceptare

Un gate este acceptat numai când:

- ✅ nivelul corect a verificat contractul său;
- ✅ checklist-ul E2E aplicabil este complet, inclusiv pașii manuali;
- ✅ la viewport-ul suportat nu există overflow în document/root/container-ele
  non-scrollable, `<hr>` decorativ, erori de consolă sau asset-uri rupte;
- ✅ artifactul, manifestul și sursele staging/live sunt reconciliate;
- ✅ rezultatul poate fi repetat de altă persoană din raport, fără cunoașterea
  implementării interne.

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

| Intenție | Probă și configurație | Limită |
|---|---|---|
| Componentă browser locală | [NarrowEvidenceReadabilityComponentTest](component/readability/NarrowEvidenceReadabilityComponentTest.java) | fixture Extent/fallback; fără journey pe site public |
| E2E al artifactului | [contractele specializate](#contracte-e2e-specializate) și [rularea IntelliJ](#rulare-directă-din-intellij) | validează raportul, nu business-ul Shop/AutoEx |
| Tabele Actions/Audit/Assert | [contractul de display](../../../../../../../../docs/reporting/ATF_Reporting_Display_Contract.md#restabilirea-prezentării-tabelare-a-dovezilor) | coloane măsurate în Extent/fallback, inclusiv resize și valori modificate |

Comanda locală și precondiția Chromium sunt la [README-ul modulului](../../../../../../../README.md#verificare-rapidă). Politicile native, output-ul și verdictul rămân la ownerii existenți; pachetul de suport nu devine modul ori runtime de produs.
