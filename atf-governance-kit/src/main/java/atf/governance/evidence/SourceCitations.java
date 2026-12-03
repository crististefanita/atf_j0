package atf.governance.evidence;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.util.HexFormat;

/** Qualifies a current source citation against one stream of original UTF-8 bytes. */
public final class SourceCitations {
    public enum Result { MATCHED, OUTSIDE_SCOPE, INVALID_RANGE, STALE_BYTES }

    public record Citation(String path, String sha256, int firstLine, int lastLine) { }

    private SourceCitations() { }

    public static Result inspect(Path root, Citation citation) throws IOException {
        if (citation.firstLine() < 1 || citation.lastLine() < citation.firstLine()) return Result.INVALID_RANGE;
        Path file;
        try { file = CanonicalFiles.resolve(root, citation.path()); }
        catch (IOException | InvalidPathException invalid) { return Result.OUTSIDE_SCOPE; }

        var digest = CanonicalFiles.sha256();
        long lines = 0;
        try (var bytes = new DigestInputStream(Files.newInputStream(file), digest);
             var reader = new BufferedReader(new InputStreamReader(bytes, StandardCharsets.UTF_8.newDecoder()))) {
            while (reader.readLine() != null) lines++;
        }
        if (!HexFormat.of().formatHex(digest.digest()).equals(citation.sha256())) return Result.STALE_BYTES;
        return citation.lastLine() <= lines ? Result.MATCHED : Result.INVALID_RANGE;
    }
}
