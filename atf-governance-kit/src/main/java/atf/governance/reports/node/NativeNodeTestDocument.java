package atf.governance.reports.node;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Original flat test outcomes and the stamp projected by the published node:test reporter. */
public record NativeNodeTestDocument(String file, String stamp, boolean success, List<Case> cases) {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public NativeNodeTestDocument {
        cases = List.copyOf(cases);
    }

    public record Case(String file, String name, String outcome, String message) { }

    public static NativeNodeTestDocument read(byte[] bytes) throws IOException {
        JsonNode report;
        try {
            report = JSON.readTree(bytes);
        } catch (IOException malformed) {
            throw new IOException("TEST-PROOF-NODE: restore the original JSON from the published node:test reporter", malformed);
        }
        if (report == null || !report.isObject() || !text(report, "schema").equals("atf-node-test/1"))
            throw new IOException("TEST-PROOF-NODE: use the published node:test reporter schema");
        JsonNode stamps = report.path("stamps");
        if (!stamps.isArray() || stamps.size() != 1)
            throw new IOException("TEST-PROOF-STAMP: preserve one matching node:test output stamp from the selected file");

        JsonNode cases = report.path("cases");
        JsonNode summary = report.path("summary");
        JsonNode counts = summary.path("counts");
        boolean success = summary.path("success").booleanValue();
        if (!cases.isArray() || cases.isEmpty() || !summary.path("success").isBoolean()
                || !count(counts, "tests", cases.size()) || !count(counts, "topLevel", cases.size())
                || !count(counts, "passed", success ? cases.size() : 0)
                || !count(counts, "failed", success ? 0 : cases.size())
                || !count(counts, "suites", 0) || !count(counts, "skipped", 0)
                || !count(counts, "todo", 0) || !count(counts, "cancelled", 0))
            throw new IOException("TEST-PROOF-NODE: retain complete flat native outcomes and matching node:test counters");

        var outcomes = new ArrayList<Case>();
        for (JsonNode item : cases) {
            outcomes.add(new Case(text(item, "file"), text(item, "name"), text(item, "outcome"), text(item, "message")));
        }
        return new NativeNodeTestDocument(text(stamps.get(0), "file"), text(stamps.get(0), "stamp"), success, outcomes);
    }

    private static boolean count(JsonNode counters, String field, int expected) {
        JsonNode value = counters.path(field);
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() == expected;
    }

    private static String text(JsonNode object, String field) {
        return object.path(field).isTextual() ? object.path(field).textValue() : "";
    }
}
