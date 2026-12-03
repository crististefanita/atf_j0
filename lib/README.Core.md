<a id="core--shared-contracts-and-mechanisms"></a>
<a id="core--contracte-și-mecanisme-comune"></a>
# Core — contracte și mecanisme comune

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

`atf-core` oferă vocabularul și mecanismele reutilizabile ale ATF. Folosiți-l pentru a compune adaptoare și execuții, păstrând regulile aplicației în consumer.

| Aveți nevoie de | API de pornire |
|---|---|
| Cereri, răspunsuri și execuție HTTP | `ApiRequest`, `ApiResponse`, `ApiTransport`, `ApiExecutor` |
| Configurație capturată pentru o rulare | `AtfConfiguration`, `ApiSettingsSnapshot`, `AtfRuntimeSnapshot` |
| JSON strict și redactarea datelor sensibile | `JsonDocuments`, `SensitiveDataRedactor` |
| Eliberarea resurselor în ordine inversă | `CleanupRegistry` |
| Sincronizare selectivă cu verificarea baseline-ului | `AtfPromotionManifest`, `AtfPromotionGuard` |

<a id="selected-publication"></a>
## Publicația selectată

| Proprietate | Valoare selectată |
|---|---|
| Coordonată | `atf.api:atf-core:1.0.0-c6` |
| Pereche fizică | [JAR](atf-core-1.0.0-c6.jar) · [POM](atf-core-1.0.0-c6.pom) |
| Calificare nativă a producătorului | 313 teste; 52 suite; 0 eșecuri/erori/omise |

Consumatorul binar fără surse și recompilarea producției au fost verificate separat. Dovezile califică publicația Core; fiecare proiect își verifică integrarea. POM-urile Console c3 și Mock m3 păstrează Core c5, cu substituția c5→c6 permisă numai de profilul explicit de compatibilitate.

<details>
<summary>Identitate — hash-urile publicației Core c6</summary>

```text
JAR SHA-256: 77918aeb75acf938f081933d3511ac7a907919eb22b45c083cd8003f8968c9e6
POM SHA-256: 8d6b8be24d9be7992f649a30041e3d66bc49d0e0ab869e856cb7131390f109ba
```

</details>

<a id="minimal-example"></a>
<a id="exemplu-minim"></a>
## Exemplu minim

Fragment într-o metodă care poate propaga `IOException`; construiește datele fără a trimite un request:

```java
import atf.core.http.request.ApiRequest;
import atf.core.http.request.ApiUrlBuilder;
import atf.core.json.JsonDocuments;
import java.net.URI;

var request = ApiRequest.of("GET", "/orders/42");
var url = new ApiUrlBuilder(URI.create("https://example.test/api"))
        .build(request);
var body = JsonDocuments.read("{\"total\":19.90}");
var total = body.path("total").decimalValue();
```

`url` este `https://example.test/api/orders/42`. `JsonDocuments` respinge cheile duplicate și conținutul rămas după document; numerele zecimale nu trec prin `double`.

<a id="use-in-atf"></a>
<a id="utilizare-în-atf"></a>
## Utilizare în ATF

- Injectați un `ApiTransport` în `ApiExecutor`; transportul real sau mock se alege explicit la compoziție.
- `HttpClientTransport` și `UrlConnectionTransport` propagă anularea către operația deținută; fallback-ul include body-ul în deadline. Anularea nu dovedește rollback și nu autorizează replay.
- Reutilizați snapshot-ul de configurație al rulării; oracolul, aserțiunile și verdictul de business aparțin consumerului.
- Păstrați modelul original pentru comparație; redactarea și preview-ul se aplică la publicarea diagnosticului.
- Core expune porturi neutre; [Console](README.Console.md), [Mock](README.Mock.md) și [Reporting](README.Reporting.md) au roluri distincte.

`ApiBootstrapConfigurationLoader` și `AtfModuleConfigurationLoader` descoperă `atf.yaml/yml` în directorul cel mai apropiat sau în subdirectorul său `config`, apoi urcă. Fișierul din rădăcină are prioritate la același nivel; căile explicite își păstrează prioritatea.

---

Sursele și testele native Core sunt întreținute în modulul bibliotecii din acest proiect; [mentenanța și feedback-ul](README.md#mentenanță-și-feedback) direcționează constatările comune.

[Ghidurile de integrare ale consumerilor](README.md#consumer-guides).
