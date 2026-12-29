package atf.reporting.publication;
import atf.testkit.AtfUnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfUnitTest
class ReportPublicationCoordinatorTest {
    @TempDir
    Path publicationRoot;

    @Test
    void serializesConcurrentWritersToOneFinalPathWithoutPartialContent() throws Exception {
        Path root = Files.createTempDirectory("atf-publication-lease-");
        Path destination = root.resolve("report.html");
        Path first = root.resolve("first.html");
        Path second = root.resolve("second.html");
        Files.writeString(first, "<html><body>first-complete</body></html>");
        Files.writeString(second, "<html><body>second-complete</body></html>");
        try {
            try (var executor = Executors.newFixedThreadPool(2)) {
                var firstWriter = executor.submit(() -> publish(first, destination));
                var secondWriter = executor.submit(() -> publish(second, destination));
                firstWriter.get(30, TimeUnit.SECONDS);
                secondWriter.get(30, TimeUnit.SECONDS);
            }

            String published = Files.readString(destination);
            assertTrue(published.equals("<html><body>first-complete</body></html>")
                    || published.equals("<html><body>second-complete</body></html>"));
        } finally {
            try (var paths = Files.walk(root)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (java.io.IOException error) { throw new RuntimeException(error); }
                });
            }
        }
    }

    @Test
    void refusesBlockedDestinationWithoutConsumingTheStagedArtifact() throws Exception {
        Path root = Files.createTempDirectory("atf-publication-blocked-");
        Path staged = root.resolve("staged.html");
        Path destination = root.resolve("blocked.html");
        Files.writeString(staged, "<html><body>complete</body></html>");
        Files.createDirectory(destination);
        try {
            org.junit.jupiter.api.Assertions.assertThrows(java.io.IOException.class,
                    () -> ReportPublicationCoordinator.publishAtomic(staged, destination));
            assertTrue(Files.exists(staged), "blocked publication must preserve the staged artifact");
            assertTrue(Files.isDirectory(destination), "blocked publication must not replace the destination");
        } finally {
            try (var paths = Files.walk(root)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); }
                    catch (java.io.IOException error) { throw new RuntimeException(error); }
                });
            }
        }
    }

    @Test
    void rewritesWithOneAtomicAttemptWhenSupported() throws IOException {
        Path report = originalReport();
        var calls = new ArrayList<List<CopyOption>>();

        ReportPublicationCoordinator.rewrite(report, staged -> Files.writeString(staged, "new report"),
                (staged, destination, options) -> {
                    calls.add(List.of(options));
                    assertEquals("previous report", Files.readString(destination));
                    Files.move(staged, destination, REPLACE_EXISTING);
                }, Files::deleteIfExists);

        assertEquals(List.of(List.of(REPLACE_EXISTING, ATOMIC_MOVE)), calls);
        assertEquals("new report", Files.readString(report));
    }

    @Test
    void fallsBackOnlyAfterTheProviderRejectsAtomicMoveSupport() throws IOException {
        Path report = originalReport();
        var calls = new ArrayList<List<CopyOption>>();

        ReportPublicationCoordinator.rewrite(report, staged -> Files.writeString(staged, "new report"),
                (staged, destination, options) -> {
                    var attempted = List.of(options);
                    calls.add(attempted);
                    if (attempted.contains(ATOMIC_MOVE)) {
                        throw new AtomicMoveNotSupportedException(staged.toString(), destination.toString(), "unsupported");
                    }
                    assertEquals("previous report", Files.readString(destination));
                    Files.move(staged, destination, options);
                }, Files::deleteIfExists);

        assertEquals(List.of(List.of(REPLACE_EXISTING, ATOMIC_MOVE), List.of(REPLACE_EXISTING)), calls);
        assertEquals("new report", Files.readString(report));
    }

    @Test
    void preservesAccessRefusalAndThePreviousReportWithoutTryingFallback() throws IOException {
        Path report = originalReport();
        var refusal = new AccessDeniedException(report.toString());
        var calls = new ArrayList<List<CopyOption>>();
        var stagedFiles = new ArrayList<Path>();

        var failure = assertThrows(AccessDeniedException.class, () -> ReportPublicationCoordinator.rewrite(report,
                staged -> Files.writeString(staged, "new report"), (staged, destination, options) -> {
                    var attempted = List.of(options);
                    calls.add(attempted);
                    stagedFiles.add(staged);
                    if (attempted.contains(ATOMIC_MOVE)) throw refusal;
                    Files.move(staged, destination, options);
                }, Files::deleteIfExists));

        assertSame(refusal, failure);
        assertEquals(List.of(List.of(REPLACE_EXISTING, ATOMIC_MOVE)), calls);
        assertEquals("previous report", Files.readString(report));
        assertFalse(Files.exists(stagedFiles.getFirst()), "the refused rewrite removes its temporary file");
    }

    @Test
    void preservesBothMoveDiagnosticsWhenFallbackFails() throws IOException {
        Path report = originalReport();
        var unsupported = new AtomicMoveNotSupportedException("staged", report.toString(), "unsupported");
        var refusal = new AccessDeniedException(report.toString());

        var failure = assertThrows(AccessDeniedException.class, () -> ReportPublicationCoordinator.rewrite(report,
                staged -> Files.writeString(staged, "new report"), (staged, destination, options) -> {
                    if (List.of(options).contains(ATOMIC_MOVE)) throw unsupported;
                    throw refusal;
                }, Files::deleteIfExists));

        assertSame(refusal, failure);
        assertEquals(List.of(unsupported), List.of(failure.getSuppressed()));
        assertEquals("previous report", Files.readString(report));
    }

    @Test
    void cleanupFailureCannotHideThePublicationRefusal() throws IOException {
        Path report = originalReport();
        var refusal = new AccessDeniedException(report.toString());
        var cleanupFailure = new IOException("temporary report cleanup refused");

        var failure = assertThrows(AccessDeniedException.class, () -> ReportPublicationCoordinator.rewrite(report,
                staged -> Files.writeString(staged, "new report"), (staged, destination, options) -> {
                    throw refusal;
                }, staged -> { throw cleanupFailure; }));

        assertSame(refusal, failure);
        assertEquals(List.of(cleanupFailure), List.of(failure.getSuppressed()));
        assertEquals("previous report", Files.readString(report));
    }

    private Path originalReport() throws IOException {
        return Files.writeString(publicationRoot.resolve("report.html"), "previous report");
    }

    private static void publish(Path staged, Path destination) {
        try {
            ReportPublicationCoordinator.publishAtomic(staged, destination);
        } catch (java.io.IOException error) {
            throw new RuntimeException(error);
        }
    }
}
