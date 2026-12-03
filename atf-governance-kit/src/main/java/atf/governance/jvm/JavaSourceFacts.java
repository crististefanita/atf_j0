package atf.governance.jvm;

import atf.core.files.AtfJavaSourceReferences;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;

/** Syntax-only facts backed by the JDK and the existing Core lexical scanner. */
public record JavaSourceFacts(CompilationUnitTree tree, String packageName, List<String> imports,
                              String codeOnly, List<Declaration> declarations, String literalMasked,
                              List<Reference> references, SourcePositions positions) {
    public record Declaration(String kind, String name, long start, long end, boolean hasBody) { }
    public record Reference(String name, long line, long start, long end) { }
    public record Import(String qualifiedName, boolean isStatic, boolean onDemand, long line, long start, long end) { }
    public JavaSourceFacts { imports = List.copyOf(imports); declarations = List.copyOf(declarations); references = List.copyOf(references); }
    public static JavaSourceFacts parse(String source) {
        try (var parser = new JavaSourceParser()) {
            return fromParsed(source, parser.parse(source), parser.positions());
        }
    }

    /** Projects an already parsed unit; callers can share one task across an admitted inventory. */
    public static JavaSourceFacts fromParsed(String source, CompilationUnitTree tree, SourcePositions positions) {
            var declarations = new ArrayList<Declaration>();
            var references = new ArrayList<Reference>(); char[] literals = source.toCharArray();
            new TreeScanner<Void, Void>() {
                @Override public Void visitClass(ClassTree node, Void ignored) {
                    declarations.add(new Declaration(node.getKind().name(), node.getSimpleName().toString(),
                        positions.getStartPosition(tree, node), positions.getEndPosition(tree, node), true));
                    return super.visitClass(node, ignored);
                }
                @Override public Void visitMethod(MethodTree node, Void ignored) {
                    declarations.add(new Declaration(node.getKind().name(), node.getName().toString(),
                        positions.getStartPosition(tree, node), positions.getEndPosition(tree, node), node.getBody() != null));
                    return super.visitMethod(node, ignored);
                }
                @Override public Void visitLiteral(LiteralTree node, Void ignored) {
                    long start = positions.getStartPosition(tree, node), end = positions.getEndPosition(tree, node);
                    for (int index = (int) Math.max(0, start); index < Math.min(literals.length, end); index++)
                        if (literals[index] != '\n' && literals[index] != '\r') literals[index] = ' ';
                    return super.visitLiteral(node, ignored);
                }
                @Override public Void visitIdentifier(IdentifierTree node, Void ignored) { reference(node, node.getName().toString()); return super.visitIdentifier(node, ignored); }
                @Override public Void visitMemberSelect(MemberSelectTree node, Void ignored) { reference(node, node.toString()); return super.visitMemberSelect(node, ignored); }
                private void reference(com.sun.source.tree.Tree node, String name) {
                    long start = positions.getStartPosition(tree, node), end = positions.getEndPosition(tree, node);
                    references.add(new Reference(name, start < 0 ? -1 : tree.getLineMap().getLineNumber(start), start, end));
                }
            }.scan(tree, null);
            return new JavaSourceFacts(tree, tree.getPackageName() == null ? "" : tree.getPackageName().toString(),
                tree.getImports().stream().map(node -> node.getQualifiedIdentifier().toString()).toList(),
                AtfJavaSourceReferences.codeOnly(source), declarations, new String(literals), references, positions);
    }

    public List<Import> importFacts() {
        return tree.getImports().stream().map(node -> {
            String qualified = node.getQualifiedIdentifier().toString();
            long start = positions.getStartPosition(tree, node);
            return new Import(qualified, node.isStatic(), qualified.endsWith(".*"),
                    start < 0 ? -1 : tree.getLineMap().getLineNumber(start), start,
                    positions.getEndPosition(tree, node));
        }).toList();
    }
    public boolean containsNamespace(String namespace) { return AtfJavaSourceReferences.containsCodeNamespace(codeOnly, namespace); }
}
