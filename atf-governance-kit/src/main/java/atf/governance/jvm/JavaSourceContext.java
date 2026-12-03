package atf.governance.jvm;

import atf.governance.ProjectScope;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** One required source inventory, one text snapshot and one syntax-only compiler task per invocation. */
public final class JavaSourceContext implements AutoCloseable {
    public record Source(Path path, Path relativePath, String text, JavaSourceFacts facts) { }
    public record Problem(Path file, long line, long column, String message) { }

    public static final class AnalysisException extends IllegalArgumentException {
        private final List<Problem> problems;

        private AnalysisException(List<Problem> problems, Throwable cause) {
            super("GOV-JAVA-SYNTAX: " + problems.stream().map(p -> p.file() + ":" + p.line() + ":" + p.column()
                    + ": " + p.message()).collect(java.util.stream.Collectors.joining("; "))
                    + " | Hint: repair the named source files and rerun the same required inventory.", cause);
            this.problems = List.copyOf(problems);
        }

        public List<Problem> problems() { return problems; }
    }

    private final Path root;
    private final List<Source> sources;
    private final Map<Path, Source> byPath;
    private final int taskCount;
    private boolean closed;

    private JavaSourceContext(Path root, List<Source> sources, int taskCount) {
        this.root = root;
        this.sources = List.copyOf(sources);
        var indexed = new LinkedHashMap<Path, Source>();
        for (Source source : sources) indexed.put(source.path(), source);
        this.byPath = Map.copyOf(indexed);
        this.taskCount = taskCount;
    }

    public static JavaSourceContext analyze(Path project, Collection<Path> selected) throws IOException {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(selected, "selected sources");
        Path root = project.toAbsolutePath().normalize();
        var selections = new ArrayList<String>();
        for (Path input : selected) {
            Objects.requireNonNull(input, "source path");
            Path file = input.isAbsolute() ? input.normalize() : root.resolve(input).normalize();
            if (!file.startsWith(root) || file.equals(root)) throw new IOException("GOV-SCOPE: source must belong to project: " + input);
            selections.add(root.relativize(file).toString().replace('\\', '/'));
        }
        ProjectScope scope = ProjectScope.required(root, selections);
        var text = new LinkedHashMap<Path, String>();
        for (Path file : scope.files()) text.put(file, Files.readString(file));
        try (var parser = new JavaSourceParser()) {
            final List<com.sun.source.tree.CompilationUnitTree> units;
            try {
                units = parser.parseSources(text);
            } catch (JavaSourceParser.SyntaxException invalid) {
                var problems = invalid.problems().stream().map(p -> new Problem(
                        p.file().isAbsolute() && p.file().startsWith(root) ? root.relativize(p.file()) : p.file(),
                        p.line(), p.column(), p.message())).toList();
                throw new AnalysisException(problems, invalid);
            }
            var sources = new ArrayList<Source>();
            var admitted = new java.util.HashSet<Path>();
            for (var unit : units) {
                Path file = Path.of(unit.getSourceFile().toUri()).toAbsolutePath().normalize();
                String content = text.get(file);
                if (content == null || !admitted.add(file)) throw new IllegalStateException("GOV-SOURCE-POPULATION: parsed source is missing, duplicated or unadmitted: " + file);
                sources.add(new Source(file, root.relativize(file), content,
                        JavaSourceFacts.fromParsed(content, unit, parser.positions())));
            }
            if (sources.size() != scope.files().size()) throw new IllegalStateException("GOV-SOURCE-POPULATION: every admitted file must produce one syntax unit");
            return new JavaSourceContext(root, sources, parser.taskCount());
        }
    }

    public Path root() { requireOpen(); return root; }

    public List<Source> sources() { requireOpen(); return sources; }

    public Source source(Path file) {
        requireOpen();
        Path absolute = file.isAbsolute() ? file.normalize() : root.resolve(file).normalize();
        Source source = byPath.get(absolute);
        if (source == null) throw new IllegalArgumentException("GOV-SOURCE-ADMISSION: source was not admitted: " + file);
        return source;
    }

    public int taskCount() { requireOpen(); return taskCount; }

    private void requireOpen() {
        if (closed) throw new IllegalStateException("GOV-SOURCE-CONTEXT: context is closed; create a fresh admitted invocation");
    }

    @Override public void close() { closed = true; }
}
