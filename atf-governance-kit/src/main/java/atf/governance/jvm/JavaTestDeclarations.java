package atf.governance.jvm;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.element.Modifier;

/** Declarative annotation, executable and literal selector facts without loading consumer classes. */
public final class JavaTestDeclarations {
    private JavaTestDeclarations() { }

    public static Unit describe(JavaSourceFacts facts, Set<String> selectorAnnotations) {
        return describe(facts.tree(), selectorAnnotations);
    }

    public static Unit describe(CompilationUnitTree tree, Set<String> selectorAnnotations) {
        String owner = tree.getPackageName() == null ? "" : tree.getPackageName().toString();
        var imports = new LinkedHashMap<String, String>();
        var wildcards = new ArrayList<String>();
        StringBuilder header = new StringBuilder(owner.isEmpty() ? "" : "package " + owner + ";\n");
        for (var declaration : tree.getImports()) {
            String name = declaration.getQualifiedIdentifier().toString();
            header.append(declaration).append('\n');
            if (name.endsWith(".*")) wildcards.add(name.substring(0, name.length() - 2));
            else imports.put(name.substring(name.lastIndexOf('.') + 1), name);
        }
        var types = tree.getTypeDecls().stream().filter(ClassTree.class::isInstance)
                .map(ClassTree.class::cast).map(type -> describe(type, selectorAnnotations)).toList();
        return new Unit(owner, imports, wildcards, header.toString(), types);
    }

    private static Type describe(ClassTree tree, Set<String> selectorAnnotations) {
        var annotations = tree.getModifiers().getAnnotations().stream().map(value -> value.getAnnotationType().toString()).toList();
        var methods = new ArrayList<List<String>>();
        var nested = new ArrayList<Type>();
        for (var member : tree.getMembers()) {
            if (member instanceof MethodTree method)
                methods.add(method.getModifiers().getAnnotations().stream().map(value -> value.getAnnotationType().toString()).toList());
            else if (member instanceof ClassTree type) nested.add(describe(type, selectorAnnotations));
        }
        return new Type(tree.getSimpleName().toString(), tree.getKind(), tree.getModifiers().getFlags(),
                annotations, methods, nested, tree.getKind() == Tree.Kind.ANNOTATION_TYPE ? tree.toString() : "",
                selectors(tree, selectorAnnotations));
    }

    public static Map<String, Definition> annotations(Collection<Unit> units) {
        var result = new LinkedHashMap<String, Definition>();
        for (Unit unit : units) for (Type type : unit.types()) collect(unit, type, unit.packageName(), result);
        return Map.copyOf(result);
    }

    private static void collect(Unit unit, Type type, String owner, Map<String, Definition> result) {
        String name = owner.isEmpty() ? type.name() : owner + "." + type.name();
        if (type.kind() == Tree.Kind.ANNOTATION_TYPE) {
            Unit context = unit;
            if (!owner.equals(unit.packageName())) {
                var wildcards = new ArrayList<>(unit.wildcards());
                wildcards.add(owner);
                context = new Unit(unit.packageName(), unit.imports(), wildcards,
                        unit.header() + "import " + owner + ".*;\n", List.of(type));
            }
            if (result.putIfAbsent(name, new Definition(context, type)) != null)
                throw new IllegalArgumentException("GOV-ANNOTATION-DUPLICATE: " + name);
        }
        for (Type nested : type.nested()) collect(unit, nested, name, result);
    }

    public static List<String> resolve(Type type, Unit unit, Map<String, Definition> definitions, Set<String> terminals) {
        return resolve(type, unit, definitions, terminals, new HashSet<>());
    }

    private static List<String> resolve(Type type, Unit unit, Map<String, Definition> definitions,
                                        Set<String> terminals, Set<String> resolving) {
        var result = new ArrayList<String>();
        for (String name : type.annotations()) {
            String terminal = "@" + simple(name);
            if (terminals.contains(terminal)) { result.add(terminal); continue; }
            String qualified = unit.qualified(name, definitions);
            Definition composed = definitions.get(qualified);
            if (composed != null && resolving.add(qualified)) {
                try { result.addAll(resolve(composed.type(), composed.unit(), definitions, terminals, resolving)); }
                finally { resolving.remove(qualified); }
            }
        }
        return List.copyOf(result);
    }

