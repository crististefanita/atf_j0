# Teste J0 de rulat

## Pe scurt

Folosește Java 21 și Maven dintr-un [checkout J0 izolat](../ATF_Build_And_Execution_Safety.md). Selecția de browser cere Chromium pentru versiunea Playwright declarată de J0.

| Selecție | Sursă și perimetru |
| --- | --- |
| Unitar | [Suita unitară Reporting](../../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingUnitSuite.java) verifică regulile deterministe ale rapoartelor. |
| Componentă | [Suita de componente Reporting](../../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingComponentSuite.java) verifică randarea și contractele de publicare. |
| E2E în browser | [Testul raportului UI](../../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java) inspectează într-un browser real un raport UI generat. |

## Rulează o selecție

Instalează Chromium și rulează proba de browser din rădăcina checkout-ului izolat.

```powershell
mvn -pl atf-reporting-tests -am "-Dtest=StaticUiExtentReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Pentru unitare sau componente setează `-Dtest` la `AtfReportingUnitSuite` sau `AtfReportingComponentSuite`.

## Citește rezultatul

- Citește în `atf-reporting-tests/target/surefire-reports/` rezultatele JUnit și verdictul selecției.
- Găsești raportul HTML al auditului de browser în `artifacts/reports/ui/e2e/` din checkout-ul izolat. Proba verifică Reporting cu date controlate.
- Pentru profilul complet de release și selecțiile specifice aplicațiilor, consultă [ghidul suitei Reporting](../../../atf-reporting-tests/README.md) și [strategia de testare](../ATF_TestingStrategy.md).
