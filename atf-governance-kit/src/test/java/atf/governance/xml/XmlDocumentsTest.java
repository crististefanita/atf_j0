package atf.governance.xml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class XmlDocumentsTest {
    @Test
    void strictDocumentsRejectDoctypeAndRepairToOrdinaryXml() throws Exception {
        assertThrows(IOException.class, () -> XmlDocuments.parse("<!DOCTYPE project SYSTEM 'https://example.invalid/never.dtd'><project/>", XmlDocuments.DtdPolicy.REJECT));
        assertEquals("project", XmlDocuments.parse("<project/>", XmlDocuments.DtdPolicy.REJECT).getDocumentElement().getLocalName());
    }

    @Test
    void inertSuiteAndCheckstyleDoctypesCannotFetchExternalData(@TempDir Path root) throws Exception {
        Path secret = root.resolve("private.dtd");
        Files.writeString(secret, "EXTERNAL_DTD_MUST_NOT_BE_PARSED<");
        var suite = XmlDocuments.parse("<!DOCTYPE suite SYSTEM '" + secret.toUri() + "'><suite><test/></suite>", XmlDocuments.DtdPolicy.INERT);
        assertEquals("suite", suite.getDocumentElement().getTagName());
        assertEquals(1, XmlDocuments.children(suite.getDocumentElement(), "test").size());
        assertEquals("Checker", XmlDocuments.parse("<!DOCTYPE module PUBLIC '-//Checkstyle//DTD Checkstyle Configuration 1.3//EN' 'https://example.invalid/never.dtd'><module name='Checker'/>",
                XmlDocuments.DtdPolicy.INERT).getDocumentElement().getAttribute("name"));
    }

    @Test
    void internalEntitiesAndMalformedXmlCannotBecomeEmptySuccess() {
        assertThrows(IOException.class, () -> XmlDocuments.parse("<!DOCTYPE suite [<!ENTITY local 'hidden'>]><suite>&local;</suite>", XmlDocuments.DtdPolicy.INERT));
        assertThrows(IOException.class, () -> XmlDocuments.parse("<suite>", XmlDocuments.DtdPolicy.INERT));
    }

    @Test
    void childSelectionRetainsTheOwningNamespace() throws Exception {
        var root = XmlDocuments.parse("<project xmlns='urn:owner' xmlns:other='urn:foreign'><name>selected</name><other:name>hidden</other:name></project>",
                XmlDocuments.DtdPolicy.REJECT).getDocumentElement();
        assertEquals("selected", XmlDocuments.text(root, "name", ""));
        assertEquals(1, XmlDocuments.children(root, "name").size());
        assertThrows(UnsupportedOperationException.class, () -> XmlDocuments.children(root, "name").clear());
    }
}
