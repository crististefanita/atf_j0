<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — feedback registry

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Find the owner, the open criterion and the proof needed to close it. J0 tracks shared libraries and their neutral regression tests.

- [Reporting and consumer evidence](reporting/README.md)
- [Libraries and maintenance](libraries/README.md)
- [Documentation](ATF_Documentation_Feedback.md) and [Governance Kit](ATF_Governance_Library_Feedback.md)

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Active maintenance priorities

The priority out of 100 combines impact (40), remaining gap (30), feasibility (20) and documentation work (10). Follow each register for the unscored criteria.

| Open criterion | Priority | Closing proof |
|---|---:|---|
| [REPORT-SQL-STEPS-116](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) | 88/100 | Typed SQL evidence in both renderers, then consumer acceptance |
| [MOCK-FAULT-SCRIPT-111](libraries/ATF_Console_Mock_Feedback.md#mock-fault-script-111--compare-the-two-existing-failure-fixtures-before-extracting) | 78/100 | Shared behavior demonstrated by both original fixtures |

<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## Contract owners

Use the [architecture atlas](../architecture/ATF_Context_Atlas.md) for shared contracts and the [workspace map](../execution/ATF_Workspace_Synchronization.md#workspace-map) for producer and consumer responsibilities.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
## Consumer acceptance

J1 coordinates shared consumer requirements and AI design. Each consumer qualifies its own integration.

<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Where each result belongs

| Information | Location |
|---|---|
| Open criterion and closing proof | Domain feedback |
| Validated behavior and permanent checks | Owner’s guide |
| Execution evidence | [Release evidence](../../release/README.md) |
| Verified test-change control | [Technical baseline](../governance/ATF_Test_Changes_Baseline.md) |

[Feedback maintenance standard](../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise)
