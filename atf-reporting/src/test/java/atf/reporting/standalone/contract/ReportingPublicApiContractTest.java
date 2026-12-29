package atf.reporting.standalone.contract;

import atf.reporting.contract.AtfReportCapability;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class ReportingPublicApiContractTest {
    private static final String MANIFEST = "/META-INF/atf/reporting-api-v1.txt";
    private static final Set<String> STABILITY = Set.of("api", "extension", "model", "bridge", "added");

    @Test
    void declaredBinarySymbolsArePublicAndPresent() throws Exception {
        List<String> contract = readContract();
        int count = verify(contract, getClass().getClassLoader(), false);
        assertTrue(count > 0);
    }

    /** Standalone guard used on the released pair, the candidate and the controlled JAR changes. */
    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            throw new IllegalArgumentException("Expected the previous JAR, candidate JAR and witness file");
        }
        var expected = readContract();
        try (var previous = artifactLoader(args[0]); var candidate = artifactLoader(args[1]);
             var previousManifest = previous.getResourceAsStream(MANIFEST.substring(1));
             var candidateManifest = candidate.getResourceAsStream(MANIFEST.substring(1))) {
            var baseline = previousManifest == null ? expected : parseContract(previousManifest);
            boolean predatesContract = previousManifest == null;
            int baselineCount = verify(baseline, previous, predatesContract);
            int retainedCount = verify(baseline, candidate, predatesContract);
            int candidateCount = verify(expected, candidate, false);
            if (candidateManifest == null || !parseContract(candidateManifest).equals(expected)) {
                throw new IllegalStateException("REPORTING_API_MANIFEST_MISMATCH");
            }
            String witness = "REPORTING_API_OK previous=%d retained=%d candidate=%d%n"
                    .formatted(baselineCount, retainedCount, candidateCount);
            Files.writeString(Path.of(args[2]), witness, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        }
    }

    private static URLClassLoader artifactLoader(String jar) throws IOException {
        return new URLClassLoader(new URL[] {Path.of(jar).toRealPath().toUri().toURL()}, ClassLoader.getPlatformClassLoader());
    }

    static Set<AtfReportCapability> capabilities(String scope) throws IOException {
        String prefix = "capabilities " + scope + " ";
        String value = readContract().stream().filter(line -> line.startsWith(prefix)).findFirst().orElseThrow().substring(prefix.length());
        return Arrays.stream(value.split(",")).map(AtfReportCapability::valueOf).collect(Collectors.toUnmodifiableSet());
    }

    private static List<String> readContract() throws IOException {
        try (var stream = Objects.requireNonNull(ReportingPublicApiContractTest.class.getResourceAsStream(MANIFEST), MANIFEST)) {
            return parseContract(stream);
        }
    }

    private static List<String> parseContract(InputStream stream) throws IOException {
        var lines = new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines()
                .filter(line -> !line.isBlank() && !line.startsWith("#")).toList();
        if (lines.isEmpty() || !lines.getFirst().equals("reporting-api 1")) {
            throw new IllegalStateException("Unsupported Reporting API contract version");
        }
        return lines.subList(1, lines.size());
    }

    private static int verify(List<String> lines, ClassLoader loader, boolean previous) {
        var seen = new HashSet<String>();
        var groups = new HashSet<String>();
        var missing = new ArrayList<String>();
        var lookup = MethodHandles.publicLookup();
        int checked = 0;
        for (String line : lines) {
            var entry = line.split(" ");
            if (entry.length == 3 && entry[0].equals("capabilities") && groups.add(entry[1])) continue;
            if (entry.length != 4 || !STABILITY.contains(entry[0]) || !seen.add(String.join(" ", entry[1], entry[2], entry[3]))) {
                throw new IllegalStateException("Invalid or duplicate Reporting API contract entry: " + line);
            }
            if (previous && entry[0].equals("added")) continue;
            checked++;
            try {
                var owner = Class.forName(entry[1], false, loader);
                var signature = entry[3];
                String member = entry[2];
                if (member.startsWith("field:")) {
                    Class<?> type = MethodType.fromMethodDescriptorString("()" + signature, loader).returnType();
                    lookup.findStaticGetter(owner, member.substring("field:".length()), type);
                } else {
                    var type = MethodType.fromMethodDescriptorString(signature, loader);
                    if (member.equals("<init>")) lookup.findConstructor(owner, type);
                    else if (member.startsWith("static:")) lookup.findStatic(owner, member.substring("static:".length()), type);
                    else lookup.findVirtual(owner, member, type);
                }
            } catch (ReflectiveOperationException | LinkageError failure) {
                missing.add(line + " (" + failure.getClass().getSimpleName() + ")");
            }
        }
        if (!missing.isEmpty()) throw new IllegalStateException("REPORTING_API_MISSING " + String.join("\n", missing));
        if (!groups.equals(Set.of("phase", "request", "validation"))) {
            throw new IllegalStateException("Incomplete Reporting capability groups: " + groups);
        }
        return checked;
    }
}
