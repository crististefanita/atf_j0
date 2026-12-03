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
    public enum Code { HASH_JAR, HASH_POM, COORDINATE, EMBEDDED_POM, LOADED_IDENTITY, LAYOUT, SCOPE, SOURCE_INPUTS, QUALIFICATION }

    public static final class PublicationException extends IllegalArgumentException {
        private final Code code;

        private PublicationException(Code code, String message) { super("GOV-PUBLICATION: " + message); this.code = code; }

        public Code code() { return code; }
    }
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
        return verify(root, descriptor, loaded, true);
    }

    /** Verifies physical producer evidence without claiming that the current JVM loaded its classes. */
    public static RecordIdentity verify(Path root, Descriptor descriptor) throws Exception {
        return verify(root, descriptor, null, false);
    }

    private static RecordIdentity verify(Path root, Descriptor descriptor, LibraryIdentity loaded, boolean checkLoaded) throws Exception {
        if (descriptor.sourceIncluded()) fail(Code.LAYOUT, "sourceIncluded must be false; publish only the binary JAR and standalone POM");
        var physical = new Pair(descriptor.coordinate(), descriptor.jar(), descriptor.pom(), descriptor.jarSha256(), descriptor.pomSha256());
        var pair = verifyPair(root, physical, loaded, checkLoaded);
        String inputs = inputDigest(descriptor.producerInputFiles());
        if (!inputs.equals(descriptor.producerSourceInputsSha256()))
            fail(Code.SOURCE_INPUTS, "producer input digest differs from its ordered manifest; restore the source-bound qualification receipt");
        var proof = descriptor.nativeQualification();
        if (proof.tests() <= 0 || proof.failures() != 0 || proof.errors() != 0 || proof.skipped() != 0)
            fail(Code.QUALIFICATION, "native qualification must contain a nonempty pass with zero failures, errors and skips");
        return new RecordIdentity(pair.jar(), pair.pom(), descriptor.coordinate(), inputs, proof.tests());
    }

    /** A historical dependency pin proves physical identity, without claiming a fresh source qualification. */
    public static PairIdentity verifyPair(Path root, Pair descriptor, LibraryIdentity loaded) throws Exception {
        return verifyPair(root, descriptor, loaded, true);
    }

    /** Inspects physical fixture pairs without claiming that the current JVM loaded their classes. */
    public static PairIdentity verifyPair(Path root, Pair descriptor) throws Exception {
        return verifyPair(root, descriptor, null, false);
    }

    private static PairIdentity verifyPair(Path root, Pair descriptor, LibraryIdentity loaded, boolean checkLoaded) throws Exception {
        List<Path> files;
        try { files = ProjectScope.required(root, List.of(descriptor.jar(), descriptor.pom())).files(); }
        catch (IOException invalid) { throw failure(Code.SCOPE, "required physical publication scope is invalid: " + invalid.getMessage(), invalid); }
        Path jar = files.getFirst(), pom = files.get(1);
        if (!descriptor.jarSha256().matches("[0-9a-f]{64}") || !sha256(jar).equals(descriptor.jarSha256()))
            fail(Code.HASH_JAR, "physical JAR bytes or their SHA-256 differ from provenance; restore the selected pair");
        if (!descriptor.pomSha256().matches("[0-9a-f]{64}") || !sha256(pom).equals(descriptor.pomSha256()))
            fail(Code.HASH_POM, "physical POM bytes or their SHA-256 differ from provenance; restore the selected pair");
        if (checkLoaded && (loaded == null || !loaded.archive() || !Files.isRegularFile(loaded.location())
                || !sha256(loaded.location()).equals(descriptor.jarSha256()) || !loaded.sha256().equals(descriptor.jarSha256())))
            fail(Code.LOADED_IDENTITY, "loaded classes do not match the selected archive; remove shadow source/cache and bootstrap the pinned pair");
        String[] coordinate = descriptor.coordinate().split(":", -1);
        if (coordinate.length != 3 || java.util.Arrays.stream(coordinate).anyMatch(value -> !value.matches("[A-Za-z0-9_.-]+")))
            fail(Code.COORDINATE, "literal groupId:artifactId:version coordinate required");
        if (Files.size(pom) > 2_097_152) fail(Code.LAYOUT, "standalone POM exceeds the bounded publication metadata size");
        MavenProject model;
        try { model = MavenProject.read(pom); }
        catch (Exception invalid) { throw failure(Code.COORDINATE, "standalone POM cannot supply trusted Maven facts", invalid); }
        if (!descriptor.coordinate().equals(model.groupId() + ":" + model.artifactId() + ":" + model.version()))
            fail(Code.COORDINATE, "standalone POM coordinate differs from the accepted descriptor");
        try (var archive = new JarFile(jar.toFile())) {
            String embeddedPath = "META-INF/maven/" + coordinate[0] + "/" + coordinate[1] + "/pom.xml";
            var embedded = archive.getJarEntry(embeddedPath);
            if (embedded == null) fail(Code.EMBEDDED_POM, "embedded Maven POM missing; rebuild with the standard binary publication contract");
            try (var input = archive.getInputStream(embedded)) {
                if (!java.util.Arrays.equals(Files.readAllBytes(pom), input.readNBytes(2_097_153)))
                    fail(Code.EMBEDDED_POM, "embedded and standalone POM bytes differ; publish the exact producer POM beside its JAR");
            }
            var entries = archive.entries(); boolean classes = false;
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.endsWith(".java") || name.startsWith("src/")) fail(Code.LAYOUT, "source included in binary archive: " + name);
                if (name.endsWith(".class")) classes = true;
            }
            if (!classes) fail(Code.LAYOUT, "binary archive contains no executable classes");
        } catch (IOException invalid) {
            throw failure(Code.LAYOUT, "binary archive cannot supply trusted publication entries", invalid);
        }
        return new PairIdentity(jar, pom, descriptor.coordinate());
    }

    public static String inputDigest(List<SourceInput> inputs) throws Exception {
        if (inputs.isEmpty()) fail(Code.SOURCE_INPUTS, "producer input inventory is empty");
        String previous = ""; var receipt = new StringBuilder(); boolean main = false, test = false;
        for (var input : inputs) {
            String path = input.path();
            if (path.isBlank() || path.startsWith("/") || path.contains("\\") || path.contains(":")
                    || java.util.Arrays.stream(path.split("/", -1)).anyMatch(part -> part.isBlank() || part.equals(".") || part.equals(".."))
                    || previous.compareTo(path) >= 0 || !input.sha256().matches("[0-9a-f]{64}"))
                fail(Code.SOURCE_INPUTS, "producer inventory must have sorted unique portable paths and SHA-256 values: " + path);
            main |= path.startsWith("src/main/"); test |= path.startsWith("src/test/");
            receipt.append(path).append('\0').append(input.sha256()).append('\n'); previous = path;
        }
        if (!main || !test) fail(Code.SOURCE_INPUTS, "producer inventory must identify both implementation and native tests");
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(receipt.toString().getBytes(StandardCharsets.UTF_8)));
    }

    public static String sha256(Path file) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        try (var input = new DigestInputStream(Files.newInputStream(file), digest)) { input.transferTo(java.io.OutputStream.nullOutputStream()); }
        return HexFormat.of().formatHex(digest.digest());
    }

    public static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private static PublicationException failure(Code code, String message, Throwable cause) {
        var failure = new PublicationException(code, message); failure.initCause(cause); return failure;
    }

    private static void fail(Code code, String message) { throw new PublicationException(code, message); }
    private PublishedLibrary() { }
}
