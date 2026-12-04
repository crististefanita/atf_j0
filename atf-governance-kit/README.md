# ATF Governance Kit

<a id="prezentare"></a>
## Pe scurt

Un singur producător deține mecanismele portabile de guvernanță. Fiecare proiect declară domeniul obligatoriu, politica și punctele native de intrare. Un wrapper adaptează rezultatul; nu recreează un parser și nu slăbește autoritatea originală de acceptanță.

Coordonata candidată este `atf.api:atf-governance-kit:1.0.0-g11`, cu dependența fixată `atf.api:atf-core:1.0.0-c6`. Recipisele publicării și ale consumatorilor califică separat intrările exacte de sursă și binar.

## Responsabilități și execuție

```mermaid
flowchart LR
    Policy["Profil local"] -->|selectează| Inputs["Intrări obligatorii"]
    Inputs -->|intră în| Engine["Mecanisme comune"]
    Engine -->|întoarce| Findings["Constatări + indicii"]
    Findings -->|informează| Native["Wrapper nativ"]
    Authority["Autoritate locală a dovezilor"] -->|califică| Native
```

<details>
<summary>Legendă — implementare și răspundere</summary>

- Biblioteca deține parsarea, traversarea și algoritmii portabili.
- Profilul furnizează subiecte, praguri, excluderi și relații așteptate.
- Wrapperul nativ își păstrează identitatea, fixture-urile independente și autoritatea asupra închiderii.

</details>

<details>
<summary>Referințe — cod și harta adoptării</summary>

- [Dependența selectată și contractul de build](pom.xml).
- [Harta concretă a reutilizării în proiectele consumatoare](../docs/governance/Shared_Governance_Reuse_Map.md).
- [Contractul de distribuire către consumatori](../docs/governance/ATF_Governance_Library.md).

</details>

## Mecanisme și politică locală

| Suprafață comună | Mecanism | Decizie locală păstrată |
|---|---|---|
| Surse | Rădăcini literale, admitere canonică și un lot sintactic | Inventarul modulelor, rădăcini suplimentare și domeniu obligatoriu |
| Proprietate strictă în Maven | `MavenSourceOwnership.requireJava` verifică rădăcinile Java convenționale și respinge sursele fără proprietar | Modulele directe în ordine și numele directoarelor excluse |
| Reguli Java | Spațiere, importuri, namespace-uri și fapte executabile | Profil de separare, niveluri interzise și adaptoare revizuite |
| Responsabilitate | Identitate istorică, copii structurale și delegarea fațadelor | Căile exacte ale fațadelor aprobate și țintele lor |
| Documentație | Fapte despre Markdown, diagrame, tabele, limbă și paritate | Poveste obligatorie, dicționare, responsabili și profiluri calibrate |
| Tabele de dovezi | `EvidenceTableRules` verifică rândurile vizibile, acoperirea cheilor și proprietatea surselor, cu linii fizice | Antetele acceptate, câmpurile obligatorii și rădăcinile permise în fiecare coloană |
| HTML și ediții | Stiluri/rute, fapte protejate și revizie legată de surse | Autonomie, markeri de limbă și schema reviziei |
| Niveluri de teste | Grafuri de adnotări/tipuri și accesibilitatea surselor | Niveluri terminale, markeri reporting și referințe interzise |
| Rapoarte native | Schemele analizoarelor și contoare exacte de teste | Metode, fișiere, praguri și autoritatea recipiselor |
| Maven și XML | Fapte directe/gestionate, reguli profilate și DTD inert sau refuzat | Relații obligatorii, regiune selectată și schemă acceptată |
| Dovezi | Fișiere canonice, cohorte, intrări fixate și publicații fizice | Cazuri așteptate, autoritate nativă și politica închiderii |

[Harta reutilizării](../docs/governance/Shared_Governance_Reuse_Map.md) indică fișierele helper reale, delegările și golurile generice rămase. Un alt nume de pachet nu transformă o implementare în regulă specifică proiectului.

