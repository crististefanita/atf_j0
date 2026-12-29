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

- **Runtime.** The manifest records the supported Node range and the runtime used to qualify the archive.
- **Cache.** The loader extracts into `target/govtools` by version and archive digest. It rejects altered files and directories outside its ownership.
- **Provenance.** Rebuild from the sealed source on the qualified runtime and match the ZIP, loader, manifest and entrypoints to the producer evidence. Changes to package identity require a fresh tools revision. [Producer archive qualification](../../release/library-distribution/README.md#tools-identity)

<a id="profiluri-și-verificări-native"></a>
## Profiles and native checks

| Engine surface | Reusable mechanism | Project policy |
|---|---|---|
| Documentation rendering | Source, asset and measured-view consistency | Modules, languages, desktop widths and owner links |
| Native report audit | XML/HTML parsing, source identity and method ownership | Existing subjects, validation owners and setup phases |
| Native test results | Parse TAP and Surefire, then reconcile the reports with their observed outcomes | Selected runners, report locations and proof verdicts |
| [Project understanding and diagram calibration](bundle/atf-atlas/Report_Contract.md#artifact-audit-and-calibration) | Source/evidence binding, retrieval, diagrams and reader rendering | Reviewed project facts, case inventories and explicit unknowns |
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

Run these commands from the producer module. Choose an unused tools revision and a new output directory. Set `--install-directory lib/atf-governance-kit` for the J0 layout or `--install-directory config/atf-governance-tools` for a configured toolkit. The default `lib` serves flat consumers. Publication separately seals the canonical toolkit sources and native evidence before distributing the ZIP, loader and descriptor.

</details>

<a id="test-report-storage"></a>

## Test report storage

Keep the report catalog at [`artifacts/README.md`](../../artifacts/README.md). Each project points to its actual runner settings and selects native report directories in `config/atf-report-artifacts.json`.

- **Check.** The shared control fails when a configured report directory escapes `artifacts`, points through a link or would add generated output to Git.
- **Retain.** The collector copies originals from the declared native report directories into a fresh `artifacts/runs/<run-id>` and writes a manifest. The native runner supplies the verdict.

```powershell
node atf-governance-kit/toolkit/bundle/tools/governance/report-artifacts.mjs check .
node atf-governance-kit/toolkit/bundle/tools/governance/report-artifacts.mjs retain . <run-id> [native-run-root]
```

[Positive and negative controls](report-artifacts.test.mjs) · [Shared GitHub action](../../.github/actions/report-artifacts/action.yml)

## Evidence file inventory

Load [the evidence inventory](bundle/tools/evidence/evidence-inventory.mjs) through a pinned toolkit revision that provides it. Call `inventoryEvidence(directory, {excludeFiles})` on a frozen evidence directory outside the source checkout.

| Layer | Responsibility |
|---|---|
| Consumer | Chooses the evidence root and names any receipt files to exclude. |
| Toolkit | Streams ordinary files and returns sorted relative paths, byte counts and SHA-256 values. |
| Consumer | Binds those values to its selection and decides whether the original evidence meets its contract. |

- Name individual files to exclude. Linked entries, directories and files modified during a read are rejected.
- Empty directories contribute no rows. The caller freezes, retains and verifies the complete receipt.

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

| Check | Consumer input | Output |
|---|---|---|
| `project-documents` | Local checkout, repository and GitHub account | Verified routes and dependency provenance |
| [Test-level matrix](bundle/tools/governance/test-level-matrix.mjs) | Guide and native inventory | Validated table and accessible HTML |

- Use `config/atf-documentation-tools.json` and its declared Node version in an isolated checkout. The loader extracts the archive into `target/govtools`.
- A source archive can qualify an older route. Its manifest records the compared commit. Gradle metadata binds the indexed source and binary by SHA-256.
- Put the guide, language, Maven modules and one native witness per active level in `config/atf-native-test-matrix.json`.
- Use a qualified Java type, an optional `#method`, and `@suite.xml` for TestNG. Use `@explicit` for an existing Maven TestNG selection. The `test-matrix` command verifies the reactor and JDK declarations before checking the guide.

Run the [positive and negative controls](project-documentation.test.mjs) in isolated staging.
