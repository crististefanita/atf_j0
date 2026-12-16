# Shared library distribution

## At a glance

The inventory compares both published editions where available. It verifies the adjacent POM against the POM embedded in each binary and groups observations by immutable Maven coordinate. It covers the library directories and the dedicated governance-tool location used by Speech.

- [Inventory snapshot](verification.json)
- [Qualified Reporting publications](../reporting/README.md)
- [Library and consumer responsibilities](../../lib/README.md#consumer-guides)
- [Toolkits and source archives](supplementary.json)
- [Governance Kit provenance history](governance-provenance-history.json)

Historical entries retain their publication paths. The `snapshot` field identifies the Git revision and directory with the original packages.

<a id="tools-identity"></a>
## Governance Tools identity

The producer rebuild verifies the archive, loader, manifest and full executable entry list from the sealed source. The archived results also identify copies that differ under the same version and show their refusal against the producer pin.

[Qualification record](tools-identity.json) · [Native run and original artifacts](https://github.com/crististefanita/atf_j0/actions/runs/49657161753)

<a id="consumer-qualification"></a>
## Consumer qualification

These checks bind each consumer to the physical package it loaded. The original reports show the acceptance scope for that project.

| Qualified package | Integration | Consumer evidence |
|---|---|---|
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Direct JVM use | [ATF J1](https://github.com/crististefanita/atf_j1/blob/main/release/reporting-j35/README.md) · [Speech](https://github.com/crististefanita/atf_j3/actions/runs/49749952851) · [ATF J8](https://github.com/crististefanita/atf_j8/actions/runs/49746266900) · [Whist](https://github.com/crististefanita/whist/blob/main/release/reporting-j35/README.md) · [Rentz](https://github.com/crististefanita/rentz/actions/runs/49745123445) |
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | JVM reporting bridge | [C#](https://github.com/crististefanita/atf_CS/actions/runs/49744762278) · [TypeScript](https://github.com/crististefanita/atf_ts/actions/runs/49745164444) · [Python](https://github.com/crististefanita/atf_py/actions/runs/49745617486) |
| [Governance Kit 1.0.0-g20](../../lib/README.Governance.md#publication-evidence) | Java governance | [ATF J2](https://github.com/crististefanita/atf_j2/actions/runs/49746495700) · [Chess](https://github.com/crististefanita/chess/actions/runs/49741222612) |
