<a id="atf-libraries---j0-source-and-maintenance"></a>
<a id="biblioteci-atf--sursă-și-mentenanță-j0"></a>
# Biblioteci ATF — sursă și mentenanță J0

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

J0 deține bibliotecile Core, Reporting, Console, Mock, Test Kit, Debug UI și Governance Kit: cod, API, teste, împachetare și feedback. Codul rămâne în modulele sursă ale acestui proiect; consumerii ATF reutilizează perechile JAR/POM verificate.

<a id="usage-guidelines"></a>
<a id="ghiduri-de-utilizare"></a>
## Ghiduri de utilizare

| Bibliotecă | Ce oferă | Folosiți-o pentru |
|---|---|---|
| [Core](README.Core.md) | HTTP, configurație, JSON, redactare și lifecycle | Mecanisme comune și adaptoare neutre. |
| [Governance Kit](README.Governance.md) | Algoritmi de documentație și surse | Profile și wrapper-e locale. |
| [Reporting](README.Reporting.md) | Extent/fallback, aserțiuni și dovezi UI/API | Rapoarte auditabile din observațiile consumerului. |
| [Console](README.Console.md) | Evenimente și diagnostic configurabil | Urmărirea execuției în Maven și IntelliJ. |
| [Mock](README.Mock.md) | Transport HTTP determinist | Componente și contracte offline, cu catalog propriu. |
| [Test Kit](README.TestKit.md) | `atf-test-kit` · audit și lifecycle JUnit neutru | Clasificare, comparații și suportul testelor. |
| [Debug UI](README.DebugUi.md) | `atf-debug-ui` · acces read-only prin loopback la un artifact HTML existent | Inspectează rapoarte generate în browser local; nu generează rapoarte și nu califică journey-uri. |

<a id="maintenance-and-feedback"></a>
<a id="mentenanță-și-feedback"></a>
## Mentenanță și feedback

