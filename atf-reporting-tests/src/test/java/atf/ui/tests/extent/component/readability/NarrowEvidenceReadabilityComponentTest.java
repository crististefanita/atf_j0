package atf.ui.tests.extent.component.readability;

import atf.reporting.browser.junit.ReportBrowserTest;

import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.inspection.readability.NarrowEvidenceReadabilityProbe;
import atf.ui.tests.extent.support.inspection.readability.NarrowEvidenceFailureFixture;
import atf.ui.tests.extent.support.inspection.readability.ResultBadgeGeometryProbe;
import atf.ui.tests.extent.support.inspection.table.TableViewportReportFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@AtfComponentTest
@ReportBrowserTest
class NarrowEvidenceReadabilityComponentTest {
    @Test
    void extentKeepsLabelsValuesAndFinalRowsReadableAtViewportAndPanelWidths() {
        NarrowEvidenceReadabilityProbe.verify(TableViewportReportFixture.publish(false), false);
    }

    @Test
    void fallbackUsesTheSameReadablePresentationWithoutViewportOnlyBreakpoints() {
        NarrowEvidenceReadabilityProbe.verify(TableViewportReportFixture.publish(true), true);
    }

    @Test
    void failedEvidenceRemainsReadableAfterKeyboardReopeningAndFailsNavigation() {
        NarrowEvidenceReadabilityProbe.verifyFailure(NarrowEvidenceFailureFixture.publish());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void warningFitsItsResultCellAndTheOracleRejectsOnlyNarrowingTheResultColumn(boolean fallback) throws Exception {
        ResultBadgeGeometryProbe.verify(TableViewportReportFixture.publishResultBadges(fallback), fallback);
    }
}
