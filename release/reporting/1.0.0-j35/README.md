# Reporting 1.0.0-j35

## At a glance

This release publishes an explicit PNG attached to a setup checkpoint even when the checkpoint carries no actions or comparisons.

| Artifact | Purpose |
|---|---|
| [JAR](atf-reporting-1.0.0-j35.jar) · [POM](atf-reporting-1.0.0-j35.pom) | Qualified Maven pair |
| [Receipt](receipt.json) · [Qualification](qualification.json) · [Native results](native.json) | Source identity, reproducible build and runtime matrix |
| [Compatibility reports](samples.zip) · [Setup capture evidence](../../reporting-setup-media/README.md) | Original HTML artifacts and the targeted renderer matrix |

Temurin and Microsoft JDK 21 consumed the physical pair. J1 verified Shop and AutoEx, and the previous binary client ran unchanged.

[Reporting source][reporting-source] · [J1 source][j1-source]

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/1a755c8537723311c49f379cf8f6fa44a4b72b0b/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/a5bab06eb327499b69b84aafe73dae35057cb267
