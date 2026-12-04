package atf.governance.documentation.tables;

import atf.governance.markdown.MarkdownSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static atf.governance.documentation.tables.EvidenceTableRules.Kind.BLANK_FIELD;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.DUPLICATE_KEY;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.INVALID_SEPARATOR;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.MISSING_KEY;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.MISSING_TABLE;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.ROW_WIDTH;
import static atf.governance.documentation.tables.EvidenceTableRules.Kind.SOURCE_LINK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EvidenceTableRulesTest {
    private static final String GUIDE = "docs/testing/Guide.md";
    private static final String HEADER = "| Operation | Component | Scenario | Owner |\n| --- | :--- | ---: | --- |\n";
    private static final String COMPONENT = "[Component](../../component/src/test/java/PortTest.java)";
    private static final String SCENARIO = "[Scenario](../../sample/src/test/java/FlowTest.java)";
    private static final String KEY = "\u0060write\u0060";
    private static final String ROW = "| " + KEY + " | " + COMPONENT + " | " + SCENARIO + " | Port |\n";
    private static final EvidenceTableRules.Profile PROFILE = new EvidenceTableRules.Profile(
            List.of(List.of("Operation", "Component", "Scenario", "Owner"),
                    List.of("Operație", "Componentă", "Scenariu", "Responsabil")),
            0, List.of(linkFor(1, "component"), linkFor(2, "sample")), List.of(3));

    @Test
    void anExampleTableOrUnownedRowCannotBorrowCoverage(@TempDir Path project) {
        assertFalse(Files.exists(project.resolve("component/src/test/java/PortTest.java")));
        assertTrue(inspect(project, HEADER + ROW).isEmpty());
        for (String decoy : List.of("\u0060\u0060\u0060markdown\n" + HEADER + ROW + "\u0060\u0060\u0060\n",
                "<!--\n" + HEADER + ROW + "-->\n",
                "<details>\n<summary>Example</summary>\n\n" + HEADER + ROW + "\n</details>\n",
                HEADER.replace("Component", "Context") + ROW)) {
            assertEquals(List.of(finding(MISSING_TABLE, 1, -1), finding(MISSING_KEY, 1, 0, "write")), inspect(project, decoy));
        }
        String literalKey = KEY.replace("\u0060", "\\" + "\u0060");
        assertEquals(List.of(finding(MISSING_KEY, 1, 0, "write")), inspect(project, HEADER + ROW.replace(KEY, literalKey)));
        assertEquals(List.of(finding(BLANK_FIELD, 3, 3, "write")), inspect(project, HEADER + ROW.replace("| Port |", "| |")));
        assertEquals(List.of(finding(DUPLICATE_KEY, 4, 0, "write")), inspect(project, HEADER + ROW + ROW));
        assertEquals(List.of(finding(DUPLICATE_KEY, 3, 0, "write")), inspect(project, HEADER + ROW.replace(KEY, KEY + ", " + KEY)));

        for (String decoy : List.of("../../component/src/test/java/PortTest.java", "\u0060" + COMPONENT + "\u0060",
                "!" + COMPONENT, COMPONENT.replace("../..", "https://mirror.invalid"),
                COMPONENT.replace("component", "unowned"), COMPONENT.replace("../..", "../../.."),
                COMPONENT.replace("../..", "%2e%2e/%2e%2e/%2e%2e"), COMPONENT.replace("PortTest", "Malformed%ZZ"))) {
            assertEquals(List.of(finding(SOURCE_LINK, 3, 1, "write")), inspect(project, HEADER + ROW.replace(COMPONENT, decoy)), decoy);
        }
        assertEquals(List.of(finding(SOURCE_LINK, 3, 2, "write")), inspect(project, HEADER + ROW.replace(SCENARIO, COMPONENT)));
        assertTrue(inspect(project, HEADER + ROW.replace(SCENARIO, COMPONENT + " and " + SCENARIO)).isEmpty());
    }

    @Test
    void malformedRowsAndDelimitersUsePhysicalLocations(@TempDir Path project) {
        String offset = "# Guide\n\n";
        assertEquals(List.of(finding(ROW_WIDTH, 5, -1), finding(MISSING_KEY, 3, 0, "write")),
                inspect(project, (offset + HEADER + ROW.replace(" | Port", "")).replace("\n", "\r\n")));
        assertEquals(List.of(finding(INVALID_SEPARATOR, 4, -1), finding(MISSING_KEY, 3, 0, "write")),
                inspect(project, offset + HEADER.replace(":---", "content") + ROW));

        String translated = HEADER.replace("Operation", "Operație").replace("Component", "Componentă")
                .replace("Scenario", "Scenariu").replace("Owner", "Responsabil");
        String twoKeys = ROW.replace(KEY, KEY + ", \u0060read\u0060");
        assertTrue(EvidenceTableRules.inspect(project, GUIDE, MarkdownSource.parse(translated + twoKeys),
                PROFILE, Set.of("write", "read")).isEmpty());
        assertEquals(List.of(finding(MISSING_KEY, 1, 0, "read")), EvidenceTableRules.inspect(
                project, GUIDE, MarkdownSource.parse(translated + ROW), PROFILE, Set.of("write", "read")));
    }

    @Test
    void explicitTablePoliciesRefuseAmbiguousInputs(@TempDir Path project) {
        assertThrows(IllegalArgumentException.class, () -> EvidenceTableRules.inspect(
                project, "../Guide.md", MarkdownSource.parse(HEADER + ROW), PROFILE, Set.of("write")));
        assertThrows(IllegalArgumentException.class, () -> EvidenceTableRules.inspect(
                project, GUIDE, MarkdownSource.parse(HEADER + ROW), PROFILE, Set.of()));
        assertThrows(IllegalArgumentException.class, () -> new EvidenceTableRules.Profile(
                List.of(List.of("Key", "Evidence")), 0, List.of(linkFor(0, "component")), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new EvidenceTableRules.Profile(
                List.of(List.of("Key", "Evidence"), List.of("Cheie")), 0, List.of(linkFor(1, "component")), List.of()));
    }

    private static EvidenceTableRules.LinkColumn linkFor(int column, String owner) {
        return new EvidenceTableRules.LinkColumn(column, path -> path.startsWith(Path.of(owner, "src", "test", "java"))
                && path.getFileName().toString().endsWith(".java"));
    }

    private static List<EvidenceTableRules.Finding> inspect(Path project, String text) {
        return EvidenceTableRules.inspect(project, GUIDE, MarkdownSource.parse(text), PROFILE, Set.of("write"));
    }

    private static EvidenceTableRules.Finding finding(EvidenceTableRules.Kind kind, int line, int column, String... keys) {
        return new EvidenceTableRules.Finding(kind, line, column, List.of(keys));
    }
}
