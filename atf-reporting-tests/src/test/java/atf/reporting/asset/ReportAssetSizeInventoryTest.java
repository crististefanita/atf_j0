package atf.reporting.asset;

import atf.testkit.AtfUnitTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class ReportAssetSizeInventoryTest {
    // See release/reporting-asset-regression for the measured package and limit rationale.
    private static final long NATIVE_JAVASCRIPT_BASELINE_BYTES = 144_000L;
    private static final long PUBLICATION_JAVASCRIPT_BASELINE_BYTES = 120_000L;
    private static final long FALLBACK_NAVIGATION_PUBLICATION_BYTES = 3_353L;
    private static final long EVIDENCE_TABLE_PUBLICATION_BYTES = 11_077L;
    private static final long NATIVE_TOTAL_BASELINE_BYTES = 282_000L;
    private static final long PUBLICATION_TOTAL_BASELINE_BYTES = 237_000L;
    private static final long NATIVE_CSS_BASELINE_BYTES = 140_000L;
    private static final long PUBLICATION_CSS_BASELINE_BYTES = 120_000L;

    private static final ReportAssetSizeBudget CONSUMER_BASELINE = new ReportAssetSizeBudget(
            NATIVE_TOTAL_BASELINE_BYTES, PUBLICATION_TOTAL_BASELINE_BYTES,
            Map.of(
                    ReportAsset.Format.CSS, NATIVE_CSS_BASELINE_BYTES,
                    ReportAsset.Format.JAVASCRIPT, NATIVE_JAVASCRIPT_BASELINE_BYTES),
            Map.of(
                    ReportAsset.Format.CSS, PUBLICATION_CSS_BASELINE_BYTES,
                    ReportAsset.Format.JAVASCRIPT, PUBLICATION_JAVASCRIPT_BASELINE_BYTES),
            Map.of(
                    ReportAsset.EXTENT_EVIDENCE_TABLE_LAYOUT_JS.owner(), 13_241L,
                    ReportAsset.DURATION_AGGREGATION_JS.owner(), 5_689L,
                    ReportAsset.DURATION_PROJECTION_LOOKUP_JS.owner(), 600L,
                    ReportAsset.DURATION_PROJECTION_VIEWS_JS.owner(), 6_318L,
                    ReportAsset.SCREENSHOT_VIEWER_CSS.owner(), 2_200L,
                    ReportAsset.SCREENSHOT_VIEWER_JS.owner(), 6_200L), Map.of(
                    ReportAsset.EXTENT_EVIDENCE_TABLE_LAYOUT_JS.owner(), EVIDENCE_TABLE_PUBLICATION_BYTES,
                    ReportAsset.DURATION_AGGREGATION_JS.owner(), 4_935L,
                    ReportAsset.DURATION_PROJECTION_LOOKUP_JS.owner(), 500L,
                    ReportAsset.DURATION_PROJECTION_VIEWS_JS.owner(), 5_204L,
                    ReportAsset.FALLBACK_NAVIGATION_JS.owner(), FALLBACK_NAVIGATION_PUBLICATION_BYTES,
                    ReportAsset.SCREENSHOT_VIEWER_CSS.owner(), 1_900L,
                    ReportAsset.SCREENSHOT_VIEWER_JS.owner(), 5_200L));

    @Test
    void measuresNativeAndPublicationCopiesWithoutLosingTheFormatBoundary() {
        ReportAssetSizeInventory inventory = ReportAssetSizeInventory.capture(
                new ReportAssetLoader(), ReportAssetManifest.production());

        assertAll(
                () -> assertEquals(ReportAsset.values().length, inventory.entries().size()),
                () -> assertTrue(inventory.nativeBytes() > 0),
                () -> assertTrue(inventory.publicationBytes() > 0),
                () -> assertTrue(inventory.nativeBytes() >= inventory.publicationBytes()),
                () -> assertEquals(2, inventory.bytesByFormat(false).size()),
                () -> assertEquals(ReportAsset.values().length, inventory.bytesByOwner(false).size()),
                () -> assertTrue(inventory.entries().stream()
                        .allMatch(ReportAssetSizeInventory.Entry::nativeSourceFormatted)),
                () -> assertTrue(inventory.entries().stream()
                        .allMatch(ReportAssetSizeInventory.Entry::publicationCompacted)),
                () -> assertFalse(inventory.entries().stream()
                        .anyMatch(entry -> entry.publicationBytes() > entry.nativeBytes())));
    }

    @Test
    void keepsTheConsumerAssetBundleInsideItsExplicitPublicationBaseline() {
        ReportAssetSizeInventory inventory = ReportAssetSizeInventory.capture(
                new ReportAssetLoader(), ReportAssetManifest.production());

        assertTrue(CONSUMER_BASELINE.accepts(inventory),
                () -> "Reporting asset baseline violations: "
                        + CONSUMER_BASELINE.violations(inventory));
    }

    @Test
    void rejectsOneExtraFallbackByteEvenWhenTheFormatBudgetHasHeadroom() {
        assertOnlyPublishedOwnerLimitRejectsGrowth(
                ReportAsset.FALLBACK_NAVIGATION_JS, FALLBACK_NAVIGATION_PUBLICATION_BYTES);
    }

    @Test
    void refusesTableRuntimeGrowthEvenInsideTheFormatHeadroom() {
        assertOnlyPublishedOwnerLimitRejectsGrowth(
                ReportAsset.EXTENT_EVIDENCE_TABLE_LAYOUT_JS, EVIDENCE_TABLE_PUBLICATION_BYTES);
    }

    private static void assertOnlyPublishedOwnerLimitRejectsGrowth(ReportAsset asset, long limit) {
        var inventory = ReportAssetSizeInventory.capture(new ReportAssetLoader(), ReportAssetManifest.production());
        int increasedBytes = Math.toIntExact(limit + 1);
        var entries = inventory.entries().stream().map(entry -> entry.asset() == asset
                ? new ReportAssetSizeInventory.Entry(asset, entry.nativeBytes(), increasedBytes,
                        entry.nativeSourceFormatted(), entry.publicationCompacted())
                : entry).toList();
        var changed = new ReportAssetSizeInventory(entries);
        assertEquals(List.of("publication owner[" + asset.owner() + "] exceeds " + limit + " bytes: " + increasedBytes),
                CONSUMER_BASELINE.violations(changed));
    }
}
