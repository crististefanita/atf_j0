package atf.governance.publication;

import atf.governance.LibraryIdentity;
import atf.governance.ProjectScope;
import atf.governance.maven.MavenProject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.jar.JarFile;

/** Shared physical publication verifier. JSON schema and the consumer's accepted coordinate remain local. */
public final class PublishedLibrary {
    public record SourceInput(String path, String sha256) {
        public SourceInput { Objects.requireNonNull(path); Objects.requireNonNull(sha256); }
    }
    public record Qualification(int tests, int failures, int errors, int skipped) { }
    public record Pair(String coordinate, String jar, String pom, String jarSha256, String pomSha256) { }
    public record PairIdentity(Path jar, Path pom, String coordinate) { }
    public record Descriptor(String coordinate, String jar, String pom, String jarSha256, String pomSha256,
                             boolean sourceIncluded, String producerSourceInputsSha256,
                             List<SourceInput> producerInputFiles, Qualification nativeQualification) {
        public Descriptor {
            Objects.requireNonNull(coordinate); Objects.requireNonNull(jar); Objects.requireNonNull(pom);
            Objects.requireNonNull(jarSha256); Objects.requireNonNull(pomSha256); Objects.requireNonNull(producerSourceInputsSha256);
            producerInputFiles = List.copyOf(producerInputFiles); Objects.requireNonNull(nativeQualification);
        }
    }
    public record RecordIdentity(Path jar, Path pom, String coordinate, String producerInputsSha256, int nativeTests) { }

    public static RecordIdentity verify(Path root, Descriptor descriptor, LibraryIdentity loaded) throws Exception {
        if (descriptor.sourceIncluded()) fail("sourceIncluded must be false; publish only the binary JAR and standalone POM");
        var pair = verifyPair(root, new Pair(descriptor.coordinate(), descriptor.jar(), descriptor.pom(), descriptor.jarSha256(), descriptor.pomSha256()), loaded);
        String inputs = inputDigest(descriptor.producerInputFiles());
        if (!inputs.equals(descriptor.producerSourceInputsSha256()))
            fail("producer input digest differs from its ordered manifest; restore the source-bound qualification receipt");
        var proof = descriptor.nativeQualification();
        if (proof.tests() <= 0 || proof.failures() != 0 || proof.errors() != 0 || proof.skipped() != 0)
            fail("native qualification must contain a nonempty pass with zero failures, errors and skips");
        return new RecordIdentity(pair.jar(), pair.pom(), descriptor.coordinate(), inputs, proof.tests());
    }

    /** A historical dependency pin proves physical identity, without claiming a fresh source qualification. */
    public static PairIdentity verifyPair(Path root, Pair descriptor, LibraryIdentity loaded) throws Exception {
        var files = ProjectScope.required(root, List.of(descriptor.jar(), descriptor.pom())).files();
        Path jar = files.getFirst(), pom = files.get(1);
        for (String hash : List.of(descriptor.jarSha256(), descriptor.pomSha256()))
            if (!hash.matches("[0-9a-f]{64}")) fail("SHA-256 values must use 64 lowercase hexadecimal characters");
        if (!sha256(jar).equals(descriptor.jarSha256()) || !sha256(pom).equals(descriptor.pomSha256()))
            fail("physical JAR/POM bytes differ from provenance; restore the selected pair or requalify its publication");
        if (!loaded.archive() || !Files.isRegularFile(loaded.location()) || !sha256(loaded.location()).equals(descriptor.jarSha256())
                || !loaded.sha256().equals(descriptor.jarSha256()))
            fail("loaded classes do not match the selected archive; remove shadow source/cache and bootstrap the pinned pair");
        String[] coordinate = descriptor.coordinate().split(":", -1);
        if (coordinate.length != 3 || java.util.Arrays.stream(coordinate).anyMatch(value -> !value.matches("[A-Za-z0-9_.-]+")))
            fail("literal groupId:artifactId:version coordinate required");
        var model = MavenProject.read(pom);
        if (!descriptor.coordinate().equals(model.groupId() + ":" + model.artifactId() + ":" + model.version()))
            fail("standalone POM coordinate differs from the accepted descriptor");
        if (Files.size(pom) > 2_097_152) fail("standalone POM exceeds the bounded publication metadata size");
        try (var archive = new JarFile(jar.toFile())) {
            String embeddedPath = "META-INF/maven/" + coordinate[0] + "/" + coordinate[1] + "/pom.xml";
            var embedded = archive.getJarEntry(embeddedPath);
            if (embedded == null) fail("embedded Maven POM missing; rebuild with the standard binary publication contract");
            try (var input = archive.getInputStream(embedded)) {
                if (!java.util.Arrays.equals(Files.readAllBytes(pom), input.readNBytes(2_097_153)))
                    fail("embedded and standalone POM bytes differ; publish the exact producer POM beside its JAR");
            }
            var entries = archive.entries(); boolean classes = false;
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.endsWith(".java") || name.startsWith("src/")) fail("source included in binary archive: " + name);
                if (name.endsWith(".class")) classes = true;
            }
            if (!classes) fail("binary archive contains no executable classes");
        }
        return new PairIdentity(jar, pom, descriptor.coordinate());
    }

    public static String inputDigest(List<SourceInput> inputs) throws Exception {
        if (inputs.isEmpty()) fail("producer input inventory is empty");
        String previous = ""; var receipt = new StringBuilder(); boolean main = false, test = false;
        for (var input : inputs) {
            String path = input.path();
            if (path.isBlank() || path.startsWith("/") || path.contains("\\") || path.contains(":")
                    || java.util.Arrays.stream(path.split("/", -1)).anyMatch(part -> part.isBlank() || part.equals(".") || part.equals(".."))
                    || previous.compareTo(path) >= 0 || !input.sha256().matches("[0-9a-f]{64}"))
                fail("producer inventory must have sorted unique portable paths and SHA-256 values: " + path);
            main |= path.startsWith("src/main/"); test |= path.startsWith("src/test/");
            receipt.append(path).append('\0').append(input.sha256()).append('\n'); previous = path;
        }
        if (!main || !test) fail("producer inventory must identify both implementation and native tests");
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(receipt.toString().getBytes(StandardCharsets.UTF_8)));
    }

    private static String sha256(Path file) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        try (var input = new DigestInputStream(Files.newInputStream(file), digest)) { input.transferTo(java.io.OutputStream.nullOutputStream()); }
        return HexFormat.of().formatHex(digest.digest());
    }
    private static void fail(String message) { throw new IllegalArgumentException("GOV-PUBLICATION: " + message); }
    private PublishedLibrary() { }
}
