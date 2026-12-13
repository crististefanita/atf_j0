# Geometria indicatorului WARNING

## Pe scurt

Tabelul sintetic publică PASS, WARNING și FAIL în Extent și fallback. Chromium măsoară rezultatul la lățime normală și îngustă, apoi comprimă doar coloana RESULT și verifică păstrarea fiecărui verdict.

| Dovadă | Ce verifică |
|---|---|
| [Recipisa de calificare](verification.json) | Sursa din Git, perechea JAR/POM fizică, rezultatele native și geometria măsurată înainte și după remediere |
| [Rapoartele Extent și fallback](samples.zip) | HTML-ul original randat de binarul candidat |
| [Probele de lizibilitate a panoului](../../atf-reporting-tests/README.md#probe-de-lizibilitate-a-panoului) | Geometria rezultatului, preview-ul aserțiunii, împărțirea pe rânduri și accesul la ultima comparație |

[Contractul de dimensionare](../../atf-reporting/README.md#result-indicator-width)
