package atf.governance.evidence;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** One bounded Git protocol reader; current-file freshness remains a separate CanonicalFiles check. */
public final class GitPinnedFiles {
    public enum Mode { CURRENT, HISTORICAL }
    public enum Kind { INVALID_BASELINE, INVALID_INPUT, MISSING_BLOB, DIFFERENT_BYTES, READER_FAILED }
    public record Finding(Kind kind, String path) { }
    public record Policy(Mode mode, int maximumEntries, int maximumBlobBytes, Duration timeout) {
        public Policy {
            if (mode == null || maximumEntries < 1 || maximumBlobBytes < 1 || timeout == null
                    || timeout.isNegative() || timeout.isZero() || timeout.toMillis() < 1)
                throw new IllegalArgumentException("GOV-GIT-POLICY: explicit positive bounds and mode are required");
        }
    }

    private GitPinnedFiles() { }

    public static List<Finding> verify(Path root, String commit, Map<String, String> inputs, Policy policy) throws IOException {
        Path base = root.toRealPath();
        var invalid = admission(base, commit, inputs, policy);
        if (!invalid.isEmpty()) return invalid;
        var process = new ProcessBuilder("git", "cat-file", "--batch").directory(base.toFile())
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        var executor = Executors.newSingleThreadExecutor(action -> {
            var thread = new Thread(action, "governance-git-pinned-files"); thread.setDaemon(true); return thread;
        });
        long deadline = System.nanoTime() + policy.timeout().toNanos();
        try {
            var future = executor.submit(() -> read(process, commit, inputs, policy.maximumBlobBytes()));
            var findings = new ArrayList<>(future.get(policy.timeout().toMillis(), TimeUnit.MILLISECONDS));
            long remaining = Math.max(0, deadline - System.nanoTime());
            if (!process.waitFor(remaining, TimeUnit.NANOSECONDS) || process.exitValue() != 0)
                findings.add(new Finding(Kind.READER_FAILED, "release.json"));
            return List.copyOf(findings);
        } catch (TimeoutException | ExecutionException invalidReader) {
            return List.of(new Finding(Kind.READER_FAILED, "release.json"));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return List.of(new Finding(Kind.READER_FAILED, "release.json"));
        } finally {
            closeOwnedProcess(process, executor);
        }
    }

    private static void closeOwnedProcess(Process process, ExecutorService executor) throws IOException {
        closeOwnedProcess(process, executor, process.descendants().toList());
    }

    static void closeOwnedProcess(Process process, ExecutorService executor, List<ProcessHandle> children) throws IOException {
        boolean interrupted = Thread.interrupted();
        var exits = children.stream().map(ProcessHandle::onExit).toList();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        executor.shutdownNow();
        try {
            // End the protocol before terminating its launcher: Git for Windows owns a native child.
            process.getOutputStream().close();
            process.waitFor(Math.min(TimeUnit.MILLISECONDS.toNanos(500),
                    Math.max(0, deadline - System.nanoTime())), TimeUnit.NANOSECONDS);
            children.reversed().forEach(child -> { if (child.isAlive()) child.destroyForcibly(); });
            if (process.isAlive()) process.destroyForcibly();
            if (!process.waitFor(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS))
                throw new IOException("GOV-GIT-CLEANUP: owned Git process did not terminate within the cleanup budget");
            // Await registered completion even after isAlive changes: Windows may still own the cwd handle.
            for (var exited : exits) exited.get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            if (!executor.awaitTermination(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS))
                throw new IOException("GOV-GIT-CLEANUP: owned protocol reader did not terminate within the cleanup budget");
        } catch (InterruptedException stopped) {
            interrupted = true;
            throw new IOException("GOV-GIT-CLEANUP: interrupted while terminating owned protocol resources", stopped);
        } catch (ExecutionException | TimeoutException stopped) {
            throw new IOException("GOV-GIT-CLEANUP: owned Git descendant did not terminate within the cleanup budget", stopped);
        } finally {
            IOException failure = null;
            for (var stream : List.<java.io.Closeable>of(process.getOutputStream(), process.getInputStream(), process.getErrorStream())) {
                try { stream.close(); }
                catch (IOException invalid) { if (failure == null) failure = invalid; else failure.addSuppressed(invalid); }
            }
            if (interrupted) Thread.currentThread().interrupt();
            if (failure != null) throw new IOException("GOV-GIT-CLEANUP: failed to close owned protocol streams", failure);
        }
    }

    private static List<Finding> admission(Path root, String commit, Map<String, String> inputs, Policy policy) {
        if (commit == null || !commit.matches("(?:[a-f0-9]{40}|[a-f0-9]{64})") || inputs.isEmpty()
                || inputs.size() > policy.maximumEntries()) return List.of(new Finding(Kind.INVALID_BASELINE, "release.json"));
        var findings = new ArrayList<Finding>();
        for (var entry : new TreeMap<>(inputs).entrySet()) {
            boolean valid = CanonicalFiles.validRelative(entry.getKey()) && entry.getValue() != null
                    && entry.getValue().matches("[a-f0-9]{64}");
            if (valid && policy.mode() == Mode.CURRENT) {
                try { CanonicalFiles.resolve(root, entry.getKey()); }
                catch (IOException | java.nio.file.InvalidPathException invalid) { valid = false; }
            }
            if (!valid) findings.add(new Finding(Kind.INVALID_INPUT, entry.getKey()));
        }
        return List.copyOf(findings);
    }

    private static List<Finding> read(Process process, String commit, Map<String, String> inputs, int maximum) throws Exception {
        var findings = new ArrayList<Finding>();
        try (var requests = process.getOutputStream(); var output = new BufferedInputStream(process.getInputStream())) {
            for (var entry : new TreeMap<>(inputs).entrySet()) {
                requests.write((commit + ':' + entry.getKey() + '\n').getBytes(StandardCharsets.UTF_8)); requests.flush();
                String header = header(output);
                if (header.endsWith(" missing")) { findings.add(new Finding(Kind.MISSING_BLOB, entry.getKey())); continue; }
                String[] parts = header.split(" ");
                if (parts.length != 3 || !parts[1].equals("blob")) throw new IOException("GOV-GIT-PROTOCOL: expected a blob");
                long length = Long.parseLong(parts[2]);
                if (length < 0 || length > maximum) throw new IOException("GOV-GIT-BOUND: pinned blob exceeds its declared budget");
                byte[] bytes = output.readNBytes((int)length);
                if (bytes.length != length || output.read() != '\n') throw new IOException("GOV-GIT-PROTOCOL: incomplete blob");
                String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                if (!digest.equals(entry.getValue())) findings.add(new Finding(Kind.DIFFERENT_BYTES, entry.getKey()));
            }
        }
        return List.copyOf(findings);
    }

    private static String header(BufferedInputStream output) throws IOException {
        var header = new StringBuilder();
        int next;
        while ((next = output.read()) != -1 && next != '\n') {
            if (header.length() >= 512) throw new IOException("GOV-GIT-PROTOCOL: oversized header");
            header.append((char)next);
        }
        if (next != '\n') throw new IOException("GOV-GIT-PROTOCOL: missing header");
        return header.toString();
    }
}