    public static boolean executable(Type type, Set<String> suiteAnnotations, Set<String> methodAnnotations,
                                      String nestedAnnotation) {
        if (!type.concrete()) return false;
        if (type.annotations().stream().map(JavaTestDeclarations::simple).anyMatch(suiteAnnotations::contains)) return true;
        if (type.methods().stream().flatMap(List::stream).map(JavaTestDeclarations::simple).anyMatch(methodAnnotations::contains)) return true;
        return type.nested().stream().anyMatch(nested -> nested.annotations().stream()
                .map(JavaTestDeclarations::simple).anyMatch(nestedAnnotation::equals)
                && executable(nested, suiteAnnotations, methodAnnotations, nestedAnnotation));
    }

    private static Map<String, List<String>> selectors(ClassTree tree, Set<String> names) {
        var result = new LinkedHashMap<String, List<String>>();
        for (var annotation : tree.getModifiers().getAnnotations()) {
            String name = simple(annotation.getAnnotationType().toString());
            if (!names.contains(name)) continue;
            var values = new ArrayList<String>();
            for (var argument : annotation.getArguments()) selectorValues(argument, values);
            if (result.put(name, List.copyOf(values)) != null) throw new IllegalArgumentException("Duplicate suite selector: " + name);
        }
        return Map.copyOf(result);
    }

    private static void selectorValues(com.sun.source.tree.ExpressionTree expression, List<String> values) {
        if (expression instanceof com.sun.source.tree.AssignmentTree named) selectorValues(named.getExpression(), values);
        else if (expression instanceof com.sun.source.tree.NewArrayTree array) {
            if (array.getInitializers() != null) array.getInitializers().forEach(value -> selectorValues(value, values));
        } else if (expression instanceof com.sun.source.tree.LiteralTree literal && literal.getValue() instanceof String value) values.add(value);
        else if (expression instanceof com.sun.source.tree.MemberSelectTree member && member.getIdentifier().contentEquals("class")) values.add(member.getExpression().toString());
        else throw new IllegalArgumentException("Suite selector requires explicit string or class literals: " + expression);
    }

    private static String simple(String name) { return name.substring(name.lastIndexOf('.') + 1); }

    public record Type(String name, Tree.Kind kind, Set<Modifier> modifiers, List<String> annotations,
                       List<List<String>> methods, List<Type> nested, String annotationSource, Map<String, List<String>> selectors) {
        public Type {
            modifiers = Set.copyOf(modifiers); annotations = List.copyOf(annotations);
            methods = methods.stream().map(List::copyOf).toList(); nested = List.copyOf(nested);
            selectors = selectors.entrySet().stream().collect(java.util.stream.Collectors.toUnmodifiableMap(Map.Entry::getKey, item -> List.copyOf(item.getValue())));
        }

        public boolean concrete() {
            return (kind == Tree.Kind.CLASS || kind == Tree.Kind.RECORD || kind == Tree.Kind.ENUM) && !modifiers.contains(Modifier.ABSTRACT);
        }
    }

    public record Unit(String packageName, Map<String, String> imports, List<String> wildcards, String header, List<Type> types) {
        public Unit { imports = Map.copyOf(imports); wildcards = List.copyOf(wildcards); types = List.copyOf(types); }

        public String qualified(String name, Map<String, ?> known) {
            if (name.contains(".")) return name;
            if (imports.containsKey(name)) return imports.get(name);
            String local = packageName.isEmpty() ? name : packageName + "." + name;
            if (known.containsKey(local)) return local;
            var matches = wildcards.stream().map(prefix -> prefix + "." + name).filter(known::containsKey).distinct().toList();
            if (matches.size() > 1) throw new IllegalArgumentException("GOV-ANNOTATION-AMBIGUOUS: " + name);
            return matches.isEmpty() ? local : matches.getFirst();
        }
    }

    public record Definition(Unit unit, Type type) { }
}
