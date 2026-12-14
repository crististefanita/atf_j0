# Reporting 1.0.0-j34

## Pe scurt

Acest pachet păstrează etichetele obișnuite cu Basic și maschează credențialele și câmpurile sensibile la publicare.

| Artefact | Rol |
|---|---|
| [JAR](atf-reporting-1.0.0-j34.jar) · [POM](atf-reporting-1.0.0-j34.pom) | Pereche Maven calificată |
| [Recipisă](receipt.json) · [Calificare](qualification.json) · [Rezultate native](native.json) | Identitatea sursei, build reproductibil și matrice de execuție |
| [Rapoarte de compatibilitate](samples.zip) · [Mostre de mascare](../../reporting-basic-redaction/README.md) | Artefacte originale Extent și fallback |

Atât Temurin, cât și Microsoft JDK 21 au consumat perechea fizică. J1 a verificat rapoartele locale Shop și AutoEx, iar clientul binar anterior a rulat pe pachetul nou.

[Sursa Reporting][reporting-source] · [Sursa J1][j1-source]

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/19dfb53d01322fa23344f0fa97c561fe3f717125/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/45da2f374b67aca4f5d742692ab312fa2e8204d2
