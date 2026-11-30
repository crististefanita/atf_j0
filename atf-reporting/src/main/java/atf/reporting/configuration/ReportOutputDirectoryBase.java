package atf.reporting.configuration;

import java.nio.file.Path;
import java.util.Locale;

/** Explicit output anchor; configuration-relative behavior remains the default. */
enum ReportOutputDirectoryBase {
    CONFIGURATION, PROJECT;

    static ReportOutputDirectoryBase parse(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "configuration" -> CONFIGURATION;
            case "project" -> PROJECT;
            default -> throw new IllegalStateException(
                    "ATF report outputDirectoryBase must be configuration or project: " + value);
        };
    }

    Path resolve(Path configurationDirectory) {
        if (this == CONFIGURATION) return configurationDirectory;
        Path project = configurationDirectory.getParent();
        if (project == null || !configurationDirectory.equals(project.resolve("config"))) {
            throw new IllegalStateException("Project output base requires YAML directly inside a config directory");
        }
        return project;
    }
}
