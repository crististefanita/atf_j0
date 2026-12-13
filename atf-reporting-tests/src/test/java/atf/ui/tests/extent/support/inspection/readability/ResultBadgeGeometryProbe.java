package atf.ui.tests.extent.support.inspection.readability;

import atf.ui.tests.extent.support.inspection.table.TableViewportReportFixture;
import atf.ui.tests.extent.support.lifecycle.BrowserResources;
import atf.ui.tests.extent.support.locators.readability.ReportReadabilityLocators;
import atf.ui.tests.extent.support.locators.table.TableViewportLocators;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Measures actual result boxes inside the comparison table, including an independently constricted column. */
public final class ResultBadgeGeometryProbe {
    private static final TableViewportLocators TABLES = new TableViewportLocators();
    private static final ReportReadabilityLocators READABILITY = new ReportReadabilityLocators();
    private static final List<String> HEADERS = List.of("ASSERTION", "EXPECTED", "ACTUAL", "RESULT");
    private static final double PIXEL_TOLERANCE = 2;
    private static final String MEASURE_RESULT = """
            (table, constrict) => {
              const rows = [...table.tBodies[0].rows];
              const heads = [...table.tHead.rows[0].cells];
              const viewport = table.parentElement;
              const widths = heads.map(head => head.getBoundingClientRect().width);
              const originals = [table, ...heads].map(node => [node, node.getAttribute('style')]);
              try {
                if (constrict) {
                  const narrow = 20;
                  const width = table.getBoundingClientRect().width - widths.at(-1) + narrow;
                  for (const property of ['width', 'min-width', 'max-width']) {
                    table.style.setProperty(property, width + 'px', 'important');
                  }
                  heads.forEach((head, index) => {
                    head.style.setProperty('box-sizing', 'border-box', 'important');
                    head.style.setProperty('width', (index === heads.length - 1 ? narrow : widths[index]) + 'px', 'important');
                  });
                }
                const px = value => Number.parseFloat(value) || 0;
                const bounds = node => {
                  const range = document.createRange();
                  range.selectNodeContents(node);
                  return range;
                };
                const results = rows.map(row => {
                  const cell = row.lastElementChild;
                  const style = getComputedStyle(cell);
                  const cellRect = cell.getBoundingClientRect();
                  const marker = cell.firstElementChild;
                  const badge = (marker || bounds(cell)).getBoundingClientRect();
                  return {
                    verdict: cell.innerText.trim(),
                    cellPx: cellRect.width,
                    badgePx: badge.width,
                    leftGapPx: badge.left - cellRect.left - px(style.borderLeftWidth) - px(style.paddingLeft),
                    rightGapPx: cellRect.right - badge.right - px(style.borderRightWidth) - px(style.paddingRight),
                    clientPx: cell.clientWidth,
                    scrollPx: cell.scrollWidth
                  };
                });
                const expected = rows[1].cells[1];
                viewport.scrollLeft = viewport.scrollWidth;
                viewport.scrollTop = viewport.scrollHeight;
                const end = rows.at(-1).lastElementChild.getBoundingClientRect();
                const owner = viewport.getBoundingClientRect();
                return {
                  viewportPx: innerWidth,
                  tablePx: table.getBoundingClientRect().width,
                  tableScrollPx: table.scrollWidth,
                  ownerClientPx: viewport.clientWidth,
                  ownerScrollPx: viewport.scrollWidth,
                  documentClientPx: document.documentElement.clientWidth,
                  documentScrollPx: document.documentElement.scrollWidth,
                  horizontalOverflow: getComputedStyle(viewport).overflowX,
                  headers: heads.map(head => head.innerText.trim()),
                  columnWidthsPx: heads.map(head => head.getBoundingClientRect().width),
                  rowColumns: rows.map(row => row.cells.length),
                  results,
                  finalComparison: rows.at(-1).cells[0].innerText.trim(),
                  finalCellReachable: end.right <= owner.left + viewport.clientLeft + viewport.clientWidth + 2
                    && end.bottom <= owner.top + viewport.clientTop + viewport.clientHeight + 2,
                  preview: expected.innerText.trim(),
                  previewLines: bounds(expected).getClientRects().length
                };
              } finally {
                viewport.scrollLeft = 0;
                viewport.scrollTop = 0;
                if (constrict) originals.forEach(([node, style]) => {
                  if (style === null) node.removeAttribute('style');
                  else node.setAttribute('style', style);
                });
              }
            }
            """;

    private ResultBadgeGeometryProbe() { }

