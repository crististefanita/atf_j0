package atf.governance.changes;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Runs the native-runner commands against streams supplied by the caller. */
public final class TestChangeCli {
    private TestChangeCli() { }

    public static int run(String[] args, PrintStream output, PrintStream errors) {
        try {
            if (args.length == 1 && args[0].equals("node-reporter")) {
                try (var source = TestChangeCli.class.getResourceAsStream("node-proof-reporter.mjs")) {
                    if (source == null) throw new IOException("TEST-PROOF-NODE: restore the published reporter resource");
                    source.transferTo(output);
                }
            } else {
                output.println(execute(args));
            }
            return 0;
        } catch (IOException | IllegalArgumentException | IllegalStateException rejected) {
            errors.println(rejected.getMessage());
            return 1;
        }
    }

    static String execute(String[] args) throws IOException {
        int count = args.length == 0 ? 0 : switch (args[0]) {
            case "check", "preflight" -> 7;
            case "prepare" -> 9;
            case "record" -> 11;
            default -> 0;
        };
        if (count == 0 || args.length != count)
            throw new IllegalArgumentException("TEST-CHANGE-CLI: use preflight|check|prepare|record <root> <baseRef> <feedback> "
                    + "<baseline> <roots-file> <archive-or-> [<control-id> <scope> [<passing> <rejected>]]");
        Path root = Path.of(args[1]).toRealPath();
        String base = args[2];
        if (!base.matches("[a-f0-9]{40}|[a-f0-9]{64}"))
            throw new IllegalArgumentException("TEST-CHANGE-BASE: name the immutable review-base commit");
        var profile = readRoots(root, Path.of(args[5]));
        var roots = profile.stream().filter(row -> !row.startsWith("!") && !row.startsWith("~")).toList();
        var pointers = profile.stream().filter(row -> row.startsWith("!")).map(row -> row.substring(1)).toList();
        var ignoredOutputs = profile.stream().filter(row -> row.startsWith("~")).map(row -> row.substring(1)).toList();
        Path archive = args[6].equals("-") ? null : Path.of(args[6]);
        var result = TestChangeGate.evaluate(root, base, Path.of(args[3]), Path.of(args[4]),
                roots, LocalDate.now(Clock.systemUTC()), archive, pointers, ignoredOutputs);
        if (!result.accepted()) throw new IOException(String.join("\n", result.violations()));
        if (args[0].equals("check")) return "TEST-CHANGE-ACCEPTED";
        if (args[0].equals("preflight")) {
            TestChangePreflight.validate(root, result);
            return "TEST-CHANGE-PREFLIGHT-ACCEPTED";
        }
        var control = result.controls().stream().filter(row -> row.id().equals(args[7])).findFirst()
                .orElseThrow(() -> new IOException("TEST-PROOF-CONTROL: expected a control applied to a changed path"));
        Path scope = Path.of(args[8]);
        if (args[0].equals("prepare")) return TestChangeReceipts.prepare(root, result, control, scope);
        if (archive == null) throw new IOException("TEST-PROOF-REQUIRED: supply an external archive directory");
        return TestChangeReceipts.record(root, result, control, scope, archive, Path.of(args[9]), Path.of(args[10]));
    }

    private static List<String> readRoots(Path root, Path requested) throws IOException {
        Path file = root.resolve(requested).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file) || !file.toRealPath().equals(file))
            throw new IOException("TEST-CHANGE-PROFILE: use an owned, canonical repository profile file");
        return Files.readAllLines(file).stream().map(String::strip)
                .filter(row -> !row.isEmpty() && !row.startsWith("#")).toList();
    }
}
