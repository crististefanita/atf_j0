<a id="atf-java-documentation"></a>
<a id="documentația-atf-java"></a>
# Documentația ATF Java

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

J0 întreține bibliotecile comune, contractele și testele lor. Alege ruta după ce vrei să înțelegi sau să schimbi.

| Dacă vrei să… | Începe aici |
|---|---|
| Găsești responsabilul unui modul sau comportament | [Harta reactorului](architecture/ATF_Architecture.md) · [Atlasul de context](architecture/ATF_Context_Atlas.md) |
| Scrii sau rulezi un test | [Strategia de testare](execution/ATF_TestingStrategy.md) · [Selecții de rulat](execution/ATF_TestingGuide.md) · [Proiectarea testelor API](practices/ATF_Api_Test_Guide.md) |
| Înțelegi un raport sau o captură | [Semantica raportului](reporting/ATF_Reporting_Contract.md) · [Contractul de afișare](reporting/ATF_Reporting_Display_Contract.md) · [Capturarea dovezilor](reporting/ATF_Evidence_Capture_Contract.md) |
| Integrezi o bibliotecă publicată | [Catalogul bibliotecilor](../lib/README.md) · [Contractul de distribuție](architecture/ATF_Platform_Libraries.md) |
| Verifici o regulă sau semnalezi o lacună | [Standarde de inginerie](practices/README_Atf_BestPractices.md) · [Governance Kit](governance/ATF_Governance_Library.md) · [Registrul de feedback](feedback/README.md) |

<a id="core-diagram"></a>
<a id="diagramă-de-bază"></a>
## De la schimbare la dovadă

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Change["Schimbare"] -->|identifică| Owner["Modul responsabil"]
    Owner -->|alege| Check["Testul minim"]
    Check -->|păstrează| Evidence["Dovadă păstrată"]
```

<details>
<summary><strong>Legendă — responsabil, verificare și dovadă</strong></summary>

- **Responsabilul:** harta reactorului și ghidul modulului arată cine întreține comportamentul.
- **Verificarea:** alege cel mai mic test care demonstrează schimbarea. Folosește browserul când verifici comportamentul afișat.
- **Dovada:** păstrează verdictele native în spațiul de execuție și dosarele calificate în release. Înregistrează lacunele la responsabil.

</details>

<a id="recommended-reading-order"></a>
<a id="ordinea-recomandată-de-lectură"></a>
## Contracte și aprofundare

| Subiect | Documente de referință |
|---|---|
| Arhitectură și limitele bibliotecilor | [Index de arhitectură](architecture/README.md) · [README-ul proiectului](../README.md) |
| Execuție și spațiu de lucru izolat | [Index de execuție](execution/README.md) · [Harta spațiilor de lucru](execution/ATF_Workspace_Synchronization.md#workspace-map) |
| Sursa și contractele Reporting | [Index Reporting](reporting/README.md) · [Context portabil al bibliotecii](../atf-reporting/docs/README.md) · [Atlasul codului Reporting](../atf-reporting/src/main/java/atf/reporting/README.md) |
| Practici și modificarea testelor | [Practici de inginerie](practices/README.md) · [Index de guvernanță](governance/README.md) |
| Evaluare AI | [Propunerea de design](architecture/ATF_AI_Evaluation_Design.md) · [Comparator implementat](../atf-validation/README.md#ai-comparator--implemented-contract) · [Criterii deschise ale evaluatorului](https://github.com/crististefanita/atf_j1/blob/main_RO/docs/feedback/README_AI_Evaluation.md#gap-uri-rămase-pentru-evaluator) |

<a id="change-workflow-for-every-change"></a>
<a id="regula-de-lucru-pentru-orice-schimbare"></a>
<a id="promotional-rule"></a>
<a id="regula-de-promovare"></a>
## Cum lucrăm la o schimbare

Verifică întâi contractul publicat și codul, apoi lucrează într-o copie izolată. Califică schimbarea cu testele modulului responsabil. Documentează rezultatul stabil în ghidul modulului și păstrează dovezile lângă pachetul sau rularea calificată.

[Regulile spațiului de lucru](execution/ATF_Workspace_Rules.md) · [Execuție sigură](execution/ATF_Build_And_Execution_Safety.md) · [Păstrarea dovezilor](execution/ATF_Workspace_Synchronization.md#release-evidence-retention)

<a id="documentation-rules"></a>
<a id="reguli-de-documentație"></a>
<a id="how-do-you-check-the-index"></a>
<a id="cum-verifici-indexul"></a>
### Verificarea documentației

Standardul stabilește forma documentelor, a diagramelor și a feedback-ului. Guvernanța reactorului verifică linkurile, ancorele și structura README-urilor.

[Standardul documentației](practices/README_Atf_DocumentationBestPractices.md) · [Rularea verificărilor de guvernanță](../atf-tests/README.md#verificare-rapidă)

<a id="mandatory-verification-for-the-rated-ui-ratio"></a>
<a id="verificare-obligatorie-pentru-raportul-ui-randat"></a>
<a id="mandatory-verification-of-the-rendered-ui-report"></a>
<a id="short-vocabulary"></a>
<a id="vocabular-scurt"></a>
### Rapoarte afișate

Verifică în browser modificările de DOM, aranjare, expandare și afișare a dovezilor. Contractul semantic explică cine răspunde de scenariu, fază, validare și dovezi.

[Semantica raportului](reporting/ATF_Reporting_Contract.md) · [Testul în browser](execution/ATF_TestingGuide.md#run-a-selection)

<a id="core-as-library---owner-and-deployment"></a>
<a id="core-ca-bibliotecă--owner-și-deployment"></a>
<a id="library-distribution-contracts"></a>
### Distribuție

J0 califică perechile JAR/POM. Fiecare consumator verifică perechea pe care o încarcă și păstrează propria acceptare.

[Contractul de consum Core](architecture/ATF_Core_Consumer.md) · [Dovezi de release](../release/README.md)
