# Governance library — distribution and acceptance

## At a glance

The shared library separates mechanism from policy: maintain an algorithm fix once while each project verifies its own requirements. The [binary guide](../../lib/README.Governance.md) describes the coordinate and integration.

- The producer qualifies the selected Maven pair. Each consumer verifies the loaded JAR and runs its native checks.
- Compact table checks report `DOC-TABLE-FIT` when a run of visible text exceeds the column budget. [Compact-table contract](../../atf-governance-kit/README.md#mechanisms-and-local-policy)
- The project chooses the command, deadline and capture for pre-build admission and owned-process cleanup.

| Layer | Shared | Local |
|---|---|---|
| Documentation | Structure, style, prose, diagrams and links | Language, inventory and approved exceptions |
| Evidence tables | Visible data rows, unique key coverage and column-specific source admission | Accepted headers, expected keys and source owners |
| Sources | Literal roots, lexical views and batch structural facts | Module graph, exclusions and application rules |
| Strict Maven ownership | Ordered module admission, required Java roots and files outside the declared owners | Module list and excluded directory names |
| Test changes | [Git admission and native receipts](../../atf-governance-kit/README.md#test-change-controls) for Surefire, TRX, Node.js and pytest | Protected roots, owner controls and native selectors |
| Acceptance | Required inputs and actionable diagnostics | JUnit wrappers and suite selection |
| Distribution | Identified JAR/POM and versioned guide | Integration and loaded-binary verification |

## Verification flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Policy["Local profile"] -->|configures| Scan["Governance Kit<br/>shared rules"]
    Input["Explicit inventory"] -->|supplies| Scan
    Scan -->|explains| Finding["Findings + hints"]
    Finding -->|informs| Wrapper["Local JUnit wrapper"]
    Wrapper -->|verifies| Verdict["Verdict + evidence"]
```

<details>
<summary><strong>Legend — responsibilities and result</strong></summary>

- Arrows follow data: inventory and profile enter the algorithm; findings reach the local test.
- The library describes the violation and repair; the wrapper decides the verdict with local requirements.
- The diagram describes governance, rather than application scenario execution.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

- The [project POM](../../pom.xml) declares bootstrap and delivered versions.
- The [integration guide](../../lib/README.Governance.md) separates shared mechanisms from local ownership.

</details>

<a id="essential-rule-proofs"></a>
## What essential tests prove

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Valid["Valid fixture"] -->|passes| Rule["Shared rule"]
    Change["Controlled edit"] -->|exercises| Rule
    Rule -->|reports| Refusal["Expected diagnostic"]
    Profile["Local profile"] -->|selects| Wrapper["Native test"]
    Rule -->|runs in| Wrapper
    Wrapper -->|records| Report["Original result"]
```

<details>
<summary><strong>Legend — rule proof and local acceptance</strong></summary>

- The producer starts from a valid fixture, introduces one violation, checks its diagnostic and restores acceptance.
- The consumer selects the applicable rules and verifies the native report against its own profile.
- The [review lifecycle](ATF_Test_Changes_Baseline.md#lifecycle) assigns `ACTIVE` to an exact proposed change and `VERIFIED` to its admitted native receipt. CI declares its own test selection.

</details>

| Rule | Controlled change | Expected proof |
|---|---|---|
| Documentation editions | Change a shared source file in one edition | [The publishing command](../../atf-tests/tools/documentation-editions.test.mjs) exits with a refusal and names the path. |
| Architecture selection | Omit a required wrapper from the full suite | [The selection check](../../atf-tests/src/test/java/atf/api/tests/governance/library/GovernanceLibraryAdoptionTest.java) reports its exact class. |
| Review evidence | Reuse a receipt for the same tree on another history or repository | [The Git gate](../../atf-governance-kit/src/test/java/atf/governance/changes/TestChangeGateTest.java) reports a source mismatch. |

<a id="git-review-in-ci"></a>
### Git review in CI

The [J0 review workflow](../../.github/workflows/test-change-review.yml) runs the native test-change gate for the selected revision. Provide the full SHA of a distinct, reviewed ancestor in `review_base`.

| Input or result | What to use |
|---|---|
| Receipt source | `receipt_run_id` identifies the earlier producer run in the same repository. |
| Producer archive | `test-change-receipts` holds each receipt in its own SHA-256 directory. |
| Review evidence | The scope, exit codes, diagnostics and original Surefire report retained by the run. |

Keep `receipt.properties`, `scope.properties` and the numbered passing and rejected XML files in each receipt directory. For a `VERIFIED` control, the review run downloads the producer artifact and validates the receipt digest, repository, reviewed changes and candidate history.

Consumer profiles select their own protected paths, runner and evidence store. [Receipt lifecycle](ATF_Test_Changes_Baseline.md#lifecycle) · [Qualification runs](../../release/source-admission/README.md#cross-run-receipt-admission)

<a id="historical-baseline-replay"></a>
### Historical baseline replay

| Finding | Review action |
|---|---|
| A review selects a historical base | Find the unique unexpired control for the protected change at that exact base. |
| The selected control has its original receipt | Restore the archive by digest and validate it against the reviewed source. |
| The selected control lacks its original receipt | Requalify the requested scope under an `ACTIVE` owner and preserve the original native acceptance and refusal. |

A changed source projection starts a separate review. [Replay audit record](../../release/source-admission/README.md#historical-baseline-replay)

## Boundaries and customization

The `atf-governance-kit` module is the producer: shared code in `src/main`, native tests and negative fixtures in `src/test`. Its POM does not inherit the reactor; the Core c6 dependency pins the delivered lexical engine separately from reactor Core sources.

- The profile explicitly declares language and orientation requirements; an absent root must not select a smaller rule set.
- Modules, releases, thresholds and approved exceptions belong to the project. Application rules and evidence authority remain with the consumer.
- A wrapper may add documented checks. It must not drop required rules, hide violations or treat an empty inventory as success.

## Method projections and source evidence

| Admitted input | Shared API | Consumer decision |
|---|---|---|
| Java syntax snapshot | [ReviewedTestMethods.project](../../atf-governance-kit/src/main/java/atf/governance/jvm/tests/ReviewedTestMethods.java) supplies owners, signatures, annotation spellings and identities, and source lines | Annotation vocabulary and required scenario identities |
| Original Surefire XML | [NativeTestReports.selected](../../atf-governance-kit/src/main/java/atf/governance/reports/NativeTestReports.java) reads the suite once and retains raw counters, property scope and case outcomes | Expected native identities, engine evidence and accepted outcomes |
| Source citation | [SourceCitations](../../atf-governance-kit/src/main/java/atf/governance/evidence/SourceCitations.java) checks canonical paths, exact SHA-256 and line bounds | Citation vocabulary and source requirements |
| Case and invocation ledgers | [OrderedExecutionEvidence](../../atf-governance-kit/src/main/java/atf/governance/evidence/OrderedExecutionEvidence.java) matches the selected identities and the recorded order | Identity projection, required selection and timing policy |

The producer qualifies reusable rules with native fixtures. The publication receipt records case identities from the original reports. Consumer tests verify the loaded binary and apply those facts to project requirements.

## Distribution and portability

The [seven-project reuse map](Shared_Governance_Reuse_Map.md) identifies the shared APIs, policy owners and mechanisms still maintained locally.

- Distribute the JAR/POM pair from `lib/` to retain transitive dependencies.
- Bootstrap from the project root with relative paths.
- For parallel runs, select separate Maven caches with `-Dmaven.repo.local`. When sharing a cache, finish installation before starting test JVMs.

| Control | Required evidence | Failure to detect |
|---|---|---|
| Identity | Coordinate and SHA-256 for JAR/POM | Altered pair or wrong version |
| Loading | Class origin and loaded-binary hash | Source class or another cached binary |
| Inputs | Explicit, real, nonempty inventory | Wrong root, missing file, duplicate or escape |
| Coverage | Required IDs and discovered JUnit tests | Omitted rule or empty test selection |
| Compatibility | Bad and repaired fixtures in native wrappers | Changed verdict or lost diagnostic |

## Runtime inputs and translated guides

The optional toolkit has a pinned ZIP, matching loader and hashed entry inventory. Project subjects, historical namespace mappings, rendering widths and evidence-owner routes are supplied by the local profile.

| Content | Governance | Edition rule |
|---|---|---|
| Human README and integration guide | Navigable structure, concise explanations and original claims | Corresponding EN/RO paths and translated text |
| Runtime contract Markdown and JSON | Selected version, exact path and SHA-256 | Identical canonical bytes in both editions |
| Runtime CSS | Selected version and rendering/calibration fixtures | Identical canonical bytes in both editions |
| Local profile | Required subjects, native identities and policy limits | Code remains English; user-facing guides are translated |

Asset classification is an exact versioned inventory. It must not exempt all Markdown or a whole tools directory from documentation governance. Packaging or parser tests alone do not attest a newly generated Atlas or application E2E run.

## Verification and limits

- The `JavaSourceFacts.references` projection contains identifiers and member selections; method-reference names require the exposed AST or `codeOnly`.
- Review unresolved annotation identities against the declared vocabulary. A projection uses syntax facts from the admitted snapshot.

Native tests qualify the algorithms; a separate run consumes the JAR without producer sources. Consumers must then run their wrappers; producer tests do not attest their integration.

Historical evidence retains its original inputs and limits. A POM or documentation change requires fresh verification of that scope; recalculating hashes is not reexecution.

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>

## Independent projects and library references

Each project documents its own setup, tests and acceptance. A producer reference concerns a selected library verified against the local provenance and on-disk binaries.

- Start with the [local library catalog](../../lib/README.md). Follow the producer route for the verified library, its qualification or its feedback.
- A non-platform producer requires a selected package and an immutable qualification route. A donor and archived provenance grant no current reference.
- Publish portable links. Commands, expected results and acceptance evidence belong to the project that runs them.

- The native suite verifies active guides against indexed publication provenance. Its link policy excludes archived evidence.
- Incomplete provenance blocks foreign references, including untracked files and mismatched hashes.
- The project profile names the JUnit or TestNG witnesses. The JDK verifies their executable declarations and shared roots before the renderer uses the same inventory.

[Toolkit documentation](../../atf-governance-kit/toolkit/README.md#local-project-references-and-testing-matrices) describes the local profile and launcher.
