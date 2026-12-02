package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Protects the renderer-neutral ATF README visual language. */
@AtfComponentTest
public class DocumentationStyleGovernanceTest {
    @Test
    void everyOwnerReadmeUsesTheRendererNeutralAtfStyle() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path))
                    .forEach(path -> validate(path, root, violations));
        }
        DocumentationGovernanceSupport.assertNoViolations("README ATF style governance", violations);
    }

    @ParameterizedTest
    @ValueSource(strings = {"A remaining ZXQ005ZXQ token.", "A damaged ZXQ005ZQ token.",
            "A stray ZXXQ token.", "A broken ▁word.", "Cancel the fucking pending."})
    void rejectsObservedTranslationArtifactsInVisibleProse(String prose, @TempDir Path root) throws Exception {
        Path readme = root.resolve("README.md");
        Files.writeString(readme, "# Contract\n\n" + prose + "\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, violations);
        assertTrue(violations.stream().anyMatch(item -> item.code().equals("DOC-STYLE-EDITORIAL")
                && item.line() == 3), "the diagnostic must identify the visible artifact and its line");
    }

    @Test
    void retainsLiteralExamplesAndMatchesFenceKindAndLength(@TempDir Path root) throws Exception {
        Path readme = root.resolve("README.md");
        Files.writeString(readme, String.join("\n", "# Contract", "",
                "Use `ZXQ005ZQ` as an example at https://example.test/ZXQ005ZQ.",
                "````java", "```", "String literal = \"ZXQ005ZQ\";", "````",
                "~~~text", "A ▁literal example.", "~~~", ""));
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, violations);
        assertTrue(violations.isEmpty(), () -> "literal examples must stay valid: " + violations);
    }

    @Test
    void checksDiagramLabelsAndRejectsAnUnclosedTildeFence(@TempDir Path root) throws Exception {
        Path readme = root.resolve("README.md");
        Files.writeString(readme, "# Contract\n\n~~~mermaid\nA[ZXQ005ZQ]\n````\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, violations);
        assertTrue(violations.stream().anyMatch(item -> item.code().equals("DOC-STYLE-EDITORIAL")
                && item.line() == 4));
        assertTrue(violations.stream().anyMatch(item -> item.code().equals("DOC-STYLE-FENCE")),
                "a backtick fence must not close a tilde fence");
    }

    @Test
    void checksYamlReasonsWithoutTreatingDataAsProse(@TempDir Path root) throws Exception {
        Path readme = root.resolve("README.md");
        Files.writeString(readme, "# Contract\n\n~~~YAML\ncode: ZXQ005ZQ\nreason: ZXQ005ZQ\n~~~\n");
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, violations);
        assertTrue(violations.size() == 1 && violations.getFirst().code().equals("DOC-STYLE-EDITORIAL")
                && violations.getFirst().line() == 5, "only the human-readable reason is editorial prose");
    }

    static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.STYLE);
    }
}
