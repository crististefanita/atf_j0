package atf.governance.documentation.diagram;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/** Keeps diagram explanations collapsed, structurally complete and easy to scan. */
public final class DocumentationLegendRules {
    static final String PLAIN_OR_STRONG_LABEL = "(?:[^<]+|\\s*<strong>[^<]+</strong>\\s*)";
    private static final Pattern SUMMARY = Pattern.compile("(?i)<summary>(" + PLAIN_OR_STRONG_LABEL + ")</summary>");
    private static final Pattern TITLE = Pattern.compile("(?iuU)Legend(?:ă)?\\b.*");
    private static final Pattern BULLET = Pattern.compile("^-\\s+\\S.*");

    public static void validate(Path path, Path root, List<String> lines, int diagramEnd, List<Violation> violations) {
        int opening = nextContent(lines, diagramEnd + 1);
        if (opening == lines.size() || !lines.get(opening).trim().equals("<details>")) {
            add(violations, "DOC-DIAG-LEGEND", path, root, diagramEnd,
                    "diagram is not immediately followed by a collapsed <details> legend");
            return;
        }
        int summary = nextContent(lines, opening + 1);
        if (summary == lines.size() || !isLegendSummary(lines.get(summary))) {
            add(violations, "DOC-DIAG-LEGEND", path, root, opening,
                    "legend must start with an explicit Legend or Legendă summary");
            return;
        }
        boolean hasBullet = false;
        boolean continuation = false;
        for (int index = summary + 1; index < lines.size(); index++) {
            String line = lines.get(index);
            String content = line.trim();
            if (content.equals("</details>")) {
                if (!hasBullet) add(violations, "DOC-DIAG-LEGEND-BULLETS", path, root, summary,
                        "legend has no explanatory bullets");
                return;
            }
            if (content.startsWith("<details") || content.startsWith("<summary") || content.startsWith("#")) {
                add(violations, "DOC-DIAG-LEGEND", path, root, index,
                        "legend is unclosed or contains nested sections");
                return;
            }
            if (content.isEmpty()) {
                continuation = false;
            } else if (BULLET.matcher(line).matches()) {
                hasBullet = true;
                continuation = true;
            } else if (!(continuation && line.startsWith("  ") && !content.startsWith("<")
                    && !content.startsWith("|") && !content.startsWith("```") && !content.startsWith("~~~"))) {
                add(violations, "DOC-DIAG-LEGEND-BULLETS", path, root, index,
                        "legend explanation must use top-level '- ' bullets instead of prose, tables or code");
                continuation = false;
            }
        }
        add(violations, "DOC-DIAG-LEGEND", path, root, opening, "legend has no closing </details>");
    }

    private static boolean isLegendSummary(String line) {
        var summary = SUMMARY.matcher(line.strip());
        return summary.matches() && TITLE.matcher(summary.group(1).replaceAll("(?i)</?strong>", "").strip()).matches();
    }

    private static int nextContent(List<String> lines, int start) {
        while (start < lines.size() && lines.get(start).isBlank()) start++;
        return start;
    }

    private static void add(List<Violation> violations, String code, Path path, Path root, int index, String finding) {
        violations.add(DocumentationGovernanceSupport.violation(code, root, path, index + 1, finding,
                "every diagram has one collapsed legend with short responsibility and boundary bullets",
                "place <details><summary>Legend: scope</summary> after the diagram, explain each point with '- ', "
                        + "then close </details>; keep reference tables and procedures in their owning section"));
    }

    private DocumentationLegendRules() { }
}
