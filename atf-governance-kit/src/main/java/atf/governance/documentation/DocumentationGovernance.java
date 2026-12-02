package atf.governance.documentation;

import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.diagram.DocumentationDiagramRules;
import atf.governance.documentation.links.DocumentationLocalLinks;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Portable engines only. Consumers select required inventories and add local policy. */
public final class DocumentationGovernance {
    public enum Rule { STRUCTURE, STYLE, PROSE, DIAGRAM, LINKS, PATHS, ARTIFACT_NAMES }
    public static List<Violation> validate(Path root, Path file, List<String> lines, DocumentationProfile profile, Rule... rules) {
        Objects.requireNonNull(profile); lines = List.copyOf(lines);
        if (rules == null || rules.length == 0 || java.util.Arrays.stream(rules).anyMatch(Objects::isNull)
            || java.util.Arrays.stream(rules).distinct().count() != rules.length)
            throw new IllegalArgumentException("GOV-RULES: select a nonempty, unique set of supported rules; do not treat an unexecuted gate as passing");
        if (!file.toAbsolutePath().normalize().startsWith(root.toAbsolutePath().normalize()))
            throw new IllegalArgumentException("GOV-PATH: document escapes root");
        var findings = new ArrayList<Violation>();
        for (Rule rule : List.of(rules)) switch (rule) {
            case STRUCTURE -> DocumentationReadmeStructureRules.validate(file, root, lines, profile, findings);
            case STYLE -> DocumentationStyleRules.validate(file, root, lines, findings);
            case PROSE -> DocumentationProseRules.validate(file, root, lines, findings);
            case DIAGRAM -> DocumentationDiagramRules.validate(file, root, lines, profile, findings);
            case LINKS -> DocumentationLocalLinks.validate(file, root, lines, findings);
            case PATHS -> DocumentationPathRules.validatePaths(file, root, lines, findings);
            case ARTIFACT_NAMES -> DocumentationPathRules.validateGeneratedReportNames(file, root, lines, findings);
        }
        return List.copyOf(findings);
    }
    private DocumentationGovernance() { }
}
