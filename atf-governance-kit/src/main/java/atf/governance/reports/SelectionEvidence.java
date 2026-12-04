package atf.governance.reports;

import atf.governance.evidence.CanonicalFiles;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Pattern;

/** Reconciles a selected Surefire execution and the original files collected by its publisher. */
public final class SelectionEvidence {
    public static final String RUN_PROPERTY = "atf.evidence.runId";
    public static final String SOURCE_PROPERTY = "atf.evidence.source";
    private static final String SELECTOR_PROPERTY = "test";

    public record Selection(String runId, String source, String module, String selector, int exitCode) {
        public Selection {
            if (runId == null || !UUID.fromString(runId).toString().equals(runId)
                    || source == null || !source.matches("[a-f0-9]{40}|[a-f0-9]{64}")
                    || !CanonicalFiles.validRelative(module)
                    || selector == null || !selector.matches("[A-Za-z_$][A-Za-z0-9_$.]*(#[A-Za-z_$][A-Za-z0-9_$]*)?")
                    || exitCode < 0) throw new IllegalArgumentException("GOV-SELECTION: invalid execution identity");
        }
    }

    public record Artifact(String path, long bytes, String sha256) { }
    public record ResultCase(String identity, String outcome) { }

    public record Receipt(Selection selection, Artifact launchLog, List<Artifact> junit,
                          List<Artifact> extent, List<ResultCase> invocations) {
        public Receipt {
            junit = List.copyOf(junit);
            extent = List.copyOf(extent);
            invocations = List.copyOf(invocations);
        }

        public boolean passed() {
            return selection.exitCode() == 0 && !invocations.isEmpty()
                    && invocations.stream().allMatch(item -> item.outcome().equals("pass"));
        }
    }

    private SelectionEvidence() { }

    /**
     * The caller owns the selection and must collect the Extent paths from that run's publication events.
     * The library verifies the native run stamps and seals the original bytes, preserving failing outcomes.
     */
    public static Receipt bind(Path root, Selection selection, String launchLog, List<String> junit, List<String> extent)
            throws IOException {
        var unique = new HashSet<String>();
        Artifact log = file(root, launchLog, ".log", unique);
        String output = Files.readString(CanonicalFiles.resolve(root, launchLog));
        require(output.lines().findFirst().orElse("").equals("ATF evidence launch " + selection.runId()),
                "GOV-EVIDENCE-LOG: launch identity differs");
        var xmlArtifacts = new ArrayList<Artifact>();
        var reportArtifacts = new ArrayList<Artifact>();
        Map<String, ResultCase> invocations = new TreeMap<>();
        require(!junit.isEmpty() && !extent.isEmpty(), "GOV-EVIDENCE-EMPTY: original JUnit and Extent files are required");
        for (String relative : junit.stream().sorted().toList()) {
            Artifact xml = file(root, relative, ".xml", unique);
            byte[] original = Files.readAllBytes(CanonicalFiles.resolve(root, relative));
            require(original.length == xml.bytes() && digest(original).equals(xml.sha256()), "GOV-EVIDENCE-DRIFT: " + relative);
            NativeTestDocument report = NativeTestDocument.read(original);
            requireProperty(report, RUN_PROPERTY, selection.runId());
            requireProperty(report, SOURCE_PROPERTY, selection.source());
            requireProperty(report, SELECTOR_PROPERTY, selection.selector());
            xmlArtifacts.add(xml);
            for (var item : report.cases()) {
                String identity = item.className() + "#" + item.name();
                require(invocations.putIfAbsent(identity, new ResultCase(identity, item.outcome())) == null,
                        "GOV-EVIDENCE-DUPLICATE-CASE: " + identity);
            }
        }
        for (String relative : extent.stream().sorted().toList()) {
            Artifact report = file(root, relative, ".html", unique);
            String name = Path.of(relative).getFileName().toString();
            require(Pattern.compile("(?m)^\\s*Extent report: [^\\r\\n]*[/\\\\]" + Pattern.quote(name) + "\\s*$").matcher(output).find(),
                    "GOV-EVIDENCE-PUBLICATION: " + relative);
            try (var html = Files.newInputStream(CanonicalFiles.resolve(root, relative))) {
                String header = new String(html.readNBytes(262144), StandardCharsets.UTF_8);
                require(header.contains("data-atf-inline=\"spark-style.css\""), "GOV-EVIDENCE-EXTENT: " + relative);
            }
            reportArtifacts.add(report);
        }
        require(!invocations.isEmpty(), "GOV-EVIDENCE-EMPTY: no executed or skipped JUnit invocations");
        return new Receipt(selection, log, xmlArtifacts, reportArtifacts, List.copyOf(invocations.values()));
    }

    public static void verify(Path root, Receipt expected) throws IOException {
        var observed = bind(root, expected.selection(), expected.launchLog().path(),
                expected.junit().stream().map(Artifact::path).toList(), expected.extent().stream().map(Artifact::path).toList());
        require(observed.equals(expected), "GOV-EVIDENCE-DRIFT: artifact bytes or execution identity differ from the receipt");
    }

    private static Artifact file(Path root, String relative, String suffix, HashSet<String> unique) throws IOException {
        Path path = CanonicalFiles.resolve(root, relative);
        require(path.equals(path.toRealPath()) && relative.endsWith(suffix)
                        && unique.add(relative.toLowerCase(java.util.Locale.ROOT)), "GOV-EVIDENCE-FILE: " + relative);
        long bytes = Files.size(path);
        require(bytes > 0, "GOV-EVIDENCE-EMPTY: " + relative);
        return new Artifact(relative, bytes, CanonicalFiles.digest(path));
    }

    private static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    private static void requireProperty(NativeTestDocument suite, String key, String value) throws IOException {
        var matches = suite.properties().stream().filter(property -> property.name().equals(key)).toList();
        require(matches.size() == 1 && matches.getFirst().value().equals(value), "GOV-EVIDENCE-RUN: " + key + " in " + suite.suite());
    }

    private static void require(boolean valid, String message) throws IOException {
        if (!valid) throw new IOException(message);
    }
}
