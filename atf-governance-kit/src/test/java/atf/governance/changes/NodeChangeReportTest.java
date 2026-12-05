package atf.governance.changes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class NodeChangeReportTest {
    private static final String FILE = "test/admission.proof.mjs";
    private static final String CONTROLLED = "test/governance.test.mjs";
    private static final String NAME = "checks native admission";
    private static final String BASE = "b".repeat(40);
    private static final String STAMP = "a".repeat(64);
    private static final String PROOF = "node --test --test-name-pattern=\"^" + NAME + "$\" " + FILE;
    private static final String REJECTION = "TEST-CHANGE-REQUIRED M " + CONTROLLED + ": review base " + BASE;

    @Test
    void acceptsOriginalNodeOutcomesWithExactStampSelectionAndRejection() {
        assertDoesNotThrow(() -> verify(passing(), rejected()));
    }

    @Test
    void rejectsUnanchoredRegexEscapingPathsAndAdditionalCommandTokens() {
        for (String command : List.of(PROOF.replace("^", ""), PROOF.replace(NAME, "checks .*"),
                PROOF.replace(NAME, "checks native admission|other"), PROOF.replace(FILE, "../" + FILE),
                PROOF + " --test-only")) {
            assertThrows(IOException.class, () -> NativeChangeReports.selection(command), command);
        }
    }

    @Test
    void rejectsStaleStampsForeignResultsAndContradictoryNativeCounters() {
        var mutations = Map.of(
                STAMP, "c".repeat(64),
                NAME, "calls another test",
                FILE, "test/other.proof.mjs",
                "\"skipped\":0", "\"skipped\":1",
                "\"tests\":1", "\"tests\":2",
                "\"summary\":", "\"schema\":\"atf-node-test/1\",\"summary\":");
        for (var entry : mutations.entrySet()) {
            assertThrows(IOException.class,
                    () -> verify(passing().replace(entry.getKey(), entry.getValue()), rejected()), entry.getKey());
        }
    }

    @Test
    void refusesUnrelatedFailuresAndPassingNegativeEvidence() {
        var wrong = assertThrows(IOException.class, () -> verify(passing(), rejected().replace(CONTROLLED, FILE)));
        assertTrue(wrong.getMessage().contains("TEST-PROOF-OUTCOME"));
        assertThrows(IOException.class, () -> verify(passing(), rejected().replace(BASE, "c".repeat(40))));
        assertThrows(IOException.class, () -> verify(passing(), passing()));
    }

    private static void verify(String positive, String negative) throws IOException {
        NativeChangeReports.validate(NativeChangeReports.selection(PROOF),
                List.of(positive.getBytes(StandardCharsets.UTF_8)), List.of(negative.getBytes(StandardCharsets.UTF_8)),
                STAMP, BASE, List.of(CONTROLLED));
    }

    private static String passing() {
        return report(true, "pass", "");
    }

    private static String rejected() {
        return report(false, "failure", REJECTION);
    }

    private static String report(boolean passing, String outcome, String message) {
        return """
                {
                  "schema":"atf-node-test/1",
                  "stamps":[{"file":"%s","stamp":"%s"}],
                  "cases":[{"file":"%s","name":"%s","outcome":"%s","message":"%s"}],
                  "summary":{"success":%s,"counts":{"tests":1,"passed":%d,"failed":%d,
                    "topLevel":1,"suites":0,"cancelled":0,"skipped":0,"todo":0}}
                }
                """.formatted(FILE, STAMP, FILE, NAME, outcome, message, passing, passing ? 1 : 0, passing ? 0 : 1);
    }
}
