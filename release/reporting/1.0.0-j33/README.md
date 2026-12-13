# Reporting 1.0.0-j33

## At a glance

| Artifact | Purpose |
|---|---|
| [JAR](atf-reporting-1.0.0-j33.jar) · [POM](atf-reporting-1.0.0-j33.pom) | Qualified thin Maven pair |
| [Receipt](receipt.json) · [Qualification](qualification.json) · [Native results](native.json) | Pinned source, two clean builds, runtime matrix, dependency hashes and named Surefire results |
| [Synthetic reports](samples.zip) | Extent and fallback produced by the previous binary client on the new JAR |

| Route | Observed toolchain | What it verifies |
|---|---|---|
| Producer and repeat | Temurin 21.0.12.1+1 · Maven 3.10.0 · Windows x64 | Identical ZIP source, JAR and POM bytes from two isolated builds. Native tests run on the repeat. |
| Independent Maven consumers | Temurin 21.0.12.1+1 and Microsoft OpenJDK 21.0.13.1+2 · Windows x64 | Same installed JAR/POM, transitive dependency fingerprints, API manifest and Extent/fallback capabilities |
| External client | Temurin 21.0.12.1+1 | Maven resolves the published POM. All 399 previous API entries are retained. The existing bytecode and the recompiled client both publish. |
| J1 | Temurin 21.0.12.1+1 | Local Shop and AutoEx report checks use the staged JAR/POM selected through the Maven version property. |

[Reporting source][reporting-source] · [J1 source][j1-source] · [Scenario duration evidence](../../reporting-scenario-duration/README.md)

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/830513c9bf08bac750efe38514d4fd777d1912aa/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/45da2f374b67aca4f5d742692ab312fa2e8204d2
