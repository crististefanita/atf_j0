package atf.governance;

import atf.core.files.AtfJavaSourceReferences;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Compiles and launches a source-free consumer with only the candidate binary and pinned Core. */
class BinaryConsumerTest {
    @Test void independentConsumerLoadsAnArchiveAndExecutesNegativeAndRepairedRules(@TempDir Path root) throws Exception {
        Path classes = Path.of(Admission.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path binary = root.resolve("atf-governance-kit.jar");
        try (var jar = new JarOutputStream(Files.newOutputStream(binary)); var files = Files.walk(classes)) {
            for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                jar.putNextEntry(new JarEntry(classes.relativize(file).toString().replace('\\', '/')));
                Files.copy(file, jar); jar.closeEntry();
            }
        }
        Path core = Path.of(AtfJavaSourceReferences.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        assertTrue(Files.isRegularFile(core), "qualification requires the pinned external Core JAR");
        Files.copy(core, root.resolve("atf-core.jar"));
        Path source = root.resolve("Consumer.java");
        Files.writeString(source, """
            import atf.governance.*;
            import atf.governance.markdown.*;
            import atf.governance.jvm.*;
            public class Consumer {
              public static void main(String[] args) throws Exception {
                if (!LibraryIdentity.loaded(Admission.class).archive()) throw new AssertionError("source directory loaded");
                if (MarkdownChecks.typedFences(MarkdownSource.parse("```\\nbroken")).isEmpty()) throw new AssertionError("negative missed");
                if (!MarkdownChecks.typedFences(MarkdownSource.parse("```text\\nrepaired\\n```")).isEmpty()) throw new AssertionError("repair failed");
                if (!JavaSourceFacts.parse("class C { void m(){ real.api.Client.run(); } }").containsNamespace("real.api")) throw new AssertionError("Core boundary missing");
                System.out.print("BINARY-CONSUMER-PASS");
              }
            }
            """);
        String dependencies = binary + File.pathSeparator + root.resolve("atf-core.jar");
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null, "-proc:none", "-classpath", dependencies,
            "-d", root.toString(), source.toString()));
        Files.delete(source);
        Path java = Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java");
        var process = new ProcessBuilder(java.toString(), "-cp", root + File.pathSeparator + dependencies, "Consumer")
            .directory(root.toFile()).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, process.waitFor(), output); assertEquals("BINARY-CONSUMER-PASS", output);
    }
}
