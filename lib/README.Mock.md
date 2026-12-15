<a id="mock--deterministic-http-transport"></a>
<a id="mock--transport-http-determinist"></a>
# Mock — deterministic HTTP transport

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

`atf-mock` replaces the Core `ApiTransport` port with a local response catalog. Use it for offline components and contracts, with controlled inputs and an explicit fallback.

<a id="minimal-example"></a>
<a id="exemplu-minim"></a>
## Minimal example

`mock.yaml` in the working directory:

```yaml
mock:
  routes:
    - {method: GET, path: /health, status: 200, body: '{"status":"ready"}'}
  fallback: {status: 500, body: '{}'}
```

The example imports the API types and loads the catalog with the published transport.

```java
import atf.core.http.request.ApiRequest;
import atf.mock.AtfMockTransport;
import java.nio.file.Path;

var mock = AtfMockTransport.fromConfiguration(Path.of("mock.yaml"));
var response = mock.send(ApiRequest.of("GET", "/health"),
        "https://offline.test/health", "none").join();
```

`response.status()` is `200`; a request with no matching route receives the `500` fallback. The test independently compares the response with the expected result.

<a id="catalog-and-matching"></a>
<a id="catalog-și-potrivire"></a>
## Catalog and matching

| Task | Where to look |
|---|---|
| Select a catalog | [Configuration order](../atf-mock/README.md#order-of-sources) |
| Diagnose a fallback | [Route matching and priority](../atf-mock/README.md#matching-and-priority-of-routes) |
| Verify the exact installed JAR/POM | [Executable guide checks](../docs/architecture/ATF_Platform_Libraries.md#executable-guides-on-binary-publication) |

The standalone guide resolves Core from the published Mock POM. When the consuming reactor applies an approved substitution, verify the installed pair and classpath in that reactor.
