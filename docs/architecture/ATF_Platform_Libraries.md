<a id="atf--platform-library-consumption"></a>
<a id="atf--consumul-bibliotecilor-platformei"></a>
# ATF — consumul bibliotecilor platformei

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

J0 întreține sursa comună, verifică pachetul și îi publică proveniența. Fiecare consumator selectează perechea în propriul build și o verifică pe adaptoarele și scenariile sale. Consultă [indexul bibliotecilor](../../lib/README.md) și [harta workspace-urilor](../execution/ATF_Workspace_Synchronization.md#workspace-map).

<a id="debug-ui-ownership-and-acceptance"></a>
## Responsabilități și acceptanță Debug UI

[Debug UI](../../lib/README.DebugUi.md) servește prin loopback un raport HTML existent pentru inspecția în browser. J0 deține [sursa și testele native](../../atf-debug-ui/README.md). J1 încarcă perechea publicată din classpath-ul de test `atf-tests` și întreține setările lansatorului și verificările de inspecție locală.

<a id="console-and-mock-limits"></a>
<a id="limitele-console-și-mock"></a>
## Limitele Console și Mock

| Bibliotecă | Dependențe de producție | Rol |
|---|---|---|
| Console | Core, Jackson YAML și API-ul JUnit, cu adaptor Test Kit opțional | Diagnostic configurabil și evenimente din ciclul de viață JUnit |
| Mock | Core și Jackson YAML | Transport HTTP determinist cu scenarii de test definite local |
| Reporting | Bibliotecă ATF autonomă | HTML Extent și fallback din dovezile primite de la apelant |

Declară Test Kit direct când folosești adaptorul opțional Console. POM-urile publicate declară versiunile dependențelor revizuite cu fiecare binar.

<a id="source-binary-flow"></a>
<a id="fluxul-sursăbinar"></a>
## Fluxul sursă–binar

```mermaid
flowchart LR
    Source["J0<br/>Sursă și teste native"] -->|califică| Pair["JAR și POM<br/>Recipisa producătorului"]
    Pair -->|este selectată de| Lib["Consumator<br/>Versiune în build și manifest local"]
    Lib -->|rulează| Acceptance["Acceptanța consumatorului<br/>Scenarii și rezultate locale"]
```

<details>
<summary><strong>Legendă — calificarea producătorului și acceptanța consumatorului</strong></summary>

- J0 păstrează sursa, identitatea pachetului și verificarea nativă în [dosarul de release](../../release/README.md).
- Consumatorul actualizează versiunea din build, perechea fizică și manifestul local în aceeași revizie.
- Consumatorul păstrează dovezile de acceptanță împreună cu scenariile rulate.

</details>

<a id="maven-and-intellij"></a>
<a id="maven-și-intellij"></a>
## Maven și IntelliJ

Pentru un consumator Maven care folosește inițializarea J1, rulează din rădăcina lui, într-un checkout izolat.

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
```

`validate` instalează perechile JAR/POM selectate în repository-ul Maven configurat. Reîncarcă POM-ul rădăcină în IntelliJ cu aceleași setări și același repository. Folosește inițializarea consumatorului când adopția trece printr-o punte Java.

<a id="integrity-and-maintenance"></a>
<a id="integritate-și-mentenanță"></a>
## Integritate și mentenanță

| Verificare | Rezultat așteptat |
|---|---|
| Selecție | Build-ul, ghidul însoțitor și manifestul activ de proveniență identifică aceeași pereche. |
| Octeți | JAR-ul și POM-ul au hash-urile producătorului. POM-ul încorporat este identic octet cu octet cu POM-ul publicat. |
| Încărcare | `CodeSource` identifică JAR-ul selectat. Consumatorul păstrează o singură pereche activă pentru fiecare bibliotecă selectată. |
| Schimbări | O modificare a POM-ului sau JAR-ului publicat cere o nouă pereche calificată. Substituțiile revizuite ale dependențelor urmează politica locală. |
| Dovezi | Verificarea producătorului și acceptanța consumatorului păstrează fiecare identitatea și aria verificată. |

[Protocolul workspace-urilor](../execution/ATF_Workspace_Synchronization.md) acoperă sincronizarea, iar [ghidul de execuție izolată](../execution/ATF_Build_And_Execution_Safety.md) descrie pregătirea checkout-ului de lucru.

<a id="executable-guides-on-binary-publication"></a>
<a id="ghiduri-executabile-pe-publicația-binară"></a>
## Ghiduri executabile pe publicația binară

Profilul Maven `library-guides` rulează exemplele Java și YAML publicate pentru Core, Console, Mock, Test Kit și Reporting. Rulează-l dintr-un checkout J0 izolat, cu perechile și ghidurile selectate în `lib` de consumator.

```powershell
mvn -B -ntp -DskipTests -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests -am install
mvn -B -ntp -Plibrary-guides "-Datf.guide.bundle=$env:ATF_STAGING_ROOT\consumer\lib" -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests test
```

Prima comandă pregătește lansatorul. A doua construiește din pachet un consumator minimal cu biblioteca testată ca dependență declarată.

- Folosește `-Dmaven.repo.local` pentru lansator și `-Datf.guide.maven.settings` când resolverul izolat cere setări proprii.
- Pentru execuție offline, indică prin `-Datf.guide.maven.seed` un cache pregătit cu JAR-uri și POM-uri terțe. Resolverul adaugă perechile ATF selectate din pachet și oprește verificarea la o dependență sau un plugin lipsă.

| Probă | Contract |
|---|---|
| Pachet și încărcare | POM-ul autonom coincide cu copia încorporată. `CodeSource` și SHA-256 identifică JAR-ul încărcat. |
| Exemple executabile | Valori stricte în Core, potrivirea în catalogul Mock, configurația Console, atribuirea în Test Kit și publicarea Reporting. |
| Controale negative | O bibliotecă lipsă sau un API indisponibil oprește compilarea. Core respinge și lipsa dependenței Jackson. |

Profilul cere pachetul și testele selectate. Pentru o singură bibliotecă, selectează modulul ei cu același profil. Debug UI are teste pe sursă în J0 și o verificare pe JAR-ul fizic în J1.

<a id="test-kit-as-library"></a>
<a id="test-kit-ca-bibliotecă"></a>
## Test Kit ca bibliotecă

Folosește [contractul Test Kit](ATF_Test_Kit_Library.md) și [ghidul consumatorului](../../lib/README.TestKit.md) pentru a adopta perechea în scope de test. J0 întreține testele bibliotecii, iar fiecare consumator își califică propria integrare.
