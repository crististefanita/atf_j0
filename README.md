<a id="atf-java--modular-testing-and-auditable-results"></a>
<a id="atf--platformă-modulară-pentru-testare-și-rezultate-verificabile"></a>
# ATF — platformă modulară pentru testare și rezultate verificabile

ATF Java este un framework Java 21/Maven pentru testare API și browser, cu rapoarte Extent/fallback auditabile. J0 deține șapte biblioteci reutilizabile, testele lor și integrările de referință Shop/AutoEx.

`Execuție → validare → colectare dovezi → publicare → inspecție`

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

[Regulile workspace-ului](docs/execution/ATF_Workspace_Rules.md) definesc ownership-ul surselor, feedback-ul și execuția izolată.

Configurația comună este în [config/atf.yaml](config/atf.yaml); rulările directe din IntelliJ o descoperă din directorul reactorului sau al modulului.

Reactorul cu 13 module separă execuția, verdictele, publicarea și verificarea:

| Arie | Module | Responsabilitate |
|---|---|---|
| Fundație | `atf-test-kit`, `atf-core` | Declarații de test, modele neutre, lifecycle și porturi de transport |
| Execuție și verdict | `atf-mock`, `atf-validation`, `atf-console` | Schimburi deterministe, verificări semantice și diagnostic |
| Rapoarte și suport browser | `atf-reporting`, `atf-ui`, `atf-debug-ui` | Artifacte HTML, acțiuni browser și inspecție read-only |
| Integrări de referință | `atf-reporting-tests`, `atf-test-practice-shop`, `atf-test-auto-ex` | Verificarea Reporting și parcursuri deținute de aplicații |
| Guvernanță | `atf-tests` | Graful reactorului, granițele surselor și documentația |

<a id="technology-stack"></a>
<a id="tehnologii-folosite"></a>
<details>
<summary><strong>Tehnologii — runtime, raportare și verificare</strong></summary>

| Tehnologie | Rol în ATF | Owner sau declarație |
|---|---|---|
| Java 21 | Contracte tipizate, transport HTTP și servire loopback | [Core](atf-core/pom.xml), [Debug UI](atf-debug-ui/pom.xml) |
| Maven | Build reactor, teste și împachetare JAR/POM | [POM rădăcină](pom.xml) |
| JUnit 5 / JUnit Platform | Teste, suite și extensii de audit | [Test Kit](atf-test-kit/pom.xml), [guvernanță](atf-tests/pom.xml) |
| Jackson · JSON/YAML | Configurare și date structurate | [Core](atf-core/pom.xml), [Reporting](atf-reporting/pom.xml) |
| ExtentReports · Spark | Randarea HTML Extent | [Reporting](atf-reporting/pom.xml) |
| FreeMarker | Personalizarea șabloanelor Spark | [Reporting](atf-reporting/pom.xml) |
| Jsoup | Inspecție HTML statică și contracte de raport | [Reporting](atf-reporting/pom.xml) |
| HTML / CSS / JavaScript | Vederi, tabele și vizualizatoare de dovezi în raport | [Resurse Reporting](atf-reporting/src/main/resources/atf/reporting) |
| Playwright for Java | Acțiuni browser, capturi și verificarea rapoartelor randate | [UI](atf-ui/pom.xml), [Reporting Tests](atf-reporting-tests/pom.xml) |
| Markdown / Mermaid | Ghiduri, diagrame de arhitectură și legende | [Standardul documentației](docs/practices/README_Atf_DocumentationBestPractices.md) |
| Node.js | Verificarea edițiilor documentației și teste de regresie | [Comparator](atf-tests/tools/documentation-editions.mjs), [teste](atf-tests/tools/documentation-editions.test.mjs) |

Reporting randează dovezile primite; integrarea UI și verificările browser folosesc Playwright. POM-urile indicate declară versiunile și scope-urile dependențelor.

</details>

<a id="verify"></a>
<a id="verificare"></a>
## Verificare

