package atf.governance.jvm;

import java.util.List;
import org.junit.jupiter.api.Test;
import static atf.governance.jvm.JavaDeclarationSpacing.GapPolicy.*;
import static org.junit.jupiter.api.Assertions.*;

class JavaDeclarationSpacingTest {
    @Test
    void explicitPoliciesPreserveTheirDifferentCommentBoundaries() {
        String source = "class C {\n void first() {}\n /** owner */\n\n void next() {}\n}";
        assertEquals(1, inspect(source, BEFORE_LEADING_COMMENTS).size());
        assertEquals(List.of(), inspect(source, ANY_REAL_BLANK));
        String repaired = source.replace("{}\n /**", "{}\n\n /**");
        assertEquals(List.of(), inspect(repaired, BEFORE_LEADING_COMMENTS));
        assertEquals(List.of(), inspect(repaired, ANY_REAL_BLANK));
    }

    @Test
    void commentInternalBlanksAndAnnotationFormattingCannotSatisfyEitherPolicy() {
        for (String gap : List.of("\n /* owner\n\n continuation */\n ", " // owner\n ", "\n @Anno(\n\n value=1)\n ")) {
            String source = "class C {\n void first() {}" + gap + "void next() {}\n}";
            assertEquals(1, inspect(source, BEFORE_LEADING_COMMENTS).size(), source);
            assertEquals(1, inspect(source, ANY_REAL_BLANK).size(), source);
        }
    }

    @Test
    void actualMethodsConstructorsAndNestedTypesKeepTheirOwnAdjacency() {
        for (String source : List.of("class C { C() {} void next() {} }", "interface C { void first(); void next(); }",
                "record C(int value) { C {} int next() { return value; } }",
                "class C { class Inner { void first() {} void next() {} } }",
                "class C { Object value = new Object() { void first() {} void next() {} }; }",
                "enum C { ONE { void first() {} void next() {} }; }")) {
            assertEquals(1, inspect(source, ANY_REAL_BLANK).size(), source);
        }
        assertEquals(List.of(), inspect("class C { void first() {} int field; void next() {} }", ANY_REAL_BLANK));
    }

    @Test
    void adjacentMethodsAndConstructorsRequireARealPhysicalBlankLine() {
        for (String[] pair : List.of(new String[]{"void first() {}", "void second() {}"},
                new String[]{"C() {}", "C(int value) {}"}, new String[]{"C() {}", "void second() {}"})) {
            for (String gap : List.of(" ", "\n", "\r\n"))
                assertEquals(1, inspect("class C { " + pair[0] + gap + pair[1] + " }", ANY_REAL_BLANK).size());
            for (String gap : List.of("\n\n", "\r\n\r\n", "\n \t\n"))
                assertEquals(List.of(), inspect("class C { " + pair[0] + gap + pair[1] + " }", ANY_REAL_BLANK));
        }
        String leadingDocumentation = "/** Next method. */\n@Anno({\n\"a\",\n\n\"b\"})\nvoid next() {}";
        assertEquals(1, inspect("class C { void first() {}\n" + leadingDocumentation + " }", ANY_REAL_BLANK).size());
        assertEquals(List.of(), inspect("class C { void first() {}\n\n" + leadingDocumentation + " }", ANY_REAL_BLANK));
    }

    @Test
    void methodLikeTextBlocksAndNestedBodiesDoNotBecomeAdjacentDeclarations() {
        String literal = "String example = \"void first() {} void second() {}\";\n";
        String block = "String script = \"\"\"\nvoid first() {}\n\nvoid second() {}\n\"\"\";\n";
        assertEquals(List.of(), inspect("class C { " + literal + block + "void only() { Runnable value = () -> {}; } }", ANY_REAL_BLANK));
        assertEquals(List.of(), inspect("class C { void outer() { class Local { void only() {} } }\n\nvoid next() {} }", ANY_REAL_BLANK));
    }

    @Test
    void repairOffsetsRetainOriginalUnicodeCommentsAndAllLineEndings() {
        for (String newline : List.of("\n", "\r\n", "\r")) {
            String source = "class C {" + newline + " void first() { String value=\"🧭\"; }" + newline
                    + " /** next owner */ @Deprecated void next() {}" + newline + "}";
            var findings = inspect(source, BEFORE_LEADING_COMMENTS);
            assertEquals(1, findings.size());
            int offset = findings.getFirst().insertionOffset();
            String repaired = source.substring(0, offset) + newline + source.substring(offset);
            assertEquals(List.of(), inspect(repaired, BEFORE_LEADING_COMMENTS));
            assertEquals(source, repaired.substring(0, offset) + repaired.substring(offset + newline.length()));
        }
    }

    @Test
    void factsMustMatchTheirOriginalSourceAndSyntaxErrorsNeverPassEmpty() {
        assertThrows(IllegalArgumentException.class, () -> JavaSourceFacts.parse("class Broken {"));
        var facts = JavaSourceFacts.parse("class C { void first() {} void next() {} }");
        assertThrows(IllegalStateException.class, () -> JavaDeclarationSpacing.inspect(facts, "", ANY_REAL_BLANK));
        assertThrows(UnsupportedOperationException.class, () -> JavaDeclarationSpacing.inspect(facts,
                "class C { void first() {} void next() {} }", ANY_REAL_BLANK).clear());
    }

    private static List<JavaDeclarationSpacing.Finding> inspect(String source, JavaDeclarationSpacing.GapPolicy policy) {
        return JavaDeclarationSpacing.inspect(JavaSourceFacts.parse(source), source, policy);
    }
}
