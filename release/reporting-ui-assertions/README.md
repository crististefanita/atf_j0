# Valori integrale în aserțiunile UI

## Pe scurt

Calificarea J0 acoperă captura în Test Kit și extinderea în Extent și fallback. Probele folosesc comparații sintetice cu aceeași previzualizare și finaluri diferite.

| Artefact | Unde verifici |
|---|---|
| [Rapoarte de probă](samples.zip) | Extrage și deschide `extent.html` sau `fallback.html`. În Tests, deschide punctul de verificare și extinde Expected sau Actual la **Screen text**. |
| [Recipisa verificării](verification.json) | Sursa testată, identitatea pachetelor JAR/POM, verdictele native și amprentele rapoartelor. |

Testele țintite resping lipsa ultimului caracter, păstrează verdictul FAIL și maschează o credențială sintetică după previzualizare. Proba în browser ajunge la ultima linie și confirmă că Escape readuce focalizarea pe același rezumat. [Contractul de afișare](../../docs/reporting/ATF_Reporting_Contract.md#assertion-value-budget)

J4 răspunde de captura pe dispozitiv și acceptanța aplicației.
