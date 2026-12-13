<a id="atf---j0-reference-and-consumption-synchronisation"></a>
<a id="atf--referința-j0-și-sincronizarea-consumerilor"></a>
<a id="atf--j0-reference-and-consumer-synchronization"></a>
# ATF — referința J0 și sincronizarea consumerilor

[Owner, feedback și sincronizare](../../lib/README.md) descrie contractul bibliotecilor comune; această pagină păstrează protocolul workspace-urilor.

<a id="workspace-map"></a>
<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

J0 întreține Core, Reporting, Console, Mock, Test Kit, Debug UI și Governance Kit. Fiecare consumator răspunde de adaptoarele, configurația și acceptanța sa.

| Domeniu | Responsabil | Dovezi |
|---|---|---|
| Surse și teste native | J0 | [Atlasul sursei](../architecture/ATF_Context_Atlas.md) |
| Publicare | J0 | [Contractul bibliotecii](../../lib/README.md) |
| Integrare și acceptanță | Consumator | Proveniența pachetului instalat și acceptanța locală |

Fiecare consumator răspunde de setările, dovezile și schimbările sale în lucru. Reconcilierea verifică baza locală înainte de promovare.

<a id="delivery-direction"></a>
<a id="direcția-livrării"></a>
## Direcția livrării

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>Biblioteci comune"] -->|verifică| Candidate["Candidat unic<br/>JAR + POM + dovadă"]
    Candidate -->|livrează| Adoption["Consumator<br/>Proveniență și acceptanță locală"]
```

<details>
<summary><strong>Legendă — un candidat, acceptanțe distincte</strong></summary>

- Sursa include implementarea, assets, probele native și regresiile cu mock/browser.
- Candidatul este construit o dată din snapshot-ul verificat; aceeași pereche
  JAR/POM este oferită destinațiilor, fără rebuild separat sub aceeași versiune.
- Fiecare consumator verifică perechea instalată și își rulează propriile teste de acceptanță.
- Muchiile sunt livrări și probe, nu dependențe Maven ori module suplimentare.

</details>

<a id="choosing-a-workspace"></a>
<a id="alegerea-workspace-ului"></a>
## Alegerea workspace-ului

| Schimbare | Owner și limită |
|---|---|
| Randarea, resursele și regresiile generice Reporting | J0 păstrează testele native și datele de probă lângă implementare. |
| Scenarii, date de test și adaptoare de aplicație | Consumatorul răspunde de contractele domeniului și rezultatele așteptate |
| Infrastructură comună | Responsabilul și consumatorii afectați reconciliază doar schimbările aprobate. |

<a id="delivered-changes"></a>
<a id="ce-se-propagă"></a>
## Ce se propagă

| Schimbare în referință | Livrare către fiecare consumer | Dovadă necesară |
|---|---|---|
| Reporting Java, assets, API sau POM | versiune nouă, JAR/POM și proveniență; documentele de adopție | native, regresii permanente și gate pe JAR-ul fizic |
| Core Java, API sau POM | versiune nouă, pereche JAR/POM și proveniență | Verificări native, pe JAR fizic și de acceptanță la fiecare consumator afectat |
| numai regresii Reporting | testele rămân în J0; se verifică relevanța pentru versiunea consumată | reproducere negativă și acceptanță pe binarul afectat; fără copierea harness-ului în live |
| Test Kit, Console sau Mock | versiune nouă și pereche JAR/POM numai în consumerii care o adoptă explicit; sursa și nativele rămân în J0 | native, contracte pe JAR și acceptanța fiecărui consumer |
| Debug UI | J0 întreține modulul, testele native și feedbackul comun. Consumatorul verifică perechea autonomă | teste ale pachetului la J0, apoi JAR/POM fizic, proveniență, domeniu și acceptanță documentată la consumator |
| surse comune Validation/UI sau adaptoare Shop/AutoEx | numai sursele și probele selectate pentru același comportament | comparație cu schimbările locale și testele ownerului; un JAR Reporting nou nu este implicit necesar |
| documentație ori mutarea referinței | contracte și linkuri adaptate deployment-ului | guvernanță documentară; fără versiune binară nouă numai pentru redenumirea directorului |

- Fiecare bibliotecă selectată are o pereche JAR/POM în `lib`. [Manifestul de proveniență](../../lib/library-provenance.json) înregistrează identitățile și amprentele pachetelor.
- POM-urile reactorului, `.git`, bazele `testChanges`, configurațiile locale,
  cache-urile, output-urile și rapoartele nu se copiază prin mirror.
- J0 gestionează feedbackul bibliotecilor comune. Feedbackul consumatorului acoperă integrarea locală și acceptanța produsului.
  Fiecare livrare numește consumatorii, iar sursa și testele native rămân în J0.
  Consumatorul închide feedback-ul după ce verifică local codul sincronizat.

<a id="maintenance-increment-protocol"></a>

<a id="increment-protocol"></a>
<a id="protocolul-fiecărui-increment"></a>
## Protocolul fiecărui increment

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    Feedback["Feedback<br/>trigger și criteriu"] -->|delimitează| Owner["Owner<br/>J0 source"]
    Owner -->|izolează| Stage["TMP stage"]
    Stage -->|probează| OwnerTests["Teste native<br/>ale ownerului"]
    OwnerTests -->|gate local| Gate["Whole J0<br/>guvernanță"]
    Gate -->|fără JAR| Reconcile["Cod + docs +<br/>feedback reconciliate"]
    Gate -->|JAR nou| Package["Versiune<br/>JAR + POM"]
    Package -->|se verifică| Pair["Acceptanța<br/>sursei și a binarului"]
    Pair -->|la adoptare| Consumer["Verificări native<br/>J1 ca referință"]
    Consumer -->|reconciliere| Reconcile
    Reconcile -->|promovează| Origin["Origin"]
    OwnerTests -.->|gap| Feedback
    Gate -.->|gap| Feedback
    Pair -.->|gap| Feedback
    Consumer -.->|lacună| Feedback
```

