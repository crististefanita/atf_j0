# Runnable J0 tests

## At a glance

Use Java 21 and Maven from an [isolated J0 checkout](../ATF_Build_And_Execution_Safety.md). The browser selection needs the Playwright Chromium runtime for the version declared by J0.

| Selection | Source and scope |
| --- | --- |
| Unit | [Reporting unit suite](../../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingUnitSuite.java) checks deterministic report rules. |
| Component | [Reporting component suite](../../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingComponentSuite.java) checks rendering and publication contracts. |
| Browser E2E | [Static UI report test](../../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java) inspects a generated UI report in a real browser. |

## Run a selection

With Chromium installed, run the browser fixture from the isolated checkout root.

```powershell
mvn -pl atf-reporting-tests -am "-Dtest=StaticUiExtentReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

For unit or component checks, set `-Dtest` to `AtfReportingUnitSuite` or `AtfReportingComponentSuite`.

## Read the result

- Read the JUnit results under `atf-reporting-tests/target/surefire-reports/` for the selected test counts and verdicts.
- Find the browser audit HTML under `artifacts/reports/ui/e2e/` in the isolated checkout. The fixture verifies Reporting behavior and uses controlled test data.
- For the complete release profile and application-specific selections, use the [Reporting harness](../../../atf-reporting-tests/README.md) and [testing strategy](../ATF_TestingStrategy.md).
