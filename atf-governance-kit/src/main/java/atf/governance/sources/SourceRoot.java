package atf.governance.sources;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** An explicit source owner; admission never resolves a build expression or follows a linked root. */
public record SourceRoot(Path module, Path directory, boolean test) {
    public SourceRoot {
        if (module == null || directory == null) throw new IllegalArgumentException("GOV-SOURCE-ROOT: owner and directory are required");
        module = module.toAbsolutePath().normalize();
        directory = directory.toAbsolutePath().normalize();
    }

    public static SourceRoot admit(Path project, Path module, String literalDirectory, boolean test) throws IOException {
        Path root = canonicalProject(project);
        Path owner = module.toAbsolutePath().normalize();
        if (!owner.startsWith(root) || !Files.isDirectory(owner) || !owner.toRealPath().equals(owner))
            throw new IOException("GOV-SOURCE-OWNER: use an existing canonical module inside the project: " + module);
        if (literalDirectory == null || literalDirectory.isBlank() || literalDirectory.contains("${"))
            throw new IOException("GOV-SOURCE-LITERAL: an explicit nonempty literal source directory is required");
        Path literal;
        try { literal = Path.of(literalDirectory); }
        catch (RuntimeException invalid) { throw new IOException("GOV-SOURCE-LITERAL: invalid source directory " + literalDirectory, invalid); }
        Path directory = owner.resolve(literal).normalize();
        if (literal.isAbsolute() || !directory.startsWith(owner) || directory.equals(owner))
            throw new IOException("GOV-SOURCE-ESCAPE: source directory must stay below its module: " + literalDirectory);
        requireDirectory(root, directory);
        return new SourceRoot(owner, directory, test);
    }

    static Path canonicalProject(Path project) throws IOException {
        if (project == null) throw new IOException("GOV-SOURCE-PROJECT: project directory is required");
        Path root = project.toAbsolutePath().normalize();
        if (!Files.isDirectory(root) || !root.toRealPath().equals(root))
            throw new IOException("GOV-SOURCE-PROJECT: use an existing canonical project directory: " + root);
        return root;
    }

    public static Path resolveDirectory(Path project, String canonicalRelative) throws IOException {
        Path root = canonicalProject(project);
        if (canonicalRelative == null || canonicalRelative.isBlank() || canonicalRelative.contains("${") || canonicalRelative.contains("\\"))
            throw new IOException("GOV-SOURCE-DIRECTORY: an explicit portable relative directory is required");
        Path relative;
        try { relative = Path.of(canonicalRelative); }
        catch (RuntimeException invalid) { throw new IOException("GOV-SOURCE-DIRECTORY: invalid relative directory " + canonicalRelative, invalid); }
        Path directory = root.resolve(relative).normalize();
        if (relative.isAbsolute() || directory.equals(root) || !directory.startsWith(root)
                || !root.relativize(directory).toString().replace('\\', '/').equals(canonicalRelative))
            throw new IOException("GOV-SOURCE-DIRECTORY: directory must be canonical and below the project: " + canonicalRelative);
        requireDirectory(root, directory);
        return directory;
    }

    static void requireDirectory(Path project, Path directory) throws IOException {
        if (!directory.startsWith(project) || !Files.isDirectory(directory) || !directory.toRealPath().equals(directory))
            throw new IOException("GOV-SOURCE-ROOT: source directory is missing, linked or outside its owner: " + directory);
    }
}
