<a id="atf-j0---register-of-active-loopholes"></a>
<a id="atf-j0--registrul-lacunelor-active"></a>
<a id="atf-j0--active-gap-registry"></a>
# ATF J0 — registrul lacunelor active

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

- [Feedback pentru biblioteci și mentenanță](libraries/README.md)
- [Feedback pentru raportare și dovezile consumatorilor](reporting/README.md)

Registrul J0 urmărește lacunele Core, Reporting, Console, Mock, Test Kit, Debug UI și Governance Kit, inclusiv regresiile generice Reporting. [Atlasul](../architecture/ATF_Context_Atlas.md) indică ownerii contractelor livrate, iar registrul J1 urmărește cerințele comune din afara bibliotecilor și scenariile AutoEx/Shop.

[Workspace-urile](../execution/ATF_Workspace_Synchronization.md) separă J0 sursă, J1 consumer web și J2 WIP pentru Kafka/mesagerie cu Setup în Podman. Un rezultat sau o prioritate nu se transferă automat între ele.

<a id="common-libraries"></a>
<a id="biblioteci-comune"></a>
## Biblioteci comune

J0 deține codul, contractele publice, testele native, împachetarea și feedback-ul Core, Reporting, Console, Mock, Test Kit, Debug UI și Governance Kit, inclusiv constatările venite din consumerii ATF. [Ghidul de mentenanță](../../lib/README.md) definește o singură cerință per problemă și acceptanțe distincte la consumeri.

