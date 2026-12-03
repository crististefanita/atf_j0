package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Language-neutral executable material and reading topology from the canonical Markdown model. */
public record DocumentationProjection(List<String> executable, List<String> graphs, List<String> structure) {
    public DocumentationProjection {
        executable = List.copyOf(executable); graphs = List.copyOf(graphs); structure = List.copyOf(structure);
    }

    public static DocumentationProjection from(MarkdownSource source, boolean retainTableNumbers) {
        var executable = new ArrayList<String>();
        var graphs = new ArrayList<String>();
        var structure = new ArrayList<String>();
        for (var block : source.blocks()) {
            if (!block.closed()) executable.add("unclosed:" + block.language() + '\n' + block.body());
            else if (block.language().equals("mermaid")) graphs.add(MermaidGraph.parse(block.body()).projection().toString());
            else executable.add(block.language() + '\n' + block.body());
        }
        for (var line : source.lines()) {
            String plain = MarkdownSource.maskInlineCode(line.text()).strip();
            var heading = Pattern.compile("^(#{1,6})\\s+").matcher(plain);
            if (heading.find()) structure.add("heading:" + heading.group(1).length());
            if (plain.startsWith("|") && plain.endsWith("|")) {
                var cells = MarkdownSource.tableCells(plain);
                var numbers = retainTableNumbers ? cells.stream().map(String::strip)
                        .filter(cell -> cell.matches("[0-9]+(?:\\.[0-9]+)*")).toList() : List.of();
                structure.add("table:" + cells.size() + ':' + numbers);
            }
            var tags = Pattern.compile("(?i)</?(?:details|summary)\\b[^>]*>").matcher(plain);
            while (tags.find()) structure.add(tags.group().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT));
        }
        return new DocumentationProjection(executable, graphs, structure);
    }
}
