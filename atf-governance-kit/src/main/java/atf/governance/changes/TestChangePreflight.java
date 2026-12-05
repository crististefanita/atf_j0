package atf.governance.changes;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.maven.MavenProject;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import javax.lang.model.element.Modifier;

final class TestChangePreflight {
    private static final Pattern MAVEN_PROJECTS = Pattern.compile("(?:^|\\s)(?:-pl|--projects)(?:=|\\s+)(\\S+)");
    private static final Pattern DOTNET_PROJECT = Pattern.compile("^dotnet test\\s+(\\S+\\.csproj)(?:\\s|$)");
    private static final Set<String> JUPITER_TESTS = Set.of("Test", "ParameterizedTest", "RepeatedTest",
            "TestFactory", "TestTemplate");

    private TestChangePreflight() { }

    static void validate(Path root, TestChangeGate.Result result) throws IOException {
        for (var control : result.controls()) {
            var extra = new TreeSet<>(control.paths());
            extra.removeAll(result.changedPaths());
            if (!extra.isEmpty()) throw rejected(control, "remove paths outside the protected diff " + extra);
            var selection = NativeChangeReports.selection(control.proof());
            if (selection.runner() == NativeChangeReports.Runner.SUREFIRE) {
                validateMaven(root, control, selection.required());
            } else if (selection.runner() == NativeChangeReports.Runner.TRX) {
                var project = DOTNET_PROJECT.matcher(control.proof());
                if (!project.find())
                    throw rejected(control, "name the literal test project immediately after dotnet test");
                requireProject(root, project.group(1), control);
            } else {
                requireProject(root, selection.declared(), control);
            }
        }
    }

    private static void validateMaven(Path root, TestChangeControl control, Set<String> selectors) throws IOException {
        var option = MAVEN_PROJECTS.matcher(control.proof());
        List<Path> modules = new ArrayList<>();
        if (option.find()) {
            for (String module : option.group(1).split(",", -1)) modules.add(requireProject(root, module + "/pom.xml", control));
            if (option.find()) throw rejected(control, "declare the selected Maven projects once");
        } else {
            modules.add(requireProject(root, "pom.xml", control));
        }
        var owners = new ArrayList<Owner>();
        for (Path module : modules) {
            for (Path source : sources(module, control)) {
                if (selectors.stream().noneMatch(selector -> source.getFileName().toString().equals(simple(selector) + ".java"))) continue;
                try {
                    var facts = JavaSourceFacts.parse(Files.readString(source));
                    for (var declaration : facts.tree().getTypeDecls()) {
                        if (declaration instanceof ClassTree type) {
                            String name = type.getSimpleName().toString();
                            String qualified = facts.packageName().isEmpty() ? name : facts.packageName() + "." + name;
                            owners.add(new Owner(qualified, hasTest(facts, type)));
                        }
                    }
                } catch (IllegalArgumentException invalid) {
                    throw rejected(control, "repair the Java syntax in " + root.relativize(source));
                }
            }
        }
        for (String selector : new TreeSet<>(selectors)) {
            var matches = owners.stream().filter(owner -> owner.name().equals(selector)
                    || (!selector.contains(".") && simple(owner.name()).equals(selector))).toList();
            if (matches.size() != 1 || !matches.getFirst().hasTest())
                throw rejected(control, "resolve " + selector + " to one Maven test class with a directly declared JUnit test");
        }
    }

    private static List<Path> sources(Path pom, TestChangeControl control) throws IOException {
        try {
            Path module = pom.getParent();
            var project = MavenProject.read(pom);
            String relative = project.declaresSourceDirectory(true) ? project.testSourceDirectory() : "src/test/java";
            var source = SourceRoot.admit(module, module, relative, true);
            return SourceInventory.files(module, List.of(source));
        } catch (Exception invalid) {
            throw rejected(control, "restore a literal Maven test source inventory for " + pom.getParent().getFileName()
                    + " (" + invalid.getMessage() + ")");
        }
    }

    private static boolean hasTest(JavaSourceFacts facts, ClassTree type) {
        if (type.getModifiers().getFlags().contains(Modifier.ABSTRACT)) return false;
        return type.getMembers().stream().filter(MethodTree.class::isInstance).map(MethodTree.class::cast)
                .filter(method -> method.getBody() != null && !method.getModifiers().getFlags().contains(Modifier.STATIC))
                .flatMap(method -> method.getModifiers().getAnnotations().stream())
                .map(annotation -> annotation.getAnnotationType().toString()).anyMatch(name -> junitAnnotation(facts, name));
    }

    private static boolean junitAnnotation(JavaSourceFacts facts, String name) {
        String simple = simple(name);
        if (!JUPITER_TESTS.contains(simple)) return false;
        if (name.contains(".")) return junitPackage(name);
        var explicit = facts.imports().stream().filter(entry -> entry.endsWith("." + name)).toList();
        if (!explicit.isEmpty()) return explicit.size() == 1 && junitPackage(explicit.getFirst());
        return facts.imports().contains("org.junit.jupiter.api.*") || facts.imports().contains("org.junit.jupiter.params.*")
                || facts.imports().contains("org.junit.*") && name.equals("Test");
    }

    private static boolean junitPackage(String name) {
        return name.startsWith("org.junit.jupiter.api.") || name.equals("org.junit.jupiter.params.ParameterizedTest")
                || name.equals("org.junit.Test");
    }

    private static Path requireProject(Path root, String relative, TestChangeControl control) throws IOException {
        if (!TestChangeRegister.exactPath(relative)) throw rejected(control, "use a literal repository-relative project path");
        Path project = root.resolve(relative);
        if (!Files.isRegularFile(project) || !project.toRealPath().equals(project))
            throw rejected(control, "restore the declared project " + relative);
        return project;
    }

    private static String simple(String name) {
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static IOException rejected(TestChangeControl control, String hint) {
        return new IOException("TEST-CHANGE-PREFLIGHT " + control.id() + ": " + hint);
    }

    private record Owner(String name, boolean hasTest) { }
}
