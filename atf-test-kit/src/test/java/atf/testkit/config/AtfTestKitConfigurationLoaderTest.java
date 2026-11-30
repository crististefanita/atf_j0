package atf.testkit.config;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfUnitTest
class AtfTestKitConfigurationLoaderTest {
    @TempDir
    Path temp;

    @Test
    void loadsRelativeRootsAndExactPlugAndPlaySelections() throws Exception {
        Path config = temp.resolve("atf-test-kit.yaml");
        Files.writeString(config, """
                testKit:
                  sourceRoots: [atf-tests/src/test/java]
                  resourceRoots: [atf-tests/src/test/resources]
                  plans:
                    selected-api:
                      - atf.api.tests.UsersApiScenarios#readUser
                      - atf.api.tests.PostsApiScenarios#createPost
                """);

        var loaded = AtfTestKitConfigurationLoader.load(config);

        assertEquals(Path.of("atf-tests/src/test/java"), loaded.sourceRoots().getFirst());
        assertEquals(2, loaded.selections("selected_api").size());
        assertEquals("createPost", loaded.selections("selected-api").getLast().methodName());
        assertEquals(temp.resolve("atf-tests/src/test/java").toAbsolutePath().normalize(),
                loaded.resolve(loaded.sourceRoots().getFirst()));
    }

    @Test
    void rejectsAbsoluteConfiguredRoots() throws Exception {
        Path config = temp.resolve("atf-test-kit.yaml");
        Files.writeString(config, "testKit:\n  sourceRoots: [C:/outside]\n");

        assertThrows(IllegalStateException.class, () -> AtfTestKitConfigurationLoader.load(config));
    }

    @Test
    void discoversTheSharedAtfYamlWhenItContainsTheOptionalTestKitSection() throws Exception {
        Path project = Files.createDirectories(temp.resolve("project"));
        Path nested = Files.createDirectories(project.resolve("module/target"));
        Files.writeString(project.resolve("atf.yaml"), """
                testKit:
                  plans:
                    smoke:
                      - atf.api.tests.UsersApiScenarios#readUser
                """);

        var loaded = AtfTestKitConfigurationLoader.load(
                new AtfTestKitConfigurationContext(nested, null, null));

        assertEquals(1, loaded.selections("smoke").size());
        assertEquals(project.resolve("atf.yaml").toAbsolutePath().normalize(), loaded.configFile());
    }

    @Test
    void discoversConfigFolderAndResolvesOptInProjectRoots() throws Exception {
        for (String fileName : java.util.List.of("atf.yaml", "atf.yml", "atf-test-kit.yaml", "atf-test-kit.yml")) {
            verifyProjectRoots(fileName);
        }
    }

    private void verifyProjectRoots(String fileName) throws Exception {
        Path project = Files.createDirectories(temp.resolve(fileName + "-project"));
        Path config = Files.createDirectories(project.resolve("config")).resolve(fileName);
        Files.writeString(config, "testKit:\n  baseDirectory: project\n  sourceRoots: [tests]\n");
        Path nested = Files.createDirectories(project.resolve("module/src/test"));
        var loaded = AtfTestKitConfigurationLoader.load(new AtfTestKitConfigurationContext(nested, null, null));
        assertEquals(config, loaded.configFile());
        assertEquals(project.resolve("tests"), loaded.resolve(loaded.sourceRoots().getFirst()));
        assertThrows(IllegalArgumentException.class, () -> loaded.resolve(Path.of("../outside")));
        assertEquals(loaded, AtfTestKitConfigurationLoader.load(config));
    }

    @Test
    void preservesConfigurationRelativeDefaultsAndNearestRootPrecedence() throws Exception {
        Path config = Files.createDirectories(temp.resolve("config")).resolve("atf.yaml");
        Files.writeString(config, "testKit: {}\n");
        var loaded = AtfTestKitConfigurationLoader.load(config);
        assertEquals(temp.resolve("config/src/test/java"), loaded.resolve(loaded.sourceRoots().getFirst()));
        Path legacy = Files.writeString(temp.resolve("atf-test-kit.yml"), "testKit: {}\n");
        assertEquals(legacy, AtfTestKitConfigurationLoader.discover(temp));
        Path module = Files.createDirectories(temp.resolve("module"));
        Path local = Files.createDirectories(module.resolve("config")).resolve("atf.yml");
        Files.writeString(local, "testKit: {}\n");
        assertEquals(local, AtfTestKitConfigurationLoader.discover(module));
    }

    @Test
    void rejectsUnknownBaseAndProjectBaseOutsideConfigFolder() throws Exception {
        Path config = temp.resolve("atf.yaml");
        Files.writeString(config, "testKit:\n  baseDirectory: elsewhere\n");
        assertThrows(IllegalStateException.class, () -> AtfTestKitConfigurationLoader.load(config));
        Files.writeString(config, "testKit:\n  baseDirectory: project\n");
        assertThrows(IllegalStateException.class, () -> AtfTestKitConfigurationLoader.load(config));
    }
}
