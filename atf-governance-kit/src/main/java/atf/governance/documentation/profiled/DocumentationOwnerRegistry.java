package atf.governance.documentation.profiled;

import atf.governance.ProjectScope;
import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;

/** Canonical owner identity and reciprocal navigation; registry formats and project ownership data remain local. */
public final class DocumentationOwnerRegistry {
    public record Mechanism(String id, String entry, String owner) { }

    public record Profile(Pattern identity, String suffix, boolean distinctOwners) {
        public Profile {
            java.util.Objects.requireNonNull(identity);
            if (suffix == null || suffix.isBlank()) throw new IllegalArgumentException("DOC-OWNER-PROFILE: explicit document suffix required");
        }
    }

    private DocumentationOwnerRegistry() { }

    public static List<Mechanism> admit(Path root, Collection<Mechanism> selected, Profile profile) throws IOException {
        if (selected == null || selected.isEmpty()) throw new IllegalArgumentException("invalid or empty registry");
        var ids = new HashSet<String>();
        var owners = new HashSet<String>();
        var result = new ArrayList<Mechanism>();
        for (Mechanism mechanism : selected) {
            if (mechanism == null || mechanism.id() == null || mechanism.entry() == null || mechanism.owner() == null)
                throw new IllegalArgumentException("mechanism id, entry and owner must be text");
            if (!profile.identity().matcher(mechanism.id()).matches() || !ids.add(mechanism.id())
                    || profile.distinctOwners() && !owners.add(mechanism.owner()) || mechanism.entry().equals(mechanism.owner()))
                throw new IllegalArgumentException("duplicate or ambiguous mechanism ownership");
            requirePath(mechanism.entry(), profile.suffix());
            requirePath(mechanism.owner(), profile.suffix());
            ProjectScope.required(root, List.of(mechanism.entry(), mechanism.owner()));
            result.add(mechanism);
        }
        return List.copyOf(result);
    }

    private static void requirePath(String value, String suffix) {
        if (!value.endsWith(suffix) || value.contains("\\") || value.contains(":") || value.startsWith("/")
                || java.util.Arrays.stream(value.split("/", -1)).anyMatch(part -> part.isEmpty() || part.equals(".") || part.equals("..")))
            throw new IllegalArgumentException("non-canonical document path: " + value);
    }

    public static List<Check> routes(Path root, Path file, MarkdownSource source, List<Mechanism> mechanisms) {
        Path project = root.toAbsolutePath().normalize();
        Path inspected = file.toAbsolutePath().normalize();
        if (!inspected.startsWith(project)) throw new IllegalArgumentException("DOC-OWNER-SCOPE: inspected document is outside the project");
        String relative = project.relativize(inspected).toString().replace('\\', '/');
        var findings = new ArrayList<Check>();
        var links = DocumentationLocalLinks.destinations(source, true);
        for (Mechanism mechanism : mechanisms) {
            String destination = relative.equals(mechanism.entry()) ? mechanism.owner()
                    : relative.equals(mechanism.owner()) ? mechanism.entry() : null;
            if (destination == null) continue;
            boolean present = links.stream().anyMatch(link -> matches(project, inspected, link.destination(), destination));
            if (!present) findings.add(new Check("DOC-OWNER-ROUTE", 1, mechanism.id() + " has no direct route to " + destination,
                    "Restore a project-relative Markdown link to the responsible document; examples and external references are not ownership routes."));
        }
        return List.copyOf(findings);
    }

    private static boolean matches(Path root, Path file, String link, String expected) {
        try {
            var target = DocumentationLinkTargets.resolve(root, file, link);
            if (target.isEmpty() || !target.get().file().equals(root.resolve(expected)) || !Files.isRegularFile(target.get().file())) return false;
            return target.get().anchor().isEmpty() || MarkdownAnchorIndex.anchors(Files.readAllLines(target.get().file())).contains(target.get().anchor());
        } catch (IOException | IllegalArgumentException invalid) { return false; }
    }
}
