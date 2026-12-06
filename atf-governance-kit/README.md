# ATF Governance Kit

<a id="prezentare"></a>
## Overview

One producer owns portable governance mechanisms. Each project declares its required population, policy and native entry points. A wrapper adapts the result; it does not recreate a parser or dilute the original acceptance authority.

The coordinate is `atf.api:atf-governance-kit:1.0.0-g17`, with the pinned `atf.api:atf-core:1.0.0-c6` dependency. Publication and consumer receipts qualify their exact source and binary inputs separately.

## Ownership and execution

```mermaid
flowchart LR
    Policy["Local profile"] -->|selects| Inputs["Required inputs"]
    Inputs -->|enter| Engine["Shared mechanisms"]
    Engine -->|returns| Findings["Findings + hints"]
    Findings -->|inform| Native["Native wrapper"]
    Authority["Local proof authority"] -->|qualifies| Native
```

<details>
<summary>Legend — implementation and accountability</summary>

- The library owns parsing, traversal and portable algorithms.
- The profile supplies subjects, thresholds, exclusions and expected relations.
- The native wrapper preserves its identity, independent fixtures and authority over closure.

</details>

<details>
<summary>References — code and adoption map</summary>

- [Selected dependency and build contract](pom.xml).
- [Concrete reuse map across the consuming projects](../docs/governance/Shared_Governance_Reuse_Map.md).
- [Consumer distribution contract](../docs/governance/ATF_Governance_Library.md).

</details>

## Mechanisms and local policy

**Compact Markdown tables.** Call `MarkdownChecks.tableFit(table, maxRun)` on each selected `MarkdownSource.Table`, alongside the existing shape check. Choose the visible-run budget for the table’s role. Use compact labels in decision tables and keep exact selectors or commands in a nearby code block.

Use `VisibleSection.find(source, anchor)` when a document assigns proof to
a named section. The selector returns physical heading boundaries, visible fences
and tables outside disclosures. Keep required rows, routes and repair hints in the
consumer. Use a standalone explicit anchor before the owning ATX heading.

- `DOC-TABLE-FIT` gives the physical line, one-based column, observed run length and selected budget. Separator rows are ignored.
- The rule counts Unicode code points in runs of visible text. Inline links contribute their label, code contributes its contents, and regular whitespace and explicit breaks divide runs.
- Apply the rule where a long identifier would squeeze neighboring text. The renderer sets column widths according to its font and viewport. Validate those widths in the renderer when visual acceptance is needed.

[Positive and negative controls](src/test/java/atf/governance/markdown/MarkdownTableFitTest.java)

| Shared surface | Mechanism | Retained local decision |
|---|---|---|
| Sources | Literal roots, canonical admission and one syntax batch | Module inventory, additional roots and required scope |
| Strict Maven ownership | `MavenSourceOwnership.requireJava` checks conventional Java roots and rejects unowned sources | Ordered direct modules and excluded directory names |
| Java rules | Spacing, imports, namespace and executable facts | Gap profile, forbidden layers and reviewed adapters |
| Ownership | Legacy identity, structural copies and facade delegation | Exact approved facade paths and targets |
| Documentation | Markdown, diagrams, tables, language and parity facts | Required story, dictionaries, owners and calibrated profiles |
| Evidence tables | `EvidenceTableRules` checks visible rows, key coverage and source ownership with physical line numbers | Accepted headings, required fields and allowed roots for each evidence column |
| HTML and editions | Styles/routes, protected facts and source-bound review | Self-containment, language markers and review schema |
| Test layers | Composed annotation/type graphs and source reachability | Layer terminals, reporting markers and forbidden references |
| Native reports | Analyzer schemas and exact test counters | Expected methods, input files, thresholds and receipt authority |
| Maven and XML | Direct/managed facts, profiled dependency rules, inert or rejected DTD | Required edges, selected region and accepted schema |
| Evidence | Canonical files, cohorts, pinned inputs and physical publications | Expected cases, native authority and closure policy |

The [reuse map](../docs/governance/Shared_Governance_Reuse_Map.md) names the actual helper paths, delegates and remaining generic gaps. A different package name does not make an implementation project-specific.

Use strict Maven ownership for a direct reactor in which every module owns authored main and test Java. Projects with optional roots, nested reactors or custom source sets use the existing `SourceInventory` entry points.

- Evidence tables admit one occurrence of each required inline-code key in matched data rows. A source column identifies an owned local route. Use the document link validator for file existence and anchors.

## Code and test quality

ATF_AI supplied the original analyzer reconciliation, method inventory and isolated Maven launcher. A consumer chooses its inputs and acceptance criteria. The kit reads the evidence once and returns the facts needed for that decision.

