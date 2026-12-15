# Ghid de testare ATF

## Pe scurt

Folosește ghidul ca să alegi o verificare executabilă pentru o schimbare în J0. [Strategia de testare](ATF_TestingStrategy.md) stabilește ce dovezi pot susține acceptarea.

Folosește JDK 21 și Maven din rădăcina unui [checkout izolat](ATF_Build_And_Execution_Safety.md). Testul în browser cere și Chromium pentru versiunea Playwright declarată în J0.

<a id="test-matrix"></a>
## Matricea testelor

| Nivel | Responsabil | Selecție reprezentativă | Ce dovedește |
| --- | --- | --- | --- |
| Unitar | [Suita unitară Reporting](../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingUnitSuite.java) | `AtfReportingUnitSuite` | Regulile deterministe de raportare. |
| Componente | [Practice Shop](../../atf-test-practice-shop/README.md) și [AutoEx](../../atf-test-auto-ex/README.md) | `ShopComponentSuite`, `AutoExComponentSuite` | Contractele de business cu dependențe controlate. |
| Componentă Reporting | [Suita de componentă Reporting](../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingComponentSuite.java) | `AtfReportingComponentSuite` | Contractele de randare și publicare. |
| Integrare | [Harness-ul Reporting](../../atf-reporting-tests/README.md) | `AtfReportingIntegrationSuite` | Compoziția dintre raportare, ciclul de viață și politica dovezilor. |
| E2E în browser | [Testul Reporting în browser](../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java) | `StaticUiExtentReportContractTest` | Un browser real poate inspecta un raport generat din date de test controlate. |
| Guvernanță | [Guvernanța reactorului](../../atf-tests/README.md) | `WholeAtfGovernanceSuiteTest` | Contractele de arhitectură, documentație și schimbare a testelor. |

[Matricea detaliată pe module](ATF_Testing_Guide.md#matricea-detaliată-module--nivel-de-testare) arată nivelurile declarate în J0. Selecțiile de aici oferă un punct de pornire pentru zona schimbată.

<a id="run-a-selection"></a>
## Rulează o selecție

Rulează selecția offline de componente sau de integrare care acoperă schimbarea.

```powershell
mvn -pl atf-test-practice-shop,atf-test-auto-ex -am "-Dtest=ShopComponentSuite,AutoExComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingIntegrationSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingUnitSuite,AtfReportingComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Cu Chromium instalat, rulează testul Reporting în browser când schimbarea afectează randarea.

```powershell
mvn -pl atf-reporting-tests -am "-Dtest=StaticUiExtentReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Pentru selecția completă de guvernanță și baza de revizie, urmează [procedura reactorului](ATF_Build_And_Execution_Safety.md#staging-for-test-change-governance).

## Citește dovezile

- Consultă rezultatele JUnit din `target/surefire-reports/` pentru fiecare modul selectat ca să vezi testele executate și verdictul.
- Găsești raportul HTML al testului Reporting în `artifacts/reports/ui/e2e/` din checkout-ul izolat.
- Consultă ghidurile [Shop](../../atf-test-practice-shop/README.md) și [AutoEx](../../atf-test-auto-ex/README.md) pentru activarea verificărilor live și locația rapoartelor.
