package atf.governance.changes;

import atf.governance.evidence.CanonicalFiles;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

final class TestChangeRegister {
    private static final String FENCE = "\u0060\u0060\u0060";
    private static final Pattern BLOCK = Pattern.compile("(?ms)^" + FENCE + "yaml\\R(.*?)^" + FENCE + "[ \\t]*$");
    private static final Pattern CONTROL_KEY = Pattern.compile("(?m)^\\s*['\"]?testChanges['\"]?\\s*:");
    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory()
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION))
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final Set<String> FIELDS = Set.of("id", "status", "base", "expires", "reason",
            "proof", "paths", "allowDelete", "evidenceSha256");

    private TestChangeRegister() { }

    static List<TestChangeControl> read(Path root, Path feedback, Path baseline) throws IOException {
        var requests = new ArrayList<TestChangeControl>();
        try (var files = Files.walk(feedback)) {
            for (Path document : files.filter(path -> path.toString().endsWith(".md")).sorted().toList()) {
                checkOwned(root, document);
                requests.addAll(parse(Files.readString(document), relative(root, document), false));
            }
        }
        checkOwned(root, baseline);
        requests.addAll(parse(Files.readString(baseline), relative(root, baseline), true));
        var ids = new HashSet<String>();
        for (var request : requests) {
            if (!ids.add(request.id()))
                throw new IOException("TEST-CHANGE-ID: give each register control a unique ID: " + request.id());
        }
        return List.copyOf(requests);
    }

    static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }

    private static void checkOwned(Path root, Path file) throws IOException {
        if (!Files.isRegularFile(file) || !file.toRealPath().equals(file) || !file.startsWith(root))
            throw new IOException("TEST-CHANGE-DOC: restore the owned Markdown document " + file);
    }

    static List<TestChangeControl> parse(String markdown, String source, boolean baseline) throws IOException {
        var result = new ArrayList<TestChangeControl>();
        var matcher = BLOCK.matcher(markdown);
        while (matcher.find()) {
            String block = matcher.group(1);
            if (!CONTROL_KEY.matcher(block).find()) continue;
            try {
                JsonNode root = YAML.readTree(block);
                if (root == null || !root.isObject() || root.size() != 1 || !root.path("testChanges").isArray()
                        || root.path("testChanges").isEmpty())
                    throw new IllegalArgumentException("testChanges must be the sole key with a nonempty list");
                for (JsonNode row : root.path("testChanges")) result.add(request(row, source, baseline));
            } catch (IOException | IllegalArgumentException | DateTimeException invalid) {
                throw new IOException("TEST-CHANGE-SCHEMA " + source + ": " + invalid.getMessage(), invalid);
            }
        }
        if (CONTROL_KEY.matcher(BLOCK.matcher(markdown).replaceAll("")).find())
            throw new IOException("TEST-CHANGE-SCHEMA " + source + ": put testChanges in a closed yaml fence");
        return List.copyOf(result);
    }

    private static TestChangeControl request(JsonNode row, String source, boolean baseline) {
        if (!row.isObject()) throw new IllegalArgumentException("each request must be an object");
        row.fieldNames().forEachRemaining(field -> {
            if (!FIELDS.contains(field)) throw new IllegalArgumentException("unknown request field " + field);
        });
        String id = text(row, "id"), status = text(row, "status"), base = text(row, "base");
        if (!id.matches("[A-Z][A-Z0-9-]{3,79}")) throw new IllegalArgumentException("invalid id " + id);
        if (!Set.of("ACTIVE", "VERIFIED", "CLOSED", "DRAFT").contains(status)
                || (baseline && status.equals("ACTIVE")) || (!baseline && status.equals("VERIFIED")))
            throw new IllegalArgumentException("keep ACTIVE controls in owner feedback and VERIFIED controls in the baseline: " + id);
        if (!base.matches("[a-f0-9]{40}|[a-f0-9]{64}"))
            throw new IllegalArgumentException("use an immutable Git commit for " + id);
        String reason = text(row, "reason"), proof = text(row, "proof");
        if (reason.length() < 20) throw new IllegalArgumentException("explain the test change for " + id);
        if (proof.startsWith("node ") || proof.startsWith("python ")) {
            try {
                NativeChangeReports.selection(proof);
            } catch (IOException invalid) {
                throw new IllegalArgumentException(invalid.getMessage() + " for " + id, invalid);
            }
        } else if (!proof.matches("(?s)(mvn|dotnet test)\\s+.+")) {
            throw new IllegalArgumentException("name the native Maven, dotnet, node or pytest command for " + id);
        }
        var paths = new HashSet<String>();
        if (!row.path("paths").isArray() || row.path("paths").isEmpty())
            throw new IllegalArgumentException("declare exact paths for " + id);
        for (JsonNode entry : row.path("paths")) {
            String path = entry.isTextual() ? entry.textValue() : "";
            if (!exactPath(path) || !paths.add(path))
                throw new IllegalArgumentException("invalid or duplicate exact path for " + id + ": " + path);
        }
        var delete = row.path("allowDelete");
        if (!delete.isMissingNode() && !delete.isBoolean())
            throw new IllegalArgumentException("allowDelete must be boolean for " + id);
        String evidence = row.has("evidenceSha256") ? text(row, "evidenceSha256") : null;
        if (evidence != null && (!status.equals("VERIFIED") || !evidence.matches("[a-f0-9]{64}")))
            throw new IllegalArgumentException("use a SHA-256 receipt only on VERIFIED controls: " + id);
        return new TestChangeControl(id, status, base, LocalDate.parse(text(row, "expires")),
                reason, proof, paths, delete.asBoolean(false), source, evidence);
    }

    static boolean exactPath(String path) {
        return CanonicalFiles.validRelative(path) && !path.contains("*") && !path.contains("?")
                && !path.contains("[") && !path.contains("]") && !path.contains("\uFFFD")
                && path.equals(path.strip());
    }

    private static String text(JsonNode row, String name) {
        JsonNode node = row.path(name);
        if (!node.isTextual() || node.textValue().isBlank())
            throw new IllegalArgumentException("nonempty text field required: " + name);
        return node.textValue().strip();
    }
}
