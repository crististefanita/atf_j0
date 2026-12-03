# Governance tools

<a id="prezentare"></a>
## Overview

The tools classifier packages reusable Node engines separately from the Java library. A project retains its native tests, thin entry points and explicit policy. No Java installation is required to load the tools ZIP.

## Admission and execution

```mermaid
flowchart LR
    Pin["Pinned descriptor"] -->|verifies| Loader["Standalone loader"]
    Loader -->|admits| Bundle["Complete tools ZIP"]
    Profile["Project policy"] -->|configures| Engine["Shared engine"]
    Bundle -->|provides| Engine
    Engine -->|returns| Finding["Finding and repair hint"]
```

<details>
<summary>Legend — implementation and authority</summary>

- The loader verifies the archive, complete manifest and extracted bytes before importing executable code.
- Local profiles select subjects, source owners and rendering inventories; shared engines own their algorithms.
- Structural and evidence checks do not certify business understanding, browser execution or semantic completeness.

</details>

<details>
<summary>References — source and native controls</summary>

[Loader](tools-loader.mjs), [packer](pack-toolkit.mjs), [component controls](toolkit.test.mjs) and [policy context](bundle/runtime/context.mjs).

</details>

## Distribution contract

| Artifact | Responsibility | Boundary |
|---|---|---|
| tools ZIP | ESM engines, stylesheet and knowledge assets | Explicit immutable tools revision and source seal |
| tools-loader.mjs | ZIP admission and safe extraction | Consumer verifies its pinned SHA-256 before import |
| manifest.json | Sorted file hashes, entry points and assets | No extra files, links or escaping paths |
| Local wrapper | Project routes, profiles and native discovery | No copied engine or fallback to producer source |

- **Runtime.** The manifest records the supported Node range and the qualified runtime, 24.22.3.
- **Cache.** The loader extracts into `target/govtools` by version and archive digest. It rejects altered files and directories outside its ownership.
- **Provenance.** Revision `1.0.0-g2-t4` has its own source inventory and native Node tests. The Java release has a separate binary and provenance record.

<a id="profiluri-și-verificări-native"></a>
## Profiles and native checks

| Engine surface | Reusable mechanism | Project policy |
|---|---|---|
| Documentation rendering | Source, asset and measured-view consistency | Modules, languages, desktop widths and owner links |
| Native report audit | XML/HTML parsing, source identity and method ownership | Existing subjects, validation owners and setup phases |
| Native test results | Parse TAP and Surefire, then reconcile the reports with their observed outcomes | Selected runners, report locations and proof verdicts |
| Project understanding | Source/evidence binding, retrieval, diagrams and reader rendering | Reviewed project facts, case inventories and explicit unknowns |
| Artifact collection | Canonical paths and publication structure | Selected output roots and retained application evidence |

The [native test readers](bundle/tools/evidence/native-test-reports.mjs) export `readNodeTap` and `readSurefireXml`. They reject contradictory plans or counters and retain each Surefire invocation, including repeated TestNG method names. Consumers bind the parsed facts to their own test selection and evidence policy.

The context preserves synchronous APIs and isolates concurrent project profiles. Browser probe exports retain their self-contained source so native inspection can serialize the original function. A passing component fixture is not a browser run.

- Publication profiles may admit separately owned evidence directories; readers must remain independent of those files. The default retains the strict report-only layout.
- `verifyFacade` compares actual exported bindings with the admitted shared module. A copied function is refused even when it returns the same fixture value; repair restores the real shared export.
- This check covers declared executable exports. It does not compare arbitrary JavaScript syntax or certify unrelated CLI side effects; projects retain native behavior and entry-point fixtures.

<details>
<summary>Commands — component qualification and packaging</summary>

```powershell
node --test toolkit/toolkit.test.mjs toolkit/native-test-reports.test.mjs toolkit/quality-profile.test.mjs
node toolkit/pack-toolkit.mjs --out ../target/governance/tools-candidate --version 1.0.0-g2-t4
```

Run these commands from the producer module. The output directory must be new. Publication separately seals the canonical toolkit sources and native evidence before distributing the ZIP, loader and descriptor.

</details>

## Shared configuration for Java analysis

The [quality profile](bundle/tools/quality/rulesets.mjs) reproduces the eight Checkstyle checks and five PMD categories used by ATF_AI and Whist. Each project selects the Java package for `LoosePackageCoupling`. The `check` command identifies the first differing line in each file. Use `emit` to generate both files in a new directory for comparison.

<details>
<summary>Commands for verification and generation</summary>

```powershell
node toolkit/bundle/tools/quality/rulesets.mjs check $configDirectory $couplingPackage
node toolkit/bundle/tools/quality/rulesets.mjs emit $newDirectory $couplingPackage
```

</details>
