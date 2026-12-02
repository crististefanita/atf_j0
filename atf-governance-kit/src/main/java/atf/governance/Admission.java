package atf.governance;

import java.util.Set;

/** Required coverage is explicit and fail-closed; a wrapper cannot pass by executing no rules. */
public final class Admission {
    public static void requireRules(Set<String> required, Set<String> executed) {
        required = Set.copyOf(required); executed = Set.copyOf(executed);
        if (required.isEmpty() || required.stream().anyMatch(String::isBlank) || executed.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("GOV-COVERAGE-EMPTY: required and executed rule identities must be explicit");
        var missing = new java.util.TreeSet<>(required); missing.removeAll(executed);
        if (!missing.isEmpty()) throw new IllegalStateException("GOV-COVERAGE-MISSING: " + missing + "; run every required shared rule and preserve local additions");
    }
    private Admission() { }
}
