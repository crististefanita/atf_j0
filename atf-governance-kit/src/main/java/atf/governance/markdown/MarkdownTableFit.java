package atf.governance.markdown;

import atf.governance.documentation.links.MarkdownLinkSyntax;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MarkdownTableFit {
    private static final Pattern DELIMITER = Pattern.compile(":?-+:?");
    private static final Pattern RUN = Pattern.compile("[^\\p{javaWhitespace}\\u200b]+");
    private static final Pattern BREAK = Pattern.compile("(?i)<(?:br|wbr)\\s*/?>");
    private static final Pattern TAG = Pattern.compile("</?[A-Za-z][A-Za-z0-9-]*(?:\\s+[^<>]*)?\\s*/?>");
    private static final Pattern EMPHASIS = Pattern.compile("(?<!\\w)(\\*{1,3}|_{1,3}|~~)(?=\\S)(.+?)(?<=\\S)\\1(?!\\w)");
    private static final Pattern ESCAPE = Pattern.compile("\\\\(\\p{Punct})");
    private static final Pattern ENTITY = Pattern.compile("&(?:#([0-9]{1,7})|#[xX]([0-9A-Fa-f]{1,6})|(amp|lt|gt|quot|apos|nbsp));");

    private MarkdownTableFit() { }

    static List<MarkdownChecks.Check> check(MarkdownSource.Table table, int maxRun) {
        if (maxRun < 1) throw new IllegalArgumentException("GOV-DOC-TABLE-FIT: positive run budget required");
        List<List<String>> rows = table.rows();
        if (rows.size() < 2 || rows.get(1).size() != rows.getFirst().size()
                || !rows.get(1).stream().allMatch(cell -> DELIMITER.matcher(cell).matches())) return List.of();

        var findings = new ArrayList<MarkdownChecks.Check>();
        for (int row = 0; row < rows.size(); row++) {
            if (row == 1) continue;
            List<String> cells = rows.get(row);
            for (int column = 0; column < cells.size(); column++) {
                int longest = RUN.matcher(visibleText(cells.get(column))).results()
                        .map(MatchResult::group).mapToInt(text -> text.codePointCount(0, text.length())).max().orElse(0);
                if (longest > maxRun) findings.add(new MarkdownChecks.Check("DOC-TABLE-FIT", table.start() + row,
                        "column %d contains a visible run of %d characters (limit %d)".formatted(column + 1, longest, maxRun),
                        "use a short label or move the selector, URL or command below the table"));
            }
        }
        return List.copyOf(findings);
    }

    private static String visibleText(String cell) {
        String text = inlineLinkLabels(cell);
        var visible = new StringBuilder();
        int cursor = 0;
        for (var code : MarkdownCodeSpans.ranges(text)) {
            visible.append(prose(text.substring(cursor, code.opening())));
            visible.append(text.substring(code.contentStart(), code.contentEnd()).replace("\\|", "|"));
            cursor = code.end();
        }
        return visible.append(prose(text.substring(cursor))).toString();
    }

    private static String inlineLinkLabels(String cell) {
        var links = MarkdownLinkSyntax.INLINE.matcher(MarkdownCodeSpans.mask(cell));
        var labels = new StringBuilder();
        int cursor = 0;
        while (links.find()) {
            if (MarkdownCodeSpans.escaped(cell, links.start())) continue;
            int start = links.start();
            if (start > cursor && cell.charAt(start - 1) == '!' && !MarkdownCodeSpans.escaped(cell, start - 1)) start--;
            labels.append(cell, cursor, start).append(cell, links.start() + 1, links.start(1) - 2);
            cursor = links.end();
        }
        return labels.append(cell, cursor, cell.length()).toString();
    }

    private static String prose(String text) {
        String withBreaks = BREAK.matcher(text).replaceAll(" ");
        String untagged = TAG.matcher(withBreaks).replaceAll("");
        String plain = EMPHASIS.matcher(untagged).replaceAll("$2");
        return ENTITY.matcher(ESCAPE.matcher(plain).replaceAll("$1"))
                .replaceAll(match -> Matcher.quoteReplacement(decodeEntity(match)));
    }

    private static String decodeEntity(MatchResult match) {
        if (match.group(3) != null) return switch (match.group(3)) {
            case "amp" -> "&";
            case "lt" -> "<";
            case "gt" -> ">";
            case "quot" -> "\"";
            case "apos" -> "'";
            default -> "\u00a0";
        };
        int point = match.group(1) != null ? Integer.parseInt(match.group(1)) : Integer.parseInt(match.group(2), 16);
        return Character.isValidCodePoint(point) && (point < Character.MIN_SURROGATE || point > Character.MAX_SURROGATE)
                ? Character.toString(point) : "\ufffd";
    }
}
