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

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g8`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="dovezile-publicației"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g8](atf-governance-kit-1.0.0-g8.jar) · [POM g8](atf-governance-kit-1.0.0-g8.pom) |
| Producer native qualification | 164 tests; 0 failures/errors/skipped |
| Selected Node toolkit | [Tools g2-t4](atf-governance-kit-1.0.0-g2-t4-tools.zip) · [Loader g2-t4](atf-governance-kit-1.0.0-g2-t4-tools-loader.mjs) · [Pinned descriptor](library-provenance.json) |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: 6f040a8945446d1f45953d0ca402ff284a41bee182a693d7465bfb5c75989a24
POM SHA-256: d144454dbcb35d1c62806fe34ce086eeb090b15e2e69be5ffd2145a3c61cebac
Source seal: da52298c9d26685849ab6de1c4d0004c3320dfe066c49dff3022491c28687379
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.
