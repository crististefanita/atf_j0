package atf.reporting.evidence.timing;

import atf.reporting.duration.AtfDurationFormatter;
import atf.reporting.model.timing.ReportScenarioTiming;

import java.util.Collection;
import java.util.OptionalLong;

import static atf.reporting.markup.vocabulary.AtfReportHtmlVocabulary.*;

/** Scoped scenario totals, independent of phase execution and publication clocks. */
public final class ReportScenarioTimingMarkup {
    public static final String ELAPSED = "scenario-elapsed";
    public static final String ELAPSED_SUM = "scenario-elapsed-sum";
    public static final String STEP_TOTAL = "recorded-steps";
    private static final String STEP_LABEL = "Recorded step total";

    private ReportScenarioTimingMarkup() { }

    public static String metadata(ReportScenarioTiming timing) {
        return element(Tag.SPAN, "", attribute(Attribute.HIDDEN, "hidden"),
                attribute(Attribute.SCENARIO_ELAPSED, Long.toString(timing.elapsedMillis())),
                timing.stepTotalMillis().isPresent()
                        ? attribute(Attribute.STEP_TOTAL, Long.toString(timing.stepTotalMillis().getAsLong())) : "");
    }

    public static String badges(ReportScenarioTiming timing) {
        return badge(timing.elapsedMillis(), "Scenario elapsed", ELAPSED) + stepBadge(timing.stepTotalMillis());
    }

    public static String summary(Collection<ReportScenarioTiming> timings) {
        if (timings.isEmpty()) return "";
        long elapsed = timings.stream().mapToLong(ReportScenarioTiming::elapsedMillis).sum();
        var steps = timings.stream().flatMapToLong(timing -> timing.stepTotalMillis().stream()).summaryStatistics();
        return badge(elapsed, "Scenario elapsed sum", ELAPSED_SUM)
                + stepBadge(steps.getCount() > 0 ? OptionalLong.of(steps.getSum()) : OptionalLong.empty());
    }

    private static String stepBadge(OptionalLong steps) {
        return steps.isPresent() ? badge(steps.getAsLong(), STEP_LABEL, STEP_TOTAL) : "";
    }

    private static String badge(long millis, String label, String source) {
        String formatted = AtfDurationFormatter.formatMillis(millis);
        String caption = label + " " + formatted;
        return element(Tag.SPAN, formatted, classAttribute(CssClass.BADGE),
                attribute(Attribute.DURATION, Long.toString(millis)), attribute(Attribute.DURATION_SOURCE, source),
                attribute(Attribute.DURATION_LABEL, label), attribute(Attribute.TITLE, caption), attribute(Attribute.ARIA_LABEL, caption));
    }
}
