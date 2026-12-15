<a id="inline-evidence---auditable-composition-contract"></a>
<a id="dovezi-inline--contract-de-compoziție-auditabilă"></a>
# Inline evidence - Auditable composition contract

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

A single HTML can aggregate many tests; each invoicing keeps its own scenario, phases, comparisons and verdict. The reader must not open XML, JSON, properties or external logs to check the sentence.

| Boundary | Responsibility | Existing API |
|---|---|---|
| caller | capture and validate data, evaluate once | Immovable Reporting models |
| facts | context and complete status without invented verdict | Phase.observation, ReportField, Body(JSON/TEXT) |
| comparisons | Name / expected / actual / captured result | startAssertionStep or UiPhase.uiValidation |
| images | PNG original to correct checkpoint | ReportScreenshot and UI façade |
| timing | interval of execution separate from publication | ReportPhaseTiming, executionTiming |
| publication | Escaping, editorial, discrete and HTML autonomous | ExtentReportSession / HtmlReportSession |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":40,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Capture["CALLER<br/>capture + oracle"] -->|fix| Facts["Tipizate<br/>identity + values + verdict"]
    Facts -->|publishes| Ports["Reporting <br/>tabele + disclosure + PNG"]
    Ports -->|produces| Html["HTML autonom<br/>Tests · Fails · Overview"]
