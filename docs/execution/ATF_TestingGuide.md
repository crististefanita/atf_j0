# ATF testing guide

## At a glance

Use this guide to select a runnable check for a change in J0. The [testing strategy](ATF_TestingStrategy.md) defines which evidence can support acceptance.

Use JDK 21 and Maven from the root of an [isolated checkout](ATF_Build_And_Execution_Safety.md). The browser fixture also needs the Chromium runtime for J0's declared Playwright version.

<a id="test-matrix"></a>
## Test matrix

| Level | Owner | Representative selection | What it proves |
| --- | --- | --- | --- |
| Unit | [Reporting unit suite](../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingUnitSuite.java) | `AtfReportingUnitSuite` | Deterministic reporting rules. |
| Component | [Practice Shop](../../atf-test-practice-shop/README.md) and [AutoEx](../../atf-test-auto-ex/README.md) | `ShopComponentSuite`, `AutoExComponentSuite` | Business contracts with controlled dependencies. |
| Reporting component | [Reporting component suite](../../atf-reporting-tests/src/test/java/atf/reporting/governance/AtfReportingComponentSuite.java) | `AtfReportingComponentSuite` | Rendering and publication contracts. |
| Integration | [Reporting harness](../../atf-reporting-tests/README.md) | `AtfReportingIntegrationSuite` | Composition of reporting, lifecycle and evidence policy. |
| Browser E2E | [Reporting browser fixture](../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/e2e/uireport/StaticUiExtentReportContractTest.java) | `StaticUiExtentReportContractTest` | A real browser can inspect a generated report from a controlled fixture. |
| Governance | [Reactor governance](../../atf-tests/README.md) | `WholeAtfGovernanceSuiteTest` | Repository architecture, documentation and test-change contracts. |

The [detailed module matrix](ATF_Testing_Guide.md#matricea-detaliată-module--nivel-de-testare) shows declared levels across J0. The selections here provide a starting point for the changed boundary.

<a id="run-a-selection"></a>
## Run a selection

Run the offline component or integration selection that covers the change.

```powershell
mvn -pl atf-test-practice-shop,atf-test-auto-ex -am "-Dtest=ShopComponentSuite,AutoExComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingIntegrationSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
mvn -pl atf-reporting-tests -am "-Dtest=AtfReportingUnitSuite,AtfReportingComponentSuite" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

With Chromium installed, run the Reporting browser fixture when the change affects rendered output.

```powershell
mvn -pl atf-reporting-tests -am "-Dtest=StaticUiExtentReportContractTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

Use the [reactor safety recipe](ATF_Build_And_Execution_Safety.md#staging-for-test-change-governance) for the full governance selection and the review base.

## Read the evidence

- Read the JUnit results in each selected module’s `target/surefire-reports/` for the executed tests and verdicts.
- Find the HTML from the Reporting browser fixture in `artifacts/reports/ui/e2e/` inside staging.
- Use the [Shop](../../atf-test-practice-shop/README.md) and [AutoEx](../../atf-test-auto-ex/README.md) owner guides for live opt-ins and report destinations.
