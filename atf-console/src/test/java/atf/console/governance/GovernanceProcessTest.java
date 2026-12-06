package atf.console.governance;

import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@AtfComponentTest
class GovernanceProcessTest {
    @Test
    void protectedChangeCommandKeepsReporterAndDiagnosticOnSeparateStreams(@TempDir Path output) throws Exception {
        Path stdout = output.resolve("stdout");
        Path stderr = output.resolve("stderr");
        assertEquals(0, run(TestChangeMain.class, "node-reporter", stdout, stderr));
        assertTrue(Files.readString(stdout).contains("ATF_CHANGE_PROOF"));
        assertEquals("", Files.readString(stderr));

        assertEquals(1, run(TestChangeMain.class, "unknown", stdout, stderr));
        assertEquals("", Files.readString(stdout));
        assertTrue(Files.readString(stderr).startsWith("TEST-CHANGE-CLI:"));
    }

    @Test
    void evidenceCommandReportsInvalidUsageOnStderr(@TempDir Path output) throws Exception {
        Path stdout = output.resolve("stdout");
        Path stderr = output.resolve("stderr");
        assertEquals(1, run(SelectionEvidenceMain.class, "unknown", stdout, stderr));
        assertEquals("", Files.readString(stdout));
        assertTrue(Files.readString(stderr).contains("Usage: SelectionEvidenceCli record|verify <dossier>"));
    }

    private static int run(Class<?> entry, String argument, Path stdout, Path stderr) throws Exception {
        String java = ProcessHandle.current().info().command().orElseThrow();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Process process = new ProcessBuilder(java, "-cp", classpath, entry.getName(), argument)
                .redirectOutput(stdout.toFile()).redirectError(stderr.toFile()).start();
        try {
            assertTrue(process.waitFor(30, TimeUnit.SECONDS), "The CLI must terminate with its native status");
            return process.exitValue();
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
