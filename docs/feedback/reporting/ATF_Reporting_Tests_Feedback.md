<a id="atf-reporting-tests---independent-oracles-and-source-acceptance--jar"></a>
<a id="atf-reporting-tests--oracole-independente-și-acceptanță-sursăjar"></a>
# ATF Reporting Tests — oracole independente și acceptanță sursă/JAR

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Acest feedback deține corectitudinea probelor din `atf-reporting-tests`: oracol, fixture, classpath, navigare și acceptanța browserului. [Implementarea bibliotecii](../ATF_Reporting_Feedback.md) păstrează lifecycle-ul, API-ul public, publicarea și release-ul; un test reparat nu închide implicit acel criteriu.

Un candidat de bibliotecă cere și probele canonice afectate, cu ieșirea integrală păstrată în staging. O selecție focalizată verde nu certifică inventarul rezidual.

| Decizie obligatorie | Refuzul unei închideri premature |
|---|---|
| clasificați defectul înaintea modificării expected-ului | nu schimbați `component` în `execution` numai pentru verde; justificați ownerul cauzei și proba lui |
| oracolul citește dovada publicată a scenariului | textul găsit în script/CSS sau în alt scenariu nu dovedește verdict, captură ori comparație |
| verificați dovada exactă după navigare | tabul Tests vizibil și titlul comun `Failure evidence` nu confirmă faza și ordinalul |
| păstrați două limite de distribuție | runtime-ul JAR nu primește sursa producătorului pentru a satisface un fixture |
| controalele negative rămân executabile | eliminarea unei capturi, schimbarea unui verdict ori ascunderea dovezii originale trebuie detectate separat |

<a id="report-test-audit-60---identifiable-evidence-for-each-scenario"></a>
<a id="report-test-audit-60--o-dovadă-identificabilă-pentru-fiecare-scenariu"></a>
## REPORT-TEST-AUDIT-60 — o dovadă identificabilă pentru fiecare scenariu

**Prioritate: 80/100** = impact 31 + lacună 24 + lucrabil 18 + documentare 7. **Owner:** Reporting Tests pentru fixture-ul neutru și oracol; consumerii pentru asocierea fault-ului și expected-ul aplicației.

Căutarea unui marker în întregul HTML poate găsi template-ul JavaScript ori dovada altui scenariu. Un raport comun cu mai multe negative cere identificarea scenariului, fazei, ownerului, ordinalului și capturii originale.

- Auditul Shop confirmă și copii DOM ascunse după navigarea runtime: numărarea
  globală poate găsi 270 de rânduri, deși flow-ul activ afișează corect 135. Oracolul trebuie să identifice ownerul activ și comparația originală; vizibilitatea singură nu înlocuiește identitatea sau inventarul semantic.

Regresiile permanente acoperă ordinalele originale ACTION/OBSERVE/comparison, etichetele de eșec repetate, navigarea inversă și reload. Păstrați [contractul catalogului](../../../atf-reporting-tests/src/test/java/atf/reporting/ui/contract/UiFailureCatalogueContractTest.java) și [testele de navigare publicată](../../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java); nu relistați acoperirea nominală ca lacună.

- [ ] Reconciliați matricea de mutații sursă/JAR rămasă pentru fiecare dovadă și scenariu; identificați degradarea de captură/owner/valoare fără refuz independent înaintea unui fixture nou.
- **Limitare păstrată a probei externe generice:** [AssertionAuditObservationDisclosureProbe.verify(Path)](../../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/assertions/AssertionAuditObservationDisclosureProbe.java) selectează primul owner/disclosure al raportului, apoi cere necondiționat textul fixture-ului `not captured`. Rularea pe raportul JUnit curent al Shop a trecut navigarea în browser, izolarea stării colapsate și deschiderea rândurilor de observație; proba a eșuat ulterior numai la această așteptare de text, fără legătură cu randarea. Modul local cu fixture intern trece 1/1. Nu indică un defect de randare al consumerului, ci faptul că modul pentru rapoarte externe nu selectează ownerul/scenariul intenționat înainte să aplice un oracol specific fixture-ului.
Acceptanța browser deținută de J1 verifică acum ambele rapoarte Maven reale. Această livrare nu schimbă selecția primului owner din proba generică de mai sus și nu închide matricea neutră de mutații.

