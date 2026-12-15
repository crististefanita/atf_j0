<a id="atf-government---source-or-binary-deployment"></a>
<a id="guvernanță-atf--deployment-sursă-sau-binar"></a>
# Guvernanță ATF — deployment sursă sau binar

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Acest pachet adaptează suprafața inspectată, păstrând regulile și selecția suitei. Producătorul verifică sursele Core/Reporting; consumerul verifică biblioteca publicată și încărcată, fără surse fictive ori teste dezactivate.

<a id="catalogue-declared"></a>
<a id="catalogul-declarat"></a>
## Catalogul declarat

Catalogul este declarat prin Maven; un modul ori POM lipsă rămâne refuzat.

| Profil | Module live | Harness explicit în TMP |
|---|---:|---:|
| sursă Core/Reporting/Governance Kit | 13 | inclus |
| trasee cu Core binar | 9 | 10 |
| foundation cu Core sursă (fixture) | 8 | 9 |
| Eventuate cu Core binar, fără UI | 7 | 8 |

`atf.consumer.profile=foundation` exclude Shop/AutoEx; absența directoarelor nu selectează profilul, iar harness-ul nedeclarat nu este acceptat.

- Verificați perechea fizică JAR/POM la calea declarată de proiect. Fișierele perechii rămân alăturate.
- `lib/` conține ghidurile, `library-provenance.json` și pachetele la căile declarate.
- Verificați separat hash-urile, POM-ul inclus, dependențele bytecode și identitatea CodeSource încărcată.
- Calificarea producătorului nu reprezintă execuția testelor consumatorului.

| Intrare | Responsabilitate | Probă |
|---|---|---|
| [GovernanceDeployment](GovernanceDeployment.java) | catalog Maven strict și documente reale pentru fiecare deployment | [module și ținte](GovernanceDeploymentTest.java) |
| [CoreGovernanceSurface](core/CoreGovernanceSurface.java) | POM parentless, Core JAR/POM pair, ownership bytecode și identitate încărcată | [mutanți Core](core/CoreGovernanceSurfaceTest.java) |
| [ReportingGovernanceSurface](ReportingGovernanceSurface.java) | POM, ownership, proveniență și dependențe din sursă/JAR | [proveniență și mutanți](ReportingGovernanceSurfaceTest.java) |
| [DeploymentFixture](DeploymentFixture.java) / [BinaryReportingFixture](BinaryReportingFixture.java) | fixture-uri private, cu mutații izolate | fără schimbarea sursei producătorului, cache-ului ori JAR-ului live |

<a id="elaboration-of-the-surface"></a>
<a id="alegerea-suprafeței"></a>
## Alegerea suprafeței

- Un harness declarat păstrează integral auditurile surselor și fișierele cerute.
- Un harness extern cere absența modulului și a namespace-urilor sale din toate
  sursele locale; exemplele din literali nu sunt confundate cu declarații Java.
- Probele negative refuză fixture-ul declarat lipsă, sursa shadow și copii în
  Core/AutoEx. Contractele Reporting se execută separat pe JAR în TMP.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Maven["Declarație Maven"] -->|validează| Model["Perimetru strict"]
    Model -->|modul sursă| Source["Java + POM<br/>producător"]
    Model -->|coordonată externă| Binary["JAR + POM<br/>consumer"]
    Source -->|protejează| Rules["Aceleași boundary-uri"]
    Binary -->|protejează| Rules
```

<details>
<summary><strong>Legendă — adaptare cu refuz explicit</strong></summary>

- Perimetrul păstrează catalogul canonic; nu elimină automat module lipsă.
- Reporting binar cere versiune explicită și respinge sursa shadow din reactor.
- Sursa păstrează probele lexicale și layout-ul Java; binarul verifică clasele,
  POM-ul, proveniența, CodeSource-ul și dependențele prin `jdeps` din JDK.
- Muchiile descriu alegerea dovezii; nu sunt dependențe Maven suplimentare.

</details>

<a id="invariants-and-limits"></a>
<a id="invariante-și-limite"></a>
## Invariante și limite

- Foundation refuză profile necunoscute, override pe sursa Reporting, module comune lipsă și surse shadow Shop/AutoEx, inclusiv namespace-uri ascunse în alte module.
- Guard-urile aplicațiilor verifică sursa declarată sau excluderea explicită; fixture-urile negative rămân active în ambele profile. Geometria absentă din deployment este probată cu YAML/README private în TMP.

- Ținta Reporting din producător rămâne README-ul său; J1 validează atlasul
  binar și ghidul consumerului, prin aceleași validatoare.
- Un required file rămâne fișier regulat; un director nu îl poate satisface.
  Absența unui owner și interdicția unui director rămân verificări distincte.
- Hash-urile din proveniența unică leagă JAR-ul, POM-ul și intrările producătorului; POM-ul embedded
  trebuie să coincidă cu cel distribuit. CodeSource-ul refuză alt binar încărcat.
- POM curat nu justifică bytecode dependent de Core, Validation, Kit ori JUnit;
  proba ascunde o referință Core într-un JAR fixture și cere detectarea ei.
- Catalogul native inclus în proveniență este o declarație verificată prin hash, nu execuția testelor
  Java în consumer. Auditul sursei și regresiile native rămân la producător.
- Mutantul documentar schimbă doar numărul declarat; fixture-urile 10/11/12
  păstrează POM-ul și verifică separat scope-ul Kit și afirmațiile duplicate/lipsă.
- `jdeps` este parte din JDK-ul necesar verificării; lipsa lui este refuz,
  fără fallback la un control textual mai slab.

<a id="maintenance"></a>
<a id="întreținere"></a>
## Întreținere

O schimbare de packaging actualizează catalogul, dovada și ambele deployment-uri în același increment. Retragerea Reporting Tests cere decizie și acceptanță separate; nu este activată prin absența unui director sau prin această adaptare.

<a id="core-source-or-binary"></a>
<a id="core-sursă-sau-binar"></a>
## Core sursă sau binar

`atf.core.version` selectează explicit Core extern; simpla dispariție a directorului nu poate micșora catalogul. Consumerii refuză orice director Core shadow, inclusiv fără POM, și orice fișier suplimentar în lib.

J0 verifică în continuare stilul și implementarea sursei Core. J1–J6 verifică POM-ul și clasele publicate, dependențele bytecode și hash-ul CodeSource; [Core contract](../../../../../../../../../docs/architecture/ATF_Core_Consumer.md) separă aceste probe.

## Governance Kit — integrare și limite

Producătorul sursă are 13 module. Profilele binare exclud sursele Governance Kit și declară explicit `atf.governancekit.version`; lipsa unui director nu poate selecta un profil mai mic. [Contractul bibliotecii](../../../../../../../../../docs/governance/ATF_Governance_Library.md) descrie distribuirea, wrapper-ele native și dovezile distincte.
