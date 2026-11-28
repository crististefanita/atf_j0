<a id="atf-java--modular-testing-and-auditable-results"></a>
<a id="atf--platformă-modulară-pentru-testare-și-rezultate-verificabile"></a>
# ATF — platformă modulară pentru testare și rezultate verificabile

ATF Java este un framework Java 21/Maven pentru teste API și browser, cu rapoarte Extent/fallback auditabile. J0 deține șase biblioteci reutilizabile, harness-urile lor de verificare și integrările de referință Shop/AutoEx.

`Execuție → validare → colectare dovezi → publicare → inspecție`

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Cele 12 module separă contractele reutilizabile, execuția, verdictele, raportarea, integrarea consumerilor și guvernanța:

| Zonă | Module live | Responsabilitate | Întrebarea cititorului |
|---|---|---|---|
| **Contract & foundation** | `atf-test-kit`, `atf-core` | adnotări de test, resolvere neutre, lifecycle, transport ports | ce poate fi reutilizat fără reporting sau business? |
| **Execution & verdict** | `atf-mock`, `atf-validation`, `atf-console` | schimb determinist, verdict semantic și diagnostic | cum devine un test reproductibil și explicabil? |
| **Reporting & UI audit** | `atf-reporting`, `atf-ui`, `atf-debug-ui` | artifact standalone, browser audit și publicare read-only | cum devine rezultatul observabil și verificabil? |
| **Composition + consumers** | `atf-reporting-tests`, `atf-test-practice-shop`, `atf-test-auto-ex` | harness-ul verifică reporting-ul în test scope; Shop și AutoEx compun journey-uri de aplicație | cine verifică librăriile și cine le folosește într-un produs? |
| **Governance** | `atf-tests` | graph-ul reactorului și boundary gates | cine protejează separarea modulelor? |

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Tehnologii folosite — execuție, raportare și verificare</strong></summary>

| Tehnologie | Rol în ATF | Owner sau declarație |
|---|---|---|
| Java 21 | Contracte tipizate, transport HTTP și publicare pe loopback | [Core](atf-core/pom.xml), [Debug UI](atf-debug-ui/pom.xml) |
| Maven | Build-ul reactorului, execuția testelor și împachetare JAR/POM | [POM principal](pom.xml) |
| JUnit 5 / JUnit Platform | Teste, suite și extensii ATF pentru audit | [Test Kit](atf-test-kit/pom.xml), [guvernanță](atf-tests/pom.xml) |
| Jackson · JSON/YAML | Configurație și date structurate | [Core](atf-core/pom.xml), [Reporting](atf-reporting/pom.xml) |
| ExtentReports · Spark | Randarea HTML Extent | [Reporting](atf-reporting/pom.xml) |
| FreeMarker | Personalizarea șabloanelor Spark | [Reporting](atf-reporting/pom.xml) |
| Jsoup | Inspecție HTML statică și verificarea contractului raportului | [Reporting](atf-reporting/pom.xml) |
| HTML / CSS / JavaScript | Vederi, tabele și vizualizatoare de dovezi încorporate în raport | [Resurse Reporting](atf-reporting/src/main/resources/atf/reporting) |
| Playwright for Java | Acțiuni browser, capturi și verificarea rapoartelor randate | [UI](atf-ui/pom.xml), [Reporting Tests](atf-reporting-tests/pom.xml) |
| Markdown / Mermaid | Ghiduri de utilizare, diagrame arhitecturale și legende | [Standardul documentației](docs/README_Atf_DocumentationBestPractices.md) |
| Node.js | Verificarea parității documentației engleză/română | [Comparatorul edițiilor](atf-tests/tools/documentation-editions.mjs) |

Reporting randează dovezile furnizate. Integrarea UI și verificările în browser folosesc Playwright. POM-urile indicate declară versiunile și scope-urile dependențelor.

</details>

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Consumers]
    Contract[Test contract]
    Runtime["Runtime"]
    Verdict["Verdict"]
    Reporting["Reporting"]
    Artifact["Extent"]
    Audit[Browser audit]
    Governance[Governance]

    Consumers -->|declară| Contract
    Contract -->|configurează| Runtime
    Runtime -->|alimentează| Reporting
    Runtime -->|produce| Verdict
    Verdict -->|alimentează| Reporting
    Reporting -->|publică| Artifact
    Artifact -->|expune| Audit
    Governance -. protejează .-> Contract
    Governance -. protejează .-> Reporting
