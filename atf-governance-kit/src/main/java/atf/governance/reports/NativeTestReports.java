package atf.governance.reports;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;

/** Exact Surefire testcase identity and counter reconciliation; failed/skipped outcomes remain native outcomes. */
public final class NativeTestReports {
    private NativeTestReports() { }

    public static Map<String, Object> read(Path nativeFile, Set<String> expected) throws Exception {
        NativeXmlReports.require(expected != null && !expected.isEmpty(), "REPORT-NATIVE-TESTS", "Declare the nonempty expected native identities");
        Element suite = NativeXmlReports.root(nativeFile, "testsuite");
        int total = integer(suite, "tests"), failed = integer(suite, "failures"), errors = integer(suite, "errors"), skipped = integer(suite, "skipped");
        List<Element> cases = nodes(suite, "testcase");
        Set<String> identities = new LinkedHashSet<>();
        int observedFailed = 0, observedErrors = 0, observedSkipped = 0;
        for (Element item : cases) {
            identities.add(item.getAttribute("classname") + '#' + item.getAttribute("name"));
            observedFailed += nodes(item, "failure").size();
            observedErrors += nodes(item, "error").size();
            observedSkipped += nodes(item, "skipped").size();
        }
        NativeXmlReports.require(total > 0 && total == cases.size() && identities.size() == total && identities.equals(expected)
                && failed == observedFailed && errors == observedErrors && skipped == observedSkipped,
                "REPORT-NATIVE-TESTS", "Execute every pinned audit governance method exactly once and reconcile actual native testcase totals.");
        return Map.of("status", failed + errors + skipped == 0 ? "PASSED" : "FAILED", "tests", total,
                "failures", failed, "errors", errors, "skipped", skipped, "identities", Set.copyOf(identities));
    }
    private static int integer(Element root, String attribute) throws Exception { return NativeXmlReports.nonnegativeInteger(root, attribute); }

    private static List<Element> nodes(Element root, String name) throws Exception { return NativeXmlReports.descendants(root, name); }
}
