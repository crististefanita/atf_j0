<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — registrul de feedback

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Găsești responsabilul, criteriul deschis și proba necesară pentru închidere. J0 urmărește bibliotecile comune și testele lor neutre.

- [Raportare și dovezile consumatorilor](reporting/README.md)
- [Biblioteci și mentenanță](libraries/README.md)
- [Documentație](ATF_Documentation_Feedback.md) și [Governance Kit](ATF_Governance_Library_Feedback.md)

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Priorități de mentenanță activă

Prioritatea din 100 însumează impactul (40), lacuna rămasă (30), fezabilitatea (20) și documentația de completat (10). Criteriile fără notă sunt în registrele domeniilor.

| Criteriu deschis | Prioritate | Probă de închidere |
|---|---:|---|
| [REPORT-SQL-STEPS-116](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) | 88/100 | Dovezi SQL tipizate în ambele renderere, apoi acceptanță la consumator |
| [MOCK-FAULT-SCRIPT-111](libraries/ATF_Console_Mock_Feedback.md#mock-fault-script-111--compare-the-two-existing-failure-fixtures-before-extracting) | 78/100 | Comportament comun demonstrat pe ambele fixture-uri originale |

<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## Responsabilii contractelor

Consultă [atlasul arhitecturii](../architecture/ATF_Context_Atlas.md) pentru contractele comune și [harta spațiilor de lucru](../execution/ATF_Workspace_Synchronization.md#workspace-map) pentru responsabilitățile producătorului și consumatorilor.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
## Acceptanța consumatorilor

J1 coordonează cerințele comune ale consumatorilor și proiectarea AI. Fiecare consumator își califică propria integrare.

<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Unde se păstrează rezultatele

| Informație | Loc |
|---|---|
| Criteriu deschis și probă de închidere | Feedback-ul domeniului |
| Comportament validat și probe permanente | Ghidul responsabilului |
| Dovezi de execuție | [Dovezi de release](../../release/README.md) |
| Control verificat pentru schimbări de teste | [Baseline tehnic](../governance/ATF_Test_Changes_Baseline.md) |

[Standardul de mentenanță a feedback-ului](../practices/README_Atf_DocumentationBestPractices.md#feedback-fără-zgomot)