```

<details>
<summary><strong>Legendă — flux, ownership și limite</strong></summary>

**Fluxul**

- **Consumers** furnizează intenția, configurația și fixture-urile;
- **Contract** fixează layer-ul testului și boundary-ul reutilizabil;
- **Runtime** execută schimbul generic și, când este necesar, transportul fake;
- **Verdict** evaluează răspunsul și produce diagnostic/evidence;
- **Reporting** publică artifactul Extent standalone;
- **Artifact** este rezultatul HTML/CSS/JavaScript inspectabil;
- **Audit** verifică DOM-ul, tab-urile, filtrele și randarea în browser;
- **Governance** protejează direcția dependențelor fără să intre în producție.

Diagrama răspunde rapid la întrebarea „ce face ATF și unde se oprește fiecare modul?”. Detaliile de implementare, contractele claselor și pașii de rulare continuă în documentele ownerilor de mai jos.

**Ownership și verificare**

Tabelul de mai jos explică responsabilitatea fiecărui boundary și nivelul de verificare asociat. Nu este o a doua hartă de navigare; este partea operațională a aceleiași legende.

| Boundary | Responsabil | Rol | Verificare |
|---|---|---|---|
| test contract | `atf-test-kit` | adnotări nivel/canal/output/setup/docs și guard transversal | architecture/unit |
| kernel | `atf-core` | modele neutre, lifecycle, transport și porturi | unit |
| transport determinist | `atf-mock` | rute și răspunsuri fake configurabile | component |
| verdict | `atf-validation` | contracte response, evaluare și evidence | unit |
| diagnostic | `atf-console` | proiecție de consolă și formatter | unit |
| reporting library | `atf-reporting` | renderer Extent, HTML, CSS/JS și artifact | standalone unit/component |
| browser runtime | `atf-ui` | sesiune Playwright și politici generice | component |
| debug inspector | `atf-debug-ui` | servește read-only un HTML pe loopback | component |
| reporting test harness | `atf-reporting-tests` | component/API mock → publisher și UI/E2E pentru librăria reporting | component/integration/E2E |
| aplicații consumatoare | `atf-test-practice-shop`, `atf-test-auto-ex` | config, locatori, pages și journey-uri independente | component/E2E |
| whole-ATF governance | `atf-tests` | module graph și boundary-uri ale reactorului | component/architecture |
Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Runtime | Generic runtime |
| Verdict | Verdict + diagnostics |
| Reporting | Standalone reporting |
| Extent | Extent artifact |
| expune | expune pentru |
| protejează | architecture gates |
| protejează | dependency gates |

</details>

<a id="module-map"></a>
<a id="harta-modulelor"></a>
## Harta modulelor

Două perspective ale aceluiași reactor: consumatorii și apoi verificarea cu guvernanța. Inventarul cuprinde toate cele 12 module: șapte de platformă, librăria reporting, doi consumatori, testele reporting și guvernanța.

<a id="consumption"></a>
<a id="consum"></a>
### Consum

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Shop + AutoEx]
    Reporting[reporting]
    Platform[platformă comună]

    Consumers -->|consumă| Reporting
    Consumers -.->|reutilizează| Platform
```

<details>
<summary><strong>Legendă — consumatori și module partajate</strong></summary>

- `Consumers` reunește `atf-test-practice-shop` și `atf-test-auto-ex`; fiecare
  păstrează configurația, selectorii și journey-ul propriu;
- `Reporting` este `atf-reporting`, librăria partajată folosită de consumatori;
- `Platform` reprezintă celelalte șapte module reutilizabile, enumerate în
  tabel; săgețile diferențiază reporting-ul de contractele comune.

</details>

<a id="verification-and-governance"></a>
<a id="verificare-și-guvernanță"></a>
### Verificare și guvernanță

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    ReportingTests[teste reporting]
    Governance[guvernanță]
    Reporting[reporting]
    Platform[platformă comună]
    Reactor[întreg reactorul]

    ReportingTests -->|verifică| Reporting
    ReportingTests -.->|testează| Platform
    Governance -.->|protejează| Reactor
