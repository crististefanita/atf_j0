package atf.governance.documentation.readability;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadabilityRulesTest {
    private static final ReadabilityRules.Profile POLICY = new ReadabilityRules.Profile(3, 100, 45,
            Set.of("bash", "powershell"), Pattern.compile("^\\s*mvn\\b"), 2,
            Pattern.compile("(?i)more\\s+(?:details|commands)"), "Reader orientation");

    private static List<atf.governance.markdown.MarkdownChecks.Check> inspect(String text, boolean prose, boolean orientation) {
        return ReadabilityRules.inspect(List.of(text.split("\n", -1)), POLICY, prose, orientation);
    }

    @Test void denseOrientationKeepsPhysicalLinesAndARealRepair() {
        String dense = "# Guide\n\nFirst choice. Second choice. Third choice. Fourth choice.";
        var findings = inspect(dense, true, true);
        assertEquals("DOC-PROSE-DENSE", findings.get(0).code());
        assertEquals(3, findings.get(0).line());
        assertTrue(inspect(dense.replace(" Fourth choice.", ""), true, true).isEmpty());
        assertTrue(inspect(dense, true, false).isEmpty(), "Document-role selection is explicit profile input");
        assertThrows(UnsupportedOperationException.class, () -> findings.clear());
    }

    @Test void wrappingDoesNotRepairALongSentenceButClosedRationaleDoes() {
        String longSentence = String.join(" ", java.util.Collections.nCopies(46, "decision")) + ".";
        assertTrue(inspect(longSentence, true, false).stream().anyMatch(value -> value.code().equals("DOC-PROSE-SENTENCE")));
        assertTrue(inspect(longSentence.replaceFirst(" ", "\n"), true, false).stream().anyMatch(value -> value.code().equals("DOC-PROSE-SENTENCE")));
        assertTrue(inspect("<details>\n<summary>Secondary rationale</summary>\n\n" + longSentence + "\n</details>", true, false).isEmpty());
        assertFalse(inspect("<details open>\n<summary>Secondary rationale</summary>\n\n" + longSentence + "\n</details>", true, false).isEmpty());
    }

    @Test void commandsRequireClosedMeaningfulSummariesIncludingMultilineLabels() {
        String command = "\u0060\u0060\u0060bash\nmvn verify\n\u0060\u0060\u0060";
        assertTrue(inspect(command, false, false).stream().anyMatch(value -> value.code().equals("DOC-COMMAND-DISCLOSURE")));
        String repaired = "<details data-open='false' title='open support'>\n<summary>\nVerify selected contracts\n</summary>\n\n" + command + "\n</details>";
        assertTrue(inspect(repaired, false, false).isEmpty());
        assertFalse(inspect(repaired.replace("data-open='false'", "open='false'"), false, false).isEmpty());
        assertFalse(inspect(repaired.replace("Verify selected contracts", "More details"), false, false).isEmpty());
    }

    @Test void literalExamplesAndCommentsCannotCreateCommandsOrProseFindings() {
        String hidden = "<!--\n\u0060\u0060\u0060bash\nmvn verify\n\u0060\u0060\u0060\n-->\n\u0060literal command\u0060";
        assertTrue(inspect(hidden, true, true).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new ReadabilityRules.Profile(0, 100, 45,
                Set.of("bash"), Pattern.compile("mvn"), 2, Pattern.compile("none"), "Orientation"));
    }
}
