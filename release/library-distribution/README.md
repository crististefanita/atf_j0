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

[Dovada calificării cu ID-urile rulării native și ale artefactelor originale](tools-identity.json)

<a id="consumer-qualification"></a>
## Calificarea la consumatori

Aceste probe leagă fiecare consumator de pachetul fizic încărcat. Rapoartele originale arată domeniul acceptării în proiect. [Indexul rulărilor](consumer-runs.json) indică depozitul GitHub și ID-ul fiecărui raport Actions.

| Pachet calificat | Integrare | Dovezi la consumatori |
|---|---|---|
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Consum JVM direct | [ATF J1](https://github.com/crististefanita/atf_j1/blob/main_RO/release/reporting-j35/README.md) · Speech · ATF J8 · [Whist](https://github.com/crististefanita/whist/blob/main_RO/artifacts/qualification/reporting-j35/README.md) · Rentz |
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Punte JVM de raportare | C# · TypeScript · Python |
| [Governance Kit 1.0.0-g20](../../lib/README.Governance.md#publication-evidence) | Guvernanță Java | ATF J2 · Chess |
