package atf.governance.markdown;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Semantic projection for governance, not a Mermaid rendering engine. Labels cannot create edges. */
public record MermaidGraph(String type, String direction, Set<String> nodes, List<Edge> edges, List<String> styles, List<String> shapes, List<String> directions) {
    public record Edge(String from, String to, String label, String kind) { }
    public MermaidGraph { nodes = Set.copyOf(nodes); edges = List.copyOf(edges); styles = List.copyOf(styles); shapes = List.copyOf(shapes); directions = List.copyOf(directions); }
    private static final Pattern RELATION = Pattern.compile("([A-Za-z_][A-Za-z0-9_-]*)\\s*(?:\\[[^]]*]|\\([^)]*\\)|\\{[^}]*})?\\s*(-->>|->>|-->|-\\.->|-\\.\\s+.+?\\s+\\.->|==>|---|->)\\s*(?:\\|([^|]*)\\|)?\\s*([A-Za-z_][A-Za-z0-9_-]*)");
    public static MermaidGraph parse(String source) {
        var nodes = new LinkedHashSet<String>(); var edges = new ArrayList<Edge>(); var styles = new ArrayList<String>(); var shapes = new ArrayList<String>(); var directions = new ArrayList<String>();
        String type = "", direction = "";
        for (String raw : source.replace("\r\n", "\n").split("\n")) {
            String line = raw.trim();
            if (line.startsWith("%%{") || line.startsWith("classDef ") || line.startsWith("class ") || line.startsWith("style ") || line.startsWith("linkStyle ")) { styles.add(line); continue; }
            String original = line;
            line = withoutCommentAndQuotedContent(line);
            if (line.isBlank()) continue;
            if (type.isEmpty()) { String[] tokens = line.split("\\s+"); type = tokens[0]; if (tokens.length > 1) direction = tokens[1].replace(";", ""); }
            if (line.matches("direction\\s+\\w+;?")) directions.add(line.replaceFirst("direction\\s+", "").replace(";", ""));
            var relation = RELATION.matcher(line); int next = 0;
            while (relation.find(next)) {
                String from = relation.group(1), to = relation.group(4); nodes.add(from); nodes.add(to);
                String arrow = relation.group(2), label = relation.group(3) == null ? ""
                    : original.substring(relation.start(3), relation.end(3)).trim();
                if (arrow.matches("-\\.\\s+.+\\s+\\.->")) {
                    String labelledArrow = original.substring(relation.start(2), relation.end(2));
                    label = labelledArrow.substring(2, labelledArrow.length() - 3).trim(); arrow = "-.->";
                }
                if (label.length() >= 2 && (label.startsWith("\"") && label.endsWith("\"") || label.startsWith("'") && label.endsWith("'")))
                    label = label.substring(1, label.length() - 1);
                edges.add(new Edge(from, to, label, arrow));
                next = relation.start(4); if (next >= line.length()) break;
            }
            var node = Pattern.compile("(?<![A-Za-z0-9_-])([A-Za-z_][A-Za-z0-9_-]*)\\s*(?:\\[|\\(|\\{)").matcher(line);
            while (node.find()) { nodes.add(node.group(1)); shapes.add(node.group(1) + ":" + line.charAt(node.end() - 1)); }
        }
        return new MermaidGraph(type, direction, nodes, edges, styles, shapes, directions);
    }
    /** Translation-independent topology plus exact presentation directives. */
    public List<String> projection() {
        var result = new ArrayList<String>(); result.add(type + " " + direction);
        nodes.stream().sorted().forEach(node -> result.add("node:" + node));
        edges.forEach(edge -> result.add("edge:" + edge.from() + edge.kind() + edge.to()));
        shapes.forEach(shape -> result.add("shape:" + shape));
        directions.forEach(value -> result.add("direction:" + value));
        styles.forEach(style -> result.add("style:" + style)); return List.copyOf(result);
    }
    private static String withoutCommentAndQuotedContent(String line) {
        var result = new StringBuilder(); boolean quoted = false; char quote = 0;
        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (!quoted && line.startsWith("%%", index)) break;
            if ((current == '\"' || current == '\'') && (index == 0 || line.charAt(index - 1) != '\\')) {
                if (!quoted) { quoted = true; quote = current; } else if (current == quote) quoted = false;
                result.append(' ');
            } else result.append(quoted ? ' ' : current);
        }
        return result.toString();
    }
}
