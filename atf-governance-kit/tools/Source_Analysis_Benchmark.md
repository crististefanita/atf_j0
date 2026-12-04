<a id="comparația-analizei-surselor"></a>
# Source analysis comparison

GOV-006 compares the same admitted file inventory in two fresh JVMs. The per-file mode creates one compiler task per source. The batch mode creates one task for the entire invocation. Both execute the same fact projection and legacy implementation rules.

Both modes use the same neutral ownership profile, without project-specific facade or immutable SDK admissions. Its findings compare mechanism equivalence; each project's native wrappers separately qualify its actual policy and verdict.

| Measure | Acceptance |
| --- | --- |
| Admitted paths and source hashes | Identical before and after both modes |
| Fact and finding digests | Identical in both modes |
| Actual compiler tasks | File count versus exactly one |
| Elapsed time | Observed evidence; no machine-dependent pass threshold |
| Heap pool peak sum | Sum of reported heap-pool peaks; not simultaneous live heap or process RSS |

Use the published Governance Kit and Core JARs on the classpath. Compile this source with Java 21, then run each mode in a separate JVM with the same heap settings. Pass the project root and a nonempty UTF-8 file containing explicit project-relative Java paths, one per line. Keep the inventory, file hashes, runtime identity, commands and raw JSON outputs beside the qualification receipt, outside project source.

```text
SourceAnalysisBenchmark per-file <project> <inventory.txt>
SourceAnalysisBenchmark batch <project> <inventory.txt>
```

This measurement supplements native syntax-error, admission, filename, offset and fresh-invocation controls. It does not replace project acceptance or claim a fixed speedup on other machines.

The [original JSON receipt](evidence/benchmark.json) preserves the measurements, source digests and qualification boundary for the g2 r2 publication.