    public static void verify(Path report, boolean fallback) throws IOException {
        try (var playwright = BrowserResources.open(Playwright::create);
             var browser = BrowserResources.open(() -> BrowserResources.launch(playwright.value(), new BrowserType.LaunchOptions().setHeadless(true)));
             var pageLease = BrowserResources.open(() -> BrowserResources.newPage(browser.value()))) {
            try {
                var page = pageLease.value();
                var errors = new ArrayList<String>();
                page.onPageError(errors::add);
                page.route("http://**/*", Route::abort);
                page.route("https://**/*", Route::abort);
                page.setViewportSize(1280, 900);
                page.navigate(report.toUri() + (fallback ? "" : "#test-view"));
                if (fallback) TABLES.fallbackTests(page).click();
                else {
                    TABLES.firstOwner(page).click();
                    READABILITY.expandAll(page).click();
                }
                var panel = READABILITY.panel(page, fallback);
                TABLES.disclosures(panel).evaluateAll("items => items.forEach(item => item.open = true)");
                Locator table = TABLES.assertions(panel);
                table.waitFor();
                var measurements = new ArrayList<Map<String, Object>>();
                for (int width : List.of(1280, 392)) {
                    page.setViewportSize(width, 900);
                    page.evaluate("() => new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(resolve)))");
                    measurements.add(Map.of("original", measure(table, false), "constrictedResult", measure(table, true)));
                }
                var output = report.resolveSibling(report.getFileName().toString().replace(".html", "-geometry.json"));
                new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(output.toFile(), measurements);
                for (var measurement : measurements) verifyReading(measurement, fallback);
                assertTrue(errors.isEmpty(), errors::toString);
            } catch (Exception | Error failure) {
                BrowserResources.recordFailure(failure);
                throw failure;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> measure(Locator table, boolean constrict) {
        return (Map<String, Object>) table.evaluate(MEASURE_RESULT, constrict);
    }

    @SuppressWarnings("unchecked")
    private static void verifyReading(Map<String, Object> measurement, boolean fallback) {
        var original = (Map<String, Object>) measurement.get("original");
        var constricted = (Map<String, Object>) measurement.get("constrictedResult");
        var results = (List<Map<String, Object>>) original.get("results");
        var negative = (List<Map<String, Object>>) constricted.get("results");
        String context = (fallback ? "fallback " : "Extent ") + original.get("viewportPx") + "px";
        assertEquals(HEADERS, original.get("headers"), context);
        assertEquals(List.of(4, 4, 4), original.get("rowColumns"), context);
        assertEquals(fallback ? List.of("Pass", "Warning", "Fail") : List.of("✅", "⚠️", "❌"), verdicts(results), context);
        assertEquals(verdicts(results), verdicts(negative), "The constriction preserves verdicts");
        assertTrue(results.stream().allMatch(ResultBadgeGeometryProbe::fits), () -> context + " result geometry: " + results);
        var originalWidths = (List<Number>) original.get("columnWidthsPx");
        var constrictedWidths = (List<Number>) constricted.get("columnWidthsPx");
        for (int i = 0; i < HEADERS.size() - 1; i++)
            assertEquals(originalWidths.get(i).doubleValue(), constrictedWidths.get(i).doubleValue(),
                    PIXEL_TOLERANCE, context + " preserves adjacent column " + HEADERS.get(i));
        assertFalse(fits(negative.get(1)), () -> context + " must reject a constricted WARNING cell: " + negative.get(1));
        assertEquals(TableViewportReportFixture.FINAL_COMPARISON, original.get("finalComparison"), context);
        assertEquals(Boolean.TRUE, original.get("finalCellReachable"), context);
        assertEquals(TableViewportReportFixture.LONG_EXPECTED.substring(0, 239) + "…", original.get("preview"), context);
        assertTrue(pixels(original, "previewLines") > 1, context + " retains natural wrapping");
        assertTrue(pixels(original, "documentScrollPx") <= pixels(original, "documentClientPx") + PIXEL_TOLERANCE, context);
        if (pixels(original, "tablePx") > pixels(original, "ownerClientPx") + PIXEL_TOLERANCE)
            assertEquals("auto", original.get("horizontalOverflow"), context);
    }

    private static boolean fits(Map<String, Object> result) {
        return pixels(result, "badgePx") > 0 && pixels(result, "leftGapPx") >= -PIXEL_TOLERANCE
                && pixels(result, "rightGapPx") >= -PIXEL_TOLERANCE
                && pixels(result, "scrollPx") <= pixels(result, "clientPx") + PIXEL_TOLERANCE;
    }

    private static List<Object> verdicts(List<Map<String, Object>> results) {
        return results.stream().map(result -> result.get("verdict")).toList();
    }

    private static double pixels(Map<String, Object> result, String property) {
        return ((Number) result.get(property)).doubleValue();
    }
}
