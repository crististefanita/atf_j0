package atf.governance.evidence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Canonical file identity and complete receipt comparison; owners supply the required inventory. */
public final class CanonicalFiles {
    public enum Kind { EMPTY_REQUIRED, MISSING, OUTSIDE_SCOPE, STALE }
    public record Finding(Kind kind, String path) { }
    public enum TreeKind { ESCAPE, EXTRA_DIRECTORY, EXTRA_FILE, MISSING_FILE }
    public record Entry(Path path, String relative, boolean directory, boolean escaped) { }
    public record TreeFinding(TreeKind kind, String path) { }
    public record RequiredDirectory(String path, Set<String> suffixes) {
        public RequiredDirectory {
            suffixes = Set.copyOf(suffixes);
            if (!validRelative(path) || suffixes.stream().anyMatch(value -> value == null || value.isBlank()))
                throw new IllegalArgumentException("GOV-REQUIRED-ROOT: declare canonical owned roots and file suffixes");
        }
    }

    private CanonicalFiles() { }

    public static boolean validRelative(String path) {
        return path != null && !path.isBlank() && !path.contains("\\") && !path.contains(":")
                && !path.startsWith("/") && path.codePoints().noneMatch(Character::isISOControl)
                && java.util.Arrays.stream(path.split("/", -1))
                .noneMatch(part -> part.isEmpty() || part.equals(".") || part.equals(".."));
    }

