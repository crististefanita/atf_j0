package atf.api.tests.governance.layers;

import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** Local discovery policy delegates literal Maven roots and canonical file admission to the shared engine. */
public final class AtfJavaSourceInventory {
    private static final Set<String> EXCLUDED = Set.of(".git", ".tmp", "artifacts", "target");

    private AtfJavaSourceInventory() { }

    public static List<Path> mainSources(Path project) throws Exception {
        return inventory(project).mainSources();
    }

    public static List<Path> testSources(Path project) throws Exception {
        return inventory(project).testSources();
    }

    public static List<Path> allSources(Path project) throws Exception {
        return inventory(project).allSources();
    }

    /** Whole-project gates must inspect authored Java rather than accept an empty inventory. */
    public static List<Path> requireAllSources(Path project) throws Exception {
        var inventory = inventory(project);
        return requireSources(inventory.project(), inventory.roots());
    }

    public static List<Path> requireTestSources(Path project) throws Exception {
        var inventory = inventory(project);
        return requireSources(inventory.project(), inventory.roots().stream().filter(SourceRoot::test).toList());
    }

    private static List<Path> requireSources(Path project, List<SourceRoot> roots) throws IOException {
        try { return SourceInventory.requireFiles(project, roots); }
        catch (IOException invalid) {
            if (!invalid.getMessage().startsWith("GOV-SOURCE-INVENTORY-EMPTY")) throw invalid;
            throw new IOException("SOURCE-INVENTORY-EMPTY: required Java source admission failed in "
                    + project + ": " + invalid.getMessage(), invalid);
        }
    }

    private static SourceInventory.MavenInventory inventory(Path project) throws Exception {
        // Existing producer policy permits an absent configured root; mandatory whole-project scope remains fail-closed.
        return SourceInventory.maven(project, EXCLUDED, false);
    }
}
