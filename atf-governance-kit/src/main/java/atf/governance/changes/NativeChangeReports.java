package atf.governance.changes;

import atf.governance.reports.NativeTestDocument;
import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

final class NativeChangeReports {
    private static final String TRX_NAMESPACE = "http://microsoft.com/schemas/VisualStudio/TeamTest/2010";
    private static final String OWNER = "[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*";
    private static final Pattern JAVA = Pattern.compile("-Dtest=([^\\s\"']+)");
    private static final Pattern DOTNET = Pattern.compile("--filter(?:=|\\s+)[\"']?([^\\s\"']+)");
    enum Runner {
        SUREFIRE("xml"), TRX("trx"), NODE("node-test.json");

        final String suffix;

        Runner(String suffix) {
            this.suffix = suffix;
        }

        boolean matchesReport(String name) {
            return name.endsWith("." + suffix) && (this != SUREFIRE || name.startsWith("TEST-"));
        }
    }
    record Selection(Runner runner, String declared, Set<String> required) { }
    record NativeResult(Set<String> identities, Set<String> owners) { }

    private NativeChangeReports() { }

    static Selection selection(String proof) throws IOException {
        if (proof.startsWith("node ")) return NodeChangeReport.selection(proof);
        boolean java = proof.startsWith("mvn ");
        var declared = (java ? JAVA : DOTNET).matcher(proof);
        if (!declared.find()) throw new IOException("TEST-PROOF-SELECTION: specify exact native test owners in the proof command");
        String raw = declared.group(1);
        if (declared.find()) throw new IOException("TEST-PROOF-SELECTION: specify a single native selector expression");
        var expected = new HashSet<String>();
        for (String entry : raw.split(java ? "," : "\\|", -1)) {
            String name = java ? entry : entry.replaceFirst("^FullyQualifiedName=", "");
            if ((!java && (entry.equals(name) || !name.contains("."))) || !name.matches(OWNER) || !expected.add(name))
                throw new IOException("TEST-PROOF-SELECTION: use distinct exact native class or method names");
        }
        return new Selection(java ? Runner.SUREFIRE : Runner.TRX, raw, Set.copyOf(expected));
    }

    static void validate(Selection selection, List<byte[]> positives, List<byte[]> rejections, String stamp,
            String base, List<String> protectedChanges) throws IOException {
        var rejection = new Rejection(base, protectedChanges);
        if (positives.isEmpty() || rejections.isEmpty())
            throw new IOException("TEST-PROOF-EMPTY: archive native passing and failed admission results");
        var observed = new HashSet<String>();
        var owners = new HashSet<String>();
        for (byte[] bytes : positives) {
            var report = read(selection, bytes, stamp, null);
            if (report.identities().stream().anyMatch(id -> !observed.add(id)))
                throw new IOException("TEST-PROOF-SELECTION: duplicate selected native case");
            owners.addAll(report.owners());
        }
        var failed = new HashSet<String>();
        for (byte[] bytes : rejections) {
            var report = read(selection, bytes, stamp, rejection);
            if (report.identities().stream().anyMatch(id -> !observed.contains(id) || !failed.add(id)))
                throw new IOException("TEST-PROOF-REJECTION: reject the same native case exercised by the passing selection");
        }
        if (failed.isEmpty())
            throw new IOException("TEST-PROOF-REJECTION: archive a failed case that refused an exact controlled path");
        boolean valid = selection.runner() != Runner.SUREFIRE ? observed.equals(selection.required())
                : selection.required().stream().allMatch(expected -> owners.stream()
                        .filter(owner -> matchesOwner(owner, expected)).count() == 1)
                    && owners.stream().allMatch(owner -> selection.required().stream().anyMatch(expected -> matchesOwner(owner, expected)));
        if (!valid) throw new IOException("TEST-PROOF-SELECTION: native positive results must match every declared test exactly");
    }

    private static boolean matchesOwner(String owner, String expected) {
        return owner.equals(expected) || owner.substring(owner.lastIndexOf('.') + 1).equals(expected);
    }

    private static NativeResult read(Selection selection, byte[] bytes, String stamp, Rejection rejection) throws IOException {
        return switch (selection.runner()) {
            case SUREFIRE -> surefire(selection, bytes, stamp, rejection);
            case TRX -> trx(bytes, stamp, rejection);
            case NODE -> NodeChangeReport.read(selection, bytes, stamp, rejection);
        };
    }

    private static NativeResult surefire(Selection selection, byte[] bytes, String stamp, Rejection rejection)
            throws IOException {
        var suite = NativeTestDocument.read(bytes);
        if (suite.tests() == 0) throw new IOException("TEST-PROOF-EMPTY: keep nonempty native Surefire suites");
        var properties = new HashMap<String, String>();
        for (var item : suite.properties()) {
            if (Set.of("test", TestChangeGate.RUN_STAMP_PROPERTY).contains(item.name())
                    && properties.putIfAbsent(item.name(), item.value()) != null)
                throw new IOException("TEST-PROOF-STAMP: native stamps must be unique");
        }
        if (!stamp.equals(properties.get(TestChangeGate.RUN_STAMP_PROPERTY)))
            throw new IOException("TEST-PROOF-STAMP: preserve the matching Surefire run stamp");
        if (rejection == null && !selection.declared().equals(properties.get("test")))
            throw new IOException("TEST-PROOF-SELECTION: native Surefire selector differs from the control");
        var identities = new HashSet<String>();
        for (var item : suite.cases()) {
            if (qualifies(item.outcome(), item.detail(), rejection)) identities.add(item.className() + "#" + item.name());
        }
        return new NativeResult(identities, suite.cases().stream().map(NativeTestDocument.Case::className)
                .collect(java.util.stream.Collectors.toUnmodifiableSet()));
    }

