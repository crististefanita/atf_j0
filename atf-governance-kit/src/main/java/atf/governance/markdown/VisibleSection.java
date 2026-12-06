package atf.governance.markdown;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** An explicit anchor's ATX section, with one-based physical coordinates and top-level evidence. */
public record VisibleSection(int headingLine, int endExclusive,
                             List<MarkdownSource.Block> blocks, List<MarkdownSource.Table> tables) {
    private static final Pattern ANCHOR = Pattern.compile("^ {0,3}<a id=\"([^\"]+)\"></a>[ \t]*$");
    private static final Pattern HEADING = Pattern.compile("^ {0,3}(#{1,6})[ \t]+\\S");
    private static final Pattern TABLE_LINE = Pattern.compile("^ {0,3}\\|");
    private static final Pattern SEPARATOR = Pattern.compile(":?-+:?");

    public VisibleSection {
        blocks = List.copyOf(blocks);
        tables = List.copyOf(tables);
    }

    /**
     * Resolve a standalone explicit anchor immediately before an ATX heading. Blank lines and
     * anchor aliases may intervene. The next top-level heading of the same or higher rank ends
     * the section. Disclosures and code examples cannot supply an anchor, heading or table.
     */
    public static Optional<VisibleSection> find(MarkdownSource source, String anchor) {
        var anchors = source.lines().stream().filter(line -> line.depth() == 0)
                .filter(line -> anchor.equals(anchorId(line))).toList();
        if (anchors.size() != 1) return Optional.empty();

        var lines = source.lines();
        int marker = anchors.getFirst().number();
        var heading = lines.subList(marker, lines.size()).stream()
                .filter(line -> !line.text().isBlank() && anchorId(line) == null)
                .findFirst();
        if (heading.isEmpty()) return Optional.empty();

        int start = heading.get().number();
        int rank = headingRank(heading.get());
        if (rank == 0 || source.blocks().stream().anyMatch(block -> block.start() > marker && block.start() < start))
            return Optional.empty();

        int end = lines.subList(start, lines.size()).stream()
                .filter(line -> headingRank(line) > 0 && headingRank(line) <= rank)
                .mapToInt(MarkdownSource.Line::number).findFirst().orElse(lines.size() + 1);
        var blocks = source.blocks().stream().filter(block -> block.closed()
                && block.start() > start && block.end() < end && lines.get(block.start() - 1).depth() == 0).toList();
        var tables = source.tables().stream().filter(table -> table.start() > start && table.end() < end
                && isVisibleTable(table, lines)).toList();
        return Optional.of(new VisibleSection(start, end, blocks, tables));
    }

    private static String anchorId(MarkdownSource.Line line) {
        var anchor = ANCHOR.matcher(line.text());
        return anchor.matches() ? anchor.group(1) : null;
    }

    private static int headingRank(MarkdownSource.Line line) {
        var heading = HEADING.matcher(line.text());
        return line.depth() == 0 && heading.find() ? heading.group(1).length() : 0;
    }

    private static boolean isVisibleTable(MarkdownSource.Table table, List<MarkdownSource.Line> lines) {
        var rows = table.rows();
        return rows.size() >= 2 && rows.getFirst().size() == rows.get(1).size()
                && rows.get(1).stream().allMatch(cell -> SEPARATOR.matcher(cell).matches())
                && lines.subList(table.start() - 1, table.end()).stream()
                .allMatch(line -> line.depth() == 0 && TABLE_LINE.matcher(line.text()).find());
    }
}
