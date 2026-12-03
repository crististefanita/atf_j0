package atf.governance.jvm;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Inspects actual adjacent declarations; callers select the documented gap policy. */
public final class JavaDeclarationSpacing {
    public enum GapPolicy { BEFORE_LEADING_COMMENTS, ANY_REAL_BLANK }

    private JavaDeclarationSpacing() { }

    public static List<Finding> inspect(JavaSourceFacts facts, String source, GapPolicy policy) {
        Objects.requireNonNull(facts, "source facts");
        Objects.requireNonNull(source, "source text");
        Objects.requireNonNull(policy, "gap policy");
        var result = new ArrayList<Finding>();
        new TreeScanner<Void, Void>() {
            @Override
            public Void visitClass(ClassTree type, Void unused) {
                Tree previous = null;
                for (Tree member : type.getMembers()) {
                    if (previous instanceof MethodTree && member instanceof MethodTree method) {
                        int end = Math.toIntExact(facts.positions().getEndPosition(facts.tree(), previous));
                        int start = Math.toIntExact(facts.positions().getStartPosition(facts.tree(), member));
                        if (end < 0 || start < end || start > source.length()) {
                            throw new IllegalStateException("GOV-METHOD-SPACING: missing declaration positions");
                        }
                        if (!hasBlankLine(source.substring(end, start), policy)) {
                            result.add(new Finding(Math.toIntExact(facts.tree().getLineMap().getLineNumber(start)),
                                    end, method.getName().toString()));
                        }
                    }
                    previous = member;
                }
                return super.visitClass(type, unused);
            }
        }.scan(facts.tree(), null);
        return List.copyOf(result);
    }

    private static boolean hasBlankLine(String gap, GapPolicy policy) {
        // The AST delimits the gap outside declarations. Collapsing comments prevents their internal blanks counting.
        String normalized = gap.replaceAll("(?s)/\\*.*?\\*/", "x").replaceAll("//[^\\r\\n]*", "x")
                .replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        if (policy == GapPolicy.BEFORE_LEADING_COMMENTS) return lines.length > 2 && lines[1].isBlank();
        for (int line = 1; line < lines.length - 1; line++) if (lines[line].isBlank()) return true;
        return false;
    }

    /** Insertion offsets and declaration positions are zero-based UTF-16 offsets into the original source. */
    public record Finding(int line, int insertionOffset, String method) { }
}
