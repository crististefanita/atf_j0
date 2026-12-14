<a id="atf--platform-library-consumption"></a>
<a id="atf--consumul-bibliotecilor-platformei"></a>
# ATF — platform library consumption

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

J0 maintains the shared source, verifies the package and publishes its provenance. Each consumer selects the pair in its own build and verifies that it works with its adapters and scenarios. Start with the [library index](../../lib/README.md) and the [workspace map](../execution/ATF_Workspace_Synchronization.md#workspace-map).

<a id="debug-ui-ownership-and-acceptance"></a>
## Debug UI ownership and acceptance

[Debug UI](../../lib/README.DebugUi.md) serves an existing HTML report over loopback so it can be inspected in a browser. J0 owns the [source and native tests](../../atf-debug-ui/README.md). J1 loads the published pair from the `atf-tests` test classpath and owns its launcher settings and local inspection checks.

<a id="console-and-mock-limits"></a>
<a id="limitele-console-și-mock"></a>
## Console and Mock limits

| Library | Production dependencies | Role |
|---|---|---|
| Console | Core, Jackson YAML and JUnit API, with an optional Test Kit bridge | Configured diagnostics and JUnit lifecycle events |
| Mock | Core and Jackson YAML | Deterministic HTTP transport with locally authored fixtures |
| Reporting | Standalone ATF library | Extent and fallback HTML from caller-supplied evidence |

Declare Test Kit directly when using the optional Console bridge. The published POMs declare the dependency versions reviewed with each binary.

<a id="source-binary-flow"></a>
<a id="fluxul-sursăbinar"></a>
## Source-binary flow

```mermaid
flowchart LR
    Source["J0<br/>Source and native tests"] -->|qualifies| Pair["JAR and POM<br/>Producer receipt"]
    Pair -->|is selected by| Lib["Consumer<br/>Build pin and local manifest"]
    Lib -->|runs| Acceptance["Consumer acceptance<br/>Local scenarios and results"]
```

<details>
<summary><strong>Legend — producer qualification and consumer acceptance</strong></summary>

- J0 records the source, package identity and native verification in the [release dossier](../../release/README.md).
- The consumer updates the build pin, physical pair and local manifest in one revision.
- The consumer retains its acceptance evidence with the scenarios it ran.

</details>

<a id="maven-and-intellij"></a>
<a id="maven-și-intellij"></a>
## Maven and IntelliJ

For a Maven consumer with the J1 bootstrap, run from its root in an isolated checkout.

```powershell
mvn -B -ntp -N validate
mvn -B -ntp -DskipTests test-compile
```

`validate` installs the selected JAR/POM pairs into the configured Maven repository. Reload the root POM in IntelliJ with the same settings and repository. Use the consumer’s own bootstrap when adoption goes through a Java bridge.

<a id="integrity-and-maintenance"></a>
<a id="integritate-și-mentenanță"></a>
## Integrity and maintenance

| Check | Expected result |
|---|---|
| Selection | The build, companion guide and active provenance manifest identify the same pair. |
| Bytes | The JAR and POM match the producer hashes. The embedded POM matches the published POM byte for byte. |
| Runtime | `CodeSource` identifies the selected JAR. The consumer keeps one active pair per selected library. |
| Changes | A change to a published POM or JAR requires a new qualified pair. Reviewed dependency substitutions follow the consumer’s policy. |
| Evidence | Producer verification and consumer acceptance retain their own identity and scope. |

The [workspace protocol](../execution/ATF_Workspace_Synchronization.md) covers synchronization and the [isolated execution guide](../execution/ATF_Build_And_Execution_Safety.md) covers staging.

<a id="executable-guides-on-binary-publication"></a>
<a id="ghiduri-executabile-pe-publicația-binară"></a>
## Executable guides on binary publication

The `library-guides` Maven profile runs the published Java and YAML examples for Core, Console, Mock, Test Kit and Reporting. Run it from an isolated J0 checkout with the consumer’s selected `lib` bundle.

```powershell
mvn -B -ntp -DskipTests -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests -am install
mvn -B -ntp -Plibrary-guides "-Datf.guide.bundle=$env:ATF_STAGING_ROOT\consumer\lib" -pl atf-test-kit,atf-core,atf-console,atf-mock,atf-reporting-tests test
```

The first command prepares the runner. The second builds a minimal consumer from the bundle with the tested library as its declared dependency.

- Use `-Dmaven.repo.local` for the runner and `-Datf.guide.maven.settings` when the isolated resolver needs custom settings.
- For offline execution, point `-Datf.guide.maven.seed` at a prepared cache of third-party JARs and POMs. The resolver adds the selected ATF pairs from the bundle and fails if a dependency or plugin is missing.

| Probe | Contract |
|---|---|
| Package and loading | Standalone POM matches the embedded copy. `CodeSource` and SHA-256 identify the loaded JAR. |
| Executable examples | Strict Core values, Mock catalog matching, Console configuration, Test Kit ownership and Reporting publication. |
| Negative controls | A missing library or unavailable API fails compilation. Core also rejects a missing Jackson dependency. |

The profile requires the bundle and the selected tests. To qualify one library, select its module with the same profile. Debug UI has source tests in J0 and a physical-JAR check in J1.

<a id="test-kit-as-library"></a>
<a id="test-kit-ca-bibliotecă"></a>
## Test Kit as library

Use the [Test Kit contract](ATF_Test_Kit_Library.md) and the [consumer guide](../../lib/README.TestKit.md) to adopt the pair in test scope. J0 maintains the library tests and each consumer qualifies its own integration.
