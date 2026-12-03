package atf.governance.markdown;

import atf.governance.documentation.links.MarkdownAnchorIndex;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarkdownCodeSpansTest {
    @Test void matchingRunsMayContainDifferentTicksAndCrossPhysicalLines() {
        String source = "before \u0060\u0060literal \u0060 tick\nsecond\u0060\u0060 after";
        var spans = MarkdownCodeSpans.ranges(source);
        assertEquals(1, spans.size());
        assertEquals("literal \u0060 tick\nsecond", source.substring(spans.get(0).contentStart(), spans.get(0).contentEnd()));
        assertEquals(source.length(), MarkdownCodeSpans.mask(source).length());
        assertEquals(1, MarkdownCodeSpans.mask(source).chars().filter(value -> value == '\n').count());
        assertThrows(UnsupportedOperationException.class, () -> spans.add(spans.get(0)));
    }

    @Test void escapedOpeningsAndUnmatchedRunsRemainNarrative() {
        assertEquals("\\\u0060prose", MarkdownCodeSpans.mask("\\\u0060prose"));
        assertEquals("\u0060\u0060unfinished\u0060", MarkdownCodeSpans.mask("\u0060\u0060unfinished\u0060"));
        assertEquals("        ", MarkdownCodeSpans.mask("\u0060closed\u0060"));
    }

    @Test void multilineSummaryOwnershipAgreesAcrossLexicalAndStructureGates() {
        String valid = "<details>\n<summary>\n<strong>Legend: shared ownership</strong>\n</summary>\n\n- Arrows describe owned calls.\n- Nodes identify actual participants.\n</details>";
        var source = MarkdownSource.parse(valid);
        assertEquals("Legend: shared ownership", source.disclosures().get(0).label());
        assertEquals(1, source.disclosures().get(0).start());
        assertEquals(8, source.disclosures().get(0).end());
        assertTrue(MarkdownChecks.disclosures(source).isEmpty());
        assertFalse(MarkdownChecks.disclosures(MarkdownSource.parse(valid.replace("</summary>", ""))).isEmpty());
        assertFalse(MarkdownChecks.disclosures(MarkdownSource.parse(valid.replace("<summary>", "Body before label\n<summary>"))).isEmpty());
        assertFalse(MarkdownChecks.disclosures(MarkdownSource.parse(valid.replace("</summary>", "</summary><summary>Duplicate</summary>"))).isEmpty());
    }

    @Test void quotedGraphNodesShareTheCommentAndQuoteProjection() {
        String source = "%% Hidden[\"Fake\"]\nflowchart LR\n"
                + "A[\"Business %% context\"] -->|uses| B{\"Decision<br/>rule\"}\n"
                + "C[\"Literal --> token\"] -->|audits| D[\"Evidence\"]";
        var labels = MermaidGraph.quotedNodeLabels(source);
        assertEquals(List.of("A", "B", "C", "D"), labels.stream().map(MermaidGraph.NodeLabel::id).toList());
        assertEquals(List.of(3, 3, 4, 4), labels.stream().map(MermaidGraph.NodeLabel::line).toList());
        assertEquals("Business %% context", labels.get(0).label());
        assertEquals(2, MermaidGraph.parse(source).edges().size());
        assertThrows(UnsupportedOperationException.class, () -> labels.clear());
        assertTrue(MermaidGraph.quotedNodeLabels("A[Unquoted] %% B[\"Hidden\"]").isEmpty());
        assertEquals(1, MermaidGraph.quotedNodeLabels("A[\"Repaired\"]").size());
    }

    @Test void anchorsKeepHeadingCodeTextButDoNotAdmitMultilineOrEscapedExamples() {
        assertEquals(Set.of("visible", "api-request"), MarkdownAnchorIndex.anchors(List.of(
                "\u0060sample", "## Hidden", "<a id=\"hidden\"></a>", "sample\u0060", "\\<a id=\"escaped\"></a>",
                "## Visible", "## API \u0060request\u0060")));
        assertEquals(Set.of("hidden", "visible"), MarkdownAnchorIndex.anchors(List.of("## Hidden", "## Visible")));
    }
}
