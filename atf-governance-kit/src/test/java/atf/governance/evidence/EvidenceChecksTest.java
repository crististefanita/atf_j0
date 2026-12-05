package atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.evidence.GitPinnedFiles;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidenceChecksTest {
    @TempDir Path root;

    @Test void receiptScopeAndBytesRequireAnActualRepair() throws Exception {
        Path file = Files.writeString(root.resolve("owned.txt"), "original");
        String original = CanonicalFiles.digest(file);
        assertTrue(CanonicalFiles.inspect(root, Set.of("owned.txt"), Map.of("owned.txt", original)).isEmpty());
        Files.writeString(file, "altered");
        assertEquals(CanonicalFiles.Kind.STALE, CanonicalFiles.inspect(root, Set.of("owned.txt"), Map.of("owned.txt", original)).getFirst().kind());
        Files.writeString(file, "original");
        assertTrue(CanonicalFiles.inspect(root, Set.of("owned.txt"), Map.of("owned.txt", original)).isEmpty());
        assertEquals(CanonicalFiles.Kind.MISSING, CanonicalFiles.inspect(root, Set.of("owned.txt"), Map.of()).getFirst().kind());
        assertEquals(CanonicalFiles.Kind.EMPTY_REQUIRED, CanonicalFiles.inspect(root, Set.of(), Map.of()).getFirst().kind());
        for (String path : List.of("../owned.txt", "/owned.txt", "dir//owned.txt", "dir\\owned.txt", "owned.txt\nextra"))
            assertFalse(CanonicalFiles.validRelative(path), path);
        assertEquals(CanonicalFiles.Kind.OUTSIDE_SCOPE,
                CanonicalFiles.inspect(root, Set.of("owned.txt"), Map.of("../owned.txt", original)).getLast().kind());
    }

    @Test void immutableGitProofDistinguishesMovedHistoryFromCurrentFiles() throws Exception {
        Path file = root.resolve("old/Readable name.java"); Files.createDirectories(file.getParent()); Files.writeString(file, "original\n");
        String digest = CanonicalFiles.digest(file), commit = commit();
        var historical = policy(GitPinnedFiles.Mode.HISTORICAL, 1024);
        var current = policy(GitPinnedFiles.Mode.CURRENT, 1024);
        assertTrue(GitPinnedFiles.verify(root, commit, Map.of("old/Readable name.java", digest), current).isEmpty());
        Files.move(file, root.resolve("moved.java"));
        assertTrue(GitPinnedFiles.verify(root, commit, Map.of("old/Readable name.java", digest), historical).isEmpty());
        assertEquals(GitPinnedFiles.Kind.INVALID_INPUT,
                GitPinnedFiles.verify(root, commit, Map.of("old/Readable name.java", digest), current).getFirst().kind());
        Files.writeString(root.resolve("moved.java"), "replacement\n");
        assertEquals(GitPinnedFiles.Kind.DIFFERENT_BYTES, GitPinnedFiles.verify(root, commit,
                Map.of("old/Readable name.java", CanonicalFiles.digest(root.resolve("moved.java"))), historical).getFirst().kind());
        assertEquals(GitPinnedFiles.Kind.MISSING_BLOB,
                GitPinnedFiles.verify(root, commit, Map.of("missing.java", digest), historical).getFirst().kind());
        assertTrue(GitPinnedFiles.verify(root, commit, Map.of("old/Readable name.java", digest), historical).isEmpty());
    }

    @Test void gitAdmissionAndBlobBudgetsFailClosed() throws Exception {
        Path repository = Files.createDirectory(root.resolve("owned-repository"));
        Path file = Files.writeString(repository.resolve("input.txt"), "longer than two bytes");
        String digest = CanonicalFiles.digest(file), commit = commit(repository);
        var policy = policy(GitPinnedFiles.Mode.HISTORICAL, 2);
        assertEquals(GitPinnedFiles.Kind.READER_FAILED, GitPinnedFiles.verify(repository, commit, Map.of("input.txt", digest), policy).getFirst().kind());
        Path relocated = root.resolve("owned-repository-released");
        assertEquals(root.toRealPath(), relocated.getParent().toRealPath());
        assertFalse(Files.exists(relocated));
        Files.move(repository, relocated);
        try { Files.move(relocated, repository); }
        finally { if (!Files.exists(repository) && Files.exists(relocated)) Files.move(relocated, repository); }
        assertEquals(GitPinnedFiles.Kind.INVALID_BASELINE, GitPinnedFiles.verify(repository, commit, Map.of(), policy).getFirst().kind());
        assertEquals(GitPinnedFiles.Kind.INVALID_BASELINE, GitPinnedFiles.verify(repository, "invalid", Map.of("input.txt", digest), policy).getFirst().kind());
        for (String invalidPath : List.of("../input.txt", "/input.txt", "dir//input.txt", "dir\\input.txt", "input.txt\nextra"))
            assertEquals(new GitPinnedFiles.Finding(GitPinnedFiles.Kind.INVALID_INPUT, invalidPath),
                    GitPinnedFiles.verify(repository, commit, Map.of(invalidPath, digest), policy).getFirst());
        assertThrows(IllegalArgumentException.class, () -> new GitPinnedFiles.Policy(GitPinnedFiles.Mode.CURRENT, 1, 1, Duration.ZERO));
    }

    @Test void equivalentLineEndingsCannotBorrowCommittedEvidenceBytes() throws Exception {
        Files.writeString(root.resolve(".gitattributes"), "* text=auto eol=lf\n");
        String name = "provenance.json";
        String original = "{\n  \"owner\": \"fixture\"\n}\n";
        Path file = Files.writeString(root.resolve(name), original);
        String digest = CanonicalFiles.digest(file), commit = commit();
        var current = policy(GitPinnedFiles.Mode.CURRENT, 1024);
        assertTrue(GitPinnedFiles.verify(root, commit, Map.of(name, digest), current).isEmpty());
        Files.writeString(file, original.replace("\n", "\r\n"));
        assertEquals(List.of(new GitPinnedFiles.Finding(GitPinnedFiles.Kind.DIFFERENT_BYTES, name)),
                GitPinnedFiles.verify(root, commit, Map.of(name, CanonicalFiles.digest(file)), current));
        Files.writeString(file, original);
        assertTrue(GitPinnedFiles.verify(root, commit, Map.of(name, CanonicalFiles.digest(file)), current).isEmpty());
    }

    @Test void aNativeTimeoutStopsItsOwnedTreeAndPreservesRedirectedStdout() throws Exception {
        Path signals = Files.createDirectory(root.resolve("signals"));
        Path log = root.resolve("native-probe.log");
        try (var watcher = signals.getFileSystem().newWatchService()) {
            signals.register(watcher, java.nio.file.StandardWatchEventKinds.ENTRY_CREATE);
            var command = new ArrayList<>(javaCommand(LauncherFixture.class));
            command.add("retain-stdout");
            var process = new ProcessBuilder(command).directory(root.toFile()).redirectOutput(log.toFile()).start();
            List<ProcessHandle> children = List.of();
            try {
                var ready = watcher.poll(30, java.util.concurrent.TimeUnit.SECONDS);
                assertTrue(ready != null, "The child must signal that it is running");
                long childPid = ready.pollEvents().stream().map(event -> String.valueOf(event.context()))
                        .filter(name -> name.matches("[0-9]+"))
                        .mapToLong(Long::parseLong).findFirst().orElseThrow();
                children = process.descendants().toList();
                assertTrue(children.stream().anyMatch(child -> child.pid() == childPid && child.isAlive()),
                        "The signalled child must belong to this launcher");
                assertFalse(OwnedProcesses.waitFor(process, Duration.ofMillis(100), Duration.ofSeconds(5)));
                assertFalse(process.isAlive());
                assertTrue(children.stream().noneMatch(ProcessHandle::isAlive), "The observed tree must exit");
                assertEquals("native-progress", Files.readString(log, StandardCharsets.UTF_8));
            } finally {
                var owned = new java.util.LinkedHashSet<>(children);
                process.descendants().forEach(owned::add);
                OwnedProcesses.terminate(process, List.copyOf(owned), java.util.concurrent.TimeUnit.SECONDS.toNanos(5));
            }
        }
    }

    @Test void anExitedLauncherCannotLeaveItsOwnedDescendantHoldingTheRepository() throws Exception {
        Path repository = Files.createDirectory(root.resolve("owned-process-repository"));
        Path signals = Files.createDirectory(repository.resolve("signals"));
        try (var watcher = signals.getFileSystem().newWatchService()) {
            signals.register(watcher, java.nio.file.StandardWatchEventKinds.ENTRY_CREATE);
            verifyDescendantRelease(repository, watcher);
        }
        Path relocated = root.resolve("released-process-repository");
        Files.move(repository, relocated); Files.move(relocated, repository);
    }

    private static void verifyDescendantRelease(Path repository, java.nio.file.WatchService watcher) throws Exception {
        var process = new ProcessBuilder(javaCommand(LauncherFixture.class)).directory(repository.toFile())
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        var executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        List<ProcessHandle> children = List.of();
        try {
            var ready = watcher.poll(30, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(ready != null, "The owned child must signal readiness before the launcher exits");
            long childPid = ready.pollEvents().stream().map(event -> String.valueOf(event.context()))
                    .filter(name -> name.matches("[0-9]+"))
                    .mapToLong(Long::parseLong).findFirst().orElseThrow();
            children = process.descendants().toList();
            var child = children.stream().filter(value -> value.pid() == childPid).findFirst().orElseThrow();
            process.getOutputStream().write(1); process.getOutputStream().flush();
            assertTrue(process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS));
            assertFalse(process.isAlive()); assertTrue(child.isAlive());
            GitPinnedFiles.closeOwnedProcess(process, executor, children);
            assertFalse(child.isAlive(), "Owned descendants must terminate even when their launcher already exited");
        } finally {
            var owned = new java.util.LinkedHashSet<>(children);
            process.descendants().forEach(owned::add);
            for (var child : owned) if (child.isAlive()) child.destroyForcibly();
            if (process.isAlive()) process.destroyForcibly();
            process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            for (var child : owned) if (child.isAlive()) child.onExit().get(5, java.util.concurrent.TimeUnit.SECONDS);
            executor.shutdownNow();
        }
    }

    @Test void exactCatalogRejectsAuxiliaryFilesAndEmptyFoldersAndAcceptsTheirRemoval() throws Exception {
        Files.writeString(root.resolve("README.md"), "owner");
        Path reports = Files.createDirectory(root.resolve("selected")); Files.writeString(reports.resolve("report.html"), "original");
        Set<String> expected = Set.of("README.md", "selected/report.html");
        assertTrue(CanonicalFiles.inspectTree(root, expected).isEmpty());
        Path extra = Files.writeString(root.resolve("proof.json"), "{}"); Path empty = Files.createDirectory(root.resolve("obsolete"));
        var rejected = CanonicalFiles.inspectTree(root, expected);
        assertTrue(rejected.stream().anyMatch(finding -> finding.kind() == CanonicalFiles.TreeKind.EXTRA_FILE));
        assertTrue(rejected.stream().anyMatch(finding -> finding.kind() == CanonicalFiles.TreeKind.EXTRA_DIRECTORY));
        Files.delete(extra); Files.delete(empty); assertTrue(CanonicalFiles.inspectTree(root, expected).isEmpty());
        String hash = CanonicalFiles.digest(root.resolve("README.md"));
        assertTrue(CanonicalFiles.inspectAlternatives(root, Set.of("README.md"), Map.of("README.md", List.of(hash, hash))).isEmpty());
        assertFalse(CanonicalFiles.inspectAlternatives(root, Set.of("README.md"), Map.of("README.md", List.of(hash, "invalid"))).isEmpty());
    }

    @Test void retentionAndOwnerInventoryRemainProfiledAndReadOnly() throws Exception {
        var required = List.of(new CanonicalFiles.RequiredDirectory("owner/src", Set.of(".java")));
        assertThrows(java.io.IOException.class, () -> CanonicalFiles.requireDirectories(root, required));
        Path owner = Files.createDirectories(root.resolve("owner/src"));
        assertThrows(java.io.IOException.class, () -> CanonicalFiles.requireDirectories(root, required));
        Files.writeString(owner.resolve("readme.txt"), "not the required source");
        assertThrows(java.io.IOException.class, () -> CanonicalFiles.requireDirectories(root, required));
        Path source = Files.writeString(owner.resolve("Owner.java"), "class Owner {}\n");
        assertEquals(List.of(source), CanonicalFiles.requireDirectories(root, required));
        assertThrows(IllegalArgumentException.class, () -> CanonicalFiles.requireDirectories(root, List.of()));
        Path old = Files.createDirectories(root.resolve("module/governance"));
        assertEquals(List.of("module/governance"), CanonicalFiles.outsideOwners(root, java.util.regex.Pattern.compile("module.*"),
                Set.of("module-owner"), Set.of("target"), Set.of("governance")));
        Files.delete(old);
        assertTrue(CanonicalFiles.outsideOwners(root, java.util.regex.Pattern.compile("module.*"), Set.of("module-owner"), Set.of("target"), Set.of("governance")).isEmpty());
        var entries = List.of(new CohortRules.Capture("old", "2026-01-01T00:00:00Z", true),
                new CohortRules.Capture("new", "2026-01-02T00:00:00Z", true));
        assertEquals(List.of("new"), CohortRules.retain(entries, 1, java.util.regex.Pattern.compile("[a-z]+")));
        assertThrows(IllegalArgumentException.class, () -> CohortRules.retain(List.of(new CohortRules.Capture("failed", "2026-01-03T00:00:00Z", false)),
                1, java.util.regex.Pattern.compile("[a-z]+")));
        var format = java.time.format.DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss").withResolverStyle(java.time.format.ResolverStyle.STRICT);
        var pattern = java.util.regex.Pattern.compile("[0-9]{8}-[0-9]{6}-[a-z]+" );
        assertTrue(CohortRules.validDatedIdentifier("20260101-120000-owned", pattern, format, 15));
        assertFalse(CohortRules.validDatedIdentifier("20261301-240000-owned", pattern, format, 15));
    }

    private static GitPinnedFiles.Policy policy(GitPinnedFiles.Mode mode, int blobBytes) {
        return new GitPinnedFiles.Policy(mode, 8, blobBytes, Duration.ofSeconds(15));
    }

    private String commit() throws Exception {
        return commit(root);
    }

    private String commit(Path directory) throws Exception {
        git(directory, "init", "-q"); git(directory, "add", ".");
        git(directory, "-c", "user.name=Governance Fixture", "-c", "user.email=fixture@example.invalid", "-c", "commit.gpgsign=false", "commit", "-qm", "Pin fixture");
        return git(directory, "rev-parse", "HEAD").strip();
    }

    private String git(Path directory, String... args) throws Exception {
        var command = new ArrayList<String>(); command.add("git"); command.addAll(List.of(args));
        var process = new ProcessBuilder(command).directory(directory.toFile()).redirectErrorStream(true).start();
        try (var output = process.getInputStream(); var input = process.getOutputStream(); var errors = process.getErrorStream()) {
            String text = new String(output.readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.waitFor(), text); return text;
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
                assertTrue(process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS), "Owned fixture Git process must terminate before temporary-root cleanup");
            }
        }
    }

    private static List<String> javaCommand(Class<?> main) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        return List.of(Path.of(System.getProperty("java.home"), "bin", executable).toString(), "-cp",
                Path.of(EvidenceChecksTest.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                        + java.io.File.pathSeparator + System.getProperty("java.class.path"), main.getName());
    }

    public static final class LauncherFixture {
        public static void main(String[] args) throws Exception {
            if (args.length > 0) {
                try (var stdout = new java.io.FileOutputStream(java.io.FileDescriptor.out)) {
                    stdout.write("native-progress".getBytes(StandardCharsets.UTF_8));
                }
            }
            new ProcessBuilder(javaCommand(ChildFixture.class)).directory(Path.of("").toAbsolutePath().toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            if (System.in.read() < 0) throw new IllegalStateException("Missing explicit launcher-exit signal");
        }
    }

    public static final class ChildFixture {
        public static void main(String[] args) throws Exception {
            Files.createFile(Path.of("signals", Long.toString(ProcessHandle.current().pid())));
            new java.util.concurrent.CountDownLatch(1).await();
        }
    }
}