Cu JDK 21 și Maven, pregătește un checkout TMP propriu conform [protocolului de execuție sigură](docs/execution/ATF_Build_And_Execution_Safety.md). Începe cu guvernanța reactorului, apoi selectează testele modulului relevant:

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -pl atf-tests -am test '-Dtest=WholeAtfGovernanceSuiteTest' '-Dsurefire.failIfNoSpecifiedTests=false'
```

Guvernanța verifică regulile proiectului; execuția aplicației și acceptanța raportului randat necesită propriile teste.

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## Diagramă de bază

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Consumatori]
    Contract[Contract test]
    Runtime[Runtime]
    Verdict[Verdict]
    Reporting[Reporting]
    Artifact[Artifact HTML]
    Audit[Audit browser]
    Governance[Guvernanță]
    Consumers -->|declară| Contract
    Contract -->|configurează| Runtime
    Runtime -->|furnizează| Reporting
    Runtime -->|alimentează| Verdict
    Verdict -->|furnizează| Reporting
    Reporting -->|publică| Artifact
    Artifact -->|expune| Audit
    Governance -. protejează .-> Contract
    Governance -. protejează .-> Reporting
```

<details>
<summary><strong>Legendă — execuție, dovezi și inspecție</strong></summary>

- **Consumatori și contract:** testul declară intenția, configurarea, fixture-urile și nivelul.
- **Runtime și verdict:** transportul întoarce observații; validarea compusă de consumator produce verdicte și diagnostic.
- **Reporting și artifact:** dovezile primite devin HTML/CSS/JavaScript inspectabil în Extent sau fallback.
- **Audit și guvernanță:** testele browser verifică DOM, tabele, filtre și randare; controalele de arhitectură protejează granițele dependențelor.

</details>

<a id="module-map"></a>
<a id="harta-modulelor"></a>
## Harta modulelor

Vederea de consum arată compunerea aplicațiilor; vederea de verificare separă infrastructura de teste Reporting de guvernanța reactorului. Săgețile descriu aceste roluri; [arhitectura](docs/architecture/ATF_Architecture.md) și POM-urile definesc dependențele.

<a id="consumption"></a>
<a id="consum"></a>
### Consum

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Consumers[Shop + AutoEx]
    Reporting[Reporting]
    Platform[Platformă comună]
    Consumers -->|consumă| Reporting
    Consumers -.->|reutilizează| Platform
```

<details>
<summary><strong>Legendă — consumatori și module comune</strong></summary>

- **Consumatori:** Shop și AutoEx își păstrează configurarea, selectorii, rezultatele așteptate și parcursurile.
- **Reporting:** biblioteca comună `atf-reporting` publică dovezile furnizate de ei.
- **Platformă:** celelalte șapte module comune oferă contracte și mecanisme reutilizabile.

</details>

<a id="verification-and-governance"></a>
<a id="verificare-și-guvernanță"></a>
### Verificare și guvernanță

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    ReportingTests[Teste Reporting]
    Governance[Guvernanță]
    Reporting[Reporting]
    Platform[Platformă comună]
    Reactor[Reactor]
    ReportingTests -->|verifică| Reporting
    ReportingTests -.->|testează| Platform
    Governance -.->|protejează| Reactor
```

<details>
<summary><strong>Legendă — responsabilități, granițe și verificare</strong></summary>

`atf-reporting-tests` verifică Reporting și consumă modulele comune numai în scope `test`. `atf-tests` protejează toate cele 13 module. Tabelul indică responsabilitatea, granița și nivelurile reprezentative de verificare ale fiecărui owner.

| Modul | Deține | Graniță | Verificări reprezentative |
|---|---|---|---|
| `atf-test-kit` | Adnotări, rezolvitori neutri și guards | Consumatorul deține execuția și fixture-urile de business | Unit / arhitectură |
| `atf-core` | Modele cerere/răspuns, lifecycle, transport și porturi | Fără HTML, Extent sau servicii de business | Unit |
| `atf-governance-kit` | Algoritmi portabili de documentație și surse | Politica produsului și wrapper-ele rămân locale | Unit / componentă binară |
| `atf-mock` | Transport fals și catalog determinist de rute | Fără HTTP live sau verdicte de business | Componentă |
| `atf-validation` | Contracte de răspuns, verdicte și dovezi | Fără transport sau HTML | Unit / componentă |
| `atf-console` | Diagnostic și formatare | Fără UI de raport sau transport | Unit |
| `atf-reporting` | Document semantic, renderer, resurse și artifact | Independent de runtime-ul ATF, Mock și modulele browser | Unit / componentă standalone |
| `atf-ui` | Sesiuni Playwright și politici browser | Consumatorul deține page objects de produs | Componentă |
| `atf-debug-ui` | Servirea read-only a HTML-ului generat | Nu generează și nu modifică rapoarte | Componentă |
| `atf-reporting-tests` | Compoziție Reporting, fixture-uri și verificări de randare | Harness de test, nu runtime de producție sau aplicație live | Componentă / integrare / E2E |
| `atf-test-practice-shop` | Configurare, pagini și parcursuri Practice Shop | Scope-ul aplicației | Componentă / E2E |
| `atf-test-auto-ex` | Configurare, pagini și parcursuri Automation Exercise | Independent de Shop | Componentă / E2E |
| `atf-tests` | Graful reactorului și controalele de graniță | Fără YAML de aplicație, pagini sau fluxuri de cumpărare | Componentă / arhitectură |

