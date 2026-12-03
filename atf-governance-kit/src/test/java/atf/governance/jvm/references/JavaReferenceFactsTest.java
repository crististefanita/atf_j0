package atf.governance.jvm.references;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceRules;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JavaReferenceFactsTest {
    @Test void typePositionsIgnoreValuesAndRespectLocalGenericTypes() {
        var facts = JavaSourceFacts.parse("class Example<Hidden> { Visible use(Visible input) { Hidden local = null; Object Visible = null; Visible.toString(); return input; } }");
        var types = ScopedJavaReferences.simpleTypes(facts.tree());
        assertTrue(types.contains("Visible"));
        assertFalse(types.contains("Hidden"));
        assertFalse(types.contains("input"));
        assertFalse(types.contains("local"));
        assertThrows(UnsupportedOperationException.class, () -> types.add("Other"));
    }

    @Test void genuineJdkEventsAreDistinguishedFromShadowedNames() {
        var bad = JavaSourceFacts.parse("class Example { void run() { Thread.sleep(1); System.out.println(1); try {} catch (InterruptedException issue) {} } }");
        assertTrue(JdkExecutionFacts.inspect(bad.tree()).containsAll(Set.of(JdkExecutionFacts.Event.PAUSE,
                JdkExecutionFacts.Event.CONSOLE, JdkExecutionFacts.Event.INTERRUPT_RESTORE)));
        var repaired = JavaSourceFacts.parse("class Example { static class Thread { static void sleep(int n) {} } static class System { static Object out; } void run() { Thread.sleep(1); Object local = System.out; } }");
        assertTrue(JdkExecutionFacts.inspect(repaired.tree()).isEmpty());
    }

    @Test void restorationMustExecuteInTheCatchRatherThanADeferredBody() {
        var deferred = JavaSourceFacts.parse("class Example { void run() { try {} catch (InterruptedException issue) { Runnable later = () -> Thread.currentThread().interrupt(); } } }");
        assertTrue(JdkExecutionFacts.inspect(deferred.tree()).contains(JdkExecutionFacts.Event.INTERRUPT_RESTORE));
        var repaired = JavaSourceFacts.parse("class Example { void run() { try {} catch (InterruptedException issue) { Thread.currentThread().interrupt(); } } }");
        assertFalse(JdkExecutionFacts.inspect(repaired.tree()).contains(JdkExecutionFacts.Event.INTERRUPT_RESTORE));
    }

    @Test void literalProjectionUsesAstDecodedValuesAndReturnsImmutableFacts() {
        var facts = JavaSourceFacts.parse("class Example { String path = \"line\\nvalue\"; }");
        var values = JavaSourceRules.stringLiterals(facts.tree());
        assertEquals(java.util.List.of("line\nvalue"), values);
        assertThrows(UnsupportedOperationException.class, () -> values.add("other"));
    }
}
