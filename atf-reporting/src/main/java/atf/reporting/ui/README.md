<a id="atf-reporting-ui---from-checkpoint-to-renderer-ports"></a>
<a id="atf-reporting-ui--de-la-checkpoint-la-porturile-rendererului"></a>
# ATF Reporting UI — de la checkpoint la porturile rendererului

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Consumatorul furnizează acțiunile, comparațiile și capturile. Reporting păstrează proveniența și publică dovezile prin rendererul ales.

[Atlasul Reporting](../README.md) · [Contractul fluxului unificat](../../../../../../README.md#unified-flow-projection)

| Responsabilitate | Cod |
|---|---|
| Fațada publică și profilul | [UiExtentReportSession](UiExtentReportSession.java), [UiExtentReportOptions](UiExtentReportOptions.java) |
| Ciclul de viață al scenariului și al fazei | [UiScenarioLifecycle](UiScenarioLifecycle.java), [UiPhaseLifecycle](UiPhaseLifecycle.java) |
| Enunț, verdicte și capturi eligibile | [UiUnifiedFlowProjection](UiUnifiedFlowProjection.java) |
| Protocolul scope-urilor și publicarea schimburilor API | [UiEvidencePublisher](UiEvidencePublisher.java), [UiApiValidationEvidence](validation/UiApiValidationEvidence.java) |
| Cauza originală și dovezile de eșec | [UiFailureEvidencePublisher](failure/UiFailureEvidencePublisher.java) |

<a id="route-of-change"></a>
<a id="traseul-unei-modificări"></a>
## Traseul unei modificări

Ciclul de viață păstrează timpul fazei. Proiecția grupează checkpointurile și păstrează ordinea sursă. Publicarea trimite planul la porturile de raport, închide o singură dată fiecare scope deschis și păstrează cauza originală.

Un checkpoint exclusiv API păstrează ownership-ul API. Un schimb fără răspuns își păstrează verdictul explicit, diagnosticul și încercările sub propria cerere.

<a id="active-evidence-and-criteria"></a>
<a id="probe-și-criterii-active"></a>
## Verificare

[Probele fluxului și ale rendererelor](../../../../../../../atf-reporting-tests/README.md#unified-flow-verification) · [Protocolul erorilor de publicare](../../../../../../README.md#cauza-publicării-și-scope-urile-deținute)

<a id="neutral-observations-on-uiphase"></a>
<a id="observații-neutre-pe-uiphase"></a>
## Observații neutre pe UiPhase

[UiPhase](UiExtentReportSession.java) expune observation și supportsObservations prin lifecycle-ul existent.

- [UiPhaseLifecycle](UiPhaseLifecycle.java) validează starea, deleagă portului fazei și separă publicarea de timing-ul măsurat.
- [ReportObservation](../model/ReportObservation.java) păstrează fapte typed, fără request-uri ori assertions inventate.
- Corpul observației folosește limita body configurată; expected/observed ACTION/OBSERVE au separat preview 240 plus celulă completă redactată.
