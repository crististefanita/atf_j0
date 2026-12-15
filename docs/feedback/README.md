<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — feedback registry

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## At a glance

Choose the owner of the gap. Each criterion names the proof needed to close it.

| Topic | Register |
|---|---|
| Report model, renderers and distribution | [Reporting](ATF_Reporting_Feedback.md) |
| Neutral evidence checks and Android publication | [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md) |
| Shared libraries and workspace maintenance | [Library ownership](libraries/README.md) |
| Documentation and rules | [Documentation](ATF_Documentation_Feedback.md) · [Governance Kit](ATF_Governance_Library_Feedback.md) |

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Active maintenance priorities

| Leading criterion | Priority | Closing proof |
|---|---:|---|
| [SQL reporting evidence](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) | 88/100 | Typed evidence in both renderers and independent consumer acceptance |

The score combines impact (40), remaining gap (30), feasibility (20) and documentation work (10). Other criteria are listed by their owner.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Contracts and evidence

The owner’s guide describes stable behavior. Each consumer qualifies its own integration. Run evidence belongs in release and verified test-change controls belong in the technical baseline.

[Architecture atlas](../architecture/ATF_Context_Atlas.md) · [Workspace map](../execution/ATF_Workspace_Synchronization.md#workspace-map) · [Release evidence](../../release/README.md) · [Technical baseline](../governance/ATF_Test_Changes_Baseline.md) · [Feedback standard](../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
