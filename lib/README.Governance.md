<a id="governance-kit"></a>
# Governance Kit — shared rules, local policies

## At a glance

Governance Kit provides one implementation of portable documentation and source checks. The consuming project retains its inventory, explicit profile and JUnit tests that decide acceptance.

| Responsibility | Owner | Boundary |
|---|---|---|
| Algorithms, diagnostics and negative regressions | Library | No application rules |
| Modules, exceptions and additional requirements | Consumer | No copied algorithms |
| JUnit selection and execution evidence | Local wrapper | No implicit test discovery from a JAR |

## Integration

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g16`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="dovezile-publicației"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g16](atf-governance-kit-1.0.0-g16.jar) · [POM g16](atf-governance-kit-1.0.0-g16.pom) |
| Producer native qualification | 193 tests; 0 failures/errors/skipped |
| Selected Node toolkit | [Tools g2-t5](atf-governance-kit-1.0.0-g2-t5-tools.zip) · [Loader g2-t5](atf-governance-kit-1.0.0-g2-t5-tools-loader.mjs) · [Pinned descriptor](library-provenance.json) |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: ef189989e1d1d6702a76ef03ac3ecf6b56871d571a7c1adcdd5aca15244ff007
POM SHA-256: 84594237bec23bd77673572adccba878623bbb341c3b6b87b45db0b342b7e1e4
Source seal: 97fc46d6da47a38f7f4d2378cc49b7a18c6006edd934c1568bbd929d0a7387ca
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.

The [producer control register](../docs/governance/ATF_Test_Changes_Baseline.md) retains the verified Git controls. The [source-analysis benchmark](../atf-governance-kit/tools/Source_Analysis_Benchmark.md) links the original receipt and describes its scope.
