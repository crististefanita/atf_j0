# Governance library — distribution and acceptance

## At a glance

The shared library separates mechanism from policy: maintain an algorithm fix once while each project verifies its own requirements. The [binary guide](../lib/README.Governance.md) describes the coordinate and integration.

| Layer | Shared | Local |
|---|---|---|
| Documentation | Structure, style, prose, diagrams and links | Language, inventory and approved exceptions |
| Sources | Lexical models and structural facts | Module graph and application rules |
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

- The [project POM](../pom.xml) declares bootstrap and delivered versions.
- The [integration guide](../lib/README.Governance.md) separates shared mechanisms from local ownership.

</details>

## Boundaries and customization

The `atf-governance-kit` module is the producer: shared code in `src/main`, native tests and negative fixtures in `src/test`. Its POM does not inherit the reactor; the Core c5 dependency pins the delivered lexical engine separately from reactor Core sources.

- The profile explicitly declares language and orientation requirements; an absent root must not select a smaller rule set.
- Modules, releases, thresholds and approved exceptions belong to the project. Application rules and evidence authority remain with the consumer.
- A wrapper may add documented checks. It must not drop required rules, hide violations or treat an empty inventory as success.

## Distribution and portability

Physical pairs in `lib/` and published POMs retain transitive dependencies. Bootstrap runs from the project root using relative paths; it requires no neighboring checkout or personal directory.

For parallel consumer runs, use distinct owned Maven local repositories through `-Dmaven.repo.local`. With a shared cache, finish bootstrap before native JVMs start and serialize reinstalls; Windows can lock loaded JARs.

| Control | Required evidence | Failure to detect |
|---|---|---|
| Identity | Coordinate and SHA-256 for JAR/POM | Altered pair or wrong version |
| Loading | Class origin and loaded-binary hash | Source class or another cached binary |
| Inputs | Explicit, real, nonempty inventory | Wrong root, missing file, duplicate or escape |
| Coverage | Required IDs and discovered JUnit tests | Omitted rule or empty test selection |
| Compatibility | Bad and repaired fixtures in native wrappers | Changed verdict or lost diagnostic |

## Verification and limits

- The `JavaSourceFacts.references` projection contains identifiers and member selections; method-reference names require the exposed AST or `codeOnly`.
- The wrapper retains its local rule and negative fixture for the syntax it governs.

Native tests qualify the algorithms; a separate run consumes the JAR without producer sources. Consumers must then run their wrappers; producer tests do not attest their integration.

Historical evidence retains its original inputs and limits. A POM or documentation change requires fresh verification of that scope; recalculating hashes is not reexecution.

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>
