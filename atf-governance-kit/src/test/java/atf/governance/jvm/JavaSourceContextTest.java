package atf.governance.jvm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class JavaSourceContextTest {
    @Test
    void oneTaskCoversEveryAdmittedFileWithoutTypeAnalysisOrExecution(@TempDir Path root) throws Exception {
        var files = new ArrayList<Path>();
        for (int i = 0; i < 48; i++) {
            files.add(write(root, "module-" + i + "/Same.java", """
                    package repeated;
                    @missing.Unknown
                    public class Same {
                        static { System.setProperty("governance.source.executed", "yes"); }
                        void call() { unresolved.api.Client.run(); }
                    }
                    """));
        }
        String before = System.getProperty("governance.source.executed");
        try (var context = JavaSourceContext.analyze(root, files)) {
            assertEquals(1, context.taskCount(), "The counter belongs to actual compiler task creation");
            assertEquals(files.size(), context.sources().size());
            assertEquals(files, context.sources().stream().map(JavaSourceContext.Source::path).toList());
            assertTrue(context.sources().stream().allMatch(s -> s.facts().containsNamespace("unresolved.api")));
            assertTrue(context.sources().stream().allMatch(s -> s.facts().packageName().equals("repeated")));
            assertThrows(UnsupportedOperationException.class, () -> context.sources().clear());
        }
        assertEquals(before, System.getProperty("governance.source.executed"));
    }

    @Test
    void secondSameBasenameRetainsItsPathAndLineThenPassesAfterRepair(@TempDir Path root) throws Exception {
        Path first = write(root, "left/Same.java", "package sample; class Same {}\n");
        Path second = write(root, "right/Same.java", "package sample;\nclass Same { void call( }\n");
        var invalid = assertThrows(JavaSourceContext.AnalysisException.class,
                () -> JavaSourceContext.analyze(root, List.of(first, second)));
        assertTrue(invalid.problems().stream().anyMatch(p -> p.file().equals(Path.of("right/Same.java")) && p.line() == 2));
        assertTrue(invalid.getMessage().contains("right"));
        assertTrue(invalid.getMessage().contains("Hint:"));
        Files.writeString(second, "package repaired; class Same {}\n");
        try (var fixed = JavaSourceContext.analyze(root, List.of(first, second))) {
            assertEquals(1, fixed.taskCount());
            assertEquals("repaired", fixed.source(Path.of("right/Same.java")).facts().packageName());
        }
    }

    @Test
    void multipleMalformedFilesRemainVisibleRatherThanBecomingEmptySuccess(@TempDir Path root) throws Exception {
        Path first = write(root, "one/Broken.java", "class Broken { void call( }\n");
        Path second = write(root, "two/Broken.java", "class Broken { void call( }\n");
        var invalid = assertThrows(JavaSourceContext.AnalysisException.class,
                () -> JavaSourceContext.analyze(root, List.of(first, second)));
        assertEquals(java.util.Set.of(Path.of("one/Broken.java"), Path.of("two/Broken.java")),
                invalid.problems().stream().map(JavaSourceContext.Problem::file).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void snapshotsDoNotLeakAcrossInvocationsAndClosedContextsRefuseReuse(@TempDir Path root) throws Exception {
        Path file = write(root, "Source.java", "package initial; class Source {}\n");
        var old = JavaSourceContext.analyze(root, List.of(file));
        Files.writeString(file, "package updated; class Source {}\n");
        assertEquals("initial", old.source(file).facts().packageName());
        try (var current = JavaSourceContext.analyze(root, List.of(file))) {
            assertEquals("updated", current.source(file).facts().packageName());
        }
        old.close();
        assertThrows(IllegalStateException.class, old::sources);
        assertThrows(IllegalStateException.class, () -> old.source(file));
        old.close();
    }

    @Test
    void emptyMissingDuplicateAndEscapedSelectionsAreRefused(@TempDir Path root) throws Exception {
        Path file = write(root, "Source.java", "class Source {}\n");
        assertThrows(java.io.IOException.class, () -> JavaSourceContext.analyze(root, List.of()));
        assertThrows(java.io.IOException.class, () -> JavaSourceContext.analyze(root, List.of(file, file)));
        assertThrows(java.io.IOException.class, () -> JavaSourceContext.analyze(root, List.of(Path.of("Missing.java"))));
        assertThrows(java.io.IOException.class, () -> JavaSourceContext.analyze(root, List.of(Path.of("../Outside.java"))));
        try (var context = JavaSourceContext.analyze(root, List.of(file))) {
            assertThrows(IllegalArgumentException.class, () -> context.source(Path.of("Unselected.java")));
        }
    }

    @Test
    void staticWildcardAndNormalImportsHaveDistinctLocatedFacts(@TempDir Path root) throws Exception {
        Path file = write(root, "Imports.java", "import a.Type;\nimport static a.Type;\nimport static a.Type.*;\nclass Imports {}\n");
        try (var context = JavaSourceContext.analyze(root, List.of(file))) {
            var imports = context.source(file).facts().importFacts();
            assertEquals(3, imports.size());
            assertFalse(imports.get(0).isStatic());
            assertTrue(imports.get(1).isStatic());
            assertFalse(imports.get(1).onDemand());
            assertTrue(imports.get(2).onDemand());
            assertEquals("a.Type.*", imports.get(2).qualifiedName());
            assertEquals(3, imports.get(2).line());
        }
    }

    @Test
    void parserRecoversAfterSyntaxFailureAndRetainsOptionalEmptySemantics() {
        try (var parser = new JavaSourceParser()) {
            assertTrue(parser.parseFiles(List.of()).isEmpty());
            assertEquals(0, parser.taskCount());
            assertThrows(JavaSourceParser.SyntaxException.class, () -> parser.parse("class Broken { void call( }"));
            assertEquals("Repaired", parser.parse("class Repaired {}").getTypeDecls().getFirst()
                    .accept(new com.sun.source.util.SimpleTreeVisitor<String, Void>() {
                        @Override public String visitClass(com.sun.source.tree.ClassTree node, Void ignored) { return node.getSimpleName().toString(); }
                    }, null));
            assertEquals(2, parser.taskCount());
            parser.close();
            assertTrue(parser.parseFiles(List.of()).isEmpty(), "The existing optional empty API remains optional");
            assertThrows(IllegalStateException.class, () -> parser.parse("class Closed {}"));
        }
    }

    private static Path write(Path root, String relative, String text) throws Exception {
        Path file = root.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
        return file;
    }
}
