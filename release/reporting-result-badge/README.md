# WARNING indicator geometry

## At a glance

The synthetic comparison table publishes PASS, WARNING and FAIL in Extent and fallback. Chromium measures the result at desktop and narrow widths, then constricts only the result column and checks that every verdict is preserved.

| Evidence | What it verifies |
|---|---|
| [Qualification receipt](verification.json) | Git source, physical JAR/POM, native results and measured geometry before and after the repair |
| [Extent and fallback reports](samples.zip) | Original HTML rendered by the physical candidate |
| [Panel readability probes](../../atf-reporting-tests/README.md#probe-de-lizibilitate-a-panoului) | Result geometry, the assertion preview, wrapping and access to the final row |

[Result sizing contract](../../atf-reporting/README.md#result-indicator-width)
