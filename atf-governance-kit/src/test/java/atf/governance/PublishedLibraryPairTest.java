package atf.governance;

import atf.governance.publication.PublishedLibrary;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Typed publication failures retain native consumer adapters without parsing diagnostic prose. */
class PublishedLibraryPairTest {
    @Test void physicalPairsAreSeparateFromLoadedClassAuthorityAndCanBeRepaired(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root);
        PublishedLibrary.verifyPair(root, fixture.pair());
        assertCode(PublishedLibrary.Code.LOADED_IDENTITY, () -> PublishedLibrary.verifyPair(root, fixture.pair(),
                LibraryIdentity.loaded(PublishedLibraryPairTest.class)));
        assertEquals("owner:example:1", PublishedLibrary.verifyPair(root, fixture.pair()).coordinate());
        var inputs = java.util.List.of(
                new PublishedLibrary.SourceInput("src/main/java/Example.java", "1".repeat(64)),
                new PublishedLibrary.SourceInput("src/test/java/ExampleTest.java", "2".repeat(64)));
        var pair = fixture.pair();
        var descriptor = new PublishedLibrary.Descriptor(pair.coordinate(), pair.jar(), pair.pom(),
                pair.jarSha256(), pair.pomSha256(), false, PublishedLibrary.inputDigest(inputs), inputs,
                new PublishedLibrary.Qualification(1, 0, 0, 0));
        assertEquals(1, PublishedLibrary.verify(root, descriptor).nativeTests());
        assertCode(PublishedLibrary.Code.LOADED_IDENTITY, () -> PublishedLibrary.verify(root, descriptor,
                LibraryIdentity.loaded(PublishedLibraryPairTest.class)));
        var badInputs = new PublishedLibrary.Descriptor(pair.coordinate(), pair.jar(), pair.pom(),
                pair.jarSha256(), pair.pomSha256(), false, "0".repeat(64), inputs,
                new PublishedLibrary.Qualification(1, 0, 0, 0));
        assertCode(PublishedLibrary.Code.SOURCE_INPUTS, () -> PublishedLibrary.verify(root, badInputs));
        var failed = new PublishedLibrary.Descriptor(pair.coordinate(), pair.jar(), pair.pom(),
                pair.jarSha256(), pair.pomSha256(), false, PublishedLibrary.inputDigest(inputs), inputs,
                new PublishedLibrary.Qualification(1, 1, 0, 0));
        assertCode(PublishedLibrary.Code.QUALIFICATION, () -> PublishedLibrary.verify(root, failed));
        assertEquals("owner:example:1", PublishedLibrary.verify(root, descriptor).coordinate());
    }

    @Test void alteredJarAndPomBytesHaveDistinctStableCodesAndTheirOriginalsRepairThePair(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root);
        var pinned = fixture.pair(); byte[] jar = Files.readAllBytes(fixture.jar); String pom = Files.readString(fixture.pom);
        Files.writeString(fixture.jar, "different binary");
        assertCode(PublishedLibrary.Code.HASH_JAR, () -> PublishedLibrary.verifyPair(root, pinned));
        Files.write(fixture.jar, jar);
        Files.writeString(fixture.pom, pom + "\n");
        assertCode(PublishedLibrary.Code.HASH_POM, () -> PublishedLibrary.verifyPair(root, pinned));
        Files.writeString(fixture.pom, pom);
        PublishedLibrary.verifyPair(root, pinned);
    }

    @Test void coordinateAndEmbeddedPomCannotBeReauthorizedByOuterHashChanges(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root);
        var pair = fixture.pair();
        var wrong = new PublishedLibrary.Pair("owner:wrong:1", pair.jar(), pair.pom(), pair.jarSha256(), pair.pomSha256());
        assertCode(PublishedLibrary.Code.COORDINATE, () -> PublishedLibrary.verifyPair(root, wrong));
        String original = Files.readString(fixture.pom);
        Files.writeString(fixture.pom, original + "\n");
        assertCode(PublishedLibrary.Code.EMBEDDED_POM, () -> PublishedLibrary.verifyPair(root, fixture.pair()));
        Files.writeString(fixture.pom, original);
        PublishedLibrary.verifyPair(root, fixture.pair());
    }

    @Test void escapedAndSourceContainingPublicationsFailBeforeTheyCanBecomePhysicalEvidence(@TempDir Path root) throws Exception {
        var fixture = new Fixture(root);
        var pair = fixture.pair();
        var escape = new PublishedLibrary.Pair(pair.coordinate(), "../outside.jar", pair.pom(), pair.jarSha256(), pair.pomSha256());
        assertCode(PublishedLibrary.Code.SCOPE, () -> PublishedLibrary.verifyPair(root, escape));
        fixture.pack(true);
        assertCode(PublishedLibrary.Code.LAYOUT, () -> PublishedLibrary.verifyPair(root, fixture.pair()));
        fixture.pack(false);
        PublishedLibrary.verifyPair(root, fixture.pair());
    }

    private static void assertCode(PublishedLibrary.Code code, org.junit.jupiter.api.function.Executable action) {
        var failure = assertThrows(PublishedLibrary.PublicationException.class, action);
        assertEquals(code, failure.code());
        assertTrue(failure.getMessage().startsWith("GOV-PUBLICATION:"));
    }

    private static String hash(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }

    private static final class Fixture {
        private final Path jar;
        private final Path pom;

        private Fixture(Path root) throws Exception {
            Path lib = Files.createDirectories(root.resolve("lib"));
            jar = lib.resolve("example-1.jar"); pom = lib.resolve("example-1.pom");
            Files.writeString(pom, "<project><groupId>owner</groupId><artifactId>example</artifactId><version>1</version></project>");
            pack(false);
        }

        private void pack(boolean sources) throws Exception {
            try (var output = new JarOutputStream(Files.newOutputStream(jar))) {
                output.putNextEntry(new JarEntry("META-INF/maven/owner/example/pom.xml"));
                output.write(Files.readAllBytes(pom)); output.closeEntry();
                output.putNextEntry(new JarEntry(sources ? "Example.java" : "Example.class"));
                output.write(new byte[]{1}); output.closeEntry();
            }
        }

        private PublishedLibrary.Pair pair() throws Exception {
            return new PublishedLibrary.Pair("owner:example:1", "lib/example-1.jar", "lib/example-1.pom", hash(jar), hash(pom));
        }
    }
}