```

<details>
<summary><strong>Legendă — verificare și boundary-uri</strong></summary>

- `ReportingTests` este `atf-reporting-tests`: verifică `atf-reporting` și
  folosește celelalte module partajate numai în `test` scope;
- `Governance` este `atf-tests`; `întreg reactorul` înseamnă toate cele 12 module,
  nu doar librăriile comune;
- săgețile sunt drepte pentru a păstra etichetele lizibile; detaliile și
  ownership-ul fiecărui modul sunt în tabel și în README-ul modulului.

| Grup | Modul | Deține | Nu deține |
|---|---|---|---|
| platform | `atf-test-kit` | adnotări, resolvere neutre și guard-uri | runtime sau fixture-uri de business |
| platform | `atf-core` | request/response, lifecycle, transport și porturi | HTML, Extent și servicii business |
| platform | `atf-mock` | fake transport și catalog determinist | HTTP live sau verdicturi |
| platform | `atf-validation` | response contracts, verdict și evidence | transport sau HTML |
| platform | `atf-console` | diagnostic output | reporting UI sau transport |
| reporting library | `atf-reporting` | renderer, document semantic și artifact | module ATF, mock sau browser |
| platform | `atf-ui` | sesiune Playwright și politici browser | page objects de produs |
| platform | `atf-debug-ui` | publicare read-only pentru investigație | generare sau modificare de HTML |
| test harness | `atf-reporting-tests` | testele librăriei reporting și fixture-urile lor, în `test` scope | testarea unei aplicații reale sau runtime de producție |
| consumerul | `atf-test-practice-shop` | testele aplicației Practice Shop | guvernanță whole-ATF |
| consumerul | `atf-test-auto-ex` | testele UI E2E pentru Automation Exercise | testele Practice Shop |
| governance | `atf-tests` | graph-ul reactorului și boundary gates | YAML, pages, flows sau purchase E2E |

</details>

Detaliile despre dependențele Maven sunt în [`docs/ATF_Architecture.md`](docs/ATF_Architecture.md). Harta de mai sus nu înlocuiește POM-ul; ea explică ownership-ul și direcția de citire.

<a id="test-layer-map"></a>
<a id="harta-straturilor-de-test"></a>
## Harta straturilor de test

Stratul este ales explicit prin adnotarea din `atf-test-kit`, nu dedus din numele folderului. Aceeași regulă se aplică testelor API, UI și reporting:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Question["Întrebare"]
    Layer["Adnotare"]
    Scope["Boundary"]
    Proof["Dovadă"]

    Question -->|clarifică| Layer
    Layer -->|delimitează| Scope
    Scope -->|produce| Proof
```

<details>
<summary><strong>Legendă — cum alegem stratul</strong></summary>

- alegem cel mai mic strat care poate demonstra contractul;
- promovăm la component/integration/e2e doar când boundary-ul verificat o cere;
- `support` furnizează input, locatori, fixture-uri sau helpers, dar nu produce
  un verdict independent;
- același raport poate avea teste unitare pentru markup/CSS/JS, teste component
  pentru contracte și teste E2E pentru comportamentul observabil în browser. Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Întrebare | întrebarea testului |
| Adnotare | adnotare din atf-test-kit |
| Boundary | boundary și input controlat |
| Dovadă | evidence și verdict |

</details>

| Strat | Adnotare | Boundary verificat | Verdictul trebuie să demonstreze |
|---|---|---|---|
| unit | `@AtfUnitTest` | regulă, model, markup, CSS/JS sau asset pur | comportament determinist, fără boundary extern |
| component | `@AtfComponentTest` | renderer, loader, auditor, locator sau fixture controlat | contractul componentei și evidence-ul produs |
| integration | `@AtfIntegrationTest` | două sau mai multe module reale + transport/mock | integrarea și artifactul rezultat |
| e2e | `@AtfE2eTest` | artifact publicat + browser/Playwright | DOM, tabs, filtre, disclosure și randare observabilă |
| support | — | fixture-uri, locatori, loaders, flows și assertion helpers | nu are verdict independent și nu devine test implicit |

Compoziția plug-and-play urmează aceeași axă: un test declară stratul și scope-ul, suportul îi furnizează inputul, iar modulul verificat rămâne ownerul contractului. Testele E2E validează fluxul observabil; nu înlocuiesc testele unitare/componentă pentru fiecare combinație internă.

