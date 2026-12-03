package atf.governance.reports;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Native analyzer schema decoding and reconciliation. Source authority is supplied by the consuming audit. */
public final class NativeAnalyzerReports {
    @FunctionalInterface public interface SourceResolver { String resolve(String file, String type) throws Exception; }

    public record Profile(Set<String> javaSources, Set<String> bytecodePaths, Map<String, String> sourceHashes,
                          int minimumDuplicateTokens, SourceResolver resolver, Map<String, String> sourceSets) {
        public Profile(Set<String> javaSources, Set<String> bytecodePaths, Map<String, String> sourceHashes,
                       int minimumDuplicateTokens, SourceResolver resolver) {
            this(javaSources, bytecodePaths, sourceHashes, minimumDuplicateTokens, resolver, conventionalSourceSets(javaSources));
        }
        public Profile {
            javaSources = Set.copyOf(javaSources); bytecodePaths = Set.copyOf(bytecodePaths); sourceHashes = Map.copyOf(sourceHashes);
            sourceSets = Map.copyOf(sourceSets);
            if (javaSources.isEmpty() || bytecodePaths.isEmpty() || minimumDuplicateTokens < 1 || resolver == null)
                throw new IllegalArgumentException("REPORT-PROFILE: require explicit nonempty source, bytecode and token policy");
            if (!sourceHashes.keySet().containsAll(javaSources)) throw new IllegalArgumentException("REPORT-PROFILE: hash every selected source");
            if (!sourceSets.keySet().containsAll(javaSources) || sourceSets.values().stream().anyMatch(String::isBlank))
                throw new IllegalArgumentException("REPORT-PROFILE: declare a source set for every selected Java input");
        }

        private String resolve(String file, String type) throws Exception {
            String path = resolver.resolve(file, type);
            NativeXmlReports.require(sourceHashes.containsKey(path) && sourceSets.containsKey(path), "REPORT-COVERAGE", "Resolve observations only to the admitted frozen source inventory");
            return path;
        }
    }

    /** Backward-compatible standard Maven source-set profile; arbitrary layouts supply their own explicit map. */
    private static Map<String, String> conventionalSourceSets(Set<String> files) {
        var result = new LinkedHashMap<String, String>();
        for (String file : files) result.put(file, file.startsWith("src/test/") || file.contains("/src/test/") ? "test" : "main");
        return result;
    }

    private NativeAnalyzerReports() { }

    public static Map<String, Object> read(String tool, Path nativeFile, Profile source) throws Exception {
        var document = NativeAnalyzerDocument.read(tool, nativeFile);
        validateCoverage(document, source);
        List<Map<String, Object>> findings = new ArrayList<>();
        for (var item : document.observations()) {
            NativeXmlReports.require(!item.locationKind().equals("CLASS_ONLY"), "REPORT-XML",
                    "Keep the native SourceLine observation context for a source-bound finding");
            String path = source.resolve(item.file(), item.type());
            var finding = row("rule", item.rule(), "path", path, "line", item.line(), "message", item.message(),
                    "sourceSet", source.sourceSets().get(path), "sourceSha256", source.sourceHashes().get(path));
            if (tool.equals("spotbugs")) finding.put("locationKind", item.locationKind());
            findings.add(finding);
        }
        for (var group : document.duplications()) {
            var occurrences = new ArrayList<Map<String, Object>>();
            var positions = new LinkedHashSet<NativeAnalyzerDocument.Occurrence>();
            for (var item : group.occurrences()) {
                String path = source.resolve(item.file(), "");
                NativeXmlReports.require(positions.add(new NativeAnalyzerDocument.Occurrence(path, item.line())),
                        "REPORT-XML", "Keep distinct source locations for each CPD occurrence");
                occurrences.add(row("path", path, "line", item.line(), "sourceSha256", source.sourceHashes().get(path)));
            }
            NativeXmlReports.require(group.tokens() >= source.minimumDuplicateTokens(), "REPORT-XML",
                    "Preserve the reviewed CPD token threshold");
            findings.add(row("rule", "CPD_DUPLICATION", "tokens", group.tokens(), "occurrences", occurrences));
        }
        return freeze(row("tool", tool, "engineVersion", document.engineVersion(), "observations", findings.size(),
                "findings", findings, "suppressedObservations", tool.equals("pmd") ? document.suppressedObservations() : 0));
    }

    private static void validateCoverage(NativeAnalyzerDocument document, Profile source) throws Exception {
        if (document.tool().equals("spotbugs")) {
            Set<String> bytecode = document.bytecodeFiles().stream()
                    .map(file -> Path.of(file).toAbsolutePath().normalize().toString()).collect(Collectors.toSet());
            NativeXmlReports.require(bytecode.containsAll(source.bytecodePaths()), "REPORT-COVERAGE",
                    "Include all enrolled production and test bytecode in the native SpotBugs project");
            return;
        }
        Set<String> scanned = new LinkedHashSet<>();
        for (String file : document.sourceFiles()) {
            NativeXmlReports.require(scanned.add(source.resolve(file, "")), "REPORT-COVERAGE",
                    "Preserve one native inventory entry per input file");
        }
        if (!document.tool().equals("pmd")) NativeXmlReports.require(scanned.equals(source.javaSources()),
                "REPORT-COVERAGE", "Reconcile the native inventory with the frozen source population");
    }

    private static Map<String, Object> row(Object... pairs) {
        var row = new LinkedHashMap<String, Object>();
        for (int index = 0; index < pairs.length; index += 2) row.put((String) pairs[index], pairs[index + 1]);
        return row;
    }

    private static Map<String, Object> freeze(Map<String, Object> value) {
        var result = new LinkedHashMap<String, Object>();
        value.forEach((key, item) -> result.put(key, immutable(item)));
        return java.util.Collections.unmodifiableMap(result);
    }

    private static Object immutable(Object item) {
        if (item instanceof Map<?, ?> map) {
            var copy = new LinkedHashMap<String, Object>();
            map.forEach((key, value) -> copy.put((String) key, immutable(value)));
            return java.util.Collections.unmodifiableMap(copy);
        }
        if (item instanceof List<?> list) return list.stream().map(NativeAnalyzerReports::immutable).toList();
        if (item instanceof Set<?> set) return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(set));
        return item;
    }
}
