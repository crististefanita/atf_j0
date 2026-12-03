package atf.governance.reports;

import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/** Strict selection layered over the facts of one native Surefire document. */
public final class NativeTestReports {
    private NativeTestReports() { }

    public static NativeTestDocument selected(Path nativeFile, Set<String> expected) throws java.io.IOException {
        NativeXmlReports.require(expected != null && !expected.isEmpty(), "REPORT-NATIVE-TESTS", "Declare the nonempty expected native identities");
        NativeTestDocument suite;
        try { suite = NativeTestDocument.read(nativeFile); }
        catch (NativeXmlReports.InvalidReport invalid) {
            if (!invalid.code().startsWith("REPORT-NATIVE-")) throw invalid;
            throw new NativeXmlReports.InvalidReport("REPORT-NATIVE-TESTS", invalid.getMessage());
        }
        suite.requireIdentities(expected);
        return suite;
    }

    public static Map<String, Object> read(Path nativeFile, Set<String> expected) throws Exception {
        var suite = selected(nativeFile, expected);
        return Map.of("status", suite.passed() ? "PASSED" : "FAILED", "tests", suite.tests(), "failures", suite.failures(),
                "errors", suite.errors(), "skipped", suite.skipped(), "identities", suite.identities());
    }
}