<a id="model-of-evolution-and-verification"></a>
<a id="model-de-evoluție-și-verificare"></a>
## Model de evoluție și verificare

ATF-ul se dezvoltă prin întărirea unei platforme existente, nu prin adăugarea unui test izolat și a unei abstracții paralele. Fiecare schimbare trebuie să poată fi urmărită de la contractul observat până la dovada produsă:

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Need[Cerință]
    Inspect["Cod live"]
    Layer[Strat minim]
    Change["Schimbare"]
    Verify["Dovadă"]
    Harden["Contract"]

    Need -->|clarifică| Inspect
    Inspect -->|alege| Layer
    Layer -->|delimitează| Change
    Change -->|produce| Verify
    Verify -->|gap real| Change
    Verify -->|confirmă| Harden
```

<details>
<summary><strong>Legendă — disciplină de evoluție</strong></summary>

- **inspectare live**: citim implementarea, POM-ul, testele și contractul
  documentat înainte să presupunem că un TODO mai este activ;
- **stratul minim**: alegem unit/component/integration/e2e în funcție de
  boundary-ul demonstrat, nu în funcție de cât de vizibil este testul;
- **schimbare minimă**: modificăm ownerul responsabil și nu duplicăm
  vocabulary, configuration, fixture-uri sau renderer logic în consumer;
- **verificare**: rulăm testul cel mai îngust care poate dovedi schimbarea,
  apoi verificăm artifactul dacă rezultatul este HTML/UI;
- **hardening**: promovăm soluția în contract reutilizabil doar după ce
  dovada rămâne stabilă și poate fi reluată fără contextul run-ului inițial.

Un test nou este util chiar și când nu adaugă funcționalitate de business: poate demonstra o limită reală a reporting-ului, a unui boundary sau a unei proiecții UI. În acest caz, testul devine dovadă pentru întărirea ATF-ului, nu un motiv pentru a păstra o clasă duplicată. Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Cod live | Inspectare live |
| Schimbare | Schimbare locală |
| Dovadă | Test + evidence |
| Contract | Contract stabil |
| confirmă | dovadă suficientă |

</details>

<a id="api-executive-sequence--report--audit"></a>
<a id="secvența-executivă-api--raport--audit"></a>
## Secvența executivă API → raport → audit

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px","actorFontSize":"15px","messageFontSize":"12px","noteFontSize":"12px"},"themeCSS":".actor { font-size: 15px !important; } .messageText, .labelText, .loopText, .noteText { font-size: 12px !important; }","sequence":{"actorFontSize":15,"messageFontSize":12,"noteFontSize":12,"width":120,"height":42,"actorMargin":40,"messageMargin":24,"mirrorActors":false,"wrap":true,"wrapPadding":6}}}%%
sequenceDiagram
    participant T as consumer test
    participant C as atf-core
    participant M as atf-mock
    participant V as atf-validation
    participant R as atf-reporting
    participant B as browser audit

    T->>C: setup typed + request intent
    C->>M: deterministic exchange
    M-->>C: response + provenance
    C->>V: response contract
    V-->>T: verdict + evidence
    T->>R: publică snapshot-ul semantic
    R-->>T: API/UI artifact
    T->>B: inspectează DOM real, taburile și disclosure-urile
    B-->>T: verified report + screenshot evidence
```

<details>
<summary><strong>Legendă — secvența API → raport → audit</strong></summary>

- consumerul compune setup-ul typed și intenția request-ului;
- `atf-core` execută contractul generic prin transportul ales;
- `atf-validation` transformă răspunsul în verdict și evidence;
- `atf-reporting` publică snapshot-ul semantic ca artifact API/UI;
- browserul verifică DOM-ul, tab-urile, disclosure-urile și evidence-ul vizibil;
- body-ul, header-ele, secțiunile, screenshot-urile, CSS-ul și tab-urile sunt
  definite în [ATF_Reporting_Contract.md](docs/ATF_Reporting_Contract.md) și validate de consumerul reporting, nu duplicate aici.

</details>

<a id="consistency-and-governance-changes"></a>
<a id="coerență-și-modificări-guvernate"></a>
## Coerență și modificări guvernate

