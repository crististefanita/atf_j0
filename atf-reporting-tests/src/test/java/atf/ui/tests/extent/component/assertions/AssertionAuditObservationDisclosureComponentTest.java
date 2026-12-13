package atf.ui.tests.extent.component.assertions;

import atf.reporting.browser.junit.ReportBrowserTest;
import atf.reporting.model.ReportField;
import atf.reporting.ui.contract.ReportUiContract.Phase;
import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.inspection.assertions.AssertionAuditObservationDisclosureProbe;
import atf.ui.tests.extent.support.inspection.assertions.AssertionAuditObservationDisclosureProbe.Target;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

@AtfComponentTest
@ReportBrowserTest
class AssertionAuditObservationDisclosureComponentTest {
    private static final String PREFIX = "atf.reporting.observation";

    @Test
    void phaseObservationStaysIndependentFromBulkTreeExpansion() throws Exception {
        String publishedReport = System.getProperty(PREFIX + "Report");
        if (publishedReport == null || publishedReport.isBlank()) {
            AssertionAuditObservationDisclosureProbe.verify();
            return;
        }
        var target = new Target(required("Owner"), required("Scenario"), Phase.valueOf(required("Phase")),
                required("Title"), new ReportField(required("Field"), required("Value")));
        AssertionAuditObservationDisclosureProbe.verify(Path.of(publishedReport), target);
    }

    private static String required(String suffix) {
        String property = PREFIX + suffix;
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing -D" + property);
        return value;
    }
}
