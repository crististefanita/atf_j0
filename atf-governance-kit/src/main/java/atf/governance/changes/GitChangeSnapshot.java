package atf.governance.changes;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

record GitChangeSnapshot(String base, String head, String tree, String diffSha256, String repositorySha256,
        List<Change> changes, List<String> divergentPaths) {
    record Change(String kind, String path) { }

    private static final int MAX_BYTES = 64 * 1024 * 1024;

    static GitChangeSnapshot capture(Path root, String ref, List<String> protectedRoots,
            String feedback, String baseline, List<String> publicationPointers, List<String> ignoredOutputRoots) throws IOException {
        if (ref == null || ref.isBlank())
            throw new IOException("TEST-CHANGE-BASE: name an explicit local ref or immutable review base");
        if (!Path.of(text(root, "rev-parse", "--show-toplevel")).toRealPath().equals(root))
            throw new IOException("TEST-CHANGE-ROOT: run from the exact Git checkout root");
        String base = hash(text(root, "rev-parse", "--verify", "--end-of-options", ref + "^{commit}"));
        String head = hash(text(root, "rev-parse", "--verify", "HEAD^{commit}"));
        git(root, Map.of(), List.of("merge-base", "--is-ancestor", base, head));
        var changes = new LinkedHashSet<>(tracked(root, base, List.of()));
        changes.addAll(tracked(root, base, List.of("--cached")));
        changes.addAll(tracked(root, head, List.of(base)));
        var staged = paths(git(root, Map.of(), List.of("diff", "--cached", "--name-only", "--no-renames", "-z", head, "--", ".")));
        var divergent = paths(git(root, Map.of(), List.of("diff", "--name-only", "--no-renames", "-z", "--", "."))).stream()
                .filter(staged::contains).filter(path -> TestChangeGate.protectedPath(path, protectedRoots)).sorted().toList();
        for (String path : paths(git(root, Map.of(), List.of("ls-files", "--others", "--exclude-standard", "-z", "--", "."))))
            changes.add(new Change("A", path));
        var ignoredCommand = new ArrayList<>(List.of("ls-files", "--others", "--ignored", "--exclude-standard", "-z", "--"));
        protectedRoots.forEach(path -> ignoredCommand.add(":(icase,literal)" + path));
        var ignored = paths(git(root, Map.of(), ignoredCommand)).stream()
                .filter(path -> !TestChangeGate.protectedPath(path, ignoredOutputRoots)).toList();
        ignored.forEach(path -> changes.add(new Change("A", path)));
        Path scratch = Files.createTempDirectory(root.getParent(), ".test-change-index-");
        try {
            var objectPath = Path.of(text(root, "rev-parse", "--path-format=absolute", "--git-path", "objects"));
            var scratchObjects = Files.createDirectory(scratch.resolve("objects"));
            var environment = Map.of("GIT_INDEX_FILE", scratch.resolve("index").toString(),
                    "GIT_OBJECT_DIRECTORY", scratchObjects.toString(), "GIT_ALTERNATE_OBJECT_DIRECTORIES", objectPath.toString());
            git(root, environment, List.of("read-tree", base));
            var add = new ArrayList<>(List.of("add", "-A", "--", ".", ":(exclude,glob)" + feedback + "/**/*.md",
                    ":(exclude,literal)" + baseline));
            publicationPointers.forEach(path -> add.add(":(exclude,literal)" + path));
            git(root, environment, add);
            for (String path : ignored) {
                if (TestChangeRegister.exactPath(path))
                    git(root, environment, List.of("--literal-pathspecs", "add", "-f", "--", path));
            }
            String tree = hash(decode(git(root, environment, List.of("write-tree"))).strip());
            byte[] diff = git(root, environment, List.of("diff", "--cached", "--binary", "--no-ext-diff",
                    "--no-textconv", "--no-renames", "--no-color", base, "--", "."));
            String repository = text(root, "remote", "get-url", "origin").replaceFirst("(https?://)[^/@]+@", "$1");
            if (!head.equals(text(root, "rev-parse", "--verify", "HEAD^{commit}")))
                throw new IOException("TEST-CHANGE-GIT: HEAD changed during capture; retry on a stable checkout");
            return new GitChangeSnapshot(base, head, tree, digest(diff), digest(repository), List.copyOf(changes), divergent);
        } finally {
            deleteScratch(scratch);
        }
    }

    private static void deleteScratch(Path scratch) throws IOException {
        List<Path> paths;
        try (var files = Files.walk(scratch)) {
            paths = files.sorted(java.util.Comparator.reverseOrder()).toList();
        }
        for (Path path : paths) {
            // Git marks loose objects read-only on Windows, even in this private object directory.
            if (java.io.File.separatorChar == '\\' && Files.isRegularFile(path, java.nio.file.LinkOption.NOFOLLOW_LINKS))
                Files.setAttribute(path, "dos:readonly", false, java.nio.file.LinkOption.NOFOLLOW_LINKS);
            Files.deleteIfExists(path);
        }
    }

    static void requireAncestor(Path root, String ancestor, String head) throws IOException {
        git(root.toRealPath(), Map.of(), List.of("merge-base", "--is-ancestor", hash(ancestor), hash(head)));
    }

    private static List<Change> tracked(Path root, String base, List<String> options) throws IOException {
        var command = new ArrayList<>(List.of("diff", "--no-ext-diff", "--no-textconv", "--relative", "--name-status",
                "--no-renames", "-z"));
        command.addAll(options);
        command.addAll(List.of(base, "--", "."));
        var fields = paths(git(root, Map.of(), command));
        if (fields.size() % 2 != 0) throw new IOException("TEST-CHANGE-GIT: invalid name-status protocol");
        var changes = new ArrayList<Change>();
        for (int i = 0; i < fields.size(); i += 2) changes.add(new Change(fields.get(i), fields.get(i + 1)));
        return changes;
    }

    private static List<String> paths(byte[] bytes) throws IOException {
        if (bytes.length == 0) return List.of();
        String[] parts = decode(bytes).split("\u0000", -1);
        if (!parts[parts.length - 1].isEmpty())
            throw new IOException("TEST-CHANGE-GIT: incomplete path protocol");
        var paths = List.of(parts).subList(0, parts.length - 1);
        if (paths.stream().anyMatch(String::isEmpty))
            throw new IOException("TEST-CHANGE-GIT: empty path in Git protocol");
        return paths;
    }

    private static String hash(String hash) throws IOException {
        if (!hash.matches("[a-f0-9]{40}|[a-f0-9]{64}")) throw new IOException("TEST-CHANGE-BASE: invalid Git identity");
        return hash;
    }

    static String digest(String value) {
        return digest(value.getBytes(StandardCharsets.UTF_8));
    }

    static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("JDK SHA-256 is required", unavailable);
        }
    }

    private static String decode(byte[] bytes) throws IOException {
        return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String text(Path root, String... arguments) throws IOException {
        return decode(git(root, Map.of(), List.of(arguments))).strip();
    }

    private static byte[] git(Path root, Map<String, String> environment, List<String> arguments) throws IOException {
        var command = new ArrayList<>(List.of("git", "-c", "core.quotepath=false", "-c", "core.hooksPath="));
        command.addAll(arguments);
        var builder = new ProcessBuilder(command).directory(root.toFile()).redirectError(ProcessBuilder.Redirect.DISCARD);
        builder.environment().keySet().removeIf(key -> key.startsWith("GIT_"));
        builder.environment().putAll(environment);
        var process = builder.start();
        try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            var output = executor.submit(() -> {
                try (var stream = process.getInputStream()) { return stream.readNBytes(MAX_BYTES + 1); }
            });
            try {
                byte[] bytes = output.get(30, TimeUnit.SECONDS);
                if (bytes.length > MAX_BYTES || !process.waitFor(5, TimeUnit.SECONDS) || process.exitValue() != 0)
                    throw new IOException("TEST-CHANGE-GIT: " + arguments.getFirst() + " failed or exceeded its output bound");
                return bytes;
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                throw new IOException("TEST-CHANGE-GIT: Git capture interrupted", stopped);
            } catch (java.util.concurrent.ExecutionException | TimeoutException failed) {
                throw new IOException("TEST-CHANGE-GIT: Git output unavailable within the capture limit", failed);
            } finally {
                if (process.isAlive()) {
                    process.descendants().toList().reversed().forEach(ProcessHandle::destroyForcibly);
                    process.destroyForcibly();
                }
            }
        }
    }
}
