package atf.governance.documentation.links;

import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownReferences;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** One extractor for simple legacy links and full/collapsed/image reference forms. */
public final class MarkdownLinkSyntax {
    public enum Mode { INLINE_ONLY, REFERENCES }
    public static final Pattern INLINE = Pattern.compile("\\[[^]\\r\\n]+]\\((<[^>]+>|(?:[^()\\r\\n]|\\([^()\\r\\n]*\\))+)\\)");
    public static final Pattern DEFINITION = MarkdownReferences.DEFINITION;
    private static final Pattern LINK_LABEL = Pattern.compile("!?" + INLINE.pattern() + "|" + MarkdownReferences.REFERENCE.pattern());
    private static final Pattern LEGACY = Pattern.compile("\\[[^\\]]+\\]\\(([^)]+)\\)");
    public record MissingReference(int line, String identity) { }
    public record Inventory(List<DocumentationLocalLinks.Destination> targets, List<MissingReference> missing) {
        public Inventory { targets = List.copyOf(targets); missing = List.copyOf(missing); }
    }

    private MarkdownLinkSyntax() { }

    public static Inventory extract(List<String> lines, Mode mode, boolean images, boolean maskInlineCode) {
        var visible = MarkdownSource.parse(String.join("\n", lines)).visibleLines();
        if (maskInlineCode) visible = MarkdownCodeSpans.withoutInlineCode(visible);
        var targets = new ArrayList<DocumentationLocalLinks.Destination>();
        var missing = new ArrayList<MissingReference>();
        var definitions = new HashSet<String>();
        if (mode == Mode.REFERENCES) for (int index = 0; index < visible.size(); index++) {
            var definition = DEFINITION.matcher(visible.get(index));
            if (!definition.matches()) continue;
            definitions.add(MarkdownReferences.referenceId(definition.group(1)));
            targets.add(new DocumentationLocalLinks.Destination(index + 1, definition.group(2) == null ? definition.group(3) : definition.group(2)));
        }
        for (int index = 0; index < visible.size(); index++) {
            String line = visible.get(index);
            if (mode == Mode.REFERENCES && DEFINITION.matcher(line).matches()) continue;
            var links = (mode == Mode.REFERENCES ? INLINE : LEGACY).matcher(line);
            var inline = new ArrayList<int[]>();
            while (links.find()) {
                if (!images && links.start() > 0 && line.charAt(links.start() - 1) == '!') continue;
                if (mode == Mode.REFERENCES && MarkdownCodeSpans.escaped(line, links.start())) continue;
                inline.add(new int[] {links.start(), links.end()});
                String target = links.group(1).strip();
                if (mode == Mode.REFERENCES) {
                    if (target.startsWith("<")) target = target.substring(1, target.indexOf('>'));
                    else target = target.replaceFirst("\\s+[\"'].*$", "");
                }
                targets.add(new DocumentationLocalLinks.Destination(index + 1, target));
            }
            if (mode != Mode.REFERENCES) continue;
            var references = MarkdownReferences.REFERENCE.matcher(line);
            while (references.find()) {
                if (!images && references.group().startsWith("!")) continue;
                if (MarkdownCodeSpans.escaped(line, references.start())) continue;
                int start = references.start();
                if (inline.stream().anyMatch(span -> start >= span[0] && start < span[1])) continue;
                if (references.group(2) != null) {
                    String id = references.group(2).isEmpty() ? references.group(1) : references.group(2);
                    if (!definitions.contains(MarkdownReferences.referenceId(id))) missing.add(new MissingReference(index + 1, id));
                }
            }
        }
        return new Inventory(targets, missing);
    }

    /** Projects inline and resolved reference links to their authored labels, preserving inline code and literal references. */
    public static String projectLabels(String source, Set<String> referenceIds) {
        var links = LINK_LABEL.matcher(MarkdownCodeSpans.mask(source));
        var labels = new StringBuilder();
        int cursor = 0;
        int next = 0;
        while (links.find(next)) {
            boolean inline = links.group(1) != null;
            int prefixLength = source.charAt(links.start()) == '!' ? 2 : 1;
            int labelStart = inline ? links.start() + prefixLength : links.start(2);
            int labelEnd = inline ? links.start(1) - 2 : links.end(2);
            int opening = labelStart - 1;
            next = opening + 1;
            if (MarkdownCodeSpans.escaped(source, opening)) continue;
            if (!inline) {
                String id = links.start(3) >= 0 && links.start(3) != links.end(3)
                        ? source.substring(links.start(3), links.end(3)) : source.substring(labelStart, labelEnd);
                if (!referenceIds.contains(MarkdownReferences.referenceId(id))) continue;
            }

            int start = opening;
            if (start > cursor && source.charAt(start - 1) == '!' && !MarkdownCodeSpans.escaped(source, start - 1)) start--;
            labels.append(source, cursor, start).append(source, labelStart, labelEnd);
            cursor = links.end();
            next = cursor;
        }
        return labels.append(source, cursor, source.length()).toString();
    }
}
