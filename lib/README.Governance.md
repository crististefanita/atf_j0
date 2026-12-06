<a id="governance-kit"></a>
# Governance Kit — reguli comune, politici locale

## Pe scurt

Governance Kit oferă o singură implementare pentru verificările portabile de documentație și surse. Proiectul consumator păstrează inventarul, profilul explicit și testele JUnit care decid acceptanța.

| Responsabilitate | Proprietar | Limită |
|---|---|---|
| Algoritmi, diagnostice și regresii negative | Biblioteca | Fără reguli ale aplicației |
| Module, excepții și cerințe suplimentare | Consumatorul | Fără copii ale algoritmilor |
| Selecție JUnit și dovezi de execuție | Wrapper-ul local | Fără descoperire implicită din JAR |

## Integrare

- Coordonată: `atf.api:atf-governance-kit:1.0.0-g19`; Java 21, fără dependență runtime de JUnit.
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexicală existentă. Ea este distinctă de orice modul Core definit de consumator.
- Declarați biblioteca în scope `test`. Scope `compile` este justificat doar pentru adaptoare din `src/main` ale unui modul de suport pentru teste; nu o distribuiți cu aplicația.
- Păstrați perechea JAR/POM în `lib/`. Faza Maven `validate` instalează POM-ul real, cu dependențele sale; nu generați un POM gol.

<a id="publication-evidence"></a>
## Dovezile publicației

| Domeniu | Dovadă actuală |
|---|---|
| Pereche selectată | [JAR g19](atf-governance-kit-1.0.0-g19.jar) · [POM g19](atf-governance-kit-1.0.0-g19.pom) |
| Calificare nativă a producătorului | 196 teste; 0 eșecuri/erori/omise |
| Toolkit Node selectat | [Instrumente g2-t5](atf-governance-kit-1.0.0-g2-t5-tools.zip) · [Încărcător g2-t5](atf-governance-kit-1.0.0-g2-t5-tools-loader.mjs) · [Descriptor fixat](library-provenance.json) |
| Acceptanța consumatorului | Wrapper-e, profil și oracole originale rulate separat |

<details>
<summary>Identitate — hash-uri și sigiliul surselor</summary>

```text
JAR SHA-256: 1cfe8f7ed00d95f2b7c7774777999b4352700ebd5081dc2089a7c3dfa7ffd380
POM SHA-256: 132016d169c57809219e34af18238e2319101f752e68c92140a274dd1de0f25f
Source seal: 3fccaf7e3ddd67f94bd0a7b302a476b41c40531572c0c1c31801f6c3e5c27c8a
```

</details>

## Contract verificabil

Un root greșit, un inventar obligatoriu gol sau un ID obligatoriu neexecutat trebuie să oprească verificarea. O constatare păstrează codul regulii, calea, linia, observația, cerința și remedierea.

Testele locale invocă regulile comune și își păstrează fixture-urile negative. O regulă specifică se adaugă explicit; nu înlocuiește lista obligatorie de reguli comune.

## Mentenanță

Consultați [contractul de distribuire și acceptanță](../docs/governance/ATF_Governance_Library.md) pentru responsabilități, verificarea binarului încărcat și limitele dovezilor. Modificările algoritmilor și regresiile lor se întrețin la producător; politicile de produs rămân locale.

[Registrul producătorului](../docs/governance/ATF_Test_Changes_Baseline.md) păstrează controalele Git verificate. [Benchmarkul de analiză a surselor](../atf-governance-kit/tools/Source_Analysis_Benchmark.md) trimite la recipisa originală și descrie ce măsoară.
