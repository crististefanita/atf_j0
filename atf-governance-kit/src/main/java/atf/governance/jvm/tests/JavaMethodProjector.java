package atf.governance.jvm.tests;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaTestDeclarations;
import atf.governance.jvm.tests.ReviewedTestMethods.AnnotationUse;
import atf.governance.jvm.tests.ReviewedTestMethods.MethodDeclaration;
import atf.governance.jvm.tests.ReviewedTestMethods.Projection;
import atf.governance.jvm.tests.ReviewedTestMethods.TypeDeclaration;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.util.TreePathScanner;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Projects a syntax tree with the lexical names available at each declaration. */
final class JavaMethodProjector extends TreePathScanner<Void, JavaMethodProjector.Scope> {
    private final JavaSourceFacts facts;
    private final AnnotationNames names;
    private final List<TypeDeclaration> types = new ArrayList<>();
    private final List<MethodDeclaration> methods = new ArrayList<>();
    private final List<AnnotationUse> annotations = new ArrayList<>();

    JavaMethodProjector(JavaSourceFacts facts, Set<String> knownAnnotations) {
        this.facts = facts;
        names = new AnnotationNames(facts, knownAnnotations);
    }

    Projection project() {
        var bindings = new HashMap<String, String>();
        bindTypes(facts.tree().getTypeDecls(), facts.packageName(), bindings);
        scan(facts.tree(), new Scope(null, bindings));
        return new Projection(types, methods, annotations);
    }

    @Override public Void visitClass(ClassTree node, Scope enclosing) {
        Tree parent = getCurrentPath().getParentPath().getLeaf();
        boolean topLevel = parent instanceof CompilationUnitTree;
        String simple = node.getSimpleName().toString();
        TypeDeclaration owner = null;
        if (topLevel || parent instanceof ClassTree && enclosing.owner() != null) {
            String prefix = topLevel ? facts.packageName() : enclosing.owner().qualifiedName();
            owner = new TypeDeclaration(qualify(prefix, simple), topLevel, node.getKind(),
                    node.getModifiers().getFlags(), line(node), declaredAnnotations(node.getModifiers(), enclosing));
            types.add(owner);
        }

        var bindings = new HashMap<>(enclosing.bindings());
        String qualifiedOwner = owner == null ? null : owner.qualifiedName();
        if (!simple.isEmpty()) {
            bindings.put(simple, qualifiedOwner == null ? "" : qualifiedOwner);
        }
        bindTypes(node.getMembers(), qualifiedOwner, bindings);
        var members = new Scope(owner, bindings).withTypeParameters(node.getTypeParameters());

        scan(node.getModifiers(), enclosing);
        scan(node.getTypeParameters(), members);
        scan(node.getExtendsClause(), members);
        scan(node.getImplementsClause(), members);
        scan(node.getPermitsClause(), members);
        scan(node.getMembers(), members);
        return null;
    }

    @Override public Void visitMethod(MethodTree method, Scope enclosing) {
        var scope = enclosing.withTypeParameters(method.getTypeParameters());
        if (scope.owner() != null && method.getReturnType() != null) {
            methods.add(new MethodDeclaration(scope.owner(), method.getName().toString(),
                    method.getParameters().stream().map(parameter -> parameter.getType().toString()).toList(),
                    method.getReturnType().toString(), method.getModifiers().getFlags(), method.getBody() != null,
                    line(method), declaredAnnotations(method.getModifiers(), scope)));
        }
        return super.visitMethod(method, scope);
    }

    @Override public Void visitBlock(BlockTree block, Scope enclosing) {
        Scope scope = enclosing;
        for (var statement : block.getStatements()) {
            scan(statement, scope);
            if (statement instanceof ClassTree type) {
                scope = scope.withShadow(type.getSimpleName().toString());
            }
        }
        return null;
    }

