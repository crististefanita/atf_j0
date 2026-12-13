package atf.reporting.model.timing;

import java.util.OptionalLong;

/** Monotonic scenario lifetime and the independent sum of phase-owned step scopes. */
public record ReportScenarioTiming(long elapsedMillis, OptionalLong stepTotalMillis) { }
