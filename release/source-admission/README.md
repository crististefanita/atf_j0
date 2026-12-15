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

<a id="cross-run-receipt-admission"></a>
## Admiterea recipisei între rulări

Rularea producătorului înregistrează o recipisă Surefire din rapoartele originale de acceptare și refuz. O rulare independentă descarcă artefactul după ID-ul rulării producătorului și admite modificarea revizuită.

[Înregistrarea verificării](verification.json) · [Rularea producătorului](https://github.com/crististefanita/atf_j0/actions/runs/49635280928) · [Rularea de revizie](https://github.com/crististefanita/atf_j0/actions/runs/49635679503)

<a id="historical-baseline-replay"></a>
## Reverificarea controalelor istorice

Auditul leagă rulările de revizie păstrate de bazele și controalele lor exacte. Dovada consemnează recipisa originală restaurată pentru controlul istoric observat și perimetrul de recalificare rezultat.

[Dovada auditului](baseline-replay.json) · [Fluxul de revizie](https://github.com/crististefanita/atf_j0/actions/workflows/test-change-review.yml)
