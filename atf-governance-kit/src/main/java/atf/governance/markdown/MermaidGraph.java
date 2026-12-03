package atf.governance.markdown;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Semantic projection for governance, not a Mermaid rendering engine. Labels cannot create edges. */
public record MermaidGraph(String type, String direction, Set<String> nodes, List<Edge> edges, List<String> styles, List<String> shapes, List<String> directions) {
    public record Edge(String from, String to, String label, String kind) { }
    public record NodeLabel(String id, String label, int line) { }
    public record Statement(int line, String text) {
        public Statement {
            if (line < 1 || text == null || text.isBlank()) throw new IllegalArgumentException("A statement needs its physical line and content.");
        }
    }
    private record Quote(int start, int end, char delimiter) { }
    private record LexicalLine(String code, List<Quote> quotes) { }
    private record SourceLine(int line, String text, String code) { }
    public MermaidGraph { nodes = Set.copyOf(nodes); edges = List.copyOf(edges); styles = List.copyOf(styles); shapes = List.copyOf(shapes); directions = List.copyOf(directions); }
    private static final Pattern RELATION = Pattern.compile("([A-Za-z_][A-Za-z0-9_-]*)\\s*(?:\\[[^]]*]|\\([^)]*\\)|\\{[^}]*})?\\s*(-->>|->>|-->|-\\.->|-\\.\\s+.+?\\s+\\.->|==>|---|~~~|->)\\s*(?:\\|([^|]*)\\|)?\\s*([A-Za-z_][A-Za-z0-9_-]*)");
    private static final Pattern NODE_PREFIX = Pattern.compile("(?<![A-Za-z0-9_-])([A-Za-z_][A-Za-z0-9_-]*)\\s*(?:\\[|\\(|\\{)");
    public static MermaidGraph parse(String source) {
        var nodes = new LinkedHashSet<String>(); var edges = new ArrayList<Edge>(); var styles = new ArrayList<String>(); var shapes = new ArrayList<String>(); var directions = new ArrayList<String>();
        String type = "", direction = "";
        for (var projected : sourceLines(source)) {
            String line = projected.text();
            if (line.startsWith("%%{") || line.startsWith("classDef ") || line.startsWith("class ") || line.startsWith("style ") || line.startsWith("linkStyle ")) { styles.add(line); continue; }
            String original = line;
            line = projected.code();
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
            var node = NODE_PREFIX.matcher(line);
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
    /** Quoted explicit node facts share exactly the relation parser's comment/quote projection. */
    public static List<NodeLabel> quotedNodeLabels(String source) {
        var result = new ArrayList<NodeLabel>();
        var lines = source.replace("\r\n", "\n").split("\n", -1);
        for (int index = 0; index < lines.length; index++) {
            String raw = lines[index].trim();
            var lexical = lexicalLine(raw);
            var nodes = NODE_PREFIX.matcher(lexical.code());
            while (nodes.find()) {
                char opening = raw.charAt(nodes.end() - 1);
                if (opening != '[' && opening != '{') continue;
                int next = nodes.end();
                while (next < raw.length() && Character.isWhitespace(raw.charAt(next))) next++;
                int quoteStart = next;
                var label = lexical.quotes().stream().filter(quote -> quote.start() == quoteStart && quote.delimiter() == '"').findFirst();
                if (label.isEmpty()) continue;
                int closing = label.get().end();
                while (closing < raw.length() && Character.isWhitespace(raw.charAt(closing))) closing++;
                if (closing < raw.length() && raw.charAt(closing) == (opening == '[' ? ']' : '}'))
                    result.add(new NodeLabel(nodes.group(1), raw.substring(quoteStart + 1, label.get().end() - 1), index + 1));
            }
        }
        return List.copyOf(result);
    }

    /** Physical executable lines use the same quote/comment projection as graph parsing. */
    public static List<Statement> statements(String source) {
        return sourceLines(source).stream().filter(line -> !line.code().isBlank())
                .map(line -> new Statement(line.line(), line.text().substring(0, line.code().length()).strip()))
                .toList();
    }

    private static List<SourceLine> sourceLines(String source) {
        var result = new ArrayList<SourceLine>();
        var lines = source.replace("\r\n", "\n").split("\n", -1);
        for (int index = 0; index < lines.length; index++) {
            String text = lines[index].trim();
            result.add(new SourceLine(index + 1, text, lexicalLine(text).code()));
        }
        return List.copyOf(result);
    }

    private static LexicalLine lexicalLine(String line) {
        var result = new StringBuilder();
        var quotes = new ArrayList<Quote>();
        boolean quoted = false; char quote = 0; int start = -1;
        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (!quoted && line.startsWith("%%", index)) break;
            if ((current == '\"' || current == '\'') && (index == 0 || line.charAt(index - 1) != '\\')) {
                if (!quoted) { quoted = true; quote = current; start = index; }
                else if (current == quote) { quoted = false; quotes.add(new Quote(start, index + 1, quote)); }
                result.append(' ');
            } else result.append(quoted ? ' ' : current);
        }
        return new LexicalLine(result.toString(), List.copyOf(quotes));
    }
}
