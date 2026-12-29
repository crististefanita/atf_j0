package atf.shop.tests.support.acceptance;

import atf.testkit.lifecycle.FailureAwareCleanup;
import atf.testkit.lifecycle.ScopedAcceptanceRun;
import org.junit.platform.engine.DiscoverySelector;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.nio.file.Files;
import java.nio.file.Path;

/** Runs a Shop selection and collects its evidence under the selected configuration. */
public final class ShopAcceptanceRun {
    private ShopAcceptanceRun() { }

    @FunctionalInterface
    public interface Diagnostics {
        void publish(DiscoverySelector selection, ScopedAcceptanceRun.Result<TestExecutionSummary> execution) throws Exception;
    }

    public static void run(DiscoverySelector selector, Path configuration, Path directory, Diagnostics diagnostics) throws Throwable {
        var listener = new SummaryGeneratingListener();
        try {
            var execution = ScopedAcceptanceRun.execute("atf.practice.config", configuration.toString(), directory, () -> {
                LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request().selectors(selector)
                        .configurationParameter("junit.jupiter.execution.parallel.enabled", "false").build(), listener);
                return listener.getSummary();
            }, path -> !Files.isSymbolicLink(path) && path.toString().endsWith(".html")
                    && !path.toString().contains(".atf-extent-session-"));
            diagnostics.publish(selector, execution);
        } catch (Exception | Error failure) {
            var summary = listener.getSummary();
            if (summary == null) throw failure;
            var recorded = summary.getFailures();
            if (recorded.isEmpty() || recorded.stream().anyMatch(result -> result.getException() == failure)) throw failure;
            throw FailureAwareCleanup.combine(recorded.getFirst().getException(), failure);
        }
    }
}
