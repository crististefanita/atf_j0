package atf.governance.jvm.tests;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.tests.ReviewedTestMethods.MethodDeclaration;
import atf.governance.jvm.tests.ReviewedTestMethods.Projection;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.Tree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReviewedMethodProjectionTest {
    private static final String MARKER = "protocol.annotations.Marker";
    private static final String LABEL = "protocol.annotations.Label";

    @Test void bindsOverloadsAndMemberOwnersToTheirSourceDeclarations() {
        var result = project("""
                package sample;
                import protocol.annotations.Marker;
                import protocol.annotations.Label;
                abstract class Base {
                    Base() {}
                    @Marker
                    abstract void select(int count);
                    @protocol.annotations.Marker
                    static String select(String value) { return value; }
                    @Label(value = "chosen")
                    static final class Member {
                        @Marker void confirm() {}
                    }
                }
                """, MARKER, LABEL);

        assertEquals(List.of("sample.Base", "sample.Base.Member"),
                result.types().stream().map(ReviewedTestMethods.TypeDeclaration::qualifiedName).toList());
        assertEquals(List.of("sample.Base#select(int)", "sample.Base#select(String)", "sample.Base.Member#confirm()"),
                result.methods().stream().map(MethodDeclaration::identity).toList());

        var first = result.methods().getFirst();
        assertEquals(6, first.line());
        assertEquals("select(int)", first.signature());
        assertEquals(List.of("int"), first.parameterTypes());
        assertEquals("void", first.returnType());
        assertEquals(Set.of(Modifier.ABSTRACT), first.modifiers());
        assertFalse(first.hasBody());
        assertTrue(first.owner().topLevel());
        assertFalse(first.owner().concrete());
        assertEquals(Optional.of(MARKER), first.annotations().getFirst().qualifiedName());

        var second = result.methods().get(1);
        assertTrue(second.hasBody());
        assertEquals("String", second.returnType());
        assertEquals(MARKER, second.annotations().getFirst().rawName());

        var member = result.methods().getLast().owner();
        assertEquals(10, member.line());
        assertFalse(member.topLevel());
        assertTrue(member.concrete());
        var label = member.annotations().getFirst();
        assertTrue(label.matches(LABEL));
        assertEquals(10, label.line());
        var argument = (AssignmentTree) label.arguments().getFirst();
        assertEquals("chosen", ((LiteralTree) argument.getExpression()).getValue());
        assertThrows(UnsupportedOperationException.class, () -> result.methods().clear());
        assertThrows(UnsupportedOperationException.class, () -> label.arguments().clear());
    }

    @Test void resolvesOnlyUnambiguousOnDemandAndExplicitNames() {
        String other = "alternative.annotations.Marker";
        String imports = "import protocol.annotations.*; import alternative.annotations.*; ";
        var ambiguous = project(imports + "class Sample { @Marker void selected() {} }", MARKER, other);
        assertEquals("Marker", ambiguous.annotations().getFirst().rawName());
        assertTrue(ambiguous.annotations().getFirst().qualifiedName().isEmpty());

        var single = project(imports + "class Sample { @Marker void selected() {} }", MARKER);
        assertTrue(single.annotations().getFirst().matches(MARKER));
        var explicit = project(imports + "import protocol.annotations.Marker; class Sample { @Marker void selected() {} }",
                MARKER, other);
        assertTrue(explicit.annotations().getFirst().matches(MARKER));
        var duplicate = project("import protocol.annotations.Marker; import alternative.annotations.Marker; "
                + "class Sample { @Marker void selected() {} }", MARKER, other);
        assertTrue(duplicate.annotations().getFirst().qualifiedName().isEmpty());

        var nestedImport = project("import protocol.Outer; class Sample { @Outer.Inner void selected() {} }",
                "protocol.Outer.Inner");
        assertTrue(nestedImport.annotations().getFirst().matches("protocol.Outer.Inner"));

        var staticImport = project("import static alternative.Markers.Marker; import protocol.annotations.*; "
                + "class Sample { @Marker void selected() {} }", MARKER);
        assertTrue(staticImport.annotations().getFirst().matches("alternative.Markers.Marker"));
    }

    @Test void keepsLexicalShadowingAndIgnoresAnnotationLikeText() {
        var result = project("""
                package sample;
                import protocol.annotations.*;
                @interface Marker {}
                class Sample {
                    // @protocol.annotations.Marker
                    String text = "@protocol.annotations.Label";
                    @Marker void localTopLevel() {}
                    @protocol.annotations.Marker void qualified() {}
                    static class Member {
                        @Marker void nearby() {}
                        @interface Marker {}
                    }
                    void host() {
                        @interface Label {}
                        @Label class Local { @protocol.annotations.Marker void ignoredOwner() {} }
                    }
                }
                """, MARKER, LABEL);
        assertEquals(List.of("sample.Marker", MARKER, "sample.Sample.Member.Marker"),
                result.methods().stream().flatMap(method -> method.annotations().stream())
                        .map(use -> use.qualifiedName().orElseThrow()).toList());
        assertEquals(List.of("Marker", MARKER, "Marker", "Label", MARKER),
                result.annotations().stream().map(ReviewedTestMethods.AnnotationUse::rawName).toList());
        assertTrue(result.annotations().get(3).qualifiedName().isEmpty());
        assertFalse(result.methods().stream().anyMatch(method -> method.name().equals("ignoredOwner")));
    }

    @Test void classifiesConcreteProductionNeutralOwnerKinds() {
        var result = project("""
                class Simple {}
                abstract class Partial {}
                interface Contract { void run(); }
                enum Choice { FIRST }
                record Entry(int value) {}
                @interface Profile { String value(); }
                """);
        assertEquals(List.of(Tree.Kind.CLASS, Tree.Kind.ENUM, Tree.Kind.RECORD),
                result.types().stream().filter(ReviewedTestMethods.TypeDeclaration::concrete)
                        .map(ReviewedTestMethods.TypeDeclaration::kind).toList());
        assertEquals(List.of("Contract#run()", "Profile#value()"),
                result.methods().stream().map(MethodDeclaration::identity).toList());
        assertFalse(result.methods().getFirst().hasBody());
    }

    private static Projection project(String source, String... known) {
        return ReviewedTestMethods.project(JavaSourceFacts.parse(source), Set.of(known));
    }
}
