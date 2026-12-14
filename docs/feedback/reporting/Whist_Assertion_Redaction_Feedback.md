<a id="drafting-a-game-assertion-name"></a>
<a id="redactarea-unui-nume-de-aserțiune-de-joc"></a>
<a id="redaction-a-game-assertion-name"></a>

# Redaction of Whist assertion labels

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>

## At a glance

**Open · P2 · Reporting.** Keep game text visible in Extent and fallback while masking real credentials.

<a id="witness-and-status"></a>
<a id="martor-și-stare-curentă"></a>

## Reproducible symptom

**Open · P2 · Reporting.** The current renderer redactor treats a token after `basic` in free text like a credential.

| Check | Observation |
|---|---|
| Original label | `Safe exit always scores five basic Romanian points` |
| Redacted label | `Safe exit always scores five basic ***REDACTED*** points` |

[Live masking rule](../../../atf-reporting/src/main/java/atf/reporting/security/SensitiveDataRedactor.java)

<a id="criteria-for-the-library"></a>
<a id="criterii-pentru-bibliotecă"></a>

## Acceptance

| Case | Expected in Extent and fallback |
|---|---|
| The original assertion title and its complete values | The DOM and receipt preserve the label and comparison identity. |
| A Basic authorization header with a synthetic credential | The HTML masks the credential. |
| An explicitly configured synthetic secret | The HTML masks the secret. |

<a id="local-adaptation-of-the-witness"></a>
<a id="adaptarea-locală-a-martorului"></a>

The consumer can use another label temporarily. Keep the original label as the library regression case.