Schimbările ATF urmează o decizie controlată, nu o editare izolată. README-urile ownerilor, testele și gate-urile rămân contracte stabile; feedback-ul se actualizează dinamic când apar dovezi, se închid ToDo-uri sau se schimbă gap-ul.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Request["Cerință"]
    Baseline["Baseline"]
    Owner["Responsabil"]
    Gate["Gate"]
    Evidence["Dovadă"]
    Review["Review"]
    Sync["Documentație"]
    Feedback["Feedback"]

    Request -->|definește| Baseline
    Baseline -->|identifică| Owner
    Owner -->|selectează| Gate
    Gate -->|declanșează| Evidence
    Evidence -->|confirmă| Review
    Review -->|promovează| Sync
    Gate -. drift / failure .-> Feedback
    Feedback -->|redeschide| Owner
```

<details>
<summary><strong>Legendă — ce protejează procesul</strong></summary>

- **Cerința explicită** stabilește ce este autorizat; nu deducem o
  refactorizare majoră dintr-un failure local și nu schimbăm un gate doar ca să obținem verde;
- **baseline-ul live** se citește înainte de editare: codul, POM-ul, testele,
  README-urile și feedback-ul curent au prioritate față de o copie veche sau un raport generat;
- **ownerul și boundary-ul** decid unde intră soluția: `atf-tests` apără
  reactorul, `atf-test-kit` clasifică layerele, iar modulele își păstrează contractele locale;
- **gate-ul existent** nu este material de refactorizare incidentală. Orice
  schimbare a unui README normativ sau a unui test-gate existent cere cerință explicită, aprobare explicită, motiv documentat și dovadă nouă pentru contractul schimbat;
- **feedback-ul activ** este registrul dinamic al lucrului: poate fi actualizat,
  restrâns, reorganizat sau închis când codul și testele confirmă progresul; nu devine însă contract permanent doar pentru că a fost notat acolo;
- **failure-ul** este semnal de analiză: se repară ownerul sau implementarea,
  nu se șterge, relaxează ori se maschează assertion-ul ca să dispară problema;
- **review-ul și sincronizarea** închid incrementul numai după testul relevant,
  artifactul nou când există UI/reporting și actualizarea selectivă a README-ului ownerului și a feedback-ului.

Detaliile despre staging, procese active, promovare și anti-undo sunt în [`ATF_Build_And_Execution_Safety.md`](docs/ATF_Build_And_Execution_Safety.md), nu se repetă în overview. Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Cerință | Cerință explicită |
| Baseline | Baseline live |
| Responsabil | Owner + boundary |
| Gate | Gate existent |
| Dovadă | Test + evidence |
| Review | Review + aprobare |
| Documentație | README + feedback |
| Feedback | Feedback activ |

</details>

<a id="module-and-contract-guides"></a>
<a id="aprofundare-pe-module-și-contracte"></a>
## Aprofundare pe module și contracte

Overview-ul fixează fluxul și ownership-ul; documentele de mai jos păstrează detaliile locale. Cititorul poate intra direct în ownerul care îl interesează, fără să parcurgă aceeași explicație în root și în fiecare modul; indexul documentației este în [`docs/README.md`](docs/README.md).

<details>
<summary><strong>Deschide harta README-urilor de modul</strong></summary>

| Zonă | Document owner | Întrebarea la care răspunde |
|---|---|---|
| contract transversal | [TestKit](atf-test-kit/README.md), [adnotări implementate](docs/ATF_Test_Infrastructure_Annotations.md) | cum declarăm nivelul, canalul, output-ul și setup-ul unui test? |
| kernel reutilizabil | [`atf-core/README.md`](atf-core/README.md) | ce modele, lifecycle și porturi sunt neutre? |
| transport determinist | [`atf-mock/README.md`](atf-mock/README.md) | cum obținem schimburi API reproducibile? |
| verdict semantic | [`atf-validation/README.md`](atf-validation/README.md) | cum se transformă un response într-un verdict? |
| diagnostic | [`atf-console/README.md`](atf-console/README.md) | cum ajung evenimentele neutre în consolă? |
| reporting standalone | [`atf-reporting/README.md`](atf-reporting/README.md) | cum se construiește artifactul fără module ATF? |
| browser runtime | [`atf-ui/README.md`](atf-ui/README.md) · [convenții pentru locatori](atf-ui/README.md#convenții-pentru-locatori-ui) | cum sunt controlate browserul și convențiile generice pentru locatori, fără logică de produs? |
| inspector read-only | [`atf-debug-ui/README.md`](atf-debug-ui/README.md) | cum investigăm un HTML deja generat? |
| reporting test harness | [`atf-reporting-tests/README.md`](atf-reporting-tests/README.md) | cum sunt verificate compoziția API/mock și randarea UI a reportingului? |
| consumer aplicație | [`atf-test-practice-shop/README.md`](atf-test-practice-shop/README.md) | cum folosește o aplicație reală infrastructura ATF? |
| consumer Automation Exercise | [`atf-test-auto-ex/README.md`](atf-test-auto-ex/README.md) | cum se compun UI E2E-uri separate folosind adnotările Test Kit? |
| guvernanță reactor | [`atf-tests/README.md`](atf-tests/README.md) | cine apără modulele și direcția dependențelor? |

Contractele transversale, regulile de documentație și protocolul de execuție sunt în lista de referințe normative de mai jos; nu se duplică în această hartă.

</details>

<a id="regulatory-references"></a>
<a id="referințe-normative"></a>
## Referințe normative

| Subiect | Document |
|---|---|
| arhitectură, module și dependențe | [`docs/ATF_Architecture.md`](docs/ATF_Architecture.md) |
| reporting, evidence și randare | [`docs/ATF_Reporting_Contract.md`](docs/ATF_Reporting_Contract.md) · [`docs/ATF_Reporting_Display_Contract.md`](docs/ATF_Reporting_Display_Contract.md) |
| build, staging și verificare MCP | [`docs/ATF_Build_And_Execution_Safety.md`](docs/ATF_Build_And_Execution_Safety.md) |
| reguli OOP, naming și layers | [`docs/README_Atf_BestPractices.md`](docs/README_Atf_BestPractices.md) |
| scrierea README-urilor și diagramelor | [`docs/README_Atf_DocumentationBestPractices.md`](docs/README_Atf_DocumentationBestPractices.md) |
| feedback activ, reconciliere live și criterii de închidere | [`docs/feedback/README.md`](docs/feedback/README.md) |

Root README-ul descrie sistemul de sus în jos. Nu păstrează lifecycle-ul intern, schema completă YAML, class contracts, CSS sau jurnalul unui run; acestea aparțin ownerului și sunt protejate de testele lui.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core ca bibliotecă — owner și deployment

Sursa Core și testele native rămân în acest reactor cu 12 module. [Contractul bibliotecii](docs/ATF_Core_Consumer.md) separă ownership-ul sursei și publicarea de acceptanța independentă a consumerilor.

<a id="reporting-library-and-audit-contracts"></a>
<a id="biblioteca-reporting-și-contractele-de-audit"></a>
## Biblioteca Reporting și contractele de audit

Acest proiect deține sursa Reporting și regresiile permanente mock, de contract și de browser. Contractele de mai jos descriu ownership-ul dovezilor și comportamentul artifactului.

| Subiect | Current owner contract |
|---|---|
| neutral ACTION/OBSERVE, failures and assertion ownership | [Reporting API](atf-reporting/README.md#neutral-ui-attribution-and-failure-ownership) |
| complete PNG, redacted inline evidence and preview 240 | [Inline audit](docs/ATF_Inline_Audit_Contract.md) |
| navigare incrementală, readiness la rece și deadline-uri originale | [Navigation](docs/ATF_Large_Report_Navigation.md) |
| nota curentă de verificare lângă pachetul producătorului | [Reținerea probelor](docs/ATF_Workspace_Synchronization.md#release-evidence-retention) |

Acceptanța publicării/randării bibliotecii este separată de o execuție business, device, broker sau ASR acustică nouă. Notele de release nu se stochează în documentația proiectului sau `lib` al consumerului.

<a id="atf-java--executive-overview"></a>
<a id="atf-java--prezentare-executivă"></a>
<a id="workspace-connections"></a>
<a id="legături-între-workspace-uri"></a>
## Legături între workspace-uri

[Indexul workspace-urilor](docs/workspaces/README.md) trimite producătorii și consumerii bibliotecilor la propria documentație; [mentenanța bibliotecilor](lib/README.md) descrie limita comună de publicare.
