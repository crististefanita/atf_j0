package atf.governance.jvm;

import atf.core.files.AtfJavaSourceReferences;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.IntPredicate;
import java.util.regex.Pattern;

/** Portable source checks over one admitted syntax/lexical observation; policy values belong to callers. */
public final class JavaSourceRules {
    private static final Pattern IMPORT = Pattern.compile("\\bimport\\s+(static\\s+)?([\\w$]+(?:\\s*\\.\\s*(?:[\\w$]+|\\*))*)\\s*;");

    private JavaSourceRules() { }

    public static List<String> duplicateImports(JavaSourceFacts facts) {
        return duplicateImportsIn(facts.tree().getImports().stream().map(entry -> (entry.isStatic() ? "static " : "")
                + entry.getQualifiedIdentifier().toString().replaceAll("\\s+", "")).toList());
    }

    /** Lexical fixtures and invocation fragments do not need to be compilation units. */
    public static List<String> duplicateImports(String source) {
        var imports = new ArrayList<String>();
        var matcher = IMPORT.matcher(AtfJavaSourceReferences.codeOnly(source));
        while (matcher.find()) imports.add((matcher.group(1) == null ? "" : "static ") + matcher.group(2).replaceAll("\\s+", ""));
        return duplicateImportsIn(imports);
    }

    private static List<String> duplicateImportsIn(Collection<String> imports) {
        var seen = new HashSet<String>();
        var duplicates = new ArrayList<String>();
        for (String canonical : imports) {
            if (!seen.add(canonical)) duplicates.add(canonical);
        }
        return List.copyOf(duplicates);
    }

    public static List<String> forbiddenNamespaces(JavaSourceFacts facts, Collection<String> prefixes) {
        Objects.requireNonNull(facts, "source facts");
        return forbiddenCodeNamespaces(facts.codeOnly(), prefixes);
    }

    public static List<String> forbiddenNamespaces(String source, Collection<String> prefixes) {
        Objects.requireNonNull(source, "source text");
        return forbiddenCodeNamespaces(AtfJavaSourceReferences.codeOnly(source), prefixes);
    }

    private static List<String> forbiddenCodeNamespaces(String code, Collection<String> prefixes) {
        Objects.requireNonNull(prefixes, "namespace profile");
        var result = new ArrayList<String>();
        for (String prefix : prefixes) {
            if (prefix == null || prefix.isBlank()) throw new IllegalArgumentException("GOV-SOURCE-CONFIG: empty namespace");
            if (AtfJavaSourceReferences.containsCodeNamespace(code, prefix)) result.add(prefix);
        }
        return List.copyOf(result);
    }

    public static Observation observe(JavaSourceFacts facts, String expectedPackage, Collection<String> forbidden) {
        Objects.requireNonNull(expectedPackage, "expected package");
        return new Observation(facts.packageName(), !facts.packageName().isEmpty() && facts.packageName().equals(expectedPackage),
                duplicateImports(facts), forbiddenNamespaces(facts, forbidden));
    }

    /** Compares the declared package to the directories below the caller's admitted source root. */
    public static boolean matchesPackageDirectory(JavaSourceFacts facts, Path relativeSource) {
        Objects.requireNonNull(facts, "source facts");
        Objects.requireNonNull(relativeSource, "source-root-relative path");
        if (relativeSource.isAbsolute() || relativeSource.getRoot() != null || relativeSource.startsWith("..")
                || !relativeSource.equals(relativeSource.normalize()) || !relativeSource.getFileName().toString().endsWith(".java"))
            throw new IllegalArgumentException("GOV-SOURCE-PACKAGE: a normalized Java path below its source root is required");
        Path directory = relativeSource.getParent();
        if (directory == null) return facts.packageName().isEmpty();
        String[] parts = facts.packageName().split("\\.");
        if (directory.getNameCount() != parts.length) return false;
        for (int index = 0; index < parts.length; index++)
            if (!directory.getName(index).toString().equals(parts[index])) return false;
        return true;
    }

    /** Finds explicit qualified calls in source fragments; imports, comments and literal examples are not calls. */
    public static List<Integer> fullyQualifiedInvocationOffsets(String source, String namespace) {
        return fullyQualifiedInvocationOffsets(source, namespace, 2);
    }

