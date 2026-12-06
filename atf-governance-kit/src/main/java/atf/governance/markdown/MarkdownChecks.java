package atf.governance.markdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Parameterized, renderer-neutral checks. A consumer supplies its policy and diagnostic wording. */
public final class MarkdownChecks {
    public record Check(String code, int line, String observed, String hint) { }
    public static List<Check> typedFences(MarkdownSource source) {
        var result = new ArrayList<Check>();
        for (var block : source.blocks()) {
            if (!block.language().matches("[A-Za-z][A-Za-z0-9_-]*")) result.add(new Check("DOC-FENCE-LANGUAGE", block.start(),
                "untyped or invalid fence identifier: " + block.language(), "use one portable language token"));
            if (!block.closed()) result.add(new Check("DOC-FENCE", block.start(), "unclosed code fence", "close the same marker kind at its opening length or longer"));
        }
        return List.copyOf(result);
    }
    public static List<Check> disclosures(MarkdownSource source) {
        var result = new ArrayList<Check>();
        source.problems().forEach(problem -> result.add(new Check(problem.code(), problem.line(), problem.observed(),
            "repair the Markdown structure before editing presentation")));
        for (var disclosure : source.disclosures()) {
            if (!disclosure.closed() || disclosure.start() < 1) result.add(new Check("DOC-DISCLOSURE", Math.max(1, disclosure.start()),
                "unbalanced details element", "match each opening details element with a closing element"));
            if (disclosure.label().isBlank()) result.add(new Check("DOC-SUMMARY", Math.max(1, disclosure.start()),
                "details has no visible summary", "give each disclosure one concise summary before its body"));
            if (disclosure.open()) result.add(new Check("DOC-DISCLOSURE", disclosure.start(),
                "disclosure is expanded by default", "remove the open attribute so optional detail remains collapsed"));
        }
        return List.copyOf(result);
    }
    public static List<Check> tables(MarkdownSource source) {
        var result = new ArrayList<Check>();
        for (var table : source.tables()) {
            int width = table.rows().getFirst().size();
            if (table.rows().getFirst().stream().anyMatch(String::isBlank)) result.add(new Check("DOC-TABLE-SHAPE", table.start(),
                "table has a blank header", "name every column so the table is independently understandable"));
            for (int row = 1; row < table.rows().size(); row++) if (table.rows().get(row).size() != width)
                result.add(new Check("DOC-TABLE-SHAPE", table.start() + row,
                    "table row has " + table.rows().get(row).size() + " cells instead of " + width,
                    "preserve header width; escape prose pipes and keep inline-code pipes inside their cell"));
        }
        return List.copyOf(result);
    }
    /** Checks one opted-in table for long visible runs. The budget counts code points, not pixels. */
    public static List<Check> tableFit(MarkdownSource.Table table, int maxRun) {
        return MarkdownTableFit.check(table, maxRun);
    }
    public static List<Check> prose(MarkdownSource source, int maxChars) {
        if (maxChars < 1) throw new IllegalArgumentException("GOV-PROSE: positive budget required");
        var result = new ArrayList<Check>(); var paragraph = new StringBuilder(); int start = 1;
        for (var line : source.lines()) {
            String text = line.text().trim();
            boolean boundary = text.isEmpty() || text.startsWith("#") || text.startsWith("|") || text.startsWith("<")
                || text.matches("(?:[-+*]|[0-9]+[.)])\\s+.*");
            if (boundary) {
                inspectParagraph(result, paragraph, start, maxChars); paragraph.setLength(0);
            } else {
                if (paragraph.isEmpty()) start = line.number(); else paragraph.append(' ');
                paragraph.append(text);
            }
        }
        inspectParagraph(result, paragraph, start, maxChars); return List.copyOf(result);
    }
    private static void inspectParagraph(List<Check> result, StringBuilder paragraph, int start, int maxChars) {
        if (paragraph.codePointCount(0, paragraph.length()) > maxChars) result.add(new Check("DOC-READING", start,
            "paragraph exceeds " + maxChars + " visible characters", "split the explanation into short prose, a diagram, a table or parallel bullets"));
    }
    public static List<Check> presentation(MarkdownSource source, Pattern forbidden) {
        return source.lines().stream().filter(line -> forbidden.matcher(MarkdownSource.maskInlineCode(line.text())).find())
            .map(line -> new Check("DOC-STYLE", line.number(), "presentational HTML in documentation",
                "use semantic Markdown and let the renderer own presentation")).toList();
    }
    public static List<Check> collapsedCommands(MarkdownSource source, Pattern command, Set<String> excludedLanguages) {
        var result = new ArrayList<Check>();
        command = Pattern.compile(command.pattern(), command.flags() | Pattern.MULTILINE);
        for (var block : source.blocks()) {
            if (excludedLanguages.stream().anyMatch(language -> language.equalsIgnoreCase(block.language()))) continue;
            if (command.matcher(block.body()).find() && source.disclosures().stream().noneMatch(disclosure ->
                disclosure.closed() && !disclosure.open() && !disclosure.label().isBlank()
                    && disclosure.start() < block.start() && disclosure.end() > block.end()))
                result.add(new Check("DOC-COMMAND", block.start(), "execution command outside a closed disclosure",
                    "move operational commands into a labelled details block closed by default"));
        }
        for (var line : source.lines()) if (command.matcher(line.text()).find() && source.disclosures().stream().noneMatch(disclosure ->
            disclosure.closed() && !disclosure.open() && !disclosure.label().isBlank()
                && disclosure.start() <= line.number() && disclosure.end() >= line.number()))
            result.add(new Check("DOC-COMMAND", line.number(), "execution command outside a closed disclosure",
                "move operational commands into a labelled details block closed by default"));
        return List.copyOf(result);
    }
    private MarkdownChecks() { }
}
