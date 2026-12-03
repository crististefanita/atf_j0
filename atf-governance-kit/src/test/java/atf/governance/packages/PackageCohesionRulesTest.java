package atf.governance.packages;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PackageCohesionRulesTest {
    @Test
    void consumerThresholdAndExactMemberReviewDoNotHideReplacementOrGrowth() {
        var four = files(4);
        assertEquals(List.of(), PackageCohesionRules.check(Map.of("owner:sample", four), 4, Map.of()));
        var five = files(5);
        assertEquals(PackageCohesionRules.Kind.UNREVIEWED,
                PackageCohesionRules.check(Map.of("owner:sample", five), 4, Map.of()).getFirst().kind());
        var review = new PackageCohesionRules.Review(five, "one bounded topic", "split when ownership changes");
        assertEquals(List.of(), PackageCohesionRules.check(Map.of("owner:sample", five), 4, Map.of("owner:sample", review)));
        assertFalse(PackageCohesionRules.check(Map.of("owner:sample", files(6)), 4, Map.of("owner:sample", review)).isEmpty());
        assertFalse(PackageCohesionRules.check(Map.of("owner:sample", List.of("A.java", "B.java", "C.java", "D.java", "Different.java")),
                4, Map.of("owner:sample", review)).isEmpty());
    }

    @Test
    void duplicateOrUnexplainedReviewsAndStaleApprovalsAreRejected() {
        var duplicate = new PackageCohesionRules.Review(List.of("A.java", "A.java"), "owner", "action");
        assertFalse(PackageCohesionRules.check(Map.of("sample", files(2)), 1, Map.of("sample", duplicate)).isEmpty());
        var unexplained = new PackageCohesionRules.Review(files(2), "", "action");
        assertFalse(PackageCohesionRules.check(Map.of("sample", files(2)), 1, Map.of("sample", unexplained)).isEmpty());
        var review = new PackageCohesionRules.Review(files(2), "owner", "action");
        assertEquals(PackageCohesionRules.Kind.STALE,
                PackageCohesionRules.check(Map.of("sample", files(1)), 1, Map.of("sample", review)).getFirst().kind());
        assertThrows(IllegalArgumentException.class, () -> PackageCohesionRules.check(Map.of(), 0, Map.of()));
    }

    @Test
    void publishedProducerPackagesRespectTheOwnerBudget() throws Exception {
        var root = java.nio.file.Path.of("src/main/java").toAbsolutePath().normalize();
        var inventory = new java.util.TreeMap<String, List<String>>();
        for (var file : atf.governance.sources.SourceInventory.files(root)) {
            String owner = root.relativize(file.getParent()).toString();
            inventory.computeIfAbsent(owner, ignored -> new java.util.ArrayList<>()).add(file.getFileName().toString());
        }
        assertFalse(inventory.isEmpty(), "Repair hint: qualify the actual producer source tree.");
        var findings = PackageCohesionRules.check(inventory, 8, Map.of());
        assertTrue(findings.isEmpty(), () -> "Repair hint: group new APIs by responsibility before publishing. " + findings);
    }

    private static List<String> files(int count) {
        return IntStream.range(0, count).mapToObj(index -> "Type" + index + ".java").toList();
    }
}
