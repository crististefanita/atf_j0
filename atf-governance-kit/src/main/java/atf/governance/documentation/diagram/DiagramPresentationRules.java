package atf.governance.documentation.diagram;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/** Project-independent presentation decisions over canonical Markdown and graph facts. */
public final class DiagramPresentationRules {
    public record Profile(Set<String> directions, boolean module, String packageAnchor, int minimumNodes, int maximumNodes,
                          int maximumLabelLines, int maximumLineCharacters, WordLegendRules.Profile legend) {
        public Profile {
            directions = Set.copyOf(directions);
            if (directions.isEmpty() || minimumNodes < 1 || maximumNodes < minimumNodes || maximumLabelLines < 1 || maximumLineCharacters < 1 || legend == null)
                throw new IllegalArgumentException("GOV-DIAGRAM-PROFILE: directions, label budgets and legend policy are required");
        }
    }
    private DiagramPresentationRules() { }

    public static List<Check> inspect(List<String> physical, Profile profile) {
        var source = MarkdownSource.parse(String.join("\n", physical)); var checks = new ArrayList<Check>(); int count = 0;
        for (var block : source.blocks()) if (block.closed() && block.language().equals("mermaid")) {
            var graph = MermaidGraph.parse(block.body());
            if (Set.of("flowchart", "graph").contains(graph.type())) {
                if (!profile.directions().contains(graph.direction())) checks.add(new Check("DOC-DIAGRAM-ORIENTATION", block.start(),
                        "observed " + graph.direction() + " in flow", "Use the declared compact reading direction; simplify the question before changing geometry."));
                for (String direction : graph.directions()) if (!profile.directions().contains(direction)) checks.add(new Check("DOC-DIAGRAM-ORIENTATION", block.start(),
                        "observed " + direction + " in nested direction", "Keep nested groups in the same declared reading direction."));
            }
            checks.addAll(WordLegendRules.markdown(source, physical, block.end(), profile.legend()));
            if (profile.module()) {
                long headings = source.lines().stream().filter(line -> line.number() < block.start() && line.text().strip().startsWith("## ")).count();
                if (count++ == 0 && (headings != 1 || source.lines().get(block.start() - 1).depth() != 0))
                    checks.add(new Check("DOC-MODULE-OVERVIEW", block.start(), "the first responsibility map is hidden or appears after detailed sections",
                            "Show the first map outside disclosures under the overview before ownership and configuration details."));
                checks.addAll(moduleMap(block, profile));
            }
        }
        if (profile.module() && count == 0) checks.add(new Check("DOC-MODULE-OVERVIEW", 1, "missing open responsibility map", "Retain an open responsibility map under the overview."));
        if (profile.packageAnchor() != null) checks.addAll(packageDisclosure(source, profile.packageAnchor()));
        return List.copyOf(checks);
    }

    private static List<Check> moduleMap(MarkdownSource.Block block, Profile profile) {
        var checks = new ArrayList<Check>(); var nodes = new LinkedHashMap<String, String>();
        for (var node : MermaidGraph.quotedNodeLabels(block.body())) {
            String previous = nodes.putIfAbsent(node.id(), node.label());
            if (previous != null && !previous.equals(node.label())) checks.add(new Check("DOC-MODULE-DIAGRAM", block.start() + node.line(),
                    "one node must retain one meaning: " + node.id(), "Give each source object one concise responsibility."));
            String[] rows = node.label().split("(?i)<br\\s*/?\\s*>", -1);
            boolean longLine = java.util.Arrays.stream(rows).map(value -> value.replaceAll("<[^>]*>", "").strip())
                    .anyMatch(value -> value.isBlank() || value.codePointCount(0, value.length()) > profile.maximumLineCharacters());
            if (rows.length > profile.maximumLabelLines() || longLine) checks.add(new Check("DOC-MODULE-DIAGRAM", block.start() + node.line(),
                    "label for " + node.id() + " exceeds " + profile.maximumLabelLines() + " nonempty lines of " + profile.maximumLineCharacters() + " characters",
                    "Name the responsibility briefly and explain classes in the legend or owner table."));
        }
        if (nodes.size() < profile.minimumNodes() || nodes.size() > profile.maximumNodes()) checks.add(new Check("DOC-MODULE-DIAGRAM", block.start(),
                "observed " + nodes.size() + " explicitly labelled nodes; retain " + profile.minimumNodes() + ".." + profile.maximumNodes() + " meaningful responsibilities",
                "Move the class inventory to the owner table, preserve real relationships and inspect actual rendering."));
        return List.copyOf(checks);
    }

    private static List<Check> packageDisclosure(MarkdownSource source, String anchor) {
        var anchors = source.lines().stream().filter(line -> line.text().strip().equals(anchor)).toList();
        if (anchors.size() == 1) {
            var line = anchors.getFirst();
            var next = source.lines().stream().filter(item -> item.number() > line.number() && !item.text().isBlank()).findFirst().orElse(null);
            if (line.depth() == 0 && next != null && next.depth() == 0 && next.text().strip().matches("(?i)<details(?:\\s[^>]*)?>")) {
                var disclosure = source.disclosures().stream().filter(item -> item.start() == next.number()).findFirst().orElse(null);
                if (disclosure != null && disclosure.closed() && !disclosure.open()) return List.of();
            }
        }
        return List.of(new Check("DOC-PACKAGE-DISCLOSURE", 1, "missing, repeated or detached verification-package disclosure",
                "Keep exactly one real anchor immediately before its own closed disclosure; leave essential decisions visible."));
    }
}
