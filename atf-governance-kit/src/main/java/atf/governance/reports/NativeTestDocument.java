package atf.governance.reports;

import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;
import static atf.governance.reports.NativeXmlReports.children;
import static atf.governance.reports.NativeXmlReports.descendants;
import static atf.governance.reports.NativeXmlReports.require;

/** Native Surefire and pytest suite counters, case identities and properties. */
public record NativeTestDocument(String rootQualifiedName, String suite, int tests, int failures, int errors, int skipped,
        Map<String, String> counterText, List<Property> properties, List<Property> allProperties, List<Case> cases, Set<String> identities) {
    public record Property(String name, String value) { }
    public record Case(String className, String name, String outcome, String detail) { }
    public record Pytest(NativeTestDocument suite, String file, String failureMessage) { }

    public NativeTestDocument {
        counterText = Map.copyOf(counterText);
        properties = List.copyOf(properties);
        allProperties = List.copyOf(allProperties);
        cases = List.copyOf(cases);
        identities = Set.copyOf(identities);
    }

    public static NativeTestDocument read(Path file) throws IOException {
        return inspect(NativeXmlReports.root(file, "testsuite"));
    }

    public static NativeTestDocument read(byte[] bytes) throws IOException {
        Element root;
        try { root = XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT).getDocumentElement(); }
        catch (IOException invalid) { throw new NativeXmlReports.InvalidReport("REPORT-XML", invalid.getMessage()); }
        require("testsuite".equals(root.getLocalName()), "REPORT-XML", "Restore the original testsuite root");
        return inspect(root);
    }

    public static Pytest readPytest(byte[] bytes) throws IOException {
        Element root = XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
        var suites = descendants(root, "testsuite");
        require("testsuites".equals(root.getTagName()) && root.getNamespaceURI() == null && suites.size() == 1
                        && suites.getFirst().getParentNode() == root && descendants(root, "testcase").size() == 1,
                "TEST-PROOF-PYTEST", "Retain one original pytest testsuites document with one suite and case");
        Element source = suites.getFirst();
        require("pytest".equals(source.getAttribute("name")) && source.getNamespaceURI() == null,
                "TEST-PROOF-PYTEST", "Keep the native pytest suite name");
        var suite = inspect(source);
        require(suite.tests() == 1 && suite.errors() == 0 && suite.skipped() == 0, "TEST-PROOF-PYTEST",
                "Select one executed pytest case with a call verdict and clean setup and teardown");
        Element test = children(source, "testcase").getFirst();
        String file = test.getAttribute("file");
        require(!file.isBlank() && test.getNamespaceURI() == null,
                "TEST-PROOF-PYTEST", "Retain the original pytest xunit1 source file attribute");
        var failures = children(test, "failure");
        String detail = failures.isEmpty() ? "" : failures.getFirst().getAttribute("message");
        return new Pytest(suite, file, detail);
    }

    public void requireIdentities(Set<String> expected) throws IOException {
        require(expected != null && !expected.isEmpty() && identities.equals(expected), "REPORT-NATIVE-TESTS",
                "Execute every explicitly selected native identity exactly once");
    }

    public boolean passed() { return tests > 0 && failures == 0 && errors == 0 && skipped == 0; }

    private static NativeTestDocument inspect(Element suite) throws IOException {
        var properties = new ArrayList<Property>();
        for (Element block : children(suite, "properties")) {
            for (Element property : children(block, "property"))
                properties.add(new Property(property.getAttribute("name"), property.getAttribute("value")));
        }
        var allProperties = descendants(suite, "property").stream()
                .map(item -> new Property(item.getAttribute("name"), item.getAttribute("value"))).toList();
        var values = new ArrayList<Case>();
        var ids = new LinkedHashSet<String>();
        int failed = 0, errors = 0, skipped = 0;
        for (Element item : descendants(suite, "testcase")) {
            require(item.getParentNode() == suite, "REPORT-NATIVE-CASE", "Keep each native testcase under its own suite");
            Case result = outcome(item);
            require(!result.className().isBlank() && !result.name().isBlank() && ids.add(result.className() + "#" + result.name()),
                    "REPORT-NATIVE-CASE", "Retain a unique nonempty native class and method identity");
            values.add(result);
            switch (result.outcome()) {
                case "failure" -> failed++;
                case "error" -> errors++;
                case "skipped" -> skipped++;
                default -> { }
            }
        }
        var observed = Map.of("tests", values.size(), "failures", failed, "errors", errors, "skipped", skipped);
        var text = new LinkedHashMap<String, String>();
        for (String name : List.of("tests", "failures", "errors", "skipped")) {
            int declared;
            try { declared = NativeXmlReports.nonnegativeInteger(suite, name); }
            catch (NativeXmlReports.InvalidReport invalid) { throw new NativeXmlReports.InvalidReport("REPORT-NATIVE-COUNTS",
                    "Restore the native nonnegative integer for " + name); }
            require(declared == observed.get(name), "REPORT-NATIVE-COUNTS", "Reconcile the " + name + " counter with original cases");
            text.put(name, suite.getAttribute(name));
        }
        return new NativeTestDocument(suite.getTagName(), suite.getAttribute("name"), values.size(), failed, errors, skipped, text, properties, allProperties, values, ids);
    }

    private static Case outcome(Element item) throws IOException {
        String outcome = "pass", detail = "";
        for (String tag : List.of("failure", "error", "skipped")) {
            for (Element marker : descendants(item, tag)) {
                require(marker.getParentNode() == item && outcome.equals("pass"), "REPORT-NATIVE-CASE",
                        "Keep at most one terminal outcome per native testcase");
                outcome = tag;
                detail = marker.getTextContent();
                if (detail.isBlank()) detail = marker.getAttribute("message");
            }
        }
        return new Case(item.getAttribute("classname"), item.getAttribute("name"), outcome, detail);
    }
}
