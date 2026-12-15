# Shared governance — reuse and authority map

## At a glance

This map names the mechanisms, source routes and local decisions across J0, J1, J4, J5, J7, J8 and ATF_AI. It describes integration candidates; final native receipts decide acceptance. A delegate or a version pin alone is not an execution claim.

All API names below use the `atf.governance` namespace unless Core is named. Paths are relative to the project identified by each section, never to a workstation.

```mermaid
flowchart LR
    Code["Admitted code + documents"] -->|feeds| Kit["Shared mechanisms"]
    Policy["Local profile"] -->|constrains| Kit
    Kit -->|explains| Native["Native wrapper + fixtures"]
    Native -->|retains| Proof["Original proof authority"]
```

<details>
<summary>Legend — delegation preserves an independent oracle</summary>

- The common engine interprets inputs and returns facts or actionable findings.
- The consumer supplies requirements and preserves its invalid/repaired controls.
- The receipt binds actual source, selection and results; extraction does not transfer closure authority.

</details>

<details>
<summary>References — implementation and distribution</summary>

- [Producer guide](../../atf-governance-kit/README.md).
- [Library distribution contract](ATF_Governance_Library.md).
- [Pinned binary guide](../../lib/README.Governance.md).

</details>

## Shared mechanisms

| Mechanism | Common API | Required invariant |
|---|---|---|
| Literal source roots | `sources.SourceInventory`, `SourceRoot` | Canonical files; required scope cannot become empty |
| Java snapshot | `jvm.JavaSourceContext`, `JavaSourceFacts` | One admitted byte snapshot and syntax task |
| Java lexical views | `jvm.JavaLexicalFacts` → Core c6 `Regions` | One Unicode translation and aligned projections |
| Java rules | `jvm.JavaDeclarationSpacing`, `jvm.JavaSourceRules`, `jvm.JavaTestDeclarations` | Original declaration, import and executable boundaries |
| Copied implementations | `ownership.LegacyImplementationRules` | Exact facades delegate; renamed copies remain detectable |
| Maven and XML | `maven.MavenDependencyRules`, `MavenPolicyRules`, `xml.XmlDocuments` | Explicit regions/profiles; no external resolution |
| Documentation | `documentation.DocumentationGovernance`, `documentation.profiled.*` | Facts and mechanisms are shared; policy is explicit |
| Evidence and publication | `evidence.CanonicalFiles`, `evidence.GitPinnedFiles`, `evidence.CohortRules`, `publication.PublishedLibrary` | Complete scope, original bytes and real loaded identity |
| Native processes | `evidence.OwnedProcesses` | Bounded shutdown of the launcher and observed descendants |
| Directed cycles | `graph.DirectedGraphs` | Known vertices, explicit edges and a reproducible cycle path |
| Native reports | `reports.NativeAnalyzerReports`, `NativeTestReports`, `NativeXmlReports` | Original namespaces, complete identities, counters and source bindings |
| HTML and edition projections | `documentation.html.*` | Exact styles/routes, protected facts, review digests and explicit language policy |
| Test layers and reachability | `jvm.layers.JavaLayerRules`, `JavaSourceReachability` | Composed annotation identity, inherited contracts and cycle-safe helper reachability |

Source lives under `atf-governance-kit/src/main/java/atf/governance/`. Native mechanism fixtures live under the corresponding `src/test/java/atf/governance/` packages.

## Concrete project routes

### J0 — producer and native framework

Local prefix: `atf-tests/src/test/java/atf/api/tests/governance/`.