| Question | Shared API | Consumer supplies |
|---|---|---|
| Which source does a finding describe? | `NativeSourceLocations` and `NativeAnalyzerReports` | Frozen module sources, hashes and bytecode enrollment |
| What did the tool emit? | `NativeAnalyzerDocument` | Treatment of class-only locations, duplicate groups and suppression |
| Which tests actually ran? | `NativeTestDocument` and `NativeTestReports` | Expected identities, runner properties and accepted outcomes |
| Which declarations changed? | `ReviewedTestMethods` | Annotation identity, type-level convention and reviewed baseline |
| How does Maven receive the original paths? | `MavenAuditBootstrap` | Maven installation, owned phase, goals, JVM budget and cache |

- `NativeTestDocument` retains the original suite outcome, including skipped cases and empty suites.
- `ReviewedTestMethods.project` retains source lines, qualifiers, method signatures and raw and resolved annotations from an existing parse. Consumers provide the annotation names. A syntax-only scan leaves ambiguous annotations unresolved.
- `requireIdentities` checks the consumer’s independently selected cases.
- SpotBugs may identify only the class. A source-bound audit requires a file and its hash.

<details>
<summary>Example — check an original suite against its selection</summary>

```java
var suite = NativeTestDocument.read(originalXml);
suite.requireIdentities(expectedMethods);
if (!suite.passed()) {
    throw new IllegalStateException("Review the original failed or skipped cases: " + suite.cases());
}
```

</details>

New shared behavior starts with an existing consumer test, a real input, its expected failure and its repair. J0 qualifies the portable mechanism; the consumer reruns its own original entry point. Record cross-project needs in the [library feedback](../docs/feedback/ATF_Governance_Library_Feedback.md).

<a id="controalele-schimbarilor-de-teste"></a>
## Test-change controls

The producer publishes one Git gate for Java, .NET, Node.js and pytest. Each project declares protected paths, an owner-feedback directory and a baseline. Each changed path requires a current control bound to the review-base commit.

| Phase | Local authority | Shared check |
|---|---|---|
| Admit | ACTIVE in owner feedback | Exact paths, scope, expiry and deletion consent |
| Qualify | Passing and rejected native runs | Same source, invocation stamp and native case identity |
| Close | VERIFIED in the baseline | Original report bytes and the content-addressed receipt |

The gate checks committed, staged, working-tree and untracked changes. A rename requires its old and new paths. Reconcile conflicting staged and working bytes before qualifying a change.

The proposed source projection excludes only feedback Markdown, the selected baseline and explicitly declared generated publication pointers. The receipt binds the repository, immutable base, tree, diff and unchanged control fields. Its original head must remain in the current history. Store native evidence outside the checkout.

<details>
<summary>API and commands — qualify the same control with a native runner</summary>

- Java tests call [TestChangeGate.evaluate](src/main/java/atf/governance/changes/TestChangeGate.java). The typed result reports the source, applied controls and repair hints.
- Non-JVM wrappers call [TestChangeCli](src/main/java/atf/governance/changes/TestChangeCli.java) on the pinned JVM classpath. Use the kit JAR and Core's locked Jackson and SnakeYAML runtime.
- An owned profile file contains one exact project-relative file or a directory ending in `/` per line. A leading `!` declares an exact generated publication pointer outside the protected scope. A leading `~` identifies a generated output directory. It excludes only ignored untracked outputs, so tracked or ordinary untracked files still require approval.
- For `check`, use these arguments in order. Supply the checkout, base SHA, relative feedback directory, baseline file, profile file and external archive, or `-` while working with ACTIVE controls.
- Run `preflight` with the same arguments as `check`, using the qualified kit classpath before starting the native runner.
  It requires exact protected paths and native selectors. For Maven it resolves literal source roots and selected classes.
  For .NET it checks the literal project path and exact filter syntax. Native discovery verifies the selected methods.
  For Node.js it checks the owned JavaScript file. The native reporter verifies the selected test name and counters.
  Run the native refusal and repair on the reviewed source to qualify the evidence.
- `prepare` takes the same arguments followed by the control ID and a new external scope file. It prints the invocation stamp. Use it in Surefire as `-Datf.governance.testChanges.runStamp=<stamp>` and in TRX test output as `ATF_CHANGE_PROOF <stamp>`.
- Run the exact native selection in the control. Maven names complete classes with `-Dtest=`. .NET names methods with an exact `FullyQualifiedName=` filter. Keep the original passing reports.
- For `node:test`, declare one anchored literal name and one project-relative JavaScript file. Use `node-reporter` to extract the reporter from the pinned JAR. Emit `ATF_CHANGE_PROOF <stamp>` from the selected test and retain the original `.node-test.json` report.
- For pytest, select one relative `.py::test_function` with `python -m pytest -o junit_family=xunit1`. Write the prepared stamp as the suite property `atf.governance.testChanges.runStamp` and keep the original `.pytest.xml` from `--junitxml`.
- The pytest receipt reconciles the file, case, counters and call failure. Use the actual gate diagnostic in the failure message. Setup, teardown and captured output cannot substitute for the selected rejection.
- Temporarily remove the ACTIVE row and rerun the gate test. Keep its original native failure showing the controlled path and base. Restore the row and original source before recording.
- `record` takes the `prepare` arguments followed by the passing and rejected reports. It prints the digest for `evidenceSha256`. Move the same control from feedback to the baseline as VERIFIED.