    @Override public Void visitAnnotation(AnnotationTree annotation, Scope scope) {
        annotations.add(describe(annotation, scope));
        return super.visitAnnotation(annotation, scope);
    }

    private List<AnnotationUse> declaredAnnotations(ModifiersTree modifiers, Scope scope) {
        return modifiers.getAnnotations().stream().map(annotation -> describe(annotation, scope)).toList();
    }

    private AnnotationUse describe(AnnotationTree annotation, Scope scope) {
        String raw = annotation.getAnnotationType().toString();
        return new AnnotationUse(raw, names.resolve(raw, scope.bindings()), line(annotation), annotation.getArguments());
    }

    private long line(Tree declaration) {
        long start = facts.positions().getStartPosition(facts.tree(), declaration);
        return start < 0 ? -1 : facts.tree().getLineMap().getLineNumber(start);
    }

    private static void bindTypes(List<? extends Tree> declarations, String owner, Map<String, String> bindings) {
        var seen = new HashSet<String>();
        for (Tree declaration : declarations) {
            if (!(declaration instanceof ClassTree type)) {
                continue;
            }
            String simple = type.getSimpleName().toString();
            bindings.put(simple, owner == null || !seen.add(simple) ? "" : qualify(owner, simple));
        }
    }

    private static String qualify(String owner, String name) {
        return owner.isEmpty() ? name : owner + '.' + name;
    }

    record Scope(TypeDeclaration owner, Map<String, String> bindings) {
        private Scope withTypeParameters(List<? extends TypeParameterTree> parameters) {
            if (parameters.isEmpty()) {
                return this;
            }
            var scope = new HashMap<>(bindings);
            for (var parameter : parameters) {
                scope.put(parameter.getName().toString(), "");
            }
            return new Scope(owner, scope);
        }

        private Scope withShadow(String simple) {
            var scope = new HashMap<>(bindings);
            scope.put(simple, "");
            return new Scope(owner, scope);
        }
    }

    private static final class AnnotationNames {
        private final JavaTestDeclarations.Unit unit;
        private final Map<String, String> vocabulary = new HashMap<>();
        private final Map<String, Set<String>> explicit = new HashMap<>();

        private AnnotationNames(JavaSourceFacts facts, Set<String> knownAnnotations) {
            for (String annotation : knownAnnotations) {
                ReviewedTestMethods.validateAnnotationName(annotation);
                vocabulary.put(annotation, annotation);
            }
            var onDemand = new ArrayList<>(List.of("java.lang"));
            for (var entry : facts.importFacts()) {
                if (entry.onDemand()) {
                    onDemand.add(entry.qualifiedName().substring(0, entry.qualifiedName().length() - 2));
                    continue;
                }
                String qualified = entry.qualifiedName();
                String simple = qualified.substring(qualified.lastIndexOf('.') + 1);
                explicit.computeIfAbsent(simple, key -> new HashSet<>()).add(qualified);
            }
            unit = new JavaTestDeclarations.Unit(facts.packageName(), Map.of(), onDemand, "", List.of());
        }

        private Optional<String> resolve(String raw, Map<String, String> bindings) {
            int dot = raw.indexOf('.');
            String first = dot < 0 ? raw : raw.substring(0, dot);
            String suffix = dot < 0 ? "" : raw.substring(dot);
            String lexical = bindings.get(first);
            if (lexical != null) {
                return lexical.isEmpty() ? Optional.empty() : Optional.of(lexical + suffix);
            }
            var imports = explicit.get(first);
            if (imports != null) {
                return imports.size() == 1 ? Optional.of(imports.iterator().next() + suffix) : Optional.empty();
            }
            if (dot >= 0) {
                return Optional.ofNullable(vocabulary.get(raw));
            }
            try {
                return Optional.ofNullable(vocabulary.get(unit.qualified(raw, vocabulary)));
            } catch (IllegalArgumentException ambiguousOnDemandName) {
                return Optional.empty();
            }
        }
    }
}
