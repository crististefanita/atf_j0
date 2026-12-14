<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
# Reporting public API compatibility

## At a glance

| Check | Evidence |
|---|---|
| Source | The native tests bind the signature manifest to the library and check the capability matrix against Extent and fallback HTML. |
| Physical JAR/POM pairs | The previous client runs unchanged on the candidate. The same source recompiles and runs against the candidate in a separate classpath. The capability probes also run on the physical candidate. |
| Controlled changes | A removed supported overload is refused. Replacing an unlisted renderer symbol leaves the guard and customer flow green. A missing required screenshot is refused even when the adapter declares support. |

[Verification record](verification.json) identifies the two package pairs, native reports, external client HTML and controlled changes. [Public API contract](../../atf-reporting/README.md#supported-public-api) defines the supported boundary.
