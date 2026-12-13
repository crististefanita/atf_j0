<a id="drafting-a-game-assertion-name"></a>
<a id="redactarea-unui-nume-de-aserțiune-de-joc"></a>
<a id="redaction-a-game-assertion-name"></a>

# Mascarea datelor în etichetele aserțiunilor Whist

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>

## Pe scurt

**Deschis · P2 · Reporting.** Păstrează textul jocului vizibil în Extent și în rendererul de rezervă, cu mascarea credențialelor reale.

<a id="witness-and-status"></a>
<a id="martor-și-stare-curentă"></a>

## Simptom reproductibil

| Verificare | Observație |
|---|---|
| Eticheta aserțiunii | `Safe exit always scores five basic Romanian points` |
| Eticheta publicată | `Safe exit always scores five basic ***REDACTED*** points` |
| Comparația cu recipisa | `Comparison name/order changed` |

[Regula de mascare](../../../atf-reporting/src/main/java/atf/reporting/security/SensitiveDataRedactor.java) identifică în text liber cuvântul de după `basic`. Calificarea JAR-ului curent rămâne deschisă.

<a id="criteria-for-the-library"></a>
<a id="criterii-pentru-bibliotecă"></a>

## Acceptare

| Caz | Rezultat așteptat în Extent și în rendererul de rezervă |
|---|---|
| Titlul original al aserțiunii și valorile complete | DOM-ul și recipisa păstrează eticheta și identitatea comparației. |
| Antet de autorizare Basic cu o valoare sintetică | HTML-ul maschează valoarea. |
| Secret sintetic configurat explicit | HTML-ul maschează secretul. |

<a id="local-adaptation-of-the-witness"></a>
<a id="adaptarea-locală-a-martorului"></a>

Consumatorul poate folosi temporar o altă etichetă. Păstrează eticheta originală în testul de regresie al bibliotecii.
