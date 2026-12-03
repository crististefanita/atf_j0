package atf.libraries;

import atf.governance.LibraryIdentity;
import atf.governance.publication.PublishedLibrary;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;
import java.util.Map;

/** Local diagnostic adapter; all physical JAR/POM interpretation belongs to the shared verifier. */
public final class PublicationPairAcceptance {
    private PublicationPairAcceptance() { }

    public static void verify(Path root, Path jar, Path pom, String coordinate, String jarHash, String pomHash,
                              LibraryIdentity loaded, Map<PublishedLibrary.Code, String> codes) throws Exception {
        // Keep the native missing-file category before semantic publication admission.
        Files.readAttributes(jar, BasicFileAttributes.class);
        Files.readAttributes(pom, BasicFileAttributes.class);
        var pair = new PublishedLibrary.Pair(coordinate, relative(root, jar), relative(root, pom),
                jarHash.toLowerCase(Locale.ROOT), pomHash.toLowerCase(Locale.ROOT));
        try {
            if (loaded == null) PublishedLibrary.verifyPair(root, pair);
            else PublishedLibrary.verifyPair(root, pair, loaded);
        } catch (PublishedLibrary.PublicationException invalid) {
            throw new IllegalStateException(codes.getOrDefault(invalid.code(), "GOV-PUBLICATION"), invalid);
        }
    }

    private static String relative(Path root, Path file) {
        return root.toAbsolutePath().normalize().relativize(file.toAbsolutePath().normalize()).toString().replace('\\', '/');
    }
}