Folosește proprietatea strictă pentru un reactor direct în care fiecare modul are surse Java și teste proprii. Proiectele cu rădăcini opționale, reactoare imbricate sau surse configurate folosesc punctele de intrare existente din `SourceInventory`.

- Tabelele de dovezi admit o singură apariție a fiecărei chei obligatorii scrise ca fragment de cod în rândurile selectate. O coloană de sursă indică o cale locală cu proprietar. Validatorul de linkuri verifică existența fișierelor și ancorele.

## Calitatea codului și a testelor

ATF_AI a furnizat reconcilierea originală a analizoarelor, inventarul metodelor și lansatorul Maven izolat. Consumatorul alege intrările și criteriile de acceptare. Biblioteca citește dovada o singură dată și întoarce datele necesare deciziei.

| Întrebare | API comun | Ce furnizează consumatorul |
|---|---|---|
| Ce sursă descrie constatarea? | `NativeSourceLocations` și `NativeAnalyzerReports` | Sursele fixate ale modulului, amprentele și bytecode-ul inclus |
| Ce a emis analizorul? | `NativeAnalyzerDocument` | Interpretarea locațiilor la nivel de clasă, a grupurilor duplicate și a suprimărilor |
| Ce teste au rulat? | `NativeTestDocument` și `NativeTestReports` | Identitățile așteptate, proprietățile motorului și rezultatele acceptate |
| Ce declarații s-au schimbat? | `ReviewedTestMethods` | Identitatea adnotării, convenția la nivel de clasă și inventarul revizuit |
| Cum primește Maven căile originale? | `MavenAuditBootstrap` | Instalarea Maven, directorul etapei, obiectivele, bugetul JVM și cache-ul |

- `NativeTestDocument` păstrează rezultatul original al suitei, inclusiv cazurile omise și suitele goale.
- `ReviewedTestMethods.project` păstrează liniile sursă, modificatorii, semnăturile metodelor și adnotările originale și rezolvate din analiza existentă. Consumatorii furnizează numele adnotărilor. Analiza sintactică lasă adnotările ambigue nerezolvate.
- `requireIdentities` verifică selecția declarată de consumator.
- SpotBugs poate identifica doar clasa. Un audit atribuit unei linii cere fișierul sursă și amprenta sa.

<details>
<summary>Exemplu — verificarea unei suite originale față de selecția ei</summary>

```java
var suite = NativeTestDocument.read(originalXml);
suite.requireIdentities(expectedMethods);
if (!suite.passed()) {
    throw new IllegalStateException("Review the original failed or skipped cases: " + suite.cases());
}
```

</details>

O cerință comună pornește de la un test existent al consumatorului, o intrare reală, eșecul așteptat și remedierea lui. J0 califică mecanismul portabil, iar consumatorul rerulează propriul punct de intrare. Cerințele comune se înregistrează în [feedbackul bibliotecii](../docs/feedback/ATF_Governance_Library_Feedback.md).

## Tehnologii și runtime

| Componentă | Rol | Limită |
|---|---|---|
| Java 21 și Core c6 | Sintaxă, regiuni lexicale și mecanisme neutre | Core păstrează o singură implementare lexicală |
| Motorul nativ de testare | Verificarea producătorului și a consumatorilor | Fără dependență runtime de JUnit sau TestKit |
| Instrumente Node.js | Motoare opționale de audit și prezentare, `>=24.22.3 <25` | Subiectele proiectului vin din profilul consumatorului |
| Resurse fixate ale setului de instrumente | CSS, contract JSON și Markdown de citare | Octeți runtime exacți, verificați prin hash; nu copii traduse |

Core păstrează dependențele tranzitive Jackson declarate în POM-ul său independent. Kitul nu depinde la runtime de Reporting, de o aplicație sau de un motor de testare.

## Contracte care trebuie păstrate la extragere

