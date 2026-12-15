# Reporting distribution

## At a glance

- [Current Reporting dossier](1.0.0-j35/README.md)
- [Reporting 1.0.0-j34](1.0.0-j34/README.md)
- [Reporting 1.0.0-j33](1.0.0-j33/README.md)
- [Reporting 1.0.0-j32](1.0.0-j32/README.md)
- [Earlier J0 qualification](../reporting-failure-audit/README.md)

The [release index](index.json) binds each version to its receipt. Validate the catalog from a J0 checkout with the pinned source in Git.

```powershell
pwsh -NoProfile -File atf-tests/tools/reporting-release.ps1
```

<a id="reproduce"></a>
<a id="reproducere"></a>
## Reproduce the qualification

- Use fresh directories outside the live checkout. Set `JAVA_HOME` and `PATH` for each JDK.
- Prepare the dependency and plugin cache for offline Maven. Supply `-MavenCache` for a custom cache location.

| Step | Operator | Evidence |
|---|---|---|
| Build twice on Temurin | [`reporting-build.ps1`](../../atf-tests/tools/reporting-build.ps1) · source revision, version and scratch directory | Two clean trees and one byte-matched JAR/POM |
| Consume the pair | [`reporting-consumer.ps1`](../../atf-tests/tools/reporting-consumer.ps1) · build and scratch directories, routes `physical`, `physical-microsoft` and `j1` | Native cases, toolchain and dependency identities. The `j1` route also takes the J1 repository and revision. |
| Replay the previous client | [`reporting-api-compatibility.ps1`](../../atf-tests/tools/reporting-api-compatibility.ps1) · `-RecordQualification`, both pairs and the repeat build's `atf-reporting/target` | API compatibility and Extent/fallback samples |
| Seal and validate | [`reporting-seal.ps1`](../../atf-tests/tools/reporting-seal.ps1) in a staging catalog, add the two edition pages, then run [the verifier and its controls](../../atf-tests/tools/reporting-release.tests.ps1) | Receipt, portable dossier and rejection of changed identities |
