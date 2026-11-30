package atf.core.config.source;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/** Finds the nearest ATF configuration, preserving root-file precedence. */
public final class AtfConfigurationFiles {
    public static final List<String> DEFAULT_NAMES = List.of("atf.yaml", "atf.yml");
    private static final List<String> DIRECTORIES = List.of("", "config");

    private AtfConfigurationFiles() { }

    public static Path discover(Path startDirectory, Collection<String> fileNames) {
        Path current = Objects.requireNonNull(startDirectory, "startDirectory").toAbsolutePath().normalize();
        List<String> names = List.copyOf(Objects.requireNonNull(fileNames, "fileNames"));
        if (names.isEmpty() || names.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("fileNames must contain non-blank names");
        }
        if (!Files.isDirectory(current)) current = current.getParent();
        while (current != null) {
            for (String directory : DIRECTORIES) {
                Path base = current.resolve(directory);
                for (String name : names) {
                    Path candidate = base.resolve(name).normalize();
                    if (base.equals(candidate.getParent()) && Files.isRegularFile(candidate)) return candidate;
                }
            }
            current = current.getParent();
        }
        return null;
    }
}
