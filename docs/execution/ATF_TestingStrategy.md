# Strategia de testare ATF

## Pe scurt

ATF J0 califică bibliotecile de test reutilizabile. Fiecare consumator își verifică propriile contracte de aplicație și consemnează separat acceptarea.

Documentul stabilește strategia J0 de selecție și de admitere a dovezilor. Începe cu [testele de rulat](runnable-tests/README.md) sau consultă [ghidul de testare](ATF_TestingGuide.md) pentru selecția completă.

## Alege proba după contractul afectat

| Nivel | Ce verifică |
| --- | --- |
| Unitar | O regulă, un model sau un calcul determinist, cu așteptare independentă. |
| Componentă | Un renderer, adaptor, loader sau auditor, cu intrări controlate și rezultate observabile. |
| Integrare | Colaborarea reală, de exemplu un consumator care încarcă biblioteca calificată și confruntă rezultatul. |
| E2E | Un flux observabil complet, de exemplu citirea unui raport publicat în browser sau un scenariu selectat al aplicației. |

Alege cea mai mică probă care poate distinge defectul. Include un control negativ pentru contractul afectat. Adaugă transportul real sau proba pe platformă când afirmația depinde de acestea.

## Păstrează dovezile în perimetrul lor

- Păstrează verdictul nativ cu identitatea scenariului și revizia sursei. Extent prezintă observațiile originale când suita emite raport.
- Notează identitatea pachetului și configurația consumatorului la verificarea unei biblioteci publicate. Atribuie rezultatul consumatorului și perimetrului executat.
- Precizează limita fiecărei verificări. Un test cu intrări controlate acoperă acele intrări. Un scenariu nativ acoperă platforma configurată pe care a rulat.

[Adnotările de test](../practices/ATF_Test_Infrastructure_Annotations.md) · [Capturarea dovezilor](../reporting/ATF_Evidence_Capture_Contract.md) · [Izolarea execuției](ATF_Build_And_Execution_Safety.md)
