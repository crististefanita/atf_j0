# Biblioteca de guvernanță — distribuire și acceptanță

## Pe scurt

Biblioteca comună separă mecanismul de politică: o corecție a algoritmului se întreține o singură dată, iar fiecare proiect își verifică propriile cerințe. [Ghidul binar](../../lib/README.Governance.md) descrie coordonata și integrarea.

- Producătorul califică perechea Maven selectată. Fiecare consumator verifică JAR-ul încărcat și rulează probele native.
- Verificarea tabelelor compacte emite `DOC-TABLE-FIT` când o secvență de text vizibil depășește bugetul coloanei. [Contractul tabelelor compacte](../../atf-governance-kit/README.md#mecanisme-și-politică-locală)
- Proiectul alege comanda, termenul și capturarea pentru admiterea înainte de compilare și oprirea proceselor deținute.

| Nivel | Comun | Local |
|---|---|---|
| Documentație | Structură, stil, proză, diagrame și legături | Limbă, inventar și excepții aprobate |
| Tabele de dovezi | Rânduri vizibile, acoperire unică a cheilor și admiterea surselor pe coloană | Antete acceptate, chei așteptate și proprietarii surselor |
| Surse | Rădăcini literale, proiecții lexicale și fapte structurale în lot | Graful modulelor, excluderi și regulile aplicației |
| Proprietate strictă în Maven | Admiterea ordonată a modulelor, rădăcini Java obligatorii și fișiere în afara proprietarilor declarați | Lista modulelor și numele directoarelor excluse |
| Modificarea testelor | [Admitere Git și recipise native](../../atf-governance-kit/README.md#controalele-schimbărilor-de-teste) pentru Surefire, TRX, Node.js și pytest | Căi protejate, controalele responsabililor și selecții native |
| Acceptanță | Intrări obligatorii și diagnostice cu hint-uri | Wrapper-e JUnit și selecție de suită |
| Distribuire | JAR/POM identificat și ghid versionat | Integrarea și verificarea binarului încărcat |

## Fluxul de verificare

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Policy["Profil local"] -->|configurează| Scan["Governance Kit<br/>reguli comune"]
    Input["Inventar explicit"] -->|furnizează| Scan
    Scan -->|explică| Finding["Constatări + hint-uri"]
    Finding -->|informează| Wrapper["Wrapper JUnit local"]
    Wrapper -->|verifică| Verdict["Verdict + dovezi"]
```

<details>
<summary><strong>Legendă — responsabilități și rezultat</strong></summary>

- Săgețile urmăresc datele: inventarul și profilul intră în algoritm, iar constatările ajung la testul local.
- Biblioteca descrie încălcarea și remedierea; wrapper-ul decide verdictul folosind și cerințele locale.
- Schema descrie procesul de guvernanță, nu execuția scenariilor aplicației.

</details>

<details>
<summary><strong>Referințe — surse ale contractului</strong></summary>

- [POM-ul proiectului](../../pom.xml) declară bootstrap-ul și versiunea livrată.
- [Ghidul de integrare](../../lib/README.Governance.md) separă mecanismele comune de responsabilitățile locale.

</details>

<a id="essential-rule-proofs"></a>
## Ce demonstrează testele esențiale

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Valid["Probă validă"] -->|trece| Rule["Regulă comună"]
    Change["Încălcare controlată"] -->|exersează| Rule
    Rule -->|raportează| Refusal["Diagnostic așteptat"]
    Profile["Profil local"] -->|selectează| Wrapper["Test nativ"]
    Rule -->|rulează în| Wrapper
    Wrapper -->|înregistrează| Report["Rezultat original"]
```

<details>
<summary><strong>Legendă — proba regulii și acceptarea locală</strong></summary>

- Producătorul pornește de la o probă validă, introduce o încălcare, verifică diagnosticul și restabilește acceptarea.
- Consumatorul selectează regulile aplicabile și verifică raportul nativ după propriul profil.
- [Ciclul de revizie](ATF_Test_Changes_Baseline.md#lifecycle) atribuie `ACTIVE` schimbării propuse și `VERIFIED` recipisei native admise. CI declară propria selecție de teste.

</details>

| Regulă | Încălcare controlată | Dovadă așteptată |
|---|---|---|
| Ediții ale documentației | Schimbă un fișier sursă comun într-o ediție | [Comanda de publicare](../../atf-tests/tools/documentation-editions.test.mjs) refuză rularea și indică fișierul. |
| Selecția de arhitectură | Omite un test obligatoriu din suita completă | [Verificarea selecției](../../atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java) indică exact clasa lipsă. |
| Dovada reviziei | Refolosește o recipisă pentru același arbore pe alt istoric sau în alt proiect | [Verificarea Git](../../atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java) semnalează diferența de sursă. |

<a id="git-review-in-ci"></a>
### Revizia Git în CI

[Fluxul de revizie J0](../../.github/workflows/test-change-review.yml) rulează testul nativ pentru revizia selectată. În `review_base`, indică SHA-ul complet al commitului revizuit, anterior candidatului în istoricul Git.

| Intrare sau rezultat | Ce folosești |
|---|---|
| Sursa recipisei | `receipt_run_id` identifică rularea anterioară a producătorului din același proiect. |
| Arhiva producătorului | `test-change-receipts` păstrează fiecare recipisă în directorul ei SHA-256. |
| Dovada reviziei | Domeniul, codurile de ieșire, diagnosticul și raportul Surefire original păstrate de rulare. |

Păstrează `receipt.properties`, `scope.properties` și fișierele XML numerotate pentru acceptare și refuz în fiecare director de recipisă. Pentru un control `VERIFIED`, rularea de revizie descarcă artefactul producătorului și validează amprenta recipisei, proiectul Git, modificările revizuite și istoricul candidatului.

Consumatorii își aleg căile protejate, executorul și arhiva. [Ciclul recipisei](ATF_Test_Changes_Baseline.md#lifecycle) · [Rulări de calificare](../../release/source-admission/README.md#cross-run-receipt-admission)

<a id="historical-baseline-replay"></a>
### Reverificarea controalelor istorice

| Situație | Acțiune |
|---|---|
| Revizia selectează o bază istorică | Identifică unicul control neexpirat pentru schimbarea protejată la baza exactă. |
| Controlul selectat are recipisa originală | Restaurează arhiva după amprentă și valideaz-o pe sursa revizuită. |
| Controlul selectat nu mai are recipisa originală | Recalifică perimetrul cerut cu un control `ACTIVE` și păstrează rapoartele native originale de acceptare și refuz. |

O proiecție diferită a sursei cere o revizie separată. [Dovada auditului](../../release/source-admission/README.md#historical-baseline-replay)

## Granițe și personalizare

Modulul `atf-governance-kit` este producătorul: cod comun în `src/main`, teste native și fixture-uri negative în `src/test`. POM-ul său nu moștenește reactorul; dependența Core c6 fixează analiza lexicală livrată, independent de Core-ul sursă al reactorului.

- Profilul declară explicit limba și cerințele de orientare; un root absent nu selectează automat un set mai mic de reguli.
- Modulele, release-urile, pragurile și excepțiile aprobate aparțin proiectului. Regulile aplicației și autoritatea dovezilor rămân la consumator.
- Un wrapper poate adăuga verificări documentate. Nu poate elimina reguli obligatorii, ascunde încălcări sau transforma un inventar gol în succes.

## Proiecția metodelor și dovezile din sursă

| Intrare admisă | API comun | Decizia consumatorului |
|---|---|---|
| Instantaneu sintactic Java | [ReviewedTestMethods.project](../../atf-governance-kit/src/main/java/atf/governance/jvm/tests/ReviewedTestMethods.java) furnizează clasele declaratoare, semnăturile, numele scrise și identitățile adnotărilor și liniile sursă | Vocabularul adnotărilor și identitățile scenariilor obligatorii |
| XML Surefire original | [NativeTestReports.selected](../../atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) citește suita o singură dată și păstrează forma contoarelor, domeniul proprietăților și rezultatele cazurilor | Identitățile native așteptate, dovada motorului și rezultatele acceptate |
| Citare din sursă | [SourceCitations](../../atf-governance-kit/src/main/java/atf/governance/evidence/SourceCitations.java) verifică rutele canonice, hash-ul SHA-256 exact și limitele de linii | Vocabularul citărilor și cerințele privind sursele |
| Registre de cazuri și invocări | [OrderedExecutionEvidence](../../atf-governance-kit/src/main/java/atf/governance/evidence/OrderedExecutionEvidence.java) verifică identitățile selectate și ordinea consemnată | Proiecția identităților, selecția obligatorie și politica de durată |

Producătorul califică regulile comune prin probe native. Recipisa publicării consemnează identitățile cazurilor din rapoartele originale. Testele consumatorului verifică binarul încărcat și aplică aceste date la cerințele proiectului.

## Distribuire și portabilitate

[Harta celor șapte proiecte](Shared_Governance_Reuse_Map.md) identifică API-urile folosite, responsabilul fiecărei reguli și mecanismele rămase locale.

- Distribuie perechea JAR/POM din `lib/` pentru a păstra dependențele tranzitive.
- Pornește din rădăcina proiectului cu căi relative.
- Pentru rulări paralele, selectează cache-uri Maven distincte prin `-Dmaven.repo.local`. Într-un cache comun, termină instalarea înainte să pornești JVM-urile de test.

| Control | Dovadă cerută | Eșec care trebuie detectat |
|---|---|---|
| Identitate | Coordonată și SHA-256 pentru JAR/POM | Pereche modificată sau versiune greșită |
| Încărcare | Originea clasei și hash-ul binarului încărcat | Clasă din surse sau alt cache |
| Intrări | Inventar explicit, real și nevid | Root greșit, fișier absent, duplicat sau ieșire din proiect |
| Acoperire | ID-uri obligatorii și teste JUnit descoperite | Regulă omisă sau selecție fără teste |
| Compatibilitate | Fixture-uri invalide și reparate în wrapper-ele native | Schimbare de verdict sau pierdere de diagnostic |

## Intrări runtime și ghiduri traduse

Setul opțional de instrumente are ZIP fixat, încărcător corespondent și inventar al intrărilor verificat prin hash. Subiectele proiectului, namespace-urile istorice, lățimile de randare și rutele responsabililor dovezilor provin din profilul local.

| Conținut | Guvernanță | Regula edițiilor |
|---|---|---|
| README și ghid de integrare pentru cititori | Structură navigabilă, explicații concise și afirmații originale | Căi EN/RO corespondente și text tradus |
| Markdown și JSON de contract runtime | Versiune selectată, cale exactă și SHA-256 | Octeți canonici identici în ambele ediții |
| CSS runtime | Versiune selectată și fixture-uri de randare/calibrare | Octeți canonici identici în ambele ediții |
| Profil local | Subiecte obligatorii, identități native și limite de politică | Codul rămâne în engleză; ghidurile pentru cititori sunt traduse |

Clasificarea resurselor este un inventar versionat exact. Nu poate excepta tot Markdown-ul sau un director întreg de instrumente de la guvernanța documentației. Testele de împachetare sau parsare nu atestă singure un Atlas nou sau o rulare E2E a aplicației.

## Verificare și limite

- Proiecția `JavaSourceFacts.references` conține identificatori și selecții de membri; numele referințelor de metodă cer AST-ul expus sau `codeOnly`.
- Revizuiește identitățile adnotărilor nerezolvate față de vocabularul declarat. Proiecția folosește datele sintactice din instantaneul admis.

Testele native califică algoritmii, iar o execuție separată consumă JAR-ul fără sursele producătorului. Consumatorii trebuie apoi să ruleze propriile wrapper-e; testele producătorului nu atestă integrarea lor.

Dovezile istorice își păstrează intrările și limitele. O modificare de POM sau documentație cere o verificare nouă pentru acel domeniu; recalcularea hash-urilor nu este reexecutare.

<details>
<summary><strong>Comenzi — pregătire Maven</strong></summary>

```powershell
mvn -B -ntp validate
```

Folosiți apoi selecția de guvernanță documentată în README-ul modulului local. Nu folosiți execuții E2E pentru a demonstra proprietăți care se verifică prin teste de componentă.

</details>

## Proiecte independente și referințe către biblioteci

Fiecare proiect documentează propria configurare, testele și acceptanța. O referință către un producător privește o bibliotecă selectată și verificată față de proveniența locală și binarele instalate.

- Începe cu [catalogul local de biblioteci](../../lib/README.md). Urmează traseul către producător pentru biblioteca verificată, calificarea ei sau feedback.
- Un producător din afara platformei cere un pachet selectat și un traseu de calificare imuabil. Un donator și proveniența arhivată nu autorizează o referință curentă.
- Publică linkuri portabile. Proiectul care rulează testele răspunde de comenzi, rezultate așteptate și dovezi de acceptanță.

- Suita nativă verifică ghidurile active față de proveniența indexată. Politica de linkuri exclude dovezile arhivate.
- Proveniența incompletă blochează referințele externe, inclusiv fișierele neurmărite și amprentele diferite.
- Profilul declară testele JUnit sau TestNG. JDK-ul verifică declarațiile executabile și rădăcinile comune înainte ca rendererul să folosească același inventar.

[Documentația toolkitului](../../atf-governance-kit/toolkit/README.md#local-project-references-and-testing-matrices) descrie profilul local și lansatorul.
