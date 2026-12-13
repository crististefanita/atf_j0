# Ownership of observed PNG captures

## At a glance

The fixture gives equal-titled checkpoints distinct action ordinals and two valid PNGs. The inspector compares the declared owner, observed action, caption and original bytes in Extent and fallback.

| Evidence | What it verifies |
|---|---|
| [Qualification receipt](verification.json) | Source revision and archive, candidate JAR/POM, native results and replay against the catalog API |
| [Extent and fallback reports](samples.zip) | Original synthetic reports emitted by the physical JAR |
| [Permanent component probe](../../atf-reporting-tests/src/test/java/atf/ui/tests/extent/component/inspection/profile/ObservedScreenshotProfileComponentTest.java) | Missing capture, foreign caption or owner, invalid or substituted bytes, swapped PNGs, wrong or ambiguous action and a wrong canonical reference |

[Observed PNG contract](../../docs/reporting/ATF_Inline_Audit_Contract.md#observed-png-ownership)
