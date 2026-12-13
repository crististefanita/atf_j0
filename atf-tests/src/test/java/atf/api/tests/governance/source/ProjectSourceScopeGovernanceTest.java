package atf.api.tests.governance.source;

import atf.api.tests.governance.AtfGovernanceTestSupport;
import atf.api.tests.governance.layers.AtfJavaSourceInventory;
import atf.testkit.AtfComponentTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Proves source admission before a rule can report a passing project review. */
@AtfComponentTest
public class ProjectSourceScopeGovernanceTest {
    @Test
    void missingAndNonDirectoryLaunchesCannotResolveAnAncestor(@TempDir Path root) throws Exception {
        project(root);
        Path file = Files.writeString(root.resolve("launch.txt"), "not a working directory");
        for (Path invalid : List.of(root.resolve("missing"), file)) {
            assertTrue(assertThrows(IllegalStateException.class,
                    () -> AtfGovernanceTestSupport.locateProjectRoot(invalid)).getMessage().contains("GOV-ROOT"));
        }
    }

    @Test
    void incompleteProjectMarkersAreRejectedUntilTheLayoutIsRepaired(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("pom.xml"), "<project/>");
        Files.createDirectory(root.resolve("atf-tests"));
        assertTrue(assertThrows(IllegalStateException.class,
                () -> AtfGovernanceTestSupport.locateProjectRoot(root)).getMessage().contains("GOV-ROOT"));
        Files.createDirectory(root.resolve("atf-validation"));
        assertEquals(root.toAbsolutePath().normalize(), AtfGovernanceTestSupport.locateProjectRoot(root));
    }

    @Test
    void moduleLaunchesResolveTheSameProjectRoot(@TempDir Path root) throws Exception {
        project(root);
        Path nested = Files.createDirectories(root.resolve("atf-tests/src/test/java"));
        assertEquals(root.toAbsolutePath().normalize(), AtfGovernanceTestSupport.locateProjectRoot(root));
        assertEquals(root.toAbsolutePath().normalize(), AtfGovernanceTestSupport.locateProjectRoot(nested));
    }

    @Test
    void emptyMandatoryInventoryIsRejectedUntilAnAuthoredSourceExists(@TempDir Path root) throws Exception {
        project(root);
        Files.writeString(root.resolve("atf-tests/pom.xml"), "<project/>");
        assertEquals(List.of(), AtfJavaSourceInventory.allSources(root), "Optional inventories remain permissive");
        IOException empty = assertThrows(IOException.class, () -> AtfJavaSourceInventory.requireAllSources(root));
        assertTrue(empty.getMessage().contains("SOURCE-INVENTORY-EMPTY"));
        Path directory = Files.createDirectories(root.resolve("atf-tests/src/test/java"));
        Path source = Files.writeString(directory.resolve("Example.java"), "class Example {}");
        assertEquals(List.of(source), AtfJavaSourceInventory.requireAllSources(root));
    }

    @Test
    void nativeReadabilityEntryPointsRejectUnevaluatedInputAndAcceptTheRealRepair(@TempDir Path root) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        Path executablePath = Path.of(System.getProperty("java.home"), "bin", executable);
        String classpath = Arrays.stream(System.getProperty("java.class.path")
                        .split(Pattern.quote(File.pathSeparator)))
                .map(entry -> Path.of(entry).toAbsolutePath().normalize().toString())
                .collect(Collectors.joining(File.pathSeparator));
        Path output = root.resolve("native-admission.txt");
        Path arguments = root.resolve("native-jvm.args");
        Files.writeString(arguments, "-cp\n\"" + classpath.replace("\\", "\\\\").replace("\"", "\\\"")
                + "\"\n" + NativeProbe.class.getName() + "\n");
        Process child = new ProcessBuilder(executablePath.toString(), "@" + arguments)
                .directory(root.toFile()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        try {
            assertTrue(child.waitFor(120, TimeUnit.SECONDS), "Native source admission exceeded 120 s");
            assertEquals(0, child.exitValue(), Files.readString(output));
            String evidence = Files.readString(root.resolve("native-proof.txt"));
            for (String expected : List.of("UNKNOWN ROOT: rejected", "EMPTY INVENTORY: rejected",
                    "INVALID SOURCE: rejected", "REPAIRED SOURCE: accepted",
                    "SCRIPTS ONLY: rejected", "JAVA AND SCRIPTS: accepted")) {
                assertTrue(evidence.contains(expected), evidence);
            }
        } finally {
            if (child.isAlive()) child.destroyForcibly().waitFor(10, TimeUnit.SECONDS);
        }
    }

    private static void project(Path root) throws Exception {
        Files.writeString(root.resolve("pom.xml"), "<project/>");
        Files.createDirectories(root.resolve("atf-tests"));
        Files.createDirectories(root.resolve("atf-validation"));
    }

    /** A separate JVM exercises the real Jupiter methods without mutating the parent working directory. */
    public static final class NativeProbe {
        private static final String READABILITY = "atf.api.tests.governance.AtfSourceReadabilityGovernanceTest";
        private static final String IMPORTS = "projectJavaSourcesDoNotRepeatTheSameImport";
        private static final String LANGUAGE = "maintainedJavaAndModuleScriptsUseEnglishIdentifiersAndComments";

        public static void main(String[] args) throws Exception {
            Path root = Path.of(System.getProperty("user.dir"));
            verify("UNKNOWN ROOT", READABILITY, IMPORTS, "GOV-ROOT", false);
            project(root);
            verify("EMPTY INVENTORY", READABILITY, IMPORTS, "SOURCE-INVENTORY-EMPTY", false);
            Files.writeString(root.resolve("atf-tests/pom.xml"), "<project/>");
            Path tools = Files.createDirectories(root.resolve("atf-tests/tools"));
            Files.writeString(tools.resolve("check.mjs"), "export const example = 1;\n");
            verify("SCRIPTS ONLY", SourceLanguageGovernanceTest.class.getName(), LANGUAGE, "SOURCE-INVENTORY-EMPTY", false);
            Path source = Files.createDirectories(root.resolve("atf-tests/src/main/java")).resolve("Example.java");
            Files.writeString(source, "import java.util.List;\nimport java.util.List;\n"
                    + "class Example { void first() {} void second() {} }");
            verify("INVALID SOURCE", READABILITY, IMPORTS, "Remove duplicate imports", false);
            Files.writeString(source, "import java.util.List;\nclass Example {}");
            verify("REPAIRED SOURCE", READABILITY, IMPORTS, "", true);
            verify("JAVA AND SCRIPTS", SourceLanguageGovernanceTest.class.getName(), LANGUAGE, "", true);
        }

        private static void verify(String label, String testClass, String method, String diagnostic, boolean passes) throws Exception {
            var listener = new SummaryGeneratingListener();
            var request = LauncherDiscoveryRequestBuilder.request()
                    .selectors(DiscoverySelectors.selectMethod(testClass, method)).build();
            LauncherFactory.create().execute(request, listener);
            var summary = listener.getSummary();
            if (summary.getTestsFoundCount() != 1 || summary.getTestsSucceededCount() != (passes ? 1 : 0)
                    || summary.getTestsFailedCount() != (passes ? 0 : 1)) {
                throw new AssertionError(label + ": unexpected native outcomes "
                        + summary.getFailures().stream().map(failure -> failure.getException().toString()).toList());
            }
            for (var failure : summary.getFailures()) {
                if (!diagnostic.isEmpty() && !failure.getException().toString().contains(diagnostic)) {
                    throw new AssertionError(label + ": missing " + diagnostic, failure.getException());
                }
            }
            Files.writeString(Path.of("native-proof.txt"), label + (passes ? ": accepted" : ": rejected")
                    + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
    }
}