    public static List<Integer> fullyQualifiedInvocationOffsets(String source, String namespace, int minimumMemberSegments) {
        if (namespace == null || !namespace.matches("[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*"
                + "(\\.[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*)*") || minimumMemberSegments < 1)
            throw new IllegalArgumentException("GOV-SOURCE-CONFIG: literal namespace and positive member depth required");
        String prefix = java.util.Arrays.stream(namespace.split("\\.")).map(Pattern::quote)
                .collect(java.util.stream.Collectors.joining("\\s*\\.\\s*"));
        String member = "[\\w$]+";
        var calls = Pattern.compile("(?<![\\p{javaJavaIdentifierPart}.])" + prefix + "\\s*\\.\\s*" + member
                + "(?:\\s*\\.\\s*" + member + "){" + (minimumMemberSegments - 1) + ",}\\s*\\(")
                .matcher(AtfJavaSourceReferences.codeOnly(source));
        var result = new ArrayList<Integer>();
        while (calls.find()) result.add(calls.start());
        return List.copyOf(result);
    }

    public static List<SpanFinding> spanBudgets(JavaSourceFacts facts, String source, int methodLimit, int typeLimit) {
        if (methodLimit < 1 || typeLimit < 1) throw new IllegalArgumentException("GOV-SOURCE-CONFIG: positive declaration budgets required");
        var result = new ArrayList<SpanFinding>();
        for (var declaration : facts.declarations()) {
            boolean method = declaration.kind().equals("METHOD");
            if (method && !declaration.hasBody()) continue;
            long start = declaration.start(), end = declaration.end();
            if (start < 0 || end <= start || end > source.length()) {
                throw new IllegalStateException("GOV-SOURCE-POSITION: missing declaration positions");
            }
            int first = Math.toIntExact(facts.tree().getLineMap().getLineNumber(start));
            int last = Math.toIntExact(facts.tree().getLineMap().getLineNumber(end - 1));
            int lines = last - first + 1, limit = method ? methodLimit : typeLimit;
            if (lines > limit) result.add(new SpanFinding(declaration.kind(), declaration.name(), first, lines, limit));
        }
        return List.copyOf(result);
    }

    public static List<MethodCall> methodInvocations(JavaSourceFacts facts) {
        var result = new ArrayList<MethodCall>();
        new com.sun.source.util.TreeScanner<Void, Void>() {
            @Override
            public Void visitMethodInvocation(com.sun.source.tree.MethodInvocationTree invocation, Void unused) {
                String name = invocation.getMethodSelect().toString(), receiver = "";
                if (invocation.getMethodSelect() instanceof com.sun.source.tree.MemberSelectTree member) {
                    name = member.getIdentifier().toString();
                    receiver = member.getExpression().toString();
                }
                long offset = facts.positions().getStartPosition(facts.tree(), invocation);
                int line = offset < 0 ? 0 : Math.toIntExact(facts.tree().getLineMap().getLineNumber(offset));
                result.add(new MethodCall(name, receiver, invocation.getArguments().size(), line, invocation.toString()));
                return super.visitMethodInvocation(invocation, unused);
            }
        }.scan(facts.tree(), null);
        return List.copyOf(result);
    }

    /** The caller supplies literal-masked text and its own language/character policy. Columns retain UTF-16 positions. */
    public static List<CharacterFinding> forbiddenCharacters(String literalMasked, IntPredicate forbidden) {
        Objects.requireNonNull(literalMasked, "literal-masked source");
        Objects.requireNonNull(forbidden, "character policy");
        var result = new ArrayList<CharacterFinding>();
        int line = 1, lineStart = 0;
        for (int offset = 0; offset < literalMasked.length();) {
            int point = literalMasked.codePointAt(offset);
            if (forbidden.test(point)) result.add(new CharacterFinding(point, line, offset - lineStart + 1));
            if (point == '\r') {
                if (offset + 1 < literalMasked.length() && literalMasked.charAt(offset + 1) == '\n') offset++;
                line++;
                lineStart = offset + 1;
            } else if (point == '\n') { line++; lineStart = offset + 1; }
            offset += Character.charCount(point);
        }
        return List.copyOf(result);
    }

    public record Observation(String packageName, boolean packageMatches, List<String> duplicateImports,
                              List<String> forbiddenReferences) {
        public Observation { duplicateImports = List.copyOf(duplicateImports); forbiddenReferences = List.copyOf(forbiddenReferences); }
    }

    public record SpanFinding(String kind, String name, int line, int lines, int limit) { }

    public record CharacterFinding(int codePoint, int line, int column) { }

    public record MethodCall(String name, String receiver, int arguments, int line, String expression) { }

    public static List<String> stringLiterals(com.sun.source.tree.CompilationUnitTree unit) {
        var values = new ArrayList<String>();
        new com.sun.source.util.TreeScanner<Void, Void>() {
            @Override public Void visitLiteral(com.sun.source.tree.LiteralTree literal, Void unused) {
                if (literal.getValue() instanceof String value) values.add(value);
                return null;
            }
        }.scan(unit, null);
        return List.copyOf(values);
    }
}
