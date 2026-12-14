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

**Deschis · P2 · Reporting.** Redactorul actual tratează cuvântul de după `basic` din text liber ca pe o credențială.

| Verificare | Observație |
|---|---|
| Etichetă originală | `Safe exit always scores five basic Romanian points` |
| Etichetă după mascare | `Safe exit always scores five basic ***REDACTED*** points` |

[Regula de mascare din cod](../../../atf-reporting/src/main/java/atf/reporting/security/SensitiveDataRedactor.java)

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
