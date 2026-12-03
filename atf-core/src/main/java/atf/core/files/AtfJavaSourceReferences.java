package atf.core.files;

import java.util.Objects;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Pattern;

/** Java namespace references in code; documentation and literal examples are not dependencies. */
public final class AtfJavaSourceReferences {
    /** Aligned projections after exactly one Java Unicode translation and one lexical scan. */
    public record Regions(String translated, String code, String comments, String literals, String withoutComments) { }

    private AtfJavaSourceReferences() { }

    public static boolean containsNamespace(String source, String namespace) {
        Objects.requireNonNull(source, "source");
        Pattern pattern = namespacePattern(namespace);
        return matchesCode(codeOnly(source), pattern);
    }

    private static Pattern namespacePattern(String namespace) {
        Objects.requireNonNull(namespace, "namespace");
        if (!namespace.matches("[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*"
                + "(?:\\.[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*)*")) {
            throw new IllegalArgumentException("Not a Java namespace: " + namespace);
        }
        String qualifiedName = String.join("\\s*\\.\\s*",
                Arrays.stream(namespace.split("\\.")).map(Pattern::quote).toList());
        return Pattern.compile("(?<![\\p{javaJavaIdentifierPart}.])" + qualifiedName
                        + "(?![\\p{javaJavaIdentifierPart}])");
    }

    /** Checks an already projected code region without translating or scanning it again. */
    public static boolean containsCodeNamespace(String code, String namespace) {
        Objects.requireNonNull(code, "code");
        return matchesCode(code, namespacePattern(namespace));
    }

    private static boolean matchesCode(String code, Pattern pattern) {
        return pattern.matcher(code.replaceAll("\\s*\\.\\s*", ".")).find();
    }

    /** Lexical code for source guards, with Java Unicode translation before comment/literal removal. */
    public static String codeOnly(String source) {
        return regions(source).code();
    }

    public static String commentsOnly(String source) { return regions(source).comments(); }

    public static String literalsOnly(String source) { return regions(source).literals(); }

    public static Regions regions(String source) {
        return projectTranslated(translateUnicodeEscapes(Objects.requireNonNull(source, "source")));
    }

    /** Reads a real owner annotation, retaining argument literals but excluding comments and literal examples. */
    public static Optional<String> annotationArguments(String source, String annotation) {
        if (annotation == null || !annotation.matches("[\\p{javaJavaIdentifierStart}][\\p{javaJavaIdentifierPart}]*")) {
            throw new IllegalArgumentException("A simple annotation name is required");
        }
        String translated = translateUnicodeEscapes(Objects.requireNonNull(source, "source"));
        String code = scanCode(translated, false);
        var owner = Pattern.compile("\\b(?:class|interface|enum|record)\\s+[\\p{javaJavaIdentifierStart}]").matcher(code);
        int limit = owner.find() ? owner.start() : code.length();
        var match = Pattern.compile("@(?:[\\w$]+\\.)*" + Pattern.quote(annotation) + "\\s*\\(")
                .matcher(code).region(0, limit);
        if (!match.find()) return Optional.empty();
        int start = match.end(), depth = 1;
        for (int cursor = start; cursor < limit; cursor++) {
            if (code.charAt(cursor) == '(') depth++;
            if (code.charAt(cursor) == ')' && --depth == 0) {
                return Optional.of(scanCode(translated, true).substring(start, cursor));
            }
        }
        throw new IllegalArgumentException("Unclosed @" + annotation + " arguments");
    }

