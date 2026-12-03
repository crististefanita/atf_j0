package atf.governance.documentation.html;

import atf.governance.xml.XmlDocuments;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class EditionRulesTest {
    @TempDir Path root;
    private static final HtmlEditionRules.Profile HTML = new HtmlEditionRules.Profile(true, true, true, true, true);

    @Test void htmlStyleRouteAndScriptMutationsAreRejectedAndOriginalRepairPasses() {
        String first = "<!doctype html><html><head><style>\nbody { color: black; }\n</style></head>"
                + "<body><a href='Architecture.md'>Owner</a><img src='diagram.svg'></body></html>";
        String equivalent = first.replace("<style>", "<STYLE \n>").replace("</style>", "</STYLE >")
                .replace("href='Architecture.md'", "href = \"Architecture.md\"").replace("src='diagram.svg'", "src = diagram.svg")
                .replace("\n", "\r\n");
        assertTrue(HtmlEditionRules.inspect(first, equivalent, HTML).isEmpty());
        for (String invalid : List.of(first.replace("<style>", "<style media='print'>"),
                first.replace("color: black", "color: red"), first.replace("Architecture.md", "Other.md"),
                first.replace("</body>", "<img src='extra.png'></body>"),
                first.replace("</head>", "<link rel='alternate stylesheet' href='other.css'></head>"),
                first.replaceAll("(?s)<style>.*?</style>", ""),
                first.replace("</body>", "<script>runUnexpectedCode();</script></body>"))) {
            var findings = HtmlEditionRules.inspect(first, invalid, HTML);
            assertFalse(findings.isEmpty());
            assertTrue(findings.stream().allMatch(item -> item.code().equals("DOC-EDITION-PARITY") && !item.hint().isBlank()));
            assertTrue(HtmlEditionRules.inspect(first, equivalent, HTML).isEmpty());
        }
        assertThrows(IllegalArgumentException.class, () -> new HtmlEditionRules.Profile(false, false, false, false, false));
    }

    @Test void realHtmlIdsDoNotIncludeCommentsDataAttributesOrDisplayedAttributeExamples() {
        String source = "<!-- <div id='comment'> -->"
                + "<div data-id='data' title=\"id='quoted'\" id='actual'>"
                + "<pre>&lt;span id='displayed'&gt;</pre><span id=unquoted>Text</span></div>"
                + "<script>const text = \"<div id='script-text'>\";</script>";
        assertEquals(Set.of("actual", "unquoted"), HtmlFacts.ids(source));
        assertFalse(HtmlFacts.ids(source).contains("missing"));
        assertTrue(HtmlFacts.ids(source + "<section id='missing'>Repair</section>").contains("missing"));
    }

    @Test void proseProjectionPreservesWrappedIdentityAndExcludesLiteralCommandsAndUrls() {
        String prose = "Keep the original native outcomes and exact source checkpoint when reviewing a selected framework contract.";
        assertEquals(List.of(prose), TranslationProjection.proseBlocks(prose.replace("outcomes and", "outcomes\nand")
                + "\n\n```powershell\nmvn -B -ntp test\n```\n"));
        for (String literal : List.of("``literal ` " + prose + "``", "`" + prose.replace("source checkpoint", "source\ncheckpoint") + "`",
                "``literal ` " + prose.replace("source checkpoint", "source\ncheckpoint") + "``",
                "https://example.invalid/Keep/the/original/native/outcomes/and/exact/source/checkpoint/when/reviewing/a/selected/framework/contract")) {
            assertTrue(TranslationProjection.proseBlocks(literal).isEmpty());
        }
        String escaped = "\\`" + prose + "\\`";
        assertEquals(List.of(escaped), TranslationProjection.proseBlocks(escaped));
        assertFalse(TranslationProjection.repeatedBlocks(prose, prose.replace("outcomes and", "outcomes\nand"), 12).isEmpty());
        assertTrue(TranslationProjection.repeatedBlocks(prose, "Păstrați dovezile și sursele verificate.", 12).isEmpty());
        assertTrue(TranslationProjection.missingLanguageSignal(prose, Pattern.compile("păstrați", Pattern.CASE_INSENSITIVE), 12));
        assertFalse(TranslationProjection.missingLanguageSignal("Păstrați " + prose, Pattern.compile("Păstrați"), 12));
        assertThrows(IllegalArgumentException.class, () -> TranslationProjection.repeatedBlocks(prose, prose, 0));
    }

    @Test void completeEditionComparisonRejectsMissingPathsFactsCommandsAndAliasesUntilRepaired() throws Exception {
        Path first = Files.writeString(root.resolve("first.md"), "# Testing\n\nUse `ui.engine`.\n\n| Cases |\n|---|\n| 16 |\n\n```sh\nmvn test\n```\n");
        String source = Files.readString(first);
        String translated = source.replace("# Testing", "<a id=\"testing\"></a>\n# Testare").replace("Use ", "Folosiți ");
        Path second = Files.writeString(root.resolve("second.md"), translated);
        var profile = new EditionFiles.Profile(Set.of(), Set.of("guide.md"), Map.of(), name -> true);
        var left = Map.of("guide.md", first);
        var right = Map.of("guide.md", second);
        assertTrue(EditionFiles.inspect(left, right, profile).isEmpty());
        for (var mutation : Map.of("`ui.engine`", "`other.engine`", "| 16 |", "| 99 |", "mvn test", "mvn verify",
                "<a id=\"testing\"></a>\n", "").entrySet()) {
            Files.writeString(second, translated.replace(mutation.getKey(), mutation.getValue()));
            assertFalse(EditionFiles.inspect(left, right, profile).isEmpty());
            Files.writeString(second, translated);
            assertTrue(EditionFiles.inspect(left, right, profile).isEmpty());
        }
        assertTrue(EditionFiles.inspect(left, Map.of(), profile).stream().anyMatch(item -> item.check().code().equals("DOC-EDITION-INVENTORY")));
        assertFalse(EditionFiles.inspect(Map.of(), Map.of(), profile).isEmpty());
    }

    @Test void sourceBoundReviewRefusesMissingDuplicateStaleAndUnsupportedDeclarations() throws Exception {
        String hash = TranslationProjection.digest("Reviewed document\n");
        var profile = new TranslationReviewRules.Profile("review", Map.of("schema", "1", "method", "full-text"), Set.of("reviewer"), Set.of("context-sha"),
                "entry", "path", Map.of("status", "ACCEPTED", "checks", "meaning facts"), Map.of("source", "source-sha", "target", "target-sha"), "target");
        String entry = "<entry path='guide.md' status='ACCEPTED' checks='meaning facts' source-sha='" + hash + "' target-sha='" + hash + "'/>";
        String original = "<review schema='1' method='full-text' reviewer='owner' context-sha='" + hash + "'>" + entry + "</review>";
        var inventory = Map.of("guide.md", hash);
        assertTrue(review(original, inventory, profile).isEmpty());
        for (String invalid : List.of(original.replace(entry, ""), original.replace(entry, entry + entry), original.replace("guide.md", "other.md"),
                original.replace("target-sha='" + hash, "target-sha='" + "0".repeat(64)), original.replace("meaning facts", "facts"),
                original.replace("full-text", "title-only"))) {
            assertFalse(review(invalid, inventory, profile).isEmpty());
            assertTrue(review(original, inventory, profile).isEmpty());
        }
        assertFalse(review(original, Map.of(), profile).isEmpty());
        assertEquals(hash, TranslationProjection.digest("Reviewed document\r\n"));
    }

    private static List<EditionFiles.Finding> review(String xml, Map<String, String> inventory, TranslationReviewRules.Profile profile) throws Exception {
        return TranslationReviewRules.inspect(XmlDocuments.parse(xml, XmlDocuments.DtdPolicy.REJECT).getDocumentElement(), inventory, profile);
    }
}
