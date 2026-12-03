package atf.governance.evidence;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/** Reconciles an independently selected execution with its audit and invocation ledgers. */
public final class OrderedExecutionEvidence {
    public enum Finding { DUPLICATE_AUDIT, AUDIT_SELECTION, DUPLICATE_INVOCATION, INVOCATION_SELECTION, INVOCATION_ORDER }

    private OrderedExecutionEvidence() { }

    public static List<Finding> inspect(Set<String> required, List<String> auditOrder, List<String> invocationOrder,
                                        UnaryOperator<String> auditIdentity) {
        var findings = new ArrayList<Finding>();
        var projectedRequired = required.stream().map(auditIdentity).collect(Collectors.toSet());
        var projectedAudit = auditOrder.stream().map(auditIdentity).toList();
        var audited = new HashSet<>(projectedAudit);
        if (audited.size() != projectedAudit.size()) findings.add(Finding.DUPLICATE_AUDIT);
        if (required.isEmpty() || audited.size() != required.size() || !audited.equals(projectedRequired))
            findings.add(Finding.AUDIT_SELECTION);

        var invoked = new HashSet<>(invocationOrder);
        if (invoked.size() != invocationOrder.size()) findings.add(Finding.DUPLICATE_INVOCATION);
        if (required.isEmpty() || !invoked.equals(required)) findings.add(Finding.INVOCATION_SELECTION);
        if (!invocationOrder.stream().map(auditIdentity).toList().equals(projectedAudit))
            findings.add(Finding.INVOCATION_ORDER);
        return List.copyOf(findings);
    }
}
