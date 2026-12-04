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

- Coordonată: `atf.api:atf-governance-kit:1.0.0-g10`; Java 21, fără dependență runtime de JUnit.
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexicală existentă. Ea este distinctă de orice modul Core definit de consumator.
- Declarați biblioteca în scope `test`. Scope `compile` este justificat doar pentru adaptoare din `src/main` ale unui modul de suport pentru teste; nu o distribuiți cu aplicația.
- Păstrați perechea JAR/POM în `lib/`. Faza Maven `validate` instalează POM-ul real, cu dependențele sale; nu generați un POM gol.

<a id="publication-evidence"></a>
## Dovezile publicației

| Domeniu | Dovadă actuală |
|---|---|
| Pereche selectată | [JAR g10](atf-governance-kit-1.0.0-g10.jar) · [POM g10](atf-governance-kit-1.0.0-g10.pom) |
| Calificare nativă a producătorului | 169 teste; 0 eșecuri/erori/omise |
| Toolkit Node selectat | [Instrumente g2-t4](atf-governance-kit-1.0.0-g2-t4-tools.zip) · [Încărcător g2-t4](atf-governance-kit-1.0.0-g2-t4-tools-loader.mjs) · [Descriptor fixat](library-provenance.json) |
| Acceptanța consumatorului | Wrapper-e, profil și oracole originale rulate separat |

<details>
<summary>Identitate — hash-uri și sigiliul surselor</summary>

```text
JAR SHA-256: c650e98e718e6f1cc2990a2935695007ab93d2c7f565a6b44e4a8fb1257231b4
POM SHA-256: d87e631ec42247dd2dd0f6c36a2a1ae71ec7303692eb8fcda44998ad25bff171
Source seal: 49d631d909f93dabfd7e97ad02695d2399295562ab9bfda631dc5181dde289fe
```

</details>

## Contract verificabil

Un root greșit, un inventar obligatoriu gol sau un ID obligatoriu neexecutat trebuie să oprească verificarea. O constatare păstrează codul regulii, calea, linia, observația, cerința și remedierea.

Testele locale invocă regulile comune și își păstrează fixture-urile negative. O regulă specifică se adaugă explicit; nu înlocuiește lista obligatorie de reguli comune.

## Mentenanță

Consultați [contractul de distribuire și acceptanță](../docs/governance/ATF_Governance_Library.md) pentru responsabilități, verificarea binarului încărcat și limitele dovezilor. Modificările algoritmilor și regresiile lor se întrețin la producător; politicile de produs rămân locale.

[Registrul producătorului](../docs/governance/ATF_Test_Changes_Baseline.md) păstrează controalele Git verificate. [Benchmarkul de analiză a surselor](../atf-governance-kit/tools/Source_Analysis_Benchmark.md) trimite la recipisa originală și descrie ce măsoară.
