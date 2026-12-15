<a id="mock--deterministic-http-transport"></a>
<a id="mock--transport-http-determinist"></a>
# Mock — transport HTTP determinist

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

`atf-mock` înlocuiește portul Core `ApiTransport` cu un catalog local de răspunsuri. Folosiți-l pentru componente și contracte offline, cu intrări controlate și un fallback explicit.

<a id="minimal-example"></a>
<a id="exemplu-minim"></a>
## Exemplu minim

`mock.yaml` în directorul de lucru:

```yaml
mock:
  routes:
    - {method: GET, path: /health, status: 200, body: '{"status":"ready"}'}
  fallback: {status: 500, body: '{}'}
```

Exemplul importă tipurile API și încarcă fișierul cu transportul publicat.

```java
import atf.core.http.request.ApiRequest;
import atf.mock.AtfMockTransport;
import java.nio.file.Path;

var mock = AtfMockTransport.fromConfiguration(Path.of("mock.yaml"));
var response = mock.send(ApiRequest.of("GET", "/health"),
        "https://offline.test/health", "none").join();
```

`response.status()` este `200`; o cerere fără rută potrivită primește fallback-ul `500`. Testul compară independent răspunsul cu rezultatul așteptat.

<a id="catalog-and-matching"></a>
<a id="catalog-și-potrivire"></a>
## Catalog și potrivire

| Sarcină | Unde verifici |
|---|---|
| Alegi catalogul | [Ordinea surselor de configurare](../atf-mock/README.md#order-of-sources) |
| Diagnostichezi un răspuns de rezervă | [Potrivirea și prioritatea rutelor](../atf-mock/README.md#matching-and-priority-of-routes) |
| Verifici exact JAR-ul și POM-ul instalate | [Probele ghidurilor executabile](../docs/architecture/ATF_Platform_Libraries.md#executable-guides-on-binary-publication) |

Ghidul standalone rezolvă Core din POM-ul Mock publicat. Dacă reactorul consumator aplică o substituție aprobată, verifică perechea instalată și classpath-ul în acel reactor.
