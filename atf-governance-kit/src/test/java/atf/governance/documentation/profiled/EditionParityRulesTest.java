package atf.governance.documentation.profiled;

import java.util.regex.Pattern;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EditionParityRulesTest {
    private static final EditionLanguageRules.Profile PROFILE = new EditionLanguageRules.Profile(
            new DocumentationParityRules.Profile(true, true, true, true), Pattern.compile("(?iu)[ăâîșț]"),
            Pattern.compile("^(?:#|\\||<)"), 120, List.of());

    @Test public void nonMavenRecipesCannotChangeBehindTranslatedNarrative() {
        String en = "# Run\n\n```powershell\njava -cp target/classes com.atf.Verify\n```";
        String ro = en.replace("# Run", "# Rulări");
        Assertions.assertTrue(inspectPair(en, ro).isEmpty());
        assertRule(en, ro.replace("com.atf.Verify", "com.atf.Other"), "DOC-PAIR-EXECUTABLE");
        assertRule(en, ro.replace("java -cp", "java -Xmx4g -cp"), "DOC-PAIR-EXECUTABLE");
    }

    @Test public void translatedLabelsRetainGraphIdentityDirectionAndRelationships() {
        String en = "# Decisions\n\n```mermaid\nflowchart LR\nA[\"Input\"] -->|observes| B{\"Accepted?\"}\nB --> C[\"Evidence\"]\n```";
        String ro = en.replace("Decisions", "Hotărâri").replace("Input", "Intrare").replace("observes", "observă")
                .replace("Accepted?", "Acceptat?").replace("Evidence", "Dovadă");
        Assertions.assertTrue(inspectPair(en, ro).isEmpty());
        assertRule(en, ro.replace("B --> C", "C --> B"), "DOC-PAIR-GRAPH");
        String dottedEn = en.replace("B --> C", "B -. inspects .-> C");
        String dottedRo = ro.replace("B --> C", "B -. inspectează .-> C");
        Assertions.assertTrue(inspectPair(dottedEn, dottedRo).isEmpty());
        String reversedDottedRo = dottedRo.replace("B -. inspectează .-> C", "C -. inspectează .-> B");
        assertRule(dottedEn, reversedDottedRo, "DOC-PAIR-GRAPH");
        assertRule(en, ro.replace("flowchart LR", "flowchart RL"), "DOC-PAIR-GRAPH");
        assertRule(en, ro.replace("B{", "Decision{"), "DOC-PAIR-GRAPH");
        String style = "%%{init: {\"theme\":\"dark\"}}%%\n";
        assertRule(en.replace("flowchart LR", style + "flowchart LR"), ro.replace("flowchart LR", style.replace("dark", "light") + "flowchart LR"), "DOC-PAIR-GRAPH");
    }

    @Test public void headingDisclosureAndTablePopulationRemainCorresponding() {
        String en = "# Contract\n\n<details><summary>Inputs</summary>\n\n| Key | Meaning |\n|---|---|\n| `a|b` | Choice |\n\n</details>";
        String ro = en.replace("Contract", "Contractul").replace("Inputs", "Intrări").replace("Key", "Cheie").replace("Meaning", "Sens").replace("Choice", "Alegere");
        Assertions.assertTrue(inspectPair(en, ro).isEmpty());
        assertRule(en, ro.replace("# Contractul", "## Contractul"), "DOC-PAIR-STRUCTURE");
        String missingChoiceRo = ro.replace("| `a|b` | Alegere |\n", "");
        assertRule(en, missingChoiceRo, "DOC-PAIR-STRUCTURE");
        String changedRatingRo = ro + "\n| Notă | 98 |";
        assertRule(en + "\n| Rating | 97 |", changedRatingRo, "DOC-PAIR-STRUCTURE");
    }

    @Test public void commentedMaterialIsNotAnExecutableExampleButFencedLiteralsAre() {
        String en = "<!--\n```powershell\nwrong command\n```\n-->\n# Guide\n\n~~~java\nString sample = \"<!--literal-->\";\n~~~";
        String ro = en.replace("wrong command", "comandă ignorată").replace("# Guide", "# Îndrumar");
        var translated = inspectPair(en, ro);
        Assertions.assertTrue(translated.isEmpty(), translated::toString);
        assertRule(en, ro.replace("literal", "changed"), "DOC-PAIR-EXECUTABLE");
    }

    private static void assertRule(String en, String ro, String rule) {
        var findings = inspectPair(en, ro);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.check().code().equals(rule) && row.path().equals("README.md")
                && !row.check().hint().isBlank()), findings.toString());
    }

    private static List<EditionLanguageRules.Finding> inspectPair(String en, String ro) {
        return EditionLanguageRules.inspect(Map.of("README.md", en), Map.of("README.md", ro), PROFILE);
    }
}
