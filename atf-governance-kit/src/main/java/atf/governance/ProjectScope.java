package atf.governance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Exact, required file population; missing roots and empty scans never mean success. */
public record ProjectScope(Path root, List<Path> files) {
    public ProjectScope { files = List.copyOf(files); }
    public static ProjectScope required(Path project, List<String> selections) throws IOException {
        Path root = project.toAbsolutePath().normalize();
        if (!Files.isDirectory(root) || !root.toRealPath().equals(root)) throw new IOException("GOV-ROOT: existing canonical project directory required");
        if (selections.isEmpty()) throw new IOException("GOV-INVENTORY-EMPTY: explicit required files must not be empty");
        var files = new java.util.ArrayList<Path>();
        for (String selection : selections) {
            Path relative = Path.of(selection), file = root.resolve(relative).normalize();
            if (selection.isBlank() || relative.isAbsolute() || !file.startsWith(root) || file.equals(root)
                    || !root.relativize(file).toString().replace('\\', '/').equals(selection) || !Files.isRegularFile(file)
                    || !file.toRealPath().equals(file) || files.contains(file))
                throw new IOException("GOV-SCOPE: required file is missing, duplicated, noncanonical or outside the project: " + selection);
            files.add(file);
        }
        return new ProjectScope(root, files);
    }
}
