# Biblioteca de guvernanță — distribuire și acceptanță

## Pe scurt

Biblioteca comună separă mecanismul de politică: o corecție a algoritmului se întreține o singură dată, iar fiecare proiect își verifică propriile cerințe. [Ghidul binar](../lib/README.Governance.md) descrie coordonata și integrarea.

| Nivel | Comun | Local |
|---|---|---|
| Documentație | Structură, stil, proză, diagrame și legături | Limbă, inventar și excepții aprobate |
| Surse | Modele lexicale și fapte structurale | Graful modulelor și regulile aplicației |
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

- [POM-ul proiectului](../pom.xml) declară bootstrap-ul și versiunea livrată.
- [Ghidul de integrare](../lib/README.Governance.md) separă mecanismele comune de responsabilitățile locale.

</details>

## Granițe și personalizare

Modulul `atf-governance-kit` este producătorul: cod comun în `src/main`, teste native și fixture-uri negative în `src/test`. POM-ul său nu moștenește reactorul; dependența Core c5 fixează analiza lexicală livrată, independent de Core-ul sursă al reactorului.

- Profilul declară explicit limba și cerințele de orientare; un root absent nu selectează automat un set mai mic de reguli.
- Modulele, release-urile, pragurile și excepțiile aprobate aparțin proiectului. Regulile aplicației și autoritatea dovezilor rămân la consumator.
- Un wrapper poate adăuga verificări documentate. Nu poate elimina reguli obligatorii, ascunde încălcări sau transforma un inventar gol în succes.

## Distribuire și portabilitate

Perechile fizice din `lib/` și POM-urile publicate păstrează dependențele tranzitive. Bootstrap-ul rulează din rădăcina proiectului și folosește căi relative; nu cere checkout-uri vecine sau directoare personale.

Pentru consumatori rulați în paralel, folosiți repository-uri Maven locale distincte prin `-Dmaven.repo.local`. Într-un cache comun, terminați bootstrap-ul înaintea JVM-urilor native și serializați reinstalările; Windows poate bloca JAR-urile încărcate.

| Control | Dovadă cerută | Eșec care trebuie detectat |
|---|---|---|
| Identitate | Coordonată și SHA-256 pentru JAR/POM | Pereche modificată sau versiune greșită |
| Încărcare | Originea clasei și hash-ul binarului încărcat | Clasă din surse sau alt cache |
| Intrări | Inventar explicit, real și nevid | Root greșit, fișier absent, duplicat sau ieșire din proiect |
| Acoperire | ID-uri obligatorii și teste JUnit descoperite | Regulă omisă sau selecție fără teste |
| Compatibilitate | Fixture-uri invalide și reparate în wrapper-ele native | Schimbare de verdict sau pierdere de diagnostic |

## Verificare și limite

- Proiecția `JavaSourceFacts.references` conține identificatori și selecții de membri; numele referințelor de metodă cer AST-ul expus sau `codeOnly`.
- Wrapper-ul păstrează regula locală și fixture-ul negativ pentru sintaxa pe care o guvernează.

Testele native califică algoritmii, iar o execuție separată consumă JAR-ul fără sursele producătorului. Consumatorii trebuie apoi să ruleze propriile wrapper-e; testele producătorului nu atestă integrarea lor.

Dovezile istorice își păstrează intrările și limitele. O modificare de POM sau documentație cere o verificare nouă pentru acel domeniu; recalcularea hash-urilor nu este reexecutare.

<details>
<summary><strong>Comenzi — pregătire Maven</strong></summary>

```powershell
mvn -B -ntp validate
```

Folosiți apoi selecția de guvernanță documentată în README-ul modulului local. Nu folosiți execuții E2E pentru a demonstra proprietăți care se verifică prin teste de componentă.

</details>
