package atf.governance.jvm.references;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.BlockTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.EnhancedForLoopTree;
import com.sun.source.tree.ForLoopTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.InstanceOfTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.NewArrayTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TypeCastTree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.TryTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.TreePath;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;


/** Lexical type-position and lexical-scope facts over an already parsed Java unit; no compiler or type resolution. */
public class ScopedJavaReferences extends TreePathScanner<Void, Void> {
    private final Set<String> names = new HashSet<>();
    private final Deque<Scope> scopes = new ArrayDeque<>();

    protected ScopedJavaReferences() { scopes.push(new Scope()); }

    public static Set<String> simpleTypes(CompilationUnitTree unit) {
        var references = new ScopedJavaReferences();
        references.scan(unit, null);
        return Set.copyOf(references.names);
    }

    @Override public Void visitImport(com.sun.source.tree.ImportTree declaration, Void unused) { return null; }

    protected final void declareTopLevelTypes(CompilationUnitTree unit) {
        for (Tree declaration : unit.getTypeDecls()) if (declaration instanceof ClassTree type)
            scopes.peek().types.add(type.getSimpleName().toString());
    }

    private void type(Tree tree) {
        if (tree == null) return;
        new TreeScanner<Void, Void>() {
            @Override public Void visitIdentifier(IdentifierTree identifier, Void unused) {
                String name = identifier.getName().toString();
                if (!typeShadowed(name)) names.add(name);
                return null;
            }
        }.scan(tree, null);
    }

    @Override public Void visitVariable(VariableTree node, Void unused) {
        scopes.peek().variables.add(node.getName().toString());
        type(node.getType());
        return super.visitVariable(node, unused);
    }

    @Override public Void visitMethod(MethodTree node, Void unused) {
        Scope scope = new Scope();
        node.getTypeParameters().forEach(parameter -> scope.types.add(parameter.getName().toString()));
        node.getParameters().forEach(parameter -> scope.variables.add(parameter.getName().toString()));
        scopes.push(scope);
        try {
            type(node.getReturnType());
            node.getThrows().forEach(this::type);
            return super.visitMethod(node, unused);
        } finally { scopes.pop(); }
    }

    @Override public Void visitClass(ClassTree node, Void unused) {
        String name = node.getSimpleName().toString();
        if (getCurrentPath().getParentPath() != null
                && getCurrentPath().getParentPath().getLeaf() instanceof BlockTree) scopes.peek().types.add(name);
        Scope scope = new Scope();
        scope.types.add(name);
        node.getTypeParameters().forEach(parameter -> scope.types.add(parameter.getName().toString()));
        for (Tree member : node.getMembers()) {
            if (member instanceof ClassTree) scope.types.add(((ClassTree) member).getSimpleName().toString());
            if (member instanceof VariableTree) scope.variables.add(((VariableTree) member).getName().toString());
        }
        scopes.push(scope);
        try {
            type(node.getExtendsClause());
            node.getImplementsClause().forEach(this::type);
            return super.visitClass(node, unused);
        } finally { scopes.pop(); }
    }

    @Override public Void visitNewClass(NewClassTree node, Void unused) {
        type(node.getIdentifier());
        node.getTypeArguments().forEach(this::type);
        return super.visitNewClass(node, unused);
    }

    @Override public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
        node.getTypeArguments().forEach(this::type);
        return super.visitMethodInvocation(node, unused);
    }

    @Override public Void visitNewArray(NewArrayTree node, Void unused) {
        type(node.getType());
        return super.visitNewArray(node, unused);
    }

    @Override public Void visitTypeCast(TypeCastTree node, Void unused) {
        type(node.getType());
        return super.visitTypeCast(node, unused);
    }

    @Override public Void visitInstanceOf(InstanceOfTree node, Void unused) {
        type(node.getType());
        return super.visitInstanceOf(node, unused);
    }

    @Override public Void visitAnnotation(AnnotationTree node, Void unused) {
        type(node.getAnnotationType());
        return super.visitAnnotation(node, unused);
    }

    @Override public Void visitTypeParameter(TypeParameterTree node, Void unused) {
        node.getBounds().forEach(this::type);
        return super.visitTypeParameter(node, unused);
    }

    @Override public Void visitMemberSelect(MemberSelectTree node, Void unused) {
        if (node.getIdentifier().contentEquals("class")) type(node.getExpression());
        else expressionType(node.getExpression());
        return super.visitMemberSelect(node, unused);
    }

    @Override public Void visitMemberReference(MemberReferenceTree node, Void unused) {
        expressionType(node.getQualifierExpression());
        if (node.getTypeArguments() != null) node.getTypeArguments().forEach(this::type);
        return super.visitMemberReference(node, unused);
    }

    @Override public Void visitBlock(BlockTree node, Void unused) {
        scopes.push(new Scope());
        try { return super.visitBlock(node, unused); } finally { scopes.pop(); }
    }

    @Override public Void visitForLoop(ForLoopTree node, Void unused) {
        scopes.push(new Scope());
        try { return super.visitForLoop(node, unused); } finally { scopes.pop(); }
    }

    @Override public Void visitEnhancedForLoop(EnhancedForLoopTree node, Void unused) {
        scan(node.getExpression(), unused);
        Scope scope = new Scope();
        scope.variables.add(node.getVariable().getName().toString());
        scopes.push(scope);
        try {
            scan(node.getVariable(), unused);
            scan(node.getStatement(), unused);
        } finally { scopes.pop(); }
        return null;
    }

    @Override public Void visitCatch(CatchTree node, Void unused) {
        scopes.push(new Scope());
        try { return super.visitCatch(node, unused); } finally { scopes.pop(); }
    }

    @Override public Void visitLambdaExpression(LambdaExpressionTree node, Void unused) {
        scopes.push(new Scope());
        try { return super.visitLambdaExpression(node, unused); } finally { scopes.pop(); }
    }

    @Override public Void visitTry(TryTree node, Void unused) {
        scopes.push(new Scope());
        try {
            scan(node.getResources(), unused);
            scan(node.getBlock(), unused);
        } finally { scopes.pop(); }
        scan(node.getCatches(), unused);
        scan(node.getFinallyBlock(), unused);
        return null;
    }

    private void expressionType(Tree expression) {
        if (expression instanceof IdentifierTree) {
            String name = ((IdentifierTree) expression).getName().toString();
            if (!typeShadowed(name) && scopes.stream().noneMatch(scope -> scope.variables.contains(name))) names.add(name);
        } else if (expression.getKind() == Tree.Kind.ARRAY_TYPE || expression.getKind() == Tree.Kind.PARAMETERIZED_TYPE
                || expression.getKind() == Tree.Kind.ANNOTATED_TYPE) type(expression);
    }

    protected final boolean typeShadowed(String name) {
        return scopes.stream().anyMatch(scope -> scope.types.contains(name));
    }

    protected final boolean valueShadowed(String name) {
        return scopes.stream().anyMatch(scope -> scope.variables.contains(name));
    }

    protected final boolean declaresMethod(String name) {
        for (TreePath path = getCurrentPath(); path != null; path = path.getParentPath()) {
            if (!(path.getLeaf() instanceof ClassTree)) continue;
            for (Tree member : ((ClassTree) path.getLeaf()).getMembers()) {
                if (member instanceof MethodTree && ((MethodTree) member).getName().contentEquals(name)) return true;
            }
        }
        return false;
    }

    private static final class Scope {
        final Set<String> types = new HashSet<>();
        final Set<String> variables = new HashSet<>();
    }
}
