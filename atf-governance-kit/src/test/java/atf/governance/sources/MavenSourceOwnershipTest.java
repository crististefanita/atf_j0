package atf.governance.sources;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class MavenSourceOwnershipTest {
    private static final Set<String> EXCLUDED = Set.of(".git", "target");

    @Test
    void requiredSourceSetsRejectMissingEmptyAndRedirectedInputs(@TempDir Path root) throws Exception {
        reactor(root, "first");
        Path module = Files.createDirectory(root.resolve("first"));
        Path pom = module.resolve("pom.xml");
        Files.writeString(pom, "<project/>");
        var modules = List.of("first");
        Path main = javaFile(module, "src/main/java/Main.java");
        var missing = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, modules, EXCLUDED));
        assertTrue(missing.getMessage().contains("first/src/test/java"), missing::getMessage);
        Path tests = Files.createDirectories(module.resolve("src/test/java"));
        var empty = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, modules, EXCLUDED));
        assertTrue(empty.getCause().getMessage().contains("GOV-SOURCE-INVENTORY-EMPTY"), empty::getMessage);
        Path test = javaFile(module, "src/test/java/Unit.java");

        Files.writeString(pom, "<project><build><testSourceDirectory>elsewhere</testSourceDirectory></build></project>");
        var redirect = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, modules, EXCLUDED));
        assertTrue(redirect.getMessage().contains("GOV-SOURCE-OWNER") && redirect.getMessage().contains("first/src/test/java"),
                redirect::getMessage);
        Files.writeString(pom, "<project><build><testSourceDirectory>src/test/java</testSourceDirectory></build></project>");
        javaFile(module, "target/generated-sources/Generated.java");
        assertEquals(List.of(main, test), MavenSourceOwnership.requireJava(root, modules, EXCLUDED));

        for (String orphan : List.of("src/main/java/Orphan.java", "first/src/test/fixtures/Orphan.java",
                "unlisted/src/main/java/Orphan.java")) {
            Path misplaced = javaFile(root, orphan);
            var failure = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, modules, EXCLUDED));
            assertTrue(failure.getMessage().contains("GOV-SOURCE-OWNER") && failure.getMessage().contains(orphan)
                    && failure.getMessage().contains("Repair hint:"), failure::getMessage);
            Path repaired = Files.move(misplaced, tests.resolve(misplaced.getFileName()));
            assertEquals(List.of(main, repaired, test), MavenSourceOwnership.requireJava(root, modules, EXCLUDED));
            Files.delete(repaired);
        }
    }

    @Test
    void ownershipPreservesDeclaredOrderAndRefusesIncompleteOrUnsafeProfiles(@TempDir Path root) throws Exception {
        reactor(root, "zeta", "alpha");
        var ordered = new java.util.ArrayList<Path>();
        for (String module : List.of("zeta", "alpha")) {
            Path directory = Files.createDirectory(root.resolve(module));
            Files.writeString(directory.resolve("pom.xml"), "<project/>");
            ordered.add(javaFile(directory, "src/main/java/Main.java"));
            ordered.add(javaFile(directory, "src/test/java/Unit.java"));
        }
        for (List<String> invalid : List.of(List.of("alpha", "zeta"), List.of("zeta"), List.of("zeta", "zeta"),
                List.of("../zeta", "alpha"), List.of("${module}", "alpha"))) {
            var error = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, invalid, EXCLUDED));
            assertTrue(error.getMessage().contains("GOV-MODULE-INVENTORY"), error::getMessage);
        }
        assertEquals(ordered, MavenSourceOwnership.requireJava(root, List.of("zeta", "alpha"), EXCLUDED));
        var exclusion = assertThrows(IOException.class,
                () -> MavenSourceOwnership.requireJava(root, List.of("zeta", "alpha"), Set.of("zeta/src")));
        assertTrue(exclusion.getMessage().contains("GOV-SOURCE-EXCLUSIONS"), exclusion::getMessage);

        Files.writeString(root.resolve("zeta/pom.xml"), "<project><modules><module>nested</module></modules></project>");
        var nested = assertThrows(IOException.class, () -> MavenSourceOwnership.requireJava(root, List.of("zeta", "alpha"), EXCLUDED));
        assertTrue(nested.getMessage().contains("GOV-MODULE-INVENTORY") && nested.getMessage().contains("zeta"), nested::getMessage);
    }

    private static void reactor(Path root, String... modules) throws IOException {
        String declarations = java.util.Arrays.stream(modules).map(module -> "<module>" + module + "</module>")
                .collect(java.util.stream.Collectors.joining());
        Files.writeString(root.resolve("pom.xml"), "<project><modules>" + declarations + "</modules></project>");
    }

    private static Path javaFile(Path directory, String relative) throws IOException {
        Path path = directory.resolve(relative);
        Files.createDirectories(path.getParent());
        return Files.writeString(path, "class " + path.getFileName().toString().replace(".java", "") + " {}");
    }
}
