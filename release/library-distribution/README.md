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

[Qualification record with native run and original artifact IDs](tools-identity.json)

<a id="consumer-qualification"></a>
## Consumer qualification

These checks bind each consumer to the physical package it loaded. The original reports show the acceptance scope for that project. The [run index](consumer-runs.json) gives the GitHub repository and run ID for each Actions report.

| Qualified package | Integration | Consumer evidence |
|---|---|---|
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | Direct JVM use | [ATF J1](https://github.com/crististefanita/atf_j1/blob/main/release/reporting-j35/README.md) · Speech · ATF J8 · [Whist](https://github.com/crististefanita/whist/blob/main/artifacts/qualification/reporting-j35/README.md) · Rentz |
| [Reporting 1.0.0-j35](../reporting/1.0.0-j35/README.md) | JVM reporting bridge | C# · TypeScript · Python |
| [Governance Kit 1.0.0-g20](../../lib/README.Governance.md#publication-evidence) | Java governance | ATF J2 · Chess |
