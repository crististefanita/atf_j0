package atf.api.tests.governance.documentation.links;

import atf.api.tests.governance.documentation.DocumentationGovernanceSupport;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Native diagnostic adapter; the library owns one shared parser and target resolver. */
public final class DocumentationLocalLinks {
    public static void validate(Path path, Path root, List<String> lines,
                                List<DocumentationGovernanceSupport.Violation> violations) {
        var findings = new ArrayList<atf.governance.documentation.DocumentationGovernanceSupport.Violation>();
        atf.governance.documentation.links.DocumentationLocalLinks.validate(path, root, lines, findings);
        violations.addAll(DocumentationGovernanceSupport.localViolations(findings));
    }

    private DocumentationLocalLinks() { }
}
