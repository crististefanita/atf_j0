package atf.governance.changes;

import atf.governance.evidence.CanonicalFiles;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

final class TestChangeReceipts {
    private static final long MAX_REPORT_BYTES = 16L * 1024 * 1024;
    private static final long MAX_RECEIPT_BYTES = 64L * 1024 * 1024;
    private static final int MAX_REPORTS = 128;

    private TestChangeReceipts() { }

    static String prepare(Path root, TestChangeGate.Result source, TestChangeControl control, Path output)
            throws IOException {
        requireAccepted(source, control);
        NativeChangeReports.selection(control.proof());
        Path target = outside(root, output);
        var scope = bindings(source, control);
        scope.put("nonce", UUID.randomUUID().toString());
        byte[] bytes = encode(scope);
        Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
        return GitChangeSnapshot.digest(bytes);
    }

    static String record(Path root, TestChangeGate.Result source, TestChangeControl control,
            Path scopeFile, Path archive, Path passing, Path rejected) throws IOException {
        requireAccepted(source, control);
        byte[] scope = bounded(outside(root, scopeFile), 4096);
        validateScope(scope, source, control, true);
        String stamp = GitChangeSnapshot.digest(scope);
        var selection = NativeChangeReports.selection(control.proof());
        var positives = originalReports(passing, selection.runner());
        var negatives = originalReports(rejected, selection.runner());
        if (positives.size() + negatives.size() > MAX_REPORTS
                || java.util.stream.Stream.concat(positives.stream(), negatives.stream())
                        .mapToLong(report -> report.length).sum() > MAX_RECEIPT_BYTES)
            throw new IOException("TEST-PROOF-REPORT: native evidence exceeds its receipt bound");
        NativeChangeReports.validate(selection, positives, negatives, stamp, source.base(),
                source.changedPaths().stream().filter(control.paths()::contains).toList());
        Path archiveRoot = outside(root, archive);
        Files.createDirectories(archiveRoot);
        if (!archiveRoot.toRealPath().equals(archiveRoot))
            throw new IOException("TEST-PROOF-PATH: keep the archive at its declared location");
        Path pending = Files.createTempDirectory(archiveRoot, ".pending-");
        try {
            var manifest = new TreeMap<String, String>();
            manifest.put("schema", "1");
            manifest.put("scope", stamp);
            String suffix = selection.runner() == NativeChangeReports.Runner.SUREFIRE ? "xml" : "trx";
            copyReports(pending, "passing", suffix, positives, manifest);
            copyReports(pending, "rejected", suffix, negatives, manifest);
            byte[] receipt = encode(manifest);
            String digest = GitChangeSnapshot.digest(receipt);
            Files.write(pending.resolve("scope.properties"), scope);
            Files.write(pending.resolve("receipt.properties"), receipt);
            Path destination = archiveRoot.resolve(digest);
            try {
                Files.move(pending, destination);
            } catch (java.nio.file.FileAlreadyExistsException recorded) {
                verifyArchive(root, destination, digest, source, control);
            }
            return digest;
        } finally {
            if (Files.exists(pending)) {
                try (var files = Files.walk(pending)) {
                    for (Path file : files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
                }
            }
        }
    }

    static void verify(Path root, Path archive, TestChangeGate.Result source, TestChangeControl control)
            throws IOException {
        if (archive == null || control.evidenceSha256() == null)
            throw new IOException("TEST-PROOF-REQUIRED " + control.id() + ": provide a run receipt SHA-256 and its external archive");
        Path directory = outside(root, archive).resolve(control.evidenceSha256());
        verifyArchive(root, directory, control.evidenceSha256(), source, control);
    }

    private static void verifyArchive(Path root, Path directory, String digest, TestChangeGate.Result source,
            TestChangeControl control) throws IOException {
        byte[] receipt = owned(directory, "receipt.properties", 32768);
        if (!digest.equals(GitChangeSnapshot.digest(receipt)))
            throw new IOException("TEST-PROOF-RECEIPT: restore the original receipt " + digest);
        Map<String, String> manifest = decode(receipt);
        byte[] scope = owned(directory, "scope.properties", 4096);
        String stamp = GitChangeSnapshot.digest(scope);
        if (!"1".equals(manifest.get("schema")) || !stamp.equals(manifest.get("scope")))
            throw new IOException("TEST-PROOF-SCOPE: preserve the exact prepared scope");
        String capturedHead = validateScope(scope, source, control, false);
        try {
            GitChangeSnapshot.requireAncestor(root, capturedHead, source.head());
        } catch (IOException foreign) {
            throw new IOException("TEST-PROOF-SOURCE " + control.id() + ": archived head is not in this checkout's reviewed history", foreign);
        }
        var selection = NativeChangeReports.selection(control.proof());
        String suffix = selection.runner() == NativeChangeReports.Runner.SUREFIRE ? "xml" : "trx";
        var positives = new ArrayList<byte[]>();
        var negatives = new ArrayList<byte[]>();
        long total = 0;
        for (var entry : manifest.entrySet()) {
            String name = entry.getKey();
            if (name.equals("schema") || name.equals("scope")) continue;
            if (!name.matches("(passing|rejected)-[0-9]{4}\\." + suffix)
                    || positives.size() + negatives.size() >= MAX_REPORTS)
                throw new IOException("TEST-PROOF-RECEIPT: restore canonical native report membership");
            byte[] bytes = owned(directory, name, MAX_REPORT_BYTES);
            if (!entry.getValue().equals(GitChangeSnapshot.digest(bytes)))
                throw new IOException("TEST-PROOF-REPORT: restore the original native report " + name);
            total += bytes.length;
            if (total > MAX_RECEIPT_BYTES) throw new IOException("TEST-PROOF-REPORT: native evidence exceeds its receipt bound");
            (name.startsWith("passing-") ? positives : negatives).add(bytes);
        }
        try (var files = Files.list(directory)) {
            if (files.count() != positives.size() + negatives.size() + 2)
                throw new IOException("TEST-PROOF-RECEIPT: keep only manifested files in the native receipt");
        }
        NativeChangeReports.validate(selection, positives, negatives, stamp, source.base(),
                source.changedPaths().stream().filter(control.paths()::contains).toList());
    }

    private static void copyReports(Path destination, String group, String suffix, List<byte[]> reports,
            Map<String, String> manifest) throws IOException {
        for (int i = 0; i < reports.size(); i++) {
            String name = String.format(Locale.ROOT, "%s-%04d.%s", group, i + 1, suffix);
            byte[] bytes = reports.get(i);
            Files.write(destination.resolve(name), bytes);
            manifest.put(name, GitChangeSnapshot.digest(bytes));
        }
    }

    private static List<byte[]> originalReports(Path source, NativeChangeReports.Runner runner) throws IOException {
        List<Path> paths;
        if (Files.isRegularFile(source)) {
            paths = List.of(source);
        } else {
            try (var files = Files.walk(source)) {
                paths = files.filter(Files::isRegularFile).filter(path -> {
                    String name = path.getFileName().toString();
                    return runner == NativeChangeReports.Runner.TRX ? name.endsWith(".trx")
                            : name.startsWith("TEST-") && name.endsWith(".xml");
                }).sorted().limit(MAX_REPORTS + 1L).toList();
            }
        }
        var result = new ArrayList<byte[]>();
        long size = 0;
        if (paths.size() > MAX_REPORTS) throw new IOException("TEST-PROOF-REPORT: use the bounded selected report directory");
        for (Path file : paths) {
            var bytes = bounded(file, MAX_REPORT_BYTES);
            size += bytes.length;
            if (size > MAX_RECEIPT_BYTES) throw new IOException("TEST-PROOF-REPORT: use the bounded selected report directory");
            result.add(bytes);
        }
        return result;
    }

    private static void requireAccepted(TestChangeGate.Result source, TestChangeControl control) throws IOException {
        if (!source.accepted() || !source.controls().contains(control) || !control.status().equals("ACTIVE"))
            throw new IOException("TEST-PROOF-CONTROL: qualify the accepted ACTIVE control at the exact review base");
    }

    private static TreeMap<String, String> bindings(TestChangeGate.Result source, TestChangeControl control) {
        var scope = new TreeMap<String, String>();
        scope.put("schema", "1");
        scope.put("base", source.base());
        scope.put("head", source.head());
        scope.put("tree", source.tree());
        scope.put("diffSha256", source.diffSha256());
        scope.put("repositorySha256", source.repositorySha256());
        scope.put("controlId", control.id());
        scope.put("fingerprint", controlFingerprint(control));
        return scope;
    }

    private static String controlFingerprint(TestChangeControl control) {
        var parts = new ArrayList<>(List.of(control.id(), control.base(), control.expires().toString(),
                control.reason(), control.proof(), Boolean.toString(control.allowDelete())));
        parts.addAll(control.paths().stream().sorted().toList());
        return GitChangeSnapshot.digest(parts.stream().map(part -> part.length() + ":" + part)
                .collect(java.util.stream.Collectors.joining()));
    }

    private static String validateScope(byte[] bytes, TestChangeGate.Result source, TestChangeControl control,
            boolean exactHead) throws IOException {
        var expected = bindings(source, control);
        var recorded = decode(bytes);
        String nonce = recorded.remove("nonce");
        String head = recorded.get("head");
        if (nonce == null || !nonce.matches("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                || head == null || !head.matches("[a-f0-9]{40}|[a-f0-9]{64}"))
            throw new IOException("TEST-PROOF-SCOPE: preserve the prepared head and run nonce");
        if (!exactHead) expected.put("head", head);
        if (!expected.equals(recorded))
            throw new IOException("TEST-PROOF-SOURCE " + control.id()
                    + ": rerun native qualification for this repository, immutable base, proposed tree, diff and scope");
        return head;
    }

    private static byte[] encode(Map<String, String> values) {
        return values.entrySet().stream().map(row -> row.getKey() + "=" + row.getValue() + "\n")
                .collect(java.util.stream.Collectors.joining()).getBytes(StandardCharsets.UTF_8);
    }

    private static Map<String, String> decode(byte[] bytes) throws IOException {
        var result = new TreeMap<String, String>();
        for (String line : new String(bytes, StandardCharsets.UTF_8).lines().toList()) {
            int delimiter = line.indexOf('=');
            if (delimiter <= 0 || delimiter == line.length() - 1
                    || result.putIfAbsent(line.substring(0, delimiter), line.substring(delimiter + 1)) != null)
                throw new IOException("TEST-PROOF-SCHEMA: restore original scope and receipt fields");
        }
        if (!Arrays.equals(bytes, encode(result)))
            throw new IOException("TEST-PROOF-SCHEMA: preserve canonical receipt encoding");
        return result;
    }

    private static Path outside(Path root, Path path) throws IOException {
        Path result = path.toAbsolutePath().normalize();
        Path ancestor = result;
        while (!Files.exists(ancestor)) ancestor = ancestor.getParent();
        if (result.startsWith(root.toRealPath()) || !ancestor.toRealPath().equals(ancestor))
            throw new IOException("TEST-PROOF-PATH: write scope and reports outside the checkout at their canonical paths");
        return result;
    }

    private static byte[] owned(Path directory, String relative, long limit) throws IOException {
        if (!Files.isDirectory(directory) || !directory.toRealPath().equals(directory))
            throw new IOException("TEST-PROOF-RECEIPT: supply the archived native receipt " + directory.getFileName());
        Path file = CanonicalFiles.resolve(directory, relative);
        if (!file.toRealPath().equals(file)) throw new IOException("TEST-PROOF-PATH: restore the owned native archive contents");
        return bounded(file, limit);
    }

    private static byte[] bounded(Path path, long limit) throws IOException {
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes((int) limit + 1);
            if (bytes.length == 0 || bytes.length > limit)
                throw new IOException("TEST-PROOF-REPORT: expected nonempty file within byte limit: " + path.getFileName());
            return bytes;
        }
    }
}
