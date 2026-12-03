package atf.api.tests.governance.source;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.Trees;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** Parses declarations without resolving dependencies; examples and method bodies are not declarations. */
public final class JavaMethodSpacing {
    private JavaMethodSpacing() { }

    /** A zero-based insertion offset follows the preceding declaration, before comments or annotations. */
    public record Finding(int line, int insertionOffset, String method) { }

    public static List<Finding> inspect(String source) throws IOException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IOException("Method-spacing governance requires a full JDK");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///Spacing.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) { return source; }
        };
        var findings = new ArrayList<Finding>();
        try (var manager = compiler.getStandardFileManager(diagnostics, null, null)) {
            var task = (JavacTask) compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none"), null, List.of(file));
            var positions = Trees.instance(task).getSourcePositions();
            for (var unit : task.parse()) {
                new TreeScanner<Void, Void>() {
                    @Override
                    public Void visitClass(ClassTree type, Void unused) {
                        Tree previous = null;
                        for (Tree member : type.getMembers()) {
                            if (previous instanceof MethodTree && member instanceof MethodTree method) {
                                int end = Math.toIntExact(positions.getEndPosition(unit, previous));
                                int start = Math.toIntExact(positions.getStartPosition(unit, member));
                                if (end < 0 || start < end) throw new IllegalStateException("Missing declaration positions");
                                if (!hasBlankLine(source.substring(end, start))) {
                                    findings.add(new Finding(Math.toIntExact(unit.getLineMap().getLineNumber(start)),
                                            end, method.getName().toString()));
                                }
                            }
                            previous = member;
                        }
                        return super.visitClass(type, unused);
                    }
                }.scan(unit, null);
            }
        }
        var errors = diagnostics.getDiagnostics().stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR).toList();
        if (!errors.isEmpty()) throw new IOException("Cannot parse Java source for spacing: " + errors);
        return List.copyOf(findings);
    }

    private static boolean hasBlankLine(String gap) {
        String normalized = gap.replaceAll("(?s)/\\*.*?\\*/", "x").replaceAll("//[^\\r\\n]*", "x")
                .replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        for (int line = 1; line < lines.length - 1; line++) {
            if (lines[line].isBlank()) return true;
        }
        return false;
    }
}
