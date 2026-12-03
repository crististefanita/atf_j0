package atf.governance.reports;

import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.w3c.dom.Element;

/** Secure native XML access and strict numeric/namespace facts, independent of any report owner. */
public final class NativeXmlReports {
    private NativeXmlReports() { }

    public static final class InvalidReport extends IOException {
        private final String code;

        public InvalidReport(String code, String repair) { super(code + ": " + repair); this.code = code; }

        public String code() { return code; }
    }

    public static void require(boolean valid, String code, String repair) throws InvalidReport {
        if (!valid) throw new InvalidReport(code, repair);
    }

    public static Element root(Path file, String name) throws IOException {
        Element root;
        try { root = XmlDocuments.parse(file, XmlDocuments.DtdPolicy.REJECT).getDocumentElement(); }
        catch (IOException malformed) { throw new InvalidReport("REPORT-XML", "Restore complete well-formed native XML without external entities: " + malformed.getMessage()); }
        require(name.equals(root.getLocalName()), "REPORT-XML", "Restore the expected native " + name + " report");
        return root;
    }

    public static List<Element> descendants(Element root, String name) throws IOException {
        var selected = root.getElementsByTagNameNS("*", name);
        var result = new ArrayList<Element>();
        for (int index = 0; index < selected.getLength(); index++) {
            var child = (Element) selected.item(index);
            require(Objects.equals(root.getNamespaceURI(), child.getNamespaceURI()), "REPORT-XML", "Keep observation elements in their report namespace");
            result.add(child);
        }
        return List.copyOf(result);
    }

    public static List<Element> children(Element root, String name) throws IOException {
        var result = new ArrayList<Element>();
        for (var node = root.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element child && name.equals(child.getLocalName())) {
                require(Objects.equals(root.getNamespaceURI(), child.getNamespaceURI()), "REPORT-XML", "Keep observation elements in their report namespace");
                result.add(child);
            }
        return List.copyOf(result);
    }

    public static int nonnegativeInteger(Element root, String attribute) throws IOException {
        String text = root.getAttribute(attribute);
        require(text.matches("[0-9]+"), "REPORT-XML", "Keep explicit nonnegative native totals for " + attribute);
        try { return Integer.parseInt(text); }
        catch (NumberFormatException overflow) { throw new InvalidReport("REPORT-XML", "Restore native totals within the supported integer range"); }
    }

    public static Element first(Element root, String name) throws IOException {
        var selected = descendants(root, name);
        require(!selected.isEmpty(), "REPORT-XML", "Keep the native " + name + " observation context");
        return selected.get(0);
    }
}
