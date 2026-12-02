# Governance Kit — active feedback

## At a glance

Portable algorithms and their distribution are maintained by the producer. The [library contract](../ATF_Governance_Library.md) retains delivered rules; the [verified baseline](../ATF_Test_Changes_Baseline.md) closes adoption control without duplicating resolved criteria.

## GOV-006 — batch source analysis

The parallel-source guard creates one javac context per file. Full runs measured 55–96 seconds for this check under concurrent host load.

| Priority / 100 | Maturity / 100 | Closure criterion |
|---:|---:|---|
| 74 | 84 | Reuse the shared batch parser with the same admitted files, source positions and verdicts |

- Compare elapsed time and memory separately on the same inventory and native selection.
- Preserve empty-inventory refusal, invalid-file diagnostics and negative/repaired fixtures.
- Do not reduce required coverage to improve timing; no application scenario expansion is needed.
