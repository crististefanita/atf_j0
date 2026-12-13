<a id="source-admission-verification"></a>
<a id="verificarea-admiterii-surselor"></a>
# Verificarea admiterii surselor

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

`KIT-SOURCE-ADMISSION` califică intrările folosite de controalele de sursă J0.

| Caz | Verdict așteptat |
|---|---|
| Rădăcină de proiect necunoscută | Refuzată de punctul de intrare nativ |
| Inventar Java gol, chiar dacă există scripturi | Refuzat de controlul de limbă al surselor |
| Suita Reporting conține doar surse de producție sau surse generate | Refuzată de controlul surselor de test |
| Sursele proiectului sunt restaurate | Admise după rularea regulilor selectate |
| Consumatorul binar declară suita ca externă | Admis în distribuția declarată |

[Ghidul responsabilului](../../atf-tests/src/test/java/atf/api/tests/governance/library/README.md) explică politica. [Registrul schimbărilor de teste](../../docs/governance/ATF_Test_Changes_Baseline.md#source-admission-control) identifică selecțiile native și leagă probele admise și refuzate pentru fiecare ediție.
