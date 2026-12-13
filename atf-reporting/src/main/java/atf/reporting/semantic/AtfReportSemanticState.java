package atf.reporting.semantic;
import atf.reporting.contract.evidence.ReportEvidenceOwner;

import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.contract.ReportStatusAggregator;
import atf.reporting.model.timing.ReportScenarioTiming;
import atf.reporting.semantic.tags.ReportTags;
import atf.reporting.ui.model.AtfUiActionRecord;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalLong;

import static java.util.concurrent.TimeUnit.NANOSECONDS;

/**
 * Mutable aggregate behind the semantic lifecycle boundary.
 *
 * <p>The state types stay package-private and renderer-neutral. Keeping the
 * mutation graph here makes the lifecycle adapter small while preserving the
 * typed, immutable snapshot as the only read model crossing the boundary.</p>
 */
final class AtfReportSemanticState {
    private final Map<String, ClassState> classes = new LinkedHashMap<>();
    private int nextScenarioId;

    ScenarioState startScenario(String testClass, String testPackage,
                                String scenario, Collection<String> tags) {
        String className = testClass == null || testClass.isBlank() ? "API tests" : testClass;
        ClassState owner = classes.computeIfAbsent(className,
                key -> new ClassState(key, testPackage));
        var state = new ScenarioState("test-id=" + ++nextScenarioId, scenario, tags);
        owner.scenarios.add(state);
        return state;
    }

    AtfReportSemanticSnapshot snapshot() {
        return new AtfReportSemanticSnapshot(classes.values().stream()
                .map(ClassState::snapshot).toList());
    }

    Map<String, ReportScenarioTiming> scenarioTimings() {
        var timings = new LinkedHashMap<String, ReportScenarioTiming>();
        classes.values().forEach(owner -> owner.scenarios.forEach(scenario -> {
            if (scenario.completed()) timings.put(scenario.id(), scenario.timing);
        }));
        return Map.copyOf(timings);
    }
    static final class ClassState {
        private final String name;
        private final String packageName;
        private final List<ScenarioState> scenarios = new ArrayList<>();
        private AtfReportStatus status = AtfReportStatus.INFO;

        private ClassState(String name, String packageName) {
            this.name = name;
            this.packageName = packageName == null ? "" : packageName;
        }

        private AtfReportSemanticSnapshot.ClassSnapshot snapshot() {
            AtfReportStatus aggregate = status;
            for (var scenario : scenarios) {
                aggregate = AtfReportStatus.worst(aggregate, scenario.status);
            }
            return new AtfReportSemanticSnapshot.ClassSnapshot(name, packageName,
                    scenarios.stream().map(ScenarioState::snapshot).toList(), aggregate);
        }
    }

    static final class ScenarioState {
        private final String id;
        private final String name;
        private final List<String> tags;
        private final List<PhaseState> phases = new ArrayList<>();
        private AtfReportStatus status = AtfReportStatus.INFO;
        private final long startedAt = System.nanoTime();
        private boolean completed;
        private ReportScenarioTiming timing;

        ReportScenarioTiming timing() { return timing; }

        private ScenarioState(String id, String name, Collection<String> tags) {
            this.id = id;
            this.name = name == null ? "" : name;
            this.tags = ReportTags.normalize(tags);
        }

        String id() { return id; }
        boolean completed() { return completed; }

        PhaseState startPhase(String name) {
            ensureOpen("scenario");
            var phase = new PhaseState(name);
            phases.add(phase);
            return phase;
        }

        void complete(AtfReportStatus status) {
            ensureOpen("scenario");
            long elapsedNanos = System.nanoTime() - startedAt;
            if (phases.stream().anyMatch(phase -> !phase.completed())) {
                throw new IllegalStateException("Cannot complete scenario before all phases are complete");
            }
            var evidence = new ReportStatusAggregator();
            phases.forEach(child -> evidence.record(child.status));
            this.status = evidence.resolve(status);
            var steps = phases.stream().flatMap(phase -> phase.nodes.stream())
                    .mapToLong(NodeState::stepNanos).filter(value -> value >= 0).summaryStatistics();
            var stepTotal = steps.getCount() == 0 ? OptionalLong.empty()
                    : OptionalLong.of(NANOSECONDS.toMillis(steps.getSum()));
            timing = new ReportScenarioTiming(NANOSECONDS.toMillis(elapsedNanos), stepTotal);
            completed = true;
        }

        void ensureOpen(String scope) {
            if (completed) throw new IllegalStateException(scope + " is already complete");
        }

        private AtfReportSemanticSnapshot.ScenarioSnapshot snapshot() {
            return new AtfReportSemanticSnapshot.ScenarioSnapshot(id, name, tags,
                    phases.stream().map(PhaseState::snapshot).toList(), status);
        }
    }

