<a id="test-kit-acceptance-and-parallel-ownership"></a>
<a id="acceptanța-test-kit-și-responsabilitățile-în-paralel"></a>
# Acceptanța Test Kit și responsabilitățile în paralel

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

| Probă | Criteriu de acceptanță |
|---|---|
| Shop | Păstrează selecțiile goale, eșecurile containerelor și aserțiunea inițială când publicarea eșuează. |
| AutoEx | Restaurează configurația când colectarea eșuează și păstrează eroarea inițială cu diagnosticul ei. |
| Jupiter paralel | Închide o singură dată resursa clasei sau suitei și păstrează auditul fiecărei invocări. |
| Cititor extern al proprietății | Observă valoarea temporară și confirmă restaurarea după o eroare injectată. |

[Registrul verificării](verification.json) identifică rezultatele native. [Contractul Test Kit](../../atf-test-kit/README.md#scoped-launch-of-acceptance) descrie limitele și responsabilitățile.

[Controalele de admitere pentru ambele ediții](../../docs/governance/ATF_Test_Changes_Baseline.md#test-kit-parallel-acceptance-control)
