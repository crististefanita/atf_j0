package atf.governance.maven;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** Secure, non-resolving POM syntax facts. This does not execute Maven or interpolate profiles. */
public record MavenProject(String groupId, String artifactId, String version, List<String> modules,
                           Map<String, String> properties, List<Dependency> dependencies,
                           String sourceDirectory, String testSourceDirectory, Document document) {
    public enum DependencyRegion { DIRECT, MANAGED }
    public record Dependency(String groupId, String artifactId, String version, String scope) {
        public Dependency {
            groupId = normalized(groupId); artifactId = normalized(artifactId);
            version = normalized(version); scope = normalized(scope);
        }
        private static String normalized(String value) { return value == null ? "" : value.strip(); }
    }
    public MavenProject { modules = List.copyOf(modules); properties = Map.copyOf(properties); dependencies = List.copyOf(dependencies); }
    public static MavenProject read(Path path) throws Exception { return parse(Files.readString(path)); }
    public boolean declaresSourceDirectory(boolean tests) {
        return child(child(document.getDocumentElement(), "build"), tests ? "testSourceDirectory" : "sourceDirectory") != null;
    }
    public List<Dependency> dependencies(DependencyRegion region) {
        if (region == DependencyRegion.DIRECT) return dependencies;
        if (region == null) throw new IllegalArgumentException("GOV-MAVEN-REGION: select direct or managed dependency facts");
        Element management = child(document.getDocumentElement(), "dependencyManagement");
        return children(child(management, "dependencies"), "dependency").stream().map(dependency -> new Dependency(
                text(dependency, "groupId"), text(dependency, "artifactId"), text(dependency, "version"), text(dependency, "scope"))).toList();
    }
    public static MavenProject parse(String xml) throws Exception {
        Document document = parseDocument(xml);
        Element root = document.getDocumentElement();
        if (!localName(root).equals("project")) throw new IllegalArgumentException("GOV-MAVEN: root must be project");
        return facts(document, root);
    }
    public static Document parseDocument(String xml) throws Exception {
        return atf.governance.xml.XmlDocuments.parse(xml, atf.governance.xml.XmlDocuments.DtdPolicy.REJECT);
    }
    private static MavenProject facts(Document document, Element root) {
        var modules = children(child(root, "modules"), "module").stream().map(Element::getTextContent).map(String::trim).toList();
        var properties = new LinkedHashMap<String, String>();
        var propertyNode = child(root, "properties");
        if (propertyNode != null) for (var node = propertyNode.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && java.util.Objects.equals(propertyNode.getNamespaceURI(), element.getNamespaceURI()))
                properties.put(localName(element), element.getTextContent().trim());
        var dependencies = new ArrayList<Dependency>();
        for (var dependency : children(child(root, "dependencies"), "dependency")) dependencies.add(new Dependency(
            text(dependency, "groupId"), text(dependency, "artifactId"), text(dependency, "version"), text(dependency, "scope")));
        var parent = child(root, "parent"); var build = child(root, "build");
        return new MavenProject(inherit(root, parent, "groupId"), text(root, "artifactId"), inherit(root, parent, "version"),
            modules, properties, dependencies, text(build, "sourceDirectory"), text(build, "testSourceDirectory"), document);
    }
    private static String inherit(Element element, Element parent, String name) { String value = text(element, name); return value.isBlank() ? text(parent, name) : value; }
    private static String text(Element element, String name) { Element value = child(element, name); return value == null ? "" : value.getTextContent().trim(); }
    private static Element child(Element element, String name) { return children(element, name).stream().findFirst().orElse(null); }
    private static List<Element> children(Element element, String name) {
        var result = new ArrayList<Element>(); if (element == null) return result;
        for (var node = element.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element child && localName(child).equals(name)
                    && java.util.Objects.equals(element.getNamespaceURI(), child.getNamespaceURI())) result.add(child);
        return result;
    }

    private static String localName(Element element) {
        return element.getLocalName() == null ? element.getTagName() : element.getLocalName();
    }
}
