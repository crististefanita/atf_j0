package atf.governance.ownership;

import com.sun.source.tree.Tree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.PrimitiveTypeTree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.LabeledStatementTree;
import com.sun.source.tree.BreakTree;
import com.sun.source.tree.ContinueTree;
import com.sun.source.util.TreeScanner;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Versioned AST identity: comments, formatting and the enclosing implementation name do not become ownership. */
public final class JavaStructureFingerprint {
    public record Value(String sha256, int nodes) { }

    private JavaStructureFingerprint() { }

    public static Value of(Tree tree, String selfName, String qualifiedSelf) {
        var scanner = new Canonical(selfName, qualifiedSelf);
        scanner.scan(tree, null);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(scanner.out.toString().getBytes(StandardCharsets.UTF_8));
            return new Value(HexFormat.of().formatHex(digest), scanner.nodes);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("GOV-LEGACY-FINGERPRINT: SHA-256 is required", impossible);
        }
    }

    private static final class Canonical extends TreeScanner<Void, Void> {
        private final String self;
        private final String qualifiedSelf;
        private final StringBuilder out = new StringBuilder("java-ast-v1;");
        private int nodes;

        private Canonical(String self, String qualifiedSelf) { this.self = self; this.qualifiedSelf = qualifiedSelf; }

        private void value(Object value) {
            String text = String.valueOf(value);
            out.append(text.length()).append(':').append(text).append(';');
        }

        private String name(String value) { return value.equals(self) || value.equals(qualifiedSelf) ? "$SELF" : value; }

        @Override public Void scan(Tree node, Void ignored) {
            if (node == null) { out.append("null;"); return null; }
            nodes++;
            value(node.getKind());
            out.append('(');
            super.scan(node, ignored);
            out.append(')');
            return null;
        }

        @Override public Void visitIdentifier(IdentifierTree node, Void ignored) {
            value(name(node.getName().toString())); return null;
        }

        @Override public Void visitMemberSelect(MemberSelectTree node, Void ignored) {
            if (node.toString().equals(qualifiedSelf)) { value("$SELF"); return null; }
            value(name(node.getIdentifier().toString())); return super.visitMemberSelect(node, ignored);
        }

        @Override public Void visitLiteral(LiteralTree node, Void ignored) {
            Object literal = node.getValue();
            value(literal == null ? "null" : literal.getClass().getName()); value(literal); return null;
        }

        @Override public Void visitClass(ClassTree node, Void ignored) {
            value(name(node.getSimpleName().toString())); return super.visitClass(node, ignored);
        }

        @Override public Void visitMethod(MethodTree node, Void ignored) {
            value(name(node.getName().toString())); return super.visitMethod(node, ignored);
        }

        @Override public Void visitVariable(VariableTree node, Void ignored) {
            value(node.getName()); return super.visitVariable(node, ignored);
        }

        @Override public Void visitModifiers(ModifiersTree node, Void ignored) {
            value(node.getFlags().stream().map(Object::toString).sorted().toList()); return super.visitModifiers(node, ignored);
        }

        @Override public Void visitPrimitiveType(PrimitiveTypeTree node, Void ignored) {
            value(node.getPrimitiveTypeKind()); return null;
        }

        @Override public Void visitTypeParameter(TypeParameterTree node, Void ignored) {
            value(node.getName()); return super.visitTypeParameter(node, ignored);
        }

        @Override public Void visitMemberReference(MemberReferenceTree node, Void ignored) {
            value(node.getMode()); value(node.getName()); return super.visitMemberReference(node, ignored);
        }

        @Override public Void visitLabeledStatement(LabeledStatementTree node, Void ignored) {
            value(node.getLabel()); return super.visitLabeledStatement(node, ignored);
        }

        @Override public Void visitBreak(BreakTree node, Void ignored) { value(node.getLabel()); return null; }

        @Override public Void visitContinue(ContinueTree node, Void ignored) { value(node.getLabel()); return null; }
    }
}
