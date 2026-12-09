# ATF testing strategy

## At a glance

ATF J0 qualifies reusable test libraries. Each consumer verifies its own application contracts and records its acceptance separately.

This document owns J0’s test selection and evidence policy. Start with the [runnable tests](runnable-tests/README.md) or consult the [testing guide](ATF_TestingGuide.md) for the full selection.

## Select by the contract at risk

| Level | Use it to verify |
| --- | --- |
| Unit | A deterministic rule, model or transformation with an independent expectation. |
| Component | A renderer, adapter, loader or auditor with controlled inputs and observable results. |
| Integration | Real collaboration, such as a consumer loading the qualified library and reconciling its output. |
| E2E | A complete observable flow, such as reading a published report in the browser or a selected application journey. |

Select the smallest check that can distinguish the failure. Add a negative control for the affected contract and add real transport or platform checks where the claim depends on them.

## Retain evidence by scope

- Keep the native verdict with the scenario identity and source revision. Extent presents the original observations when the suite emits a report.
- Record the package identity and consumer configuration when verifying a published library. Attribute the result to the consumer and scope that ran.
- State the boundary of each verification. A fixture result covers its controlled inputs. A native journey covers the configured platform it exercised.

[Test annotations](../practices/ATF_Test_Infrastructure_Annotations.md) · [Evidence capture](../reporting/ATF_Evidence_Capture_Contract.md) · [Isolation and staging](ATF_Build_And_Execution_Safety.md)
