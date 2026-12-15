# ATF Mock Transport

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Mock livrează răspunsuri HTTP configurate pentru teste offline, prin portul `ApiTransport`. J0 întreține catalogul și regulile de potrivire. Consumatorul furnizează datele de test și verifică rezultatul.

[Catalog YAML](#yaml-configuration) · [Alegerea rutei](#matching-and-priority-of-routes) · [Probe native](#module-testing)

<a id="choice-and-diagnosis-of-transport"></a>
<a id="alegerea-și-diagnosticul-transportului"></a>
## Alegerea și diagnosticul transportului

| Situație | Unde verifici |
|---|---|
| Reproduci un schimb offline | Încarcă un catalog explicit sau folosește `AtfMockTransport.defaults()`. |
| Primești un răspuns de rezervă neașteptat | Consultă [regulile de potrivire](#matching-and-priority-of-routes). |
| Verifici serviciul real | Selectează `HttpClientTransport` și rulează acceptanța consumatorului. |
| Răspunsul Mock e corect, raportul diferă | Verifică [adaptorul consumatorului](../atf-reporting-tests/README.md#fidelitatea-query-ului-și-asocierea-mock). |

<a id="module-contract"></a>
<a id="contractul-modulului"></a>
## Contractul modulului

| Responsabil | Contract |
|---|---|
| Core | Portul HTTP și modelele pentru cerere și răspuns. |
| Mock | Catalogul imuabil, alegerea rutei și răspunsul finalizat. |
| Consumator | Alegerea transportului, reîncercările, aserțiunile și adaptoarele de raportare. |

`ApiResponse` conține statusul, antetele, corpul, durata și URL-ul furnizat. Durata este o metadată a răspunsului. Succesiunea schimburilor, anularea și finalizarea excepțională aparțin dublurilor de test ale consumatorului.

<a id="yaml-configuration"></a>
<a id="configurația-yaml"></a>
## Configurația YAML

Folosește `fromConfiguration(Path)` ca să alegi explicit catalogul. `fromProjectConfiguration()` caută sursele în ordinea de mai jos.

<a id="order-of-sources"></a>
<a id="ordinea-surselor"></a>
### Ordinea surselor

| Prioritate | Sursă |
|---:|---|
| 1 | Proprietatea JVM `atf.mock.config` |
| 2 | Variabila de mediu `ATF_MOCK_CONFIG` |
| 3 | `atf-mock.yaml` sau `atf-mock.yml` în directorul curent și în directoarele părinte |
| 4 | Catalogul încorporat |

O cale explicită invalidă oprește configurarea. Încărcătorul cere `mock.routes` și furnizează răspunsul implicit HTTP 500 dacă lipsește `mock.fallback`.

<a id="minimum-form-of-a-catalogue"></a>
<a id="forma-minimă-a-unui-catalog"></a>
### Catalog minim

```yaml
mock:
  routes:
    - method: GET
      path: /health
      status: 200
      duration: PT0.012S
      headers:
        Content-Type: application/json
      body: '{"status":"ready"}'
  fallback:
    status: 500
    body: '{}'
```

Statusul este în intervalul `100..599`. Folosește formatul ISO-8601 pentru durată, de exemplu `PT0.012S` pentru 12 ms.

<a id="matching-and-priority-of-routes"></a>
<a id="potrivirea-și-prioritatea-rutelor"></a>
## Potrivirea și prioritatea rutelor

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Request["Cerere"] -->|filtrează| Match["Rute eligibile"]
    Match -->|ordonează| Route["Prima rută"]
    Match -->|"nicio potrivire"| Fallback["Răspuns de rezervă"]
```

<details>
<summary><strong>Legendă — filtrare, ordonare și răspuns</strong></summary>

- Verifică toate condițiile din `ApiRequest`.
- Alege ruta eligibilă cu cele mai multe perechi query. Ordinea din catalog departajează egalitățile.
- Când mulțimea rutelor eligibile este goală, se livrează răspunsul de rezervă.

</details>

| Condiție | Regulă |
|---|---|
| Metodă și cale | Metoda se normalizează. Calea este exactă sau wildcardul global `/*`. |
| Profil de autentificare | Profilul exact din cerere sau wildcardul `*`. |
| Query | Cererea conține toate perechile cerute, inclusiv valorile repetate. |
| Antete cerute | Numele ignoră diferențele de majuscule. Valorile se potrivesc exact. |
| Corp | Pentru POST și PUT se aplică regulile JSON și de tip media. |

<a id="configurable-yaml-match"></a>
<a id="potrivire-configurabilă-prin-yaml"></a>
### Câmpuri YAML pentru potrivire

| Câmp | Utilizare |
|---|---|
| `query` | Un obiect sau o listă de perechi `name`/`value`. Lista păstrează valorile repetate sau goale. |
| `request-headers` | Condiții pentru antetele cererii. |
| `headers` | Antetele incluse în răspuns. |
| `auth-profile` | Etichetă de profil pentru potrivire. Păstrează credențialele în afara catalogului. |
| `request-body` | Valoarea JSON așteptată pentru POST și PUT. |

<a id="mime-and-payload-validity"></a>
<a id="mime-și-validitatea-payload-ului"></a>
## Tipul media și validitatea corpului

Pentru POST și PUT, modul implicit `json` cere un document JSON complet și un tip media JSON. `wrong-content-type` cere JSON valid și absența unui tip media JSON. Verifică ambele rezultate cu [MockMediaTypeContractTest](src/test/java/atf/mock/MockMediaTypeContractTest.java).

<a id="json-strictly-and-exact-numerical-fit"></a>
<a id="json-strict-și-potrivire-numerică-exactă"></a>
## JSON strict și numere exacte

Corpul așteptat se compară structural, pe documente JSON complete. Valoarea JSON null poate fi configurată explicit.

Valorile zecimale își păstrează precizia. [Probele numerice](src/test/java/atf/mock/json/MockNumericContractComponentTest.java) verifică precizia și răspunsul de rezervă.

<a id="vocaular-and-responsibilities"></a>
<a id="vocabulary-and-responsibilities"></a>
<a id="vocabular-și-responsabilități"></a>
## Vocabular și responsabilități

`MockRoute.key()` este o etichetă de diagnostic. Adaptorul consumatorului preia ruta selectată din schimbul executat.

[Probele de identitate](src/test/java/atf/mock/MockRouteIdentityTest.java) acoperă rutele distincte cu etichete asemănătoare. `MockRoutePaths` conține căile catalogului încorporat.

<a id="use-at-the-application-composition-point"></a>
<a id="utilizare-în-punctul-de-compunere-al-aplicației"></a>
## Configurarea transportului la compunere

Încarcă o singură dată catalogul, acolo unde consumatorul construiește executorul HTTP. Injectează transportul și păstrează aserțiunile în scenariu. [Ghidul consumatorului](../lib/README.Mock.md#minimal-example) conține un exemplu executabil.

<a id="module-testing"></a>
<a id="testarea-modulului"></a>
## Testarea modulului

| Nivel | Ce verifică |
|---|---|
| [Testele Mock](src/test/java/atf/mock/) | Încărcarea catalogului, potrivirea, JSON-ul exact și răspunsul de rezervă. |
| [Testul ghidului binar](src/test/java/atf/mock/guides/MockLibraryGuideIT.java) | Exemplul documentat pe perechea JAR/POM selectată. |
| [Integrarea Reporting](../atf-reporting-tests/README.md#fidelitatea-query-ului-și-asocierea-mock) | Consumatorul păstrează în raport schimbul selectat. |

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Verificare rapidă

Folosește o [copie izolată](../docs/execution/ATF_Build_And_Execution_Safety.md) cu JDK 21. Rulează proba transportului și construiește dependențele din reactor.

```powershell
mvn -B -ntp -pl atf-mock -am "-Dtest=AtfMockTransportTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="whats-left-outside-the-module"></a>
<a id="ce-rămâne-în-afara-modulului"></a>
## Acceptanța consumatorului

Rulează probele cu broker, dispozitiv, browser și HTTP real în consumatorul care le deține. Mock furnizează transportul pentru teste offline. Consumatorul răspunde de dovezile execuției respective.

<a id="library-publication"></a>
<a id="publicarea-bibliotecii"></a>
## Publicarea bibliotecii

J0 întreține sursa și califică perechea JAR/POM. Fiecare consumator declară versiunea selectată și verifică perechea instalată. [Contractul de publicare al platformei](../docs/architecture/ATF_Platform_Libraries.md) explică inițializarea și acceptanța binară.

<a id="related-documents"></a>
<a id="documente-asociate"></a>
## Documente asociate

- [Portul HTTP din Core](../atf-core/README.md)
- [Ghidul de integrare](../lib/README.Mock.md)
- [Feedback Mock](../docs/feedback/libraries/ATF_Mock_Feedback.md)