| Bibliotecă | Codul întreținut în J0 | Backlog canonic în J0 |
|---|---|---|
| Core | [atf-core](../atf-core/README.md) | [Feedback](../docs/feedback/ATF_Core_Feedback.md) |
| Reporting | [atf-reporting](../atf-reporting/README.md) | [Feedback](../docs/feedback/ATF_Reporting_Feedback.md) |
| Consolă | [atf-console](../atf-console/README.md) | [Feedback](../docs/feedback/libraries/ATF_Console_Mock_Feedback.md) |
| Mock | [atf-mock](../atf-mock/README.md) | [Feedback](../docs/feedback/libraries/ATF_Console_Mock_Feedback.md) |
| Test Kit | [atf-test-kit](../atf-test-kit/README.md) | [Feedback](../docs/feedback/ATF_Common_Test_Support_Feedback.md) |
| Governance Kit | [atf-governance-kit](../atf-governance-kit/README.md) | [Feedback](../docs/feedback/ATF_Governance_Library_Feedback.md) |
| Debug UI | [atf-debug-ui](../atf-debug-ui/README.md) | [Index feedback](../docs/feedback/README.md#biblioteci-comune) |

[Registrul J0](../docs/feedback/README.md#biblioteci-comune) este punctul de intrare pentru toate proiectele. Regresiile generice de compoziție și randare Reporting rămân în [atf-reporting-tests](../atf-reporting-tests/README.md); celelalte teste native stau lângă implementarea bibliotecii. J1 este primul consumer binar Debug UI; J2–J7 își păstrează cataloagele locale existente până la o livrare revizuită separat și acceptanță locală.

<a id="working-flow"></a>
<a id="fluxul-de-lucru"></a>
## Fluxul de lucru

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Owner["J0<br/>cod · teste · feedback"] -->|împachetează| Pair["Candidat verificat<br/>JAR + POM"]
    Pair -->|sincronizează| Consumer["Consumatori ATF<br/>adaptoare + acceptanță"]
    Consumer -.->|feedback bibliotecă| Owner
```

<details>
<summary><strong>Legendă — implementare comună, acceptanță separată</strong></summary>

- Săgețile continue descriu livrarea unui candidat; săgeata punctată întoarce constatările la J0.
- J0 deține remedierea comună și regresia permanentă. Consumerul furnizează reproducerea și verifică integrarea binarului în propriul domeniu.
- Diagrama descrie responsabilități și livrări, nu module Maven suplimentare ori copierea surselor în consumeri.

</details>

<a id="only-one-requirement-with-evidence"></a>
<a id="o-singură-cerință-cu-dovezi"></a>
## O singură constatare cu dovezi

- Consemnați în J0 proiectul, coordonata/hash-ul efectiv, selecția/profilul, rezultatul așteptat și observat, reproducerea minimă și dovezile păstrate.
- Dacă originea este neclară, păstrați o singură constatare neconfirmată în J0 până la izolare; nu copiați checklist-ul în fiecare proiect.
- Regulile de business, capturarea Android, modelele ASR și infrastructura brokerului rămân la ownerul consumerului. Un task demonstrat exclusiv local se mută acolo cu o trimitere scurtă din criteriul inițial.
- Închideți criteriul numai după controlul negativ, regresia corectată și acceptanța relevantă; păstrați contractul stabil în documentație, fără ToDo-uri rezolvate sau cronologii de release.

<a id="timing-and-governance"></a>
<a id="sincronizare-și-guvernanță"></a>
## Sincronizare și guvernanță

1. Comparați codul live și schimbările locale înainte de modificare; păstrați bazele Git și configurația fiecărui proiect.
2. Corectați în J0 și adăugați regresia permanentă la owner; construiți și verificați sursa/JAR-ul într-un staging TMP propriu.
3. Distribuiți același candidat către consumerii afectați: o pereche curentă per bibliotecă, cu proveniența actualizată și istoricul original păstrat.
4. Revalidați independent fiecare consumer și promovați selectiv prin guard-ul Core. Un rezultat din J1 nu devine automat dovadă pentru J2, J3 sau J4.

| Control | Contract |
|---|---|
| Inventar consumer | J1 selectează șapte perechi JAR/POM, acest index și șapte ghiduri direct în `lib`; ceilalți consumeri își păstrează cataloagele selectate. Fără versiuni suplimentare, depozit imbricat sau note de release. |
| Dependențe | Console c3 și Mock m3 imuabile păstrează Core c5 în POM. Guvernanța locală admite numai substituția c5→c6 revizuită; schimbarea unei publicații cere o pereche JAR/POM nouă, fără editarea izolată a POM-ului. |
| Identitate | Coordonate din POM; hash-uri și proveniență la rădăcină; POM-ul încorporat coincide cu perechea publicată. |
| Încărcare | CodeSource indică JAR-ul fizic; sursele paralele și harness-urile native nu revin în consumer. |
| Teste | [Exemple JAR/POM](../docs/architecture/ATF_Platform_Libraries.md#ghiduri-executabile-pe-publicația-binară) în J0; acceptanță locală la consumer. |
| Raportare | Preview implicit 240, assert-uri auditabile și colapsabile, cadre complete; proba mock/componentă nu certifică un device, broker sau ASR real. |

În J0, acest director este registrul de mentenanță; nu înlocuiește modulele sursă și nu găzduiește output-uri de build. [Contractul tehnic](../docs/architecture/ATF_Platform_Libraries.md) și [sincronizarea workspace-urilor](../docs/execution/ATF_Workspace_Synchronization.md) detaliază publicarea.

Punctele de intrare ale proiectelor sunt reunite în [harta workspace-urilor](../docs/execution/ATF_Workspace_Synchronization.md#workspace-map).

<a id="consumer-guides"></a>

## Ghidurile consumerilor

[J1 · Shop / AutoEx](https://github.com/crististefanita/atf_j1/blob/main_RO/lib/README.md) ·
[J2](https://github.com/crististefanita/atf_j2/blob/HEAD/lib/README.md) ·
[J3](https://github.com/crististefanita/atf_j3/blob/main/lib/README.md) ·
[J4 · Whist](https://github.com/crististefanita/whist/blob/main_RO/lib/README.md) ·
[J5 · Rentz](https://github.com/crististefanita/rentz/blob/main/lib/README.md) ·
[J6 · Hold’em](https://github.com/crististefanita/atf_j6/blob/main/lib/README.md) ·
[J7 · Chess](https://github.com/crististefanita/chess/blob/main_RO/lib/README.md) ·
[J8 · JUnit](https://github.com/crististefanita/atf_j8/blob/HEAD/lib/README.md)

Fiecare ghid descrie integrarea bibliotecilor în propriul proiect; versiunile, proveniența și acceptanța rămân locale.
