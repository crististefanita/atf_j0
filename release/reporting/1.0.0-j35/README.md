# Reporting 1.0.0-j35

## Pe scurt

Versiunea publică PNG-ul explicit atașat unui punct de control de setup chiar și când punctul nu conține acțiuni sau comparații.

| Artefact | Rol |
|---|---|
| [JAR](atf-reporting-1.0.0-j35.jar) · [POM](atf-reporting-1.0.0-j35.pom) | Perechea Maven calificată |
| [Recipisă](receipt.json) · [Calificare](qualification.json) · [Rezultate native](native.json) | Identitatea sursei, build-ul reproductibil și matricea de execuție |
| [Rapoarte de compatibilitate](samples.zip) · [Dovezi pentru captura de setup](../../reporting-setup-media/README.md) | Artefactele HTML originale și matricea țintită a rendererelor |

Temurin și Microsoft JDK 21 au consumat perechea fizică. J1 a verificat Shop și AutoEx, iar clientul binar anterior a rulat nemodificat.

[Sursa Reporting][reporting-source] · [Sursa J1][j1-source]

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/1a755c8537723311c49f379cf8f6fa44a4b72b0b/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/a5bab06eb327499b69b84aafe73dae35057cb267
