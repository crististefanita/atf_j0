package atf.reporting.artifact;

import atf.reporting.artifact.resources.ReportArtifactResources;
import atf.reporting.model.ReportScreenshot;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.jsoup.nodes.Element;

import static atf.reporting.artifact.ReportArtifactProfile.visibleLabel;
import static atf.reporting.artifact.ReportProfileDocument.literalText;

/** Row/cardinality and containment checks; a sibling or script cannot satisfy another owner's inventory. */
final class ReportProfileEvidenceChecks {
    private ReportProfileEvidenceChecks() { }

    static void evaluate(ReportProfileDocument document, Element owner, ReportArtifactProfile.Evidence expected,
                         String prefix, Map<String, Boolean> checks, Map<String, String> owners) {
        checks.put(prefix + " identity", owner != null && document.title(owner).equals(visibleLabel(expected.title())));
        if (expected instanceof ReportArtifactProfile.Assertions assertions) {
            assertions(document, owner, assertions, prefix, checks);
        } else if (expected instanceof ReportArtifactProfile.HttpExchange exchange) {
            checks.put(prefix + " verdict", owner != null && document.status(owner).equals(ReportProfileContractChecks.status(exchange.status())));
            checks.put(prefix + " request", !exchange.requestRequired() || owner != null
                    && !document.owned(owner, document.fallback ? ".request-details-content" : ".helm-request-details-content").isEmpty());
            checks.put(prefix + " response", !exchange.responseRequired() || owner != null
                    && !document.owned(owner, document.fallback ? ".response-details-content" : ".helm-response-details-content").isEmpty());
            var summaries = owner == null ? List.<Element>of() : document.owned(owner, ".helm-scroll-block-title");
            for (int i = 0; i < exchange.bodyLabels().size(); i++) {
                String label = visibleLabel(exchange.bodyLabels().get(i));
                checks.put(prefix + " body[" + i + "]", summaries.stream().anyMatch(e -> literalText(e).equals(label)));
            }
            var validations = owner == null ? List.<Element>of() : document.validations(owner);
            checks.put(prefix + " validations", validations.size() == exchange.validations().size());
            for (int i = 0; i < exchange.validations().size(); i++) {
                var validation = i < validations.size() ? validations.get(i) : null;
                evaluate(document, validation, exchange.validations().get(i), prefix + "/validation[" + i + "]", checks, owners);
            }
        } else if (expected instanceof ReportArtifactProfile.Observation observation) {
            var tables = owner == null ? List.<Element>of() : document.owned(owner, "table.helm-evidence-table");
            var fields = tables.stream().flatMap(t -> t.select("tbody > tr").stream()).map(e -> literalText(e.selectFirst("td"))).toList();
            var expectedFields = observation.fieldNames().stream().map(v -> visibleLabel(v.toUpperCase(java.util.Locale.ROOT))).toList();
            checks.put(prefix + " fields", fields.equals(expectedFields));
            var summaries = owner == null ? List.<Element>of() : document.owned(owner, "details.atf-observation-evidence > summary");
            var bodies = summaries.stream().skip(1).map(ReportProfileDocument::disclosureTitle).toList();
            checks.put(prefix + " bodies", bodies.equals(observation.bodyLabels().stream().map(ReportArtifactProfile::visibleLabel).toList()));
        } else if (expected instanceof ReportArtifactProfile.UiObservation observation) {
            uiObservation(document, owner, observation, prefix, checks, owners);
        }
    }

