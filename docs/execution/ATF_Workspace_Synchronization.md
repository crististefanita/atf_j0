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

| Workspace | Rol | Documentație |
|---|---|---|
| J0 | Biblioteci comune, teste native și guvernanța producătorului | [Atlasul sursei](../architecture/ATF_Context_Atlas.md) |
| J1 | Acceptanța web Shop și AutoEx | [Documentația proiectului](https://github.com/crististefanita/atf_j1/blob/main_RO/docs/README.md) |
| J2 | Contracte de mesagerie Kafka și Eventuate | [Documentația proiectului](https://github.com/crististefanita/atf_j2/blob/HEAD/docs/ATF_Context_Atlas.md) |
| J3 | Transcriere audio în engleză și acceptanță | [Documentația proiectului](https://github.com/crististefanita/atf_j3/blob/main/docs/architecture/ATF_Speech_Architecture.md) |
| J4 | Whist Lab și acceptanță Android | [Documentația proiectului](https://github.com/crististefanita/whist/blob/main_RO/docs/README.md) |
| J5 | Rentz Lab și testele motorului local de joc | [Documentația proiectului](https://github.com/crististefanita/rentz/blob/main/README.md) |
| J6 | Hold’em Lab, evaluare offline și calificare APK | [Documentația proiectului](https://github.com/crististefanita/atf_j6/blob/main/README.md) |
| J7 | Chess Lab, teste de motor și calificare APK | [Documentația proiectului](https://github.com/crististefanita/chess/blob/main_RO/README.md) |
| J8 | Adaptoare UI JUnit și acceptanța furnizorilor | [Documentația proiectului](https://github.com/crististefanita/atf_j8/blob/HEAD/README.md) |

Fiecare proiect documentează reactorul, catalogul de biblioteci și dovezile de acceptanță. Mesageria din J2 este în lucru. `demo2` este un workspace istoric.

J1 poate avea schimbări comune în lucru. Referința J0 nu autorizează suprascrierea lor: reconcilierea compară baza, diferența și proba fiecărui owner.

<a id="delivery-direction"></a>
<a id="direcția-livrării"></a>
## Direcția livrării

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>Biblioteci comune"] -->|verifică| Candidate["Candidat unic<br/>JAR + POM + dovadă"]
    Candidate -->|livrează| J1["J1<br/>consumer existent"]
    Candidate -->|livrează| J2["J2<br/>consumer inițializat"]
    Candidate -->|livrează| J3["J3<br/>consumer speech"]
    Candidate -->|livrează| J4["J4<br/>consumer Android"]
    Candidate -->|livrează| J5["J5<br/>consumer Rentz"]
    Candidate -->|livrează| J6["J6<br/>consumer Hold’em"]
    Candidate -->|livrează| J7["J7<br/>consumer Chess Lab"]
    Candidate -->|livrează| J8["J8<br/>JUnit UI"]
```

<details>
<summary><strong>Legendă — un candidat, acceptanțe distincte</strong></summary>

- Sursa include implementarea, assets, probele native și regresiile cu mock/browser.
- Candidatul este construit o dată din snapshot-ul verificat; aceeași pereche
  JAR/POM este oferită destinațiilor, fără rebuild separat sub aceeași versiune.
- Fiecare muchie de livrare cere propria acceptanță. J2 are un Git separat,
  păstrat la baza sa existentă; profilul Eventuate exclude explicit Shop/AutoEx, UI și Debug UI, iar configurațiile lui evoluează separat.
- J3 primește aceleași cinci perechi de biblioteci, cu acceptanță proprie; nu păstrează surse Core ori harness Reporting.
- J4 păstrează adaptoarele Android, configurațiile și acceptanța fizică; primește aceeași pereche Reporting, fără sursa sau harness-ul J0.
- Muchiile sunt livrări și probe, nu dependențe Maven ori module suplimentare.

</details>

<a id="choosing-a-workspace"></a>
<a id="alegerea-workspace-ului"></a>
## Alegerea workspace-ului

| Schimbare | Owner și limită |
|---|---|
| renderer, assets și regresii generice Reporting | J0; probele native și harness-ul rămân lângă implementare |
| scenarii, fixture-uri și adaptoare AutoEx/Shop | J1; copiile din reactorul J0 rămân consumatori ai sursei, fără owner concurent |
| contracte pentru cozi și mesaje | J2, cu propriul catalog și bootstrap; nu moștenește automat scenariile web din J1 |
| infrastructură comună | ownerul comportamentului și consumatorii afectați; reconciliere selectivă, fără mirror sau proprietate exclusivă asupra întregului ATF |

J2 este WIP: trei componente verifică oracole MOCK, iar Setup configurează Kafka în Podman prin scripturi. Clientul Kafka Java și acceptanța reală rămân distincte; infrastructura copiată nu le demonstrează.

<a id="delivered-changes"></a>
<a id="ce-se-propagă"></a>
## Ce se propagă

| Schimbare în referință | Livrare către fiecare consumer | Dovadă necesară |
|---|---|---|
| Reporting Java, assets, API sau POM | versiune nouă, JAR/POM și proveniență; documentele de adopție | native, regresii permanente și gate pe JAR-ul fizic |
| Core Java, API sau POM | versiune nouă, pereche JAR/POM și proveniență | Verificări native, pe JAR fizic și de acceptanță la fiecare consumator afectat |
| numai regresii Reporting | testele rămân în J0; se verifică relevanța pentru versiunea consumată | reproducere negativă și acceptanță pe binarul afectat; fără copierea harness-ului în live |
| Test Kit, Console sau Mock | versiune nouă și pereche JAR/POM numai în consumerii care o adoptă explicit; sursa și nativele rămân în J0 | native, contracte pe JAR și acceptanța fiecărui consumer |
| Debug UI | J0 deține modulul, testele native și feedback-ul comun; J1 adoptă primul perechea standalone | teste de pachet sursă J0, apoi JAR/POM fizic, proveniență, scope și acceptanța documentată în J1 |
| surse comune Validation/UI sau adaptoare Shop/AutoEx | numai sursele și probele selectate pentru același comportament | comparație cu schimbările locale și testele ownerului; un JAR Reporting nou nu este implicit necesar |
| documentație ori mutarea referinței | contracte și linkuri adaptate deployment-ului | guvernanță documentară; fără versiune binară nouă numai pentru redenumirea directorului |

- `lib` păstrează o singură versiune per bibliotecă: câte un JAR/POM direct în folder.
  Hash-urile și catalogul native sunt în `library-provenance.json`, la rădăcină.
- POM-urile reactorului, `.git`, bazele `testChanges`, configurațiile locale,
  cache-urile, output-urile și rapoartele nu se copiază prin mirror.
- J0 gestionează feedback-ul bibliotecilor comune. J1 coordonează cerințele comune din afara bibliotecilor.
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
    Package -->|boundary| Pair["Acceptanță pereche<br/>J0/J1"]
    Pair -->|la adoptare| J1["Teste native<br/>consumer J1"]
    J1 -->|reconciliere| Reconcile
    Reconcile -->|promovează| Origin["Origin"]
    OwnerTests -.->|gap| Feedback
    Gate -.->|gap| Feedback
    Pair -.->|gap| Feedback
    J1 -.->|gap| Feedback
```

<details>
<summary><strong>Legendă — un increment trasabil, cu acceptanță separată</strong></summary>

- Feedback-ul păstrează un trigger și un criteriu de închidere; ownerul rămâne
  la modulul care deține comportamentul.
- Staging-ul probează schimbarea izolată. Codul, testele și documentația se
  reconciliază înainte de promovare.
- Numai o schimbare de bibliotecă produce o pereche nouă JAR/POM. Poarta
  perechii verifică ownership-ul și artefactele; dacă J1 adoptă binarul, testele native J1 verifică separat comportamentul consumerului.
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
| Acceptanță pereche J0/J1 | boundary-ul sursă/binar și perechile JAR/POM; consumerul documentează bibliotecile |
| Teste native consumer J1 | comportamentul local când o versiune nouă este adoptată |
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
7. Recitește livrabilele live și consemnează starea fiecărei ținte. Un J1 verde
   nu devine dovadă pentru J2, iar promovarea per fișier nu este o tranzacție atomică distribuită între proiecte.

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

Domeniile consumerilor sunt distincte: J1 deține scenariile web AutoEx/Shop, iar J2 este destinat cozilor și mesajelor. Acceptanța MOCK verifică integrarea ATF și Reporting; scenariile de broker au contracte și probe proprii.

Acceptanța J2 Eventuate și limita hostului sunt în [dovada consumerului](https://github.com/crististefanita/atf_j2/blob/HEAD/docs/ATF_J2_Verification.md); instalarea prerequisites nu certifică engine ori broker.

<a id="j2-without-browser-modules---distinct-perimeter"></a>
<a id="j2-fără-module-browser--perimetru-distinct"></a>
## J2 fără module browser — perimetru distinct

J2 declară cinci module sursă: platforma, SQL, Setup, Eventuate și guvernanța; Core și Reporting sunt biblioteci externe. [Domeniul J2](https://github.com/crististefanita/atf_j2/blob/HEAD/docs/ATF_J2_Scope.md) delimitează contractul fără UI/Debug sau Playwright; retragerea este implementată în checkout-ul J2. J2 nu consumă Debug UI în această livrare.

Nu restaurați modulele browser prin sync. Atlasele, README-urile și feedback-urile rămân adaptate domeniului fiecărui deployment; contractele comune se reconciliază selectiv, iar backlog-ul Reporting și cel web rămân la ownerii J0/J1.

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
## Core ca bibliotecă — owner și deployment

[Contractul Core](../architecture/ATF_Core_Consumer.md) descrie sursa și testele native ale producătorului, precum și acceptanța independentă pe binar la fiecare consumator.

<a id="release-evidence-retention"></a>
<a id="păstrarea-dovezilor-de-release"></a>
## Păstrarea dovezilor de release

- Fișierele README, atlasele și `docs` descriu contracte și ownership curente; nu acumulează narațiuni de îmbunătățire sau note de verificare per release.
- Păstrează o notă curentă per bibliotecă în staging-ul de împachetare al producătorului, lângă POM efectiv. Build-urile, logurile și dovezile HTML rămân în TMP propriu.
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
