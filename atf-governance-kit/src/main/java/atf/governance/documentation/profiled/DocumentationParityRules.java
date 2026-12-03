package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;

/** Edition comparison is independent of the project's language labels and native runner. */
public final class DocumentationParityRules {
    public record Profile(boolean executable, boolean graphs, boolean structure, boolean tableNumbers) { }

    private DocumentationParityRules() { }

    public static List<Check> inspect(MarkdownSource first, MarkdownSource second, Profile profile) {
        var left = DocumentationProjection.from(first, profile.tableNumbers());
        var right = DocumentationProjection.from(second, profile.tableNumbers());
        var findings = new ArrayList<Check>();
        if (profile.executable() && !left.executable().equals(right.executable())) findings.add(new Check(
                "DOC-PAIR-EXECUTABLE", 1, "Executable examples differ",
                "Preserve the complete command or code block; translate its surrounding explanation."));
        if (profile.graphs() && !left.graphs().equals(right.graphs())) findings.add(new Check(
                "DOC-PAIR-GRAPH", 1, "Diagram relationships, identifiers or styles differ",
                "Translate labels while retaining identifiers, shapes, order, directions and dedicated styles."));
        if (profile.structure() && !left.structure().equals(right.structure())) findings.add(new Check(
                "DOC-PAIR-STRUCTURE", 1, "Reading hierarchy or table shape differs",
                "Keep heading levels, disclosure order and corresponding table rows and columns; review translated meaning separately."));
        return List.copyOf(findings);
    }
}
