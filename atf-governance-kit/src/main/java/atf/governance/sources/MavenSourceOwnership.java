package atf.governance.sources;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.maven.MavenProject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Strict Java ownership for an explicitly declared direct Maven reactor. */
public final class MavenSourceOwnership {
    private MavenSourceOwnership() { }

    /**
     * Requires nonempty conventional main and test Java roots, in the declared
     * module order. Excluded directory names apply to the unowned-file scan.
     */
    public static List<Path> requireJava(Path project, List<String> expectedModules,
                                         Set<String> excludedDirectoryNames) throws Exception {
        if (expectedModules == null || expectedModules.isEmpty()
                || expectedModules.stream().anyMatch(module -> !CanonicalFiles.validRelative(module) || module.contains("${"))
                || expectedModules.stream().distinct().count() != expectedModules.size())
            throw new IOException("GOV-MODULE-INVENTORY: Repair hint: declare a nonempty ordered list of unique project-relative modules.");
        if (excludedDirectoryNames == null || excludedDirectoryNames.stream().anyMatch(
                name -> !CanonicalFiles.validRelative(name) || name.contains("/")))
            throw new IOException("GOV-SOURCE-EXCLUSIONS: Repair hint: name each excluded directory without its parent path.");

        Path root = SourceRoot.canonicalProject(project);
        var declared = readPom(root, "pom.xml").modules();
        if (!expectedModules.equals(declared))
            throw new IOException("GOV-MODULE-INVENTORY: expected " + expectedModules + ", declared " + declared
                    + " | Repair hint: align the explicit source-owner profile with the declared reactor before scanning.");

        var roots = new ArrayList<SourceRoot>();
        var selected = new ArrayList<Path>();
        for (String module : declared) {
            var model = readPom(root, module + "/pom.xml");
            if (!model.modules().isEmpty())
                throw new IOException("GOV-MODULE-INVENTORY: nested modules declared in " + module
                        + " | Repair hint: use this strict policy for direct reactors.");
            for (boolean test : new boolean[]{false, true}) {
                String directory = test ? "src/test/java" : "src/main/java";
                String configured = test ? model.testSourceDirectory() : model.sourceDirectory();
                if (model.declaresSourceDirectory(test) && !directory.equals(configured))
                    throw new IOException("GOV-SOURCE-OWNER: redirected source set in " + module
                            + " | Repair hint: keep Maven inputs at " + module + "/" + directory + ".");
                try {
                    var source = SourceRoot.admit(root, root.resolve(module), directory, test);
                    roots.add(source);
                    selected.addAll(SourceInventory.requireFiles(root, List.of(source)));
                } catch (IOException invalid) {
                    throw new IOException("GOV-INVENTORY: Repair hint: restore a canonical Java source set with authored files at "
                            + module + "/" + directory, invalid);
                }
            }
        }
        SourceInventory.requireDistinctRoots(root, roots);
        Set<Path> admitted = Set.copyOf(selected);
        var unowned = CanonicalFiles.inventory(root, excludedDirectoryNames).stream()
                .filter(entry -> !entry.directory() && entry.relative().endsWith(".java") && !admitted.contains(entry.path()))
                .map(CanonicalFiles.Entry::relative).toList();
        if (!unowned.isEmpty()) throw new IOException("GOV-SOURCE-OWNER: " + unowned
                + " | Repair hint: move authored Java under src/main/java or src/test/java of a declared reactor module.");
        return List.copyOf(selected);
    }

    private static MavenProject readPom(Path root, String relative) throws Exception {
        Path file = CanonicalFiles.resolve(root, relative);
        if (!file.toRealPath().equals(file))
            throw new IOException("GOV-MODULE-INVENTORY: Repair hint: restore the canonical POM at " + relative + ".");
        return MavenProject.read(file);
    }
}
