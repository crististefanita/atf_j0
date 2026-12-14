# Reporting asset regression contracts

## At a glance

The asset inventory ran against the qualified j33 and j34 archives and the current reactor classes. The j34 archive and the reactor produced the same measurements.

Each cell shows native / publication bytes. The table-layout resource accounts for the j33 to j34 increase in the total inventory.

| Budget | j33 | j34 | Ceilings |
|---|---:|---:|---:|
| JavaScript | 142,256 / 118,603 | 142,625 / 118,866 | 144,000 / 120,000 |
| CSS | 138,332 / 117,083 | 138,332 / 117,083 | 140,000 / 120,000 |
| Total | 280,588 / 235,686 | 280,957 / 235,949 | 282,000 / 237,000 |
| `extent-evidence-table-layout` | 12,872 / 10,814 | 13,241 / 11,077 | 13,241 / 11,077 |
| `duration-aggregation` | 5,689 / 4,935 | 5,689 / 4,935 | 5,689 / 4,935 |
| `duration-projection-views` | 6,318 / 5,204 | 6,318 / 5,204 | 6,318 / 5,204 |
| `fallback-navigation` | 3,715 / 3,353 | 3,715 / 3,353 | — / 3,353 |

Limits retain a small format and total allowance. The affected owners use their measured j34 bounds. The fallback and evidence-table mutations add one published byte each and require exactly the corresponding owner violation.

- [Native results and package identity](verification.json)
- [Budget and interaction contract](../../atf-reporting-tests/README.md#budget-of-published-assets)
