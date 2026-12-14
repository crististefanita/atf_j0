package atf.governance.documentation.diagram;

import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DiagramProfilesTest {
    private static final WordLegendRules.Profile LEGEND = new WordLegendRules.Profile(Pattern.compile("(?iu)^legend"),
            10, 2, 3, 45, new LegendBodyRules.Profile(true, false, true, true));
    private static final String BULLETS = "- Arrows show delegation.\n- Vendor details stay with the provider.\n";
    private static final String SUPPORT = "<details>\n<summary>Legend: ownership</summary>\n\n" + BULLETS + "\n</details>\n";
    private static final String MERMAID = "```mermaid\nflowchart LR\nA -->|uses| B\n```\n";
    private static final String HTML = "<figure><svg></svg></figure><details><summary>%s</summary><ul>"
            + "<li>Arrows show delegation.</li><li>The provider owns resources.</li></ul></details>";

    @Test void simpleMermaidAndStaticHtmlAcceptTheSameLocalizedLegendTitles() {
        for (String title : List.of("Legend — ownership", "<strong>Legend — ownership</strong>",
                "Legendă — responsabilitate", " <strong>Legendă — responsabilitate</strong> ")) {
            String markdown = SUPPORT.replace("Legend: ownership", title);
            assertEquals(List.of(), simpleLegendCodes(MERMAID + markdown), title);
            assertEquals(List.of(), WordLegendRules.staticHtml(MERMAID, HTML.formatted(title), LEGEND), title);
        }
    }

    @Test void bothLegendChecksRejectInvalidTitlesAndKeepStructuralDiagnostics() {
        for (String title : List.of("", "<strong>More about ownership</strong>", "<strong>Legend — ownership",
                "Legend — ownership</strong>", "<strong><strong>Legend — ownership</strong></strong>",
                "<strong>Legend</strong> — ownership", "<strong></strong>")) {
            String markdown = SUPPORT.replace("Legend: ownership", title);
            assertEquals(List.of("DOC-DIAG-LEGEND"), simpleLegendCodes(MERMAID + markdown), title);
            assertEquals(List.of("DOC-LIVING-LEGENDS"), htmlLegendCodes(HTML.formatted(title)), title);
        }
        String title = "<strong>Legend — ownership</strong>";
        String markdown = SUPPORT.replace("Legend: ownership", title);
        String html = HTML.formatted(title);
        assertEquals(List.of("DOC-DIAG-LEGEND"), simpleLegendCodes(MERMAID + "An intervening paragraph.\n" + markdown));
        assertEquals(List.of("DOC-DIAG-LEGEND-BULLETS"), simpleLegendCodes(MERMAID + markdown.replace(BULLETS, "")));
        assertEquals(List.of("DOC-LIVING-LEGENDS"), htmlLegendCodes(html.replace("</figure>", "</figure><p>Intervening text</p>")));
        assertEquals(List.of("DOC-LIVING-LEGENDS"), htmlLegendCodes(html.replace("<details>", "<details open>")));
        assertEquals(List.of("DOC-LIVING-LEGENDS"), htmlLegendCodes(html.replaceAll("<li>.*?</li>", "")));
    }

    private static List<String> simpleLegendCodes(String markdown) {
        var violations = new ArrayList<Violation>();
        DocumentationLegendRules.validate(Path.of("README.md"), Path.of(""), markdown.lines().toList(), 3, violations);
        return violations.stream().map(Violation::code).toList();
    }

    private static List<String> htmlLegendCodes(String html) {
        return WordLegendRules.staticHtml(MERMAID, html, LEGEND).stream()
                .map(Check::code).toList();
    }

    @Test void executableStatementFactsPreservePhysicalLinesAndIgnoreCommentsAndInitialization() {
        for (String declaration : List.of("flowchart LR", "sequenceDiagram", "stateDiagram-v2", "classDiagram")) {
            String prefix = "%%{init: {\"theme\":\"neutral\"}}%%\n%% comment\n" + declaration + "\n%% no behavior\n";
            assertEquals(1, MermaidGraph.statements(prefix).size());
            String repaired = prefix + "A -->|uses| B\n";
            assertEquals(List.of(3, 5), MermaidGraph.statements(repaired).stream().map(MermaidGraph.Statement::line).toList());
            assertEquals(2, MermaidGraph.statements(repaired).size());
        }
        var quoted = MermaidGraph.statements("flowchart LR\nA[\"Quoted %% and --> stay text\"] -->|uses| B %% comment\n");
        assertEquals("A[\"Quoted %% and --> stay text\"] -->|uses| B", quoted.get(1).text());
        assertEquals(1, MermaidGraph.parse(quoted.stream().map(MermaidGraph.Statement::text)
                .collect(java.util.stream.Collectors.joining("\n"))).edges().size());
    }

    @Test void legendBodyFindingsRetainPhysicalLinesAndExplicitMarkerPolicy() {
        var profile = new LegendBodyRules.Profile(false, false, false, false);
        String invalid = "\n- The session owns the decision.\n  The adapter presents it.\n\n  Detached prose.\n* Another marker.\n";
        var observed = LegendBodyRules.analyze(invalid, profile, Set.of("-"));
        assertEquals(List.of(5, 6), observed.findings().stream().map(LegendBodyRules.BodyFinding::line).toList());
        assertTrue(observed.projection().prose());
        assertEquals(1, observed.projection().items().size());
        String repaired = invalid.replace("  Detached prose.", "- The provider owns its resources.")
                .replace("* Another marker.", "- The report records the boundary.");
        assertTrue(LegendBodyRules.analyze(repaired, profile, Set.of("-")).findings().isEmpty());
        assertEquals(3, LegendBodyRules.analyze(repaired, profile, Set.of("-")).projection().items().size());
        assertFalse(LegendBodyRules.parse("* An existing alternate marker.\n", profile).prose());
    }

    @Test void wordLegendsRetainAdjacentDisclosureAndOriginalNegativeRepairBoundaries() {
        assertTrue(WordLegendRules.markdown(SUPPORT.lines().toList(), 0, LEGEND).isEmpty());
        for (String changed : List.of("Unrelated prose.\n" + SUPPORT, SUPPORT.replace("<details>", "<details open>"),
                SUPPORT.replace("Legend: ownership", "More"), SUPPORT.replace(BULLETS, ""),
                SUPPORT.replace(BULLETS, "<!--\n" + BULLETS + "-->"), SUPPORT.replace("</details>", "")))
            assertTrue(WordLegendRules.markdown(changed.lines().toList(), 0, LEGEND).stream()
                    .anyMatch(check -> check.code().equals("DOC-DIAGRAM-DISCLOSURE")), changed);
        for (String changed : List.of("One unstructured paragraph.", "- One short item.\n", "- A\n- B\n",
                "```text\n" + BULLETS + "```", BULLETS + "\n  - A nested item.\n", "- " + "detail ".repeat(46) + "\n- Arrows show delegation.\n"))
            assertTrue(WordLegendRules.markdown(SUPPORT.replace(BULLETS, changed).lines().toList(), 0, LEGEND).stream()
                    .anyMatch(check -> check.code().equals("DOC-DIAGRAM-LEGEND-BULLETS")), changed);
        assertTrue(WordLegendRules.markdown(SUPPORT.replace("Vendor details stay", "Vendor details\n  stay").lines().toList(), 0, LEGEND).isEmpty());
        assertTrue(WordLegendRules.markdown(SUPPORT.replace("<summary>Legend: ownership</summary>", "<summary>\nLegend: ownership\n</summary>").lines().toList(), 0, LEGEND).isEmpty());
        assertTrue(WordLegendRules.markdown(SUPPORT.lines().toList(), 0, LEGEND).isEmpty());
    }

    @Test void staticHtmlLegendsBindActualFiguresAndDoNotInferRenderedMeaning() {
        String markdown = "```mermaid\nflowchart LR\nA --> B\n```\n";
        String html = "<figure><svg></svg></figure><details><summary>Legend: ownership</summary><ul><li>Arrows show delegation.</li><li>The provider owns resources.</li></ul></details>";
        assertTrue(WordLegendRules.staticHtml(markdown, html, LEGEND).isEmpty());
        for (String changed : List.of(html.replace("<details>", "<details open>"), html.replace("<svg>", "<span>"),
                html.replace("Legend: ownership", "More"), html.replace("<li>Arrows show delegation.</li>", ""), "<pre>" + html + "</pre>", html + html))
            assertFalse(WordLegendRules.staticHtml(markdown, changed, LEGEND).isEmpty());
        assertTrue(WordLegendRules.staticHtml(markdown, html, LEGEND).isEmpty());
    }

    @Test void flowAndNestedDirectionsUseCanonicalFactsWhileSequenceAndLiteralExamplesKeepMeaning() {
        var profile = new DiagramPresentationRules.Profile(Set.of("LR"), false, null, 4, 8, 2, 24, LEGEND);
        String valid = "```mermaid\nflowchart LR\nA -->|uses| B\n```\n" + SUPPORT;
        assertTrue(DiagramPresentationRules.inspect(valid.lines().toList(), profile).isEmpty());
        for (String direction : List.of("TB", "TD", "BT", "RL")) {
            assertTrue(DiagramPresentationRules.inspect(valid.replace("flowchart LR", "flowchart " + direction).lines().toList(), profile)
                    .stream().anyMatch(check -> check.code().equals("DOC-DIAGRAM-ORIENTATION")));
            assertTrue(DiagramPresentationRules.inspect(valid.replace("flowchart LR", "flowchart LR\nsubgraph Group\ndirection " + direction + "\nend").lines().toList(), profile)
                    .stream().anyMatch(check -> check.observed().contains("nested direction")));
        }
        assertTrue(DiagramPresentationRules.inspect(valid.replace("flowchart LR\nA -->|uses| B", "sequenceDiagram\nA->>B: Invoke").lines().toList(), profile).isEmpty());
        assertTrue(DiagramPresentationRules.inspect(("````text\n" + valid + "````\n").lines().toList(), profile).isEmpty());
    }

    @Test void moduleProfilesGovernVisibleOrientationMapLabelsAndOwnedPackageNotes() {
        var profile = new DiagramPresentationRules.Profile(Set.of("LR"), true, "<a id=\"packages\"></a>", 4, 8, 2, 24, LEGEND);
        var orientation = new TechnologyOverviewRules.ModuleOrientation("## At a glance", "<a id=\"glance\"></a>", "<a id=\"overview\"></a>",
                "<a id=\"technologies\"></a>", "| Decision | Contract |", List.of("Result", "Boundary", "Verify"), 2, "fixtures/local.xml");
        String prefix = "# Module\n\nOne reusable responsibility.\n<a id=\"overview\"></a>\n<a id=\"glance\"></a>\n## At a glance\n\n"
                + "| Decision | Contract |\n|---|---|\n| Result | Neutral operation. |\n| Boundary | Caller owns assertions. |\n| Verify | [Suite](fixtures/local.xml) |\n\n<a id=\"technologies\"></a>\n";
        String map = "```mermaid\nflowchart LR\nA[\"Consumer\"] -->|uses| B[\"Provider\"]\nB -->|uses| C[\"Engine\"]\nC -->|uses| D[\"Session\"]\n```\n";
        String notes = "<a id=\"packages\"></a>\n<details>\n<summary>Private packages</summary>\nOwned helpers.\n</details>\n";
        String valid = prefix + map + SUPPORT + notes;
        assertTrue(DiagramPresentationRules.inspect(valid.lines().toList(), profile).isEmpty());
        assertTrue(TechnologyOverviewRules.moduleOrientation(MarkdownSource.parse(valid), orientation).isEmpty());
        for (String changed : List.of(valid.replace("Engine", "An excessively long implementation label"), valid.replace("Engine", "One<br/><br/>Two"),
                valid.replace("B -->|uses| C", "A[\"Different meaning\"]\nB -->|uses| C"), valid.replace(notes, "")))
            assertFalse(DiagramPresentationRules.inspect(changed.lines().toList(), profile).isEmpty());
        for (String changed : List.of(valid.replace("| Result | Neutral operation. |", ""), valid.replace("fixtures/local.xml", "fixtures/unowned.xml"),
                valid.replace("One reusable responsibility.", "<!-- Hidden purpose -->")))
            assertFalse(TechnologyOverviewRules.moduleOrientation(MarkdownSource.parse(changed), orientation).isEmpty());
        assertTrue(DiagramPresentationRules.inspect(valid.lines().toList(), profile).isEmpty());
    }
}