    public static Path resolve(Path root, String relative) throws IOException {
        if (!validRelative(relative)) throw new IOException("GOV-EVIDENCE-PATH: use a canonical project-relative file path");
        Path base = root.toRealPath();
        Path file = base.resolve(relative).normalize();
        if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(base))
            throw new IOException("GOV-EVIDENCE-PATH: restore the owned regular evidence file: " + relative);
        return file;
    }

    public static String digest(Path file) throws IOException {
        var digest = sha256();
        try (var input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    static MessageDigest sha256() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException unavailable) { throw new IllegalStateException("GOV-SHA256: JDK digest unavailable", unavailable); }
    }

    /** Every declared directory is required; absent and empty owners cannot shrink a new receipt's scope. */
    public static List<Path> requireDirectories(Path project, List<RequiredDirectory> required) throws IOException {
        if (required.isEmpty() || required.stream().map(RequiredDirectory::path).distinct().count() != required.size())
            throw new IllegalArgumentException("GOV-REQUIRED-ROOT: declare a nonempty unique owner-root profile");
        Path root = project.toRealPath(); var selected = new TreeSet<String>();
        for (var profile : required) {
            Path directory = root.resolve(profile.path());
            if (!Files.isDirectory(directory) || !directory.toRealPath().equals(directory))
                throw new IOException("GOV-REQUIRED-ROOT: missing or noncanonical owner " + profile.path());
            var matches = new ArrayList<String>();
            for (var entry : inventory(directory, Set.of())) {
                if (entry.escaped()) throw new IOException("GOV-REQUIRED-ROOT: source escapes owner " + profile.path());
                if (!entry.directory() && (profile.suffixes().isEmpty() || profile.suffixes().stream().anyMatch(entry.relative()::endsWith)))
                    matches.add(root.relativize(entry.path()).toString().replace('\\', '/'));
            }
            if (matches.isEmpty()) throw new IOException("GOV-REQUIRED-ROOT: empty required owner " + profile.path());
            selected.addAll(atf.governance.ProjectScope.required(root, matches).files().stream()
                    .map(file -> root.relativize(file).toString().replace('\\', '/')).toList());
        }
        return atf.governance.ProjectScope.required(root, List.copyOf(selected)).files();
    }

    public static List<Finding> inspect(Path root, Set<String> required, Map<String, String> observed) throws IOException {
        var findings = new ArrayList<Finding>();
        if (required.isEmpty()) findings.add(new Finding(Kind.EMPTY_REQUIRED, "inputs"));
        for (String path : new TreeSet<>(required))
            if (!observed.containsKey(path)) findings.add(new Finding(Kind.MISSING, path));
        for (var entry : new TreeMap<>(observed).entrySet()) {
            Path file = null;
            if (required.contains(entry.getKey())) {
                try { file = resolve(root, entry.getKey()); }
                catch (IOException | java.nio.file.InvalidPathException invalid) { file = null; }
            }
            if (file == null) findings.add(new Finding(Kind.OUTSIDE_SCOPE, entry.getKey()));
            else if (entry.getValue() == null || !entry.getValue().matches("[a-f0-9]{64}")
                    || !digest(file).equals(entry.getValue())) findings.add(new Finding(Kind.STALE, entry.getKey()));
        }
        return List.copyOf(findings);
    }

    public static List<Finding> inspectAlternatives(Path root, Set<String> required, Map<String, List<String>> observed) throws IOException {
        var findings = new ArrayList<Finding>();
        if (required.isEmpty()) findings.add(new Finding(Kind.EMPTY_REQUIRED, "inputs"));
        for (String path : new TreeSet<>(required)) {
            if (!observed.containsKey(path)) { findings.add(new Finding(Kind.MISSING, path)); continue; }
            Path file;
            try { file = resolve(root, path); }
            catch (IOException | java.nio.file.InvalidPathException invalid) { findings.add(new Finding(Kind.OUTSIDE_SCOPE, path)); continue; }
            var alternatives = observed.get(path);
            if (alternatives == null || alternatives.isEmpty() || alternatives.stream().anyMatch(value -> value == null || !value.matches("[a-f0-9]{64}"))
                    || !alternatives.contains(digest(file))) findings.add(new Finding(Kind.STALE, path));
        }
        for (String path : new TreeSet<>(observed.keySet())) if (!required.contains(path)) findings.add(new Finding(Kind.OUTSIDE_SCOPE, path));
        return List.copyOf(findings);
    }

    public static List<Entry> inventory(Path root, Set<String> excludedDirectories) throws IOException {
        Path base = root.toRealPath();
        var entries = new ArrayList<Entry>();
        Files.walkFileTree(base, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                if (!directory.equals(base) && excludedDirectories.contains(directory.getFileName().toString())) return FileVisitResult.SKIP_SUBTREE;
                if (!directory.equals(base)) add(directory, true);
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                add(file, Files.isDirectory(file)); return FileVisitResult.CONTINUE;
            }

            private void add(Path file, boolean directory) throws IOException {
                entries.add(new Entry(file, base.relativize(file).toString().replace('\\', '/'), directory, !file.toRealPath().startsWith(base)));
            }
        });
        return entries.stream().sorted(java.util.Comparator.comparing(Entry::relative)).toList();
    }

    public static List<TreeFinding> inspectTree(Path root, Set<String> expectedFiles) throws IOException {
        if (expectedFiles.isEmpty() || expectedFiles.stream().anyMatch(path -> !validRelative(path)))
            throw new IllegalArgumentException("GOV-EVIDENCE-SCOPE: declare a nonempty canonical expected file inventory");
        var findings = new ArrayList<TreeFinding>();
        var observed = new java.util.HashSet<String>();
        for (var entry : inventory(root, Set.of())) {
            if (entry.escaped()) { findings.add(new TreeFinding(TreeKind.ESCAPE, entry.relative())); continue; }
            if (entry.directory()) {
                if (expectedFiles.stream().noneMatch(path -> path.startsWith(entry.relative() + '/')))
                    findings.add(new TreeFinding(TreeKind.EXTRA_DIRECTORY, entry.relative()));
            } else {
                observed.add(entry.relative());
                if (!expectedFiles.contains(entry.relative())) findings.add(new TreeFinding(TreeKind.EXTRA_FILE, entry.relative()));
            }
        }
        for (String path : new TreeSet<>(expectedFiles)) if (!observed.contains(path)) findings.add(new TreeFinding(TreeKind.MISSING_FILE, path));
        return List.copyOf(findings);
    }

    public static List<String> outsideOwners(Path root, Pattern moduleNames, Set<String> ownerModules,
                                              Set<String> excludedDirectories, Set<String> forbiddenBaseNames) throws IOException {
        Path base = root.toRealPath();
        var findings = new ArrayList<String>();
        try (var modules = Files.list(base)) {
            for (Path module : modules.filter(Files::isDirectory).filter(path -> moduleNames.matcher(path.getFileName().toString()).matches())
                    .filter(path -> !ownerModules.contains(path.getFileName().toString())).toList())
                for (var entry : inventory(module, excludedDirectories))
                    if (entry.escaped() || forbiddenBaseNames.contains(entry.path().getFileName().toString()))
                        findings.add(base.relativize(entry.path()).toString().replace('\\', '/'));
        }
        return findings.stream().sorted().toList();
    }
}
