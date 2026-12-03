package atf.governance.evidence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static atf.governance.evidence.SourceCitations.Result.INVALID_RANGE;
import static atf.governance.evidence.SourceCitations.Result.MATCHED;
import static atf.governance.evidence.SourceCitations.Result.OUTSIDE_SCOPE;
import static atf.governance.evidence.SourceCitations.Result.STALE_BYTES;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SourceCitationsTest {
    @TempDir Path root;

    @Test void acceptsInclusiveRangesOfOriginalUtf8Lines() throws Exception {
        String path = "source.txt";
        String hash = CanonicalFiles.digest(Files.writeString(root.resolve(path), "first\r\n\nthird\rfourth"));
        assertEquals(MATCHED, inspect(path, hash, 1, 4));
        assertEquals(MATCHED, inspect(path, hash, 2, 2));
        assertEquals(INVALID_RANGE, inspect(path, hash, 0, 1));
        assertEquals(INVALID_RANGE, inspect(path, hash, 3, 2));
        assertEquals(INVALID_RANGE, inspect(path, hash, 1, 5));

        hash = CanonicalFiles.digest(Files.writeString(root.resolve(path), "last line\n"));
        assertEquals(INVALID_RANGE, inspect(path, hash, 1, 2));
        hash = CanonicalFiles.digest(Files.writeString(root.resolve(path), ""));
        assertEquals(INVALID_RANGE, inspect(path, hash, 1, 1));
    }

    @Test void missingEscapingAndStaleCitationsRequireTheOriginalOwnedBytes() throws Exception {
        Path file = Files.writeString(root.resolve("source.txt"), "evidence \u00E9tage\n");
        String hash = CanonicalFiles.digest(file);
        for (String invalid : List.of("../source.txt", "a//source.txt", "missing.txt"))
            assertEquals(OUTSIDE_SCOPE, inspect(invalid, hash, 1, 1), invalid);
        Files.writeString(file, "evidence \u00E9tage\r\n");
        assertEquals(STALE_BYTES, inspect("source.txt", hash, 1, 1));
        Files.writeString(file, "evidence \u00E9tage\n");
        assertEquals(MATCHED, inspect("source.txt", hash, 1, 1));
    }

    private SourceCitations.Result inspect(String path, String hash, int firstLine, int lastLine) throws Exception {
        return SourceCitations.inspect(root, new SourceCitations.Citation(path, hash, firstLine, lastLine));
    }
}