| Bibliotecă / probă | Backlog canonic |
|---|---|
| Core | [Core](ATF_Core_Feedback.md) |
| Reporting | [Reporting](ATF_Reporting_Feedback.md) |
| Regresii generice Reporting | [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md) |
| Console și Mock | [Console / Mock](libraries/ATF_Console_Mock_Feedback.md) |
| Test Kit | [Test Kit](ATF_Common_Test_Support_Feedback.md) |
| Governance Kit | [Governance Kit](ATF_Governance_Library_Feedback.md) |
| Debug UI | [Contractul Debug UI și ownership-ul feedback-ului](../architecture/ATF_Platform_Libraries.md#debug-ui-ownership-and-acceptance) |

<a id="maintenance-governance"></a>
<a id="guvernanța-mentenanței"></a>
## Guvernanța mentenanței

| Domeniu | Criterii deschise |
|---|---|
| Spații de lucru | [Verificările reactorului și ale consumatorilor](libraries/ATF_Maintenance_Feedback.md) |
| Documentație | [Ghidurile sursă, admiterea nativă și adoptarea regulii de limbă](ATF_Documentation_Feedback.md) |
| Governance Kit | [Interpretarea legendelor, admiterea timpurie și adoptarea la consumatori](ATF_Governance_Library_Feedback.md) |

<a id="active-maintenance-priorities"></a>
<a id="priorități-de-mentenanță-activă"></a>
## Priorități de mentenanță activă

Tabelul ordonează constatările de mentenanță Reporting care au deja o notă. Prioritatea însumează impactul (40), lacuna rămasă (30), fezabilitatea (20) și documentația de completat (10).

| Constatare | Prioritate / 100 | Verificare rămasă |
|---|---:|---|
| [Valori UI integrale](reporting/ATF_Android_UI_Reporting_Feedback.md#report-ui-assertion-full-evidence-133--valori-lungi-capturate-înainte-de-preview) | 88 | Capturează valorile înainte de previzualizare și verifică afișarea sigură. |
| [Dosarul de dovezi calificate](reporting/ATF_Reporting_Tests_Feedback.md#report-qualified-release-dossier) | 86 | Califică în J0 dosarul Reporting legat de sursă. |
| [Pornirea browserului la rece](reporting/ATF_Reporting_Tests_Feedback.md#report-browser-sdk-handshake) | 85 | Califică probele din sursă și din JAR în limitele fazelor existente. |
| [API public susținut](ATF_Reporting_Feedback.md#report-public-api-43--suprafață-susținută-și-ownership) | 81 | Declară API-ul susținut, capabilitățile adaptoarelor și compatibilitatea. |
| [Oracolul testelor Reporting](reporting/ATF_Reporting_Tests_Feedback.md#report-test-audit-60--o-dovadă-identificabilă-pentru-fiecare-scenariu) | 80 | Leagă fiecare dovadă de scenariul său și acoperă cazurile de refuz rămase. |
| [Timpul total al scenariului](ATF_Reporting_Feedback.md#report-duration-scenario-wall-141--elapsed-vs-aggregated-step-time) | 76 | Separă timpul total al scenariului de suma timpilor pe pași. |
| [Contractul de publicare](ATF_Reporting_Feedback.md#report-release-contract-45--ce-conține-și-ce-promite-pachetul) | 73 | Verifică instrumentele declarate și metadatele de distribuție. |
| [Profilul de observație UI](ATF_Reporting_Feedback.md#report-observation-contract--domeniul-validatorului-de-artefact) | 72 | Leagă captura de acțiunea și contextul declarate. |
| [Insigna de rezultat în rendererul de rezervă](ATF_Reporting_Feedback.md#report-fallback-result-width-101--regresie-geometrică-pentru-badge) | 64 | Măsoară insigna WARNING în celula cu rezultatul. |
| [Proiecția dovezilor pe faze](ATF_Reporting_Feedback.md#report-flow-projection-36--plan-de-dovezi-separat-de-publicare) | 62 | Verifică ordinea fazelor, responsabilul, cauzele și timpii în ambele renderere. |

Celelalte puncte Reporting rămân în [registrul bibliotecii](ATF_Reporting_Feedback.md) și în [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md). [Extensia SQL](ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile) are propriile criterii de proiectare și acceptare. [Constatarea din Whist](reporting/Whist_Assertion_Redaction_Feedback.md) urmărește păstrarea textului obișnuit și mascarea credențialelor Basic.

<a id="checked-contracts-and-controls"></a>
<a id="contracte-și-controale-verificate"></a>
## Ownerii contractelor

[Atlasul](../architecture/ATF_Context_Atlas.md) trimite contractele reutilizabile la ownerii normativi; [controalele schimbărilor de teste](../governance/ATF_Test_Changes_Baseline.md) păstrează bazele Git imuabile. Dovezile livrării către consumeri și criteriile încheiate nu sunt duplicate în acest backlog.

<a id="requirements-transferred-to-j1"></a>
<a id="cerințe-transferate-în-j1"></a>
## Cerințe transferate în J1

- [Harta workspace-urilor](../execution/ATF_Workspace_Synchronization.md#workspace-map) indică J0 drept responsabil pentru Governance Kit, Test Kit și Debug UI. J1–J7 consumă Test Kit ca JAR, iar J1 este primul consumator Debug UI.
- Registrul J1 urmărește designul AI, coordonarea consumatorilor și acceptanța în proiect. La transfer se păstrează identificatorul și dovezile până la îndeplinirea criteriului.

<a id="preservation-promotion-and-verification"></a>
<a id="păstrare-promovare-și-verificare"></a>
## Păstrare, promovare și verificare

| Situație | Acțiune și autoritate |
|---|---|
| contract deja implementat | păstrează regula la README-ul ownerului; indexul trimite la ea prin [atlas](../architecture/ATF_Context_Atlas.md) |
| lacună reală | trigger, observație, owner, prioritate și criteriu de închidere în feedback-ul domeniului |
| rezultat parțial | precizează limita și restanța; un guard verde nu închide alt scenariu |
| control Git verificat | [baseline](../governance/ATF_Test_Changes_Baseline.md); nu se rebazează ori prelungește implicit |

[Protocolul documentar](../practices/README_Atf_DocumentationBestPractices.md#păstrarea-și-ștergerea-feedback-ului) și [build-ul în TMP](../execution/ATF_Build_And_Execution_Safety.md) guvernează fiecare increment. Criteriul se elimină numai după probă și promovarea contractului stabil.

[Admiterea surselor](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md), [excepțiile de coeziune](ATF_Reporting_Feedback.md#report-cohesion-admission--bound-reviewed-package-exceptions) și [orientarea în documentație](ATF_Documentation_Feedback.md#doc-entrypoint-focus--concise-orientation-and-exact-prose) păstrează criteriile deschise la responsabilii lor.
