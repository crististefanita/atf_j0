package atf.api.tests.governance.documentation;

import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;

/** Keeps rapid-scan README prose schematic instead of paragraph-heavy. */
@AtfComponentTest
public class DocumentationProseGovernanceTest {
    @Test
    void ownerReadmesKeepRapidScanProseWithinTheDocumentedLimit() throws Exception {
        Path root = locateProjectRoot();
        List<DocumentationGovernanceSupport.Violation> violations = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path))
                    .forEach(path -> validate(path, root, violations));
        }
        DocumentationGovernanceSupport.assertNoViolations(
                "README prose density governance", violations);
    }

    static void validate(Path path, Path root,
                         List<DocumentationGovernanceSupport.Violation> violations) {
        DocumentationGovernanceSupport.validateShared(path, root, violations,
                DocumentationGovernanceSupport.visualProfile(),
                atf.governance.documentation.DocumentationGovernance.Rule.PROSE);
    }
}