    /** Java translates Unicode escapes before recognizing comments and literals. */
    private static String translateUnicodeEscapes(String source) {
        StringBuilder translated = new StringBuilder(source.length());
        int contiguousBackslashes = 0;
        boolean previousTranslated = false;
        for (int cursor = 0; cursor < source.length();) {
            char current = source.charAt(cursor);
            boolean eligible = current == '\\'
                    && (previousTranslated || contiguousBackslashes % 2 == 0);
            if (eligible && cursor + 1 < source.length() && source.charAt(cursor + 1) == 'u') {
                int markerEnd = cursor + 1;
                while (markerEnd < source.length() && source.charAt(markerEnd) == 'u') markerEnd++;
                if (markerEnd + 4 > source.length()) {
                    throw new IllegalArgumentException("Incomplete Java Unicode escape");
                }
                int value = 0;
                for (int index = markerEnd; index < markerEnd + 4; index++) {
                    int digit = asciiHexDigit(source.charAt(index));
                    if (digit < 0) throw new IllegalArgumentException("Invalid Java Unicode escape");
                    value = (value << 4) | digit;
                }
                char decoded = (char) value;
                translated.append(decoded);
                contiguousBackslashes = decoded == '\\' ? contiguousBackslashes + 1 : 0;
                previousTranslated = true;
                cursor = markerEnd + 4;
            } else {
                translated.append(current);
                contiguousBackslashes = current == '\\' ? contiguousBackslashes + 1 : 0;
                previousTranslated = false;
                cursor++;
            }
        }
        return translated.toString();
    }

    private static int asciiHexDigit(char value) {
        if (value >= '0' && value <= '9') return value - '0';
        if (value >= 'a' && value <= 'f') return value - 'a' + 10;
        if (value >= 'A' && value <= 'F') return value - 'A' + 10;
        return -1;
    }

    private static String scanCode(String source, boolean retainLiterals) {
        Regions regions = projectTranslated(source);
        return retainLiterals ? regions.withoutComments() : regions.code();
    }

    private static Regions projectTranslated(String source) {
        StringBuilder code = new StringBuilder(source.length());
        StringBuilder comments = new StringBuilder(source.length());
        StringBuilder literals = new StringBuilder(source.length());
        StringBuilder withoutComments = new StringBuilder(source.length());
        for (int cursor = 0; cursor < source.length();) {
            char current = source.charAt(cursor);
            int start = cursor;
            if (source.startsWith("//", cursor)) {
                cursor += 2;
                while (cursor < source.length() && source.charAt(cursor) != '\n'
                        && source.charAt(cursor) != '\r') cursor++;
                append(code, source, start, cursor, false);
                append(comments, source, start, cursor, true);
                append(literals, source, start, cursor, false);
                append(withoutComments, source, start, cursor, false);
            } else if (source.startsWith("/*", cursor)) {
                int end = source.indexOf("*/", cursor + 2);
                cursor = end < 0 ? source.length() : end + 2;
                append(code, source, start, cursor, false);
                append(comments, source, start, cursor, true);
                append(literals, source, start, cursor, false);
                append(withoutComments, source, start, cursor, false);
            } else if (current == '"' || current == '\'') {
                boolean textBlock = source.startsWith("\"\"\"", cursor);
                cursor = skipLiteral(source, cursor + (textBlock ? 3 : 1), current, textBlock);
                append(code, source, start, cursor, false);
                append(comments, source, start, cursor, false);
                append(literals, source, start, cursor, true);
                append(withoutComments, source, start, cursor, true);
            } else {
                code.append(current);
                comments.append(current == '\n' || current == '\r' ? current : ' ');
                literals.append(current == '\n' || current == '\r' ? current : ' ');
                withoutComments.append(current);
                cursor++;
            }
        }
        return new Regions(source, code.toString(), comments.toString(), literals.toString(), withoutComments.toString());
    }

    private static void append(StringBuilder target, String source, int start, int end, boolean keep) {
        if (keep) target.append(source, start, end);
        else mask(target, source, start, end);
    }

    private static void mask(StringBuilder target, String source, int start, int end) {
        for (int index = start; index < end; index++) {
            char value = source.charAt(index);
            target.append(value == '\n' || value == '\r' ? value : ' ');
        }
    }

    private static int skipLiteral(String source, int cursor, char quote, boolean textBlock) {
        while (cursor < source.length()) {
            if (source.charAt(cursor) == '\\') {
                cursor = Math.min(source.length(), cursor + 2);
            } else if (textBlock && source.startsWith("\"\"\"", cursor)) {
                return cursor + 3;
            } else if (!textBlock && source.charAt(cursor) == quote) {
                return cursor + 1;
            } else {
                cursor++;
            }
        }
        return cursor;
    }
}