- [ ] Faceți acceptanța raportului extern să identifice ownerul, faza și observația așteptate înaintea verificării conținutului. Înlocuiți markerul necondiționat din primul disclosure cu un contract explicit, neutru față de fixture; negativele trebuie să mute sau să elimine doar dovada selectată și să fie refuzate pentru motivul respectiv.
- [ ] Controlul negativ elimină numai captura unui caz, mută dovada la un
      sibling sau inversează numai verdictul lui; oracolul trebuie să refuze fiecare variantă fără să fie satisfăcut de script ori de alt scenariu.
- [ ] Verificați explicit focusul linkului Fails la navigarea cu tastatura.
      Probele existente folosesc deja Enter în Extent și fallback și verifică revenirea la comparația exactă după reload. Space rămâne pentru disclosure.
- [ ] Păstrați preview-ul implicit 240 și bugetele configurate; comparația
      integrală precede redacția. Un mismatch după limita preview-ului rămâne FAIL fără publicarea integrală a valorilor ori expunerea unui secret.

**Închidere:** fiecare degradare focalizată are refuz observabil și diagnostic cu identitatea dovezii. [Proba business a consumerilor](../../execution/ATF_Testing_Guide.md#acceptanța-business-individual-și-prin-suită) rămâne la aplicație; fixture-ul neutru nu aduce Shop/AutoEx în Reporting Tests.

<a id="proof-required-for-handoff"></a>
<a id="dovada-cerută-pentru-handoff"></a>
## Dovada cerută pentru handoff

| Livrabil | Criteriu |
|---|---|
| clasificare | implementare, test/oracol, fixture sau document; cauza și ownerul sunt explicite |
| regresie | nominal și negativ independent, fără praguri relaxate ori teste ascunse |
| distribuție | sursa izolată și consumerul JAR au classpath verificat; assets din același candidat |
| browser | fază și comparație exacte, două diagnostice omonime, tastatură, reload și panou îngust |
| acceptare | gate-urile relevante trec, criteriul demonstrat se elimină, controlul Git verificat trece în baseline |

Contractele și selecțiile sunt la [README-ul modulului](../../../atf-reporting-tests/README.md). Build-ul și auditul respectă [procesul izolat](../../execution/ATF_Build_And_Execution_Safety.md); documentele normative nu păstrează artifacte sau rezultate datate.

<a id="report-test-fallback-result-width-101-cell-geometry-result"></a>
<a id="report-test-fallback-result-width-101--geometria-celulei-result"></a>
## REPORT-TEST-FALLBACK-RESULT-WIDTH-101 — geometria celulei RESULT

**Prioritate: 64/100.** [Criteriul bibliotecii](../ATF_Reporting_Feedback.md#report-fallback-result-width-101--regresie-geometrică-pentru-badge) păstrează martorul istoric și cere măsurarea geometrică a codului/JAR-ului actual. Testele existente verifică alocarea dinamică și alte familii, dar nu publică WARNING ca badge în celula RESULT.

- [ ] Extindeți fixture-ul geometric existent cu verdicturile PASS, FAIL și
      WARNING plus header lung; măsurați lățimea reală a badge-ului, celulei și tabelului la viewport normal și îngust în Extent/fallback.
- [ ] Refuzați mutantul care restrânge numai RESULT, apoi confirmați ultima
      coloană/rând, wrapping și preview 240. Reutilizați fixture-ul existent dacă permite un oracol independent; nu impuneți o clasă nouă fără motiv.

**Închidere:** regresia reproduce overflow-ul vechi și refuză mutantul, apoi verifică sursa și JAR-ul real. Proba de valori din consumer rămâne acolo; fixture-ul și oracolul generic de geometrie sunt deținute permanent în J0.

## REPORT-TEST-SQL-STEPS-116 — probe dedicate SQL

**Prioritate: 88/100** = impact 35 + lacună 26 + lucrabil 18 + documentare 9. **Owner:** atf-reporting-tests pentru componentele neutre și oracolele de randare; nativele modelelor/configurației aparțin atf-reporting. Aceste probe sunt cerute pentru [contractul SQL nou](../ATF_Reporting_Feedback.md#report-sql-steps-116--query-uri-și-rezultate-auditabile), nu implementate în acest increment documentar.

Fixture-urile primesc fapte SQL capturate, fără Eventuate, H2 sau conexiune reală în harness. Execuția JDBC independentă și selecțiile individual/suită rămân acceptanța J2; un fixture neutru nu dovedește tranzacțiile aplicației.

| Familie componentă propusă | Oracol independent obligatoriu |
|---|---|
| disclosure și identitate | query plus bind-uri exacte în faza corectă, inclusiv două titluri identice, vecin PASS și SQL error controlat |
| bugete și redacție | query 4.096, bind-uri 2.048, rezultate 16.384 și payload SQL cumulat 1.048.576; fiecare configurabil separat, fără leak în canale ascunse |
| tabel rezultate | zero/unul/multe rânduri, duplicate de rând și de etichetă coloană, ordine fixă, NULL/gol, întregi mari și zecimale exacte |
| lifecycle și ownership | cauză inițială, cleanup secundar, cancel și captură parțială, publicare refuzată/repetată și niciun callback JDBC ori assertion reevaluat |

Separați familiile în pachete coezive în limita existentă de opt clase; nu creați un modul nou. AtfComponentTest și selecțiile explicite rămân vizibile; un test contractual închis nu dispare din suita de regresie.

<details>
<summary><strong>Matricea de regresie și probele negative</strong></summary>

- Pentru fiecare buget verificați limita minus unu, limita exactă și limita
  plus unu, valoare mică validă și configurații invalide/overflow. Schimbarea limitei rezultatelor nu trebuie să modifice limita query-ului sau preview-ul 240.
- Numărați separat code points vizibile și payload-ul efectiv serializat.
  Includeți diacritice, emoji compuse, markup care amplifică escaping-ul, parametri sensibili și multe execuții care epuizează bugetul cumulat.
- Oracolul scanează DOM, JSON, script, atribute și indexul de căutare pentru
  full payload/secret interzis; markerul de omisiune este inclus în buget și documentul final rămâne valid. Verificați și publicarea concurentă.
- Includeți eroare SQL așteptată într-un test PASS și eroare neinterceptată
  într-un FAIL, SQLState/vendor code și cauza originală; nu deduceți verdictul numai din existența unui error field sau din culoarea tabelului.
- Un mismatch după toate limitele de preview rămâne FAIL. SQL-only legitim,
  assertion-only și combinația UI/API/SQL se verifică fără request-uri fictive; includeți setup eșuat înaintea body-ului și cleanup eșuat după body.
- Mutați numai query-ul, bind-urile, rândul ori verdictul la un sibling omonim;
  eliminați o coloană duplicată, rotunjiți un număr, ascundeți full payload-ul peste plafon ori scurgeți un secret. Fiecare mutant trebuie refuzat independent.
- În Extent și fallback inspectați toate disclosure-urile, lățimea disponibilă,
  ultima coloană/rând, scroll interior, Enter/Space, panou îngust, reload și linkurile Tests/Fails/Overview către aceeași execuție și cauză.

</details>

**Închidere:** componente permanente și controale negative, matrice pe sursă izolată și JAR fizic fără sursa producătorului, plus audit browser pentru ambele renderere. Receipt-ul leagă scenariul, faza, ID-ul execuției și limitele efective; un marker găsit ori un screenshot singur nu închide criteriul.

J2 adoptă apoi noul candidat și extinde matricea proprie de 18 rapoarte SQL cu query/bind-uri/schema efectiv capturate. Acceptanța anterioară J9 rămâne istorică.

<a id="concrete-inputs-for-j0-components---2026-11-01"></a>
<a id="intrări-concrete-pentru-componentele-j0--2026-11-01"></a>
### Intrări concrete pentru componentele J0 — 2026-11-01

- [Matricea J2](https://github.com/crististefanita/atf_j2/blob/HEAD/docs/ATF_SQL_Live_Verification.md) furnizează acum query/binds/schema/rows typed și erori controlate, în 12 Extent/fallback. Adăugați fixture-uri neutre permanente pentru fiecare familie de mai sus, fără copierea H2 sau a suitei JDBC în Reporting Tests.
- Păstrați negativele query absent, ID diferit de metadata, DECIMAL rotunjit și rând/coloană duplicată pierdută. Adăugați cross-owner cu titluri identice și SQL-only fără HTTP; refuzul legacy J10 este istoric; J12 oferă profilul explicit, iar acceptoarele J2 îl adoptă separat.
- Verificați separat captura parțială JDBC, tăierea HTML configurată și testul PASS care verifică o eroare SQL așteptată. Un error field nu impune FAIL asupra comparațiilor care au trecut; eroarea neconsumată păstrează FAIL și cauza originală.

## Current regression boundaries

- SQL-STEPS-116, matricea de mutații per dovadă și geometria RESULT au criterii de închidere distincte.
- [Test Kit](../ATF_Common_Test_Support_Feedback.md) deține capturarea și proiecția comparațiilor. [Coordonarea J1](https://github.com/crististefanita/atf_j1/blob/HEAD/lib/README.TestKit.md) păstrează integrarea în consumeri.
- [Capturarea aserțiunilor UI lungi](ATF_Android_UI_Reporting_Feedback.md#report-ui-assertion-full-evidence-133--valori-lungi-capturate-înainte-de-preview) rămâne separat de contractele ACTION/OBSERVE și TEXT literal deja livrate.

Probele permanente pentru inspector, timing, PNG, navigare și pornirea la rece sunt documentate la [ownerul testelor](../../../atf-reporting-tests/README.md), în [contractul de audit](../../reporting/ATF_Inline_Audit_Contract.md#acceptanță-permanentă) și în [contractul de navigare](../../reporting/ATF_Large_Report_Navigation.md#permanent-verification).
<a id="public-adapter-and-api-client-boundary"></a>
<a id="limita-adaptorului-public-și-a-clientului-api"></a>
## Limita adaptorului public și a clientului API

[Ghidul bibliotecii](../../../lib/README.Reporting.md) deține exemplul portabil; compatibilitatea API-ului susținut și capabilitățile adaptoarelor rămân deschise mai jos.

- [ ] Caracterizați adaptoarele legacy ușoare: capturile, acțiunile, diagnosticele de execuție și agregatele obligatorii sunt publicate sau primesc un refuz explicit de capabilitate; un apel fără efect nu este dovadă auditabilă.
- [ ] Exercitați un client declarat susținut contra JAR-ului fizic, fără clase
      interne ale producerului; comparați separat semnăturile susținute și presupunerile runtime/vendor. Ghidul existent demonstrează numai exemplul documentat și publicarea de bază.

<a id="report-unit-baseline-149--restore-the-complete-existing-unit-gate"></a>

Contractul suitei canonice, al hostului Fails și al controalelor negative este menținut în [Reporting Tests](../../../atf-reporting-tests/README.md). Controalele tehnice eligibile rămân în [baseline](../../governance/ATF_Test_Changes_Baseline.md).

<a id="report-test-controls-150--reconcile-existing-java-changes-at-the-real-review-base"></a>

Eligibilitatea controalelor Git este guvernată de [baseline-ul tehnic](../../governance/ATF_Test_Changes_Baseline.md), cu path-uri exacte și baza reală a revizuirii.

<a id="report-test-setup-153--inițializare-browser-cu-termen-propriu"></a>

- [Setup-ul și verdictul terminal](../../../atf-reporting-tests/README.md#setup-browser-și-verdict-terminal)
  separă inspecția statică de proba browser.
- Controalele pentru factory necooperant, cleanup, cauza inițială și ownership
  rămân permanente. [Controlul tehnic](../../governance/ATF_Test_Changes_Baseline.md)
- Inventarul leagă PID-ul de timpul de start și urmărește lanțul de părinți până
  la worker. Terminarea confruntă din nou generația capturată înainte de semnal, inclusiv când sistemul reutilizează PID-ul.

<details>
<summary><strong>Control tehnic — REPORT-BROWSER-LIFECYCLE-154-CONTROL</strong></summary>

```yaml
testChanges:
  - id: REPORT-BROWSER-LIFECYCLE-154-CONTROL
    status: ACTIVE
    base: 2f33813701b47e362b8091c6aca7c1c2b602727d
    expires: 2026-11-25
    reason: "Izoleaza selectia originala si lifecycle-ul SDK. Executa un singur plan Jupiter si clasifica discovery in bugetul de verificare. Confirma iesirea arborelui Chromium detinut de worker pe Windows. Pastreaza asertiunile si pragurile originale, inclusiv cleanup-ul global legacy."
    proof: >-
      mvn -pl atf-reporting-tests -am -Dsurefire.failIfNoSpecifiedTests=false -Dtest=AtfReportingUnitSuite,AtfReportingBrowserSuite test;
      mvn -pl atf-reporting-tests -Preporting-release -Datf.reporting.test.version=1.0.0-j23 -Dtest=AtfReportingUnitSuite,AtfReportingBrowserSuite test
    paths:
      - atf-reporting-tests/src/test/java/atf/reporting/runtime/core/ExtentReportRuntimeScriptTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportEvidenceLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/api/ApiReportContractValidation.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/table/PublishedEvidenceTableLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/ReportTreeLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/api/ApiReportUiFlow.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failure/UiFailureReportInspector.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/failurecontext/ReportFailureContextLocators.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/verdict/VerdictReportLocators.java
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneVerdictComponentTest.java
      - atf-reporting-tests/pom.xml
      - atf-reporting-tests/src/test/java/atf/reporting/api/request/ObservedBodyAuditComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/api/request/ObservedRequestEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/StaticHtmlScreenshotAdapter.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/StaticHtmlScreenshotAdapterTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserBoundaryContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserPhaseChannelContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserPhaseDeadlineContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserProcessInventoryContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/contract/BrowserResourcesContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserLifecycleGovernanceTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserReachabilityContractTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/governance/BrowserSourceInventory.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserClassRun.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserSelection.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/BrowserTestBoundary.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/JunitBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/junit/ReportBrowserTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserLease.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeBudget.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeDiagnostics.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeScope.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeWorker.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserPhaseChannel.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserPhaseDeadline.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/BrowserProcessInventory.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/OwnedChromiumProcess.java
      - atf-reporting-tests/src/test/java/atf/reporting/browser/process/OwnedChromiumProcessContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/playwright/ReportingBrowserSession.java
      - atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingBrowserSuite.java
      - atf-reporting-tests/src/test/java/atf/reporting/observation/ReportObservationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/observation/ObservationBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/reporting/support/request/ObservedRequestFixture.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/ComponentAssertionStepReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/ApiReportRenderedEvidenceComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/CategoryOutcomeFlowAuditorTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/UiApiVerdictProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/audit/UiFailureCorrelationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/composition/SelfContainedAuditBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/TerminalApiExecutionReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/execution/UiTerminalExchangeReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/PublishedFailureNavigationEdgeComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/TerminalFailureNavigationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiFailureContextComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/failurecontext/UiTimeoutReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/BodyOnlyUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/flow/PhaseUnifiedFlowComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ApiExchangeParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/EvidenceDisclosureAriaComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ExtentReportDisclosureBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportApiViewportParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportBulkDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/ReportPhaseAuditBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/disclosure/SiblingDisclosureStateComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/duration/OverviewDurationProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/json/JsonEvidenceFidelityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/network/NetworkCaptureEvidenceTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ReportArtifactProfileComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/SelfContainedArtifactOfflineComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/retry/ApiRetryProjectionContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/table/TableViewportBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/validation/ApiValidationDisclosureComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceColumnSizingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/EvidenceTableVisibilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/FallbackLongTitleComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/layout/PublishedEvidenceTableComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/BrowserProbeProcessComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/lifecycle/UiSetupFallbackParityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/ColdStartReadinessComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/LargeReportNavigationBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/navigation/TimelineTitleEncodingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/AssertionIndicatorComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/FallbackIndexPresentationComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/presentation/ReportSystemMetadataComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/preview/LegacyPreviewBudgetComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/provenance/UiActionAttributionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/readability/NarrowEvidenceReadabilityComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/recovery/BackendRecoveryObservationReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/regression/UnitBaselineBehaviorComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/screenshot/ScreenshotViewerBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/section/contract/SectionAuditRegistryTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ComponentExecutionDiagnosticReportTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/RecordedPublicationTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/timing/ReportPhaseTimingComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiFullValueBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/values/UiRowProjectionBrowserComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/QueryFailureReportComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/verdict/ReportingVerdictProjectionComponentTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/configurable/CategoryCardinalityBrowserFixtureTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/FailureEvidenceFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/failure/UiFailureReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/navigation/ReportNavigationAggregationFlowTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/sanity/UiThenDisclosureSanityTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/section/SelectedApiTestsReportUiTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/ReportAuditContext.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/audit/query/QueryFailureReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/diagnostic/ReportPhaseAuditProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/EvidenceDisclosureAriaProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ExtentReportDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/disclosure/ReportBulkDisclosureProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/duration/OverviewDurationProjectionProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/execution/UiTerminalExchangeProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiFailureContextProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurecontext/UiTimeoutReportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationEdgeProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/FailureNavigationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/failurenavigation/TerminalFailureIndexProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/BodyOnlyUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/flow/PhaseUnifiedFlowProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/layout/EvidenceColumnSizingProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/navigation/FallbackLongTitleProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/parity/ApiExchangeParityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/preview/LegacyPreviewBudgetProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/readability/NarrowEvidenceReadabilityProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/ApiReportRenderedEvidenceProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiApiVerdictProjectionProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/reconciliation/UiFailureCorrelationProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableMutation.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/PublishedEvidenceTableProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/table/TableViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/inspection/viewport/ReportApiViewportProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/lifecycle/BrowserResources.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/lifecycle/SinglePageBrowserProbe.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/support/locators/readability/ReportReadabilityLocators.java
      - atf-reporting-tests/src/test/resources/META-INF/services/org.junit.platform.launcher.LauncherDiscoveryListener
      - atf-reporting-tests/src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener
```

</details>

<a id="report-qualified-release-dossier-2026-11-24"></a>
## REPORT-QUALIFIED-RELEASE-DOSSIER-2026-11-24 — dovezi de raportare versionate și navigabile

**Stare: Deschis. Prioritate: 86/100** = impact 35 + lacună 26 + lucrabil 17 + datorie documentară 8. **Owner:** J0 deține contractul generic raport/recepție și calificarea producătorului; J1 deține acceptanța consumerului pentru JAR-urile și scenariile exacte pe care le rulează.

| Limită | Stare curentă și lacună rămasă |
|---|---|
| Modelul de navigare J4 | Index de release → dosare curente/precedente → index de rapoarte → HTML Extent și recepții de execuție. |
| Consumerul J1 | Un dosar restrâns leagă dovezile componentelor selectate de identitățile sursei/bibliotecilor și hash-urile rapoartelor. Calificarea suitelor complete Shop/AutoEx și a agregării Shop rămâne deschisă. |
| Producătorul J0 | Dosarul calificat încă lipsește. Calificarea producătorului cere contractul de recepție Reporting legat de sursă. |

- Definiți și guvernați o excepție restrânsă pentru dovezi persistente înainte de a crea un dosar.
- Păstrați rulările intermediare, eșuate și exploratorii în TMP.
- Promovați numai setul de rapoarte selectat printr-o calificare încheiată într-un catalog de nivel superior `release/` versionat, cu indexuri README concise și linkuri relative stabile.
- Păstrați afirmațiile Android/APK la ownerul J4 și eliminați fișierele separate redundante.

- **Dosar J0:** legați calificarea bibliotecii de rapoarte de commit-ul sursă, coordonatele Maven, identitatea JAR/POM, ID-urile exacte ale suitei/rulării, totalurile reconciliate, limite, linkuri Extent directe și recepții lizibile automat. Păstrați dovada generică Reporting din J0 separată de acceptanța aplicației Shop/AutoEx din J1.
- **Dosar J1:** legați acceptanța consumerilor de commit-ul J1 și artefactele fizice J0 selectate, inclusiv coordonată/versiune Maven, hash-uri JAR/POM, suite/ID-uri de rulare exacte ale consumerilor, totaluri, limite și linkuri Extent/recepții directe. Nu combinați rulări Maven și IntelliJ, commit-uri diferite sau artefacte fără legătură într-un PASS sintetic.
- **Navigare:** un singur `release/README.md` rădăcină indică release-ul curent și predecesorul imediat; fiecare dosar are overview și README de rapoarte; indexurile component/E2E indică HTML-ul Extent exact și recepția. README-ul proiectului primește un singur link concis către dovezile de release; strategia generică de testare rămâne independentă de versiune.
- **Guvernanță:** verificările negative resping linkuri lipsă/defecte, rapoarte ori recepții orfane, nepotriviri sursă/JAR/rulare/hash, totaluri nereconciliate, dovezi duplicate sau înlocuite și pointerul `current` depășit. Documentele `main` în engleză și `main_RO` în română păstrează paritatea structurală și a linkurilor.

Nu promovați rapoartele locale ignorate prin simpla copiere. Calificați mai întâi o rulare nouă și actualizați explicit politica de retenție/documentare, astfel încât dosarul să fie o excepție intenționată de la regula output-ului intermediar exclusiv în TMP.

<a id="report-browser-sdk-handshake"></a>
## REPORT-BROWSER-SDK-HANDSHAKE — calificarea pornirii reci

**Prioritate: 85/100** = impact 34 + lacună 25 + fezabilitate 18 + documentație 8. **Owner:** Reporting Tests; biblioteca Reporting de producție rămâne independentă de SDK-ul browserului.

- Workerul izolat a atins limita existentă de 30 s pentru SETUP în `Playwright.create()` → `Connection.Root.initialize`, înaintea creării Chromium. Pachetul driverului era pregătit; aceeași eroare a rămas fără build-uri Maven concurente.
- Profilele statice sursă/JAR și randarea Chromium independentă califică limite diferite. Ele nu transformă workerul SDK eșuat într-o poartă canonică verde.
- Diagnostichează handshake-ul inițial folosind stack-ul workerului și inventarul proceselor proprii. Păstrează [bugetele fazelor](../../../atf-reporting-tests/src/test/java/atf/reporting/browser/lifecycle/BrowserProbeBudget.java), cauzele originale și cleanup-ul limitat la procesele proprii.
- Închide numai după ce workerii reci pe sursă și JAR fizic inițializează, navighează și expandează aserțiunile auditate în limitele existente de 30/60/5 s, fără retry sau praguri mărite.
