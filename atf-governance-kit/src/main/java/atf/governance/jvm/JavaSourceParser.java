package atf.governance.jvm;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.Trees;
import com.sun.source.util.SourcePositions;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/** Syntax-only JDK parsing; never analyzes types, processes annotations or loads application classes. */
public final class JavaSourceParser implements AutoCloseable {
    private final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    private final StandardJavaFileManager manager;
    private boolean closed;
    private SourcePositions positions;
    private int taskCount;

    public record SyntaxProblem(Path file, long line, long column, String message) { }

    /** Retains every source-associated diagnostic while preserving the original exception category. */
    public static final class SyntaxException extends IllegalArgumentException {
        private final List<SyntaxProblem> problems;

        private SyntaxException(List<SyntaxProblem> problems) {
            super("GOV-JAVA-SYNTAX: line " + problems.getFirst().line()
                    + ", column " + problems.getFirst().column() + ": " + problems.getFirst().message());
            this.problems = List.copyOf(problems);
        }

        public List<SyntaxProblem> problems() { return problems; }
    }

    public JavaSourceParser() {
        if (compiler == null) throw new IllegalStateException("GOV-JDK: source governance requires a full JDK");
        manager = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8);
    }

    public CompilationUnitTree parse(String source) {
        Objects.requireNonNull(source, "source");
        var input = new SimpleJavaFileObject(URI.create("string:///Governed.java"), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) { return source; }
        };
        return parseInputs(List.of(input)).getFirst();
    }

    public List<CompilationUnitTree> parseFiles(List<Path> files) {
        if (files.isEmpty()) return List.of();
        return parseInputs(manager.getJavaFileObjectsFromPaths(files));
    }

    /** Parses the supplied immutable text snapshots in one task, without rereading the file system. */
    public List<CompilationUnitTree> parseSources(Map<Path, String> sources) {
        Objects.requireNonNull(sources, "sources");
        if (sources.isEmpty()) return List.of();
        var inputs = new ArrayList<JavaFileObject>();
        for (var entry : sources.entrySet()) {
            Path file = Objects.requireNonNull(entry.getKey(), "source path").toAbsolutePath().normalize();
            String text = Objects.requireNonNull(entry.getValue(), "source text");
            inputs.add(new SimpleJavaFileObject(file.toUri(), JavaFileObject.Kind.SOURCE) {
                @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) { return text; }
            });
        }
        return parseInputs(inputs);
    }

    public int taskCount() { return taskCount; }

    public SourcePositions positions() {
        if (positions == null) throw new IllegalStateException("GOV-JAVA-PARSE: parse source before asking for positions");
        return positions;
    }

    private List<CompilationUnitTree> parseInputs(Iterable<? extends JavaFileObject> inputs) {
        if (closed) throw new IllegalStateException("GOV-JAVA-PARSE: parser is closed");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        try {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none", "--class-path", "", "--processor-path", ""), null, inputs);
            taskCount++;
            positions = Trees.instance(task).getSourcePositions();
            var result = new ArrayList<CompilationUnitTree>();
            task.parse().forEach(result::add);
            var errors = diagnostics.getDiagnostics().stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
                    .map(d -> new SyntaxProblem(sourcePath(d.getSource()), d.getLineNumber(), d.getColumnNumber(),
                            d.getMessage(Locale.ROOT))).toList();
            if (!errors.isEmpty()) throw new SyntaxException(errors);
            return List.copyOf(result);
        } catch (IOException failure) {
            throw new IllegalStateException("GOV-JAVA-PARSE: cannot inspect source", failure);
        }
    }

    private static Path sourcePath(JavaFileObject source) {
        if (source == null) return Path.of("Governed.java");
        URI uri = source.toUri();
        if ("file".equalsIgnoreCase(uri.getScheme())) return Path.of(uri).toAbsolutePath().normalize();
        String path = uri.getPath();
        return Path.of(path.substring(path.lastIndexOf('/') + 1));
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        try { manager.close(); }
        catch (IOException failure) { throw new IllegalStateException("GOV-JAVA-PARSE: cannot close parser", failure); }
    }
}