<details>
<summary><strong>Legendă — un increment trasabil, cu acceptanță separată</strong></summary>

- Feedback-ul păstrează un trigger și un criteriu de închidere; ownerul rămâne
  la modulul care deține comportamentul.
- Staging-ul probează schimbarea izolată. Codul, testele și documentația se
  reconciliază înainte de promovare.
- Numai o schimbare de bibliotecă produce o pereche nouă JAR/POM. Poarta
  perechii verifică responsabilitățile și artefactele. După adoptare, testele native verifică comportamentul proiectului consumator.
- Muchiile punctate întorc eșecul la feedback cu gap-ul concret; nu închid
  automat cerința la primul gate verde.
- `Origin` primește numai fișierele aprobate și reconciliate, fără output-uri
  generate din staging.

Etichetele scurte păstrează următorul sens:

| În schemă | Sens complet |
|---|---|
| Teste native ale ownerului | dovada comportamentului și a criteriului din feedback |
| Whole J0 guvernanță | controale de arhitectură, source ownership și documentație în reactor |
| Fără JAR | schimbare fără publicare binară, de exemplu teste sau documentație |
| JAR nou | versiune nouă, cu POM-ul publicat și proveniență verificată |
| Acceptanța sursei și a binarului | Limita între sursă și binar, perechile JAR/POM și bibliotecile documentate de consumator |
| Verificări native la consumator | Comportamentul local la adoptarea unei versiuni noi |
| Reconciliere | revizie code/doc/feedback, bazele Git și setul exact de fișiere |

</details>

1. Capturează snapshot-ul J0 și bazele fiecărei destinații; inventariază separat
   schimbările locale. Declarația unei ținte nu dovedește că ea există ca proiect.
2. Creează staging propriu în TMP. Pentru linkurile între checkout-uri, păstrează
   numele surorilor `atf_j0`, `atf_j1` și `atf_j2`. Folosește câte un cache Maven TMP per consumer binar pentru execuții paralele.
3. Repară la owner și păstrează regresia permanentă. O problemă generică de
   randare, verdict ori expandare primește probă în `atf-reporting-tests`.
4. Pentru un candidat Reporting, construiește și verifică snapshot-ul fixat;
   rulează harness-ul pe JAR-ul real în consumerul TMP. Nu construi din nou sursa vecină pentru a satisface contractul binar.
5. Verifică separat fiecare consumer: bootstrap Maven/IDE, tranzitive,
   CodeSource/hash, guvernanță și adaptoarele afectate. Schimbările de raport cer Extent/fallback, timing, assertions colapsabile, expandări și limita 240.
