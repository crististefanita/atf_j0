package atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Loaded publication identity, separate from a declared dependency version. */
public record LibraryIdentity(Path location, String sha256, boolean archive) {
    public static LibraryIdentity loaded(Class<?> anchor) throws Exception {
        Path location = Path.of(anchor.getProtectionDomain().getCodeSource().getLocation().toURI()).toRealPath();
        boolean archive = Files.isRegularFile(location);
        return new LibraryIdentity(location, archive ? HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(location))) : "", archive);
    }
}
