package com.atf.governance;

import atf.governance.maven.MavenProject;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

/** Checks declared production edges, including scopes that an import scan cannot observe. */
public final class MavenRules {
    private MavenRules() { }

    public static List<BoundaryRules.Finding> runnerMemory(String xml) throws Exception {
        var document = model(xml);
        var xpath = javax.xml.xpath.XPathFactory.newInstance().newXPath();
        String expression = "/project/build/pluginManagement/plugins/plugin[artifactId='maven-surefire-plugin']/configuration";
        String args = xpath.evaluate(expression + "/argLine", document).strip();
        String heap = xpath.evaluate("/project/properties/atf.test.heap.max", document).strip();
        var limits = java.util.Arrays.stream(args.split("\\s+")).filter(value -> value.startsWith("-Xmx")).toList();
        boolean bounded = limits.size() == 1;
        if (bounded) {
            String value = limits.getFirst().substring(4).replace("${atf.test.heap.max}", heap).toLowerCase(java.util.Locale.ROOT);
            bounded = value.matches("[0-9]{1,6}m") && Long.parseLong(value.substring(0, value.length() - 1)) >= ConsumerGovernancePolicy.HEAP_MINIMUM_MIB
                    && Long.parseLong(value.substring(0, value.length() - 1)) <= ConsumerGovernancePolicy.HEAP_MAXIMUM_MIB;
        }
        if (bounded && ConsumerGovernancePolicy.FORKS.equals(xpath.evaluate(expression + "/forkCount", document))) return List.of();
        return List.of(new BoundaryRules.Finding("JUNIT-MEMORY", "pom.xml", "Unbounded or competing test forks",
                "Declare one effective -Xmx of 128m..512m and forkCount 1; retain the bounded shared JVM policy instead of relying on the machine default."));
    }

    public static List<BoundaryRules.Finding> inspect(String module, String xml) throws Exception {
        var document = model(xml);
        var findings = new ArrayList<BoundaryRules.Finding>();
        var nodes = document.getElementsByTagName("dependency");
        for (int index = 0; index < nodes.getLength(); index++) {
            var dependency = (Element)nodes.item(index);
            String group = child(dependency, "groupId"), artifact = child(dependency, "artifactId"), scope = child(dependency, "scope");
            boolean production = scope.isEmpty() || scope.equals("compile") || scope.equals("runtime");
            String repair = null;
            if (group.equals("com.atf") && artifact.equals("atf-tests"))
                repair = "Keep application tests and helpers with atf-shop; do not reintroduce a forwarding test module.";
            if (group.equals("com.atf") && production && !ConsumerGovernancePolicy.PRODUCTION_EDGES.getOrDefault(module, List.of()).contains(artifact))
                repair = "Keep production dependencies within the documented owner graph; application helpers depend only on atf-ui.";
            if (group.equals("com.atf") && artifact.equals("atf-governance") && !module.equals("atf-governance"))
                repair = "Keep governance as a downstream verification owner in every scope; move governance tests and helpers there instead of importing it from another module.";
            if (group.equals("org.testng") || group.equals("junit") || group.equals("org.junit.vintage"))
                repair = "Use JUnit Jupiter only; remove the retired runner or Vintage engine from every scope.";
            if ((group.equals("org.junit.jupiter") || group.equals("org.junit.platform")) && production
                    && !(module.equals("atf-junit") && artifact.equals("junit-jupiter-api")))
                repair = "Only atf-junit exports the Jupiter API. Keep engines, launchers and all other JUnit dependencies in test scope.";
            if (group.equals("com.microsoft.playwright") && !module.equals("atf-playwright")
                    || group.equals("org.seleniumhq.selenium") && !module.equals("atf-selenium"))
                repair = "Declare browser SDKs only at their provider; application tests select provider modules in test scope.";
            if (group.equals("atf.api") && artifact.equals("atf-reporting") && production && !module.equals("atf-reporting"))
                repair = "Consume the renderer through atf-reporting; direct verification dependencies belong in test scope.";
            if (group.equals("atf.api") && artifact.equals("atf-governance-kit") && !module.equals("atf-governance"))
                repair = "Keep shared governance tooling in atf-governance; application runtime modules must not acquire verification engines.";
            if (repair != null) findings.add(new BoundaryRules.Finding("MAVEN-OWNER", module + "/pom.xml",
                    group + ':' + artifact + ':' + (scope.isEmpty() ? "compile" : scope), repair));
        }
        return List.copyOf(findings);
    }

    public static List<BoundaryRules.Finding> applicationOwner(String parentXml, String ownerXml) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var xpath = javax.xml.xpath.XPathFactory.newInstance().newXPath();
        var parent = model(parentXml); var owner = model(ownerXml);
        if (!"1".equals(xpath.evaluate("count(/project/modules/module[text()='atf-shop'])", parent))
                || !"0".equals(xpath.evaluate("count(/project/modules/module[text()='atf-tests'])", parent)))
            findings.add(new BoundaryRules.Finding("APP-OWNER-REACTOR", "pom.xml", "Ambiguous application owner",
                    "Declare atf-shop once and remove the retired forwarding module. Owner: pom.xml. Recheck: mvn -pl atf-governance -am verify."));
        for (String artifact : List.of("atf-junit", "atf-playwright", "atf-selenium", "junit-jupiter")) {
            String group = artifact.equals("junit-jupiter") ? "org.junit.jupiter" : "com.atf";
            String dependency = "/project/dependencies/dependency[groupId='" + group + "' and artifactId='" + artifact + "']";
            if (!"1".equals(xpath.evaluate("count(" + dependency + ")", owner))
                    || !"test".equals(xpath.evaluate(dependency + "/scope", owner)))
                findings.add(new BoundaryRules.Finding("APP-OWNER-SCOPE", "atf-shop/pom.xml", artifact + " is not one test-scoped dependency",
                        "Keep lifecycle and both providers in test scope; reusable application helpers depend on the neutral UI contract. Owner: atf-shop/pom.xml. Recheck: mvn -pl atf-governance -am verify."));
        }
        String selection = "/project/profiles/profile[id='ui']/build/plugins/plugin[artifactId='maven-surefire-plugin']/configuration";
        var includes = (org.w3c.dom.NodeList) xpath.evaluate(selection + "/includes/include", owner, javax.xml.xpath.XPathConstants.NODESET);
        var patterns = new ArrayList<String>();
        for (int i = 0; i < includes.getLength(); i++) patterns.add(includes.item(i).getTextContent().strip());
        if (!patterns.equals(List.of("**/*Test.java", "**/*UiIT.java"))
                || !"true".equals(xpath.evaluate(selection + "/failIfNoTests", owner))
                || !"0".equals(xpath.evaluate("count(//skipTests[text()='true'] | //maven.test.skip[text()='true'])", owner)))
            findings.add(new BoundaryRules.Finding("APP-OWNER-SELECTION", "atf-shop/pom.xml", "Incomplete or suppressed opt-in selection",
                    "Keep component checks by default and add the existing UiIT methods only through the ui profile, with failIfNoTests true. Owner: atf-shop/pom.xml. Recheck: mvn -pl atf-shop -am verify."));
        return List.copyOf(findings);
    }

    static org.w3c.dom.Document model(String xml) throws Exception {
        return MavenProject.parseDocument(xml);
    }

    private static String child(Element parent, String tag) {
        for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && element.getTagName().equals(tag)) return element.getTextContent().strip();
        return "";
    }
}
