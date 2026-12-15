<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — registrul de feedback

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## Pe scurt

Alege responsabilul lacunei. Fiecare criteriu indică proba necesară pentru închidere.

| Subiect | Registru |
|---|---|
| Modelul de raport, renderere și distribuție | [Reporting](ATF_Reporting_Feedback.md) |
| Probe neutre și publicarea dovezilor Android | [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md) |
| Biblioteci comune și mentenanța spațiilor de lucru | [Responsabilii bibliotecilor](libraries/README.md) |
| Documentație și reguli | [Documentație](ATF_Documentation_Feedback.md) · [Governance Kit](ATF_Governance_Library_Feedback.md) |

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Priorități de mentenanță activă

| Primul criteriu | Prioritate | Probă de închidere |
|---|---:|---|
| [Dovezi SQL în raport](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) | 88/100 | Dovezi tipizate în ambele renderere și acceptanță independentă la consumator |

Nota însumează impactul (40), lacuna rămasă (30), fezabilitatea (20) și documentația de completat (10). Celelalte criterii sunt în registrele responsabililor.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Contracte și dovezi

Ghidul responsabilului descrie comportamentul stabil. Fiecare consumator își califică propria integrare. Dovezile de rulare se păstrează în release, iar controalele de test verificate în baseline-ul tehnic.

[Atlasul arhitecturii](../architecture/ATF_Context_Atlas.md) · [Harta spațiilor de lucru](../execution/ATF_Workspace_Synchronization.md#workspace-map) · [Dovezi de release](../../release/README.md) · [Baseline tehnic](../governance/ATF_Test_Changes_Baseline.md) · [Standardul de feedback](../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
