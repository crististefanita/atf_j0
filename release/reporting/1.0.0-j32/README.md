# Reporting 1.0.0-j32

## Pe scurt

| Artefact | Rol |
|---|---|
| [JAR](atf-reporting-1.0.0-j32.jar) · [POM](atf-reporting-1.0.0-j32.pom) | Perechea Maven autonomă verificată pe J1 |
| [Recipisă](receipt.json) · [Rezultate native](native.json) | Sursa fixată, identitatea pachetului, execuțiile și amprentele fișierelor Surefire originale |
| [Rapoarte sintetice](samples.zip) | Probe Extent și fallback din rularea J0 pe JAR fizic |

Producătorul a obținut aceiași octeți în două builduri Java 21 din arborele Reporting fixat. Publicarea schimbă versiunea POM și folosește terminatoarele de linie Windows consemnate în recipisă. J1 verifică aceeași pereche cu probele selectate pentru Shop, AutoEx și distribuție.

Deschide un raport în Fails și urmează ultimul link spre Tests. Back în browser readuce focusul pe acel link.

[Sursa Reporting fixată][reporting-source] · [Revizia J1 verificată][j1-source]

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/f2443476fd20fcec57704cee78ccc0b3fbf21691/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/2bc8dc3d87a98f43d3473aa9f56a7bee0f133af0
