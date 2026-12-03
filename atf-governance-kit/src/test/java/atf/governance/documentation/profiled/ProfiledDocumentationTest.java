package atf.governance.documentation.profiled;

import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.documentation.profiled.DocumentationParityRules;
import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownSource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfiledDocumentationTest {
    @Test void editionProjectionRetainsCommandsNumbersAndGraphTopologyWhileLabelsTranslate() {
        String first = "# Reader\n```powershell\nnode build.mjs --strict\n```\n| Count |\n|---|\n| 12 |\n"
                + "```mermaid\nflowchart LR\nA[\"Owner\"] --> B[\"Review\"] --> C[\"Proof\"]\n```\n";
        String translated = first.replace("Reader", "Cititor").replace("Owner", "Responsabil").replace("Review", "Revizie").replace("Proof", "Dovadă");
        var profile = new DocumentationParityRules.Profile(true, true, true, true);
        assertTrue(DocumentationParityRules.inspect(MarkdownSource.parse(first), MarkdownSource.parse(translated), profile).isEmpty());
        var language = new EditionLanguageRules.Profile(profile, Pattern.compile("[ăâîșț]"), Pattern.compile("^(?:#|\\||<)"), 120, List.of());
        assertFalse(EditionLanguageRules.inspect(Map.of(), Map.of(), language).isEmpty());
        for (String changed : List.of(translated.replace("--strict", "--skip"), translated.replace("12", "13"), translated.replace("B[", "D[")))
            assertFalse(DocumentationParityRules.inspect(MarkdownSource.parse(first), MarkdownSource.parse(changed), profile).isEmpty());
        assertTrue(DocumentationParityRules.inspect(MarkdownSource.parse(first), MarkdownSource.parse(translated), profile).isEmpty());
    }

    @Test void localLegendBudgetsRejectBorrowedOrDecorativeSupportAndAcceptTheRepair() {
        var flow = new DiagramSupportRules.FlowProfile(Set.of("flowchart", "graph"), Set.of("LR"), 3, 2, 3, false);
        var support = new DiagramSupportRules.SupportProfile(Pattern.compile("^Legend"), Pattern.compile("^References"), 2, 3, 100, true, true);
        String valid = "```mermaid\nflowchart LR\nA --> B --> C\n```\n"
                + "<details>\n<summary>Legend</summary>\n\n- Owners supply inputs.\n- Arrows describe the review.\n\n</details>\n"
                + "<details>\n<summary>References</summary>\n\n[Owner](README.md)\n\n</details>\n";
        assertTrue(DiagramSupportRules.inspect(MarkdownSource.parse(valid), flow, support).isEmpty());
        for (String changed : List.of(valid.replace("A --> B --> C", "A"), valid.replace("flowchart LR", "flowchart TD"),
                valid.replace("- Owners supply inputs.", "A plain paragraph."), valid.replace("<details>", "<details open>"),
                valid.replace("[Owner](README.md)", "`[Owner](README.md)`")))
            assertFalse(DiagramSupportRules.inspect(MarkdownSource.parse(changed), flow, support).isEmpty());
        assertTrue(DiagramSupportRules.inspect(MarkdownSource.parse(valid), flow, support).isEmpty());
    }

    @Test void activeFeedbackUsesTheSuppliedSchemaAndCannotHideClosedWork() {
        var profile = new FeedbackTableRules.Profile(4, 0, 1, 2, 3, Pattern.compile("ITEM-\\d+"),
                Pattern.compile("\\| ID \\| Priority \\| Owner \\| Closure \\|"), List.of("P0", "P2"),
                Pattern.compile("https?://"), Pattern.compile("scorecard|/100"), Set.of("DONE"), Pattern.compile("(?i)done.*"),
                Pattern.compile(".*\\[[^]]+]\\((?![A-Za-z][A-Za-z0-9+.-]*:|[/\\\\])[^)]+\\).*"),
                20, List.of("No pending items."), true, true);
        String valid = "| ID | Priority | Owner | Closure |\n|---|---|---|---|\n"
                + "| ITEM-1 | P0 | [Source](src) | Preserve the negative control and verify its actual repair |\n";
        assertTrue(FeedbackTableRules.inspect(valid, profile).isEmpty());
        for (String changed : List.of(valid.replace("P0", "99"), valid.replace("[Source](src)", "https://example.invalid"),
                valid.replace("Preserve the negative control and verify its actual repair", "DONE"), valid + "<!-- hidden -->"))
            assertFalse(FeedbackTableRules.inspect(changed, profile).isEmpty());
        assertTrue(FeedbackTableRules.inspect(valid, profile).isEmpty());
        assertTrue(FeedbackTableRules.inspect("No pending items.", profile).isEmpty());
        String row = valid.lines().filter(line -> line.startsWith("| ITEM-")).findFirst().orElseThrow();
        assertTrue(FeedbackTableRules.inspect(valid + row, profile).stream()
                .anyMatch(issue -> issue.code().equals("FEEDBACK-ID")));
        assertTrue(FeedbackTableRules.inspect(valid.replace("(src)", "(C:/workspace/src)"), profile).stream()
                .anyMatch(issue -> issue.code().equals("FEEDBACK-OWNER")));
        String lowerPriority = row.replace("ITEM-1", "ITEM-2").replace("P0", "P2");
        assertTrue(FeedbackTableRules.inspect(valid + lowerPriority, profile).isEmpty());
        assertTrue(FeedbackTableRules.inspect(valid.replace(row, lowerPriority + "\n" + row), profile)
                .stream().anyMatch(issue -> issue.code().equals("FEEDBACK-PRIORITY")));
    }

    @Test void technologyClaimsNeedTheirSelectedValueOwnerAndVisibleSection() {
        var profile = new TechnologyOverviewRules.Profile("<a id=\"stack\"></a>", List.of("## Stack"),
                List.of("<summary>Inventory</summary>"), Set.of("Technology"), Set.of("unselected"), 4, 0, 1, 2, 3);
        String valid = "<a id=\"stack\"></a>\n\n## Stack\n\n<details>\n<summary>Inventory</summary>\n\n"
                + "| Technology | Version | Role | Source |\n|---|---|---|---|\n"
                + "| Compiler | 21 | Compile sources | [Declaration](build.xml) |\n\n</details>\n";
        var selected = Map.of("Compiler", "21"); var owners = Map.of("Compiler", "build.xml");
        assertTrue(TechnologyOverviewRules.inspect(MarkdownSource.parse(valid), selected, owners, profile).isEmpty());
        String row = valid.lines().filter(line -> line.startsWith("| Compiler |")).findFirst().orElseThrow();
        for (String changed : List.of(valid.replace("| 21 |", "| 22 |"), valid.replace("(build.xml)", "(another.xml)"),
                "~~~markdown\n" + valid + "~~~\n", "<!--\n" + valid + "\n-->",
                "<details>\n<summary>Support</summary>\n" + valid + "\n</details>",
                valid.replace("<details>", "<details open>"), valid.replace("</details>", ""),
                valid.replace(row, "<!-- " + row + " -->"), valid.replace(row, "~~~text\n" + row + "\n~~~"),
                valid.replace(row, "") + "\n## Other owner\n\n" + row,
                valid.replace("<summary>Inventory</summary>", "<summary>More</summary>"),
                valid.replace("| Compiler |", "| Other |"), valid + "\n<a id=\"stack\"></a>"))
            assertFalse(TechnologyOverviewRules.inspect(MarkdownSource.parse(changed), selected, owners, profile).isEmpty());
        assertTrue(TechnologyOverviewRules.inspect(MarkdownSource.parse(valid), selected, owners, profile).isEmpty());
    }

    @Test void scoredFeedbackResetsEachTableAndResolvesTheActualLocalOwner() throws Exception {
        var root = java.nio.file.Files.createTempDirectory("governance-feedback-");
        try {
            var file = root.resolve("feedback.md");
            java.nio.file.Files.writeString(root.resolve("owner.md"), "# Owner\n\n## Repair\n");
            var profile = new FeedbackTableRules.Profile(4, 0, 1, 3, 3,
                    Pattern.compile("[A-Z][A-Z0-9]*-[0-9]{2}"), Pattern.compile("\\| ID \\| Priority \\| (?:Score|Scor) \\| Criterion \\|"),
                    List.of("P1", "P2"), Pattern.compile("(?!)"), Pattern.compile("(?!)"), Set.of(), Pattern.compile("(?!)"),
                    Pattern.compile(".*\\[[^]]+]\\([^)]+\\).*"), 1, List.of(), false, false,
                    new FeedbackTableRules.Options(new FeedbackTableRules.Score(2, 1, 100, true),
                            "<!-- feedback:empty -->", false, true, true, true, true));
            String header = "| ID | Priority | Score | Criterion |\n|---|---|---|---|\n";
            String first = "| DOC-01 | P2 | 40 | [Owner](owner.md#repair) |\n";
            String second = "| DOC-02 | P1 | 90 | [Owner](owner.md#repair) |\n";
            String valid = header + first + "\n## Another track\n\n" + header + second;
            assertTrue(FeedbackTableRules.inspect(root, file, valid, profile).isEmpty());
            for (String changed : List.of(header + first + second, valid.replace("DOC-02", "DOC-01"),
                    valid.replace("40", "0"), valid.replace("90", "101"), valid.replace("P1", "P3"),
                    valid.replace("#repair", "#missing"), valid.replace("owner.md#repair", "https://invalid/owner"),
                    valid + "\n<!-- feedback:empty -->", "```markdown\n<!-- feedback:empty -->\n```",
                    "<!--\n<!-- feedback:empty -->\n-->", "<!--\n" + valid + "\n-->"))
                assertFalse(FeedbackTableRules.inspect(root, file, changed, profile).isEmpty(), changed);
            assertTrue(FeedbackTableRules.inspect(root, file, "<!-- feedback:empty -->", profile).isEmpty());
            assertTrue(FeedbackTableRules.inspect(root, file, valid, profile).isEmpty());
            String marker = "<!-- feedback:empty -->", repeated = marker + "\n" + marker + "\n";
            var projection = FeedbackTableRules.policyLines(repeated, marker);
            assertEquals(MarkdownSource.parse(repeated).visibleLines().size(), projection.size());
            assertEquals(2, projection.stream().filter(marker::equals).count());
            org.junit.jupiter.api.Assertions.assertThrows(UnsupportedOperationException.class, () -> projection.add(marker));
            for (String hidden : List.of("```markdown\n" + marker + "\n```", "<!--\n" + marker + "\n-->",
                    "`" + marker + "`", "`example\n" + marker + "\n`"))
                assertFalse(FeedbackTableRules.policyLines(hidden, marker).stream().anyMatch(marker::equals), hidden);
            assertEquals(List.of(marker), FeedbackTableRules.policyLines(marker, marker));
            assertTrue(FeedbackTableRules.inspect(root, file, marker, profile).isEmpty());
        } finally {
            try (var files = java.nio.file.Files.walk(root)) {
                for (var entry : files.sorted(java.util.Comparator.reverseOrder()).toList()) java.nio.file.Files.delete(entry);
            }
        }
    }

    @Test void orientationAndRoutesCannotBeBorrowedFromCollapsedOrLiteralMaterial() {
        var orientation = new TechnologyOverviewRules.Orientation(List.of("## Synopsis"), List.of("Compiler"));
        var route = new TechnologyOverviewRules.Route("docs/README.md", null, "ROUTE", "Missing map", "Link the visible owner map.");
        String valid = "# Reader\n\n## Synopsis\n\nCompiler evidence. [Map](docs/README.md)\n";
        assertTrue(TechnologyOverviewRules.orientation(MarkdownSource.parse(valid), orientation).isEmpty());
        assertTrue(TechnologyOverviewRules.routes(MarkdownSource.parse(valid), List.of(route)).isEmpty());
        assertEquals(1, TechnologyOverviewRules.routes(MarkdownSource.parse("`[Map](docs/README.md)`"), List.of(route)).size());
        assertEquals(1, TechnologyOverviewRules.routes(MarkdownSource.parse("<details><summary>Hidden</summary>\n[Map](docs/README.md)\n</details>"), List.of(route)).size());
    }
}
