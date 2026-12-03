package atf.governance.documentation.links;

import atf.governance.documentation.DocumentationGovernanceSupport;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** One local-link parser shared by README structure, the docs scan and explicit targets. */
public final class DocumentationLocalLinks {
    private DocumentationLocalLinks() { }

    public static void validate(Path path, Path root, List<String> lines,
                                           List<DocumentationGovernanceSupport.Violation> violations) {
        validate(path, root, lines, Profile.legacy(), violations);
    }

    public record Profile(MarkdownLinkSyntax.Mode mode, boolean includeImages, boolean maskInlineCode, boolean htmlFragments) {
        public Profile { java.util.Objects.requireNonNull(mode, "link mode"); }
        public static Profile legacy() { return new Profile(MarkdownLinkSyntax.Mode.INLINE_ONLY, false, false, false); }
        public static Profile references() { return new Profile(MarkdownLinkSyntax.Mode.REFERENCES, true, true, true); }
    }

    public static void validate(Path path, Path root, List<String> lines, Profile profile,
                                List<DocumentationGovernanceSupport.Violation> violations) {
        var inventory = MarkdownLinkSyntax.extract(lines, profile.mode(), profile.includeImages(), profile.maskInlineCode());
        for (var missing : inventory.missing()) violations.add(DocumentationGovernanceSupport.violation(
                "DOC-README-LINK", root, path, missing.line(), "missing reference definition: " + missing.identity(),
                "explicit references need an existing local definition", "restore the definition or repair its identity"));
        for (var link : inventory.targets()) validateTarget(path, root, link.line(), link.destination(), profile, violations);
    }

    /** Direct HTML/source routes use the same physical URI and fragment validation as parsed Markdown links. */
    public static void validateTarget(Path path, Path root, int line, String destination, Profile profile,
                                      List<DocumentationGovernanceSupport.Violation> violations) {
        if (line < 1) throw new IllegalArgumentException("GOV-LINK-LINE: use a positive physical source line");
        Path checkout = root.toAbsolutePath().normalize();
        int index = line - 1;
        String anchor;
        Path resolved;
        try {
            var target = DocumentationLinkTargets.resolve(checkout, path, destination);
            if (target.isEmpty()) return;
            resolved = target.get().file();
            anchor = target.get().anchor();
        } catch (DocumentationLinkTargets.NonPortable invalid) {
            nonPortable(violations, root, path, index + 1, destination);
            return;
        } catch (IllegalArgumentException invalid) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-README-LINK", root, path, index + 1,
                    "local link has an invalid path or percent escape: " + destination,
                    "local link destinations must be valid URI paths and fragments",
                    "correct the path or encode the literal percent sign as %25"));
            return;
        }
        if (!Files.exists(resolved)) {
            violations.add(DocumentationGovernanceSupport.violation(
                    "DOC-README-LINK", root, path, index + 1,
                    "local link points to missing target: " + destination,
                    "owner README links must resolve from the file that declares them",
                    "correct the relative path, or remove the link if the target is no longer an owner"));
        } else {
            try {
                if (!resolved.toRealPath().startsWith(checkout.toRealPath())) {
                    nonPortable(violations, root, path, index + 1, destination);
                    return;
                }
                if (!anchor.isEmpty() && resolved.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".md")
                        && !MarkdownAnchorIndex.anchors(Files.readAllLines(resolved)).contains(anchor)) {
                    violations.add(DocumentationGovernanceSupport.violation(
                            "DOC-README-ANCHOR", root, path, index + 1,
                            "local link points to missing Markdown fragment: " + destination,
                            "the destination heading or explicit HTML anchor must exist outside fenced examples",
                            "correct the fragment, restore the destination heading, or add its stable HTML anchor"));
                }
                if (profile.htmlFragments() && !anchor.isEmpty()
                        && resolved.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".html")
                        && !atf.governance.documentation.html.HtmlFacts.ids(Files.readString(resolved)).contains(anchor))
                    violations.add(DocumentationGovernanceSupport.violation("DOC-README-ANCHOR", root, path, index + 1,
                            "local link points to missing HTML fragment: " + destination,
                            "the target must declare a real HTML id", "restore the actual target id or repair the fragment"));
            } catch (java.io.IOException unreadable) {
                violations.add(DocumentationGovernanceSupport.violation(
                        "DOC-README-LINK", root, path, index + 1,
                        "local link target could not be read: " + destination,
                        "local paths and fragments must be readable inside the checkout",
                        "fix the target encoding or filesystem access"));
            }
        }
    }

    public record Destination(int line, String destination) { }

    /** The same link projection serves validation and ownership; callers may additionally exclude inline examples. */
    public static List<Destination> destinations(List<String> lines, boolean maskInlineCode) {
        return destinations(atf.governance.markdown.MarkdownSource.parse(String.join("\n", lines)), maskInlineCode);
    }

    public static List<Destination> destinations(atf.governance.markdown.MarkdownSource source, boolean maskInlineCode) {
        return MarkdownLinkSyntax.extract(source.visibleLines(), MarkdownLinkSyntax.Mode.INLINE_ONLY, false, maskInlineCode).targets();
    }

    private static void nonPortable(List<DocumentationGovernanceSupport.Violation> violations,
                                    Path root, Path source, int line, String destination) {
        violations.add(DocumentationGovernanceSupport.violation(
                "DOC-LINK-PORTABILITY", root, source, line,
                "local destination depends on this machine or another checkout: " + destination,
                "use a relative path inside the checkout or a versioned remote reference",
                "move the local contract into the checkout or link to the external owner by URL"));
    }

}
