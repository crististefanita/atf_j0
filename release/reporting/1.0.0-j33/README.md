# Reporting 1.0.0-j33

## Pe scurt

| Artefact | Rol |
|---|---|
| [JAR](atf-reporting-1.0.0-j33.jar) · [POM](atf-reporting-1.0.0-j33.pom) | Perechea Maven calificată |
| [Recipisă](receipt.json) · [Calificare](qualification.json) · [Rezultate native](native.json) | Sursa fixată, cele două builduri curate, matricea Java, amprentele dependențelor și cazurile Surefire |
| [Rapoarte sintetice](samples.zip) | Extent și fallback generate de clientul binar anterior pe noul JAR |

| Rută | Instrumente observate | Ce verifică |
|---|---|---|
| Producător și repetare | Temurin 21.0.12.1+1 · Maven 3.10.0 · Windows x64 | Două builduri izolate produc aceiași octeți pentru arhiva sursă, JAR și POM. Testele native rulează pe al doilea build. |
| Consumatori Maven independenți | Temurin 21.0.12.1+1 și Microsoft OpenJDK 21.0.13.1+2 · Windows x64 | Același JAR/POM instalat, amprentele dependențelor tranzitive, manifestul API și capabilitățile Extent/fallback |
| Client extern | Temurin 21.0.12.1+1 | Maven rezolvă POM-ul publicat. Toate cele 399 de intrări API anterioare sunt păstrate. Atât clientul binar, cât și cel recompilat publică rapoartele. |
| J1 | Temurin 21.0.12.1+1 | Probele locale Shop și AutoEx folosesc perechea pregătită separat, selectată prin proprietatea Maven de versiune. |

[Sursa Reporting][reporting-source] · [Sursa J1][j1-source] · [Dovezile pentru durata scenariului](../../reporting-scenario-duration/README.md)

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/830513c9bf08bac750efe38514d4fd777d1912aa/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/45da2f374b67aca4f5d742692ab312fa2e8204d2
