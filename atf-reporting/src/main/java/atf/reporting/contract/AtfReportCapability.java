package atf.reporting.contract;

/** Optional evidence that a report port can publish to its own scope. */
public enum AtfReportCapability {
    EXECUTION_TIMING,
    OBSERVATION,
    ASSERTION_STEP,
    PHASE_DIAGNOSTIC,
    SCREENSHOT,
    UI_ACTIONS,
    REQUEST_EXECUTION,
    NETWORK_AGGREGATE,
    NESTED_REQUEST,
    MEDIA_SCREENSHOT
}
