# Distribuția bibliotecilor comune

## Pe scurt

Inventarul compară edițiile publicate acolo unde ambele sunt disponibile. Verifică fiecare POM alăturat față de POM-ul încorporat în binar și grupează observațiile după coordonata Maven imuabilă. Acoperă directoarele de biblioteci și locația separată folosită de Speech pentru guvernanță.

- [Inventarul la reviziile verificate](verification.json)
- [Publicațiile Reporting calificate](../reporting/README.md)
- [Responsabilitățile bibliotecii și consumatorului](../../lib/README.md#consumer-guides)
- [Toolkituri și arhive de surse](supplementary.json)
- [Istoricul provenienței Governance Kit](governance-provenance-history.json)

Intrările istorice păstrează căile folosite la publicare. Câmpul `snapshot` indică revizia Git și directorul cu pachetele originale.

<a id="tools-identity"></a>
## Identitatea Governance Tools

Reconstruirea din sursa sigilată verifică arhiva, loaderul, manifestul și lista completă a punctelor de intrare. Dovezile identifică variantele cu aceeași versiune și alți octeți și consemnează refuzul lor față de selecția producătorului.

[Dovada calificării](tools-identity.json) · [Rularea nativă și artefactele originale](https://github.com/crististefanita/atf_j0/actions/runs/49657161753)

<a id="consumer-qualification"></a>
## Calificarea la consumatori

Aceste probe leagă fiecare consumator de pachetul fizic încărcat. Rapoartele originale arată domeniul acceptării în proiect.

| Pachet calificat | Integrare | Dovezi la consumatori |
|---|---|---|
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Consum JVM direct | [ATF J1](https://github.com/crististefanita/atf_j1/blob/main_RO/release/reporting-j35/README.md) · [Speech](https://github.com/crististefanita/atf_j3/actions/runs/49749952851) · [ATF J8](https://github.com/crististefanita/atf_j8/actions/runs/49746266900) · [Whist](https://github.com/crististefanita/whist/blob/main_RO/release/reporting-j35/README.md) · [Rentz](https://github.com/crististefanita/rentz/actions/runs/49745123445) |
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Punte JVM de raportare | [C#](https://github.com/crististefanita/atf_CS/actions/runs/49744762278) · [TypeScript](https://github.com/crististefanita/atf_ts/actions/runs/49745164444) · [Python](https://github.com/crististefanita/atf_py/actions/runs/49745617486) |
| [Governance Kit 1.0.0-g20](../../lib/README.Governance.md#publication-evidence) | Guvernanță Java | [ATF J2](https://github.com/crististefanita/atf_j2/actions/runs/49746495700) · [Chess](https://github.com/crististefanita/chess/actions/runs/49741222612) |
