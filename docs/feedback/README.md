<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — active gap registry

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

- [Library and maintenance feedback](libraries/README.md)
- [Reporting and consumer evidence feedback](reporting/README.md)

The J0 registry tracks Core, Reporting, Console, Mock, Test Kit, Debug UI and Governance Kit gaps, including generic Reporting regressions. The [atlas](../architecture/ATF_Context_Atlas.md) routes delivered contracts to their owners; the J1 registry owns shared requirements outside the libraries and AutoEx/Shop scenarios.

[Workspaces](../execution/ATF_Workspace_Synchronization.md) separates J0 source, J1 web consumer and J2 WIP for Kafka / Setup messaging in Podman. A result or priority shall not be transferred automatically to each other.

<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
## Common libraries

J0 owns Core, Reporting, Console, Mock, Test Kit, Debug UI and Governance Kit implementation, public contracts, native tests, packaging and feedback, including findings from ATF consumers. The [maintenance guide](../../lib/README.md) defines one requirement per defect and independent consumer acceptance.

| Library / evidence | Canonical backlog |
|---|---|
| Core | [Core](ATF_Core_Feedback.md) |
| Reporting | [Reporting](ATF_Reporting_Feedback.md) |
| Reporting generic regressions | [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md) |
| Console and Mock | [Console / Mock](libraries/ATF_Console_Mock_Feedback.md) |
| Test Kit | [Test Kit](ATF_Common_Test_Support_Feedback.md) |
| Governance Kit | [Governance Kit](ATF_Governance_Library_Feedback.md) |
| Debug UI | [Debug UI contract and feedback ownership](../architecture/ATF_Platform_Libraries.md#debug-ui-ownership-and-acceptance) |

<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
## Maintenance governance

[Workspace feedback](libraries/ATF_Maintenance_Feedback.md) keeps the ownership of the whole- reactor gates and J0 / J1. The combined point entry, readonly checks and closing criteria are executable and related to process documentation.

Source-library editorial criteria belong to [documentation feedback](ATF_Documentation_Feedback.md); shared consumer criteria remain with J1. Adoption of the English-source rule beyond J1 remains open there until each applicable owner adds and verifies its own language-aware gate.

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Active maintenance priorities

Scores express priority, rather than quality or coverage: impact/40 + gap/30 + workability/20 + documentation debt/10. The criterion and its evidence remain with the owner.

| Order | Owner and criterion | Priority / 100 | Actual retention |
|---:|---|---:|---|
| 1 | [Full UI values](reporting/ATF_Android_UI_Reporting_Feedback.md#report-ui-assertion-full-evidence-133--valori-lungi-capturate-înainte-de-preview) | 88 | capture before the caller’s preview and safe disclosure; ACTION / OBSERVE is already delivered |
| 2 | [Qualified release evidence dossier](reporting/ATF_Reporting_Tests_Feedback.md#report-qualified-release-dossier-2026-11-24) | 86 | controlled persistence of only qualified report sets, linked to source, package identity and execution receipts |
| 3 | [Supported public API](ATF_Reporting_Feedback.md#report-public-api-43--suprafață-susținută-și-ownership) | 81 | delimitation of the surface, adaptor capabilities and compatibility |
| 4 | [Reporting test oracle](reporting/ATF_Reporting_Tests_Feedback.md#report-test-audit-60--o-dovadă-identificabilă-pentru-fiecare-scenariu) | 80 | exact identification of the evidence, selection of the owner in the external sample and remaining negative matrix |
| 5 | [release contract](ATF_Reporting_Feedback.md#report-release-contract-45--ce-conține-și-ce-promite-pachetul) | 73 | declared toolchain automatic gate and external distribution metadata |
| 6 | [UI Observation Profile](ATF_Reporting_Feedback.md#report-observation-contract--domeniul-validatorului-de-artefact) | 72 | PNG intent and its association to the action / owner declared |

The extension of SQL requested, [REPORT-SQL-STEPS-116](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile), remains separate from the maintenance note of the delivered behaviour.

[Redaction of assertions labels](reporting/Whist_Assertion_Redaction_Feedback.md) follows the point case in which the business text with `basic` loses a word. The closing probe must also preserve masking of real Basic credentials.

Literal redaction, MIME, correlation and lifecycle contracts retain their evidence. Core separately verifies the cancellation of HttpClient and URLConnection; the acceptance of each consumer remains distinct.

Do not enter functionality just to achieve a note; prioritise the proven correctness, auditability and ownership.

<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## Contract owners

The [atlas](../architecture/ATF_Context_Atlas.md) routes reusable contracts to their normative owners; [test-change controls](../governance/ATF_Test_Changes_Baseline.md) retain immutable Git bases. Consumer delivery receipts and completed criteria are not duplicated in this backlog.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
## Requirements transferred to J1

- The [workspace map](../execution/ATF_Workspace_Synchronization.md#workspace-map) names J0 as the owner of Governance Kit, Test Kit and Debug UI. J1–J7 consume Test Kit as a JAR, and J1 is the first Debug UI consumer.
- The J1 registry tracks AI design, consumer coordination and project adoption. Transferred requirements keep their identifiers and evidence until the owning project meets its acceptance criterion.

<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Preservation, promotion and verification

| Situation | Action and authority |
|---|---|
| contract already implemented | keep the rule at README; index sends to it via [atlas](../architecture/ATF_Context_Atlas.md) |
| actual gap | trigger, observation, owner, priority and closing criterion in domain feedback |
| partial result | specify limit and delay; a green guard does not close any other scenario |
| verified Git control | [baseline](../governance/ATF_Test_Changes_Baseline.md); no implicit rebasing or extension |

The [documentation protocol](../practices/README_Atf_DocumentationBestPractices.md#păstrarea-și-ștergerea-feedback-ului) and [TMP build process](../execution/ATF_Build_And_Execution_Safety.md) govern every increment. Remove a criterion only after its probe passes and its durable contract is promoted.

[Source admission](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md), [cohesion exceptions](ATF_Reporting_Feedback.md#report-cohesion-admission--bound-reviewed-package-exceptions) and [documentation orientation](ATF_Documentation_Feedback.md#doc-entrypoint-focus--concise-orientation-and-exact-prose) retain open criteria at their owners.