</details>

<a id="test-layer-map"></a>
<a id="harta-straturilor-de-test"></a>
## Harta straturilor de test

Adnotarea Test Kit declară nivelul; numele folderului nu îl stabilește. Nivelul, canalul și politica dovezilor sunt alegeri separate pentru testele API, UI și Reporting.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Question[Întrebare]
    Layer[Adnotare]
    Scope[Graniță]
    Proof[Dovadă]
    Question -->|selectează| Layer
    Layer -->|declară| Scope
    Scope -->|produce| Proof
```

<details>
<summary><strong>Legendă — alegerea nivelului minim suficient</strong></summary>

Întrebarea testului determină adnotarea și granița controlată; dovezile trebuie să demonstreze contractul respectiv. Suportul oferă date, locatori, fixture-uri, fluxuri și helpers de aserțiuni fără un verdict de test independent.

| Nivel | Adnotare | Graniță controlată | Dovadă necesară |
|---|---|---|---|
| Unit | `@AtfUnitTest` | Regulă pură, model, markup, CSS/JS sau resursă | Comportament determinist fără graniță externă |
| Componentă | `@AtfComponentTest` | Renderer, loader, auditor, locator sau fixture | Contractul componentei și dovezile rezultate |
| Integrare | `@AtfIntegrationTest` | Module care colaborează și transport/mock | Compoziția și artifactul rezultat |
| E2E | `@AtfE2eTest` | Flux observabil complet; auditul raportului folosește browser | Rezultatul parcursului sau DOM, taburi, filtre și expandări randate |
| Suport | — | Date și helpers reutilizabili | Contribuie la teste; nu este un nivel executabil |

Același raport poate avea verificări unitare de resurse, contracte de componentă și verificări E2E în browser. Acoperirea E2E completează combinațiile interne unit/componentă.

</details>

<a id="model-of-evolution-and-verification"></a>
<a id="model-de-evoluție-și-verificare"></a>
## Model de evoluție și verificare

Întărește ownerul existent și păstrează o cale reproductibilă de la cerință la dovadă.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Need[Cerință]
    Inspect[Cod live]
    Layer[Nivel minim]
    Change[Modificare]
    Verify[Dovadă]
    Harden[Contract]
    Need -->|ghidează| Inspect
    Inspect -->|selectează| Layer
    Layer -->|delimitează| Change
    Change -->|produce| Verify
    Verify -->|arată gap| Change
    Verify -->|confirmă| Harden
```

<details>
<summary><strong>Legendă — de la inspecția live la contract stabil</strong></summary>

- **Cod live:** inspectează implementarea, POM-urile, testele și documentația înainte să consideri un ToDo activ.
- **Nivel și modificare minime:** modifică ownerul responsabil; reutilizează vocabularul, configurarea, fixture-urile și logica rendererului.
- **Dovadă:** rulează testul minim suficient și inspectează HTML/UI când este produs. Un gap real revine la owner.
- **Contract:** promovează comportamentul stabil și reproductibil după dovezi suficiente.

O regresie poate întări o graniță sau proiecția raportului fără funcționalitate nouă de business; fixture-ul rămâne la owner.

</details>

<a id="api-executive-sequence--report--audit"></a>
<a id="secvența-executivă-api--raport--audit"></a>
## Execuție API → raport → audit