| Local helper or entry point | Common route and retained policy |
|---|---|
| `layers/AtfJavaSourceInventory.java` | Literal Maven inventory; local discovery exclusions |
| `AtfGovernanceTestSupport.java` | Typed direct dependency rules; required module edges remain local |
| `AtfSourceReadabilityGovernanceTest.java` | Shared source facts/import checks; reviewed reporting adapters remain local |
| `layers/AtfTestLayerArchitectureTest.java`, `ConsumerSuiteCoverageGovernanceTest.java` | Shared batch annotation/type model; local layer terminals, primary gates and exact native catalog |
| `consumers/ConsumerAuditSourceGraph.java` | Shared hierarchy/reachability; component/reporting markers and assertion policy stay local |
| `library/GovernanceLibraryAdoptionTest.java` | Batch ownership inspection; only the GovKit source producer is exempt, while Core is inspected |
| `distribution/` acceptance helpers | Physical pair checks; source/binary module policy and API/jdeps checks remain local |

J0 checks all 13 producer modules. The GovKit source module owns the shared engines. The native wrapper rejects a copy hidden in Core and accepts the repaired source.

### J1 — binary consumer with retained native controls

Local prefix: `atf-tests/src/test/java/atf/api/tests/governance/`.

| Local helper or entry point | Common route and retained policy |
|---|---|
| `layers/AtfJavaSourceInventory.java` | `SourceInventory`; configured-root optionality is declared explicitly |
| `changes/evidence/EvidenceReports.java`, `quality/QualityReports.java` | Native XML, suite and analyzer facts. J1 owns the proof stamp, selected cases and class enrollment. |
| `source/JavaMethodSpacing.java` | `JavaDeclarationSpacing`; `ANY_REAL_BLANK` profile and local DTO |
| `ArchitectureModuleBoundaryTest.java` | Batch source facts and Maven predicates; module/console boundaries remain local |
| `layers/AtfTestLayerArchitectureTest.java` | Shared annotation/type facts in one admitted syntax batch; native policy remains local |
| `consumers/ConsumerAuditSourceGraph.java` | Shared inheritance/reachability; component/reporting markers and unaudited-assertion policy remain local |
| `library/GovernanceLibraryAdoptionTest.java` | Shared ownership rules and exact facade targets; native mutation/repair remains selected |
| `distribution/` plus `atf/libraries/PublicationPairAcceptance.java` | Shared pair validation; original local failure IDs and metadata schemas remain visible |

The final helper path uses prefix `atf-tests/src/test/java/`. Binary GovKit consumption does not admit a source module merely because Core's producer catalog names it.

### J4 — JVM and Android source policy

Local prefix: `atf-tests/src/main/java/atf/tests/`.

| Local helper | Common route and retained policy |
|---|---|
| `jvm/AtfJavaSourceInventory.java` | Maven discovery and literal module facts |
| `jvm/JvmSourceInventory.java` | Canonical roots, strict overlap and reactor checks; additional Gradle roots remain supplied data |
| `quality/NativeQualityReports.java` | Shared analyzer facts. Whist selects sources and bytecode, checks duplicate groups and keeps class-level observations. |
| `jvm/SourceQualityRules.java` | Shared package/import/namespace facts; diagnostic and layer vocabulary remain local |
| `jvm/JavaMethodSpacing.java` | Shared declaration engine; `BEFORE_LEADING_COMMENTS` preserves the reviewed rule |
| `jvm/JvmArchitecture.java` | Batch facts and exact namespace ownership; module policy remains in its owned configuration |

Android subjects, device assertions and release identities stay with their owner. Generic parsing or graph traversal does not become an Android rule merely because that project first used it.

### J5 — Rentz

The native wrapper checks the delivered JAR and POM and identifies the loaded classes. Source admission and Java parsing use the same library as the other consumers. Rentz owns the suite selectors, layer decisions and exceptions for its application.

### J7 — Chess

The documentation wrapper reads Mermaid statements and legend findings with their original line numbers. Chess selects the documentation perimeter and repair wording. Android rules and the chess assertion evidence schema belong to the project.

### J8 — profiled rules and evidence review

Local prefix: `atf-governance/src/main/java/com/atf/governance/`.