    static final class PhaseState {
        private java.util.Optional<atf.reporting.model.timing.ReportPhaseTiming> timing = java.util.Optional.empty();
        void executionTiming(atf.reporting.model.timing.ReportPhaseTiming value) {
            ensureOpen("phase");
            if (timing.isPresent()) throw new IllegalStateException("Phase timing is already supplied");
            timing = java.util.Optional.of(java.util.Objects.requireNonNull(value, "timing"));
        }
        private final String name;
        private final List<NodeState> nodes = new ArrayList<>();
        private final List<String> detailNames = new ArrayList<>();
        private AtfReportStatus status = AtfReportStatus.INFO;
        private boolean completed;

        private PhaseState(String name) {
            this.name = name == null ? "" : name;
        }

        RequestState startRequest(String title, String method, String path) {
            ensureOpen("phase");
            var request = new RequestState(title, method, path);
            nodes.add(request);
            return request;
        }

        AssertionStepState startAssertionStep(String title) {
            ensureOpen("phase");
            var step = new AssertionStepState(title);
            nodes.add(step);
            return step;
        }

        void observation(atf.reporting.model.ReportObservation value) {
            ensureOpen("phase");
            nodes.add(new ObservationState(java.util.Objects.requireNonNull(value, "observation")));
        }

        void detail(String name) {
            ensureOpen("phase");
            detailNames.add(normalizeLabel(name, "DETAIL"));
        }

        void complete(AtfReportStatus status) {
            ensureOpen("phase");
            if (nodes.stream().anyMatch(node -> !node.completed())) {
                throw new IllegalStateException("Cannot complete phase before all children are complete");
            }
            var evidence = new ReportStatusAggregator();
            nodes.forEach(child -> evidence.record(child.status()));
            this.status = evidence.resolve(status);
            completed = true;
        }

        boolean completed() {
            return completed;
        }

        void ensureOpen(String scope) {
            if (completed) throw new IllegalStateException(scope + " is already complete");
        }

        private AtfReportSemanticSnapshot.PhaseSnapshot snapshot() {
            return new AtfReportSemanticSnapshot.PhaseSnapshot(name,
                    nodes.stream().map(NodeState::snapshot).toList(), detailNames, status, timing);
        }
    }

    sealed interface NodeState permits RequestState, ValidationState, AssertionStepState, ObservationState {
        AtfReportSemanticSnapshot.NodeSnapshot snapshot();

        boolean completed();
        AtfReportStatus status();
        default long stepNanos() { return -1; }
    }

    private record ObservationState(AtfReportSemanticSnapshot.ObservationSnapshot value) implements NodeState {
        ObservationState(atf.reporting.model.ReportObservation value) {
            this(AtfReportSemanticSnapshot.ObservationSnapshot.from(value));
        }
        @Override public boolean completed() { return true; }
        @Override public AtfReportStatus status() { return AtfReportStatus.INFO; }
        @Override public AtfReportSemanticSnapshot.NodeSnapshot snapshot() { return value; }
    }

    static final class AssertionStepState implements NodeState {
        private final String title;
        private final List<String> assertionNames = new ArrayList<>();
        private AtfReportStatus assertionStatus = AtfReportStatus.INFO;
        private AtfReportStatus status = AtfReportStatus.INFO;
        private final long startedAt = System.nanoTime();
        private boolean completed;
        private long elapsedNanos;

        @Override public long stepNanos() { return elapsedNanos; }

        private AssertionStepState(String title) { this.title = title; }

        void assertions(Collection<AtfAssertion> assertions) {
            ensureOpen();
            var rows = assertions == null ? List.<AtfAssertion>of() : List.copyOf(assertions);
            var result = new ReportStatusAggregator().resolve(null, rows);
            assertionNames.clear();
            rows.stream().map(AtfAssertion::name).forEach(assertionNames::add);
            assertionStatus = result;
        }

        void complete(AtfReportStatus status) {
            ensureOpen();
            long duration = System.nanoTime() - startedAt;
            var evidence = new ReportStatusAggregator();
            evidence.record(assertionStatus);
            this.status = evidence.resolve(status);
            elapsedNanos = duration;
            completed = true;
        }

        void ensureOpen() {
            if (completed) throw new IllegalStateException("Assertion step is already complete");
        }

        @Override public AtfReportStatus status() { return status; }

        @Override public boolean completed() { return completed; }
        @Override public AtfReportSemanticSnapshot.AssertionStepSnapshot snapshot() {
            return new AtfReportSemanticSnapshot.AssertionStepSnapshot(title, assertionNames, status);
        }
    }

    static final class RequestState implements NodeState {
        private final String title;
        private final String method;
        private final String path;
        private final List<String> detailNames = new ArrayList<>();
        private final List<String> jsonLabels = new ArrayList<>();
        private final List<ValidationState> validations = new ArrayList<>();
        private boolean executionPresent;
        private boolean networkAggregatePresent;
        private int uiActionCount;
        private int screenshotCount;
        private AtfReportStatus status = AtfReportStatus.INFO;
        private final long startedAt = System.nanoTime();
        private boolean completed;
        private long elapsedNanos;

