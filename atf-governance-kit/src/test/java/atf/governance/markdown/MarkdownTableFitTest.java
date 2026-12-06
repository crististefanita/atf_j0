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
