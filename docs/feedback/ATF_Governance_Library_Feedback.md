# Governance Kit — feedback activ

## Pe scurt

Producătorul deține algoritmii comuni și distribuirea lor. Consemnează fiecare abatere, remedierea minimă și testul nativ necesar pentru închidere.

[Contractul bibliotecii](../governance/ATF_Governance_Library.md) documentează regulile livrate. [Registrul verificat](../governance/ATF_Test_Changes_Baseline.md) păstrează rezultatele calificării.

- **GOV-008 · Legende Chess.** [Profilul strict g6](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) din J0 respinge un punct din ghidul web Chess care începe pe rândul următor cu `View`.
  - **Acceptanță.** Acceptă fragmentul de cod inline și linkul care urmează. Respinge textul separat printr-un rând gol și semnalează delimitatorul real al unui bloc la linia lui din sursă.

- **GOV-CLI-OUTPUT · Responsabilitatea fluxului de ieșire.** [SelectionEvidenceCli](../../atf-governance-kit/src/main/java/atf/governance/reports/SelectionEvidenceCli.java) scrie rezumatul prin `System.out`.
  - **Acceptanță.** Direcționează rezumatul prin modulul Console. Păstrează dovada de execuție și codul de ieșire. Treci controlul nativ al fluxului și verifică JAR-ul împachetat.

- **GOV-KIT-LAYER · Calificarea producătorului.** [EvidenceTableRulesTest](../../atf-governance-kit/src/test/java/atf/governance/documentation/tables/EvidenceTableRulesTest.java) lipsește din inventarul explicit al testelor autonome.
  - **Acceptanță.** Califică testul ca probă autonomă a producătorului. Verifică inventarul exact și regula stratului unic în suita completă J0.

## Livrat

- **GOV-010.** Governance Kit 1.0.0-g12 combină admiterea schimbărilor Git și dovada nativă a controalelor cu dovezile de selecție publicate. [Registrul producătorului](../governance/ATF_Test_Changes_Baseline.md#controlul-comun-pentru-schimbarea-testelor) identifică refuzul și aprobarea native în fiecare ediție. Adaptoarele Java și .NET folosesc aceeași versiune și își stabilesc căile protejate și selecțiile native.
  - **Calibrare.** J0 și J1 admit modificările Git și citesc registrul în propriile module de teste. Publică mecanismul comun în Governance Kit, calibrat după [registrul J1](https://github.com/crististefanita/atf_j1/blob/main_RO/docs/governance/ATF_Test_Changes_Baseline.md) și dovada de execuție legată de surse.
  - **Domeniul producătorului.** Rezolvă baza Git imuabilă și căile modificate. Validează unicitatea controalelor, domeniul, expirarea și tratarea explicită a ștergerii sau redenumirii. Leagă controlul verificat de sursa exactă și rezultatele native originale pentru selecția rulată. Refolosește mecanismele Git și de raportare publicate.
  - **Acceptanță.** Demonstrează respingerea și remedierea pentru o bază greșită sau lipsă, un control duplicat sau expirat, o ștergere neautorizată și o dovadă lipsă sau depășită. Califică perechea JAR/POM. Demonstrează adoptarea cu profiluri de căi distincte în J1 și J8. Fiecare consumator răspunde de căile testelor, cazurile de acceptanță și istoricul registrului.
