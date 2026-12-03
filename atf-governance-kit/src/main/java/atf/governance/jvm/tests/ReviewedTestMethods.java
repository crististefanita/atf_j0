package atf.governance.jvm.tests;

import atf.governance.jvm.JavaSourceFacts;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.Tree;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Modifier;

/** Declared methods in concrete top-level test classes. The consumer selects the annotation and class-level convention. */
public final class ReviewedTestMethods {
    private ReviewedTestMethods() { }

    public record Selection(String annotation, boolean publicMethodsOnAnnotatedType) {
        public Selection {
            validateAnnotationName(annotation);
        }
    }

    public record Difference(List<String> removed, List<String> unregistered) {
        public Difference { removed = List.copyOf(removed); unregistered = List.copyOf(unregistered); }
    }

    /** A source annotation with its spelled name, syntax-resolved identity and declaration location. */
    public record AnnotationUse(String rawName, Optional<String> qualifiedName, long line,
                                List<? extends ExpressionTree> arguments) {
        public AnnotationUse {
            arguments = List.copyOf(arguments);
        }

        public boolean matches(String name) {
            return qualifiedName.filter(name::equals).isPresent();
        }
    }

    /** Ownership facts for a top-level or member type. */
    public record TypeDeclaration(String qualifiedName, boolean topLevel, Tree.Kind kind, Set<Modifier> modifiers,
                                  long line, List<AnnotationUse> annotations) {
        public TypeDeclaration {
            modifiers = Set.copyOf(modifiers);
            annotations = List.copyOf(annotations);
        }

        public boolean concrete() {
            return (kind == Tree.Kind.CLASS || kind == Tree.Kind.RECORD || kind == Tree.Kind.ENUM)
                    && !modifiers.contains(Modifier.ABSTRACT);
        }
    }

    /** Direct method syntax. The line starts at the declaration, including preceding annotations. */
    public record MethodDeclaration(TypeDeclaration owner, String name, List<String> parameterTypes, String returnType,
                                    Set<Modifier> modifiers, boolean hasBody, long line, List<AnnotationUse> annotations) {
        public MethodDeclaration {
            parameterTypes = List.copyOf(parameterTypes);
            modifiers = Set.copyOf(modifiers);
            annotations = List.copyOf(annotations);
        }

        public String signature() {
            return name + "(" + String.join(",", parameterTypes) + ")";
        }

        public String identity() {
            return owner.qualifiedName() + '#' + signature();
        }
    }

    /** Stable declared owners and methods, with all source annotation uses in syntax order. */
    public record Projection(List<TypeDeclaration> types, List<MethodDeclaration> methods, List<AnnotationUse> annotations) {
        public Projection {
            types = List.copyOf(types);
            methods = List.copyOf(methods);
            annotations = List.copyOf(annotations);
        }
    }

    /**
     * Projects an existing syntax snapshot. The supplied annotation names give the vocabulary for inferred
     * package and on-demand lookup and for recognizing fully qualified spellings. Ambiguous or unbound
     * names retain their spelling without an identity.
     * Constructors and local or anonymous owners have no projected method identity.
     */
    public static Projection project(JavaSourceFacts facts, Set<String> knownAnnotations) {
        return new JavaMethodProjector(facts, knownAnnotations).project();
    }

    public static Set<String> declared(CompilationUnitTree unit, Selection selection) {
        String annotation = selection.annotation();
        int separator = annotation.lastIndexOf('.');
        String simple = annotation.substring(separator + 1);
        String owner = annotation.substring(0, separator);
        String pkg = unit.getPackageName() == null ? "" : unit.getPackageName().toString();
        List<String> imports = unit.getImports().stream().filter(entry -> !entry.isStatic())
                .map(entry -> entry.getQualifiedIdentifier().toString()).toList();
        boolean otherExplicit = imports.stream().anyMatch(name -> name.endsWith("." + simple) && !name.equals(annotation));
        boolean visible = !otherExplicit && (imports.contains(annotation) || imports.contains(owner + ".*") || pkg.equals(owner));
        boolean topLevelShadow = unit.getTypeDecls().stream().anyMatch(tree -> namedType(tree, simple));
        var identities = new TreeSet<String>();
        for (Tree declaration : unit.getTypeDecls()) {
            if (!(declaration instanceof ClassTree type) || type.getModifiers().getFlags().contains(Modifier.ABSTRACT)) continue;
            boolean useSimple = visible && !topLevelShadow && type.getMembers().stream().noneMatch(tree -> namedType(tree, simple));
            boolean classTest = selection.publicMethodsOnAnnotatedType() && annotated(type.getModifiers(), annotation, simple, useSimple);
            String name = pkg.isEmpty() ? type.getSimpleName().toString() : pkg + "." + type.getSimpleName();
            for (Tree member : type.getMembers()) {
                if (!(member instanceof MethodTree method) || method.getReturnType() == null) continue;
                if (!annotated(method.getModifiers(), annotation, simple, useSimple)
                        && !(classTest && method.getModifiers().getFlags().contains(Modifier.PUBLIC))) continue;
                String parameters = method.getParameters().stream().map(parameter -> parameter.getType().toString())
                        .collect(Collectors.joining(","));
                identities.add(name + "#" + method.getName() + "(" + parameters + ")");
            }
        }
        return Collections.unmodifiableSet(identities);
    }

    public static Difference compare(Collection<String> expected, Collection<String> actual) {
        var before = new TreeSet<>(expected);
        var after = new TreeSet<>(actual);
        return new Difference(before.stream().filter(id -> !after.contains(id)).toList(),
                after.stream().filter(id -> !before.contains(id)).toList());
    }

    static void validateAnnotationName(String annotation) {
        if (!SourceVersion.isName(annotation) || !annotation.contains(".")) {
            throw new IllegalArgumentException("TEST-METHOD-PROFILE: use a fully qualified annotation");
        }
    }

    private static boolean namedType(Tree tree, String name) {
        return tree instanceof ClassTree type && type.getSimpleName().contentEquals(name);
    }

    private static boolean annotated(ModifiersTree modifiers, String qualified, String simple, boolean visible) {
        return modifiers.getAnnotations().stream().map(value -> value.getAnnotationType().toString())
                .anyMatch(name -> name.equals(qualified) || visible && name.equals(simple));
    }
}
