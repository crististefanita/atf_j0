package atf.governance.jvm.references;

import com.sun.source.tree.AnnotatedTypeTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.ParenthesizedTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.UnionTypeTree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;


/** Scope-aware recognition of JDK pauses, raw console access and interruption restoration. No owner policy is imposed. */
public final class JdkExecutionFacts {
    public enum Event { PAUSE, CONSOLE, INTERRUPT_RESTORE }

    private JdkExecutionFacts() { }

    public static List<Event> inspect(CompilationUnitTree unit) {
        var events = new ArrayList<Event>();
        Map<String, String> imports = new HashMap<>();
        Set<String> staticImports = new HashSet<>();
        for (com.sun.source.tree.ImportTree declaration : unit.getImports()) {
            String name = declaration.getQualifiedIdentifier().toString();
            if (declaration.isStatic()) staticImports.add(name);
            else imports.put(name.substring(name.lastIndexOf('.') + 1), name);
        }
        ScopedJavaReferences inspection = new ScopedJavaReferences() {
            private final Deque<int[]> handlers = new ArrayDeque<>();
            private int deferredDepth;

            @Override public Void visitImport(com.sun.source.tree.ImportTree node, Void unused) { return null; }
            @Override public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
                if (rawPause(node, imports, staticImports, this::typeShadowed, this::declaresMethod, this::valueShadowed)) events.add(Event.PAUSE);
                if (!handlers.isEmpty() && handlers.peek()[0] == deferredDepth
                        && currentInterrupt(node, imports, staticImports, this::typeShadowed, this::declaresMethod, this::valueShadowed)) {
                    handlers.peek()[1] = 1;
                }
                return super.visitMethodInvocation(node, unused);
            }
            @Override public Void visitMemberSelect(MemberSelectTree node, Void unused) {
                if ((node.getIdentifier().contentEquals("out") || node.getIdentifier().contentEquals("err"))
                        && jdkValueType(node.getExpression(), "System", "java.lang.System", imports, this::typeShadowed, this::valueShadowed)) events.add(Event.CONSOLE);
                return super.visitMemberSelect(node, unused);
            }
            @Override public Void visitIdentifier(IdentifierTree node, Void unused) {
                String name = node.getName().toString();
                if (Set.of("out", "err").contains(name) && !valueShadowed(name)
                        && importedStatic(staticImports, "java.lang.System", name)) events.add(Event.CONSOLE);
                return null;
            }
            @Override public Void visitCatch(CatchTree node, Void unused) {
                boolean interrupted = interruptedType(node.getParameter().getType(), imports, this::typeShadowed);
                int[] handler = {deferredDepth, 0};
                handlers.push(handler);
                try { return super.visitCatch(node, unused); }
                finally {
                    handlers.pop();
                    if (interrupted && handler[1] == 0) events.add(Event.INTERRUPT_RESTORE);
                }
            }
            @Override public Void visitClass(ClassTree node, Void unused) {
                deferredDepth++;
                try { return super.visitClass(node, unused); } finally { deferredDepth--; }
            }
            @Override public Void visitLambdaExpression(LambdaExpressionTree node, Void unused) {
                deferredDepth++;
                try { return super.visitLambdaExpression(node, unused); } finally { deferredDepth--; }
            }
        };
        inspection.declareTopLevelTypes(unit);
        inspection.scan(unit, null);
        return List.copyOf(events);
    }

    private static boolean rawPause(MethodInvocationTree call, Map<String, String> imports,
                                    Set<String> staticImports, Predicate<String> types, Predicate<String> methods,
                                    Predicate<String> variables) {
        Tree select = call.getMethodSelect();
        if (select instanceof IdentifierTree) {
            return ((IdentifierTree) select).getName().contentEquals("sleep") && !methods.test("sleep")
                    && importedStatic(staticImports, "java.lang.Thread", "sleep");
        }
        if (!(select instanceof MemberSelectTree)) return false;
        MemberSelectTree method = (MemberSelectTree) select;
        if (!method.getIdentifier().contentEquals("sleep")) return false;
        Tree receiver = unwrap(method.getExpression());
        if (jdkValueType(receiver, "Thread", "java.lang.Thread", imports, types, variables)) return true;
        if (receiver instanceof MemberSelectTree) {
            MemberSelectTree unit = (MemberSelectTree) receiver;
            return jdkValueType(unit.getExpression(), "TimeUnit", "java.util.concurrent.TimeUnit", imports, types, variables);
        }
        if (receiver instanceof IdentifierTree) {
            String unit = ((IdentifierTree) receiver).getName().toString();
            return !variables.test(unit) && importedStatic(staticImports, "java.util.concurrent.TimeUnit", unit);
        }
        return false;
    }

    private static boolean interruptedType(Tree type, Map<String, String> imports, Predicate<String> types) {
        if (type instanceof AnnotatedTypeTree) return interruptedType(((AnnotatedTypeTree) type).getUnderlyingType(), imports, types);
        if (type instanceof UnionTypeTree) return ((UnionTypeTree) type).getTypeAlternatives().stream()
                .anyMatch(alternative -> interruptedType(alternative, imports, types));
        return jdkType(type, "InterruptedException", "java.lang.InterruptedException", imports, types);
    }

    private static boolean currentInterrupt(MethodInvocationTree call, Map<String, String> imports,
                                             Set<String> staticImports, Predicate<String> types,
                                             Predicate<String> methods, Predicate<String> variables) {
        Tree select = call.getMethodSelect();
        if (!call.getArguments().isEmpty() || !(select instanceof MemberSelectTree)) return false;
        MemberSelectTree method = (MemberSelectTree) select;
        Tree receiver = unwrap(method.getExpression());
        return method.getIdentifier().contentEquals("interrupt") && receiver instanceof MethodInvocationTree
                && currentThread((MethodInvocationTree) receiver, imports, staticImports, types, methods, variables);
    }

    private static boolean currentThread(MethodInvocationTree call, Map<String, String> imports,
                                         Set<String> staticImports, Predicate<String> types,
                                         Predicate<String> methods, Predicate<String> variables) {
        if (!call.getArguments().isEmpty()) return false;
        Tree select = call.getMethodSelect();
        if (select instanceof IdentifierTree) return ((IdentifierTree) select).getName().contentEquals("currentThread")
                && !methods.test("currentThread") && importedStatic(staticImports, "java.lang.Thread", "currentThread");
        return select instanceof MemberSelectTree && ((MemberSelectTree) select).getIdentifier().contentEquals("currentThread")
                && jdkValueType(((MemberSelectTree) select).getExpression(), "Thread", "java.lang.Thread", imports, types, variables);
    }

    private static boolean importedStatic(Set<String> imports, String owner, String member) {
        return imports.contains(owner + '.' + member) || imports.contains(owner + ".*");
    }

    private static boolean jdkType(Tree expression, String simple, String qualified,
                                   Map<String, String> imports, Predicate<String> types) {
        String name = unwrap(expression).toString();
        return name.equals(qualified) || name.equals(simple) && !types.test(simple)
                && (!imports.containsKey(simple) || imports.get(simple).equals(qualified));
    }

    private static boolean jdkValueType(Tree expression, String simple, String qualified, Map<String, String> imports,
                                        Predicate<String> types, Predicate<String> variables) {
        return jdkType(expression, simple, qualified, imports, types)
                && (!unwrap(expression).toString().equals(simple) || !variables.test(simple));
    }

    private static Tree unwrap(Tree tree) {
        while (tree instanceof ParenthesizedTree) tree = ((ParenthesizedTree) tree).getExpression();
        return tree;
    }

}
