# Governance Kit — active feedback

## At a glance

The producer owns the shared algorithms and their distribution. Record each failure, the smallest repair and the native test that will close it.

The [library contract](../governance/ATF_Governance_Library.md) documents delivered rules. The [verified baseline](../governance/ATF_Test_Changes_Baseline.md) records qualification.

- **GOV-008 · Chess legends.** J0's [strict g6 profile](../../atf-governance-kit/src/main/java/atf/governance/documentation/diagram/LegendBodyRules.java) rejects a wrapped bullet that starts its next line with `View` in the Chess web guide.
  - **Acceptance.** Accept the inline code span and its following link. Reject detached text after a blank line and report a real block fence at its original line.

- **GOV-009 · Evidence tables in Markdown.** J8 still checks row identity, coverage and source ownership inside its testing guide rules.
  - **Acceptance.** J0 reports the source line for duplicate rows, missing keys and links outside the declared owners. J8 supplies its operation names, table columns and allowed source roots.