- Rădăcinile, fișierele și inventarele obligatorii refuză intrări lipsă, goale, duplicate sau ieșite din domeniu.
- Analiza Java capturează o singură dată octeții sursei; constatările păstrează fișierul admis și poziția. Sintaxa invalidă nu poate elimina în tăcere un fișier.
- Excluderile de build se aplică descoperirii. Pachetele legale `target` sau `artifacts` din rădăcinile admise rămân cod autorat.
- O fațadă subțire declară fișierul exact, tipul și țintele comune. Nu poate ascunde un compilator local sau un parser XML.
- Verificarea perechii fizice și originea clasei încărcate sunt distincte. O pereche de fixture nu dovedește singură folosirea ei de către JVM.
- Selecția nativă, controalele invalide/reparate și protocoalele originale ale dovezilor rămân vizibile la consumator.

## Resursele instrumentelor și edițiile de limbă

Încărcătorul verifică arhiva, propriul fișier și fiecare intrare înainte de extragere. Proiectul furnizează profilul local și rădăcina de lucru.

| Conținut | Contract între ediții |
|---|---|
| Contract Markdown, JSON și cele două fișiere CSS din `toolkit/bundle/atf-atlas/` | Aceiași octeți și aceleași hash-uri |
| Ghiduri README și de integrare | Aceleași căi, cu explicații traduse |
| Teste ale instrumentelor | Verifică încărcarea, analiza și interpretarea rapoartelor deja disponibile |

## Verificare și publicare

Producătorul califică mecanismele reutilizabile prin controale native pozitive, negative și reparate, cu domeniu populat. Un consumator binar separat verifică rezultatul fără sursele producătorului. Fiecare proiect adoptant execută apoi propriile wrapper-e; trecerea producătorului nu califică alt proiect.

<details>
<summary>Comenzi — calificarea modulului producător</summary>

Pregătește perechea Core c6 JAR/POM selectată într-un cache Maven propriu înaintea acestui modul fără părinte. Folosește un JDK complet, versiunea 21 sau mai nouă.

```powershell
node tools/publish.mjs seal ../target/governance/input-seal.json
mvn -B -ntp clean verify
node --test tools/publish.test.mjs toolkit/toolkit.test.mjs
node tools/publish.mjs publish ../target/governance/input-seal.json ../target/governance/candidate
```

Păstrează sigiliile și candidatul în afara modulului. Orice modificare de sursă, test, resursă de profil sau resursă runtime cere un sigiliu nou și verificare. O selecție focalizată care permite absența testelor nu poate califica publicarea.

Recipisa publicării enumeră identitățile cazurilor citite din XML-ul Surefire original. Folosește aceste identități și testele sigilate ale producătorului când elimini probele duplicate din proiectul consumator.

</details>

[Comparația analizei surselor](tools/Source_Analysis_Benchmark.md) înregistrează intrările admise identice, digest-urile faptelor/constatărilor, operațiile reale ale compilatorului, timpul și metricile limitate ale heap-ului. Măsurarea completează acceptanța nativă; nu promite o accelerare fixă independentă de calculator.

## Limite

- Parsarea Java este doar sintactică: fără analiză de tipuri, procesoare de adnotări sau încărcarea aplicației.
- Faptele Maven nu execută build-uri și nu rezolvă implicit comportamentul părinților sau profilurilor.
- Modul XML `INERT` acceptă o declarație fără încărcarea DTD-urilor externe sau extinderea entităților; `REJECT` refuză declarațiile.
- Structura Markdown nu este randare în browser. Acceptanța vizuală își păstrează dovezile originale.
- Fixture-urile cu legături existente sunt doar citite și declarate explicit; recipisele disting o ramură executată de un fixture indisponibil.

## Dovezile selecției

Fișa selecției leagă UUID-ul lansării, commitul sursă, modulul și selectorul de cazurile Surefire originale și fișierele Extent publicate. Lansatorul capturează evenimentele de publicare în checkout-ul propriu. Biblioteca respinge identități native neconcordante, cazuri duplicate, HTML de rezervă și octeți modificați.

- Producătorul deține verificatorul fișei și cazurile negative și reparate.
- Consumatorul alege și execută suita, colectează fișierele originale și furnizează profilul documentar regulii reutilizabile pentru tabele de dovezi.
- Fișa păstrează rezultatele care nu au trecut. Acceptanța randării interactive rămâne o observație separată.
