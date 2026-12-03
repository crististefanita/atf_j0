package atf.governance.xml;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

/** Local, namespace-aware XML facts; no mode resolves external resources or expands entities. */
public final class XmlDocuments {
    public enum DtdPolicy { REJECT, INERT }

    private XmlDocuments() { }

    public static Document parse(String xml, DtdPolicy policy) throws IOException {
        Objects.requireNonNull(xml, "XML text");
        try { return admitted(builder(policy).parse(new InputSource(new StringReader(xml)))); }
        catch (IOException invalid) { throw invalid; }
        catch (Exception invalid) { throw new IOException("GOV-XML: restore well-formed local XML: " + invalid.getMessage(), invalid); }
    }

    /** Parses the original bytes with the encoding declared by XML or its byte-order mark. */
    public static Document parse(byte[] bytes, DtdPolicy policy) throws IOException {
        Objects.requireNonNull(bytes, "XML bytes");
        try { return admitted(builder(policy).parse(new java.io.ByteArrayInputStream(bytes))); }
        catch (IOException invalid) { throw invalid; }
        catch (Exception invalid) { throw new IOException("GOV-XML: restore well-formed local XML: " + invalid.getMessage(), invalid); }
    }

    public static Document parse(Path file, DtdPolicy policy) throws IOException {
        Objects.requireNonNull(file, "XML file");
        try { return admitted(builder(policy).parse(file.toFile())); }
        catch (IOException invalid) { throw invalid; }
        catch (Exception invalid) { throw new IOException("GOV-XML: restore well-formed local XML: " + file.getFileName() + ": " + invalid.getMessage(), invalid); }
    }

    private static DocumentBuilder builder(DtdPolicy policy) throws Exception {
        Objects.requireNonNull(policy, "DTD policy");
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", policy == DtdPolicy.REJECT);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        var builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler());
        builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
        return builder;
    }

    private static Document admitted(Document document) throws IOException {
        var type = document.getDoctype();
        if (type != null && (type.getEntities().getLength() != 0
                || type.getInternalSubset() != null && !type.getInternalSubset().isBlank()))
            throw new IOException("GOV-XML-ENTITY: inert declarations cannot contain internal entities or declarations");
        return document;
    }

    public static List<Element> children(Element parent, String name) {
        var result = new ArrayList<Element>();
        if (parent != null) for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && name.equals(element.getLocalName() == null ? element.getTagName() : element.getLocalName())
                    && Objects.equals(parent.getNamespaceURI(), element.getNamespaceURI())) result.add(element);
        return List.copyOf(result);
    }

    public static Element child(Element parent, String name) {
        return children(parent, name).stream().findFirst().orElse(null);
    }

    public static String text(Element parent, String name, String fallback) {
        Element element = child(parent, name);
        return element == null ? fallback : element.getTextContent().strip();
    }
}