Această compoziție controlată folosește Mock; parcursurile live își selectează transportul. Consumatorul compune execuția, validarea și publicarea.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px","actorFontSize":"15px","messageFontSize":"12px","noteFontSize":"12px"},"themeCSS":".actor { font-size: 15px !important; } .messageText, .labelText, .loopText, .noteText { font-size: 12px !important; }","sequence":{"actorFontSize":15,"messageFontSize":12,"noteFontSize":12,"width":120,"height":42,"actorMargin":40,"messageMargin":24,"mirrorActors":false,"wrap":true,"wrapPadding":6}}}%%
sequenceDiagram
    participant T as Test consumator
    participant C as atf-core
    participant M as atf-mock
    participant V as atf-validation
    participant R as atf-reporting
    participant B as Audit browser
    T->>C: Cerere tipizată + setup
    C->>M: Schimb determinist
    M-->>C: Răspuns + proveniență
    C-->>T: Rezultat execuție
    T->>V: Răspuns + așteptări
    V-->>T: Verdict + dovezi
    T->>R: Publică snapshot semantic
    R-->>T: HTML Extent/fallback
    T->>B: Inspectează DOM, tabele și expandări
    B-->>T: Verdict randare + capturi
```

<details>
<summary><strong>Legendă — execuție API, raport și audit</strong></summary>

- Testul furnizează setup tipizat, intenția cererii și rezultatele așteptate.
- Core execută transportul selectat; Mock întoarce un răspuns determinist și proveniența.
- Validation întoarce verdict și dovezi consumatorului; Core nu îl invocă.
- Reporting randează snapshot-ul semantic primit. Acceptanța browser verifică DOM-ul, tabelele, filtrele, expandările și capturile rezultate.
- Body-uri, headere, secțiuni, capturi, CSS și tabele urmează [contractul Reporting](docs/reporting/ATF_Reporting_Contract.md); harness-ul Reporting le verifică randarea.

</details>

<a id="consistency-and-governance-changes"></a>
<a id="coerență-și-modificări-guvernate"></a>
## Coerență și modificări guvernate

README-urile ownerilor și controalele de guvernanță definesc contractele stabile. Feedback-ul urmărește lacunele rămase și se schimbă odată cu dovezile live.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-28px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":24}}}%%
flowchart LR
    Request[Cerință]
    Baseline[Baseline]
    Owner[Owner]
    Gate[Control]
    Evidence[Dovadă]
    Review[Revizie]
    Sync[Documentație]
    Feedback[Feedback]
    Request -->|definește| Baseline
    Baseline -->|identifică| Owner
    Owner -->|selectează| Gate
    Gate -->|produce| Evidence
    Evidence -->|informează| Review
    Review -->|promovează| Sync
    Gate -. drift / eșec .-> Feedback
    Feedback -->|redeschide| Owner
```

<details>
<summary><strong>Legendă — modificări controlate și reconciliere</strong></summary>

- **Cerință și baseline:** stabilește scope-ul autorizat din codul live, POM-uri, teste, README-uri și feedback.
- **Owner și control:** păstrează granițele modulelor. Modificarea unui document normativ sau a unui test de guvernanță existent necesită cerință explicită, aprobare, motiv și dovezi noi.
- **Eșec și feedback:** investighează lacuna; păstrează aserțiunile intacte. Actualizează, restrânge sau închide feedback-ul numai când codul și testele justifică asta; regulile stabile aparțin documentației ownerului.
- **Revizie și documentație:** verifică modificarea, inspectează noile dovezi HTML/UI când este cazul, apoi reconciliază documentația ownerului și feedback-ul înaintea promovării selective.

[Protocolul de execuție](docs/execution/ATF_Build_And_Execution_Safety.md) deține staging-ul, protejarea proceselor active și verificările de drift.

</details>

<a id="module-and-contract-guides"></a>
<a id="aprofundare-pe-module-și-contracte"></a>
## Aprofundare pe module și contracte

Folosește README-ul ownerului pentru API și detalii de execuție; [indexul documentației](docs/README.md) direcționează subiectele transversale.

<details>
<summary><strong>Ghiduri de module — alege contractul</strong></summary>

