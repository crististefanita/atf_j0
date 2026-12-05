package atf.governance.evidence;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Bounded waits for a process and the descendants it owns at the cleanup boundary. */
public final class OwnedProcesses {
    private OwnedProcesses() { }

    /** Returns false after a timeout and confirmed cleanup. The caller owns stream capture and diagnostics. */
    public static boolean waitFor(Process process, Duration timeout, Duration cleanup) throws IOException, InterruptedException {
        if (timeout.isNegative() || timeout.isZero() || cleanup.isNegative() || cleanup.isZero())
            throw new IllegalArgumentException("GOV-PROCESS-BOUND: positive execution and cleanup budgets are required");
        long timeoutNanos = timeout.toNanos();
        long cleanupNanos = cleanup.toNanos();
        try {
            if (process.waitFor(timeoutNanos, TimeUnit.NANOSECONDS)) return true;
        } catch (InterruptedException stopped) {
            try {
                terminate(process, process.descendants().toList(), cleanupNanos);
            } catch (IOException | InterruptedException termination) {
                stopped.addSuppressed(termination);
            } finally {
                Thread.currentThread().interrupt();
            }
            throw stopped;
        }
        terminate(process, process.descendants().toList(), cleanupNanos);
        return false;
    }

    static void terminate(Process process, List<ProcessHandle> children, long cleanupNanos) throws IOException, InterruptedException {
        long deadline = System.nanoTime() + cleanupNanos;
        var exits = children.stream().map(ProcessHandle::onExit).toList();
        children.reversed().stream().filter(ProcessHandle::isAlive).forEach(ProcessHandle::destroyForcibly);
        if (process.isAlive()) process.destroyForcibly();
        if (!process.waitFor(remaining(deadline), TimeUnit.NANOSECONDS))
            throw new IOException("GOV-PROCESS-CLEANUP: launcher did not exit within the cleanup budget");
        // Await exit completion even when a handle reports it has stopped.
        try {
            for (var exited : exits) exited.get(remaining(deadline), TimeUnit.NANOSECONDS);
        } catch (ExecutionException | TimeoutException failed) {
            throw new IOException("GOV-PROCESS-CLEANUP: owned descendant did not exit within the cleanup budget", failed);
        }
    }

    private static long remaining(long deadline) {
        return Math.max(0, deadline - System.nanoTime());
    }
}