        @Override public long stepNanos() { return elapsedNanos; }

        private RequestState(String title, String method, String path) {
            this.title = title == null ? "" : title;
            this.method = method == null ? "" : method;
            this.path = path == null ? "" : path;
        }

        void detail(String name) {
            ensureOpen();
            detailNames.add(normalizeLabel(name, "DETAIL"));
        }

        void json(String label) {
            ensureOpen();
            jsonLabels.add(normalizeLabel(label, "JSON"));
        }

        void execution() {
            ensureOpen();
            executionPresent = true;
        }

        void networkAggregate() {
            ensureOpen();
            networkAggregatePresent = true;
        }

        void uiActions(Collection<AtfUiActionRecord> actions) {
            ensureOpen();
            uiActionCount += sizeOf(actions);
        }

        void screenshot() {
            ensureOpen();
            screenshotCount++;
        }

        ValidationState startValidation(String title) {
            ensureOpen();
            var validation = new ValidationState(title);
            validations.add(validation);
            return validation;
        }

        void complete(AtfReportStatus status) {
            ensureOpen();
            long duration = System.nanoTime() - startedAt;
            if (validations.stream().anyMatch(validation -> !validation.completed())) {
                throw new IllegalStateException("Cannot complete request before all validations are complete");
            }
            var evidence = new ReportStatusAggregator();
            validations.forEach(child -> evidence.record(child.status));
            this.status = evidence.resolve(status);
            elapsedNanos = duration;
            completed = true;
        }

        @Override public AtfReportStatus status() { return status; }

        @Override
        public boolean completed() {
            return completed;
        }

        void ensureOpen() {
            if (completed) throw new IllegalStateException("request is already complete");
        }

        @Override
        public AtfReportSemanticSnapshot.RequestSnapshot snapshot() {
            var names = new ArrayList<>(detailNames);
            if (networkAggregatePresent) names.add("network.aggregate");
            return new AtfReportSemanticSnapshot.RequestSnapshot(title, method, path,
                    names, jsonLabels, executionPresent, uiActionCount,
                    screenshotCount, validations.stream().map(ValidationState::snapshot).toList(), status);
        }
    }

    static final class ValidationState implements NodeState {
        private ReportEvidenceOwner evidenceOwner = ReportEvidenceOwner.UNSPECIFIED;
        private final String title;
        private final List<String> assertionNames = new ArrayList<>();
        private final List<RequestState> requests = new ArrayList<>();
        private int uiActionCount;
        private int screenshotCount;
        private AtfReportStatus assertionStatus = AtfReportStatus.INFO;
        private AtfReportStatus status = AtfReportStatus.INFO;
        private boolean completed;

        private ValidationState(String title) {
            this.title = title == null ? "" : title;
        }

        void evidenceOwner(ReportEvidenceOwner owner) {
            ensureOpen();
            evidenceOwner = Objects.requireNonNull(owner, "evidenceOwner");
        }

        RequestState startRequest(String title, String method, String path) {
            ensureOpen();
            var request = new RequestState(title, method, path);
            requests.add(request);
            return request;
        }

        void assertions(Collection<AtfAssertion> assertions) {
            ensureOpen();
            var rows = assertions == null ? List.<AtfAssertion>of() : List.copyOf(assertions);
            var result = new ReportStatusAggregator().resolve(null, rows);
            assertionNames.clear();
            rows.stream().map(AtfAssertion::name).forEach(assertionNames::add);
            assertionStatus = result;
        }

        void uiActions(Collection<AtfUiActionRecord> actions) {
            ensureOpen();
            uiActionCount += sizeOf(actions);
        }

        void screenshot() {
            ensureOpen();
            screenshotCount++;
        }

        void complete(AtfReportStatus status) {
            ensureOpen();
            if (requests.stream().anyMatch(request -> !request.completed())) {
                throw new IllegalStateException("Cannot complete validation before all nested requests are complete");
            }
            var evidence = new ReportStatusAggregator();
            evidence.record(assertionStatus);
            requests.forEach(child -> evidence.record(child.status));
            this.status = evidence.resolve(status);
            completed = true;
        }

        @Override public AtfReportStatus status() { return status; }

        @Override
        public boolean completed() {
            return completed;
        }

        void ensureOpen() {
            if (completed) throw new IllegalStateException("validation is already complete");
        }

        @Override
        public AtfReportSemanticSnapshot.ValidationSnapshot snapshot() {
            return new AtfReportSemanticSnapshot.ValidationSnapshot(title, assertionNames,
                    uiActionCount, screenshotCount, status,
                    requests.stream().map(RequestState::snapshot).toList(), evidenceOwner);
        }
    }

    private static int sizeOf(Collection<?> values) {
        return values == null ? 0 : List.copyOf(values).size();
    }

    private static String normalizeLabel(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
