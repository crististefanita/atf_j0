<a id="atf-reporting---contracts-responsibilities-and-training-jar"></a>
<a id="atf-reporting--contracte-responsabilități-și-pregătire-jar"></a>
# Feedback Reporting

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
<a id="remaining-criteria-for-consolidation"></a>
<a id="criterii-rămase-pentru-consolidare"></a>
## Pe scurt

Reporting răspunde de modelul raportului, ambele renderere și pachetul bibliotecii. [Reporting Tests](reporting/ATF_Reporting_Tests_Feedback.md) răspunde de probele neutre.

<a id="order-of-preparation"></a>
<a id="ordinea-pregătirii"></a>
## Criterii deschise

| Criteriu | Prioritate | Lacună rămasă |
|---|---:|---|
| [REPORT-SQL-STEPS-116](#report-sql-steps-116--query-uri-și-rezultate-auditabile) | 88/100 | Pas SQL semantic și bugete independente |
| [REPORT-DISTRIBUTION-METADATA-140](#report-distribution-metadata-140--bind-optional-adoption-paths) | P2 | Refuz permanent pentru căi opționale de consum învechite |
| [REPORT-COMPONENT-FRAGMENTS](#report-component-fragments--costul-multor-corpuri-mici) | P2 | Măsurare controlată pentru multe corpuri scurte |
| [REPORT-COHESION-ADMISSION](#report-cohesion-admission--bound-reviewed-package-exceptions) | Fără notă | Inventar exact pentru excepțiile aprobate |

<a id="report-sql-steps-116---querys-and-auditorials"></a>
<a id="report-sql-steps-116--query-uri-și-rezultate-auditabile"></a>
<a id="report-sql-steps-116---queries-and-auditorials"></a>
## REPORT-SQL-STEPS-116 — interogări și rezultate auditabile

**88/100 · Reporting.** Portul fazei publică observații generice. Modelul tipizat pentru query HTTP descrie parametrii URI. O execuție SQL are încă nevoie de propriul pas semantic și de secțiuni extensibile.

- Primește fapte imuabile deja capturate. Leagă faza și identitatea execuției de șablon, parametrii tipizați, schema și rândurile ordonate, durată și cauza originală. Păstrează etichetele duplicate, numerele exacte și diferența dintre NULL, date goale și captură parțială.
- Publică interogarea, parametrii, rezultatele și aserțiunile sub execuția sursă. Ambele renderere trebuie să păstreze verdictul, responsabilul, extinderea cu tastatura și revenirea din Fails la comparația exactă.

<a id="configurable-budgets-for-sql-payload"></a>
<a id="bugete-configurabile-pentru-payload-ul-sql"></a>
### Bugete SQL propuse

| Zonă | Valoare implicită propusă | Unități |
|---|---:|---|
| Interogare | 4.096 | Puncte de cod vizibile per execuție |
| Parametri | 2.048 | Puncte de cod vizibile per execuție |
| Rezultate | 16.384 | Puncte de cod vizibile pentru schemă și rânduri |
| Payload SQL variabil | 1.048.576 | Unități UTF-16 serializate per raport |

- Maschează datele sensibile înainte de măsurare. Include marcajele de omisiune și toate copiile serializate, inclusiv caracterele escapate.
- Respinge setările invalide ori care depășesc intervalul. Rezervă spațiu pentru marcaj valid și un rezumat limitat al omisiunilor când se epuizează bugetul raportului.

<a id="handoff-producer-j2--2026-11-01"></a>
<a id="predare-de-la-producătorul-j2--2026-11-01"></a>
### Responsabilități și închidere SQL

Consumatorul deține captura JDBC și verdictele aplicației. Reporting publică datele primite. Închide cu o capabilitate API declarată, [probe neutre pe sursă și JAR](reporting/ATF_Reporting_Tests_Feedback.md#report-test-sql-steps-116--probe-dedicate-sql) și acceptanță separată în J2.

<a id="report-distribution-metadata-140--bind-optional-adoption-paths"></a>
<a id="report-distribution-metadata-140--leagă-rutele-opționale-de-adopție"></a>
## REPORT-DISTRIBUTION-METADATA-140 — validează căile opționale ale consumatorilor

**P2 · Distribuția Reporting.** Adaugă un caz negativ permanent cu o coordonată, o amprentă și o pereche fizică valide, dar cu `consumerDistribution.jar` sau `consumerDistribution.pom` învechit. Când apar, ambele câmpuri trebuie să indice perechea plată declarată. Califică exemplul reparat și păstrează schema distinctă J4 și înregistrările istorice.

<a id="report-component-fragments---cost-of-many-small-bodies"></a>
<a id="report-component-fragments--costul-multor-corpuri-mici"></a>
## REPORT-COMPONENT-FRAGMENTS — costul multor corpuri scurte

**P2 · Reporting.** O agregare anterioară la consumator a epuizat memoria la randare.

- Publică același text și aceleași comparații cu părți scurte și lungi. Măsoară numărul de corpuri și noduri, memoria, durata și octeții HTML.
- Închide cu un buget măsurat sau un refuz controlat care păstrează comparațiile obligatorii, valorile integrale și verdictul.

<a id="report-cohesion-admission--bound-reviewed-package-exceptions"></a>
## REPORT-COHESION-ADMISSION — limitează excepțiile aprobate pentru pachete

**Fără notă · Guvernanța Reporting.** [Controlul coeziunii](../../atf-tests/src/test/java/atf/api/tests/governance/AtfPackageCohesionGovernanceTest.java) recunoaște excepțiile aprobate după nume. Califică inventare exacte de tipuri care resping adăugirile fără legătură și înlocuirile la același număr de clase, păstrând compatibilitatea pe sursă și binar.

<a id="existing-contracts"></a>
<a id="contracte-existente"></a>
## Responsabilii contractelor

<a id="report-artifact-autonomy-150--calificare-fără-dependențe-externe"></a>
<a id="report-observation-contract---the-domain-of-the-artifact-validator"></a>
<a id="report-observation-contract--domeniul-validatorului-de-artefact"></a>
[Contractul de audit și captură](../reporting/ATF_Inline_Audit_Contract.md#observed-png-ownership) · [Dovezi pentru captura PNG](../../release/reporting-observed-png/README.md)

<a id="report-public-api-43---sustained-area-and-ownership"></a>
<a id="report-public-api-43--suprafață-susținută-și-ownership"></a>
<a id="report-release-contract-45---what-contains-and-what-promises-the-package"></a>
<a id="report-release-contract-45--ce-conține-și-ce-promite-pachetul"></a>
[API susținut](../../atf-reporting/README.md#supported-public-api) · [Catalogul de release Reporting](../../release/reporting/README.md)

<a id="report-flow-projection-36---separate-evidence-plan-for-publication"></a>
<a id="report-flow-projection-36--plan-de-dovezi-separat-de-publicare"></a>
[Contractul fluxului unificat](../../atf-reporting/README.md#unified-flow-projection) · [Verificarea în release](../../release/reporting-flow-projection/README.md)

<a id="report-fallback-result-width-101---geometric-regression-for-badge"></a>
<a id="report-fallback-result-width-101--regresie-geometrică-pentru-badge"></a>
[Contractul indicatorului RESULT](../../atf-reporting/README.md#result-indicator-width) · [Verificarea în release](../../release/reporting-result-badge/README.md)

<a id="report-duration-scenario-wall-141--elapsed-vs-aggregated-step-time"></a>
<a id="report-duration-scenario-wall-141--timp-total-față-de-suma-pașilor"></a>
[Durata scenariului](../reporting/ATF_Large_Report_Navigation.md#scenario-duration) · [Verificarea în release](../../release/reporting-scenario-duration/README.md)

<a id="ui-recovery-audit-01---inspectable-tests-in-extent"></a>
<a id="ui-recovery-audit-01--încercări-inspectabile-în-extent"></a>
<a id="diagnostic-bound-al-assertions---criterion-separate-from-verdict"></a>
<a id="diagnostic-bounded-al-assertions--criteriu-separat-de-verdict"></a>
<a id="report-profile-labels---convention-of-visible-text"></a>
<a id="report-profile-labels--convenția-textului-vizibil"></a>
<a id="report-artifact-profile-62--aplicabilitate-explicită-a-inspectorului"></a>
<a id="report-screenshot-return-137--png-reutilizat-schimbă-ownerul-și-pierde-expandările"></a>
<a id="report-screenshot-viewport-138--imagine-integrală-în-spațiul-disponibil"></a>
[Observații de recuperare](../../atf-reporting/README.md#decizii-be-fără-verdict-de-succes-implicit) · [Valorile aserțiunilor](../reporting/ATF_Reporting_Contract.md#assertion-value-budget) · [Vizualizatorul capturilor](../reporting/ATF_Inline_Audit_Contract.md#full-image-viewer-target)

<details>
<summary><strong>Admiterea probelor de mascare Basic</strong></summary>

```yaml
testChanges:
  - id: REPORT-BASIC-REDACTION-EN
    status: ACTIVE
    base: a7d799d914d5cdcecdad55b741463eb6dbc8964f
    expires: 2027-01-05
    reason: Verifică etichetele Basic și mascarea credențialelor în ambele renderere pe JAR fizic.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=ReportingStandaloneContractTest,AssertionAuditPublicationComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditPublicationComponentTest.java
  - id: REPORT-BASIC-REDACTION-RO
    status: ACTIVE
    base: 5ae0496f1f6e5149a8f280a1dcb1bd513441974d
    expires: 2027-01-05
    reason: Verifică etichetele Basic și mascarea credențialelor în ambele renderere pe JAR fizic.
    proof: 'mvn -B -ntp -pl atf-reporting,atf-reporting-tests,atf-tests -am -Dtest=ReportingStandaloneContractTest,AssertionAuditPublicationComponentTest,DocumentationTargetGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLifecycleGovernanceTest,AtfPackageCohesionGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-reporting/src/test/java/atf/reporting/standalone/ReportingStandaloneContractTest.java
      - atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/assertions/AssertionAuditPublicationComponentTest.java
```

</details>
