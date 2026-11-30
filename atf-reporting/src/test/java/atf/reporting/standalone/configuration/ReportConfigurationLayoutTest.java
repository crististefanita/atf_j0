package atf.reporting.standalone.configuration;

import atf.reporting.configuration.AtfReportConfigurationContext;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class ReportConfigurationLayoutTest {
    @TempDir Path root;

    @ParameterizedTest
    @ValueSource(strings = {"atf.yaml", "atf.yml"})
    void discoversProjectOutputWithoutAnIdeOverride(String name) throws Exception {
        Path config = Files.createDirectories(root.resolve("config")).resolve(name);
        Files.writeString(config, yaml("project", "artifacts/reports"));
        Path nested = Files.createDirectories(root.resolve("module/src/test"));
        assertEquals(config, AtfReportConfigurationLoader.discover(nested));
        var discovered = AtfReportConfigurationLoader.load(new AtfReportConfigurationContext(nested, null, null));
        var explicit = AtfReportConfigurationLoader.load(config);
        assertEquals(root.resolve("artifacts/reports"), discovered.outputDirectory());
        assertEquals(explicit.outputDirectory(), discovered.outputDirectory());
        assertEquals(240, discovered.reportingSettings().assertionMaxDisplayCharacters());
    }

    @Test
    void configurationRelativeOutputRemainsTheDefault() throws Exception {
        Path config = Files.createDirectories(root.resolve("config")).resolve("atf.yaml");
        Files.writeString(config, "reporting:\n  extent:\n    outputDirectory: reports\n");
        assertEquals(config.getParent().resolve("reports"), AtfReportConfigurationLoader.load(config).outputDirectory());
    }

    @Test
    void rejectsEscapesFromEitherSelectedBase() throws Exception {
        Path config = Files.createDirectories(root.resolve("config")).resolve("atf.yaml");
        Files.writeString(config, yaml("configuration", "../outside"));
        assertThrows(IllegalStateException.class, () -> AtfReportConfigurationLoader.load(config));
        Files.writeString(config, yaml("project", "../outside"));
        assertThrows(IllegalStateException.class, () -> AtfReportConfigurationLoader.load(config));
    }

    @Test
    void rejectsUnknownBasesAndProjectModeOutsideTheDeclaredLayout() throws Exception {
        Path config = root.resolve("atf.yaml");
        Files.writeString(config, yaml("project", "reports"));
        assertThrows(IllegalStateException.class, () -> AtfReportConfigurationLoader.load(config));
        Files.writeString(config, yaml("working-directory", "reports"));
        assertThrows(IllegalStateException.class, () -> AtfReportConfigurationLoader.load(config));
    }

    private static String yaml(String base, String directory) {
        return "reporting:\n  extent:\n    outputDirectoryBase: " + base
                + "\n    outputDirectory: " + directory + "\n";
    }
}
