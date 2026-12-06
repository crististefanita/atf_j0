package atf.governance.markdown;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** Shared lexical view with physical positions; it does not pretend to be a complete Markdown renderer. */
public record MarkdownSource(List<Line> lines, List<Block> blocks, List<Disclosure> disclosures, List<Table> tables, List<Problem> problems) {
    public record Problem(String code, int line, String observed) { }
    public MarkdownSource(List<Line> lines, List<Block> blocks, List<Disclosure> disclosures, List<Table> tables) { this(lines, blocks, disclosures, tables, List.of()); }
    public record Line(int number, String text, int depth) { }
    public record Block(int start, int end, String language, String body, String source, boolean closed) { }
    public record Disclosure(int start, int end, int depth, String label, List<String> body,
                             boolean open, boolean closed, boolean nested) {
        public Disclosure { body = List.copyOf(body); }
    }
    public record Table(int start, int end, List<List<String>> rows, Set<String> referenceIds) {
        public Table(int start, int end, List<List<String>> rows) { this(start, end, rows, Set.of()); }

        public Table {
            rows = rows.stream().map(List::copyOf).toList();
            referenceIds = Set.copyOf(referenceIds);
        }
    }
    public MarkdownSource { lines = List.copyOf(lines); blocks = List.copyOf(blocks); disclosures = List.copyOf(disclosures); tables = List.copyOf(tables); problems = List.copyOf(problems); }
    public List<String> visibleLines() { return lines.stream().map(Line::text).toList(); }
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$");
    private static final class Open {
        int start, depth; String label = ""; boolean open, nested, summarySeen, summaryOpen, bodySeen;
        List<String> body = new ArrayList<>();
        Open(int start, int depth, boolean open) { this.start = start; this.depth = depth; this.open = open; }
    }
    /** Stateful HTML-comment reader; inline code remains literal. Fence ownership belongs to parse(). */
    public static final class Reader {
        private boolean comment;
        public boolean closed() { return !comment; }
        public String visible(String source) {
            Objects.requireNonNull(source); var result = new StringBuilder(); int ticks = 0;
            for (int i = 0; i < source.length();) {
                if (!comment && source.charAt(i) == '`') {
                    int end = i; while (end < source.length() && source.charAt(end) == '`') end++;
                    int length = end - i; ticks = ticks == 0 ? length : ticks == length ? 0 : ticks;
                    result.append(source, i, end); i = end;
                } else if (ticks == 0 && !comment && source.startsWith("<!--", i)) { comment = true; i += 4; }
                else if (comment && source.startsWith("-->", i)) { comment = false; i += 3; }
                else { if (!comment) result.append(source.charAt(i)); i++; }
            }
            return result.toString();
        }
    }
    public static MarkdownSource parse(String text) {
        var physical = List.of(Objects.requireNonNull(text).replace("\r\n", "\n").split("\n", -1));
        var lines = new ArrayList<Line>(); var blocks = new ArrayList<Block>(); var disclosures = new ArrayList<Disclosure>();
        var problems = new ArrayList<Problem>();
        var stack = new ArrayDeque<Open>(); var reader = new Reader();
        String marker = null, language = ""; int blockStart = 0; var body = new ArrayList<String>(); var original = new ArrayList<String>();
        for (int index = 0; index < physical.size(); index++) {
            String source = physical.get(index); int number = index + 1;
            if (marker != null) {
                for (Open current : stack) current.body.add(source);
                original.add(source); lines.add(new Line(number, "", stack.size()));
                if (source.trim().matches(Pattern.quote(marker.substring(0, 1)) + "{" + marker.length() + ",}\\s*")) {
                    blocks.add(new Block(blockStart, number, language, String.join("\n", body), String.join("\n", original), true));
                    marker = null; body.clear(); original.clear();
                } else body.add(source);
                continue;
            }
            String visible = reader.visible(source); var opening = FENCE.matcher(visible);
            if (opening.matches()) {
                for (Open current : stack) current.body.add(source);
                marker = opening.group(1); language = opening.group(2).trim(); blockStart = number; original.add(source);
                lines.add(new Line(number, "", stack.size())); continue;
            }
            lines.add(new Line(number, visible, stack.size())); String structural = maskInlineCode(visible);
            var tags = Pattern.compile("(?i)<details\\b[^>]*>|</details\\s*>|<summary\\b[^>]*>|</summary\\s*>").matcher(structural);
            int previous = 0;
            while (tags.find()) {
                appendBody(stack, visible.substring(previous, tags.start()), false);
                String tag = tags.group();
                if (tag.matches("(?i)<details\\b[^>]*>")) {
                    if (!stack.isEmpty()) stack.peek().nested = true;
                    stack.push(new Open(number, stack.size(), hasAttribute(tag, "open")));
                } else if (tag.matches("(?i)<summary\\b.*")) {
                    if (stack.isEmpty()) problems.add(new Problem("DOC-SUMMARY", number, "summary outside details"));
                    else {
                        Open current = stack.peek();
                        if (current.summarySeen || current.bodySeen) {
                            problems.add(new Problem("DOC-SUMMARY", number, "summary is duplicated or appears after body content"));
                            current.nested = true;
                        }
                        current.summarySeen = true; current.summaryOpen = true;
                    }
                } else if (tag.matches("(?i)</summary\\s*>")) {
                    if (stack.isEmpty() || !stack.peek().summaryOpen)
                        problems.add(new Problem("DOC-SUMMARY", number, "unmatched closing summary element"));
                    else stack.peek().summaryOpen = false;
                } else if (stack.isEmpty()) problems.add(new Problem("DOC-DISCLOSURE", number, "unmatched closing details element"));
                else {
                    Open current = stack.pop();
                    if (current.summaryOpen) {
                        problems.add(new Problem("DOC-SUMMARY", number, "summary element is not closed before details"));
                        current.nested = true;
                    }
                    disclosures.add(new Disclosure(current.start, number, current.depth, current.label.strip(), current.body, current.open, true, current.nested));
                }
                previous = tags.end();
            }
            appendBody(stack, visible.substring(previous), previous == 0);
        }
        if (marker != null) blocks.add(new Block(blockStart, physical.size(), language, String.join("\n", body), String.join("\n", original), false));
        for (Open current : stack) {
            if (current.summaryOpen) problems.add(new Problem("DOC-SUMMARY", physical.size(), "unterminated summary element"));
            disclosures.add(new Disclosure(current.start, physical.size(), current.depth, current.label.strip(), current.body, current.open, false, current.nested));
        }
        disclosures.sort(java.util.Comparator.comparingInt(Disclosure::start)); var tables = new ArrayList<Table>();
        Set<String> referenceIds = MarkdownReferences.definedIn(lines);
        for (int index = 0; index < lines.size(); index++) if (lines.get(index).text().trim().startsWith("|")) {
            int start = index; var rows = new ArrayList<List<String>>();
            do { rows.add(tableCells(lines.get(index).text())); index++; } while (index < lines.size() && lines.get(index).text().trim().startsWith("|"));
            tables.add(new Table(start + 1, index, rows, referenceIds)); index--;
        }
        if (!reader.closed()) problems.add(new Problem("DOC-COMMENT", physical.size(), "unterminated HTML comment"));
        return new MarkdownSource(lines, blocks, disclosures, tables, problems);
    }
    private static void appendBody(ArrayDeque<Open> stack, String text, boolean preserveBlank) {
        if (text.isBlank() && !preserveBlank) return;
        for (Open current : stack) {
            if (current.summaryOpen) current.label += " " + text.replaceAll("<[^>]+>", "").strip();
            else { current.body.add(text); if (!text.isBlank()) current.bodySeen = true; }
        }
    }
    public static boolean hasAttribute(String tag, String wanted) {
        var attributes = Pattern.compile("([^\\s\"'<>/=]+)(?:\\s*=\\s*(?:\"[^\"]*\"|'[^']*'|[^\\s\"'=<>`]+))?")
            .matcher(tag.substring(tag.indexOf(' ') < 0 ? tag.length() - 1 : tag.indexOf(' ')));
        while (attributes.find()) if (attributes.group(1).equalsIgnoreCase(wanted)) return true;
        return false;
    }
    public static String maskInlineCode(String line) {
        return MarkdownCodeSpans.mask(line);
    }
    public static List<String> tableCells(String source) {
        String line = source.trim(); if (line.startsWith("|")) line = line.substring(1);
        if (line.endsWith("|")) {
            int escaped = 0; for (int index = line.length() - 2; index >= 0 && line.charAt(index) == '\\'; index--) escaped++;
            if (escaped % 2 == 0) line = line.substring(0, line.length() - 1);
        }
        var cells = new ArrayList<String>(); var cell = new StringBuilder(); int ticks = 0, slashes = 0;
        for (int i = 0; i < line.length();) {
            char current = line.charAt(i);
            if (current == '`' && slashes % 2 == 0) {
                int end = i; while (end < line.length() && line.charAt(end) == '`') end++;
                int count = end - i; ticks = ticks == 0 ? count : ticks == count ? 0 : ticks;
                cell.append(line, i, end); i = end; slashes = 0;
            } else if (current == '|' && slashes % 2 == 0 && ticks == 0) { cells.add(cell.toString().trim()); cell.setLength(0); i++; slashes = 0; }
            else { cell.append(current); slashes = current == '\\' ? slashes + 1 : 0; i++; }
        }
        cells.add(cell.toString().trim()); return List.copyOf(cells);
    }
}
