package atf.ui.tests.extent.component.inspection.profile;

import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.artifact.ReportArtifactProfile.ObservedScreenshot;
import atf.reporting.artifact.ReportArtifactProfile.Renderer;
import atf.reporting.artifact.ReportArtifactProfile.UiObservation;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.reporting.support.TestReportPaths;
import atf.reporting.support.screenshot.ScreenshotViewerFixture;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.model.AtfUiEvidenceSource;
import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Consumer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static atf.reporting.contract.AtfReportStatus.PASS;
import static org.junit.jupiter.api.Assertions.*;

@AtfComponentTest
class ObservedScreenshotProfileComponentTest {
    private static final String SCENARIO = "Three observed checkpoints";
    private static final String CHECKPOINT = "Read receipt";
    private static final String CAPTION = "UI assertion — " + CHECKPOINT + " — PASS";
    private static final String LINKS = "a.atf-ui-action-screenshot-link";
    private static final String PNG_URI = "data:image/png;base64,";

    @ParameterizedTest
    @EnumSource(Renderer.class)
    void acceptsEachObservedActionAndItsOriginalPng(Renderer renderer) throws Exception {
        var fixture = publish(renderer, "original");
        var inspection = ReportArtifactInspector.inspect(fixture.report(), fixture.profile());
        assertTrue(inspection.isCompliant(), () -> inspection.violations().toString());
        var links = links(fixture);
        assertEquals(3, links.size());
        assertEquals(renderer == Renderer.EXTENT, links.get(2).attr("href").startsWith("#"),
                "The repeated original exercises the native reference on Extent and stays inline in fallback");
    }

    @ParameterizedTest
    @EnumSource(Renderer.class)
    void rejectsChangingTheCaptureActionOrOwnerIndependently(Renderer renderer) throws Exception {
        var fixture = publish(renderer, "controls");
        String identity = "observation[1] identity";
        String png = "observation[1] PNG SHA-256 " + fixture.firstDigest();
        reject(fixture, "missing", "observation[1] screenshot link", nodes -> nodes.getFirst().remove());
        reject(fixture, "caption", "observation[1] screenshot caption", nodes -> nodes.getFirst().attr("aria-label", "Open another caption"));
        reject(fixture, "invalid-png", png, nodes -> nodes.getFirst().attr("href", PNG_URI + "eA=="));
        reject(fixture, "replacement", png, nodes -> nodes.getFirst().attr("href", nodes.get(1).attr("href")));
        reject(fixture, "swap", png, nodes -> {
            String first = nodes.getFirst().attr("href");
            nodes.getFirst().attr("href", nodes.get(1).attr("href"));
            nodes.get(1).attr("href", first);
        });
        reject(fixture, "owner", "observation[1] screenshot link",
                nodes -> nodes.get(1).parent().appendChild(nodes.getFirst()));
        reject(fixture, "foreign-action", identity, nodes -> {
            var rows = nodes.getFirst().ownerDocument().select("table.atf-ui-observation-table > tbody > tr");
            rows.getFirst().replaceWith(rows.get(1).clone());
        });
        reject(fixture, "ambiguous-action", identity, nodes -> {
            var row = nodes.getFirst().ownerDocument().selectFirst("table.atf-ui-observation-table > tbody > tr");
            row.after(row.clone());
        });
        if (renderer == Renderer.EXTENT) {
            reject(fixture, "foreign-reference", "observation[3] PNG SHA-256 " + fixture.firstDigest(), nodes -> {
                var canonical = nodes.get(1);
                nodes.get(2).attr("href", "#" + canonical.id())
                        .attr("data-atf-screenshot-ref", canonical.attr("data-atf-screenshot-ref"));
            });
        }
    }

    private static Fixture publish(Renderer renderer, String purpose) throws Exception {
        var report = TestReportPaths.report("observed-png-" + renderer.name().toLowerCase(java.util.Locale.ROOT) + "-" + purpose + ".html");
        Files.createDirectories(report.getParent());
        String first = ScreenshotViewerFixture.png("portrait"), second = ScreenshotViewerFixture.png("landscape");
        var evidence = new ArrayList<ReportArtifactProfile.Evidence>();
        try (AtfReportPorts.Session session = renderer == Renderer.EXTENT
                ? new ExtentReportSession(report) : new HtmlReportSession(report);
             var scenario = UiExtentReportSession.adaptScenario(session.startScenario("ObservationFixture", SCENARIO, List.of("component")),
                     ReportEvidenceProfile.defaults(), SCENARIO);
             var phase = scenario.startPhase("TEST BODY")) {
            for (String payload : List.of(first, second, first)) {
                int sequence = evidence.size() + 1;
                var comparisons = sequence == 2 ? List.of(new AtfAssertion("Receipt shown", "yes", "yes", true)) : List.<AtfAssertion>of();
                var row = new AtfUiActionRecord(sequence, "Inspect", "receipt", "shown", "shown", 1, PASS, AtfUiEvidenceSource.OBSERVE);
                phase.uiValidation(CHECKPOINT, "receipt", payload, comparisons, List.of(row), PASS);
                evidence.add(new UiObservation("THEN " + CHECKPOINT, "UI validation", PASS, sequence == 2
                        ? List.of(new ReportArtifactProfile.Comparison("Receipt shown", PASS)) : List.of(),
                        new ObservedScreenshot(sequence, "Inspect", "receipt", CAPTION, digest(payload))));
            }
            phase.complete(PASS);
            scenario.complete(PASS);
        }
        var profile = new ReportArtifactProfile(renderer, List.of(new ReportArtifactProfile.Scenario("ObservationFixture", SCENARIO,
                PASS, List.of(new ReportArtifactProfile.Phase("TEST BODY", PASS, evidence)))));
        return new Fixture(report, profile, digest(first));
    }

    private static List<Element> links(Fixture fixture) throws Exception {
        var document = Jsoup.parse(Files.readString(fixture.report()));
        return document.select((fixture.profile().renderer() == Renderer.EXTENT ? "#test-view " : "#tests ") + LINKS);
    }

    private static void reject(Fixture original, String name, String check, Consumer<List<Element>> mutation) throws Exception {
        var nodes = links(original);
        var document = nodes.getFirst().ownerDocument();
        mutation.accept(nodes);
        var path = original.report().resolveSibling(original.report().getFileName().toString().replace(".html", "-" + name + ".html"));
        Files.writeString(path, document.outerHtml());
        var result = ReportArtifactInspector.inspect(path, original.profile());
        assertFalse(result.isCompliant(), name);
        var diagnostic = result.diagnostics().stream().filter(entry -> entry.check().endsWith(check))
                .findFirst().orElseThrow(() -> new AssertionError(check + " missing from " + result.violations()));
        assertFalse(diagnostic.passed(), () -> check + " was accepted for " + name + ": " + result.violations());
        assertTrue(diagnostic.owner().matches("scenario\\[0]/phase\\[0]/evidence\\[[02]]/validation\\[0]"), diagnostic::owner);
    }

    private static String digest(String png) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Base64.getDecoder().decode(png)));
    }

    private record Fixture(Path report, ReportArtifactProfile profile, String firstDigest) { }
}
