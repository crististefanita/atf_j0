package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Checks the stable visual contract of Mermaid diagrams embedded in README files. */
@AtfComponentTest
public class DocumentationDiagramGovernanceTest {
    @ParameterizedTest
    @ValueSource(strings = {"Harta modulelor", "Module map"})
    void rootModuleMapBudgetAppliesToBothEditions(String heading, @TempDir Path root) throws Exception {
        Path readme = root.resolve("README.md");
        String diagram = "# Owner\n\n## " + heading + "\n\n```mermaid\nflowchart LR\n"
                + "A[\"Neutral\"]\nB[\"Read model\"]\nA -->|uses| B\n```\n\n"
                + "<details>\n<summary>Legend — module boundary</summary>\n\nContract.\n</details>\n";
        Files.writeString(readme, diagram);
        var valid = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, valid);
        DocumentationGovernanceSupport.assertNoViolations("Localized root diagram", valid);
        Files.writeString(readme, diagram.replace("Read model", "An intentionally excessive node label"));
        var invalid = new java.util.ArrayList<DocumentationGovernanceSupport.Violation>();
        validate(readme, root, invalid);
        org.junit.jupiter.api.Assertions.assertTrue(invalid.stream()
                .anyMatch(value -> value.code().equals("DOC-DIAG-COMPACT")),
                "Translating a heading must not bypass the root diagram budget");
    }

    @Test
    void nonRootReadmeDiagramsKeepTheDocumentedVisualContract() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new java.util.ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path))
                    .forEach(path -> validate(path, root, violations));
        }

        DocumentationGovernanceSupport.assertNoViolations("README diagram governance", violations);
    }

    static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.DIAGRAM);
    }
}
