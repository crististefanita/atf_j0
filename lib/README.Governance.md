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

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g14`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="dovezile-publicației"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g14](atf-governance-kit-1.0.0-g14.jar) · [POM g14](atf-governance-kit-1.0.0-g14.pom) |
| Producer native qualification | 185 tests; 0 failures/errors/skipped |
| Selected Node toolkit | [Tools g2-t4](atf-governance-kit-1.0.0-g2-t4-tools.zip) · [Loader g2-t4](atf-governance-kit-1.0.0-g2-t4-tools-loader.mjs) · [Pinned descriptor](library-provenance.json) |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: b3ae839a2bf01814279926d7ad9baf76bd8d9b5c81e04dde3ae73c9f596a3c03
POM SHA-256: bcbd97968fc8343297565bc7aa4bd0e20e3664381abaaffe876820f1daa11b4c
Source seal: ba57b8ddf201969d4e85e2e441329f626b2bc9f354aab1ee39a4b0ca9a47203c
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/governance/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.

The [producer control register](../docs/governance/ATF_Test_Changes_Baseline.md) retains the verified Git controls. The [source-analysis benchmark](../atf-governance-kit/tools/Source_Analysis_Benchmark.md) links the original receipt and describes its scope.
