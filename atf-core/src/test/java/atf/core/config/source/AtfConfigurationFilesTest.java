package atf.core.config.source;

import atf.core.config.module.AtfModule;
import atf.core.config.module.AtfModuleConfigurationLoader;
import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class AtfConfigurationFilesTest {
    @TempDir Path root;

    @ParameterizedTest
    @ValueSource(strings = {"atf.yaml", "atf.yml"})
    void discoversTheConfigDirectoryFromNestedIdeWorkingDirectories(String name) throws Exception {
        Path config = Files.createDirectories(root.resolve("config")).resolve(name);
        Files.writeString(config, "modules: [api]\napi:\n  baseUri: https://config.invalid\n");
        Path nested = Files.createDirectories(root.resolve("module/src/test"));
        assertEquals(config, ApiBootstrapConfigurationLoader.discover(nested));
        assertEquals(config, AtfModuleConfigurationLoader.discover(nested));
        assertEquals("https://config.invalid",
                ApiBootstrapConfigurationLoader.load(config).settings().baseUri().toString());
        assertEquals(Set.of(AtfModule.API), AtfModuleConfigurationLoader.load(config).modules());
    }

    @Test
    void theNearestProjectWinsAndItsLegacyRootFileKeepsPrecedence() throws Exception {
        Files.writeString(root.resolve("atf.yaml"), "modules: [core]\n");
        Path module = Files.createDirectories(root.resolve("module"));
        Path configured = Files.createDirectories(module.resolve("config")).resolve("atf.yml");
        Files.writeString(configured, "modules: [api]\n");
        Path nested = Files.createDirectories(module.resolve("src/test"));
        assertEquals(configured, AtfModuleConfigurationLoader.discover(nested));
        Path legacy = Files.writeString(module.resolve("atf.yaml"), "modules: [ui]\n");
        assertEquals(legacy, AtfModuleConfigurationLoader.discover(nested));
        assertEquals(legacy, ApiBootstrapConfigurationLoader.discover(nested));
    }

    @Test
    void ignoresDirectoriesNamedLikeConfigurationFiles() throws Exception {
        Files.createDirectories(root.resolve("atf.yaml"));
        Path configured = Files.createDirectories(root.resolve("config")).resolve("atf.yml");
        Files.writeString(configured, "modules: [api]\n");
        assertEquals(configured, ApiBootstrapConfigurationLoader.discover(root.resolve("not-created")));
    }
}