```

<details>
<summary><strong>Legend - ownership and completeness</strong></summary>

- The call holds the semantics of data and oracle; Reporting does not perform the transport, does not read XML and does not deduce the status of PNG.
- Neutral facts are observations INFO; comparisons contain the verdict of the original evaluation.
- The edges transfer data without revaluation or PASS scenarios created for transport only.
- HTML delivered keeps the information required for the decision; this profile does not require any supporting PNG / XML / JSON copies.

</details>

<a id="profiles-without-external-references"></a>
<a id="profilul-fără-referințe-externe"></a>
## Profiles without external references

| Profiling requirement | Composition |
|---|---|
| any dependence on files | artifacts = List.of (); extraction and projection are made at the caller |
| legible context | short fields for identity / provenance; semantic bodies for full status |
| standard assertions | table of four columns, collapsible; not Expected / Actual hidden only in a blob |
| preview | 240 remains the limit of short scalers and titles |
| complete body | the required value must fit in the declared body budget; the caller checks before declaring COMPLETE |
| without screen shot to component | legitimate; PNG is not invented for the appearance of E2E |
| E2E with PNG | original bytes, semantic title, invocation / phase / checkpoint original |

Artifact is still an optional reference for other consumers; Reporting does not read the file. The above profile is obtained through existing public models without a global switch that changes other reports.

- The public inspector shall qualify DOM in Extent, fallback and declared profile: Emended resources, resolvable internal references and unique canonical PNG targets.
- External operational evidence is denied, with owner / attribute / reference in diagnosis; text channels, XML / JSON escaped and documentation links remain valid.
- The inspection shall not access the network or delete the caller files; the interactive autonomy shall have distinct offline evidence.

<a id="reader-context-and-configurable-detail"></a>
<a id="contextul-cititorului-și-detalii-configurabile"></a>
## Reader context and configurable detail

The producer supplies the purpose, effective setup/inputs, independent expected values and evidence limits needed by a reader without repository access. Hashes belong to optional technical provenance; they establish byte identity, not business correctness. Renderer settings remain neutral: assertion preview and body display budgets are separate from consumer-owned game grouping or selection policies.

A summary profile must declare its scope and omissions. Display policy never changes the original evaluation, and missing mandatory evidence cannot be labeled COMPLETE audit acceptance. Large structures are grouped semantically before publication, with the caller retaining every comparison and input required by its claim.

<a id="text-and-full-values"></a>
<a id="text-și-valori-complete"></a>
## Text and full values

- JSON bodies keep typed values, order of lists and exact numbers; formatting is not oracle.
- TEXT bodies keep the original newline, CR / LF and the final whitespace after the editorial and limitation.
- PRE primitives share an owner in ReportEvidenceMarkup; the literal value does not become executable markup.
- A raw dump of a file does not replace semantic projection: before / input / after and the assumed comparisons shall be lawful.

The already low caller assertions cannot be reconstructed. 133 criterion for that boundary remains separate; the complete bodies do not close it by default.

## Full-image viewer target

The expanded image viewer must use the available browser viewport, with small bounded controls, while fitting the complete source image and preserving its aspect ratio. The default fit view has no clipped edges or image scroll; portrait/landscape margins are preferable to crop or stretch. Original-size inspection is an explicit mode and preserves the immutable source bytes.

Closing, Escape and fit/zoom transitions must preserve the active invocation, disclosure state, scroll position and keyboard focus. Browser/OS fullscreen is optional and requires an explicit user action; viewport fit must work without that permission or API. The viewer preserves this return context in both renderers; historical release artifacts remain dated witnesses.

<a id="permanent-acceptance"></a>
<a id="acceptanță-permanentă"></a>
## Permanent acceptance

| Test | Oracle |
|---|---|
| individual and combined | Conductions under the same title, identity and result PASS / FAIL captured |
| no-file | without href to files and without XML / JSON / properties; complete values in the original owner |
| negative | body moved to sibling, last row removed, FAIL converted, changing timing, PNG reassociated and link inserted are denied |
| browser | Enter / Space, closed neighbor, End up last scalar, narrow panel without overlap |
| distribution | Same source controls and physical JAR; consumer business has distinct acceptance |

The implementation of the samples is in [Reporting Tests](../../atf-reporting-tests/README.md).

<a id="composite-screenshot-evidence"></a>
## Composite screenshot evidence

A checkpoint retains the supplied action sequence, comparisons, observations and original capture under its own scenario, phase and ordinal. The caller owns capture and evaluation; Reporting owns faithful publication and navigation.

Use uiValidation for the observed checkpoint and its inline capture. The uiValidationAsMedia route remains available for visual evidence published as media.

| Boundary | Stable contract |
|---|---|
| Composition | Keep keyword, title, target, ordinal, ordered actions, comparisons and the corresponding PNG together |
| Comparisons | Retain name, expected, actual and the captured result; a summary cannot replace individual checks |
| Screenshot | Preserve complete original PNG bytes at the correct checkpoint; a file link or gallery-only image cannot establish ownership |
| Observation | Keep visual facts as INFO; explicit consumer WARNING and functional FAIL retain their separate meaning |
| Failure | Retain completed evidence and the original throwable when action, capture, publication or cleanup fails |
| Identity | Same-title owners remain distinct; invocation, checkpoint, comparison and capture are separate populations |
| Renderers | Extent/fallback preserve semantic inputs, order, result and capture identity |
| Library | Keep ADB, browser execution and application oracles outside the Reporting runtime; verify the physical JAR separately |

Web captures preserve context at the declared 70% zoom. Android captures cover the full display. Each consumer qualifies its capture on the relevant runtime.

<a id="observed-png-ownership"></a>
### Observed PNG ownership

~~~mermaid
flowchart LR
A["Scenario"] -->|contains| B["Phase"]
B["Phase"] -->|owns| C["Original validation"]
C["Original validation"] -->|identifies| D["Observed action"]
C["Original validation"] -->|owns| E["Original PNG"]
~~~

<details>
<summary><strong>Legend for observed PNG</strong></summary>

- The caller supplies the action ordinal, operation and target, the caption, and SHA-256 of the original bytes.
- The validation owns one OBSERVE row and one PNG link. An Extent reference may share the bytes with an identical PNG and keeps its local caption.

</details>

[Profile API](../../atf-reporting/README.md#inspecția-artifactului-cu-intenție-explicită) · [Permanent source and JAR probes](../../atf-reporting-tests/README.md#probe-inspector-timing-și-indicator-assertions)

<a id="composite-evidence-acceptance"></a>
## Composite evidence acceptance

| Neutral fixture | Required evidence | Independent negative |
|---|---|---|
| Functional checkpoint | two ordered actions, two distinct comparisons and exact PNG | reverse an ordinal or remove only the second comparison |
| Negative result | captured FAIL with expected/actual and its screenshot | replace only that result with PASS |
| Observation | factual visual state, original capture and explicit warning when supplied | move the observation to a same-title sibling |
| Intermediate failure | completed actions, available capture and original throwable | fail publication/close and retain the business cause |
| Multiple owners | matching captions with distinct phases/results and stable Tests/Fails/Overview identity | change only ordering or ownership |
| Physical JAR | declared pair and assets, with no producer source on the consumer runtime classpath | remove an asset or introduce shadow source |

A marker found in script/CSS or a neighboring owner cannot satisfy the oracle. [Reporting Tests](../../atf-reporting-tests/README.md#reporting-evidence-ownership-probes) owns the source and JAR probes. [Open Android publication cases](../feedback/reporting/ATF_Reporting_Tests_Feedback.md#android-observation-routes)

<a id="setup-media-only"></a>
### PNG-only setup evidence

A consumer can publish one explicit PNG as the sole evidence of a `SETUP` checkpoint. With a profile that includes the capture, both renderers associate the original bytes with the checkpoint and retain the caller verdict.

A capture opens in the keyboard-accessible viewer and returns focus to its original link. Device capture and device acceptance belong to the consumer.