| Local helper | Common route and retained policy |
|---|---|
| `MavenRules.java`, `MavenProfiles.java` | Shared dependency/memory/requirement algorithms; local owner graph, scopes and budgets |
| `TechnologyRules.java` | Shared technology presentation and selected-version facts; technology-to-owner bindings stay local |
| `documentation/` facades | Profiled diagram, parity, feedback and identity rules; project dictionaries and required owners stay local |
| `review/EvidenceFiles.java`, `ExecutionInputs.java` | Shared canonical files, tree inventory and pinned/cohort facts |
| `review/QualityReview.java`, `SelectionEvidenceRules.java` | Shared citation and ledger checks. J8 supplies review axes, report identity projection and timing budgets. |
| `ProjectGovernanceTest` | `MavenSourceOwnership` admits Java from the declared modules. J8 selects the modules, exclusions and SDK and package boundaries. |
| `documentation/TestingDocumentationRules.java` | `EvidenceTableRules` admits visible rows, key coverage and source ownership. J8 supplies the UI operation inventory and the component and Shop source roots. |
| `review/BundleReview.java` | Shared XML interpretation; original engine, method, event and evidence authority remain local |

The report contract defines expected comparisons and admission. A generic XML parser, digest or complete-file comparison still belongs in the shared mechanism, rather than inside that contract implementation.

### ATF_AI — Java adapters and the versioned tool bundle

Local Java prefix: `atf-governance/src/main/java/com/atf/governance/`.

| Local helper or input | Common route and retained policy |
|---|---|
| `JavaSourceScanner.java`, `JavaTypeReferences.java` | Shared lexical/reference facts; retained compatibility vocabulary |
| `FrameworkArchitectureRules.java` | Shared batches, XML and cycles; layer graph, runner policy and module expectations remain local |
| `QualityAuditReports.java` | Shared report decoding and source attribution. The project selects modules, methods and duplication threshold. |
| `documentation/DocumentationEditionRules.java`, `DocumentationTranslationRules.java` | Shared complete-file, HTML/prose and review projections; exact inventories, markers, 12-word threshold and schema remain local |
| `documentation/DocumentationReadabilityRules.java` | Shared readability model; document-role and testing-strategy lane policy remain local |
| `documentation/MarkdownDocumentationRules.java` | Common reference-link syntax and real HTML IDs; local inventory and destinations remain owner data |
| `tools/governance/governance-profile.mjs` | Local 16-case subjects, historical namespace mapping, widths and owner routes |
| `tools/testing/evidence.mjs` | Common TAP/Surefire readers; explicit runner selection, repeated invocation accounting and verdict policy remain local |
| `lib/atf-governance-kit/atf-governance-kit-1.0.0-g2-t5-tools.zip` and matching loader | Common tool engines and immutable runtime assets, admitted by selected hashes |
| `tools/evidence/evidence-inventory.mjs` | Portable paths, byte counts and SHA-256 inside an owned root. Consumers supply the root and native acceptance policy. |

| Runtime | Selected boundary |
| --- | --- |
| Governance | Full JDK 21 or later |
| ATF_AI application | Java 11 bytecode |
| Optional tools | Node.js `>=24.22.3 <25`, pinned engine and consumer profile |

Console c3 and Mock m3 declare Core c5. Their compatibility profiles admit only the directed c5→c6 replacement for those two owners. The original publications and separate API, native and binary evidence for c6 remain available.

| Public SDK exception | Required identity |
| --- | --- |
| Type | `atf.core.files.AtfJavaSourceInventory` |
| Path | `atf-core/src/main/java/atf/core/files/AtfJavaSourceInventory.java` |
| Canonical UTF-8/LF SHA-256 | `a2318c5b6ae08d8570bd56c35c873a427d137f940232384f45479630dd275cf8` |

`Profile.withImmutableOwners` normalizes line endings and checks all three fields. Changed bytes trigger `GOV-IMMUTABLE-OWNER` and the usual legacy checks. Other classes and paths remain subject to inspection.

<a id="quality-tools-contributed-by-atf_ai"></a>
## Shared code and test quality

