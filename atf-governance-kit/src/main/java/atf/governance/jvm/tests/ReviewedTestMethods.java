package atf.governance.jvm.tests;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.Tree;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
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
            if (!SourceVersion.isName(annotation) || !annotation.contains("."))
                throw new IllegalArgumentException("TEST-METHOD-PROFILE: use a fully qualified annotation");
        }
    }

    public record Difference(List<String> removed, List<String> unregistered) {
        public Difference { removed = List.copyOf(removed); unregistered = List.copyOf(unregistered); }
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

    private static boolean namedType(Tree tree, String name) {
        return tree instanceof ClassTree type && type.getSimpleName().contentEquals(name);
    }

    private static boolean annotated(ModifiersTree modifiers, String qualified, String simple, boolean visible) {
        return modifiers.getAnnotations().stream().map(value -> value.getAnnotationType().toString())
                .anyMatch(name -> name.equals(qualified) || visible && name.equals(simple));
    }
}
