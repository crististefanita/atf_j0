package atf.ui.tests.extent.component.assertions;

import atf.reporting.browser.junit.ReportBrowserTest;
import atf.reporting.model.ReportField;
import atf.reporting.ui.contract.ReportUiContract.Phase;
import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.inspection.assertions.AssertionAuditObservationDisclosureProbe;
import atf.ui.tests.extent.support.inspection.assertions.AssertionAuditObservationDisclosureProbe.Target;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

@AtfComponentTest
@ReportBrowserTest
class AssertionAuditObservationDisclosureComponentTest {
    private static final String TARGET = "atf.reporting.observationTarget";

    @Test
    void phaseObservationStaysIndependentFromBulkTreeExpansion() throws Exception {
        String external = System.getProperty(TARGET);
        if (external == null || external.isBlank()) {
            if (System.getProperty("atf.reporting.observationReport") != null) {
                throw new IllegalArgumentException("Select the observation with -D" + TARGET + "=<UTF-8 JSON file>");
            }
            AssertionAuditObservationDisclosureProbe.verify();
            return;
        }
        Path descriptor = Path.of(external).toAbsolutePath();
        JsonNode input = new ObjectMapper().readTree(descriptor.toFile());
        String phase = text(input, "phase");
        var target = new Target(text(input, "owner"), text(input, "scenario"), Phase.valueOf(phase),
                text(input, "title"), new ReportField(text(input, "field"), text(input, "value")));
        AssertionAuditObservationDisclosureProbe.verify(descriptor.getParent().resolve(text(input, "report")), target);
    }

    private static String text(JsonNode input, String field) {
        JsonNode value = input.path(field);
        if (!value.isTextual()) throw new IllegalArgumentException("Missing observation target field: " + field);
        return value.textValue();
    }
}
