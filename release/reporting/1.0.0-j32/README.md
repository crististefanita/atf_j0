# Reporting 1.0.0-j32

## At a glance

| Artifact | Purpose |
|---|---|
| [JAR](atf-reporting-1.0.0-j32.jar) · [POM](atf-reporting-1.0.0-j32.pom) | Standalone Maven pair verified on J1 |
| [Receipt](receipt.json) · [Native results](native.json) | Pinned source, package identities, named executions and original Surefire fingerprints |
| [Synthetic reports](samples.zip) | Extent and fallback samples from the physical J0 run |

The producer built the same bytes twice from the pinned Reporting tree on Java 21. The publication changes the POM version and uses the Windows checkout line endings recorded in the receipt. J1 runs the selected Shop, AutoEx and distribution checks on the same pair.

Open a sample in Fails and follow the last link to Tests. Browser Back returns focus to that link.

[Pinned Reporting source][reporting-source] · [Tested J1 revision][j1-source]

[reporting-source]: https://github.com/crististefanita/atf_j0/tree/f2443476fd20fcec57704cee78ccc0b3fbf21691/atf-reporting
[j1-source]: https://github.com/crististefanita/atf_j1/commit/2bc8dc3d87a98f43d3473aa9f56a7bee0f133af0