| Arie | Document owner | Întrebarea cititorului |
|---|---|---|
| Declarații de test | [Test Kit](atf-test-kit/README.md), [adnotări](docs/execution/ATF_Test_Infrastructure_Annotations.md) | Cum declarăm nivelul, canalul, output-ul și setup-ul? |
| Fundație | [Core](atf-core/README.md) | Ce modele, lifecycle și porturi sunt neutre? |
| Transport determinist | [Mock](atf-mock/README.md) | Cum reproducem schimburile API? |
| Verdict semantic | [Validation](atf-validation/README.md) | Cum verificăm un răspuns? |
| Diagnostic | [Console](atf-console/README.md) | Cum formatăm evenimentele neutre? |
| Rapoarte standalone | [Reporting](atf-reporting/README.md) | Cum publicăm HTML fără alte module ATF? |
| Runtime browser | [UI](atf-ui/README.md), [locatori](atf-ui/README.md#convenții-pentru-locatori-ui) | Cum controlăm sesiunile și selectorii fără logică de produs? |
| Inspecție read-only | [Debug UI](atf-debug-ui/README.md) | Cum inspectăm un raport HTML existent? |
| Harness Reporting | [Reporting Tests](atf-reporting-tests/README.md) | Cum verificăm compoziția API/mock și randarea browser? |
| Consumator Shop | [Practice Shop](atf-test-practice-shop/README.md) | Cum compune o aplicație infrastructura ATF? |
| Consumator AutoEx | [Automation Exercise](atf-test-auto-ex/README.md) | Cum compunem parcursuri UI E2E cu Test Kit? |
| Guvernanța reactorului | [Guvernanță](atf-tests/README.md) | Ce protejează granițele modulelor și dependențelor? |

</details>

<a id="regulatory-references"></a>
<a id="referințe-normative"></a>
## Referințe normative

| Subiect | Owner |
|---|---|
| Arhitectură și dependențe | [Arhitectură](docs/architecture/ATF_Architecture.md) |
| Raportare, dovezi și randare | [Contract Reporting](docs/reporting/ATF_Reporting_Contract.md), [contract de afișare](docs/reporting/ATF_Reporting_Display_Contract.md) |
| Build, staging și inspecție MCP | [Execuție sigură](docs/execution/ATF_Build_And_Execution_Safety.md) |
| OOP, nume și niveluri de test | [Bune practici](docs/practices/README_Atf_BestPractices.md) |
| README-uri și diagrame | [Standardul documentației](docs/practices/README_Atf_DocumentationBestPractices.md) |
| Lacune active și criterii de închidere | [Feedback](docs/feedback/README.md) |

Lifecycle-ul intern, schemele YAML complete, contractele claselor, CSS-ul și dovezile rulărilor rămân la ownerii lor.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core ca bibliotecă — owner și deployment

Sursele Core și testele native rămân în J0. [Contractul consumatorilor](docs/architecture/ATF_Core_Consumer.md) separă publicarea de acceptanța independentă a fiecărui consumator.

<a id="reporting-library-and-audit-contracts"></a>
<a id="biblioteca-reporting-și-contractele-de-audit"></a>
## Biblioteca Reporting și contractele de audit

J0 deține sursele Reporting și regresiile permanente mock, de contract și browser.

| Subiect | Contract owner |
|---|---|
| ACTION/OBSERVE neutre, eșecuri și aserțiuni | [API Reporting](atf-reporting/README.md#neutral-ui-attribution-and-failure-ownership) |
| PNG-uri complete, dovezi inline redactate și previzualizări de 240 de caractere | [Audit inline](docs/reporting/ATF_Inline_Audit_Contract.md) |
| Navigare incrementală, readiness la rece și termenele originale | [Navigare](docs/reporting/ATF_Large_Report_Navigation.md) |
| Ultima notă de verificare lângă pachetul producătorului | [Păstrarea dovezilor](docs/execution/ATF_Workspace_Synchronization.md#release-evidence-retention) |

Acceptanța bibliotecii nu demonstrează o execuție nouă de business, dispozitiv, broker sau ASR acustic. Notele de release rămân lângă pachet, în afara documentației proiectului și a folderului `lib` din consumatori.

## Guvernanță reutilizabilă

[Contractul bibliotecii](docs/governance/ATF_Governance_Library.md) și [ghidul de integrare](lib/README.Governance.md) separă regulile comune de politicile locale. Wrapper-ele JUnit ale proiectului păstrează selecția, fixture-urile negative și cerințele suplimentare.

<a id="atf-java--executive-overview"></a>
<a id="atf-java--prezentare-executivă"></a>
<a id="workspace-connections"></a>
<a id="legături-între-workspace-uri"></a>
## Legături între workspace-uri

[Harta workspace-urilor](docs/execution/ATF_Workspace_Synchronization.md#workspace-map) indică documentația fiecărui proiect.
[Mentenanța bibliotecilor](lib/README.md) stabilește responsabilitățile pentru publicare și feedback.
