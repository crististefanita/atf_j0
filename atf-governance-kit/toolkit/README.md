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
<summary><strong>Legend — implementation and authority</strong></summary>

- The loader verifies the archive, complete manifest and extracted bytes before importing executable code.
- Local profiles select subjects, source owners and rendering inventories; shared engines own their algorithms.
- Structural and evidence checks do not certify business understanding, browser execution or semantic completeness.

</details>

<details>
<summary><strong>References — source and native controls</strong></summary>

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
- **Provenance.** Each tools revision has its own source inventory and native Node tests. The Java release has a separate binary and provenance record.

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
<summary><strong>Commands — component qualification and packaging</strong></summary>

```powershell
node --test toolkit/toolkit.test.mjs toolkit/native-test-reports.test.mjs toolkit/quality-profile.test.mjs
node toolkit/pack-toolkit.mjs --out ../target/governance/tools-candidate --version $toolsRevision
```

Run these commands from the producer module. Choose an unused tools revision and a new output directory. Publication separately seals the canonical toolkit sources and native evidence before distributing the ZIP, loader and descriptor.

</details>

## Evidence file inventory

Load [the evidence inventory](bundle/tools/evidence/evidence-inventory.mjs) through a pinned toolkit revision that provides it. Call `inventoryEvidence(directory, {excludeFiles})` on a frozen evidence directory outside the source checkout.

| Layer | Responsibility |
|---|---|
| Consumer | Chooses the evidence root and names any receipt files to exclude. |
| Toolkit | Streams ordinary files and returns sorted relative paths, byte counts and SHA-256 values. |
| Consumer | Binds those values to its selection and decides whether the original evidence meets its contract. |

Exclusions name individual files. Linked entries, directory exclusions and changes during a file read are refused. Empty directories contribute no rows. The caller owns freezing, retaining and verifying the complete receipt.

## Shared configuration for Java analysis

The [quality profile](bundle/tools/quality/rulesets.mjs) reproduces the eight Checkstyle checks and five PMD categories used by ATF_AI and Whist. Each project selects the Java package for `LoosePackageCoupling`.

- `check` identifies the first differing line in each file.
- `emit` generates both files in a new directory for comparison.

<details>
<summary><strong>Commands for verification and generation</strong></summary>

```powershell
node toolkit/bundle/tools/quality/rulesets.mjs check $configDirectory $couplingPackage
node toolkit/bundle/tools/quality/rulesets.mjs emit $newDirectory $couplingPackage
```

</details>

<a id="local-project-references-and-testing-matrices"></a>
## Local project references and testing matrices

The checker reads selected local provenance, rehashes the installed artifact and POM, and decides which producer routes have evidence. It can list the available owners on demand.

~~~powershell
node toolkit/bundle/tools/governance/project-references.mjs <project-root> <repository> <github-owner> [documents...]
~~~

Pass specific documents to check those files. With no documents, the command scans active guides and reports blocked routes, verified dependencies and installed pairs with incomplete provenance.

The source checkout provides these checks for candidate qualification. Published consumers use a revision whose manifest lists the entry points.

Consumer suites call the pinned loader with `project-documents`, the local checkout, repository and GitHub account.
The descriptor lives in `config/atf-documentation-tools.json`. Run the check in an isolated checkout with the Node version declared in the descriptor.
The archive is extracted under that checkout's `target/govtools`.

A published source archive can qualify the exact route of an older dependency.
Its manifest records the compared commit. The installed Gradle metadata must bind the indexed sources and binary by SHA-256.

The [matrix contract](bundle/tools/governance/test-level-matrix.mjs) compares the visible four-level table with the native inventory supplied by its local runner.
Its HTML projection provides a caption, row and column headers and readable state labels.

For native qualification, declare `config/atf-native-test-matrix.json` with the guide, language and Maven modules. Give each active level one test witness from its own module.
Use a qualified Java type, an optional `#method`, and `@suite.xml` for TestNG. The selector `@explicit` identifies an existing Maven TestNG selection by test name.
The `test-matrix` command checks this profile against the Maven reactor and JDK test declarations before comparing the guide.

Run the [positive and negative controls](project-documentation.test.mjs) in isolated staging.
