package atf.governance.evidence;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Read-only retention planning and dated-name validation; storage layout and retention count are consumer policy. */
public final class CohortRules {
    public record Capture(String id, String capturedAt, boolean verified) { }

    private CohortRules() { }

    public static List<String> retain(List<Capture> captures, int count, Pattern identifiers) {
        if (count < 1 || captures.stream().anyMatch(capture -> !capture.verified() || !identifiers.matcher(capture.id()).matches())
                || captures.stream().map(Capture::id).distinct().count() != captures.size())
            throw new IllegalArgumentException("GOV-RETENTION: verify unique identified candidates before planning rotation");
        captures.forEach(capture -> Instant.parse(capture.capturedAt()));
        return captures.stream().sorted(Comparator.comparing((Capture capture) -> Instant.parse(capture.capturedAt())).reversed()
                .thenComparing(Capture::id)).limit(count).map(Capture::id).toList();
    }

    public static boolean validDatedIdentifier(String value, Pattern identifiers, DateTimeFormatter format, int timestampLength) {
        if (value == null || timestampLength < 1 || value.length() < timestampLength || !identifiers.matcher(value).matches()) return false;
        try { LocalDateTime.parse(value.substring(0, timestampLength), format); return true; }
        catch (DateTimeParseException invalid) { return false; }
    }
}
