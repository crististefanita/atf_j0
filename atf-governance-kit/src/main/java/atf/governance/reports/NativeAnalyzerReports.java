package atf.governance.reports;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.w3c.dom.Element;
import static atf.governance.reports.NativeXmlReports.children;
import static atf.governance.reports.NativeXmlReports.first;
import static atf.governance.reports.NativeXmlReports.descendants;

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
        String rootName = Map.of("spotbugs", "BugCollection", "pmd", "pmd", "cpd", "pmd-cpd", "checkstyle", "checkstyle").get(tool);
        NativeXmlReports.require(rootName != null, "REPORT-PROFILE", "Select a supported native analyzer");
        Element root = NativeXmlReports.root(nativeFile, rootName);
        String namespace = Map.of("spotbugs", "", "checkstyle", "", "pmd", "http://pmd.sourceforge.net/report/2.0.0",
                "cpd", "https://pmd-code.org/schema/cpd-report").get(tool);
        NativeXmlReports.require(namespace.equals(root.getNamespaceURI() == null ? "" : root.getNamespaceURI()),
                "REPORT-XML", "Use the reviewed native report namespace for " + tool);
        String version = root.getAttribute("cpd".equals(tool) ? "pmdVersion" : "version");
        NativeXmlReports.require(version.matches("[0-9]+(?:\\.[0-9]+)+"), "REPORT-ENGINE", "Retain the native analyzer engine version.");
        for (String error : List.of("error", "configerror", "fileerror", "Error", "MissingClass")) {
            if (!"checkstyle".equals(tool) || !"error".equals(error)) {
                NativeXmlReports.require(nodes(root, error).isEmpty(), "REPORT-PROCESSING", "Resolve native processing diagnostics in " + tool);
            }
        }
        List<Map<String, Object>> findings = new ArrayList<>();
        if ("spotbugs".equals(tool)) {
            Set<String> bytecode = nodes(root, "Jar").stream().map(Element::getTextContent).map(text -> Path.of(text).toAbsolutePath().normalize().toString()).collect(Collectors.toSet());
            NativeXmlReports.require(bytecode.containsAll(source.bytecodePaths()),
                    "REPORT-COVERAGE", "Include both production and test bytecode in the native SpotBugs project.");
            List<Element> errors = nodes(root, "Errors"), summaries = nodes(root, "FindBugsSummary");
            NativeXmlReports.require(errors.size() == 1 && integer(errors.get(0), "errors") == 0
                    && integer(errors.get(0), "missingClasses") == 0, "REPORT-PROCESSING", "Require complete SpotBugs class resolution and zero processing errors.");
            for (Element bug : nodes(root, "BugInstance")) {
                List<Element> direct = children(bug, "SourceLine");
                Element type = first(bug, "Class");
                Element line = direct.stream().filter(item -> "true".equals(item.getAttribute("primary"))).findFirst()
                        .orElse(direct.isEmpty() ? first(bug, "SourceLine") : direct.get(0));
                add(findings, source, bug.getAttribute("type"), line.getAttribute("sourcepath"), type.getAttribute("classname"),
                        line.getAttribute("start"), first(bug, "LongMessage").getTextContent());
                findings.get(findings.size() - 1).put("locationKind", direct.isEmpty() ? "CLASS_OR_MEMBER_CONTEXT" : "DIRECT_SOURCE_LINE");
            }
            NativeXmlReports.require(summaries.size() == 1 && integer(summaries.get(0), "total_bugs") == findings.size(),
                    "REPORT-XML", "Reconcile SpotBugs summary and individual observations.");
        } else if ("cpd".equals(tool)) {
            Set<String> scanned = new LinkedHashSet<>();
            for (Element file : children(root, "file")) {
                NativeXmlReports.require(scanned.add(source.resolve( file.getAttribute("path"), "")),
                        "REPORT-COVERAGE", "Preserve one native inventory entry per input file.");
            }
            NativeXmlReports.require(scanned.equals(source.javaSources()), "REPORT-COVERAGE", "Reconcile CPD's input-file inventory with frozen main/test Java inputs.");
            for (Element duplicate : nodes(root, "duplication")) {
                List<Map<String, Object>> occurrences = new ArrayList<>();
                for (Element file : children(duplicate, "file")) {
                    String relative = source.resolve( file.getAttribute("path"), "");
                    occurrences.add(row("path", relative, "line", integer(file, "line"), "sourceSha256", source.sourceHashes().get(relative)));
                }
                NativeXmlReports.require(occurrences.size() >= 2 && occurrences.stream().map(item -> item.get("path") + ":" + item.get("line")).distinct().count() == occurrences.size()
                        && integer(duplicate, "tokens") >= source.minimumDuplicateTokens(), "REPORT-XML", "Preserve the reviewed CPD threshold and distinct occurrence pairs.");
                findings.add(row("rule", "CPD_DUPLICATION", "tokens", integer(duplicate, "tokens"), "occurrences", occurrences));
            }
        } else {
            Set<String> scanned = new LinkedHashSet<>();
            for (Element file : nodes(root, "file")) {
                String relative = source.resolve( file.getAttribute("name"), "");
                NativeXmlReports.require(scanned.add(relative), "REPORT-COVERAGE", "Preserve one native inventory entry per input file.");
                for (Element finding : children(file, "checkstyle".equals(tool) ? "error" : "violation")) {
                    add(findings, source, finding.getAttribute("checkstyle".equals(tool) ? "source" : "rule"),
                            file.getAttribute("name"), "", finding.getAttribute("checkstyle".equals(tool) ? "line" : "beginline"),
                            "checkstyle".equals(tool) ? finding.getAttribute("message") : finding.getTextContent().strip());
                }
            }
            if ("checkstyle".equals(tool)) {
                NativeXmlReports.require(scanned.equals(source.javaSources()), "REPORT-COVERAGE", "Reconcile Checkstyle's input-file inventory with frozen main/test Java inputs.");
            } else {
                NativeXmlReports.require(!root.getAttribute("timestamp").isBlank(), "REPORT-XML", "Retain the PMD native execution timestamp; an empty root alone cannot qualify a producer.");
            }
        }
        return freeze(row("tool", tool, "engineVersion", version, "observations", findings.size(), "findings", findings,
                "suppressedObservations", "pmd".equals(tool) ? nodes(root, "suppressedviolation").size() : 0));
    }


    private static void add(List<Map<String, Object>> findings, Profile source, String rule,
                            String file, String type, String line, String message) throws Exception {
        String relative = source.resolve( file, type);
        NativeXmlReports.require(!rule.isBlank() && !message.isBlank(), "REPORT-XML", "Keep native rule IDs and observation messages.");
        findings.add(row("rule", rule, "path", relative, "line", line, "message", message,
                "sourceSet", source.sourceSets().get(relative), "sourceSha256", source.sourceHashes().get(relative)));
    }


    private static List<Element> nodes(Element root, String name) throws Exception { return descendants(root, name); }

    private static int integer(Element root, String attribute) throws Exception { return NativeXmlReports.nonnegativeInteger(root, attribute); }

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
