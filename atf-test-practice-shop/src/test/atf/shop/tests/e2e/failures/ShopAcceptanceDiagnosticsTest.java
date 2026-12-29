package atf.shop.tests.e2e.failures;

import atf.shop.tests.support.ShopComponentTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static atf.testkit.assertions.AuditedAssertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@ShopComponentTest
public class ShopAcceptanceDiagnosticsTest {
    @Test
    void reportsEmptySelectionAndFailedContainerWithoutInferringProgress(@TempDir Path directory) throws Throwable {
        var empty = selectClass(EmptyFixture.class);
        ShopBusinessFailureAcceptance.runAcceptance(empty, directory.resolve("local.yaml"), directory, (selector, run) -> {
            assertSame(empty, selector);
            assertEquals(0, run.outcome().getTestsFoundCount());
            assertTrue(run.outcome().getFailures().isEmpty());
        });
        var failed = selectClass(FailedContainer.class);
        ShopBusinessFailureAcceptance.runAcceptance(failed, directory.resolve("local.yaml"), directory, (selector, run) -> {
            assertSame(failed, selector);
            assertEquals(1, run.outcome().getTestsFoundCount());
            assertEquals(0, run.outcome().getTestsStartedCount());
            assertEquals(1, run.outcome().getContainersFailedCount());
            assertSame(FailedContainer.ERROR, run.outcome().getFailures().getFirst().getException());
        });
    }

    @Test
    void publicationFailureKeepsTheOriginalAssertionAndBoundedReportList(@TempDir Path directory) throws Exception {
        String previous = System.getProperty("atf.practice.config");
        Path report = Files.writeString(directory.resolve("accepted.html"), "report");
        Path scratch = Files.createDirectory(directory.resolve(".atf-extent-session-owned"));
        Files.writeString(scratch.resolve("intermediate.html"), "draft");
        Files.writeString(directory.resolve("trace.txt"), "diagnostic");
        var sink = new IOException("publication failed");
        var selected = selectClass(ExpectedAssertion.class);
        var observed = assertThrows(AssertionError.class, () -> ShopBusinessFailureAcceptance.runAcceptance(
                selected, directory.resolve("local.yaml"), directory, (selector, run) -> {
                    assertSame(selected, selector);
                    assertEquals(0, run.outcome().getContainersFailedCount());
                    assertEquals(1, run.outcome().getTestsFailedCount());
                    assertSame(ExpectedAssertion.ERROR, run.outcome().getFailures().getFirst().getException());
                    assertEquals(List.of(report), run.artifacts());
                    assertEquals(previous, System.getProperty("atf.practice.config"));
                    throw sink;
                }));
        assertSame(ExpectedAssertion.ERROR, observed);
        assertArrayEquals(new Throwable[]{sink}, observed.getSuppressed());
    }

    static class EmptyFixture { }

    static class FailedContainer {
        static final IllegalStateException ERROR = new IllegalStateException("container setup failed");
        @BeforeAll static void setup() { throw ERROR; }
        @Test void unreachable() { throw new AssertionError("the container must stop before starting this test"); }
    }

    static class ExpectedAssertion {
        static final AssertionError ERROR = new AssertionError("expected assertion failure");
        @Test void failAsExpected() { throw ERROR; }
    }
}
