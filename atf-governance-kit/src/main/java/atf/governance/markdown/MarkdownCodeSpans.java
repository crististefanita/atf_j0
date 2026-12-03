package atf.governance.markdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Matching backtick-run facts preserve physical lines and UTF-16 offsets, including multiline code spans. */
public final class MarkdownCodeSpans {
    public record Span(int opening, int contentStart, int contentEnd, int end) { }

    private MarkdownCodeSpans() { }

    public static List<Span> ranges(String source) {
        Objects.requireNonNull(source, "source");
        var spans = new ArrayList<Span>();
        for (int cursor = 0; cursor < source.length();) {
            if (source.charAt(cursor) != '\u0060' || escaped(source, cursor)) { cursor++; continue; }
            int opening = cursor;
            while (cursor < source.length() && source.charAt(cursor) == '\u0060') cursor++;
            int length = cursor - opening;
            int search = cursor, end = -1, contentEnd = -1;
            while (search < source.length()) {
                if (source.charAt(search) != '\u0060') { search++; continue; }
                int run = search;
                while (search < source.length() && source.charAt(search) == '\u0060') search++;
                if (search - run == length) { end = search; contentEnd = run; break; }
            }
            if (end < 0) continue;
            spans.add(new Span(opening, cursor, contentEnd, end));
            cursor = end;
        }
        return List.copyOf(spans);
    }

    public static String mask(String source) {
        char[] visible = source.toCharArray();
        for (Span span : ranges(source)) mask(visible, span.opening(), span.end());
        return new String(visible);
    }

    public static List<String> withoutInlineCode(List<String> lines) {
        return List.of(mask(String.join("\n", lines)).split("\n", -1));
    }

    public static boolean escaped(String source, int index) {
        int slashes = 0;
        while (index > 0 && source.charAt(--index) == '\\') slashes++;
        return slashes % 2 != 0;
    }

    public static void mask(char[] text, int start, int end) {
        for (int index = start; index < end; index++) if (text[index] != '\n' && text[index] != '\r') text[index] = ' ';
    }
}
