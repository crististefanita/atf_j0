package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class DocumentationOwnerRegistryTest {
    @TempDir Path root;
    private static final DocumentationOwnerRegistry.Profile PROFILE = new DocumentationOwnerRegistry.Profile(Pattern.compile("[a-z][a-z0-9-]+"), ".md", true);

    @Test
    void ownerIdentityRejectsDuplicatesEmptyScopeAndEscapingPaths() throws Exception {
        var mechanism = prepare();
        assertThrows(IllegalArgumentException.class, () -> DocumentationOwnerRegistry.admit(root, List.of(), PROFILE));
        assertThrows(IllegalArgumentException.class, () -> DocumentationOwnerRegistry.admit(root, List.of(mechanism, mechanism), PROFILE));
        assertThrows(IllegalArgumentException.class, () -> DocumentationOwnerRegistry.admit(root,
                List.of(new DocumentationOwnerRegistry.Mechanism("mechanism", "../Entry.md", "Owner guide.md")), PROFILE));
        assertEquals(List.of(mechanism), DocumentationOwnerRegistry.admit(root, List.of(mechanism), PROFILE));
    }

    @Test
    void normalizedRoutesAcceptEncodedFilesAndRealAnchorsButRejectLiteralExamples() throws Exception {
        var mechanism = prepare();
        var file = root.resolve("Entry.md");
        assertTrue(DocumentationOwnerRegistry.routes(root, file, MarkdownSource.parse("[Owner](Owner%20guide.md#overview)"), List.of(mechanism)).isEmpty());
        for (String text : List.of("`[Owner](Owner%20guide.md)`", "```markdown\n[Owner](Owner%20guide.md)\n```",
                "[Reference](https://example.invalid/owner)", "[Owner](Owner%20guide.md#missing)"))
            assertEquals("DOC-OWNER-ROUTE", DocumentationOwnerRegistry.routes(root, file, MarkdownSource.parse(text), List.of(mechanism)).getFirst().code());
        assertTrue(DocumentationOwnerRegistry.routes(root, file, MarkdownSource.parse("<details>\n<summary>References</summary>\n\n[Owner](Owner%20guide.md)\n</details>"), List.of(mechanism)).isEmpty());
    }

    private DocumentationOwnerRegistry.Mechanism prepare() throws Exception {
        Files.writeString(root.resolve("Entry.md"), "# Entry\n");
        Files.writeString(root.resolve("Owner guide.md"), "# Owner\n\n## Overview\n");
        return new DocumentationOwnerRegistry.Mechanism("mechanism", "Entry.md", "Owner guide.md");
    }
}
