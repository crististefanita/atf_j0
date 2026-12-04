package atf.api.tests.governance.documentation.structure;

import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import static atf.api.tests.governance.AtfGovernanceTestSupport.locateProjectRoot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Limits each documentation navigation group, including its index, to eight immediate entries. */
@AtfComponentTest
public class DocumentationOrganizationGovernanceTest {
    private static final int MAX_ENTRIES = 8;

    @Test
    void documentationHasSmallSemanticGroupsAndAnIndexForEveryGroup() throws Exception {
        DocumentationGovernanceSupport.assertNoViolations("documentation organization", inspect(locateProjectRoot()));
    }

    @Test
    void ninthDocumentOrChildGroupIsRejectedAndARealMoveRepairsTheSameTree(@TempDir Path root) throws Exception {
        Path docs = Files.createDirectories(root.resolve("docs"));
        Files.writeString(docs.resolve("README.md"), "# Documentation\n");
        for (int index = 1; index <= 8; index++) Files.writeString(docs.resolve("Guide" + index + ".md"), "# Guide\n");
        var violations = inspect(root);
        assertEquals(1, violations.size());
        assertEquals("DOC-DIRECTORY-SIZE", violations.getFirst().code());
        assertTrue(violations.getFirst().toString().contains("Guide8.md"));
        Path group = Files.createDirectory(docs.resolve("execution"));
        Files.writeString(group.resolve("README.md"), "# Execution\n");
        Files.move(docs.resolve("Guide7.md"), group.resolve("Guide7.md"));
        Files.move(docs.resolve("Guide8.md"), group.resolve("Guide8.md"));
        assertEquals(List.of(), inspect(root), "one index, six documents and one semantic child form eight entries");
        for (int index = 1; index <= 8; index++) {
            Path child = Files.createDirectories(group.resolve("topic" + index));
            Files.writeString(child.resolve("README.md"), "# Topic\n");
        }
        assertTrue(inspect(root).stream().anyMatch(v -> v.code().equals("DOC-DIRECTORY-SIZE")),
                "unbounded child folders must not bypass the navigation budget");
    }

    @Test
    void missingIndexIsDetectedAndGeneratedOrUnrelatedFilesDoNotInflateTheInventory(@TempDir Path root) throws Exception {
        Path docs = Files.createDirectories(root.resolve("docs"));
        Files.writeString(docs.resolve("Guide.md"), "# Guide\n");
        assertEquals("DOC-DIRECTORY-INDEX", inspect(root).getFirst().code());
        Files.writeString(docs.resolve("README.md"), "# Documentation\n");
        for (String directory : List.of("target", "artifacts", ".git")) {
            Path output = Files.createDirectories(docs.resolve(directory));
            for (int index = 0; index < 12; index++) Files.writeString(output.resolve("Generated" + index + ".md"), "# Output\n");
        }
        Files.writeString(docs.resolve("diagram.svg"), "<svg/>");
        assertEquals(List.of(), inspect(root));
    }

    @Test
    void moduleGuidesHaveTheSameIndexAndEightEntryContract(@TempDir Path root) throws Exception {
        Path projectDocs = Files.createDirectories(root.resolve("docs"));
        Files.writeString(projectDocs.resolve("README.md"), "# Documentation\n");
        Path module = Files.createDirectories(root.resolve("consumer"));
        Files.writeString(module.resolve("pom.xml"), "<project/>");
        Path docs = Files.createDirectory(module.resolve("docs"));
        for (int i = 0; i < 8; i++) Files.writeString(docs.resolve("Guide" + i + ".md"), "# Contract\n");
        assertTrue(inspect(root).stream().anyMatch(v -> v.code().equals("DOC-DIRECTORY-INDEX")));
        Files.writeString(docs.resolve("README.md"), "# Module contracts\n");
        assertTrue(inspect(root).stream().anyMatch(v -> v.code().equals("DOC-DIRECTORY-SIZE")));
        Path group = Files.createDirectory(docs.resolve("api"));
        Files.writeString(group.resolve("README.md"), "# API\n");
        Files.move(docs.resolve("Guide0.md"), group.resolve("Guide0.md"));
        Files.move(docs.resolve("Guide1.md"), group.resolve("Guide1.md"));
        assertEquals(List.of(), inspect(root), "A real responsibility split repairs the same module tree");
        assertTrue(DocumentationGovernanceSupport.isGovernedMarkdown(root, group.resolve("Guide0.md")),
                "Module contracts remain governed even when their filename is not README.md");
    }

    private static List<DocumentationGovernanceSupport.Violation> inspect(Path root) throws IOException {
        Path project = root.toAbsolutePath().normalize();
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        violations.addAll(inspectGroup(project, project.resolve("docs")));
        try (var modules = Files.list(project)) {
            for (Path module : modules.filter(Files::isDirectory)
                    .filter(path -> Files.isRegularFile(path.resolve("pom.xml"))).toList()) {
                if (Files.isDirectory(module.resolve("docs"))) violations.addAll(inspectGroup(project, module.resolve("docs")));
            }
        }
        return List.copyOf(violations);
    }

    private static List<DocumentationGovernanceSupport.Violation> inspectGroup(Path root, Path docs) throws IOException {
        var violations = new ArrayList<DocumentationGovernanceSupport.Violation>();
        Map<Path, TreeSet<String>> entries = new TreeMap<>();
        if (!Files.isDirectory(docs)) throw new IOException("Missing documentation root: " + docs);
        try (var files = Files.walk(docs)) {
            for (Path file : files.filter(Files::isRegularFile)
                    .filter(path -> DocumentationGovernanceSupport.isGovernedMarkdown(root, path)).toList()) {
                Path parent = file.getParent();
                entries.computeIfAbsent(parent, key -> new TreeSet<>()).add(file.getFileName().toString());
                while (!parent.equals(docs)) {
                    entries.computeIfAbsent(parent.getParent(), key -> new TreeSet<>()).add(parent.getFileName() + "/");
                    parent = parent.getParent();
                }
            }
        }
        for (var entry : entries.entrySet()) {
            Path index = entry.getKey().resolve("README.md");
            if (!Files.isRegularFile(index)) violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIRECTORY-INDEX", root, index, 1, "documentation group has no index",
                    "each semantic documentation group has one owner README",
                    "add a concise README.md linking its documents and parent index"));
            if (entry.getValue().size() > MAX_ENTRIES) violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-DIRECTORY-SIZE", root, index, 1, entry.getValue().size() + " entries: " + entry.getValue(),
                    "a documentation group has at most " + MAX_ENTRIES + " immediate documents and child groups, including its index",
                    "split by responsibility, update relative links and keep one index per group"));
        }
        return List.copyOf(violations);
    }
}
