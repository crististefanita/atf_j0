<a id="atf--platform-library-consumption"></a>
<a id="atf--consumul-bibliotecilor-platformei"></a>
# ATF — consumul bibliotecilor platformei

[Owner, feedback și sincronizare](../../lib/README.md) descrie fluxul comun cu J0; această pagină detaliază integrarea tehnică.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

- J0 deține sursa, testele native, împachetarea și feedback-ul comun pentru Core, Reporting, Console, Mock, Test Kit și Debug UI.
- Consumerii selectează perechi JAR/POM versionate dintr-un catalog plat `lib`. Adaptoarele aplicației, configurația și acceptanța rămân la fiecare consumer.
- J1 este primul consumer Debug UI. Adoptarea nu schimbă cataloagele J2–J7.

| Proiect | Module sursă | Domeniu |
|---|---|---|
| J0 | 12 | Producător și contracte native ale bibliotecilor |
| J1 | 5 module locale + 6 perechi de biblioteci | Fluxuri browser/API pentru Shop și AutoEx; primul consumer binar Debug UI |
| J2 | 5 | SQL, setup și mesagerie Eventuate WIP; fără module browser |
| J3 | 4 | Framework de vorbire și acceptanță |
| J4 | 3 | Framework Android și acceptanță |
| J5 | 2 | Rentz WIP și acceptanță independentă a bibliotecilor |
| J6 | 5 | Hold’em WIP; adoptare doar în scope-ul de test al holdem-app, fără surse producătoare sau harness |
| J7 | 1 | Chess Lab. Reactorul Maven califică motorul, rapoartele și perechile din lib prin atf-tests. |
| J8 | 8 | TestNG cu adaptoare locale Playwright/Selenium; Reporting J0 este singura bibliotecă ATF adoptată. |

<a id="debug-ui-ownership-and-acceptance"></a>
## Ownership și acceptanța Debug UI

- J0 deține modulul sursă `atf-debug-ui`, testele native de regresie, contractul JAR/POM publicat și feedback-ul comun de implementare.
- J1 este primul consumer binar. Selectează o pereche versionată din catalogul plat `lib` și folosește launcherul numai în classpath-ul de test `atf-tests`.
- J1 deține configurarea launcherului și acceptanța inspecției locale. Nu copiază implementarea și nu certifică comportamentul raportului.

