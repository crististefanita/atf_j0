package atf.reporting.ui.contract;

import atf.reporting.support.ReportTestScreenshots;
import atf.testkit.AtfComponentTest;
import atf.ui.tests.extent.support.inspection.provenance.UiFailureCatalogueFixture;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.util.Objects;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/** The published source rows must still own the original fields and verdicts after each independent control. */
@AtfComponentTest
class UiFailureMutationComponentTest {
    private static final String ACTIONS = "table.atf-ui-action-table:not(.atf-ui-observation-table)";
    private static final String OBSERVATIONS = "table.atf-ui-observation-table";
    private static final String SCREENSHOT = "details.atf-ui-action-sequence a[data-atf-screenshot=base64]";

    @ParameterizedTest(name = "fallback={0}, requestOwner={1}")
    @CsvSource({"false,false", "false,true", "true,false", "true,true"})
    void rejectsIndependentChangesToCapturedEvidence(boolean fallback, boolean requestOwner) throws Exception {
        String original = Files.readString(UiFailureCatalogueFixture.publish(fallback, requestOwner));
        requireEvidence(scope(original, fallback, requestOwner), fallback);

        reject(original, fallback, requestOwner, "ACTION capture", s -> action(s).remove());
        reject(original, fallback, requestOwner, "ACTION verdict", s -> replaceVerdict(action(s), passingAction(s)));
        reject(original, fallback, requestOwner, "OBSERVE owner", s -> s.sibling().appendChild(
                s.capture().selectFirst("details.atf-ui-observations")));
        reject(original, fallback, requestOwner, "OBSERVE verdict",
                s -> replaceVerdict(observation(s), passingAction(s)));
        reject(original, fallback, requestOwner, "Screenshot capture", s -> s.capture().selectFirst(SCREENSHOT).remove());
        reject(original, fallback, requestOwner, "Comparison value",
                s -> comparison(s).child(2).text(comparison(s).child(1).text()));
        reject(original, fallback, requestOwner, "Comparison verdict",
                s -> replaceVerdict(comparison(s), comparison(s).nextElementSibling()));
    }

    private static void reject(String html, boolean fallback, boolean requestOwner, String diagnostic,
                               Consumer<EvidenceScope> mutate) {
        var scoped = scope(html, fallback, requestOwner);
        mutate.accept(scoped);
        var refused = assertThrows(AssertionError.class, () -> requireEvidence(scoped, fallback), diagnostic);
        assertTrue(refused.getMessage().contains(diagnostic), refused::getMessage);
    }

    private static void requireEvidence(EvidenceScope scope, boolean fallback) {
        var action = action(scope);
        assertNotNull(action, "ACTION capture is missing from its original checkpoint");
        assertEquals(UiFailureCatalogueFixture.CAUSES.get(0), action.child(3).text(), "ACTION capture changed");
        assertEquals("Fail", action.lastElementChild().selectFirst("[title]").attr("title"), "ACTION verdict changed");

        var observation = observation(scope);
        assertNotNull(observation, "OBSERVE owner lost the original observation");
        assertEquals(UiFailureCatalogueFixture.CAUSES.get(1), observation.child(3).text(), "OBSERVE value changed");
        assertEquals("Fail", observation.lastElementChild().selectFirst("[title]").attr("title"), "OBSERVE verdict changed");

        var screenshot = scope.capture().selectFirst(SCREENSHOT);
        assertNotNull(screenshot, "Screenshot capture is missing from its action sequence");
        assertEquals("data:image/png;base64," + ReportTestScreenshots.ONE_PIXEL_PNG, screenshot.attr("href"),
                "Screenshot capture bytes changed");

        var comparison = comparison(scope);
        assertNotNull(comparison, "Comparison capture is missing from its original checkpoint");
        assertEquals("100", comparison.child(1).text(), "Comparison value changed");
        assertEquals(UiFailureCatalogueFixture.CAUSES.get(2), comparison.child(2).text(), "Comparison value changed");
        assertEquals(fallback ? "Fail" : "❌", comparison.lastElementChild().text(), "Comparison verdict changed");
    }

    private static EvidenceScope scope(String html, boolean fallback, boolean requestOwner) {
        var document = Jsoup.parse(html);
        String scenarios = fallback ? "#tests article.scenario" : ".test-item .test-contents > .mt-4 > .accordion > .card";
        String phase = fallback ? "> section[data-atf-phase-name=test-body]" : "> .accordion > .card";
        String request = fallback ? "> div[data-atf-node-role=request]" : "> .accordion > .card";
        String validation = fallback ? "> div[data-atf-node-role=validation]" : "> .accordion > .card";
        var entries = document.select(scenarios);
        assertEquals(2, entries.size(), "Fixture has the audited scenario and its passing sibling");
        String title = fallback ? "> .scenario-title > h2" : "> .card-header .card-title > a.node";
        assertEquals("Mixed captured UI failures", entries.getFirst().selectFirst(title).text());
        assertEquals("Unrelated passing sibling", entries.getLast().selectFirst(title).text());
        var requestNode = entries.getFirst().selectFirst(phase).selectFirst(request);
        var checkpoint = requestNode.selectFirst(validation);
        return new EvidenceScope(requestOwner ? requestNode : checkpoint, checkpoint, entries.getLast());
    }

    private static Element action(EvidenceScope scope) {
        return row(scope.capture(), ACTIONS, 1, "button=Continue");
    }

    private static Element passingAction(EvidenceScope scope) {
        return row(scope.capture(), ACTIONS, 1, "button=Start");
    }

    private static Element observation(EvidenceScope scope) {
        return row(scope.capture(), OBSERVATIONS, 1, "dialog=Receipt");
    }

    private static Element comparison(EvidenceScope scope) {
        return row(scope.checkpoint(), "table:is(.assertions,.helm-validation-table)", 0, "Receipt total");
    }

    private static Element row(Element owner, String tables, int column, String expected) {
        return owner.select(tables + " > tbody > tr").stream()
                .filter(row -> row.childrenSize() > column && expected.equals(row.child(column).text()))
                .findFirst().orElse(null);
    }

    private static void replaceVerdict(Element failing, Element passing) {
        Objects.requireNonNull(failing.lastElementChild()).replaceWith(passing.lastElementChild().clone());
    }

    private record EvidenceScope(Element capture, Element checkpoint, Element sibling) { }
}
