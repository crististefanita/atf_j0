package atf.governance.maven;

import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/** Secure, non-resolving POM syntax facts. This does not execute Maven or interpolate profiles. */
public record MavenProject(String groupId, String artifactId, String version, List<String> modules,
                           Map<String, String> properties, List<Dependency> dependencies,
                           String sourceDirectory, String testSourceDirectory, Document document) {
    public record Dependency(String groupId, String artifactId, String version, String scope) { }
    public MavenProject { modules = List.copyOf(modules); properties = Map.copyOf(properties); dependencies = List.copyOf(dependencies); }
    public static MavenProject read(Path path) throws Exception { return parse(Files.readString(path)); }
    public static MavenProject parse(String xml) throws Exception {
        Document document = parseDocument(xml);
        Element root = document.getDocumentElement();
        if (!root.getTagName().equals("project")) throw new IllegalArgumentException("GOV-MAVEN: root must be project");
        return facts(document, root);
    }
    public static Document parseDocument(String xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance(); factory.setNamespaceAware(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false); factory.setExpandEntityReferences(false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, ""); factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }
    private static MavenProject facts(Document document, Element root) {
        var modules = children(child(root, "modules"), "module").stream().map(Element::getTextContent).map(String::trim).toList();
        var properties = new LinkedHashMap<String, String>();
        var propertyNode = child(root, "properties");
        if (propertyNode != null) for (var node = propertyNode.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element) properties.put(element.getTagName(), element.getTextContent().trim());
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
            if (node instanceof Element child && child.getTagName().equals(name)) result.add(child);
        return result;
    }
}
