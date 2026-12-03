# Governance Kit — feedback activ

## Pe scurt

Algoritmii portabili și distribuirea lor sunt întreținuți la producător. [Contractul bibliotecii](../ATF_Governance_Library.md) păstrează regulile livrate, iar [baseline-ul verificat](../ATF_Test_Changes_Baseline.md) închide controlul adoptării fără a duplica cerințele rezolvate.

- **GOV-006.** [Registrul de acceptanță](../ATF_Test_Changes_Baseline.md#gov-006-native-acceptance) consemnează închiderea. [Harta reutilizării](../governance/Shared_Governance_Reuse_Map.md) identifică responsabilii.
- **M‑020.** [Versiunea g2-t3](../../lib/README.Governance.md#publication-evidence) a livrat [cititorii nativi](../../atf-governance-kit/toolkit/README.md#profiles-and-native-checks) pentru rezultatele TAP, contoarele Surefire și invocările TestNG repetate. Fiecare consumator verifică versiunea adoptată.
- **Instrumentele de calitate.** ATF_AI a furnizat cazurile pentru lansare, surse și identificarea testelor. ATF_AI și Whist folosesc [profilul PMD și Checkstyle](../../atf-governance-kit/toolkit/README.md) cu pachetul de cuplare ales de fiecare proiect.
- **Acceptanța consumatorului.** Proiectul verifică intrarea respinsă, remedierea și rapoartele originale ale analizorului.
- **GOV-008 · Legende Chess.** [Profilul strict g6](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) din J0 respinge un punct din ghidul web Chess care începe pe rândul următor cu `View`.
  - **Acceptanță.** Acceptă fragmentul de cod inline și linkul care urmează. Respinge textul separat printr-un rând gol și semnalează delimitatorul real al unui bloc la linia lui din sursă.

[Acceptanța instrumentelor de calitate](../ATF_Test_Changes_Baseline.md#gov-007-native-quality) consemnează verificările producătorului și selecția J0.
