# GOV-006 source-analysis evidence

## At a glance

The [complete receipt](benchmark.json) compares per-file and batch analysis on five captured native Java inventories. It records source stability, facts and finding digests, parser tasks, elapsed time and observed heap metrics. Local project acceptance remains separate.

| Record | Scope |
|---|---|
| [benchmark.json](benchmark.json) | Complete measurements on the qualified g2 r2 publication |
| External raw archive | Captured source bytes, input manifests and original process output |

## Interpret the observations

- Every cohort retains its captured source and identical fact/finding digests; parser tasks fall from the file count to one.
- J8 shows no elapsed-time improvement: 6.360 to 6.432 seconds. Other observed gains are not fixed thresholds or promises for another host.
- Larger cohorts use roughly twice the summed heap-pool peaks. The metric `heapPoolPeakSumBytes` is neither RSS nor simultaneously live heap.
- The profile is neutral. Project-specific policies and original native/source-proof protocols retain acceptance authority.

## Retained evidence

Raw inputs and process sidecars remain in the caller-owned external review archive; they are not copied into this repository. Preserve that archive with its source manifest and the receipt identity below. The [library contract](../../../ATF_Governance_Library.md) explains the execution boundary.

<details>
<summary>Identity — receipt and external raw sources</summary>

```text
Receipt SHA-256: 222f20f65a39a2a6b1eeeb98169f18d4599b59e8e1ea8e793dfead764b9c10ca
Raw-source archive manifest SHA-256: ebaedba44872f3ba19f65acc06664f13aa0bfbadf871dfa6d2cd14ff85384905
Raw-source files: 4406
```

The raw-source digest covers a sorted UTF-8 manifest: relative path, NUL, lowercase file SHA-256 and LF for every captured file. It identifies source bytes, not native test execution.

</details>
