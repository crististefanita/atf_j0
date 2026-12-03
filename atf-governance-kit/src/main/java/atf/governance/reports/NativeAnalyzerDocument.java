package atf.governance.reports;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.w3c.dom.Element;
import static atf.governance.reports.NativeXmlReports.children;
import static atf.governance.reports.NativeXmlReports.descendants;
import static atf.governance.reports.NativeXmlReports.first;
import static atf.governance.reports.NativeXmlReports.nonnegativeInteger;
import static atf.governance.reports.NativeXmlReports.require;

/** Facts present in an original analyzer document, before binding paths to a consumer's source inventory. */
public record NativeAnalyzerDocument(String tool, String rootQualifiedName, String engineVersion, List<String> sourceFiles,
        List<String> bytecodeFiles, List<String> analyzedClasses, List<Observation> observations, List<Duplication> duplications,
        int suppressedObservations) {
    public record Observation(String rule, String file, String type, String line, String message, String locationKind) { }
    public record Occurrence(String file, int line) { }
    public record Duplication(int tokens, List<Occurrence> occurrences) {
        public Duplication { occurrences = List.copyOf(occurrences); }
    }

    private record Format(String root, String namespace, String versionAttribute) { }
    private static final Map<String, Format> FORMATS = Map.of(
            "checkstyle", new Format("checkstyle", "", "version"),
            "pmd", new Format("pmd", "http://pmd.sourceforge.net/report/2.0.0", "version"),
            "cpd", new Format("pmd-cpd", "https://pmd-code.org/schema/cpd-report", "pmdVersion"),
            "spotbugs", new Format("BugCollection", "", "version"));

    public NativeAnalyzerDocument {
        sourceFiles = List.copyOf(sourceFiles);
        bytecodeFiles = List.copyOf(bytecodeFiles);
        analyzedClasses = List.copyOf(analyzedClasses);
        observations = List.copyOf(observations);
        duplications = List.copyOf(duplications);
    }

    public static NativeAnalyzerDocument read(String tool, Path file) throws IOException {
        Format format = tool == null ? null : FORMATS.get(tool);
        require(format != null, "REPORT-PROFILE", "Select a supported native analyzer");
        Element root = NativeXmlReports.root(file, format.root());
        String namespace = root.getNamespaceURI() == null ? "" : root.getNamespaceURI();
        require(format.namespace().equals(namespace), "REPORT-XML", "Unexpected native report namespace for " + tool);
        descendants(root, "*");
        String version = root.getAttribute(format.versionAttribute());
        require(version.matches("[0-9]+(?:\\.[0-9]+)+"), "REPORT-ENGINE", "Retain the native analyzer engine version");
        for (String tag : List.of("configerror", "processingerror", "fileerror", "Error", "MissingClass")) {
            require(descendants(root, tag).isEmpty(), "REPORT-PROCESSING", tag);
        }
        if (!tool.equals("checkstyle")) require(descendants(root, "error").isEmpty(), "REPORT-PROCESSING", "producer error");

        var sources = new ArrayList<String>();
        var bytecode = new ArrayList<String>();
        var observations = new ArrayList<Observation>();
        var duplications = new ArrayList<Duplication>();
        switch (tool) {
            case "spotbugs" -> readSpotBugs(root, bytecode, observations);
            case "cpd" -> readCpd(root, sources, duplications);
            default -> readFileFindings(root, tool.equals("checkstyle"), sources, observations);
        }
        List<String> analyzedClasses = tool.equals("spotbugs") ? descendants(root, "ClassStats").stream()
                .map(item -> item.getAttribute("class")).toList() : List.of();
        return new NativeAnalyzerDocument(tool, root.getTagName(), version, sources, bytecode, analyzedClasses, observations, duplications,
                descendants(root, "suppressedviolation").size());
    }

    private static void readFileFindings(Element root, boolean checkstyle, List<String> sources,
            List<Observation> observations) throws IOException {
        if (!checkstyle) require(!root.getAttribute("timestamp").isBlank(), "REPORT-XML", "Retain the PMD execution timestamp");
        for (Element input : descendants(root, "file")) {
            require(input.getParentNode() == root, "REPORT-XML", "Keep each analyzed file directly under the report root");
            String file = input.getAttribute("name");
            require(!file.isBlank(), "REPORT-XML", "Retain the analyzed source path");
            sources.add(file);
            for (Element item : children(input, checkstyle ? "error" : "violation")) {
                String rule = item.getAttribute(checkstyle ? "source" : "rule");
                String message = checkstyle ? item.getAttribute("message") : item.getTextContent().strip();
                require(!rule.isBlank() && !message.isBlank(), "REPORT-XML", "Retain the native rule and explanation");
                if (checkstyle) require(!rule.endsWith("TreeWalker") && !rule.endsWith("Checker"),
                        "REPORT-PROCESSING", "source parse failure");
                String lineAttribute = checkstyle ? "line" : "beginline";
                nonnegativeInteger(item, lineAttribute);
                observations.add(new Observation(rule, file, "", item.getAttribute(lineAttribute), message, "FILE"));
            }
        }
        require(descendants(root, checkstyle ? "error" : "violation").size() == observations.size(),
                "REPORT-XML", "Attach every native finding directly to its analyzed file");
    }

    private static void readCpd(Element root, List<String> sources, List<Duplication> duplications) throws IOException {
        for (Element file : children(root, "file")) sources.add(cpdPath(file));
        for (Element group : descendants(root, "duplication")) {
            var occurrences = new ArrayList<Occurrence>();
            for (Element file : children(group, "file")) {
                occurrences.add(new Occurrence(cpdPath(file), nonnegativeInteger(file, "line")));
            }
            require(occurrences.size() >= 2, "REPORT-XML", "Retain at least two native duplication occurrences");
            duplications.add(new Duplication(nonnegativeInteger(group, "tokens"), occurrences));
        }
    }

    private static String cpdPath(Element file) throws IOException {
        String path = file.getAttribute("path");
        require(!path.isBlank(), "REPORT-XML", "Retain the CPD source path");
        return path;
    }

    private static void readSpotBugs(Element root, List<String> bytecode, List<Observation> observations) throws IOException {
        for (Element jar : descendants(root, "Jar")) {
            String entry = jar.getTextContent();
            require(!entry.isBlank(), "REPORT-XML", "Retain the native bytecode path");
            bytecode.add(entry);
        }
        var errors = descendants(root, "Errors");
        require(errors.size() == 1 && nonnegativeInteger(errors.getFirst(), "errors") == 0
                && nonnegativeInteger(errors.getFirst(), "missingClasses") == 0, "REPORT-PROCESSING", "incomplete class resolution");
        for (Element bug : descendants(root, "BugInstance")) {
            String rule = bug.getAttribute("type");
            String type = first(bug, "Class").getAttribute("classname");
            String message = first(bug, "LongMessage").getTextContent();
            require(!rule.isBlank() && !type.isBlank() && !message.isBlank(), "REPORT-XML", "Retain the native bug context");
            observations.add(spotBugsLocation(bug, rule, type, message));
        }
        var summaries = descendants(root, "FindBugsSummary");
        require(summaries.size() == 1 && nonnegativeInteger(summaries.getFirst(), "total_bugs") == observations.size(),
                "REPORT-XML", "Reconcile the SpotBugs summary with its individual observations");
    }

    private static Observation spotBugsLocation(Element bug, String rule, String type, String message) throws IOException {
        var direct = children(bug, "SourceLine");
        var locations = direct.isEmpty() ? descendants(bug, "SourceLine") : direct;
        if (locations.isEmpty()) return new Observation(rule, "", type, "", message, "CLASS_ONLY");
        Element location = direct.stream().filter(line -> "true".equals(line.getAttribute("primary")))
                .findFirst().orElse(locations.getFirst());
        String kind = direct.isEmpty() ? "CLASS_OR_MEMBER_CONTEXT" : "DIRECT_SOURCE_LINE";
        return new Observation(rule, location.getAttribute("sourcepath"), type, location.getAttribute("start"), message, kind);
    }
}
