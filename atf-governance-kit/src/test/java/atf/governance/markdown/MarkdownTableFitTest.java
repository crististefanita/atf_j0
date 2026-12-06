package atf.governance.markdown;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownTableFitTest {
    @Test
    void reportsPhysicalRowAndColumnForValidButWideTables() {
        var source = MarkdownSource.parse("""
                ## Verdict

                | Walkthrough | Interpretation |
                | :--- | ---: |
                | `HardPuzzleStudyBenchmarkTest#reportsTheCompleteLineAndAlternatives` | Short prose. |
                | Integrity | https://example.test/uninterrupted-url |
                """);

        assertTrue(MarkdownChecks.tables(source).isEmpty());
        var findings = MarkdownChecks.tableFit(source.tables().getFirst(), 30);
        assertEquals(List.of(5, 6), findings.stream().map(MarkdownChecks.Check::line).toList());
        assertEquals(List.of("DOC-TABLE-FIT", "DOC-TABLE-FIT"), findings.stream().map(MarkdownChecks.Check::code).toList());
        assertEquals("column 1 contains a visible run of 66 characters (limit 30)", findings.getFirst().observed());
        assertTrue(findings.getLast().observed().startsWith("column 2 "));
    }

    @Test
    void acceptsWrappingProseAndShortVisibleLabels() {
        var source = MarkdownSource.parse("""
                | Verdict | Dovadă |
                | --------------------------------------- | --- |
                | **Rezolvat** | [Raport](https://example.test/very/long/destination/with_(parentheses)) |
                | `a\\|b` | Verifică dacă toată linia este acoperită și oferă o explicație scurtă. |
                | `OK` | &#x021A;ară<br/>următoare |

                ```text
                | HardPuzzleStudyBenchmarkTest#reportsTheCompleteLineAndAlternatives |
                ```
                """);

        assertEquals(1, source.tables().size());
        assertTrue(MarkdownChecks.tableFit(source.tables().getFirst(), 10).isEmpty());
    }

    @Test
    void countsOnlyVisibleLabelsForResolvedReferences() {
        String id = "architecture-owner-" + "x".repeat(45);
        var source = MarkdownSource.parse("""
                | Link |
                | --- |
                | [Owner][%s] |
                | ![Icon][%s] |
                | [Owner][] / [Owner] |
                | [`Code`][%s] |
                | [Owner](https://example.test/a-long-hidden-path) |
                | ![Icon](https://example.test/a-long-image-path) |
                | [x][OK](https://example.test/a-long-hidden-path) |

                [%s]: https://example.test/owner
                [owner]: https://example.test/owner
                """.formatted(id.toUpperCase(java.util.Locale.ROOT), id, id, id));
        assertEquals(List.of(), MarkdownChecks.tableFit(source.tables().getFirst(), 5));
    }

    @Test
    void keepsLongVisibleLabelsAndUnresolvedReferencesAuditable() {
        String id = "architecture-owner-" + "x".repeat(45);
        String longLabel = "a".repeat(43);
        var source = MarkdownSource.parse("""
                | Reference |
                | --- |
                | [%s][%s] |
                | [Owner][%s] |
                | `[Owner][%s]` |

                [%s]: https://example.test/owner
                <!--
                [missing-%s]: https://example.test/comment
                -->
                ```text
                [missing-%s]: https://example.test/example
                ```
                """.formatted(longLabel, id, "missing-" + id, id, id, id, id));
        var findings = MarkdownChecks.tableFit(source.tables().getFirst(), 42);
        assertEquals(List.of(3, 4, 5), findings.stream().map(MarkdownChecks.Check::line).toList());
        assertEquals("column 1 contains a visible run of 43 characters (limit 42)", findings.getFirst().observed());
    }

    @Test
    void countsCodePointsAndKeepsCodeLiteral() {
        var table = MarkdownSource.parse("""
                | Key |
                | --- |
                | `**a**` |
                | 🟢🟢🟢🟢 |
                | a&nbsp;bcd |
                """).tables().getFirst();

        assertEquals(List.of(3, 5), MarkdownChecks.tableFit(table, 4).stream().map(MarkdownChecks.Check::line).toList());
        assertThrows(IllegalArgumentException.class, () -> MarkdownChecks.tableFit(table, 0));
    }

    @Test
    void leavesUnselectedTablesAndNonTablesAlone() {
        var source = MarkdownSource.parse("""
                | Compact |
                | --- |
                | Short |

                | Identifier |
                | --- |
                | DeliberatelyLongIdentifier |

                | This pipe-prefixed fragment has no delimiter |
                """);

        assertTrue(MarkdownChecks.tableFit(source.tables().getFirst(), 12).isEmpty());
        assertEquals(1, MarkdownChecks.tableFit(source.tables().get(1), 12).size());
        assertTrue(MarkdownChecks.tableFit(source.tables().getLast(), 12).isEmpty());
    }
}
