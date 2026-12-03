package atf.governance.documentation.html;

import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

/** Compatibility projection preserves authored commands, technical facts and reading topology across translations. */
public final class EditionProjection {
    private static final Pattern HEADING = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$");
    private static final Pattern TABLE_NUMBER = Pattern.compile("(?<![\\p{L}\\p{N}_])\\d+(?:[.,/-]\\d+)*(?:%)?");
    private EditionProjection() { }

    public static List<String> contract(List<String> lines) {
        var result = new ArrayList<String>();
        var model = MarkdownSource.parse(String.join("\n", lines));
        var starts = new HashMap<Integer, MarkdownSource.Block>();
        var owners = new HashMap<Integer, MarkdownSource.Block>();
        for (var block : model.blocks()) {
            starts.put(block.start(), block);
            for (int line = block.start() + 1; line <= block.end(); line++) owners.put(line, block);
        }
        boolean paragraph = false;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            var opening = starts.get(index + 1);
            var owner = owners.get(index + 1);
            if (opening != null) {
                result.add("fence:" + opening.language());
                paragraph = false;
            } else if (owner != null && owner.closed() && owner.end() == index + 1) {
                result.add("end-fence");
                paragraph = false;
            } else if (owner != null) {
                String content = line;
                if (owner.language().equals("mermaid") && !line.strip().startsWith("%%")) {
                    content = content.replaceAll("(\\w+)\\[(?:\"(?:\\\\.|[^\"\\\\])*\"|[^\\[\\](){}/\\\\\"]+)]", "$1[label]")
                            .replaceAll("(\\w+)\\{[^{}\\r\\n]*}", "$1{label}").replaceAll("\\|[^|]+\\|", "|label|")
                            .replaceAll("-\\. [^.]+ \\.->", "-. label .->")
                            .replaceAll("(participant \\w+ as ).+", "$1label").replaceAll("(->>|-->>)(\\w+):.*", "$1$2:label");
                }
                result.add("code:" + content);
            } else if (!line.strip().matches("<a\\s+(?:id|name)=.*</a>")) {
                var heading = HEADING.matcher(line);
                String shape = heading.matches() ? "heading:" + line.strip().indexOf(' ')
                        : line.strip().startsWith("|") ? "table:" + line.chars().filter(value -> value == '|').count()
                        : line.strip().matches("(?:[-+*]|\\d+[.)])\\s+.*") ? "list:" + line.replaceAll("\\S.*", "")
                                + line.strip().split("\\s+", 2)[0].replaceAll("\\d+", "n")
                        : line.strip().matches("(?i)</?(?:details|summary)\\b.*") ? line.replaceAll(">.*<", "><")
                        : line.isBlank() ? "" : "paragraph";
                if (!shape.equals("paragraph") || !paragraph) result.add(shape);
                paragraph = shape.equals("paragraph");
                var link = MarkdownLinkSyntax.INLINE.matcher(line);
                while (link.find()) result.add("link:" + link.group(1));
                var reference = MarkdownLinkSyntax.DEFINITION.matcher(line);
                if (reference.matches()) result.add("reference:" + (reference.group(2) == null ? reference.group(3) : reference.group(2)));
            }
        }
        return List.copyOf(result);
    }

    public static List<String> protectedFacts(List<String> lines) {
        List<String> visible = MarkdownSource.parse(String.join("\n", lines)).visibleLines();
        String source = String.join("\n", visible);
        var facts = new ArrayList<String>();
        for (var span : MarkdownCodeSpans.ranges(source)) {
            String payload = source.substring(span.contentStart(), span.contentEnd()).replace('\n', ' ');
            if (payload.startsWith(" ") && payload.endsWith(" ") && !payload.isBlank()) payload = payload.substring(1, payload.length() - 1);
            facts.add("inline:" + payload);
        }
        int row = 0;
        for (String line : MarkdownCodeSpans.withoutInlineCode(visible)) {
            if (!line.stripLeading().startsWith("|")) continue;
            row++;
            var number = TABLE_NUMBER.matcher(line);
            while (number.find()) facts.add("table-row:" + row + ":number:" + number.group());
        }
        return List.copyOf(facts);
    }
}
