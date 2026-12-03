package atf.governance.maven;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Non-resolving dependency, declaration and JVM-budget rules; every owner and coordinate is supplied by policy. */
public final class MavenPolicyRules {
    public static final String ANY = "*";
    public record Allowance(String module, String group, String artifact, Set<String> scopes) {
        public Allowance { scopes = Set.copyOf(scopes); }
    }
    public record Rule(String id, Set<String> modules, String group, String artifact, Set<String> scopes, List<Allowance> allowances) {
        public Rule { modules = Set.copyOf(modules); scopes = Set.copyOf(scopes); allowances = List.copyOf(allowances); }
    }
    public record Finding(String rule, MavenProject.Dependency dependency) { }
    public record RunnerMemory(String configurationXPath, String heapProperty, long minimumMiB, long maximumMiB, String forks) {
        public RunnerMemory {
            if (configurationXPath.isBlank() || heapProperty.isBlank() || minimumMiB < 1 || maximumMiB < minimumMiB || forks.isBlank())
                throw new IllegalArgumentException("GOV-MAVEN-MEMORY-PROFILE: explicit positive bounds and declaration paths required");
        }
    }
    public record Expectation(String xpath, List<String> values, boolean nodes) {
        public Expectation { values = List.copyOf(values); }
    }
    public record Requirement(String id, List<Expectation> expectations) {
        public Requirement { expectations = List.copyOf(expectations); if (expectations.isEmpty()) throw new IllegalArgumentException("GOV-MAVEN-REQUIREMENT: explicit expectations required"); }
    }

    private MavenPolicyRules() { }

    /** Includes dependency declarations in profiles and managed regions; it does not pretend to be Maven's effective model. */
    public static List<Finding> dependencies(MavenProject model, String module, List<Rule> rules) {
        var findings = new ArrayList<Finding>();
        var nodes = model.document().getElementsByTagNameNS("*", "dependency");
        for (int index = 0; index < nodes.getLength(); index++) {
            var element = (Element)nodes.item(index);
            if (!ownedNamespace(element, model.document().getDocumentElement().getNamespaceURI())) continue;
            var dependency = new MavenProject.Dependency(child(element, "groupId"), child(element, "artifactId"),
                    child(element, "version"), child(element, "scope"));
            String scope = MavenDependencyRules.effectiveScope(dependency), matched = null;
            for (var rule : rules) {
                if (!member(module, rule.modules()) || !matches(dependency.groupId(), rule.group()) || !matches(dependency.artifactId(), rule.artifact())
                        || !member(scope, rule.scopes())) continue;
                boolean allowed = rule.allowances().stream().anyMatch(value -> matches(module, value.module())
                        && matches(dependency.groupId(), value.group()) && matches(dependency.artifactId(), value.artifact()) && member(scope, value.scopes()));
                if (!allowed) matched = rule.id();
            }
            if (matched != null) findings.add(new Finding(matched, dependency));
        }
        return List.copyOf(findings);
    }

    public static boolean runnerMemory(MavenProject model, RunnerMemory profile) throws Exception {
        var xpath = XPathFactory.newInstance().newXPath();
        var document = policyDocument(model);
        String args = xpath.evaluate(profile.configurationXPath() + "/argLine", document).strip();
        String heap = model.properties().getOrDefault(profile.heapProperty(), "").strip();
        var limits = java.util.Arrays.stream(args.split("\\s+")).filter(value -> value.startsWith("-Xmx")).toList();
        if (limits.size() != 1) return false;
        String value = limits.getFirst().substring(4).replace("${" + profile.heapProperty() + '}', heap).toLowerCase(java.util.Locale.ROOT);
        if (!value.matches("[0-9]{1,6}m")) return false;
        long amount = Long.parseLong(value.substring(0, value.length() - 1));
        return amount >= profile.minimumMiB() && amount <= profile.maximumMiB()
                && profile.forks().equals(xpath.evaluate(profile.configurationXPath() + "/forkCount", document));
    }

    public static List<String> requirements(MavenProject model, List<Requirement> requirements) throws Exception {
        var findings = new ArrayList<String>();
        var xpath = XPathFactory.newInstance().newXPath();
        var document = policyDocument(model);
        for (var requirement : requirements) {
            boolean valid = true;
            for (var expectation : requirement.expectations()) {
                List<String> observed;
                if (expectation.nodes()) {
                    var nodes = (NodeList)xpath.evaluate(expectation.xpath(), document, XPathConstants.NODESET);
                    var values = new ArrayList<String>();
                    for (int index = 0; index < nodes.getLength(); index++) values.add(nodes.item(index).getTextContent().strip());
                    observed = values;
                } else observed = List.of(xpath.evaluate(expectation.xpath(), document));
                valid &= observed.equals(expectation.values());
            }
            if (!valid) findings.add(requirement.id());
        }
        return List.copyOf(findings);
    }

    private static boolean matches(String value, String expected) { return ANY.equals(expected) || value.equals(expected); }

    private static boolean member(String value, Set<String> allowed) { return allowed.isEmpty() || allowed.contains(value); }

    private static String child(Element parent, String name) {
        for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && name.equals(element.getLocalName())
                    && ownedNamespace(element, parent.getNamespaceURI())) return element.getTextContent().strip();
        return "";
    }

    /** Bare policy paths address Maven elements; the secure parsed model retains its original namespace. */
    private static org.w3c.dom.Document policyDocument(MavenProject model) {
        String namespace = model.document().getDocumentElement().getNamespaceURI();
        if (namespace == null || namespace.isEmpty()) return model.document();
        var copy = (org.w3c.dom.Document)model.document().cloneNode(true);
        var nodes = copy.getElementsByTagName("*"); var elements = new ArrayList<Element>();
        for (int index = 0; index < nodes.getLength(); index++) elements.add((Element)nodes.item(index));
        for (var element : elements)
            if (namespace.equals(element.getNamespaceURI())) copy.renameNode(element, null, element.getLocalName());
        return copy;
    }

    private static boolean ownedNamespace(Element element, String namespace) {
        return element.getNamespaceURI() == null || element.getNamespaceURI().isEmpty()
                || java.util.Objects.equals(namespace, element.getNamespaceURI());
    }
}
