# Governance Kit — feedback activ

## Pe scurt

Producătorul deține algoritmii comuni și distribuirea lor. Consemnează fiecare abatere, remedierea minimă și testul nativ necesar pentru închidere.

[Contractul bibliotecii](../governance/ATF_Governance_Library.md) documentează regulile livrate. [Registrul verificat](../governance/ATF_Test_Changes_Baseline.md) păstrează rezultatele calificării.

- **GOV-008 · Legende Chess.** [Profilul strict g6](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) din J0 respinge un punct din ghidul web Chess care începe pe rândul următor cu `View`.
  - **Acceptanță.** Acceptă fragmentul de cod inline și linkul care urmează. Respinge textul separat printr-un rând gol și semnalează delimitatorul real al unui bloc la linia lui din sursă.

- **GOV-009 · Tabele de dovezi în Markdown.** J8 încă verifică identitatea rândurilor, acoperirea și proprietatea surselor în regulile ghidului său de testare.
  - **Acceptanță.** J0 indică linia din sursă pentru rânduri duplicate, chei lipsă și linkuri în afara proprietarilor declarați. J8 stabilește numele operațiilor, coloanele tabelului și rădăcinile de sursă permise.
