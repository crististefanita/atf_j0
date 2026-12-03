package atf.governance.documentation.links;

import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class MarkdownLinkSyntaxTest {
    @TempDir Path root;

    private List<Violation> inspect(String markdown) throws Exception {
        Path source = root.resolve("Guide.md");
        Files.writeString(source, markdown);
        var findings = new ArrayList<Violation>();
        DocumentationLocalLinks.validate(source, root, List.of(markdown.split("\n", -1)),
                DocumentationLocalLinks.Profile.references(), findings);
        return findings;
    }

    @Test void fullCollapsedShortcutAndImageDefinitionsShareTargetTruth() throws Exception {
        String markdown = "[Guide][g]\n[Guide][]\n[g]\n![Diagram][image]\n\n[g]: Owner.md#contract\n[Guide]: Owner.md\n[image]: Owner.md\n";
        assertFalse(inspect(markdown).isEmpty());
        Files.writeString(root.resolve("Owner.md"), "# Owner\n\n## Contract\n");
        assertTrue(inspect(markdown).isEmpty());
        assertTrue(inspect("[Guide][missing]").stream().anyMatch(value -> value.finding().contains("missing reference definition")));
    }

    @Test void literalExamplesCannotSatisfyOrCreateReferenceTargets() throws Exception {
        String literals = "\u0060[Guide](Missing.md)\u0060\n\u0060\u0060[Missing][absent]\u0060\u0060\n\u0060\u0060\u0060markdown\n[g]: Missing.md\n\u0060\u0060\u0060";
        assertTrue(inspect(literals).isEmpty());
        var legacy = MarkdownLinkSyntax.extract(List.of("\u0060[Guide](Missing.md)\u0060"), MarkdownLinkSyntax.Mode.INLINE_ONLY, false, false);
        assertEquals(1, legacy.targets().size(), "Legacy inline-only caller policy remains unchanged");
        assertFalse(inspect(literals + "\n[Guide][g]").isEmpty());
    }

    @Test void encodedAndNestedDestinationsWorkWhileCheckoutEscapesFail() throws Exception {
        Files.writeString(root.resolve("Owner (copy)+guide.md"), "# Owner\n\n## Contract\n");
        assertTrue(inspect("[Owner](<Owner%20(copy)+guide.md#contract> \"Reader label\")").isEmpty());
        assertFalse(inspect("[Escape](../outside.md)").isEmpty());
        assertFalse(inspect("[Invalid](bad%XY.md)").isEmpty());
    }

    @Test void htmlFragmentsRequireActualAttributesRatherThanDisplayedExamples() throws Exception {
        Files.writeString(root.resolve("Owner.html"), "<html><body><p data-id='fake'>id='also-fake'</p><section id='contract'>Contract</section></body></html>");
        assertTrue(inspect("[Owner](Owner.html#contract)").isEmpty());
        assertTrue(inspect("[Fake](Owner.html#fake)").stream().anyMatch(value -> value.code().equals("DOC-README-ANCHOR")));
        assertTrue(inspect("[Repair](Owner.html#contract)").isEmpty());
        var direct = new ArrayList<Violation>();
        DocumentationLocalLinks.validateTarget(root.resolve("Guide.html"), root, 7, "Owner.html#fake",
                DocumentationLocalLinks.Profile.references(), direct);
        assertEquals(7, direct.get(0).line());
        assertEquals("DOC-README-ANCHOR", direct.get(0).code());
        direct.clear();
        DocumentationLocalLinks.validateTarget(root.resolve("Guide.html"), root, 7, "Owner.html#contract",
                DocumentationLocalLinks.Profile.references(), direct);
        assertTrue(direct.isEmpty());
    }

    @Test void existingFileDoesNotRepairAMissingLocalFragment() throws Exception {
        Files.writeString(root.resolve("owner.md"), "# Owned contract\n");
        assertRejectedFragment("[Owner](owner.md#missing)", "missing");
        assertTrue(inspect("[Owner](owner.md#owned-contract)").isEmpty());
    }

    @Test void localExplicitIdsAndRepeatedHeadingSlugsRemainAddressable() throws Exception {
        String text = "<a id=\"stable-contract\"></a>\n# Contract revizuit\n\n## Scope\n\n## Scope\n";
        Files.writeString(root.resolve("Guide.md"), text);
        String links = "[Stable](#stable-contract) [Heading](#contract-revizuit) [Second](#scope-1)";
        assertTrue(inspect(text + "\n" + links).isEmpty());
    }

    @Test void commentsAndCodeExamplesCannotSupplyARealNavigationTarget() throws Exception {
        String text = "<!-- <a id=\"fake\"></a> -->\n<a data-id=\"metadata-only\" data-note=\"id='quoted-only'\"></a>\n"
                + "```markdown\n# Example only\n```\n# Real\n";
        Files.writeString(root.resolve("Guide.md"), text);
        for (String fragment : List.of("fake", "example-only", "metadata-only", "quoted-only"))
            assertRejectedFragment(text + "\n[Target](#" + fragment + ")", fragment);
        assertTrue(inspect(text + "\n[Target](#real)").isEmpty());
    }

    private void assertRejectedFragment(String text, String fragment) throws Exception {
        var findings = inspect(text);
        assertTrue(findings.stream().anyMatch(row -> row.code().equals("DOC-README-ANCHOR")
                && row.finding().contains("#" + fragment)
                && !row.fix().isBlank()), findings.toString());
    }
}
