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

- Coordonată: `atf.api:atf-governance-kit:1.0.0-g6`; Java 21, fără dependență runtime de JUnit.
- Dependența neutră `atf.api:atf-core:1.0.0-c6` furnizează analiza lexicală existentă. Ea este distinctă de orice modul Core definit de consumator.
- Declarați biblioteca în scope `test`. Scope `compile` este justificat doar pentru adaptoare din `src/main` ale unui modul de suport pentru teste; nu o distribuiți cu aplicația.
- Păstrați perechea JAR/POM în `lib/`. Faza Maven `validate` instalează POM-ul real, cu dependențele sale; nu generați un POM gol.

<a id="publication-evidence"></a>
## Dovezile publicației

| Domeniu | Dovadă actuală |
|---|---|
| Pereche selectată | [JAR g6](atf-governance-kit-1.0.0-g6.jar) · [POM g6](atf-governance-kit-1.0.0-g6.pom) |
| Calificare nativă a producătorului | 137 teste; 0 eșecuri/erori/omise |
| Toolkit Node selectat | [Instrumente g2-t4](atf-governance-kit-1.0.0-g2-t4-tools.zip) · [Încărcător g2-t4](atf-governance-kit-1.0.0-g2-t4-tools-loader.mjs) · [Descriptor fixat](library-provenance.json) |
| Acceptanța consumatorului | Wrapper-e, profil și oracole originale rulate separat |

<details>
<summary>Identitate — hash-uri și sigiliul surselor</summary>

```text
JAR SHA-256: e23f5d10fa11ff5433957e9e23134d74bc89d13f01029069ad8608f00809039c
POM SHA-256: 0acdb79db57a85a17c6d2d002702e1474973d76b344a6037155819ef3c862f9c
Source seal: a1f7940959a8408d12b3642c5edc10c68046fe70c812abe67a2655650580bd64
```

</details>

## Contract verificabil

Un root greșit, un inventar obligatoriu gol sau un ID obligatoriu neexecutat trebuie să oprească verificarea. O constatare păstrează codul regulii, calea, linia, observația, cerința și remedierea.

Testele locale invocă regulile comune și își păstrează fixture-urile negative. O regulă specifică se adaugă explicit; nu înlocuiește lista obligatorie de reguli comune.

## Mentenanță

Consultați [contractul de distribuire și acceptanță](../docs/ATF_Governance_Library.md) pentru responsabilități, verificarea binarului încărcat și limitele dovezilor. Modificările algoritmilor și regresiile lor se întrețin la producător; politicile de produs rămân locale.
