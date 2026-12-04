<a id="atf-tests--whole-reactor-governance"></a>
<a id="atf-tests--guvernanță-whole-reactor"></a>
# ATF Tests — guvernanță whole-reactor

`atf-tests` protejează întregul reactor J0: granițe Maven/surse, arhitectură, convenții de test și documentație. Testele aplicațiilor, selectorii, paginile și fluxurile rămân la ownerii lor.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

**Trasee rapide:** [Whole-ATF](#suita-whole-atf-și-reziduul-de-compatibilitate) · [Mentenanță J0/J1](#mentenanța-perechii-j0j1) · [Rădăcini Java](#inventarul-comun-al-surselor-java) · [Controale Git](#guvernanța-schimbării-testelor) · [Gate-uri și limite](#verificare-rapidă)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Root["POM"] -->|alimentează| Governance["Guvernanță"]
    Governance -->|verifică| Checks["Guard-uri"]
    Governance -.->|protejează| Consumers["Consumeri"]
    Consumers -->|folosesc| Libraries["Librării ATF"]
```

<details>
<summary><strong>Legendă — ce guvernează atf-tests</strong></summary>

- POM-ul rădăcină și graful modulelor alimentează controalele whole-reactor de arhitectură, scope și siguranță runtime.
- Protecția punctată verifică granițele consumatorilor fără să preia testele aplicațiilor sau compoziția Reporting.
- Consumatorii declară dependențe explicite de biblioteci; guvernanța verifică aceste relații.

</details>

| Responsabilitate | Responsabil | Excludere explicită |
|---|---|---|
| reactor, POM și dependency direction | `atf-tests` | nu modifică production code |
| source/package ownership și module placement | `ArchitectureModuleBoundaryTest`, `ArchitectureOwnershipBoundaryTest` | nu deține selectorii unei aplicații |
| documentație relocabilă și surse coerente | `governance.documentation.*`, `AtfSourceReadabilityGovernanceTest` | nu validează conținutul unui singur consumer |
| limba sursei scrise de dezvoltatori | `SourceLanguageGovernanceTest` cu scannerul din Test Kit-ul deținut de J0 | guard lexical Java/MJS pentru identificatori, comentarii și diagnostice recunoscute; textele localizate rămân date |
| ownership de constante și coeziune de package | `ConstantsOwnershipGovernanceTest`, `AtfPackageCohesionGovernanceTest` | maximum 8 clase/pachet în producție și în source-set-urile de test ale tuturor modulelor din reactor; excepțiile trebuie să fie explicite |
| Practice Shop purchase journey | `atf-test-practice-shop` | nu se copiază aici |
| reporting contract/API/UI composition | `atf-reporting-tests` | nu se mută în governance |

<a id="choose-the-gate-for-the-change"></a>
<a id="alege-gate-ul-după-schimbare"></a>
## Alege gate-ul după schimbare

| Schimbare | Intrare | Ce confirmă |
|---|---|---|
| README, hartă sau feedback | [documentație](#documente-și-responsabilități) | link, structură, diagramă, proză și afirmațiile factuale implementate de guard |
| test protejat modificat | [control Git](#guvernanța-schimbării-testelor) | un owner eligibil per path și bază; fără relaxarea oracolului |
| dependență, package ori source-set | [whole-ATF](#suita-whole-atf-și-reziduul-de-compatibilitate) | boundary-ul executabil al reactorului |
| rezultat business sau randare | testul modulului owner | comportamentul efectiv, suplimentar față de guvernanță |

Un gate structural verde certifică regulile pe care le implementează. Fidelitatea unei propoziții, verdictul unui raport și rezultatul aplicației cer și proba ownerului; comenzile `proof` din YAML se execută separat.

Pentru IntelliJ și Maven folosește același [staging cu Git real](../docs/execution/ATF_Build_And_Execution_Safety.md#staging-pentru-guvernanța-schimbării-testelor). Harta de [rădăcini Java](#inventarul-comun-al-surselor-java) explică layout-urile consumerilor înaintea oricărei mutări de teste.

<a id="maintenance-of-the-j0--j1-pair"></a>
<a id="mentenanța-perechii-j0j1"></a>
## Mentenanța perechii J0/J1

`AtfWorkspaceMaintenanceSuite` combină guvernanța întregului reactor cu acceptanța read-only sursă/binar J0/J1. Feedback-ul ownerului păstrează criteriul comportamental; trecerea controalelor structurale nu îl închide automat.

| Poartă | Verifică | Granița acceptanței |
|---|---|---|
| `WholeAtfGovernanceSuiteTest` | Arhitectură, niveluri, build și toate documentele J0 | Dovada comportamentală rămâne la owner |
| `AtfMaintenanceWorkspacePairGovernanceTest` | Ownership sursă/binar, șase perechi JAR/POM și catalogul local al bibliotecilor | Verifică numai workspace-urile declarate |
| `AtfWorkspaceMaintenanceSuite` | Ambele controale de mai sus | Nu înlocuiește acceptanța nativă a consumatorului |

`ATF_MAINTENANCE_J0` și `ATF_MAINTENANCE_J1` trebuie să indice checkout-uri verificate cu rădăcini absolute explicite. Rădăcinile absente/relative sunt refuzate; suita nu descoperă vecini și nu modifică workspace-uri.

```powershell
if (-not $env:ATF_MAINTENANCE_J0 -or -not $env:ATF_MAINTENANCE_J1) { throw 'Set both workspace root variables first.' }
$atfJ0Root = (Resolve-Path $env:ATF_MAINTENANCE_J0).Path
$atfJ1Root = (Resolve-Path $env:ATF_MAINTENANCE_J1).Path
mvn -B -pl atf-tests -am "-Dtest=AtfWorkspaceMaintenanceSuite" `
  "-Datf.maintenance.j0=$atfJ0Root" `
  "-Datf.maintenance.j1=$atfJ1Root" `
  "-Dsurefire.failIfNoSpecifiedTests=false" test
```

`AtfMaintenanceWorkspacePairSuite` selectează numai controlul perechii. Un contract binar modificat necesită suplimentar suitele native ale consumatorului. Vezi [protocolul workspace-ului](../docs/execution/ATF_Workspace_Synchronization.md#protocolul-fiecărui-increment).

<a id="government-of-source-or-binary-deployment"></a>
<a id="guvernanța-deployment-ului-sursă-sau-binar"></a>
## Guvernanța deployment-ului sursă sau binar

| Deployment | Module live | Cu harness Reporting în TMP |
|---|---:|---:|
| sursă canonică | 13 | inclus |
| trasee binare, implicite | 10 | 11 |
| binar foundation, explicit | 8 | 9 |

Un modul declarat lipsă este eroare; profilele nu sunt deduse din directoare.

`WholeAtfGovernanceSuiteTest` păstrează aceeași selecție explicită în J1 și în producător. [Pachetul deployment](src/test/java/atf/api/tests/governance/distribution/README.md) selectează dovada după declarația Maven, fără a deduce excepții din fișiere lipsă.

| Regulă | Reporting sursă | Reporting binar |
|---|---|---|
| reactor | catalogul canonic de 13 module, cu POM-uri existente | 10 module, versiune explicită și JAR/POM direct în `lib`; gate-ul extern poate adăuga explicit Reporting Tests în TMP, cu 11 module. Sursa shadow și harness-ul nedeclarat sunt refuzate. |
| documentație | README Reporting | atlas JAR și ghidul consumerului; aceleași controale de structură/link/proză |
| ownership | fișierul Java exact și interdicțiile de package | clasa exactă din JAR și absența duplicatelor interzise |
| independență | importuri sursă și POM standalone | POM fără parent/dependențe ATF și referințe de bytecode prin JDK `jdeps` |
| identitate | modul sursă local | versiune, JAR/POM, proveniență unică, POM embedded și hash-ul CodeSource-ului |
| test layer | sursele native și adnotările lor | catalog native inclus în proveniență; fără a-l prezenta drept execuție locală a sursei |

Modul șters, coordonată absentă/greșită, artifact alterat și dependență ascunsă au controale negative. Mutantul factual funcționează pentru 8/9/10/11/12/13 module; asta nu autorizează un reactor cu module eliminate din catalog.

Controlul Git folosește baza reală de review a fiecărui proiect. Sincronizarea surselor comune nu copiază `.git`, POM-ul reactorului, JAR-ul sau controale cu baza celuilalt proiect; eligibilitatea se verifică distinct.

<a id="whole-atf-suite-and-compatibility-residue"></a>
<a id="suita-whole-atf-și-reziduul-de-compatibilitate"></a>
## Suita whole-ATF și reziduul de compatibilitate

[`ReportUiActionAdapters`](src/test/java/atf/ui/tests/support/reporting/ReportUiActionAdapters.java) este suport de compatibilitate în source-set-ul de test, nu test executabil sau cod de producție. Prezența lui nu transferă ownership-ul testelor UI ori al reportingului către `atf-tests`; `ArchitectureOwnershipBoundaryTest` protejează această limită.

```text
src/test/java/atf/api/tests/governance/
├── changes/                    change-control, diferență Git și probe negative
├── console/                    default-uri și composition root-uri UI/API
├── consumers/                  graph-ul surselor și arhitectura modulelor consumer
├── distribution/               deployment sursă/binar și ownership-ul harness-ului
├── documentation/              structură, stil, proză, diagrame și linkuri
├── layers/                     clasificare și acoperirea suitelor consumer
├── maintenance/
│   ├── AtfMaintenanceWorkspacePairGovernanceTest.java
│   ├── AtfMaintenanceWorkspacePairSuite.java
│   ├── AtfMaintenanceProcessDocumentationGovernanceTest.java
│   └── AtfWorkspaceMaintenanceSuite.java
├── ArchitectureModuleBoundaryTest.java
├── ArchitectureOwnershipBoundaryTest.java
├── AtfGovernanceRules.java
├── AtfGovernanceTestSupport.java
├── AtfPackageCohesionGovernanceTest.java
├── AtfSourceReadabilityGovernanceTest.java
├── SourceLanguageGovernanceTest.java
├── ConstantsOwnershipGovernanceTest.java
└── WholeAtfGovernanceSuiteTest.java
```

`WholeAtfGovernanceSuiteTest` este entry point-ul explicit pentru verificarea întregului reactor. El grupează verificările fără să mute responsabilitatea testelor de reporting în acest modul:

- `ArchitectureModuleBoundaryTest` — reactor, POM, direcția dependențelor,
  importuri interzise, output de proces, stare statică și eliminarea `atf-execution`;
- `ArchitectureOwnershipBoundaryTest` — placement-ul modulelor, package roots,
  ownership-ul reporting/UI și absența duplicărilor;
- `AtfPackageCohesionGovernanceTest` — coeziunea package-urilor de producție
  guvernate și a source-set-urilor de test din fiecare modul al reactorului, inclusiv `atf-test-practice-shop`, `atf-test-kit` și `atf-reporting-tests`; pragul este de maximum opt clase, iar diagnosticul identifică modulul, package-ul și clasele concrete pentru orice hotspot nou sau excepție stale;
- `AtfSourceReadabilityGovernanceTest` — importuri duplicate în sursele Maven main/test și invocații ATF complet calificate în reporting tests; comentariile și literalii sunt excluși lexical;
- `SourceLanguageGovernanceTest` — aplică scannerul comun din Test Kit tuturor rădăcinilor Java declarate și `atf-tests/tools/*.mjs`; verifică diagnosticul fișier/linie/construcție și păstrează valorile localizate din fixture-uri în afara verdictului;
- `layers.AtfTestLayerArchitectureTest` — inventariază rădăcinile `sourceDirectory` și `testSourceDirectory` din POM (cu default Maven), apoi verifică nivelul fiecărei clase executabile; fixture-urile imbricate nu schimbă nivelul clasei exterioare;
- `layers.ConsumerSuiteCoverageGovernanceTest` — exact trei suite principale per consumer, fără clase omise, selecții suprapuse sau amestec local/E2E/API live; citește declarația ownerului și selectorii executabili, fără comentarii ori fixture-uri nested promovate la gate. Probează și scope-ul explicit al rapoartelor componentelor;
- `consumers.ConsumerModuleArchitectureGovernanceTest` și `ConsumerAuditSourceGraphTest` — resolver comun de adnotări pentru audit/layer, alias-uri, moștenire și helperi importați; comentariile, literalii și fixture-urile nested nu exclud ownerul executabil. Analiza sursei nu înlocuiește proba launcher/raport;
- `ConstantsOwnershipGovernanceTest` — vocabularul de protocol, rute și
  boundary-ul reporting standalone;
- `governance.documentation.DynamicPathDocumentationArchitectureTest` — documentație
  relocabilă, fără căi de mașină sau nume de artifact generate concret;
- `governance.documentation.DocumentationReadmeStructureGovernanceTest` — un titlu, orientare asupra proiectului local, `<details>` echilibrate și linkuri rezolvabile; catalogul workspace-urilor aparține indexului dedicat, legat o singură dată din ultima secțiune a rădăcinii.
- `governance.documentation.DocumentationStyleGovernanceTest` — stil semantic ATF:
  fence-uri tipizate, headings fără salturi, bullets `-` și fără font/CSS/HTML prezentational în README-uri și în documentul arhitectural canonic;
- `governance.documentation.DocumentationProseGovernanceTest` — limitează proza
  rapid scan la cel mult trei propoziții pe paragraf și două paragrafe dense consecutive; responsabilitățile, limitele și relațiile dense trebuie mutate în bullets, tabele, diagrame sau `<details>`;
- `governance.documentation.DocumentationTargetGovernanceTest` — exemplu
  plug-and-play cu `@DocumentationTarget("atf-test-practice-shop/README.md")`; aceeași clasă poate valida orice README prin toate modulele de documentație;
- `governance.documentation.DocumentationDiagramGovernanceTest` — orientare `LR`,
  legendă imediată, fence-uri echilibrate și relații etichetate în README-urile non-root;
- `governance.documentation.DocumentationGovernanceSupport` — vocabular comun pentru
  diagnostice: cod, fișier, linie, regulă și remediere. Nu ascunde excepții și nu transformă un feedback în „pass”.

Fiecare abatere de documentație trebuie să indice dinamic: ce fișier și linie au fost găsite, ce regulă este încălcată și ce modificare minimă o poate remedia. Un README poate rămâne intenționat roșu în timpul reconcilierii; suita trebuie să facă gap-ul reproductibil, nu să-l îngroape într-o excepție.

Testele de guvernanță sunt contract protejat: nu se modifică, dezactivează sau relaxează pentru a transforma un README roșu în pass. Se schimbă numai pe baza unui feedback direct care modifică regula, ownerul, criteriul sau dovada cerută; în caz contrar se repară documentul țintă.

Pentru o verificare punctuală, se schimbă doar valoarea adnotării:

```java
@DocumentationTarget("atf-reporting/README.md")
class ReportingReadmeGovernanceTest {
}
```

Testul țintit apelează aceleași validatoare ca suita whole-ATF: structură, stil, proză, diagrame, relocatabilitate și nume de artifacte.

Declarația repeatable `DocumentationTarget` aparține `atf.testkit.documentation`; lista țintelor și validatorii rămân aici. [Contractul adnotărilor](../docs/execution/ATF_Test_Infrastructure_Annotations.md) explică ownership-ul și limitele de compoziție.

Astfel, `atf-reporting-tests` nu mai deține verificări care inspectează întregul repository; păstrează doar boundary-ul API/UI propriu compoziției reporting.

<details>
<summary><strong>Ținta de curățare urmărită în feedback</strong></summary>

- `atf-tests` trebuie să rămână cu guard-ul whole-reactor și suportul strict
  necesar acestuia;
- adaptoarele de reporting/UI se mută sau se elimină numai după dovadă de
  boundary și după verificarea consumerului canonical;
- o dependență test-scope existentă nu este declarată „eliminată” doar pentru
  că ownership-ul dorit este descris în tabel;
- orice schimbare se închide prin POM, import scan și testul de arhitectură.

</details>

<a id="shared-java-source-inventory"></a>
<a id="inventarul-comun-al-surselor-java"></a>
## Inventarul comun al surselor Java

`layers.AtfJavaSourceInventory` este suport de test în `atf-tests`, folosit de guvernanța nivelurilor și a lizibilității. Citește aceleași rădăcini pentru fiecare POM, inclusiv `src/main` și `src/test` din Shop.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Pom["POM + defaults"] -->|determină| Roots["Inventar"]
    Roots -->|alimentează| Scan["Guard-uri"]
    Scan -->|identifică| Result["Diagnostic"]
```

<details>
<summary><strong>Legendă — inventarul implementat al surselor</strong></summary>

- POM + defaults: declarațiile directe `build/sourceDirectory` și
  `build/testSourceDirectory`, cu valorile implicite Maven când lipsesc.
- Inventar: fișiere Java distincte și ordonate, chiar când rădăcinile se suprapun.
- Guard-uri: aceleași surse pentru arhitectură și importuri duplicate.
- Diagnostic: fișierul/regula ori POM-ul care declară o rădăcină invalidă.

</details>

- Descoperirea POM-urilor oprește traversarea output-urilor `target`, `artifacts`, `.tmp` și `.git`. Rădăcinile Java declarate sunt apoi parcurse integral; numele legal al unui package nu exclude sursa compilabilă.
- O rădăcină goală, ieșită din modul, nesigură sau cu expresie Maven nerezolvată produce diagnostic.
- Inventarul citește căile literale din POM; nu înlocuiește effective POM,
  moștenirea ori activarea profilelor Maven. Comentariile XML nu declară rădăcini.
- Guard-ul expresiilor rămâne limitat la reporting tests și păstrează cele
  trei adaptoare revizuite. Detectează namespace-urile ATF actuale și legacy, constructori și apeluri pe mai multe linii, fără exemplele din comentarii/literale.

<a id="two-inventories-with-distinct-responsibilities"></a>
<a id="două-inventare-cu-responsabilități-distincte"></a>
### Două inventare cu responsabilități distincte

| Intrare | Ce inspectează | Limita probei |
|---|---|---|
| `atf.api.tests.governance.layers.AtfJavaSourceInventory` | rădăcinile Maven main/test pentru guard-urile de nivel și lizibilitate | selecția literală și excluderile descrise mai sus |
| `atf.core.files.AtfJavaSourceInventory` | declarațiile de package dintr-o rădăcină deja aleasă, pentru coeziune | nu rezolvă POM-uri și nu demonstrează acoperirea inventarului Maven |

Un test verde al grupării Core nu închide lacuna de selecție a guard-urilor Maven. [Criteriul de acoperire](README.md#inventarul-comun-al-surselor-java) cere compararea surselor compilabile cu cele efectiv inspectate.

[Proba inventarului](src/test/java/atf/api/tests/governance/AtfSourceReadabilityGovernanceTest.java) compilează independent surse în package-uri `target`/`artifacts` și cere detectarea încălcării din fiecare fișier; output-ul modulului rămâne în afara selecției.

<a id="test-change-governance"></a>
<a id="guvernanța-schimbării-testelor"></a>
## Guvernanța schimbării testelor

Modificările testelor producătorului urmează controale tehnice legate de cerința responsabilului. [Profilul producătorului](../docs/governance/test-change-roots.txt) enumeră rădăcinile Maven și căile sursă exacte. Modulele de aplicație își gestionează propriile politici de testare.

| Control | Regulă |
|---|---|
| Domeniu | POM-urile și rădăcinile de test declarate includ suportul, resursele și suitele. Sursele bibliotecii și profilul local sunt și ele protejate. |
| Cerere/control | bloc YAML `testChanges`, ID unic, `ACTIVE` în feedback-ul ownerului sau `VERIFIED` în baseline, motiv, comandă Maven de probă, expirare și SHA-ul baseline-ului |
| Fișiere | căi relative exacte; fără wildcard, traversal sau owneri multipli pentru aceeași schimbare |
| Ștergere / redenumire | `allowDelete: true` pentru vechea cale; redenumirea este evaluată ca ștergere + adăugare |
| Diferență Git | committed față de baseline, staged, unstaged și fișiere noi; nici testele noi ignorate de Git nu sunt exceptate |
| Eșec infrastructură | checkout sau baseline invalid, conflict ori YAML invalid produc FAIL, nu skip |

`WholeAtfGovernanceSuiteTest` include testul local `TestChangeGovernanceTest`. [Probele din bibliotecă](../atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java) califică verificările comune cu modificări Git reale și rapoarte native originale.

La lansare locală, inclusiv IntelliJ, baza implicită este `HEAD`. Pentru o ramură completă se setează `-Datf.governance.testChanges.baseRef=<review-base>`; CI cere explicit această proprietate sau `ATF_TEST_CHANGE_BASE_REF` și refuză valoarea literală `HEAD`. Baza trebuie să fie un strămoș al commitului curent; cererea fixează SHA-ul rezolvat, nu un ref mobil.

<a id="documents-and-responsibilities"></a>
<a id="documente-și-responsabilități"></a>
### Documente și responsabilități

[DocumentationLinkGovernanceTest](src/test/java/atf/api/tests/governance/documentation/links/DocumentationLinkGovernanceTest.java) verifică destinațiile locale și fragmentele tuturor README-urilor și documentelor Markdown din `docs`, inclusiv atlase, arhitectură și feedback. Output-urile generate sunt excluse. [Probele ancorelor](src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java) verifică inclusiv un titlu redenumit într-un document care nu se numește README. Ambele intră în suita whole-ATF; `@DocumentationTarget` aplică aceeași verificare și documentelor selectate explicit. Existența țintei nu certifică sensul etichetei.

[DocumentedBuildContractTest](src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java) compară modulele și scope-ul Kit cu POM-urile reale. [DocumentedUiGeometryContractTest](src/test/java/atf/api/tests/governance/documentation/factual/DocumentedUiGeometryContractTest.java) extinde aceeași limită factuală la geometria numerică selectată, fără surse Reporting. Ambele probe sunt selectate explicit de `WholeAtfGovernanceSuiteTest`.

| Afirmație delimitată | Sursă executabilă | Refuz observabil |
|---|---|---|
| numărul modulelor din arhitectură | declarațiile directe `modules/module` din POM | număr diferit, afirmație absentă ori duplicată |
| Kit în matricea consumerului | dependența directă din POM; scope omis înseamnă `compile` | scope diferit, Kit absent ori prezent în ambele coloane |
| zoom generic versus exemplu configurat | `UiBrowserConfiguration.defaults()` | un exemplu particular nu redefinește implicitul runtime |
| CSS și DPR din exemplul UI | `UiViewportScale` pentru intrările declarate | geometria derivată nu concordă cu modelul executabil |
| ieșire, zoom, CSS și DPR în Shop/AutoEx | YAML-ul livrat și același model UI | fiecare câmp numeric poate fi refuzat independent; fără un registru paralel de valori |

Mutanții schimbă numai documentul; YAML-ul și POM-ul rămân intacte. Lipsa, duplicarea și o declarație ascunsă într-un fence sunt refuzate cu document, linie, valoare declarată/observată și sursa executabilă.

Guard-ul numeric verifică intenția configurată și modelul de layout, nu pixeli de screenshot. [Probele native UI](../atf-ui/README.md#geometria-nativă-a-contextului) verifică separat pointerul, viewport-ul, DPR și captura browserului. Ambiguitățile prozei și afirmațiile neselectate păstrează review-ul manual.

| Informație | Owner documentar | Conținut |
|---|---|---|
| Cerință funcțională | [feedback-ul ownerului](../docs/feedback/README.md) | lacună observabilă, responsabil, criteriu și dovadă lipsă |
| Control tehnic activ | documentul feedback al ownerului din [`docs/feedback`](../docs/feedback/README.md) | numai intrări `ACTIVE` pentru diff-uri în lucru, alături de cerința pe care o autorizează |
| Control tehnic verificat | [Registrul verificat](../docs/governance/ATF_Test_Changes_Baseline.md) | context business, roluri, lifecycle și intrări `VERIFIED` colapsate |
| Comportament stabil | README-ul sau contractul ownerului | regula implementată și demonstrată |

Parserul descoperă blocurile YAML în toate documentele Markdown din `docs/feedback` și în `docs/governance/ATF_Test_Changes_Baseline.md`. Procedura proiectului ține controalele `ACTIVE` lângă feedback-ul ownerului și controalele `VERIFIED` în baseline; nu este necesar un registru activ separat.

<details>
<summary><strong>Schema controlului și efectul câmpurilor</strong></summary>

| Câmp | Contract executabil |
|---|---|
| `id` | identificator unic între toate documentele citite, inclusiv intrările neeligibile |
| `status` | `ACTIVE` și `VERIFIED` pot fi eligibile; `DRAFT` și `CLOSED` nu autorizează schimbarea |
| `base` | SHA imutabil, egal cu baza rezolvată pentru rularea gate-ului |
| `expires` | dată ISO; controlul este eligibil inclusiv în acea zi |
| `reason` | text de minimum 20 de caractere care explică schimbarea |
| `proof` | Selecția Maven exactă a testelor native care verifică aprobarea |
| `paths` | listă nevidă de căi protejate, relative exacte și distincte în control |
| `allowDelete` | boolean opțional, implicit `false`; `true` pentru o ștergere |
| `evidenceSha256` | Amprenta recipisei native externe pentru sursa și baza exacte. Este obligatorie când o intrare `VERIFIED` autorizează o modificare. |

- Blocul YAML are o singură cheie `testChanges` și o listă nevidă; câmpurile
  necunoscute și cheile duplicate sunt respinse.
- Un ID nu se copiază la transfer; între controalele eligibile, fiecare path
  schimbat are un singur owner pentru baza și data rulării.
- Guvernanța citește și YAML-ul din `<details>` închis implicit; vizibilitatea
  Markdown nu schimbă eligibilitatea.

</details>

<a id="reconciliation-and-closure"></a>
<a id="reconciliere-și-închidere"></a>
### Reconciliere și închidere

1. Inspectează sursele live, criteriul funcțional și diferența față de baza revizuirii.
2. Înregistrează controlul `ACTIVE` în feedback-ul ownerului, cu path-uri exacte, înaintea modificării protejate.
3. Rulează proba relevantă și gate-ul în [staging extern cu Git real](../docs/execution/ATF_Build_And_Execution_Safety.md#staging-pentru-guvernanța-schimbării-testelor); rendererul cere și verificarea randării.
4. Promovează contractul demonstrat la owner; elimină din feedback numai criteriul îndeplinit.
5. Mută controlul în baseline-ul `VERIFIED` dacă diff-ul încă îl cere, păstrând ID-ul și eliminând blocul `ACTIVE` din feedback.
6. Elimină controlul când baza folosită de gate nu mai raportează schimbările acoperite; verifică din nou corespondența diff–control.

`VERIFIED` atestă incrementul verificat, separat de acceptanța întregii cerințe. Gate-ul validează metadatele și corespondența diff–control; comenzile `proof` se execută separat, iar aprobarea unei schimbări de regulă rămâne explicită.

La expirare sau schimbarea bazei se revizuiesc perimetrul și dovada înaintea actualizării controlului. Controalele active nu au un fișier dedicat: ele stau în feedback-ul ownerului numai cât timp sunt necesare; procedura rămâne aici, iar indexul `docs/feedback/README.md` se păstrează permanent.

<a id="console-detail-governance"></a>
<a id="guvernanța-detaliilor-la-consolă"></a>
## Guvernanța detaliilor la consolă

`ConsoleDefaultsGovernanceTest` protejează detaliile implicite și conectarea UI/API în Reporting și Shop. Testele comportamentale din `atf-console` și `ReportingTestConsoleTest` verifică formatarea și livrarea evenimentelor; override-ul YAML `false` rămâne suportat.

<a id="separate-consumer-modules"></a>
<a id="module-consumatoare-separate"></a>
## Module consumatoare separate

Testarea site-ului `https://practicesoftwaretesting.com` este izolată în `atf-test-practice-shop`. Acolo sunt YAML-ul, configurația checkout-ului, locators, page objects, flow-urile și testele component/E2E. Flow-ul principal guest nu cere un secret. `ShopNewAccountPurchaseE2eTest` creează un cont sintetic; `ShopAuthenticatedPurchaseE2eTest` folosește fixture-ul local când rulează separat și reutilizează contul nou în `ShopE2eSuite`.

```text
atf-test-practice-shop/src/
├── main/atf/shop/
│   ├── api/         client, request factory și screen API flows
│   ├── config/      records typed încărcate din YAML
│   ├── locators/    singurul owner al selectorilor aplicației
│   ├── pages/       page objects
│   ├── flow/        pași de business compuși
│   └── support/     context și evidence adapters
├── test/atf/shop/tests/
│   ├── component/       teste rapide de module
│   ├── api/component/   variații fake pozitive/negative
│   ├── api/integration/ precondiție login live, opt-in
│   └── e2e/             purchase journey și lifecycle report/browser
└── test/resources/atf-practice-shop.yaml
```

`atf-tests` nu deține clase de business, locatoare, flow-uri sau fixture-uri Practice Shop/AutoEx. Poate scana sursele consumerilor pentru reguli whole-ATF și arhitectură cross-module, fără să importe clasele lor de test. Testele care verifică aplicația externă rămân la consumer; cele care verifică modelul și randarea generică a raportului rămân în `atf-reporting-tests`.

<a id="running-and-staging"></a>
<a id="rulare-și-staging"></a>
## Rulare și staging

```text
mvn -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.governance.testChanges.baseRef=<review-base>" test
mvn -pl atf-tests -am test
mvn -pl atf-tests -am "-Dtest=ConsumerModuleArchitectureGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Comenzile de business sunt la [Shop](../atf-test-practice-shop/README.md#cum-se-verifică-modulul) și [AutoEx](../atf-test-auto-ex/README.md#rulare), cu opt-in-urile proprii.

Build-urile se fac într-un staging extern (`${ATF_STAGING_ROOT}/...`), fără a opri execuții active. Se sincronizează numai fișierele aprobate, după recitirea live și reconcilierea modificărilor paralele; nu se copiază `target`, `artifacts` sau cache-uri peste live. Procedura normativă este [`docs/execution/ATF_Build_And_Execution_Safety.md`](../docs/execution/ATF_Build_And_Execution_Safety.md).

<a id="ownership-rule"></a>
<a id="regula-responsabilităților"></a>
## Regula responsabilităților

```text
whole reactor / module graph / architecture gates → atf-tests
Practice Shop config / locators / pages / flows / E2E → atf-test-practice-shop
reporting contracts / Extent composition → atf-reporting-tests
renderer / HTML / CSS / public reporting API → atf-reporting
```

Regulile generale OOP, locator boundary și layering sunt în [`docs/practices/README_Atf_BestPractices.md`](../docs/practices/README_Atf_BestPractices.md), iar statusul mutării este în [`docs/feedback/README.md`](../docs/feedback/README.md).

<a id="readme-links-to-sections"></a>
<a id="linkuri-readme-către-secțiuni"></a>
### Linkuri README către secțiuni

Guard-ul de structură rezolvă calea și fragmentul Markdown, pe fișierul sursă sau cross-file. Indexul păstrează Unicode, sufixele heading-urilor duplicate și ancorele HTML explicite; ignoră exemplele din fences backtick/tilde și păstrează linia originală în diagnostic. Căile și fragmentele percent-encoded se decodează fără a transforma `+` în spațiu.

`DocumentationAnchorGovernanceTest` probează și ștergerea heading-ului după un link valid: `DOC-README-ANCHOR` identifică README-ul, linia și remedierea, chiar dacă heading-ul dispărut mai apare într-un exemplu fenced. Regula de heading urmează [convenția GitHub](https://docs.github.com/en/get-started/writing-on-github/getting-started-with-writing-and-formatting-on-github/basic-writing-and-formatting-syntax#section-links).

<a id="quick-check"></a>
<a id="quick-verification"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

Înlocuiește `<review-base>` cu SHA-ul complet al commitului strămoș folosit pentru revizuire. [Resolverul comun al bazei](../atf-governance-kit/src/main/java/atf/governance/changes/TestChangeGate.java) acceptă `HEAD` ca valoare implicită locală. În CI, baza este un commit imuabil declarat explicit.

| Decizie | Sursă și limită |
|---|---|
| Boundary, ownership și documentație în întregul reactor | [WholeAtfGovernanceSuiteTest](src/test/java/atf/api/tests/governance/WholeAtfGovernanceSuiteTest.java); [probe negative pentru ancore](src/test/java/atf/api/tests/governance/documentation/DocumentationAnchorGovernanceTest.java) |
| Dependențe și source-set-uri | [POM](pom.xml); scope-ul declarat este autoritatea pentru integrare |
| Ce nu demonstrează această probă | Gate-ul nu dovedește un journey business ori randarea artifactului. |

<details>
<summary><strong>Comandă pentru proba locală</strong></summary>

Rulați din rădăcina unui [staging extern](../docs/execution/ATF_Build_And_Execution_Safety.md), cu JDK 21 și Maven.

```powershell
mvn -B -pl atf-tests -am "-Dtest=WholeAtfGovernanceSuiteTest,DocumentationAnchorGovernanceTest" "-Dsurefire.failIfNoSpecifiedTests=false" "-Datf.governance.testChanges.baseRef=<review-base>" test
```

Comanda selectează proba numită și construiește dependențele; nu declară trecerea întregului modul. Gate-ul nu dovedește un journey business ori randarea artifactului.

</details>

<a id="binary-bridge-in-the-reporting-model"></a>
<a id="puntea-binară-din-modelul-reporting"></a>
### Puntea binară din modelul Reporting

Pragul general de coeziune rămâne opt. Inventarul exact pentru model admite opt contracte active și unica fațadă deprecated ReportTagNormalizer, a cărei implementare este în ownerul semantic ReportTags.

- O a zecea clasă este refuzată.
- Înlocuirea unui contract cu alt tip, la același număr fizic, este refuzată.
- API-ul vechi rămâne executabil; puntea nu primește o politică nouă de taguri.

### Ciclul documentației

`DocumentationLifecycleGovernanceTest`, selectat de `WholeAtfGovernanceSuiteTest`, protejează [regula promovării feedback-ului](../docs/practices/README_Atf_DocumentationBestPractices.md#retaining-and-deleting-feedback): contractele reutilizabile rămân la owner; dovezile livrării și intrările închise din backlog nu intră în documentația întreținută. Controalele negative acoperă proza pe mai multe linii, tabelele, marcajele bilingve de stare și checklist-urile încheiate; exemplele literale în blocuri de cod, criteriile active și baseline-ul executabil al controalelor rămân valide.

Linkurile documentare GitHub deținute sunt verificate și față de checkout-urile sursă adiacente prin `WorkspaceDocumentationLinks`: numele publicate ale repository-urilor, căile și fragmentele Markdown. Acest guard offline nu certifică accesibilitatea remote sau o rulare de teste a consumerului.

## Motor comun și politică locală

Wrapper-ele existente folosesc `atf-governance-kit` pentru stil, densitate,
structură, diagrame, ancore și linkuri. Inventarul, limba, regulile factuale și
selecția JUnit rămân explicite la consumer.

| Responsabilitate | Contract |
|---|---|
| algoritmi și mesaje comune | [librăria de guvernanță](../docs/governance/ATF_Governance_Library.md) |
| extensii locale și remedii | [politica wrapper-elor](src/test/java/atf/api/tests/governance/library/README.md) |
| identitatea publicației | [ghidul JAR/POM](../lib/README.Governance.md) |

`GovernanceLibraryAdoptionTest` execută regula importată și verifică originea
clasei încărcate. `ProjectSourceScopeGovernanceTest` dovedește prin selecția
JUnit nativă că rădăcinile necunoscute și intrările obligatorii goale nu trec.

Producătorul comun păstrează o suprafață JUnit independentă cu două clase native,
protejată de `AtfTestLayerArchitectureTest`. Singura dependență runtime este
Core fixat explicit; Jupiter rămâne exclusiv în verificare.
