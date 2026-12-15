# Setup PNG as the only evidence

## At a glance

A supplied PNG stays under its setup checkpoint in Extent and fallback. The probe covers individual checkpoints and unified flow using a synthetic capture.

| Evidence | How to read it |
|---|---|
| [Report samples](samples.zip) | Open a report and go to Tests. Expand the setup checkpoint, open the PNG with Enter and press Escape to return. |
| [Verification receipt](verification.json) | Source and package identities, native cases and fingerprints for the report samples. |
| [Qualified Reporting pair](../reporting/1.0.0-j35/README.md) | Reproducible package, runtime checks and compatibility. |

Each matrix checks matching bytes, masking of a synthetic value in the caption, the original verdict and focus return. The oracle rejects a different caption or a substituted PNG.

[Setup media contract](../../docs/reporting/ATF_Inline_Audit_Contract.md#setup-media-only)
