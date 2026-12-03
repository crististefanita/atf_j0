package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Graph and adjacent-support checks consume the canonical models; labels and reading budgets are policy. */
public final class DiagramSupportRules {
    public record FlowProfile(Set<String> types, Set<String> directions, int minimumNodes,
                              int minimumRelationships, int minimumParticipants, boolean labeledEdges) {
        public FlowProfile {
            types = Set.copyOf(types); directions = Set.copyOf(directions);
            if (types.isEmpty() || directions.isEmpty() || minimumNodes < 0 || minimumRelationships < 0 || minimumParticipants < 0)
                throw new IllegalArgumentException("GOV-DIAGRAM-PROFILE: explicit graph scope and nonnegative budgets required");
        }
    }
    public record SupportProfile(Pattern legend, Pattern references, int minimumBullets, int maximumBullets,
                                 int maximumCharacters, boolean requireReferences, boolean legendFirst) {
        public SupportProfile {
            if (legend == null || references == null || minimumBullets < 1 || maximumBullets < minimumBullets || maximumCharacters < 1)
                throw new IllegalArgumentException("GOV-LEGEND-PROFILE: explicit labels and positive ordered budgets required");
        }
    }

    private DiagramSupportRules() { }

    public static List<Check> inspect(MarkdownSource source, FlowProfile flow, SupportProfile support) {
        var checks = new ArrayList<Check>();
        for (var block : source.blocks().stream().filter(item -> item.language().equals("mermaid")).toList()) {
            checks.addAll(flow(MermaidGraph.parse(block.body()), block.start(), flow));
            var adjacent = new StringBuilder();
            for (int index = block.end(); index < source.lines().size(); index++) {
                int line = index + 1;
                String text = source.lines().get(index).text();
                if (text.strip().startsWith("#") || source.blocks().stream().anyMatch(next -> next.start() == line)) break;
                adjacent.append(text).append('\n');
            }
            for (var check : support(MarkdownSource.parse(adjacent.toString()), support))
                checks.add(new Check(check.code(), block.end() + check.line(), check.observed(), check.hint()));
        }
        return List.copyOf(checks);
    }

    public static List<Check> flow(MermaidGraph graph, int line, FlowProfile profile) {
        var checks = new ArrayList<Check>();
        if (!profile.types().contains(graph.type())) return List.of();
        if (!profile.directions().contains(graph.direction()) || graph.directions().stream().anyMatch(value -> !profile.directions().contains(value)))
            add(checks, "DOC-DIRECTION", line, "Unapproved graph direction", "Use the declared reading directions for the main and nested flow.");
        if (graph.nodes().size() < profile.minimumNodes()) add(checks, "DOC-DIAGRAM-SIZE", line,
                "Fewer than " + profile.minimumNodes() + " named graph nodes", "Show meaningful participants; replace a trivial graph with a sentence when it explains no flow.");
        var participants = new HashSet<String>();
        var relationships = new HashSet<String>();
        for (var edge : graph.edges()) {
            participants.add(edge.from()); participants.add(edge.to()); relationships.add(edge.from() + "->" + edge.to());
            if (profile.labeledEdges() && edge.label().isBlank()) add(checks, "DOC-DIAGRAM-EDGE", line,
                    "Relationship has no semantic label", "Explain each relation with a concise verb.");
        }
        if (relationships.size() < profile.minimumRelationships() || participants.size() < profile.minimumParticipants())
            add(checks, "DOC-DIAGRAM-RELATIONS", line, "Insufficient distinct relationships",
                    "Show at least " + profile.minimumRelationships() + " distinct relationships across " + profile.minimumParticipants()
                            + " participants; comments, labels, repeated edges and isolated decorative nodes do not add meaning.");
        return List.copyOf(checks);
    }

    public static List<Check> support(MarkdownSource source, SupportProfile profile) {
        var checks = new ArrayList<Check>();
        var sections = source.disclosures().stream().filter(section -> section.depth() == 0).toList();
        var legends = sections.stream().filter(section -> profile.legend().matcher(section.label()).find()).toList();
        if (legends.size() != 1) add(checks, "DOC-LEGEND", 1, "Expected one local legend; found " + legends.size(),
                "Add this diagram's own closed Legend disclosure before the next heading or diagram; examples and prose labels cannot supply it.");
        else {
            var legend = legends.getFirst();
            if (profile.legendFirst() && source.visibleLines().subList(0, legend.start() - 1).stream().anyMatch(value -> !value.isBlank()))
                add(checks, "DOC-LEGEND-POSITION", legend.start(), "Supporting text precedes the legend", "Place the legend immediately below its diagram.");
            if (!legend.closed() || legend.open() || legend.nested()) add(checks, "DOC-LEGEND-COLLAPSE", legend.start(),
                    "Legend is expanded, unclosed or invalid", "Keep one summary first in a balanced closed details element without nested disclosures.");
            checks.addAll(bullets(String.join("\n", legend.body()), legend.start(), profile));
        }
        if (profile.requireReferences()) {
            var references = sections.stream().filter(section -> profile.references().matcher(section.label()).find())
                    .filter(section -> section.closed() && !section.open() && !section.nested())
                    .filter(section -> Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)")
                            .matcher(MarkdownSource.maskInlineCode(String.join("\n", section.body()))).find()).toList();
            if (references.size() != 1 || legends.size() == 1 && references.getFirst().start() < legends.getFirst().start())
                add(checks, "DOC-REFERENCES", 1, "Missing or misplaced closed source references",
                        "Follow the legend with one separate closed References disclosure linking actual project owners and proof.");
        }
        return List.copyOf(checks);
    }

    private static List<Check> bullets(String body, int line, SupportProfile profile) {
        var projection = atf.governance.documentation.diagram.LegendBodyRules.parse(body,
                new atf.governance.documentation.diagram.LegendBodyRules.Profile(false, true, false, false));
        var items = projection.items(); boolean prose = projection.prose();
        var checks = new ArrayList<Check>();
        if (prose || items.size() < profile.minimumBullets() || items.size() > profile.maximumBullets())
            add(checks, "DOC-LEGEND-BULLETS", line, "Legend has " + items.size() + " bullets; invalid prose=" + prose,
                    "Use " + profile.minimumBullets() + ".." + profile.maximumBullets() + " unindented Markdown bullets; indent only wrapped continuation lines.");
        if (items.stream().anyMatch(item -> item.codePointCount(0, item.length()) > profile.maximumCharacters()))
            add(checks, "DOC-LEGEND-READING", line, "A legend bullet exceeds " + profile.maximumCharacters() + " characters",
                    "Keep each bullet within " + profile.maximumCharacters() + " source characters; move implementation detail to the linked owner.");
        return List.copyOf(checks);
    }

    private static void add(List<Check> checks, String code, int line, String observed, String hint) {
        checks.add(new Check(code, line, observed, hint));
    }
}
