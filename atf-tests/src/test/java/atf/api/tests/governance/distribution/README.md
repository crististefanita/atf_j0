<a id="atf-government---source-or-binary-deployment"></a>
<a id="guvernanță-atf--deployment-sursă-sau-binar"></a>
# ATF governance — source and binary deployments

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Governance inspects an explicitly declared source or binary deployment. Producers verify implementation sources; consumers verify published artifacts and loaded classes while retaining native rules and fixtures.

<a id="catalogue-declared"></a>
<a id="catalogul-declarat"></a>
## Declared deployment catalog

Maven declares the exact module catalog. Missing or extra modules and missing POM files are errors.

| Profile | Source modules | Explicit temporary harness |
|---|---:|---:|
| Core / Reporting / Governance Kit source | 13 | included |
| Journeys with Core binary | 9 | 10 |
| Core source foundation | 8 | 9 |
| Eventuate with Core in binary without UI | 7 | 8 |

`atf.consumer.profile=foundation` excludes Shop / AutoEx; missing directories do not select the profile and the unreported harness is not accepted.

- Verify the physical JAR/POM pair at the path declared by the project. The two files stay adjacent.
- `lib/` holds usage guides, `library-provenance.json` and packages at their declared paths.
- Verify hashes, embedded POM, bytecode dependencies and loaded CodeSource identity separately.
- Producer qualification does not count as consumer test execution.

| Input | Responsibility | Test |
|---|---|---|
| [GovernanceDeployment](GovernanceDeployment.java) | strict Maven catalogue and actual documents for each deployment | [plugins and targets](GovernanceDeploymentTest.java) |
| [CoreGovernanceSurface](core/CoreGovernanceSurface.java) | POM parent, Core JAR / POM pair, ownership bytecode and loaded identity | [Core mutants](core/CoreGovernanceSurfaceTest.java) |
| [ReportingGovernanceSurface](ReportingGovernanceSurface.java) | POM, ownership, source origin and dependency / JAR | [provenance and mutants](ReportingGovernanceSurfaceTest.java) |
| [DeploymentFixture](DeploymentFixture.java) / [BinaryReportingFixture](BinaryReportingFixture.java) | private fixtures with isolated mutations | without changing the source of the manufacturer, cache or JAR live |

<a id="elaboration-of-the-surface"></a>
<a id="alegerea-suprafeței"></a>
## Selecting the inspection scope

- A declared harness keeps all the sources audits and files required.
- An external harness requires the absence of the module and its namespaces from all
  local sources; examples in the literal are not confused with Java statements.
- Negative evidence refuses the declared missing fixture, source of shadow and copies in
  Core or AutoEx. Reporting contracts are performed separately on JAR in TMP.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Maven["Maven declaration"] -->|validate| Model["Stress perimeter"]
    Model -->|source mode| Source["Java + POM <br/> manufacturer"]
    Model -->|external coordinated| Binary["JAR + POM<br/>consumer"]
    Source -->|protects| Rules["Same boundaries"]
    Binary -->|protects| Rules
```

<details>
<summary><strong>Legend - Adaptation with explicit refusal</strong></summary>

- Perimeter shall keep the canon catalogue; it shall not automatically remove missing modules.
- Reporting binary requires explicit version and rejects the source of the Shadow in the reactor.
- The source keeps the lexical samples and the Java layout; the binary checks the classes,
  POM, provenance, CodeSource and `jdeps` dependencies in JDK.
- The edges describe the choice of proof; there are no additional Maven dependencies.

</details>

<a id="invariants-and-limits"></a>
<a id="invariante-și-limite"></a>
## Invariants and limits

- The Foundation refuses unknown profiles, override on Reporting source, common missing modules and Shadow sources Shop / AutoEx, including namespaces hidden in other modules.
- Application guards- checks the declared source or explicit exclusion; negative fixtures remain active in both profiles. The missing geometry of the deployment is tested with YAML / README private TMP.

- Reporting target in the manufacturer remains its README; J1 validates the atlas
  binary and consumer guide, by the same validator.
- A requested file remains a regular file; a directory cannot satisfy it.
  The absence of an owner and the prohibition of a director remaining separate checks.
- Hashes from single-generation link JAR, POM and inputs of the manufacturer; POM embedded
  CodeSourceX refuses another charged binary.
- Clean POM does not justify the Core, Validation, Kit or JUnit dependent bytecode;
  The sample hides a Core reference in a JAR fixture and requires her detection.
- The native catalogue included in the provenance is a statement verified by hash, not the execution of tests
  Java in consumer. Source audit and native regressions remain with the manufacturer.
- A documentation mutant changes only the declared module count; explicit source and consumer fixtures
  keep POM and check the Kit scope and the duplicate / missing claims separately.
- `jdeps` is part of the JDK- necessary for verification; its absence is denied,
  No fallback to a weaker textual control.

<a id="maintenance"></a>
<a id="întreținere"></a>
## Maintenance

A packaging change updates the catalog, proof and both deployment modes together. Retiring a native harness requires an explicit decision and acceptance; deleting its directory does not authorize retirement.

<a id="core-source-or-binary"></a>
<a id="core-sursă-sau-binar"></a>
## Core source or binary

`atf.core.version` explicitly selects external Core; a missing directory cannot narrow the catalog. Consumers reject parallel Core sources, including directories without a POM, and unexpected files in `lib/`.

J0 continues checking the style and implementation of Core source. J1–J6 inspect POM and published classes, bytecode dependencies and the CodeSource hash; [Core contract](../../../../../../../../../docs/architecture/ATF_Core_Consumer.md) separates those checks.

## Governance Kit — integration and limits

The source producer has 13 modules. Binary profiles exclude Governance Kit sources and explicitly declare `atf.governancekit.version`; a missing directory cannot select a smaller profile. The [library contract](../../../../../../../../../docs/governance/ATF_Governance_Library.md) describes distribution, native wrappers and distinct evidence.