6. Promovează numai fișierele reconciliate prin [guard-ul Core](../../atf-core/README.md#manifest-și-promovare-guarded).
   Dacă o țintă diferă de baseline, oprește acea promovare și revalidează diferența.
7. Recitește fișierele livrate și consemnează acceptanța independentă a fiecărei destinații. Promovarea fiecărui fișier este o operațiune locală.

<a id="provenance-and-relocation"></a>

<a id="proveniență-și-relocare"></a>
## Proveniență și relocare

| Informație | Regula de păstrare |
|---|---|
| owner curent | `maintenanceReference` indică J0 și țintele de mentenanță |
| existing build | `producerDirectory`, commit-ul, hash-urile și acceptanța descriu execuția originală; nu se rescriu ca și cum ar fi rulat în J0 |
| următorul build | înregistrează snapshot-ul efectiv din J0 și acceptanțele executate, without inheriting earlier execution results |
| diferențe CRLF/LF | se explică separat; echivalența textuală nu substituie hash-ul byte cu byte al unui artifact sau al intrărilor publicate |
| controale Git | baze reale per checkout; controalele istorice nu se rebazează prin înlocuire de text |

Build-ul și promovarea urmează [procesul izolat](ATF_Build_And_Execution_Safety.md). Contractul inventarului este la [ownerul guvernanței](../../atf-tests/README.md#inventarul-comun-al-surselor-java).

| Boundary comun | Contract și limită |
|---|---|
| Core | mască literală și diagnostic Authorization quoted/trunchiat; comparația integrală precede redacția și preview-ul |
| MIME și headere | negative distincte, o singură expediere; fiecare destinație verifică snapshot-ul propriu |
| sursă versus binar | acceptanța Core nu rescrie proveniența Reporting și nu certifică brokerul real |

Configurarea infrastructurii și acceptanța aplicației cer dovezi distincte de la consumator.

<a id="j2-without-browser-modules---distinct-perimeter"></a>
<a id="j2-fără-module-browser--perimetru-distinct"></a>
## J2 fără module browser — perimetru distinct

Consumatorii de mesagerie își gestionează configurarea inițială și acceptanța. Reactorul declarat și proveniența locală indică bibliotecile folosite.

Nu restaurați modulele browser prin sync. Atlasele, README-urile și feedback-urile rămân adaptate domeniului fiecărui deployment; contractele comune se reconciliază selectiv, iar backlog-ul Reporting și cel web rămân la ownerii J0/J1.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core ca bibliotecă — owner și deployment

[Contractul Core](../architecture/ATF_Core_Consumer.md) descrie sursa și testele native ale producătorului, precum și acceptanța independentă pe binar la fiecare consumator.

<a id="release-evidence-retention"></a>
<a id="păstrarea-dovezilor-de-release"></a>
## Păstrarea dovezilor de release

- Fișierele README, atlasele și `docs` descriu contracte și ownership curente; nu acumulează narațiuni de îmbunătățire sau note de verificare per release.
- Păstrează o notă curentă per bibliotecă lângă POM-ul de publicare. Rezultatele de build și logurile brute rămân în TMP propriu. [Catalogul de release](../../release/README.md) păstrează probe calificate, cu identitatea sursei și a pachetelor.
- Fiecare consumator consemnează coordonatele, hash-urile, `buildStage` și `currentAcceptance.evidence` în `library-provenance.json`. [Ghidul bibliotecilor](../../lib/README.md#consumer-guides) indică perechile selectate.
- Notele depășite sunt retrase după reconcilierea contractelor durabile. Faptele istorice și căile originale ale dovezilor rămân proveniență, marcate ca retrase; nu sunt ținte curente sau acceptanță nouă.

Fiecare notă curentă rămâne lângă pachetul corespunzător; coordonata și hash-urile JAR/POM trebuie să corespundă perechii distribuite. Mentenanța documentară singură nu reconstruiește biblioteca și nu repetă testele înregistrate.

<a id="orchestration-runtime-decision"></a>

<a id="when-should-langgraph-be-considered"></a>
<a id="când-merită-evaluat-langgraph"></a>
### Când merită evaluat LangGraph?

Ramurile finite `cu JAR` și `fără JAR` sunt acoperite de suite și feedback;
singure, nu justifică un runtime nou. Reevaluarea are sens când procesul cere
stare durabilă peste întreruperi, aprobare umană sau reluarea controlată a unui
traseu dinamic. Maven/JUnit rămâne autoritatea verdictului testelor.

```mermaid
flowchart LR
    Increment["Increment ATF"] -->|evaluează| RuntimeNeed{"Cere stare durabilă,<br/>reluare sau aprobare umană?"}
    RuntimeNeed -->|nu| MavenGates["Porți Maven/JUnit<br/>autoritatea verdictului"]
    RuntimeNeed -->|da| LangGraph["Evaluează LangGraph<br/>ca orchestrator"]
    LangGraph -->|rulează porțile| MavenGates
```

<details>
<summary><strong>Legendă — când orchestrarea are un scop operațional</strong></summary>

- Suitele existente acoperă ramurile finite; Mermaid explică traseul.
- Starea durabilă, revizuirea sau reluarea pot justifica evaluarea unui orchestrator; diagrama nu îl introduce ca dependență.
- Orice orchestrator rulează aceleași porți Maven/JUnit; testele ATF păstrează autoritatea verdictului.

</details>
