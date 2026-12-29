package atf.autoex.tests.e2e.failures;

import atf.autoex.tests.extension.AutoExComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static atf.testkit.assertions.AuditedAssertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@AutoExComponentTest
public class AutoExAcceptanceDiagnosticsTest {
    @Test
    void collectionFailureKeepsTheUnexpectedErrorAndRestoresConfiguration(@TempDir Path directory) {
        String previous = System.getProperty("atf.autoex.config");
        var observed = assertThrows(AssertionError.class, () -> AutoExBusinessFailureAcceptance.runAcceptance(
                selectClass(UnexpectedError.class), directory.resolve("local.yaml"), directory.resolve("missing"),
                (selected, run) -> { throw new AssertionError("collection must fail before publication"); }));
        assertSame(UnexpectedError.ERROR, observed);
        assertEquals(1, observed.getSuppressed().length);
        assertInstanceOf(NoSuchFileException.class, observed.getSuppressed()[0]);
        assertEquals(previous, System.getProperty("atf.autoex.config"));
    }

    @Test
    void diagnosticSinkFailureRemainsPrimaryForAHealthyResult(@TempDir Path directory) {
        String previous = System.getProperty("atf.autoex.config");
        var selected = selectClass(HealthyFixture.class);
        var sink = new IOException("diagnostic sink failed");
        var observed = assertThrows(IOException.class, () -> AutoExBusinessFailureAcceptance.runAcceptance(
                selected, directory.resolve("local.yaml"), directory, (selector, run) -> {
                    assertSame(selected, selector);
                    assertEquals(1, run.outcome().getTestsSucceededCount());
                    assertEquals(0, run.outcome().getContainersFailedCount());
                    assertTrue(run.artifacts().isEmpty());
                    assertEquals(previous, System.getProperty("atf.autoex.config"));
                    throw sink;
                }));
        assertSame(sink, observed);
    }

    static class UnexpectedError {
        static final AssertionError ERROR = new AssertionError("unexpected execution error");
        @Test void failUnexpectedly() { throw ERROR; }
    }

    static class HealthyFixture {
        @Test void succeeds() { }
    }
}
