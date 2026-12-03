package atf.governance.jvm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaLexicalFactsTest {
    @Test
    void markerMustStartInCodeAndStaticDeclarationMustBeExecutable() {
        String source = """
                // static final String WRONG = "comment";
                class Probe {
                    String example = "static final String WRONG = \\\"example\\\";";
                    static final String ACTUAL = "owned";
                    void run() { System.setProperty("owned", "yes"); }
                }
                """;
        assertEquals(java.util.List.of("owned"), JavaLexicalFacts.declaredStringValues(source));
        assertTrue(JavaLexicalFacts.containsExecutableMarker(source, "System.setProperty(\"owned\""));
        assertFalse(JavaLexicalFacts.containsExecutableMarker("// System.setProperty(\"owned\",\"yes\");", "System.setProperty(\"owned\""));
        assertThrows(IllegalArgumentException.class, () -> JavaLexicalFacts.containsExecutableMarker(source, "\"owned\""));
    }

    @Test
    void rawFragmentsAndUnicodeUseTheOneCoreProjection() {
        String escapedSlash = "\\" + "u002f";
        String source = escapedSlash + escapedSlash + " ignored.api.Client\n live.api.Client.call();";
        var view = JavaLexicalFacts.regions(source);
        assertEquals(view.code(), JavaLexicalFacts.codeOnly(source));
        assertEquals(view.comments(), JavaLexicalFacts.commentsOnly(source));
        assertEquals(view.literals(), JavaLexicalFacts.literalsOnly(source));
        assertFalse(JavaLexicalFacts.containsCodeNamespace(view.code(), "ignored.api"));
        assertTrue(JavaLexicalFacts.containsCodeNamespace(view.code(), "live.api"));
    }
}