Debug UI servește prin loopback un fișier HTML deja generat, pentru inspecție în browser. Nu produce rapoarte, nu evaluează aserțiuni și nu stabilește verdictul testului. Consultați [ghidul consumatorului](../../lib/README.DebugUi.md), [modulul sursă](../../atf-debug-ui/README.md) și [registrul de feedback deținut în J0](../feedback/README.md#biblioteci-comune).

<a id="console-and-mock-limits"></a>
<a id="limitele-console-și-mock"></a>
## Limitele Console și Mock

| Bibliotecă | Dependențe de producție | Responsabilitate |
|---|---|---|
| Consolă | Core, Jackson YAML, JUnit API; Test Kit opțional pentru bridge-ul JUnit | Formatare neutră a evenimentelor, stdout configurat și proiecția ciclului de viață JUnit |
| Mock | Core și Jackson YAML; Kit și JUnit sunt doar pentru teste | Înlocuitor determinist pentru portul HTTP, JSON strict și potrivire exactă a rutei/query-ului/valorilor numerice |
| Reporting | Fără dependențe de module ATF | HTML/Extent/fallback, proiecția auditului și randare |

Console păstrează bridge-ul JUnit existent. Consumatorii care îl folosesc declară Kit direct; o dependență Maven opțională nu transmite Kit tranzitiv. Versiunile din POM-urile Console și Mock descriu publicațiile curente ale acestor biblioteci, iar POM-ul consumatorului selectează separat versiunea Kit.

Console și Mock nu depind de Reporting, Validation sau modulele aplicațiilor. Fixture-urile business și cataloagele YAML rămân la consumator.

<a id="source-binary-flow"></a>
<a id="fluxul-sursăbinar"></a>
## Fluxul sursă–binar

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Source["J0<br/>sursă + teste native"] -->|publică| Pair["Un candidat<br/>JAR + POM autonom"]
    Pair -->|adoptă| Lib["J1–J7<br/>lib plat"]
    Lib -->|validează| Acceptance["Per consumator<br/>contracte + componente"]
```

<details>
<summary><strong>Legendă — o publicație, acceptanță independentă</strong></summary>

- Săgețile arată publicarea și acceptanța, nu module Maven suplimentare.
- J0 păstrează toate clasele de teste native; acceptanța binară le reutilizează numai într-un harness TMP deținut, fără surse de producție în classpath.
- Fiecare consumator își păstrează baza Git și domeniul propriu; un gate verde în J1 nu este dovadă pentru J2–J7.
- Proprietățile POM-ului rădăcină selectează coordonatele curente. POM-ul publicat fixează dependența Core testată; versiunea sa este independentă de versiunea reactorului consumator.
- La schimbarea versiunii Core, se republică și perechile Console/Mock dependente; nu rescrieți doar POM-ul alăturat unui JAR existent.

</details>

<a id="maven-and-intellij"></a>
<a id="maven-și-intellij"></a>
## Maven și IntelliJ

Rulați din rădăcina consumatorului, într-o copie TMP deținută:

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
```

- Faza `validate` din POM-ul rădăcină al J1 instalează cele șase perechi POM/JAR selectate în repository-ul Maven configurat, inclusiv `atf.debugui.version`.
- Folosiți aceleași setări și același repository local Maven în IntelliJ, apoi reîncărcați POM-ul rădăcină.
- J1 declară Debug UI numai în scope-ul de test `atf-tests`. Nu restaurați modulul sursă pentru a rezolva importurile.

Comenzile native ale bibliotecilor rulează numai în J0. Acceptanța pe un JAR publicat compilează testele native în TMP fără să copieze clase de producție, verifică `CodeSource` real și păstrează oracolele negative. Nu selectați direct fixture-urile JUnit imbricate: eșecurile lor intenționate sunt verificate de testul exterior.

<a id="integrity-and-maintenance"></a>
<a id="integritate-și-mentenanță"></a>
## Integritate și mentenanță

- `lib` din J1 conține douăsprezece artefacte binare, indexul și șase ghiduri de utilizare: șase perechi JAR/POM, fără repository imbricat, versiuni vechi, arbori de surse sau note de release.
- La schimbarea versiunii unei biblioteci, promovați mai întâi noua pereche și proveniența prin guard; apoi retrageți vechiul JAR/POM printr-o curățare explicită a celor două fișiere, după verificarea hash-urilor. Guard-ul nu șterge artifacte.
- `library-provenance.json` păstrează proveniența Core/Reporting și adaugă `platformLibraries.console`, `platformLibraries.mock` și `platformLibraries.test-kit`: coordonate, hash-uri binar/POM, digest-ul intrărilor producătorului, catalog nativ și dovada pachetului curent.
- POM-ul încorporat în JAR trebuie să fie identic octet cu octet cu POM-ul publicat alăturat. Guvernanța consumatorului verifică JAR-ul fizic, respingerea surselor paralele, limita dependențelor și inventarul plat.
- Build-urile, cache-urile, copiile de recuperare și ultima notă de verificare a pachetului rămân în staging-ul TMP al producătorului. Documentația oficială descrie contracte, nu istoricul incrementelor.
- Modificările bibliotecilor se implementează și se califică în J0, apoi fiecare consumer afectat le acceptă separat.
- Testele consumerilor păstrează dovezi auditabile și detalii de aserțiuni ușor de inspectat. Verificările offline nu certifică dispozitive, brokeri externi sau servicii de vorbire.

Consultați [sincronizarea workspace-urilor](../execution/ATF_Workspace_Synchronization.md) și [execuția izolată](../execution/ATF_Build_And_Execution_Safety.md). Ownerii surselor sunt [Console](../../atf-console/README.md) și [Mock](../../atf-mock/README.md).

<a id="executable-guides-on-binary-publication"></a>
<a id="ghiduri-executabile-pe-publicația-binară"></a>
## Ghiduri executabile pe publicația binară

Profilul Maven `library-guides` verifică exemplele Java/YAML direct din ghidurile selectate în `lib`. Ownerii sunt `CoreLibraryGuideIT`, `ConsoleLibraryGuideIT` și `MockLibraryGuideIT` în modulele native, `KitLibraryGuideIT` în Test Kit, respectiv `ReportingLibraryGuideIT` în atf-reporting-tests. Debug UI este verificat prin testele sursă J0 și verificările de boundary JAR fizic din J1; este instrument de inspecție, nu producător de rapoarte.

Într-o copie J0 deținută în TMP, cu repository Maven și director JVM temporar proprii:

```powershell
mvn -B -ntp -DskipTests -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests -am install
mvn -B -ntp -Plibrary-guides "-Datf.guide.bundle=$env:ATF_STAGING_ROOT\consumer\lib" -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests test
```

Bundle-ul este obligatoriu și conține perechile JAR/POM efectiv distribuite și ghidurile asociate. Prima comandă pregătește runnerul; consumerul generat de a doua declară numai biblioteca testată, fără parent ATF. Folosiți `-Dmaven.repo.local=<cache TMP>` pentru runner și, dacă sunt necesare setări Maven proprii, `-Datf.guide.maven.settings=<settings.xml>` pentru resolverul izolat; fiecare probă are cache-ul său TMP.

Pentru CI offline adăugați `-Datf.guide.maven.seed=<cache pregătit>`: se copiază numai JAR/POM vendor, fără artifacte ATF ori tracking remote, apoi perechile selectate din bundle. Resolverul rulează `--offline`; o dependență sau un plugin absent produce FAIL, cu aceeași limită de 180 s per proces.

| Dovadă | Contract verificat |
|---|---|
| Publicație | POM explicit, fără parent, identic cu metadata încorporată; CodeSource și SHA-256 ale JAR-ului selectat |
| Izolare | Compile/runtime doar cu JAR-urile rezolvate din POM; fără surse paralele ori module de aplicație; numai proba Kit include Kit, iar Reporting nu include Core |
| Comportament | Core: URL, zecimale și JSON strict; Mock: catalog YAML și fallback; Console: YAML și precedență; Reporting: PASS/FAIL/null, tabel și preview 240 |
| Control negativ | API retras sau bibliotecă eliminată produc FAIL la compilare; Core refuză și lipsa tranzitivei Jackson |

Profilul cere teste prezente; bundle-ul absent sau un proces refuzat/eșuat nu devine skip ori PASS. Fără profil, selecțiile native existente rămân distincte. Pentru o singură bibliotecă selectați modulul său cu același profil și bundle.

Logurile, sursele extrase și HTML-urile rămân în TMP; această verificare nu certifică un browser, device, broker sau ASR real.

<a id="test-kit-as-library"></a>
<a id="test-kit-ca-bibliotecă"></a>
## Test Kit ca bibliotecă

[Test Kit](ATF_Test_Kit_Library.md) are owner de cod, native și feedback în J0. J1–J7 consumă perechea din lib și [ghidul local](../../lib/README.TestKit.md); verifică binarul și integrarea, fără surse Kit paralele. Console păstrează bridge-ul opțional, iar produsul declară Kit numai în test scope.
