import atf.governance.ProjectScope;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceParser;
import atf.governance.ownership.LegacyImplementationRules;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryType;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/** Run each mode in a fresh JVM against the same explicit project-relative inventory. */
public final class SourceAnalysisBenchmark {
    public static void main(String[] args) throws Exception {
        if (args.length != 3 || !List.of("per-file", "batch").contains(args[0])) {
            throw new IllegalArgumentException("Usage: SourceAnalysisBenchmark <per-file|batch> <project> <inventory.txt>");
        }
        Path root = Path.of(args[1]).toAbsolutePath().normalize();
        List<String> names = Files.readAllLines(Path.of(args[2])).stream().filter(s -> !s.isBlank()).toList();
        var scope = ProjectScope.required(root, names);
        var facts = new ArrayList<String>();
        var findings = new ArrayList<String>();
        var policy = LegacyImplementationRules.Profile.consumer(List.of());
        int tasks = 0;
        long start = System.nanoTime();
        if (args[0].equals("batch")) {
            try (var context = JavaSourceContext.analyze(root, scope.files())) {
                tasks = context.taskCount();
                for (var source : context.sources()) {
                    collect(source.relativePath(), source.text(), source.facts(), policy, facts, findings);
                }
            }
        } else {
            for (Path file : scope.files()) {
                String text = Files.readString(file);
                try (var parser = new JavaSourceParser()) {
                    var unit = parser.parseSources(Map.of(file, text)).getFirst();
                    collect(root.relativize(file), text, JavaSourceFacts.fromParsed(text, unit, parser.positions()),
                            policy, facts, findings);
                    tasks += parser.taskCount();
                }
            }
        }
        long elapsed = System.nanoTime() - start;
        long peakSum = ManagementFactory.getMemoryPoolMXBeans().stream()
                .filter(p -> p.getType() == MemoryType.HEAP).mapToLong(p -> Math.max(0, p.getPeakUsage().getUsed())).sum();
        System.out.printf(java.util.Locale.ROOT,
                "{\"mode\":\"%s\",\"files\":%d,\"parserTasks\":%d,\"elapsedNanos\":%d,"
                        + "\"heapPoolPeakSumBytes\":%d,\"factsSha256\":\"%s\",\"findingsSha256\":\"%s\"}%n",
                args[0], scope.files().size(), tasks, elapsed, peakSum, digest(facts), digest(findings));
    }

    private static void collect(Path file, String text, JavaSourceFacts value, LegacyImplementationRules.Profile policy,
                                List<String> facts, List<String> findings) {
        String path = file.toString().replace('\\', '/');
        facts.add(path + "\0" + value.packageName() + "\0" + value.importFacts() + "\0" + value.codeOnly()
                + "\0" + value.declarations() + "\0" + value.literalMasked() + "\0" + value.references());
        for (var finding : LegacyImplementationRules.inspect(file, text, value, policy)) {
            findings.add(path + "\0" + finding.code() + "\0" + finding.line() + "\0" + finding.observed());
        }
    }

    private static String digest(List<String> values) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        for (String value : values.stream().sorted().toList()) {
            digest.update(value.getBytes(StandardCharsets.UTF_8)); digest.update((byte) '\n');
        }
        return HexFormat.of().formatHex(digest.digest());
    }
}
