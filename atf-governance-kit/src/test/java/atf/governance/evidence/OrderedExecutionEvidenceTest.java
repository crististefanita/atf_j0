package atf.governance.evidence;

import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;

import static atf.governance.evidence.OrderedExecutionEvidence.Finding.AUDIT_SELECTION;
import static atf.governance.evidence.OrderedExecutionEvidence.Finding.DUPLICATE_AUDIT;
import static atf.governance.evidence.OrderedExecutionEvidence.Finding.DUPLICATE_INVOCATION;
import static atf.governance.evidence.OrderedExecutionEvidence.Finding.INVOCATION_ORDER;
import static atf.governance.evidence.OrderedExecutionEvidence.Finding.INVOCATION_SELECTION;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderedExecutionEvidenceTest {
    private static final String FIRST = "first.Owner#runs";
    private static final String SECOND = "second.Peer#runs";
    private static final List<String> INVOCATIONS = List.of(FIRST, SECOND);
    private static final List<String> SHORT_AUDIT = List.of("Owner#runs", "Peer#runs");
    private static final Set<String> REQUIRED = Set.copyOf(INVOCATIONS);
    private static final UnaryOperator<String> SHORT_NAME = identity -> identity.substring(identity.lastIndexOf('.') + 1);

    @Test void reconcilesOriginalOrderUnderTheDeclaredAuditIdentity() {
        assertTrue(inspect(SHORT_AUDIT, INVOCATIONS).isEmpty());
        assertTrue(inspect(INVOCATIONS, INVOCATIONS).isEmpty());
        assertEquals(List.of(INVOCATION_ORDER), inspect(SHORT_AUDIT, INVOCATIONS.reversed()));
        assertEquals(List.of(INVOCATION_SELECTION),
                inspect(SHORT_AUDIT, List.of("other.Owner#runs", SECOND)),
                "The full invocation identity still binds the original owner after audit projection.");
    }

    @Test void rejectsDuplicatesAndAmbiguousOrEmptySelection() {
        assertEquals(List.of(DUPLICATE_AUDIT, AUDIT_SELECTION, INVOCATION_ORDER),
                inspect(List.of("Owner#runs", "Owner#runs"), INVOCATIONS));
        assertEquals(List.of(DUPLICATE_INVOCATION, INVOCATION_SELECTION, INVOCATION_ORDER),
                inspect(SHORT_AUDIT, List.of(FIRST, FIRST)));
        var collision = List.of(FIRST, "second.Owner#runs");
        assertTrue(OrderedExecutionEvidence.inspect(Set.copyOf(collision), collision, collision, SHORT_NAME)
                .contains(AUDIT_SELECTION));
        assertEquals(List.of(AUDIT_SELECTION, INVOCATION_SELECTION),
                OrderedExecutionEvidence.inspect(Set.of(), List.of(), List.of(), UnaryOperator.identity()));
    }

    private static List<OrderedExecutionEvidence.Finding> inspect(List<String> audit, List<String> invocations) {
        return OrderedExecutionEvidence.inspect(REQUIRED, audit, invocations, SHORT_NAME);
    }
}
