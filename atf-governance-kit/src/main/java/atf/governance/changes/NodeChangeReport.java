package atf.governance.changes;

import atf.governance.evidence.CanonicalFiles;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

final class NodeChangeReport {
    private static final String NAME = "[A-Za-z0-9][A-Za-z0-9 _-]{0,159}";
    private static final Pattern COMMAND = Pattern.compile(
            "node --test --test-name-pattern=\"\\^(" + NAME + ")\\$\" "
                    + "([A-Za-z0-9_./-]+\\.(?:[cm]?js))");
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private NodeChangeReport() { }

    static NativeChangeReports.Selection selection(String proof) throws IOException {
        var match = COMMAND.matcher(proof);
        if (!match.matches())
            throw new IOException("TEST-PROOF-SELECTION: use node --test with an anchored literal selector and one exact JavaScript file");
        String pattern = match.group(1);
        String file = match.group(2);
        if (file.startsWith("-") || !CanonicalFiles.validRelative(file))
            throw new IOException("TEST-PROOF-SELECTION: declare one literal test and a canonical project-relative JavaScript file");
        return new NativeChangeReports.Selection(NativeChangeReports.Runner.NODE, file, Set.of(file + "#" + pattern));
    }

    static NativeChangeReports.NativeResult read(NativeChangeReports.Selection selection, byte[] bytes, String stamp,
            NativeChangeReports.Rejection rejection) throws IOException {
        JsonNode report;
        try {
            report = JSON.readTree(bytes);
        } catch (IOException malformed) {
            throw new IOException("TEST-PROOF-NODE: restore the original JSON from the published node:test reporter", malformed);
        }
        if (report == null || !report.isObject() || !text(report, "schema").equals("atf-node-test/1"))
            throw new IOException("TEST-PROOF-NODE: use the published node:test reporter schema");
        JsonNode stamps = report.path("stamps");
        if (!stamps.isArray() || stamps.size() != 1
                || !text(stamps.get(0), "file").equals(selection.declared())
                || !text(stamps.get(0), "stamp").equals(stamp))
            throw new IOException("TEST-PROOF-STAMP: preserve one matching node:test output stamp from the selected file");

        boolean passing = rejection == null;
        JsonNode cases = report.path("cases");
        JsonNode summary = report.path("summary");
        JsonNode counts = summary.path("counts");
        if (!cases.isArray() || cases.isEmpty() || !summary.path("success").isBoolean()
                || summary.path("success").booleanValue() != passing
                || !count(counts, "tests", cases.size()) || !count(counts, "topLevel", cases.size())
                || !count(counts, "passed", passing ? cases.size() : 0)
                || !count(counts, "failed", passing ? 0 : cases.size())
                || !count(counts, "suites", 0) || !count(counts, "skipped", 0)
                || !count(counts, "todo", 0) || !count(counts, "cancelled", 0))
            throw new IOException("TEST-PROOF-NODE: retain complete flat native outcomes and matching node:test counters");

        var identities = new HashSet<String>();
        for (JsonNode item : cases) {
            String file = text(item, "file");
            String id = file + "#" + text(item, "name");
            if (!file.equals(selection.declared()) || !selection.required().contains(id) || !identities.add(id))
                throw new IOException("TEST-PROOF-SELECTION: preserve the selected native file and distinct case identity");
            if (!NativeChangeReports.qualifies(text(item, "outcome"), text(item, "message"), rejection))
                throw new IOException("TEST-PROOF-OUTCOME: archive a failed node:test case for the controlled rejection");
        }
        return new NativeChangeReports.NativeResult(identities, Set.of());
    }

    private static boolean count(JsonNode counters, String field, int expected) {
        JsonNode value = counters.path(field);
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() == expected;
    }

    private static String text(JsonNode object, String field) {
        return object.path(field).isTextual() ? object.path(field).textValue() : "";
    }
}
