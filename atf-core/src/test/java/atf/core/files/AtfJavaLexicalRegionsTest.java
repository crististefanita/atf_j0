package atf.core.files;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@AtfUnitTest
class AtfJavaLexicalRegionsTest {
    @Test
    void regionsSeparateCodeCommentsAndLiteralsInOneAlignedSnapshot() {
        String source = "// comment\r\nclass Probe { String value=\"literal // text\"; char marker='x'; /* note */ }\n";
        var regions = AtfJavaSourceReferences.regions(source);
        assertEquals(source, regions.translated());
        for (String view : java.util.List.of(regions.code(), regions.comments(), regions.literals(), regions.withoutComments())) {
            assertEquals(source.length(), view.length());
            for (int i = 0; i < source.length(); i++) if (source.charAt(i) == '\n' || source.charAt(i) == '\r') assertEquals(source.charAt(i), view.charAt(i));
        }
        assertTrue(regions.code().contains("class Probe"));
        assertFalse(regions.code().contains("literal"));
        assertTrue(regions.comments().contains("// comment"));
        assertTrue(regions.comments().contains("/* note */"));
        assertFalse(regions.comments().contains("// text"));
        assertTrue(regions.literals().contains("\"literal // text\""));
        assertTrue(regions.literals().contains("'x'"));
        assertFalse(regions.withoutComments().contains("/* note */"));
        assertTrue(regions.withoutComments().contains("literal // text"));
    }

    @Test
    void unicodeTranslationPrecedesRegionSelectionAndNeverRunsTwiceOnProjectedCode() {
        String escapedSlash = "\\" + "u002f";
        String escapedA = "\\" + "u0061";
        var regions = AtfJavaSourceReferences.regions(escapedSlash + escapedSlash + " hidden.api.Client\n" + escapedA + "ctual.api.Client.run();");
        assertTrue(regions.comments().contains("hidden.api.Client"));
        assertFalse(AtfJavaSourceReferences.containsCodeNamespace(regions.code(), "hidden.api"));
        assertTrue(AtfJavaSourceReferences.containsCodeNamespace(regions.code(), "actual.api"));
        assertEquals(AtfJavaSourceReferences.codeOnly(regions.translated()), regions.code());
    }

    @Test
    void textBlocksAndEscapedQuotesRemainLiteralRatherThanCommentDelimiters() {
        String source = "class Probe { String block=\"\"\"\n// example\n/* example */\n\"\"\"; String quote=\"escaped \\\" // still literal\"; }";
        var regions = AtfJavaSourceReferences.regions(source);
        assertTrue(regions.literals().contains("// example"));
        assertTrue(regions.literals().contains("// still literal"));
        assertTrue(regions.comments().isBlank());
        assertFalse(AtfJavaSourceReferences.containsNamespace(source, "example"));
    }

    @Test
    void convenienceProjectionsAndExistingAnnotationArgumentsShareTheSameLexer() {
        String source = "// @Owner(\"wrong\")\n@Owner(value=\"right // literal\", flags={1,2}) class Probe {}";
        var regions = AtfJavaSourceReferences.regions(source);
        assertEquals(regions.comments(), AtfJavaSourceReferences.commentsOnly(source));
        assertEquals(regions.literals(), AtfJavaSourceReferences.literalsOnly(source));
        assertEquals("value=\"right // literal\", flags={1,2}", AtfJavaSourceReferences.annotationArguments(source, "Owner").orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> AtfJavaSourceReferences.containsCodeNamespace("safe.api", "bad namespace"));
    }
}
