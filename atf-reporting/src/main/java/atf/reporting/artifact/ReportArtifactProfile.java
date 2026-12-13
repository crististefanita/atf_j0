package atf.reporting.artifact;

import atf.reporting.contract.AtfReportStatus;
import java.util.List;
import java.util.Objects;
import org.jsoup.nodes.Element;

/** Caller-authored inventory, independent of the delivered HTML and of a business transport. */
public record ReportArtifactProfile(Renderer renderer, List<Scenario> scenarios) {
    public enum Renderer { EXTENT, FALLBACK }

    /** Projects an authored label to the inspector's visible HTML text, without parsing it as markup. */
    public static String visibleLabel(String label) {
        return new Element("span").text(Objects.requireNonNull(label, "label")).text().trim();
    }

    public ReportArtifactProfile {
        Objects.requireNonNull(renderer, "renderer");
        scenarios = nonempty(scenarios, "scenarios");
    }

    public record Scenario(String testClass, String name, AtfReportStatus status, List<Phase> phases) {
        public Scenario {
            testClass = required(testClass, "testClass"); name = required(name, "scenario name");
            Objects.requireNonNull(status, "status"); phases = nonempty(phases, "phases");
            for (var phase : phases) requireParent(status, phase.status());
        }
    }

    public record Phase(String name, AtfReportStatus status, List<Evidence> evidence) {
        public Phase {
            name = required(name, "phase name"); Objects.requireNonNull(status, "status");
            evidence = List.copyOf(evidence);
            for (var node : evidence) {
                if (node instanceof Assertions assertions) requireParent(status, assertions.status());
                else if (node instanceof HttpExchange exchange) requireParent(status, exchange.status());
                else if (node instanceof UiObservation observation) requireParent(status, observation.status());
            }
        }
    }

    public sealed interface Evidence permits Assertions, HttpExchange, Observation, UiObservation { String title(); }

    /** Original comparison names and independently evaluated verdicts; no secret values enter the profile. */
    public record Comparison(String name, AtfReportStatus status) {
        public Comparison(String name, boolean passed) { this(name, passed ? AtfReportStatus.PASS : AtfReportStatus.FAIL); }
        public Comparison { name = required(name, "comparison name"); Objects.requireNonNull(status, "status"); }
    }

    public record Assertions(String title, List<Comparison> comparisons, AtfReportStatus status) implements Evidence {
        public Assertions(String title, List<Comparison> comparisons) { this(title, comparisons, worst(comparisons)); }
        public Assertions {
            title = required(title, "assertion title"); comparisons = nonempty(comparisons, "comparisons");
            Objects.requireNonNull(status, "status"); for (var row : comparisons) requireParent(status, row.status());
        }
    }

    /** Presence is an explicit requirement; absent HTTP never selects a more permissive profile. */
    public record HttpExchange(String title, boolean requestRequired, boolean responseRequired,
                               List<String> bodyLabels, List<Assertions> validations, AtfReportStatus status) implements Evidence {
        public HttpExchange {
            title = required(title, "exchange title"); bodyLabels = names(bodyLabels); validations = List.copyOf(validations);
            Objects.requireNonNull(status, "status"); for (var validation : validations) requireParent(status, validation.status());
        }
    }

    public record Observation(String title, List<String> fieldNames, List<String> bodyLabels) implements Evidence {
        public Observation { title = required(title, "observation title"); fieldNames = names(fieldNames); bodyLabels = names(bodyLabels); }
    }

    /** A visual checkpoint with a single observed action under its declared validation. */
    public record UiObservation(String title, String validationTitle, AtfReportStatus status,
                                List<Comparison> comparisons, ObservedScreenshot screenshot) implements Evidence {
        public UiObservation {
            title = required(title, "checkpoint title");
            validationTitle = required(validationTitle, "validation title");
            Objects.requireNonNull(status, "status");
            comparisons = List.copyOf(comparisons);
            for (var comparison : comparisons) requireParent(status, comparison.status());
            Objects.requireNonNull(screenshot, "screenshot");
        }
    }

    /** Identity authored from the captured action and PNG bytes before inspecting the HTML. */
    public record ObservedScreenshot(int sequence, String operation, String target, String caption, String pngSha256) {
        public ObservedScreenshot {
            if (sequence < 1) throw new IllegalArgumentException("sequence must be positive");
            operation = required(operation, "observed operation");
            target = required(target, "observed target");
            caption = required(caption, "screenshot caption");
            pngSha256 = Objects.requireNonNull(pngSha256, "pngSha256").toLowerCase(java.util.Locale.ROOT);
            if (!pngSha256.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("Expected SHA-256 of the PNG bytes");
        }
    }

    private static <T> List<T> nonempty(List<T> input, String name) {
        var copy = List.copyOf(input);
        if (copy.isEmpty()) throw new IllegalArgumentException(name + " must not be empty");
        return copy;
    }
    private static List<String> names(List<String> input) { return input.stream().map(value -> required(value, "evidence name")).toList(); }
    private static AtfReportStatus worst(List<Comparison> rows) {
        return rows.stream().map(Comparison::status).reduce(AtfReportStatus.INFO, AtfReportStatus::worst);
    }
    private static void requireParent(AtfReportStatus parent, AtfReportStatus child) {
        if (parent.severity() < child.severity()) throw new IllegalArgumentException("Parent verdict cannot hide a more severe required outcome");
    }
    private static String required(String value, String name) {
        if (value == null || visibleLabel(value).isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return value;
    }
}
