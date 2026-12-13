# External observation ownership

## At a glance

The probe checks the same neutral observation on J0 source and the physical J0 candidate. It then opens a retained Shop report using the Reporting JAR selected by J1.

| Evidence | What it binds |
|---|---|
| [Verification receipt](verification.json) | Native test verdicts, the candidate and distributed JAR/POM identities, and the Shop report fingerprint |
| [Probe selection](../../atf-reporting-tests/README.md#disclosure-and-binary-compatibility-regressions) | Owner, scenario, phase, observation and expected field |

The neutral case rejects relocation and removal of the observation. The Shop report is retained with the original consumer evidence.