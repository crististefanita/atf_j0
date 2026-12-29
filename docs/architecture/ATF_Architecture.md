<a id="atf-java-architecture"></a>
<a id="arhitectura-atf-java"></a>
# Arhitectura ATF Java

J0 deține platforma Java reutilizabilă. Shop și AutoEx o folosesc prin contracte distincte de aplicație. Reactorul păstrează exact cele 13 module existente.

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

| Întrebare | Punct de plecare | Ce găsești |
| --- | --- | --- |
| Unde este implementată o responsabilitate? | [Responsabilitățile modulelor](#liabilities) | Identifică modulul sursă și consumatorii lui. |
| Cum ajunge un scenariu la verdict? | [Execuție și dovezi](#flow-of-an-application) | Urmărește configurarea, observarea, validarea și raportarea. |
| Ce rulez după o modificare? | [Strategia de testare](../execution/ATF_TestingStrategy.md#choosing-the-level) | Alege verificarea care poate observa modificarea. |
| Cum adopt o bibliotecă? | [Bibliotecile platformei](ATF_Platform_Libraries.md) | Verifică proprietarul sursei, distribuția și acceptanța în proiectul consumator. |

<a id="plugin-map-platform-and-consumers"></a>
<a id="harta-modulelor-platformă-și-consumatori"></a>
<a id="reusable-platform-relative-to-the-composition-point"></a>
<a id="platforma-reutilizabilă-față-de-punctul-de-compunere"></a>
<a id="liabilities"></a>
<a id="responsabilități"></a>
## Platforma și responsabilitățile modulelor

| Modul | Responsabilitate |
| --- | --- |
| [atf-core](../../atf-core/README.md) | Configurație tipizată, execuția cererilor, porturi de transport și politici de rulare. |
| [atf-validation](../../atf-validation/README.md) | Compară observațiile cu așteptările și publică un verdict neutru. |
| [atf-mock](../../atf-mock/README.md) | Furnizează transport determinist și un catalog de răspunsuri. |
| [atf-console](../../atf-console/README.md) | Formatează pentru consolă evenimentele de stare și de diagnosticare. |
| [atf-reporting](../../atf-reporting/README.md) | Construiește sesiuni de raportare, modele neutre de audit și HTML. Nu are dependențe ATF de producție. |
| [atf-ui](../../atf-ui/README.md) | Furnizează sesiuni Playwright și observații neutre din interfață și rețea. |
| [atf-debug-ui](../../atf-debug-ui/README.md) | Servește pentru inspecția în browser un artefact HTML existent, doar în citire. |
| [atf-test-kit](../../atf-test-kit/README.md) | Deține adnotările de test și suportul pentru inițializare, revenire și curățare. |
| [atf-governance-kit](../../atf-governance-kit/README.md) | Deține verificările reutilizabile pentru surse, documentație și politici de modificare. |
| [atf-test-practice-shop](../../atf-test-practice-shop/README.md) | Deține fluxurile Shop, datele de test și scenariile aplicației. |
| [atf-test-auto-ex](../../atf-test-auto-ex/README.md) | Deține fluxurile AutoEx, datele de test și scenariile aplicației. |
| [atf-tests](../../atf-tests/README.md) | Verifică granițele platformei, clasificarea suitelor și guvernanța proiectului. |
| [atf-reporting-tests](../../atf-reporting-tests/README.md) | Verifică integrarea raportării și inspecția în browser cu date controlate. |

### Dependențe Maven directe

Tabelul arată dependențele directe ale fiecărui modul de aplicație. Guvernanța reactorului inspectează sursele și fișierele POM prin propriile verificări.

| Consumator | `compile` | `test` |
| --- | --- | --- |
| Shop | Core, Console, Reporting, UI | Test Kit |
| AutoEx | Core, Reporting, UI | Console, Test Kit |

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
<a id="shared-platform-libraries"></a>
<a id="bibliotecile-comune-ale-platformei"></a>
### Distribuția bibliotecilor

J0 deține sursele și testele native. Fiecare consumator califică versiunea binară adoptată prin propriile scenarii și propria configurație. Consultă [contractul Core](ATF_Core_Consumer.md), [contractul bibliotecilor](ATF_Platform_Libraries.md) și [contractul Test Kit](ATF_Test_Kit_Library.md).

<a id="flow-of-an-application"></a>
<a id="fluxul-unei-cereri"></a>
## Execuție și dovezi

Scenariul furnizează rezultatul așteptat. Executorul furnizează faptele observate. Validarea le compară, iar raportarea păstrează verdictul și dovezile.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Input["Configurație tipizată"] -->|selectează| Execution["Execuția scenariului"]
    Execution -->|înregistrează| Facts["Fapte observate"]
    Intent["Rezultat așteptat"] -->|definește| Check["Validarea contractului"]
    Facts -->|furnizează| Check
    Check -->|publică| Report["Dovezi în raport"]
```

<details>
<summary><strong>Legendă — execuție și dovezi</strong></summary>

- Configurația selectează transportul și furnizează setări de rulare independente.
- Observarea surprinde cererile executate sau starea din browser. Așteptările provin din contractul scenariului.
- Validarea publică rezultatul comparației și verdictul. Raportarea redă dovezile înregistrate.

</details>

<details>
<summary><strong>Referințe — execuție și dovezi</strong></summary>

[Execuție API](../practices/ATF_Api_Test_Guide.md) · [Contractul de captură](../reporting/ATF_Evidence_Capture_Contract.md) · [Contractul de raportare](../reporting/ATF_Reporting_Contract.md)

</details>

<a id="consignee-and-acceptance-boundary-profiles"></a>
<a id="profile-de-transport-și-boundary-ul-acceptance"></a>
<a id="roundtrack-vocabulary"></a>
<a id="vocabularul-rutelor"></a>
<a id="configuration-and-snapshot"></a>
<a id="configurație-și-snapshot"></a>
### Configurație și transport

- Încărcătoarele validează YAML și suprascrierile explicite la compunere. Componentele primesc setări imutabile și tipizate.
- `acceptance` este politica implicită de transport și folosește date simulate controlate. Execuția API live cere activare explicită și declararea adresei de bază.
- `Paths` păstrează vocabularul rutelor. Catalogul de scenarii definește operația și autentificarea, iar executorul primește cererea deja compusă.

Consultă [încărcătorul de configurație](../../atf-core/src/main/java/atf/core/config/source/ApiBootstrapConfigurationLoader.java) și [ghidul de testare API](../practices/ATF_Api_Test_Guide.md).

<a id="liability-limits-of-api-tests-and-audit-ui"></a>
<a id="limitele-de-responsabilitate-ale-testelor-api-și-auditului-ui"></a>
<a id="ui-traffic-capture-and-selection"></a>
<a id="capturarea-și-selecția-traficului-ui"></a>
### Observații UI și auditul rapoartelor

- `atf-ui` deține primitivele de captură și selecție. Aplicația furnizează criteriile cauzale și definește rezultatul așteptat.
- `UI_ONLY` folosește starea observată în interfață. `UI_API` adaugă schimburile eligibile din browser, corelate cu acțiunea și selectate de consumator.
- Auditul raportului citește un artefact existent. Testele de integrare a raportării folosesc date, așteptări și observații DOM independente.

Consultă [modulul UI](../../atf-ui/README.md#inspectorul-de-rețea--limită-generică-de-responsabilitate), [contractul cauzal AutoEx](../../atf-test-auto-ex/README.md#boundary-ul-cauzal-pentru-ui_api) și [contractul de audit integrat](../reporting/ATF_Inline_Audit_Contract.md).

<a id="lifetime-cycle-and-responsibilities"></a>
<a id="ciclu-de-viață-și-responsabilități"></a>
## Ciclul de viață al scenariului

Test Kit coordonează alocarea și eliberarea resurselor în ordine inversă. Ciclul de viață stabilește precedența verdictelor, iar rendererul afișează rezultatele înregistrate.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Setup["Pregătire"] -->|pregătește| Body["Corpul testului"]
    Body -->|furnizează| Verdict["Verdict observat"]
    Verdict -->|înregistrează| Evidence["Dovezi în raport"]
    Body -->|eliberează| Cleanup["Curățare"]
    Setup -.->|deține| Cleanup
```

<details>
<summary><strong>Legendă — ciclu de viață și responsabilități</strong></summary>

- Pregătirea înregistrează propriile precondiții și schimburile capturate. Validarea UI aparține corpului testului.
- Validarea unui contract API direct aparține cererii evaluate. Observațiile UI și API pot fi grupate la același punct de verificare al aplicației.
- Resursele alocate se eliberează în ordine inversă, inclusiv după o eroare.

</details>

<details>
<summary><strong>Referințe</strong></summary>

[Suportul ciclului de viață](../../atf-test-kit/README.md) · [Captura dovezilor](../reporting/ATF_Evidence_Capture_Contract.md)

</details>

<a id="architectural-contracts-checked-in-live-code"></a>
<a id="contracte-de-arhitectură-verificate-în-codul-live"></a>
<a id="namespaces-and-source-roots"></a>
<a id="namespace-uri-și-rădăcini-de-surse"></a>
<a id="oop-rules"></a>
<a id="reguli-oop"></a>
## Reguli de proiectare și verificare

- Separă responsabilitățile de transport, validare și redare. Compune adaptoarele la granița aplicației sau a testului.
- Folosește interfețe pentru o graniță concretă, cum ar fi transportul, raportarea, timpul sau curățarea. Păstrează starea de rulare locală sesiunii și scenariului.
- Citește rădăcinile surselor din POM și identifică proprietarii prin pachetele declarate. Verifică apelanții, resursele și clasificarea suitelor după o mutare.

<a id="semantic-parity-between-renderers-e"></a>
<a id="parity-semantică-între-renderer-e"></a>
<a id="controlled-evolution-and-reopening"></a>
<a id="evoluție-controlată-și-redeschidere"></a>
<a id="consumer-support-and-main-selections"></a>
<a id="suport-consumer-și-selecții-principale"></a>
<a id="testabilitate"></a>
### Alegerea dovezii potrivite

| Modificare | Responsabil pentru dovezi |
| --- | --- |
| Politică tipizată sau granița unui modul | [Testele platformei](../../atf-tests/README.md) și testele modulului responsabil. |
| Paritate între renderere sau interacțiune în raport | [Verificările semantice](../../atf-reporting-tests/src/test/java/atf/reporting/semantic/AtfReportSemanticSnapshotTest.java), apoi inspecția artefactului produs pentru o schimbare de interacțiune. |
| Comportamentul produsului | [Shop](../../atf-test-practice-shop/README.md) sau [AutoEx](../../atf-test-auto-ex/README.md), prin suita declarată. |

Folosește [ghidul de testare](../execution/ATF_TestingStrategy.md#inventarul-executabil-după-mutări-și-reclasificare) pentru selecțiile exacte. Când modificarea traversează o graniță verificată, actualizează contractul responsabil și demonstrează punctual respingerea și remedierea. Consultă [practicile de cod](../practices/README_Atf_CodeBestPractices.md) și [procedura de modificare a testelor](../governance/ATF_Test_Changes_Baseline.md).