</details>

Fix the named input before rerunning a refusal. `TEST-CHANGE-REQUIRED` identifies the path and base to authorize. `TEST-CHANGE-INDEX` identifies competing staged and working bytes. `TEST-PROOF-SOURCE` asks for a fresh native run on the current reviewed source.

## Technology and runtime

| Component | Role | Boundary |
|---|---|---|
| Java 21 and Core c6 | Syntax, lexical regions and neutral mechanisms | Core preserves one lexical implementation |
| Native test engine | Producer and consumer verification | No JUnit or TestKit runtime dependency |
| Node.js tools | Optional audit and presentation engines, `>=24.22.3 <25` | Project subjects come from the consumer profile |
| Pinned toolkit assets | CSS, contract JSON and citation Markdown | Exact hashed runtime bytes, not translated copies |

Core retains the Jackson transitives declared in its standalone POM. The kit does not depend on Reporting, an application or a test engine at runtime.

## Contracts that must survive extraction

- Required roots, files and rule inventories refuse missing, empty, duplicate or escaped input.
- Java analysis captures source bytes once; findings retain the admitted file and position. Syntax failure cannot remove a file silently.
- Build-output exclusions apply to discovery. Legal `target` or `artifacts` packages inside admitted roots remain authored code.
- A thin facade declares its exact file, type and common targets. Local compiler or XML backends cannot hide inside it.
- Physical pair checks and actual loaded class origin are distinct. A fixture pair alone cannot prove the JVM used it.
- Native selection, invalid/repaired controls and original execution-proof protocols remain visible in the consumer.

## Toolkit assets and language editions

The loader verifies the archive, its own file and each entry before extraction. The consumer supplies the project root and local profile.

| Content | Contract across editions |
|---|---|
| Markdown contract, JSON and two CSS files under `toolkit/bundle/atf-atlas/` | Identical bytes and hashes |
| README and integration guides | Corresponding paths and translated explanations |
| Toolkit component tests | Verify loading, analysis and interpretation of existing reports |

## Verification and publication

The producer qualifies reusable mechanisms with nonempty positive, negative and repaired native controls. A separate binary consumer checks the candidate without producer sources. Every adopting project then executes its own wrappers; a producer pass does not qualify another project.

<details>
<summary>Commands — qualify the producer module</summary>

Bootstrap the selected Core c6 JAR/POM into an owned Maven cache before invoking this parentless module. Use a full JDK 21 or later.

```powershell
node tools/publish.mjs seal ../target/governance/input-seal.json
mvn -B -ntp clean verify
node --test tools/publish.test.mjs toolkit/toolkit.test.mjs
node tools/publish.mjs publish ../target/governance/input-seal.json ../target/governance/candidate
```

Keep seals and candidate output outside the module. Any source, test, profile resource or runtime-asset change needs a new seal and verification. A targeted selection that permits absent tests cannot qualify publication.

The publication receipt lists the case identities read from the original Surefire XML. Use those identities and the sealed producer test sources when retiring duplicate consumer probes.

</details>

The [source-analysis comparison](tools/Source_Analysis_Benchmark.md) records identical admitted inputs, fact/finding digests, actual compiler tasks, elapsed time and bounded heap metrics. Measurement supplements native acceptance; no fixed machine-independent speedup is promised.

## Limits

- Java parsing is syntax-only: no type analysis, annotation processing or application loading.
- Maven facts do not execute builds or resolve parent/profile behavior implicitly.
- XML `INERT` mode accepts a declaration without loading external DTDs or expanding entities; `REJECT` refuses declarations.
- Markdown structure is not browser rendering. Visual acceptance keeps its own original evidence.
- Existing-link fixtures are read-only and explicit; receipts distinguish an exercised branch from an unavailable fixture.

## Selection evidence

The selection receipt binds the launch UUID, source commit, module and selector to the original Surefire cases and published Extent files. The runner captures publication events inside its owned checkout. The library rejects mismatched native stamps, duplicate cases, fallback HTML and changed bytes.

- The producer owns the receipt verifier and its negative and repaired cases.
- A consumer chooses and executes the suite, collects the original files and supplies its documentation profile to the reusable evidence table rule.
- The receipt preserves non-passing results. Interactive rendering acceptance remains a separate observation.
