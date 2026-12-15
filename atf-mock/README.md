# ATF Mock Transport

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

Mock returns configured HTTP responses for offline tests through the `ApiTransport` port. J0 maintains the catalog and matching rules. The consumer supplies test data and checks the result.

[YAML catalog](#yaml-configuration) · [Route selection](#matching-and-priority-of-routes) · [Native checks](#module-testing)

<a id="choice-and-diagnosis-of-transport"></a>
<a id="alegerea-și-diagnosticul-transportului"></a>
## Choose and diagnose the transport

| Situation | Where to check |
|---|---|
| Reproduce an exchange offline | Load an explicit catalog or use `AtfMockTransport.defaults()`. |
| Diagnose an unexpected fallback | Read the [matching rules](#matching-and-priority-of-routes). |
| Verify the real service | Select `HttpClientTransport` and run the consumer acceptance. |
| Diagnose a report for a correct mock response | Inspect the [consumer adapter](../atf-reporting-tests/README.md#fidelitatea-query-ului-și-asocierea-mock). |

<a id="module-contract"></a>
<a id="contractul-modulului"></a>
## Module contract

| Owner | Responsibility |
|---|---|
| Core | HTTP port, request and response models. |
| Mock | Immutable catalog, rule selection and completed response. |
| Consumer | Transport choice, retries, scenario assertions and report adapters. |

An `ApiResponse` carries the status, headers, body, duration and supplied URL. Duration is response metadata. Script sequence, cancellation and exceptional completion belong to consumer test doubles.

<a id="yaml-configuration"></a>
<a id="configurația-yaml"></a>
## YAML configuration

Use `fromConfiguration(Path)` to select a catalog explicitly. `fromProjectConfiguration()` searches the sources in the order below.

<a id="order-of-sources"></a>
<a id="ordinea-surselor"></a>
### Order of sources

| Priority | Source |
|---:|---|
| 1 | JVM property `atf.mock.config` |
| 2 | Environment variable `ATF_MOCK_CONFIG` |
| 3 | `atf-mock.yaml` or `atf-mock.yml` in the current directory and its parents |
| 4 | Built-in catalog |

An invalid explicit path stops configuration. The loader requires `mock.routes` and supplies a default HTTP 500 response when `mock.fallback` is absent.

<a id="minimum-form-of-a-catalogue"></a>
<a id="forma-minimă-a-unui-catalog"></a>
### Minimum catalog

```yaml
mock:
  routes:
    - method: GET
      path: /health
      status: 200
      duration: PT0.012S
      headers:
        Content-Type: application/json
      body: '{"status":"ready"}'
  fallback:
    status: 500
    body: '{}'
```

The status range is `100..599`. Use ISO-8601 for duration, for example `PT0.012S` for 12 ms.

<a id="matching-and-priority-of-routes"></a>
<a id="potrivirea-și-prioritatea-rutelor"></a>
## Matching and priority of routes

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Request["Request"] -->|filter| Match["Eligible routes"]
    Match -->|rank matches| Route["First ranked"]
    Match -->|"no match"| Fallback["Fallback"]
```

<details>
<summary><strong>Legend — filter, order and respond</strong></summary>

- Check all conditions on the `ApiRequest`.
- Prefer the eligible route with the most query pairs. Catalog order breaks ties.
- When the eligible set is empty, the fallback supplies the response.

</details>

| Condition | Rule |
|---|---|
| Method and path | Method is normalized. Path is exact or the global `/*` wildcard. |
| Authentication profile | Exact profile on the request or wildcard `*`. |
| Query | The request contains every required pair, including repeated values. |
| Required headers | Header names ignore case. Values match exactly. |
| Body | For POST and PUT, the JSON and media-type conditions apply. |

<a id="configurable-yaml-match"></a>
<a id="potrivire-configurabilă-prin-yaml"></a>
### YAML matching fields

| Field | Use |
|---|---|
| `query` | A map or a list of `name`/`value` pairs. Use the list for repeated or empty values. |
| `request-headers` | Conditions on the incoming request. |
| `headers` | Headers included in the response. |
| `auth-profile` | Profile label for matching. Keep credentials outside the catalog. |
| `request-body` | Expected JSON value for POST and PUT. |

<a id="mime-and-payload-validity"></a>
<a id="mime-și-validitatea-payload-ului"></a>
## MIME and body validity

For POST and PUT, the default `json` mode requires a complete JSON document and a JSON media type. `wrong-content-type` requires valid JSON and the absence of a JSON media type. Test both outcomes with [MockMediaTypeContractTest](src/test/java/atf/mock/MockMediaTypeContractTest.java).

<a id="json-strictly-and-exact-numerical-fit"></a>
<a id="json-strict-și-potrivire-numerică-exactă"></a>
## Strict JSON and exact numbers

A configured expected body uses structural comparison of complete JSON documents. JSON null can be an explicit expected value.

Decimal inputs retain their precision. [Numeric component checks](src/test/java/atf/mock/json/MockNumericContractComponentTest.java) protect the precision and fallback behavior.

<a id="vocaular-and-responsibilities"></a>
<a id="vocabulary-and-responsibilities"></a>
<a id="vocabular-și-responsabilități"></a>
## Vocabulary and ownership

`MockRoute.key()` is a diagnostic label. The consumer adapter carries the selected route from the exchange.

[Route identity checks](src/test/java/atf/mock/MockRouteIdentityTest.java) cover distinct routes with similar labels. `MockRoutePaths` holds the built-in fixture paths.

<a id="use-at-the-application-composition-point"></a>
<a id="utilizare-în-punctul-de-compunere-al-aplicației"></a>
## Configure the transport at composition

Load the catalog once where the consumer assembles the HTTP executor. Inject the transport and keep assertions with the scenario. The [consumer guide](../lib/README.Mock.md#minimal-example) has an executable example.

<a id="module-testing"></a>
<a id="testarea-modulului"></a>
## Module testing

| Scope | What it checks |
|---|---|
| [Mock tests](src/test/java/atf/mock/) | Catalog loading, matching, exact JSON and fallback. |
| [Binary guide test](src/test/java/atf/mock/guides/MockLibraryGuideIT.java) | The documented example on the selected JAR/POM. |
| [Reporting integration](../atf-reporting-tests/README.md#fidelitatea-query-ului-și-asocierea-mock) | The consumer preserves the selected exchange in the report. |

<a id="quick-check"></a>
<a id="verificare-rapidă"></a>
## Quick check

Use an [isolated staging checkout](../docs/execution/ATF_Build_And_Execution_Safety.md) with JDK 21. Run the transport test and its reactor dependencies.

```powershell
mvn -B -ntp -pl atf-mock -am "-Dtest=AtfMockTransportTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

<a id="whats-left-outside-the-module"></a>
<a id="ce-rămâne-în-afara-modulului"></a>
## Consumer acceptance

Run broker, device, browser and live HTTP checks in the consumer that owns them. Mock supplies an offline test transport. The consumer owns evidence for that specific execution.

<a id="library-publication"></a>
<a id="publicarea-bibliotecii"></a>
## Library publication

J0 maintains the source and qualifies the JAR/POM. Each consumer declares its selected version and verifies the installed pair. The [platform publication contract](../docs/architecture/ATF_Platform_Libraries.md) explains bootstrap and binary acceptance.

<a id="related-documents"></a>
<a id="documente-asociate"></a>
## Related documents

- [Core HTTP port](../atf-core/README.md)
- [Consumer integration guide](../lib/README.Mock.md)
- [Mock feedback](../docs/feedback/libraries/ATF_Mock_Feedback.md)
