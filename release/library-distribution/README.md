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
