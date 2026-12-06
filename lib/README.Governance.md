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

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g15`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="dovezile-publicației"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g15](atf-governance-kit-1.0.0-g15.jar) · [POM g15](atf-governance-kit-1.0.0-g15.pom) |
| Producer native qualification | 189 tests; 0 failures/errors/skipped |
| Selected Node toolkit | [Tools g2-t5](atf-governance-kit-1.0.0-g2-t5-tools.zip) · [Loader g2-t5](atf-governance-kit-1.0.0-g2-t5-tools-loader.mjs) · [Pinned descriptor](library-provenance.json) |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: 2c89ed94adcfd1f7816cd8fc6534dcf089bdb05c016b0299fe6c5c9c2d2a8372
POM SHA-256: 81e140baf42c6b83a6da830147a78ee89d6ab51441a30c565ff371989565ac02
Source seal: e587848558dfa85ee29094481b33fc023699496b1ef02098dc088fce8ec39035
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.

The [producer control register](../docs/governance/ATF_Test_Changes_Baseline.md) retains the verified Git controls. The [source-analysis benchmark](../atf-governance-kit/tools/Source_Analysis_Benchmark.md) links the original receipt and describes its scope.
