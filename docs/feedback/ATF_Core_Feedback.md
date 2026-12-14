<a id="core---contracts-and-maintenance-routes"></a>
<a id="core--contracte-și-trasee-de-mentenanță"></a>
# Core — feedback and contracts

<a id="at-a-glance"></a>
<a id="pe-scurt"></a>
## At a glance

The [Core guide](../../atf-core/README.md) owns transport execution, cancellation, redaction and file publication. The [consumer guide](../architecture/ATF_Core_Consumer.md) owns package adoption.

<a id="core-urlconnection-cancel-126--body-subscription-and-dispatch-ownership"></a>
<a id="core-console-redaction-124--sanitize-every-emitted-console-channel"></a>
<a id="core-transport-cancel-125--retain-ownership-of-the-upstream-http-future"></a>
<a id="contracts-held-at-the-owner"></a>
<a id="contracte-păstrate-la-owner"></a>
[Transport and console contract](../../atf-core/README.md#proiecția-console-și-anularea-transportului) · [URLConnection cancellation probe](../../atf-core/src/test/java/atf/core/http/transport/UrlConnectionCancellationTest.java)

<a id="where-the-following-gap-is-recorded"></a>
<a id="unde-se-înregistrează-următoarea-lacună"></a>
## New findings

Record the affected transport, the trigger, observed result and a minimal negative probe here. Follow the [feedback standard](../practices/README_Atf_DocumentationBestPractices.md#feedback-without-noise).
