package atf.governance.markdown;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisibleSectionTest {
    private static final String ANCHOR = "<a id=\"execution\"></a>\n";
    private static final String TABLE = "\n| Selection | Source |\n|---|---|\n| Default | pom.xml |\n\n";
    private static final String MERMAID = "\n~~~mermaid\nflowchart LR\n    A --> B\n~~~\n\n";

    @Test
    void includesChildHeadingsAndStopsAtTheNextPeerOrParent() {
        var source = MarkdownSource.parse(ANCHOR + "<a id=\"alias\"></a>\n\n### Execution\n"
                + "#### Local setup\n" + TABLE + MERMAID + "## Another owner\n" + TABLE + MERMAID);
        var section = VisibleSection.find(source, "execution").orElseThrow();

        assertEquals(4, section.headingLine());
        assertEquals(17, section.endExclusive());
        assertEquals(1, section.tables().size());
        assertEquals(1, section.blocks().size());
        assertEquals(section, VisibleSection.find(source, "alias").orElseThrow());
    }

    @Test
    void rejectsTableAndDiagramMovedToTheNextSection() {
        var section = VisibleSection.find(MarkdownSource.parse(ANCHOR + "## Execution\n\n"
                + "## Another owner\n" + TABLE + MERMAID), "execution").orElseThrow();

        assertTrue(section.tables().isEmpty());
        assertTrue(section.blocks().isEmpty());
    }

    @Test
    void ignoresDisclosuresFencesCommentsIndentedCodeAndUnstructuredPipeRows() {
        String contents = "<details>\n<summary>Example</summary>\n" + TABLE + MERMAID + "</details>\n"
                + "~~~markdown\n" + TABLE + "## Fake boundary\n~~~\n"
                + "<!--\n" + TABLE + "## Comment boundary\n-->\n"
                + TABLE.replaceAll("(?m)^\\|", "    |")
                + "| Also not a table |\n| no separator |\n";
        var section = VisibleSection.find(MarkdownSource.parse(ANCHOR + "## Execution\n\n" + contents
                + "\n" + TABLE), "execution").orElseThrow();

        assertEquals(1, section.tables().size());
        assertEquals(1, section.blocks().size());
        assertEquals("markdown", section.blocks().getFirst().language());
    }

    @Test
    void requiresAnUnambiguousVisibleAnchorImmediatelyBeforeTheHeading() {
        for (String invalid : new String[] {
                "<!--\n" + ANCHOR + "-->\n## Execution\n",
                "<details>\n<summary>Example</summary>\n\n" + ANCHOR + "## Execution\n\n</details>\n",
                "~~~markdown\n" + ANCHOR + "## Execution\n~~~\n",
                "    " + ANCHOR + "\n## Execution\n",
                ANCHOR + "Detached text\n\n## Execution\n",
                ANCHOR + MERMAID + "## Execution\n",
                ANCHOR + "## Execution\n\n" + ANCHOR + "## Repeated\n"}) {
            assertTrue(VisibleSection.find(MarkdownSource.parse(invalid), "execution").isEmpty(), invalid);
        }
    }
}
