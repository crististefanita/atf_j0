package atf.governance.documentation.tables;

import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Qualifies a visible Markdown evidence table against caller-owned keys and source roles. */
public final class EvidenceTableRules {
    private static final Pattern SEPARATOR = Pattern.compile(":?-+:?");

    public enum Kind { MISSING_TABLE, INVALID_SEPARATOR, ROW_WIDTH, DUPLICATE_KEY, MISSING_KEY, SOURCE_LINK, BLANK_FIELD }

    /** Lines are one-based. A column is zero-based, or -1 for a finding about the whole table or row. */
    public record Finding(Kind kind, int line, int column, List<String> keys) {
        public Finding { keys = List.copyOf(keys); }
    }

    /** The predicate receives a normalized project-relative path. */
    public record LinkColumn(int column, Predicate<Path> owns) {
        public LinkColumn { Objects.requireNonNull(owns, "link owner predicate"); }
    }

    public record Profile(List<List<String>> headings, int keyColumn, List<LinkColumn> links, List<Integer> textColumns) {
        public Profile {
            headings = headings.stream().map(List::copyOf).toList();
            links = List.copyOf(links);
            textColumns = List.copyOf(textColumns);
            if (headings.isEmpty()) throw new IllegalArgumentException("GOV-EVIDENCE-HEADINGS: select at least one visible heading row");
            int width = headings.getFirst().size();
            if (width < 2 || headings.stream().anyMatch(row -> row.size() != width || row.stream().anyMatch(String::isBlank)))
                throw new IllegalArgumentException("GOV-EVIDENCE-HEADINGS: supply equally wide named headings");
            var claimed = new HashSet<Integer>();
            claim(claimed, width, keyColumn);
            for (var link : links) claim(claimed, width, link.column());
            for (int column : textColumns) claim(claimed, width, column);
        }

        private static void claim(Set<Integer> claimed, int width, int column) {
            if (column < 0 || column >= width || !claimed.add(column))
                throw new IllegalArgumentException("GOV-EVIDENCE-COLUMN: column roles must be distinct and inside the heading width");
        }
    }

    private EvidenceTableRules() { }

    /**
     * Finds each required inline-code key once across selected data rows. Source claims use lexical local
     * ownership; check target existence and anchors separately with the document link validator.
     */
    public static List<Finding> inspect(Path project, String document, MarkdownSource source, Profile profile, Set<String> required) {
        if (!CanonicalFiles.validRelative(document))
            throw new IllegalArgumentException("GOV-EVIDENCE-DOCUMENT: use a canonical project-relative document path");
        required = Set.copyOf(required);
        if (required.isEmpty() || required.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("GOV-EVIDENCE-KEYS: supply a nonempty set of named keys");
        Path root = project.toAbsolutePath().normalize();
        Path guide = root.resolve(document);
        var findings = new ArrayList<Finding>();
        var seen = new HashSet<String>();
        int firstHeading = 0;
        int width = profile.headings().getFirst().size();
        for (var table : source.tables()) {
            var rows = table.rows();
            if (!profile.headings().contains(rows.getFirst()) || !visible(source, table.start())) continue;
            if (firstHeading == 0) firstHeading = table.start();
            if (rows.size() < 2 || rows.get(1).size() != width || rows.get(1).stream().anyMatch(cell -> !SEPARATOR.matcher(cell).matches())) {
                findings.add(new Finding(Kind.INVALID_SEPARATOR, Math.min(table.start() + 1, table.end()), -1, List.of()));
                continue;
            }
            for (int index = 2; index < rows.size(); index++) {
                int line = table.start() + index;
                if (!visible(source, line)) continue;
                var row = rows.get(index);
                if (row.size() != width) {
                    findings.add(new Finding(Kind.ROW_WIDTH, line, -1, List.of()));
                    continue;
                }
                inspectRow(root, guide, row, line, profile, required, seen, findings);
            }
        }
        int location = Math.max(1, firstHeading);
        if (firstHeading == 0) findings.add(new Finding(Kind.MISSING_TABLE, location, -1, List.of()));
        for (String key : required.stream().filter(key -> !seen.contains(key)).sorted().toList())
            findings.add(new Finding(Kind.MISSING_KEY, location, profile.keyColumn(), List.of(key)));
        return List.copyOf(findings);
    }

    private static boolean visible(MarkdownSource source, int line) {
        return source.lines().get(line - 1).depth() == 0;
    }

    private static void inspectRow(Path root, Path guide, List<String> row, int line, Profile profile, Set<String> required,
                                   Set<String> seen, List<Finding> findings) {
        String subject = row.get(profile.keyColumn());
        var keys = MarkdownCodeSpans.ranges(subject).stream()
                .map(span -> subject.substring(span.contentStart(), span.contentEnd())).filter(required::contains).toList();
        if (keys.isEmpty()) return;
        for (String key : keys) if (!seen.add(key))
            findings.add(new Finding(Kind.DUPLICATE_KEY, line, profile.keyColumn(), List.of(key)));
        for (var link : profile.links()) if (!hasOwnedLink(root, guide, row.get(link.column()), link.owns()))
            findings.add(new Finding(Kind.SOURCE_LINK, line, link.column(), keys));
        for (int column : profile.textColumns()) if (row.get(column).isBlank())
            findings.add(new Finding(Kind.BLANK_FIELD, line, column, keys));
    }

    private static boolean hasOwnedLink(Path root, Path guide, String cell, Predicate<Path> owns) {
        for (var link : DocumentationLocalLinks.destinations(List.of(cell), true)) {
            Path relative;
            try {
                var target = DocumentationLinkTargets.resolve(root, guide, link.destination());
                if (target.isEmpty()) continue;
                relative = root.relativize(target.get().file());
            } catch (IllegalArgumentException invalid) {
                continue;
            }
            if (!relative.toString().isEmpty() && owns.test(relative)) return true;
        }
        return false;
    }
}
