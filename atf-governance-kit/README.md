# ATF Governance Kit

## Overview

One library owns portable governance algorithms. Each project owns its required file population, accepted profile, native JUnit entry points and additional product rules. Findings retain a stable code, source position, observed problem, governing rule and repair hint.

The standalone coordinate is `atf.api:atf-governance-kit:1.0.0-g1`. The kit has one runtime dependency: the pinned neutral `atf.api:atf-core:1.0.0-c5` lexical scanner. It does not depend on TestKit, Reporting, an application or a test engine at runtime.

## Ownership and execution

```mermaid
flowchart LR
    PROFILE["Local profile"] -->|selects| INPUT["Required inputs"]
    INPUT -->|feeds| ENGINE["Shared rules"]
    ENGINE -->|returns| FINDING["Findings and hints"]
    LOCAL["Product rules"] -->|adds| FINDING
    FINDING -->|fails| JUNIT["Native wrapper"]
```

<details>
<summary>Legend: shared implementation, local accountability</summary>

- The library owns parsing and portable rule implementation; a consumer owns selection and severity decisions.
- Native wrappers preserve their original identities and negative fixtures. A library upgrade cannot silently remove local product checks.

</details>

| Surface | Shared responsibility | Consumer responsibility |
|---|---|---|
| Documentation | Style, prose, structure, links, paths, diagrams and lexical facts | Required documents, language and calibrated legend profile |
| Source | Syntax-only JDK parsing, declaration positions and Core namespace scanning | Module boundaries, approved packages and test-layer ownership |
| XML | Secure, non-resolving DOM and Maven facts | Expected coordinates, modules, dependencies and versions |
| Admission | Canonical required file sets, executed rule identities and loaded binary identity | Required coverage, native discovery and pinned provenance |

## API and extension points

| API | Shared contract |
|---|---|
| DocumentationGovernance.validate | Explicit nonempty unique selection; immutable findings with code, relative path, line, observation, rule and repair hint. |
| DocumentationProfile | Language en/ro, orientation aliases, required orientation and root-map compactness. |
| Legend policy | ADJACENT: immediate collapsed labelled legend; COMPOSITE: also schematic body; BULLET_ONLY: flat bullets. The calibrated choice stays local. |
| EdgeLabelPolicy | ALL requires labels even for one relationship; MULTI_RELATIONSHIP keeps the threshold of two or more. The local profile selects its requirement. |
| MarkdownSource / MarkdownChecks | Physical lines, fenced blocks, disclosures, tables and structural problems; parameterized semantic checks. |
| MermaidGraph | Supported relationships and presentation directives; translated labels do not become topology. |
| JavaSourceParser / JavaSourceFacts | Syntax trees, positions, declarations and references; no type analysis, application loading or annotation processing. Reuses the Core lexer. |
| ProjectScope.required | Refuses missing roots, empty inventories, duplicates, traversal and noncanonical selections. |
| Admission.requireRules | Refuses missing or empty required coverage. |
| LibraryIdentity.loaded | Loaded archive origin and SHA-256; the consumer selects the pinned pair. |
| PublishedLibrary.verify | Physical pair, loaded archive, embedded POM, input digest and nonempty native qualification. JSON parsing and the accepted coordinate stay local. |
| PublishedLibrary.verifyPair | Checks an existing dependency without claiming fresh source qualification. |

| Extension | Appropriate local rule | Ownership boundary |
|---|---|---|
| Application | APK identity, invoice rules or release evidence | Remains in its project |
| Documentation | Required module story or approved terminology | Uses shared facts and adds local findings |
| Framework | Native suite population, test layers and dependency boundaries | Remains discoverable through local JUnit wrappers |

## Verification and publication

Native tests contain positive, negative and repaired fixtures, including explicit population admission, immutable results, secure XML, comment and fence masking, syntax failures and namespace false positives. A separate consumer compiles and launches with only the candidate binary and pinned Core JAR; no producer source directory is available on its classpath.

<details>
<summary>Build and qualify from the producer module</summary>

Bootstrap the pinned Core JAR/POM pair with the repository distribution tooling first. Use a full JDK 21 or later.

```powershell
node tools/publish.mjs seal ../target/governance/input-seal.json
mvn clean verify
node --test tools/publish.test.mjs
node tools/publish.mjs publish ../target/governance/input-seal.json ../target/governance/candidate
```

The publication helper binds source inputs to fresh native Surefire results, requires a binary-only JAR and checks the embedded POM. Keep the seal and publication output outside the module. Any source change requires a new seal and verification.

Default native verification rejects an empty test population. Explicit targeted reactor selections may use Maven's `surefire.failIfNoSpecifiedTests=false`; they cannot qualify a publication because the publication gate separately requires fresh, nonempty native results.

</details>

## Limits and consumer integration

- Markdown facts model source structure; browser rendering needs a separate visual review.
- Mermaid projection supports the syntax exercised by consumer fixtures.
- Maven facts describe literal XML and parent coordinates, without executing Maven or resolving profiles.
- Java parsing requires a full JDK.

Consumers keep the physical JAR/POM pair and pinned Core dependency, add thin native adapters, run their retained negative fixtures and document additional policy. [Library integration](../docs/ATF_Governance_Library.md) defines the distribution and ownership contract.
