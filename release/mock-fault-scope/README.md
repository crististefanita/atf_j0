# Scopul Mock la simularea eșecurilor

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## Pe scurt

Ambele familii de fixture-uri Eventuate au fost verificate pe perechea Mock publicată. Folosesc deja același transport J2 pentru secvențe finite. J2 deține diferențele rămase în oracolele scenariilor.

| Comportament | Responsabil și contract observat |
|---|---|
| Potrivire și răspuns | Mock din J0 filtrează rutele și construiește răspunsul offline. |
| Secvență, nepotrivire și epuizare | ScriptedApiTransport din J2 consumă doar ruta așteptată și delegă răspunsul către Mock. |
| Eșec terminal | Fixture-ul API controlează expirarea, anularea, reîncercarea și excepția originală. |
| Convergență | Fixture-ul de convergență controlează ceasul, citirile, instantaneul și colectorul de dovezi. |

- 36 de rapoarte terminale și 24 de convergență verifică Extent și fallback. Oracolele controlează identitatea eșecului, invocările declarate și mutațiile de raport.
- 28 de cazuri unitare și de componentă verifică dovezile terminale, convergența și cele două scenarii.
- [Recipisa pachetului și execuției](mock-scope-verification.json) · [Matricea terminală](terminal-native-acceptance.json) · [Matricea de convergență](convergence-native-acceptance.json)

[Contractul modulului Mock](../../atf-mock/README.md) descrie transportul reutilizabil. Compară recipisa cu rezultatele native J2 când examinezi rapoartele HTML.
