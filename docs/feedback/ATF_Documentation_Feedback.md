# Feedback documentație — contracte deținute în sursă

## Pe scurt

J0 deține documentația bibliotecilor sursă și a regresiilor Reporting. Criteriile comune ale consumerilor rămân în J1; transferul unei constatări nu demonstrează implementarea.

<a id="doc-reporting-prose--remaining-detailed-section-review"></a>
<a id="doc-reporting-prose--revizia-rămasă-a-secțiunilor-detaliate"></a>
<a id="joint-documentation---owner-j1"></a>
<a id="documentație-comună--owner-j1"></a>
<a id="doc-context-deployment-111--prioritate-81"></a>
## Ownership și contracte păstrate

| Limită | Owner și autoritate |
|---|---|
| proză și exemple ale bibliotecilor sursă | README-ul modulului, codul și testele native din J0 |
| stil comun și paritatea edițiilor | [standardul documentar](../practices/README_Atf_DocumentationBestPractices.md#technical-prose-review), guvernanța documentației și comparatorul edițiilor fixate pe commit |
| scenarii ale consumerilor și criterii comune din afara bibliotecilor | J1; acceptanța independentă rămâne la fiecare consumer |

<a id="doc-testing-guide-native-admission"></a>
## DOC-TESTING-GUIDE — admitere nativă și publicare

**Stare:** deschis. **Responsabil:** ATF Governance Kit.

- Califică descoperirea ghidului și matricea de teste în ambele ediții. Păstrează rapoartele originale de admitere și refuz pentru aceeași selecție. Retrage doar controlul activ în proba de refuz și verifică diagnosticul `TEST-CHANGE-REQUIRED` pentru căile protejate.
- Rulează pe checkout-ul Windows real. Acoperă ieșirea goală din `git diff --cached`, căile delimitate cu NUL, diff-ul binar și limita de timp pentru `git add -A` în indexul privat. Păstrează verificările de perimetru și cod de ieșire.
- Verifică ambele recepții pe sursa exactă, închide controalele ca `VERIFIED` și confirmă paritatea EN/RO înainte de publicarea regulii. [Ghidul de testare](../execution/ATF_TestingGuide.md) · [Registrul schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md)

## DOC-MODULE-README — documentează fiecare modul întreținut

**Stare:** deschis. **Responsabil:** verificările de documentație ale ATF Governance Kit.

- Chess a expus lacuna. Verificările de arhitectură și linkuri au admis un director de surse accesibil în lipsa fișierului `chess-core/README.md`.
- Deduce inventarul modulelor din declarațiile de build și admite căi explicite pentru zonele de surse comune. Cere un `README.md` în modul, cu responsabilitate, puncte de intrare și instrucțiuni de verificare. Semnalează calea exactă și exclude rezultatele generate.
- Acoperă un modul adăugat ulterior, un README lipsă sau gol și un link ori o redirecționare folosită în locul documentației modulului. Păstrează titlurile configurabile pe ediții și verifică regula în suita implicită de guvernanță.
- Folosește verificarea din Chess ca prim caz de adopție și exercită regula comună pe o structură diferită de module.

## DOC-GUIDE-PROSE — terminologia rămasă a mentenanței

**Status: Deschis.** Revizuiește terminologia launcherelor/scope-urilor din [feedback-ul activ Test Kit](ATF_Common_Test_Support_Feedback.md) și formulările despre consumeri/sincronizare din [protocolul workspace-urilor](../execution/ATF_Workspace_Synchronization.md), după ediția română și ownerii live.

- Păstrează criteriile nerezolvate, comenzile executabile și bazele originale ale controalelor de teste; elimină narațiunea rezultatelor închise în loc să o traduci.
- Închide după ce pasajele selectate au proză naturală, păstrează același contract în ambele ediții și trec guvernanța documentației.

<a id="source-language-english-2026-11-24"></a>
<a id="source-language-en-2026-11-24--english-source-and-comments"></a>
<a id="source-language-en-2026-11-24--sursă-și-comentarii-în-engleză"></a>
## Contractul limbii sursei

[Regula limbii sursei](../practices/README_Atf_CodeBestPractices.md#source-language-rule) definește contractul întreținut și ownership-ul scannerului.

<a id="source-language-adoption-2026-11-24"></a>
<a id="source-language-adoption"></a>

## Adoptarea regulii de limbă la consumatorii ATF

**Stare: Deschis.** J0/J1 stabilesc regula comună Java/MJS. Ceilalți owneri ATF au nevoie de un gate local verificat înainte ca regula să fie declarată universală.

- Inventariază limbajele și rădăcinile sursă întreținute în fiecare modul; exclude explicit sursele generate.
- Adoptă scannerul Test Kit acolo unde sintaxa este suportată. Pentru alte limbaje, extinde-l cu fixture-uri sau definește un gate echivalent, conștient de limbaj; nu aplica verificarea lexicală Java/MJS la sintaxă nesuportată.
- Păstrează aceeași semnificație în documentațiile EN/RO și sursa identică între ramurile lingvistice.
- Include gate-ul în suita obișnuită de guvernanță a fiecărui modul, cu exemple negative de cod și exemple pozitive de date localizate.

Închide per consumer numai după trecerea inventarului surselor, diagnosticelor, includerii în suită și guvernanței documentației.

<a id="doc-entrypoint-focus--concise-orientation-and-exact-prose"></a>
## DOC-ENTRYPOINT-FOCUS — orientare concisă și formulări precise

**Stare:** deschis. **Responsabil:** documentația bibliotecilor sursă.

- Separă orientarea în proiect și module de contractele detaliate. Păstrează comenzile utile și traseul către responsabil, cu criterii de verificare pentru contracte.
- Închide când ghidurile de raportare și execuție folosesc termeni consecvenți pentru perimetru, aserțiuni și publicare în ambele ediții. Păstrează ancorele stabile, exemplele executabile, diagramele și verificările.

[Standard](../practices/README_Atf_DocumentationBestPractices.md) · [Ghidul Reporting](../../atf-reporting/README.md)

## DOC-DIAGRAM-BOLD-LEGEND — marcajul standard al legendei

Regula pentru diagrame din Governance Kit citește titlul legendei ca text simplu. Whist folosește un adaptor de compatibilitate cu versiunea fixată a bibliotecii.

- Acceptă o singură pereche de taguri `<strong>` în jurul unui titlu valid `Legendă` sau `Legend`.
- Respinge titlurile lipsă, tagurile fără pereche, legendele plasate incorect și conținutul fără elemente de listă.
- Adaugă cazuri pozitive și negative în testele bibliotecii. Elimină adaptorul Whist după adoptarea bibliotecii verificate.

<details>
<summary><strong>Rutele de lectură ale arhitecturii</strong></summary>

```yaml
testChanges:
  - id: DOC-ARCH-READER-EN
    status: ACTIVE
    base: f4f3d79fd99fb3545096d80f81c73ae3700fd882
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
  - id: DOC-ARCH-READER-RO
    status: ACTIVE
    base: 1dc1227c5ca9970424283dd1a4fbe1093b05b28e
    expires: 2027-01-03
    reason: Keep the reader map connected to the owning architecture, execution and distribution contracts.
    proof: 'mvn -B -ntp -pl atf-tests -Dtest=DocumentedBuildContractTest,TestChangeGovernanceTest test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/factual/DocumentedBuildContractTest.java
```

</details>

<details>
<summary><strong>Paritatea listei de documente verificate</strong></summary>

```yaml
testChanges:
  - id: DOC-EDITION-TARGET-ORDER-RO
    status: ACTIVE
    base: e4671ab52b4bc8e02cc8de7d31aff179d441178f
    expires: 2027-01-03
    reason: Match the shared documentation target registration order across the English and Romanian editions.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationTargetGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/api/tests/governance/documentation/DocumentationTargetGovernanceTest.java
```

</details>
