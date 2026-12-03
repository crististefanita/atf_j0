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

- Coordinate: `atf.api:atf-governance-kit:1.0.0-g3`; Java 21, with no JUnit runtime dependency.
- Neutral dependency `atf.api:atf-core:1.0.0-c6` supplies the existing lexical analysis. It is separate from any consumer-defined Core module.
- Declare the library in `test` scope. Use `compile` only for `src/main` adapters in a test-support module; do not ship it with the application.
- Keep the JAR/POM pair in `lib/`. Maven `validate` installs the actual POM with its dependencies; do not generate an empty POM.

<a id="dovezile-publicației"></a>
## Publication evidence

| Scope | Current evidence |
|---|---|
| Selected pair | [JAR g3](atf-governance-kit-1.0.0-g3.jar) · [POM g3](atf-governance-kit-1.0.0-g3.pom) |
| Selected Node toolkit | [Tools g2-t3](atf-governance-kit-1.0.0-g2-t3-tools.zip) · [Loader g2-t3](atf-governance-kit-1.0.0-g2-t3-tools-loader.mjs) · [Pinned descriptor](library-provenance.json) |
| Producer native qualification | 128 tests; 0 failures/errors/skipped |
| Consumer acceptance | Original wrappers, profile and oracles execute separately |

<details>
<summary>Identity — publication hashes and source seal</summary>

```text
JAR SHA-256: b52ac8134cea9632827074d89143a5401fd4a371a17b555d5c579841a3b0aaa5
POM SHA-256: c15985358cf4e60b6d2db710341f708d65689893cc459ff572d0ceb4d9bad2f4
Source seal: 3def7666262fd8f75d290af213be032e8f4f9a8eeeeafb82f8e0305982cfd156
```

</details>

## Verifiable contract

A wrong root, empty required inventory or unexecuted mandatory rule ID must stop verification. Findings retain the rule code, path, line, observation, requirement and repair hint.

Local tests invoke shared rules and retain their negative fixtures. Add a project-specific rule explicitly; it must not replace the required shared rule set.

## Maintenance

See the [distribution and acceptance contract](../docs/ATF_Governance_Library.md) for ownership, loaded-binary verification and evidence limits. Maintain algorithm changes and their regressions at the producer; product policies remain local.
