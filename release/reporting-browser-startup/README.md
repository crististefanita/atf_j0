<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
# Cold browser qualification

## At a glance

| Route | What ran |
|---|---|
| Reactor classes | One SDK smoke check and eight artifact profiles. |
| Published Reporting JAR | The same nine checks with the released JAR and POM verified byte for byte. |

Both routes passed. The profiles cover Extent and fallback, individual and aggregate reports, and assertion or observation evidence with HTTP cases. Each test started a fresh worker under the existing 30 s setup, 60 s verification and 5 s cleanup limits.

The [verification record](verification.json) binds the case names, original Surefire fingerprints, smoke phase timings and published package. The [test guide](../../atf-reporting-tests/README.md#browser-setup-and-terminal-verdict) describes preparation and worker ownership.
