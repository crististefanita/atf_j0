<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
# Calificarea pornirii la rece a browserului

## Pe scurt

| Rută | Verificare |
|---|---|
| Clasele reactorului | O probă SDK și opt profiluri de raport. |
| JAR-ul Reporting publicat | Aceleași nouă probe, cu JAR-ul și POM-ul publicate verificate octet cu octet. |

Ambele rute au trecut. Profilurile acoperă Extent și fallback, rapoarte individuale și agregate, precum și dovezi din aserțiuni sau observații, inclusiv cazuri HTTP. Fiecare test a pornit un worker nou în limitele existente de 30 s pentru pornire, 60 s pentru verificare și 5 s pentru închidere.

[Fișa de verificare](verification.json) leagă numele cazurilor, amprentele Surefire originale, timpii pe faze ai probei SDK și pachetul publicat. [Ghidul de testare](../../atf-reporting-tests/README.md#browser-setup-and-terminal-verdict) descrie pregătirea și responsabilitățile workerului.