ATF_AI contributed the original analyzer reconciliation and isolated Maven launcher.

| Common mechanism | Decision retained by the consumer |
|---|---|
| `MavenAuditBootstrap` preserves Maven arguments across process boundaries | Goals, timeouts and evidence retention |
| `NativeSourceLocations` identifies exact and unambiguous source paths | Frozen source and bytecode enrollment |
| `ReviewedTestMethods.project` returns declared owners, signatures, annotations and source lines | Annotation vocabulary, runner semantics and approved identities |
| `NativeAnalyzerDocument` reads original analyzer report bytes | Required subjects, thresholds and admissible observations |
| `NativeTestReports.selected` reads one original Surefire suite and retains its exact counters, properties and cases | Expected identities, required engine stamp and accepted outcomes |

A class-only SpotBugs observation can be reviewed in Whist. A source-bound audit requires an admitted source line. Both consumers read the same finding and apply their own evidence criteria.

The [shared profile](../../atf-governance-kit/toolkit/bundle/tools/quality/rulesets.mjs) reproduces eight Checkstyle checks and five PMD categories. Each project selects its coupling package and verifies the scope through native tests.

- ATF_AI selects `com.atf.governance`.
- Whist selects `atf.tests.quality`.

## Original authority and fixtures

| Owner | Authority retained | Why it remains local |
|---|---|---|
| Producer | Native syntax and parser fixtures, with a source-free binary consumer | Qualifies the algorithm and exact published inputs |
| J0 | Native whole suite and exact path controls in `changes/` | The source reactor checks the consumer contract and protected changes |
| J1 | `changes/evidence/` source snapshots, selection and original reports | The recorder binds successful and rejected runs to the reviewed sources |
| J4 | `testchange/` review and original proof selectors/receipts | Protected edits and accepted evidence are project authority |
| J5 | `LibraryAdoptionTest` and `TestSourceInventoryTest` | Rentz checks the delivered archives and selects the required application tests. |
| J7 | `SharedGovernanceAdoptionTest` and `TestChangeReceipt` | Chess owns Android requirements and the mandatory evidence for each case. |
| J8 | Shop scenario policy and `review/ReviewContract.java` | Verifies the application selection, browser engine stamp and bundle diagnostics |
| ATF_AI | Existing Java/Node invalid and repaired fixtures, edition receipts | Preserves independently observed verdicts and real rendering scope |

Moving an implementation must retain its selected native identity. Removing a wrapper, required file or suite member must still produce a specific refusal. A comment, stale report or zero-test container cannot replace execution.

## Runtime assets and human guides

- Human README and integration guides have corresponding EN/RO paths and translated explanations.
- Toolkit `Report_Contract.md`, `knowledge/atlas-contracts.json`, `assets/atlas.css` and `assets/construction-extent.css` are executable/citation inputs identified by archive hashes. They retain identical bytes across editions.
- The exception is an exact versioned asset inventory, not an exemption for all Markdown or a whole tools directory.
- Toolkit parser/loader tests do not attest a newly generated Atlas, a visual acceptance session or a product E2E run.

## Remaining generic gaps

| Observed source | Generic mechanism | Required next boundary |
|---|---|---|
| J0/J1 `AtfGovernanceTestSupport.locateProjectRoot`; AI `GovernanceFiles.root` | Upward traversal and missing-launch admission | Common locator with local marker predicates; preserve wrong-root native fixtures |
| AI `review/ProjectReviewInputs.java` JSON codec | Strict duplicate/trailing/malformed parsing | Neutral parser under owner review; preserve the original CLI bootstrap and schema authority |
| Native proof codecs | Repeated XML/SHA plumbing outside the shared report decoders | Delegate ordinary runtime helpers; any bootstrap exception needs an explicit classpath reason and equivalent receipt fixture |

These are tracked boundaries, not completed extractions. The library owner and affected native owner must agree on invalid/repaired oracles before moving more code. Final feedback closure and scores belong to the qualified source revision.
