package atf.governance.reports;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Properties;

/** Records or rechecks a portable dossier after the runner has collected native files. */
public final class SelectionEvidenceCli {
    private SelectionEvidenceCli() { }

    public static int run(String[] args, PrintStream summary) throws IOException {
        if (args.length != 2 || !List.of("record", "verify").contains(args[0]))
            throw new IllegalArgumentException("Usage: SelectionEvidenceCli record|verify <dossier>");
        Path root = Path.of(args[1]).toRealPath();
        Properties plan = read(root.resolve("selection.properties"));
        var selection = new SelectionEvidence.Selection(plan.getProperty("runId"), plan.getProperty("source"),
                plan.getProperty("module"), plan.getProperty("selector"), Integer.parseInt(Files.readString(root.resolve("exit-code.txt")).strip()));
        var receipt = SelectionEvidence.bind(root, selection, "launch.log", inventory(root, "junit"), inventory(root, "extent"));
        Properties observed = fields(receipt);
        Path output = root.resolve("execution.properties");
        if (args[0].equals("record")) {
            try (var writer = Files.newBufferedWriter(output, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                observed.store(writer, "ATF selection evidence schema 1");
            }
        } else if (!observed.equals(read(output))) {
            throw new IOException("GOV-EVIDENCE-DRIFT: artifact bytes or execution identity differ from the receipt");
        }
        summary.printf("%s %s (%d JUnit invocations, %d Extent files)%n",
                observed.getProperty("status"), selection.runId(), receipt.invocations().size(), receipt.extent().size());
        return receipt.passed() ? 0 : 2;
    }

    private static List<String> inventory(Path root, String folder) throws IOException {
        Path directory = root.resolve(folder);
        if (!directory.toRealPath().equals(directory)) throw new IOException("GOV-EVIDENCE-PATH: " + folder);
        try (var files = Files.list(directory)) {
            return files.map(file -> folder + "/" + file.getFileName()).sorted().toList();
        }
    }

    private static Properties read(Path path) throws IOException {
        var result = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            result.load(reader);
        }
        return result;
    }

    private static Properties fields(SelectionEvidence.Receipt receipt) {
        var result = new Properties();
        var selection = receipt.selection();
        result.setProperty("schemaVersion", "1");
        result.setProperty("runId", selection.runId());
        result.setProperty("source", selection.source());
        result.setProperty("module", selection.module());
        result.setProperty("selector", selection.selector());
        result.setProperty("exitCode", Integer.toString(selection.exitCode()));
        result.setProperty("status", receipt.passed() ? "PASSED" : "NOT_QUALIFIED");
        put(result, "log", receipt.launchLog());
        putArtifacts(result, "junit", receipt.junit());
        putArtifacts(result, "extent", receipt.extent());
        for (int index = 0; index < receipt.invocations().size(); index++) {
            var invocation = receipt.invocations().get(index);
            result.setProperty("invocation." + index + ".identity", invocation.identity());
            result.setProperty("invocation." + index + ".outcome", invocation.outcome());
        }
        return result;
    }

    private static void putArtifacts(Properties target, String key, List<SelectionEvidence.Artifact> artifacts) {
        for (int index = 0; index < artifacts.size(); index++) put(target, key + "." + index, artifacts.get(index));
    }

    private static void put(Properties target, String key, SelectionEvidence.Artifact artifact) {
        target.setProperty(key + ".path", artifact.path());
        target.setProperty(key + ".bytes", Long.toString(artifact.bytes()));
        target.setProperty(key + ".sha256", artifact.sha256());
    }
}
