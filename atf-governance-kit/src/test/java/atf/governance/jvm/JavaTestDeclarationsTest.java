package atf.governance.jvm;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaTestDeclarationsTest {
    private static final Set<String> SELECTORS = Set.of("SelectClasses", "SelectPackages");

    @Test
    void executableOwnershipUsesDeclaredMethodsAndExplicitNestedContainers() {
        var helper = unit("class Helper { static class Fixture { @Test void example() {} } }");
        assertFalse(executable(helper.types().getFirst()));
        var nested = unit("class Owner { @Nested class Inner { @Test void example() {} } }");
        assertTrue(executable(nested.types().getFirst()));
        assertFalse(executable(unit("interface C { @Test void example(); }").types().getFirst()));
        assertTrue(executable(unit("class UserInterfaceCases { @org.junit.jupiter.api.Test void example() {} }").types().getFirst()));
    }

    @Test
    void wildcardAmbiguityRequiresAnExplicitImportAndComposedGraphsRetainMarkers() {
        var a = unit("package a; @Unit @interface Layer {}");
        var b = unit("package b; @Unit @interface Layer {}");
        var ambiguous = unit("package cases; import a.*; import b.*; @Layer class C { @Test void run() {} }");
        var registry = JavaTestDeclarations.annotations(List.of(a, b));
        assertThrows(IllegalArgumentException.class,
                () -> JavaTestDeclarations.resolve(ambiguous.types().getFirst(), ambiguous, registry, Set.of("@Unit")));
        var repaired = unit("package cases; import a.Layer; import b.*; @Layer class C { @Test void run() {} }");
        assertEquals(List.of("@Unit"), JavaTestDeclarations.resolve(repaired.types().getFirst(), repaired, registry, Set.of("@Unit")));
    }

    @Test
    void nestedAnnotationDefinitionsAndCyclesResolveWithoutLoadingClasses() {
        var nested = unit("package a; class Markers { @Unit @interface Base {} @Base @interface Layer {} }");
        var cycle = unit("package a; @Other @interface Circular {} @Circular @Unit @interface Other {}");
        var use = unit("package cases; import a.Markers.Layer; @Layer class C {} ");
        var registry = JavaTestDeclarations.annotations(List.of(nested, cycle));
        assertEquals(List.of("@Unit"), JavaTestDeclarations.resolve(use.types().getFirst(), use, registry, Set.of("@Unit")));
        var cyclicUse = unit("package a; @Circular class C {}");
        assertEquals(List.of("@Unit"), JavaTestDeclarations.resolve(cyclicUse.types().getFirst(), cyclicUse, registry, Set.of("@Unit")));
        assertThrows(IllegalArgumentException.class, () -> JavaTestDeclarations.annotations(List.of(nested, nested)));
    }

    @Test
    void suiteSelectorsRequireLiteralValuesAndDoNotReadCommentsAsDeclarations() {
        var parsed = unit("@SelectPackages({\"a\",\"b\"}) @SelectClasses(value={First.class,Second.class}) class Suite {} // @Test void fake() {} ");
        assertEquals(Map.of("SelectPackages", List.of("a", "b"), "SelectClasses", List.of("First", "Second")), parsed.types().getFirst().selectors());
        assertThrows(IllegalArgumentException.class, () -> unit("@SelectPackages(PREFIX+\"a\") class Suite {}"));
        assertThrows(UnsupportedOperationException.class, () -> parsed.types().getFirst().selectors().clear());
        assertThrows(UnsupportedOperationException.class, () -> parsed.types().clear());
    }

    private static boolean executable(JavaTestDeclarations.Type type) {
        return JavaTestDeclarations.executable(type, Set.of("Suite"), Set.of("Test"), "Nested");
    }

    private static JavaTestDeclarations.Unit unit(String source) {
        return JavaTestDeclarations.describe(JavaSourceFacts.parse(source), SELECTORS);
    }
}
