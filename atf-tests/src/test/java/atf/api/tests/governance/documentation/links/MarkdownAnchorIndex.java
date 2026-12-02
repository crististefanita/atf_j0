package atf.api.tests.governance.documentation.links;

import java.util.List;
import java.util.Set;

/** Native compatibility entry point; the common library owns Markdown parsing. */
public final class MarkdownAnchorIndex {
    public static List<String> withoutFences(List<String> lines) {
        return atf.governance.documentation.links.MarkdownAnchorIndex.withoutFences(lines);
    }

    public static Set<String> anchors(List<String> lines) {
        return atf.governance.documentation.links.MarkdownAnchorIndex.anchors(lines);
    }

    private MarkdownAnchorIndex() { }
}
