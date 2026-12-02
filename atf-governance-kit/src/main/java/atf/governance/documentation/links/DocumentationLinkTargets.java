package atf.governance.documentation.links;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

/** Resolves URI destinations once for link diagnostics and document ownership. */
public final class DocumentationLinkTargets {
    private static final Pattern DRIVE_PATH = Pattern.compile("^[A-Za-z]:");
    public record Local(Path file, String anchor) { }
    public static final class NonPortable extends IllegalArgumentException {
        private NonPortable(String destination) { super("Non-portable local destination: " + destination); }
    }

    public static Optional<Local> resolve(Path root, Path source, String destination) {
        if (destination.contains("<configured")) return Optional.empty();
        String target = destination.trim().replaceFirst("^<", "").replaceFirst(">$", "");
        String normalized = target.toLowerCase(java.util.Locale.ROOT);
        if (normalized.startsWith("http://") || normalized.startsWith("https://")
                || normalized.startsWith("mailto:") || target.contains("${") || target.contains("<configured"))
            return Optional.empty();
        int separator = target.indexOf('#');
        String file = separator < 0 ? target : target.substring(0, separator);
        String anchor = separator < 0 ? "" : target.substring(separator + 1);
        String local = decode(file);
        if (DRIVE_PATH.matcher(local).find() || local.startsWith("/") || local.startsWith("\\")
                || local.regionMatches(true, 0, "file:", 0, 5)) throw new NonPortable(destination);
        Path resolved = (file.isBlank() ? source : source.getParent().resolve(local)).toAbsolutePath().normalize();
        if (!resolved.startsWith(root.toAbsolutePath().normalize())) throw new NonPortable(destination);
        return Optional.of(new Local(resolved, decode(anchor)));
    }

    private static String decode(String text) {
        return java.net.URLDecoder.decode(text.replace("+", "%2B"), StandardCharsets.UTF_8);
    }

    private DocumentationLinkTargets() { }
}