    private static NativeResult trx(byte[] bytes, String stamp, Rejection rejection) throws IOException {
        Element root = XmlDocuments.parse(bytes, XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
        if (!"TestRun".equals(root.getLocalName()) || !TRX_NAMESPACE.equals(root.getNamespaceURI()))
            throw new IOException("TEST-PROOF-TRX: use the original .NET TestRun document");
        var definitions = trxDefinitions(one(root, "TestDefinitions"));
        var executed = new HashSet<String>();
        var qualified = new HashSet<String>();
        int failed = 0;
        boolean stamped = false;
        for (Element result : children(one(root, "Results"), "UnitTestResult")) {
            String testId = id(result, "testId"), execution = id(result, "executionId");
            String method = definitions.get(testId + ":" + execution);
            if (method == null || !executed.add(method))
                throw new IOException("TEST-PROOF-TRX: reconcile unique native identities with their definitions");
            Element output = optional(result, "Output");
            String status = result.getAttribute("outcome");
            Element errorInfo = output == null ? null : optional(output, "ErrorInfo");
            Element message = errorInfo == null ? null : optional(errorInfo, "Message");
            String details = message == null ? "" : message.getTextContent();
            if (status.equals("Failed")) failed++;
            if (qualifies(status.equals("Passed") ? "pass" : status.equals("Failed") ? "failure" : status,
                    details, rejection)) qualified.add(method);
            Element stdout = output == null ? null : optional(output, "StdOut");
            if (stdout != null && stdout.getTextContent().lines().map(String::strip)
                    .anyMatch(line -> line.equals("ATF_CHANGE_PROOF " + stamp))) stamped = true;
        }
        if (!stamped) throw new IOException("TEST-PROOF-STAMP: preserve the matching TRX run stamp in test output");
        Element summary = one(root, "ResultSummary");
        Element counts = one(summary, "Counters");
        if (executed.isEmpty() || definitions.size() != executed.size() || count(counts, "total") != executed.size()
                || count(counts, "executed") != executed.size()
                || count(counts, "passed") != executed.size() - failed || count(counts, "failed") != failed
                || count(counts, "error") != 0 || count(counts, "notExecuted") != 0
                || !summary.getAttribute("outcome").equals(failed == 0 ? "Completed" : "Failed"))
            throw new IOException("TEST-PROOF-TRX: reconcile selected native outcomes and counters");
        return new NativeResult(qualified, Set.of());
    }

    private static HashMap<String, String> trxDefinitions(Element group) throws IOException {
        var definitions = new HashMap<String, String>();
        for (Element test : children(group, "UnitTest")) {
            Element method = one(test, "TestMethod");
            String name = method.getAttribute("className") + "." + method.getAttribute("name");
            String identity = id(test, "id") + ":" + id(one(test, "Execution"), "id");
            if (!name.matches(OWNER) || definitions.putIfAbsent(identity, name) != null)
                throw new IOException("TEST-PROOF-TRX: preserve distinct native class and method definitions");
        }
        return definitions;
    }

    static boolean qualifies(String status, String detail, Rejection rejection) throws IOException {
        if (status.equals("pass")) return rejection == null;
        if (rejection != null && Set.of("failure", "error").contains(status) && rejection.matches(detail)) return true;
        throw new IOException("TEST-PROOF-OUTCOME: keep passed selections and failures for the exact controlled path and base");
    }

    record Rejection(String base, List<String> paths) {
        boolean matches(String detail) {
            return paths.stream().anyMatch(path -> Pattern.compile("TEST-CHANGE-REQUIRED [AMDT] "
                    + Pattern.quote(path) + ": [^\\r\\n]*\\bbase " + base + "\\b").matcher(detail).find());
        }
    }

    private static String id(Element element, String attribute) throws IOException {
        String value = element.getAttribute(attribute).toLowerCase(Locale.ROOT);
        if (!value.matches("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}"))
            throw new IOException("TEST-PROOF-TRX: retain native test and execution identifiers");
        return value;
    }

    private static int count(Element element, String attribute) throws IOException {
        String value = element.getAttribute(attribute);
        if (!value.matches("[0-9]{1,9}")) throw new IOException("TEST-PROOF-TRX: retain native result counters");
        return Integer.parseInt(value);
    }

    private static Element one(Element parent, String localName) throws IOException {
        Element found = optional(parent, localName);
        if (found == null) throw new IOException("TEST-PROOF-TRX: missing native " + localName);
        return found;
    }

    private static Element optional(Element parent, String localName) throws IOException {
        var children = children(parent, localName);
        if (children.size() > 1) throw new IOException("TEST-PROOF-TRX: duplicate native " + localName);
        return children.isEmpty() ? null : children.getFirst();
    }

    private static List<Element> children(Element parent, String localName) {
        var result = new ArrayList<Element>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && localName.equals(element.getLocalName())
                    && TRX_NAMESPACE.equals(element.getNamespaceURI())) result.add(element);
        }
        return result;
    }
}
