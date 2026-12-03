package atf.governance;

import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Real source-root admission and invalid/repaired inventories, independent of consumer module names. */
class SourceInventoryTest {
    private static final Set<String> EXCLUDED = Set.of(".git", "target", "artifacts", ".tmp");

    @Test void literalRootsDefaultsAndOverlapsPreserveAuthoredOutputNamedPackages(@TempDir Path root) throws Exception {
        write(root, "pom.xml", "<project><modules><module>owned</module></modules></project>");
        write(root, "owned/pom.xml", "<project><build><sourceDirectory>src</sourceDirectory><testSourceDirectory>src/test</testSourceDirectory></build></project>");
        Path first = write(root, "owned/src/legal/target/First.java", "class First {}");
        Path second = write(root, "owned/src/test/legal/artifacts/Second.java", "class Second {}");
        Path conventional = write(root, "standard/src/main/java/Third.java", "class Third {}");
        write(root, "standard/pom.xml", "<project><!-- <sourceDirectory>ignored</sourceDirectory> --></project>");
        write(root, "owned/target/stale/pom.xml", "not XML");
        var inventory = SourceInventory.maven(root, EXCLUDED);
        assertEquals(Set.of(first, second, conventional), Set.copyOf(inventory.allSources()));
        assertEquals(List.of(second), inventory.testSources());
        assertEquals(3, inventory.poms().size());
        assertEquals(List.of("owned"), inventory.declaredModules());
        assertEquals(List.of("owned"), SourceInventory.declaredModules(root.resolve("pom.xml")));
        assertThrows(IOException.class, () -> SourceInventory.requireDistinctRoots(root, inventory.roots()));
        SourceInventory.requireDistinctRoots(root, inventory.roots().stream().filter(source -> !source.test()).toList());
        assertEquals(List.of("owned"), SourceInventory.reactorModules(root, inventory.poms()));
        assertEquals(first.getParent(), SourceRoot.resolveDirectory(root, "owned/src/legal/target"));
        assertThrows(IOException.class, () -> SourceRoot.resolveDirectory(root, "owned/../standard"));
    }

    @Test void additionalRootsAreExplicitLiteralPolicyAndRequiredInventoriesCannotBeEmpty(@TempDir Path root) throws Exception {
        Path module = Files.createDirectories(root.resolve("plain-build"));
        Path source = write(root, "plain-build/custom/java/Real.java", "class Real {}");
        var additional = SourceRoot.admit(root, module, "custom/java", true);
        assertEquals(List.of(source), SourceInventory.requireFiles(root, List.of(additional, additional)));
        assertEquals(List.of(), SourceInventory.files(root, List.of()));
        assertThrows(IOException.class, () -> SourceInventory.requireFiles(root, List.of()));
        for (String invalid : List.of("", ".", "../escaped", "${generated}", root.toString(), "missing")) {
            assertThrows(IOException.class, () -> SourceRoot.admit(root, module, invalid, false), invalid);
        }
        assertThrows(IOException.class, () -> SourceInventory.files(root,
                List.of(new SourceRoot(module, root.resolve("outside"), false))));
        assertEquals(List.of(source), SourceInventory.requireFiles(root, List.of(additional)));
    }

    @Test void explicitEmptyAndMissingDirectoriesAreRefusedUntilTheSameLayoutIsRepaired(@TempDir Path root) throws Exception {
        Path pom = write(root, "module/pom.xml", "<project><build><sourceDirectory> </sourceDirectory></build></project>");
        assertThrows(IOException.class, () -> SourceInventory.maven(root, EXCLUDED));
        Files.writeString(pom, "<project><build><sourceDirectory>custom</sourceDirectory></build></project>");
        assertThrows(IOException.class, () -> SourceInventory.maven(root, EXCLUDED));
        assertEquals(List.of(), SourceInventory.maven(root, EXCLUDED, false).allSources());
        Path repaired = write(root, "module/custom/Repaired.java", "class Repaired {}");
        assertEquals(List.of(repaired), SourceInventory.maven(root, EXCLUDED).allSources());
        Files.writeString(pom, "<project/>");
        assertEquals(List.of(), SourceInventory.maven(root, EXCLUDED).allSources());
    }

    @Test void existingLinkedRootsAreReadOnlyFixturesWhileContainmentAndRepairAlwaysExecute(@TempDir Path temp, TestReporter reporter) throws Exception {
        Path root = Files.createDirectories(temp.resolve("project"));
        Path module = Files.createDirectories(root.resolve("module"));
        Path outside = Files.createDirectories(temp.resolve("outside"));
        write(outside, "External.java", "class External {}");
        assertThrows(IOException.class, () -> SourceInventory.files(root,
                List.of(new SourceRoot(module, outside, false))));
        Path repaired = write(root, "module/src/main/java/Repaired.java", "class Repaired {}");
        var admitted = SourceRoot.admit(root, module, "src/main/java", false);
        assertEquals(List.of(repaired), SourceInventory.requireFiles(root, List.of(admitted)));
        String selection = System.getProperty("atf.governance.existingLink", "");
        if (selection.isBlank()) {
            reporter.publishEntry("GOV-SOURCE-LINK-COVERAGE", "Existing linked fixture not supplied; containment and repair executed");
            return;
        }
        Path existing = Path.of(selection).toAbsolutePath().normalize();
        assertTrue(Files.isDirectory(existing), "Explicit read-only link fixture must exist");
        assertNotEquals(existing, existing.toRealPath(), "Explicit fixture must be a real linked path");
        assertThrows(IOException.class, () -> SourceInventory.files(existing));
        assertThrows(IOException.class, () -> SourceInventory.maven(existing, EXCLUDED));
        reporter.publishEntry("GOV-SOURCE-LINK-COVERAGE", "Existing linked root rejected without mutation");
    }

    @Test void recursiveReactorModulesRejectMissingRepeatedAndNonliteralOwnersUntilRepaired(@TempDir Path root) throws Exception {
        Path pom = write(root, "pom.xml", "<project><modules><module>owned</module></modules></project>");
        write(root, "owned/pom.xml", "<project/>");
        var admitted = SourceInventory.poms(root, EXCLUDED);
        assertEquals(List.of("owned"), SourceInventory.reactorModules(root, admitted));
        for (String invalid : List.of("", "../outside", "${selected}", "owned/../owned", "missing")) {
            Files.writeString(pom, "<project><modules><module>" + invalid + "</module></modules></project>");
            assertThrows(IOException.class, () -> SourceInventory.reactorModules(root, admitted), invalid);
        }
        Files.writeString(pom, "<project><modules><module>owned</module><module>owned</module></modules></project>");
        assertThrows(IOException.class, () -> SourceInventory.reactorModules(root, admitted));
        Files.writeString(pom, "<project><modules><module>owned</module></modules></project>");
        assertEquals(List.of("owned"), SourceInventory.reactorModules(root, admitted));
    }

    private static Path write(Path root, String relative, String text) throws IOException {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        return Files.writeString(file, text);
    }
}