    private static void uiObservation(ReportProfileDocument document, Element checkpoint, ReportArtifactProfile.UiObservation expected,
                                      String prefix, Map<String, Boolean> checks, Map<String, String> owners) {
        String status = ReportProfileContractChecks.status(expected.status());
        checks.put(prefix + " verdict", checkpoint != null && document.status(checkpoint).equals(status));
        var validations = checkpoint == null ? List.<Element>of() : document.validations(checkpoint);
        checks.put(prefix + " validations", validations.size() == 1);
        var validation = validations.size() == 1 ? validations.getFirst() : null;
        String owner = prefix + "/validation[0]";
        checks.put(owner + " identity", validation != null && document.title(validation).equals(visibleLabel(expected.validationTitle())));
        if (expected.comparisons().isEmpty()) {
            checks.put(owner + " verdict", validation != null && document.status(validation).equals(status));
            checks.put(owner + " assertion rows", validation != null
                    && document.owned(validation, "table.assertions,table.helm-validation-table").isEmpty());
        } else {
            assertions(document, validation, new ReportArtifactProfile.Assertions(
                    expected.validationTitle(), expected.comparisons(), expected.status()), owner, checks);
        }

        var screenshot = expected.screenshot();
        String action = owner + "/observation[" + screenshot.sequence() + "]";
        var rows = validation == null ? List.<Element>of()
                : document.owned(validation, "details.atf-ui-observations table.atf-ui-observation-table > tbody > tr");
        var cells = rows.size() == 1 ? rows.getFirst().children() : List.<Element>of();
        boolean matches = cells.size() == 5 && literalText(cells.getFirst().selectFirst("> .atf-ui-action-number"))
                .equals("#" + screenshot.sequence())
                && literalText(cells.getFirst().selectFirst("> .atf-ui-action-operation")).equals(visibleLabel(screenshot.operation()))
                && literalText(cells.get(1)).equals(visibleLabel(screenshot.target()));
        checks.put(action + " identity", matches);
        var anchors = validation == null ? List.<Element>of() : document.owned(validation,
                "a.atf-ui-action-screenshot-link,a[data-atf-screenshot],a[data-atf-screenshot-ref]");
        var anchor = anchors.size() == 1 ? anchors.getFirst() : null;
        checks.put(action + " screenshot link", anchor != null && !anchor.hasAttr("hidden"));
        checks.put(action + " screenshot caption", anchor != null
                && visibleLabel(anchor.attr("aria-label")).equals("Open " + visibleLabel(screenshot.caption())));
        String png = anchor == null ? "" : ReportArtifactResources.inlineScreenshotPayload(anchor);
        String digestCheck = action + " PNG SHA-256 " + screenshot.pngSha256();
        checks.put(digestCheck, ReportScreenshot.hasPngSignature(png)
                && java.util.HexFormat.of().formatHex(sha256(Base64.getDecoder().decode(png.trim()))).equals(screenshot.pngSha256()));
        for (String check : List.of(action + " identity", action + " screenshot link", action + " screenshot caption", digestCheck)) {
            owners.put(check, owner);
        }
    }

    private static byte[] sha256(byte[] bytes) {
        try {
            return java.security.MessageDigest.getInstance("SHA-256").digest(bytes);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 must be available", impossible);
        }
    }

    private static void assertions(ReportProfileDocument document, Element owner, ReportArtifactProfile.Assertions expected,
                                   String prefix, Map<String, Boolean> checks) {
        var tables = owner == null ? List.<Element>of() : document.owned(owner, document.fallback ? "table.assertions" : "table.helm-validation-table");
        checks.put(prefix + " verdict", owner != null && document.status(owner).equals(ReportProfileContractChecks.status(expected.status())));
        checks.put(prefix + " assertion table", tables.size() == 1);
        var table = tables.size() == 1 ? tables.getFirst() : null;
        var headers = table == null ? List.<String>of() : table.select("thead > tr > th").eachText();
        checks.put(prefix + " assertion columns", headers.equals(List.of("ASSERTION", "EXPECTED", "ACTUAL", "RESULT")));
        var rows = table == null ? List.<Element>of() : table.select("tbody > tr").stream().toList();
        checks.put(prefix + " assertion rows", rows.size() == expected.comparisons().size());
        for (int i = 0; i < expected.comparisons().size(); i++) {
            var cells = i < rows.size() ? rows.get(i).children().stream().filter(e -> e.tagName().equals("td")).toList() : List.<Element>of();
            var comparison = expected.comparisons().get(i);
            checks.put(prefix + "/row[" + i + "] identity", cells.size() == 4 && literalText(cells.getFirst()).equals(visibleLabel(comparison.name())));
            checks.put(prefix + "/row[" + i + "] verdict", cells.size() == 4 && cells.get(3).text().equals(
                    document.fallback ? comparison.status().displayLabel() : comparison.status().marker()));
        }
    }
}
