package atf.governance.changes;

import java.time.LocalDate;
import java.util.Set;

/** One register row. Its status and receipt can change while its approved scope stays fixed. */
public record TestChangeControl(String id, String status, String base, LocalDate expires,
        String reason, String proof, Set<String> paths, boolean allowDelete, String source, String evidenceSha256) {
    public TestChangeControl {
        paths = Set.copyOf(paths);
    }
}
