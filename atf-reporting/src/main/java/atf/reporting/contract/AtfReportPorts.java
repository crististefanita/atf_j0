package atf.reporting.contract;
import atf.reporting.contract.evidence.ReportEvidenceOwner;

import atf.reporting.inventory.ValidationSink;
import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.model.ReportJsonBody;
import atf.reporting.model.diagnostic.ReportPhaseDiagnostic;
import atf.reporting.api.ReportModelAdapters;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.network.ReportNetworkInspector;
import atf.reporting.evidence.profile.ReportUiActionDetailsMode;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Public renderer contract. Consumers provide data; reporting owns rendering. */
public final class AtfReportPorts {
    private AtfReportPorts() { }
    /**
     * Owns the renderer lifecycle. Close child scopes before their parent and
     * close the session to obtain the final artifact. Renderer-specific flush,
     * path and threading rules are declared by the concrete session.
     */
    public interface Session extends AutoCloseable {
        Path reportPath();
        Scenario startScenario(String testClass, String scenario, Collection<String> tags);
        default Scenario startScenario(String testClass, String testPackage, String scenario,
                                       Collection<String> tags) { return startScenario(testClass, scenario, tags); }
        /** Flushes this renderer's current state; it is not a portable commit operation. */
        void flush();
        /** Completes publication; repeated close on the same owner is idempotent. */
        @Override void close();
    }
    public interface Scenario extends AutoCloseable {
        String id(); Phase startPhase(String name); void complete(AtfReportStatus status);
        boolean hasWarnings(); @Override void close();
    }
    /** Optional evidence declared by the adapter that owns this scope. */
    public interface EvidencePort {
        default Set<AtfReportCapability> capabilities() { return Set.of(); }

        /** Check required evidence before submitting it to the adapter. */
        default void requireCapabilities(AtfReportCapability... required) {
            var missing = EnumSet.noneOf(AtfReportCapability.class);
            Collections.addAll(missing, required);
            missing.removeAll(capabilities());
            if (!missing.isEmpty()) {
                throw new UnsupportedOperationException("Required report evidence is unavailable: " + missing);
            }
        }
    }

    public interface Phase extends EvidencePort, AutoCloseable {
        @Override default Set<AtfReportCapability> capabilities() {
            return supportsObservations() ? Set.of(AtfReportCapability.OBSERVATION) : Set.of();
        }
        /** Execution measured by the caller, independently of renderer publication. */
        default void executionTiming(atf.reporting.model.timing.ReportPhaseTiming timing) {
            throw new UnsupportedOperationException("Execution timing is not supported");
        }
        /** Discover support before publishing neutral, non-transport observations. */
        default boolean supportsObservations() { return false; }
        default void observation(atf.reporting.model.ReportObservation observation) {
            throw new UnsupportedOperationException("Observations are not supported");
        }
        Request startRequest(String title, String method, String path);
        /** A non-transport assertion group owned directly by this test phase. */
        default AssertionStep startAssertionStep(String title) {
            throw new UnsupportedOperationException("Assertion steps are not supported");
        }
        /** Internal phase context; not a public log band or transport evidence. */
        default void detail(String name, String value) { }
        /** Explicit, scenario-owned execution diagnostic; does not invent a business assertion. */
        default void diagnostic(ReportPhaseDiagnostic.Kind kind, String message) {
            detail(kind.label(), message);
        }
        void complete(AtfReportStatus status); @Override void close();
    }
    public interface AssertionStep extends AutoCloseable {
        void assertions(Collection<AtfAssertion> assertions);
        void complete(AtfReportStatus status);
        @Override void close();
    }
    public interface Request extends ValidationSink, EvidencePort, AutoCloseable {
        void detail(String name, String value); void json(String label, String json);
        /** Typed HTTP body channel; the legacy JSON seam remains source-compatible. */
        default void body(ReportJsonBody body) {
            json(body.label(), body.body());
        }
        default void screenshot(String title, String base64Png) { }
        default void uiActions(Collection<AtfUiActionRecord> actions) { }
        /** Disclosure belongs to this scope, independently from sibling scenarios. */
        default void uiActionDetailsMode(ReportUiActionDetailsMode mode) { }
        default void execution(ReportExecutionEvidence result) { }
        /** Compatibility seam for legacy core execution snapshots during migration. */
        default void execution(Object result) { execution(ReportModelAdapters.execution(result)); }
        /** Adds one typed, renderer-neutral journey aggregate disclosure. */
        default void networkAggregate(ReportNetworkInspector.JourneyAggregate aggregate) { }
        @Override Validation startValidation(String title);
        void complete(AtfReportStatus status); @Override void close();
    }
    public interface Validation extends ValidationSink.Scope, EvidencePort, AutoCloseable {
        /** Explicit assertion channel; legacy lightweight sinks may ignore it. */
        default void evidenceOwner(ReportEvidenceOwner owner) { }
        /**
         * Adds a nested request evidence node to this validation.  The seam is
         * intentionally optional so existing lightweight adapters remain
         * source-compatible; renderer implementations that support the
         * structured API trace expose the full request/response/execution
         * pipeline here.
         */
        default Request startRequest(String title, String method, String path) {
            throw new UnsupportedOperationException("Nested request evidence is not supported");
        }
        void assertions(Collection<AtfAssertion> assertions);
        default void completeFailure(AtfReportStatus status) { complete(status); }
        default void uiActions(Collection<AtfUiActionRecord> actions) { }
        default void uiActionDetailsMode(ReportUiActionDetailsMode mode) { }
        default void screenshot(String title, String base64Png) { }
        default void mediaScreenshot(String title, String base64Png) { }
        void complete(AtfReportStatus status); @Override void close();
    }
}
