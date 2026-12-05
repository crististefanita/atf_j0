import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.util.JavacTask;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

class NativeMatrixWitness {
    private static final Set<String> JUPITER_TESTS = Set.of("Test", "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate");

    private record Witness(Path source, String engine, String type, String method) { }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toRealPath();
        var witnesses = new ArrayList<Witness>();
        try (var input = new BufferedReader(new InputStreamReader(System.in))) {
            for (String line; (line = input.readLine()) != null;) {
                var fields = line.split("\t", -1);
                require(fields.length == 5, "Invalid native matrix witness");
                switch (fields[0]) {
                    case "reactor" -> verifyReactor(root, fields[1]);
                    case "shared" -> verifySharedSource(root, fields[1], fields[2]);
                    case "junit", "testng" -> witnesses.add(readWitness(root, fields));
                    default -> throw new IllegalArgumentException("Invalid native proof kind: " + fields[0]);
                }
            }
        }
        verifyTests(witnesses);
    }

    private static void verifyReactor(Path root, String declared) throws Exception {
        var modules = children(child(xml(root.resolve("pom.xml")), "modules"), "module").stream()
                .map(node -> node.getTextContent().strip()).sorted().toList();
        var expected = List.of(declared.split(",")).stream().sorted().toList();
        require(!modules.isEmpty() && modules.equals(expected), "Native matrix modules: " + modules + " != " + expected);
    }

    private static void verifySharedSource(Path root, String module, String expected) throws Exception {
        Path directory = inside(root, module);
        String configured = child(child(xml(directory.resolve("pom.xml")), "build"), "sourceDirectory").getTextContent().strip();
        Path source = directory.resolve(configured).toRealPath();
        require(source.equals(inside(root, expected)), "Shared Java source differs for " + module + ": " + configured);
    }

    private static Witness readWitness(Path root, String[] fields) throws Exception {
        String engine = fields[0];
        Path module = inside(root, fields[1]);
        String type = fields[2];
        String method = fields[3];
        require(type.matches("[a-zA-Z_$][a-zA-Z0-9_$]*(\\.[a-zA-Z_$][a-zA-Z0-9_$]*)+"), "Invalid test type: " + type);
        Path source = inside(module, "src/test/java/" + type.replace('.', '/') + ".java");
        boolean testng = engine.equals("testng");
        if (testng) {
            require(fields[4].equals("explicit") || fields[4].matches("[a-zA-Z0-9-]+\\.xml"), "Invalid TestNG suite name: " + fields[4]);
            require(fields[4].equals("explicit") || selectedBySuite(module, fields[4], type, method), type + " is not selected by " + fields[4]);
        } else {
            require(fields[4].isEmpty(), "JUnit witnesses use native Java test declarations");
        }
        return new Witness(source, engine, type, method);
    }

    private static void verifyTests(List<Witness> witnesses) throws Exception {
        if (witnesses.isEmpty()) return;
        var compiler = ToolProvider.getSystemJavaCompiler();
        try (var files = compiler.getStandardFileManager(null, null, null)) {
            var sources = witnesses.stream().map(Witness::source).distinct().toList();
            var diagnostics = new DiagnosticCollector<JavaFileObject>();
            var task = (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null,
                    files.getJavaFileObjectsFromPaths(sources));
            var parsed = new HashMap<Path, CompilationUnitTree>();
            for (var unit : task.parse()) parsed.put(Path.of(unit.getSourceFile().toUri()).toRealPath(), unit);
            require(diagnostics.getDiagnostics().stream().noneMatch(item -> item.getKind() == Diagnostic.Kind.ERROR),
                    "Invalid Java test declaration: " + diagnostics.getDiagnostics());
            for (var witness : witnesses) verifyExecutable(witness, parsed.get(witness.source()));
        }
    }

    private static void verifyExecutable(Witness witness, CompilationUnitTree unit) {
        String type = witness.type();
        boolean testng = witness.engine().equals("testng");
        require(unit != null && unit.getPackageName() != null
                && unit.getPackageName().toString().equals(type.substring(0, type.lastIndexOf('.'))), "Test package differs: " + type);
        var namespace = testng ? "org.testng.annotations." : "org.junit.jupiter.";
        require(unit.getImports().stream().anyMatch(value -> value.getQualifiedIdentifier().toString().startsWith(namespace)),
                "Native test engine import differs: " + type);
        var name = type.substring(type.lastIndexOf('.') + 1);
        boolean executable = unit.getTypeDecls().stream().filter(ClassTree.class::isInstance).map(ClassTree.class::cast)
                .filter(declaration -> declaration.getSimpleName().contentEquals(name))
                .anyMatch(declaration -> hasExecutable(declaration, witness.method(), testng));
        require(executable, "No executable " + witness.engine() + " test for " + type
                + (witness.method().isEmpty() ? "" : "#" + witness.method()));
    }

    private static boolean hasExecutable(ClassTree type, String method, boolean testng) {
        if (disabled(type.getModifiers()) || type.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.ABSTRACT)) return false;
        return type.getMembers().stream().filter(MethodTree.class::isInstance).map(MethodTree.class::cast)
                .filter(test -> !test.getName().contentEquals("<init>") && (method.isEmpty() || test.getName().contentEquals(method)))
                .filter(test -> test.getBody() != null && !disabled(test.getModifiers()))
                .anyMatch(test -> annotated(test.getModifiers(), testng ? Set.of("Test") : JUPITER_TESTS)
                        || testng && annotated(type.getModifiers(), Set.of("Test"))
                        && test.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.PUBLIC));
    }

    private static boolean disabled(ModifiersTree modifiers) {
        return annotated(modifiers, Set.of("Disabled", "Ignore")) || modifiers.getAnnotations().stream()
                .flatMap(annotation -> annotation.getArguments().stream())
                .anyMatch(argument -> argument.toString().matches("enabled\\s*=\\s*false"));
    }

    private static boolean annotated(ModifiersTree modifiers, Set<String> names) {
        return modifiers.getAnnotations().stream().map(annotation -> annotation.getAnnotationType().toString())
                .anyMatch(type -> names.contains(type.substring(type.lastIndexOf('.') + 1)));
    }

    private static boolean selectedBySuite(Path module, String suite, String type, String method) throws Exception {
        Path selector = inside(module, "src/test/resources/suites/" + suite);
        var classes = xml(selector).getElementsByTagName("class");
        for (int i = 0; i < classes.getLength(); i++) {
            var entry = (Element) classes.item(i);
            if (!entry.getAttribute("name").equals(type)) continue;
            var methods = children(entry, "methods");
            if (methods.isEmpty()) return true;
            if (method.isEmpty()) continue;
            var block = methods.getFirst();
            var included = children(block, "include").stream().anyMatch(node -> node.getAttribute("name").equals(method));
            var excluded = children(block, "exclude").stream().anyMatch(node -> node.getAttribute("name").equals(method));
            if (!excluded && (included || children(block, "include").isEmpty())) return true;
        }
        return false;
    }

    private static Element xml(Path file) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory.newDocumentBuilder().parse(file.toFile()).getDocumentElement();
    }

    private static Element child(Element parent, String name) {
        var matches = children(parent, name);
        require(matches.size() == 1, "Expected one " + name + " under " + parent.getTagName());
        return matches.getFirst();
    }

    private static List<Element> children(Element parent, String name) {
        var result = new ArrayList<Element>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && name.equals(element.getTagName())) result.add(element);
        }
        return result;
    }

    private static Path inside(Path root, String relative) throws Exception {
        Path file = root.resolve(relative).toRealPath();
        require(file.startsWith(root) && !file.equals(root), "Native matrix path leaves its owner: " + relative);
        return file;
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }
}
