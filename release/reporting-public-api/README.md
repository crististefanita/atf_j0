<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
# Compatibilitatea API public Reporting

## Pe scurt

| Verificare | Dovadă |
|---|---|
| Sursă | Testele native leagă manifestul de semnături de bibliotecă și verifică matricea de capabilități în HTML-ul Extent și fallback. |
| Perechi JAR/POM fizice | Clientul anterior rulează pe candidat cu aceleași clase compilate. Aceeași sursă se recompilează și rulează cu classpath-ul candidatului. Probele de capabilități rulează și pe candidatul fizic. |
| Modificări controlate | Eliminarea unei semnături susținute este refuzată. Înlocuirea unui simbol intern lasă verificarea și clientul funcționale. O captură obligatorie lipsă este refuzată chiar dacă adaptorul declară capabilitatea. |

[Fișa de verificare](verification.json) identifică perechile de pachete, rezultatele native, rapoartele clientului și modificările controlate. [Contractul API public](../../atf-reporting/README.md#supported-public-api) delimitează suprafața susținută.
