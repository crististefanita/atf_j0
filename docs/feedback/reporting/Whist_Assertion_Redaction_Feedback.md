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

| Check | Observation |
|---|---|
| Assertion label | `Safe exit always scores five basic Romanian points` |
| Published label | `Safe exit always scores five basic ***REDACTED*** points` |
| Comparison against the receipt | `Comparison name/order changed` |

The [redaction rule](../../../atf-reporting/src/main/java/atf/reporting/security/SensitiveDataRedactor.java) matches the word after `basic` in free text. Qualification of the current JAR remains open.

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
