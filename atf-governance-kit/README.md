# Biblioteca ATF de guvernanță

## Pe scurt

O singură bibliotecă deține algoritmii portabili de guvernanță. Fiecare proiect deține populația obligatorie de fișiere, profilul acceptat, punctele native de intrare JUnit și regulile suplimentare de produs. Constatările păstrează un cod stabil, poziția în sursă, problema observată, regula și indicația de remediere.

Coordonata independentă este `atf.api:atf-governance-kit:1.0.0-g1`. Biblioteca are o singură dependență de execuție: scannerul lexical neutru fixat `atf.api:atf-core:1.0.0-c5`. La execuție nu depinde de TestKit, Reporting, aplicație sau motor de teste.

## Responsabilități și execuție

```mermaid
flowchart LR
    PROFILE["Profil local"] -->|selectează| INPUT["Intrări obligatorii"]
    INPUT -->|alimentează| ENGINE["Reguli comune"]
    ENGINE -->|întoarce| FINDING["Constatări și indicații"]
    LOCAL["Reguli de produs"] -->|adaugă| FINDING
    FINDING -->|respinge| JUNIT["Adaptor nativ"]
```

<details>
<summary>Legendă: implementare comună, răspundere locală</summary>

- Biblioteca deține parsarea și implementarea regulilor portabile; consumatorul deține selecția și deciziile de severitate.
- Adaptoarele native păstrează identitățile și exemplele negative originale. Actualizarea bibliotecii nu poate elimina implicit verificările locale de produs.

</details>

| Suprafață | Responsabilitate comună | Responsabilitatea consumatorului |
|---|---|---|
| Documentație | Stil, proză, structură, legături, căi, diagrame și fapte lexicale | Documente obligatorii, limbă și profil de legendă calibrat |
| Sursă | Parsare sintactică JDK, poziții de declarații și scanare Core a spațiilor de nume | Granițe de module, pachete aprobate și responsabilitatea nivelurilor de teste |
| XML | DOM securizat fără rezolvare și fapte Maven | Coordonate, module, dependențe și versiuni așteptate |
| Admitere | Seturi canonice obligatorii de fișiere, identități de reguli executate și identitatea binarului încărcat | Acoperire obligatorie, descoperire nativă și proveniență fixată |

## API și puncte de extindere

| API | Contract comun |
|---|---|
| DocumentationGovernance.validate | Selecție explicită, nevidă și fără duplicate; listă imuabilă de constatări cu cod, cale relativă, linie, observație, regulă și remediere. |
| DocumentationProfile | Limba en/ro, aliasuri de orientare, orientare obligatorie și compactitatea hărții principale. |
| Politica legendei | ADJACENT: etichetă colapsată imediată; COMPOSITE: și corp schematic; BULLET_ONLY: puncte simple. Alegerea calibrată rămâne locală. |
| EdgeLabelPolicy | ALL cere etichete și pentru o singură relație; MULTI_RELATIONSHIP păstrează pragul de cel puțin două. Profilul local stabilește cerința. |
| MarkdownSource / MarkdownChecks | Linii fizice, blocuri de cod, secțiuni colapsate, tabele și probleme structurale; verificări semantice parametrizate. |
| MermaidGraph | Relații și directive de prezentare acceptate; etichetele traduse nu devin topologie. |
| JavaSourceParser / JavaSourceFacts | Arbori, poziții, declarații și referințe sintactice; fără analiză de tipuri, încărcarea aplicației sau procesarea adnotărilor. Lexer-ul Core este reutilizat. |
| ProjectScope.required | Refuză rădăcini lipsă, inventare vide, duplicate, traversări și selecții necanonice. |
| Admission.requireRules | Refuză acoperirea obligatorie lipsă sau vidă. |
| LibraryIdentity.loaded | Originea arhivei încărcate și SHA-256; consumatorul selectează perechea fixată. |
| PublishedLibrary.verify | Pereche fizică, arhivă încărcată, POM inclus, amprenta intrărilor și calificare nativă nevidă. Parsarea JSON și coordonata acceptată sunt locale. |
| PublishedLibrary.verifyPair | Verifică o dependență existentă fără a pretinde o nouă calificare a sursei. |

| Extensie | Regulă locală potrivită | Granița responsabilității |
|---|---|---|
| Aplicație | Identitate APK, reguli de facturare sau dovezi de livrare | Rămâne în proiectul propriu |
| Documentație | Povestea obligatorie a modulelor sau terminologia aprobată | Folosește faptele comune și adaugă constatări locale |
| Framework | Populație nativă a suitei, niveluri de teste și granițe de dependențe | Rămâne descoperibil prin adaptoarele JUnit locale |

## Verificare și publicare

Testele native conțin exemple pozitive, negative și remediate: admitere explicită a populației, rezultate imuabile, XML securizat, mascarea comentariilor și blocurilor, erori sintactice și referințe false la spații de nume. Un consumator separat compilează și pornește numai cu binarul candidat și JAR-ul Core fixat; sursa producătorului nu este disponibilă în calea sa de clase.

<details>
<summary>Construire și calificare din modulul producător</summary>

Pregătiți întâi perechea Core JAR/POM fixată prin instrumentele de distribuție ale repository-ului. Folosiți un JDK complet, versiunea 21 sau ulterioară.

```powershell
node tools/publish.mjs seal ../target/governance/input-seal.json
mvn clean verify
node --test tools/publish.test.mjs
node tools/publish.mjs publish ../target/governance/input-seal.json ../target/governance/candidate
```

Instrumentul de publicare leagă intrările sursă de rezultatele native Surefire proaspete, cere un JAR exclusiv binar și verifică POM-ul inclus. Păstrați sigiliul și rezultatul publicării în afara modulului. Orice schimbare de sursă cere un sigiliu nou și reverificare.

Verificarea nativă implicită respinge o populație vidă de teste. Selecțiile explicite din reactor pot folosi opțiunea Maven `surefire.failIfNoSpecifiedTests=false`; nu pot califica o publicare, deoarece poarta de publicare cere separat rezultate native proaspete și nevide.

</details>

## Limite și integrarea consumatorului

- Faptele Markdown descriu structura sursei; randarea necesită o verificare vizuală separată.
- Proiecția Mermaid acceptă sintaxa exercitată de fixture-urile consumatorilor.
- Faptele Maven descriu XML-ul literal și coordonatele părintelui, fără execuție Maven sau rezolvare de profiluri.
- Parsarea Java cere un JDK complet.

Consumatorii păstrează perechea fizică JAR/POM și dependența Core fixată, adaugă adaptoare native subțiri, rulează exemplele negative păstrate și documentează politica suplimentară. [Integrarea bibliotecii](../docs/ATF_Governance_Library.md) definește contractul de distribuție și responsabilitate.
