package atf.governance.jvm;

import atf.core.files.AtfJavaSourceReferences;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/** Governance projections delegate all Unicode, comment and literal mechanics to the neutral Core lexer. */
public final class JavaLexicalFacts {
    private JavaLexicalFacts() { }

    public static AtfJavaSourceReferences.Regions regions(String source) { return AtfJavaSourceReferences.regions(source); }

    public static String codeOnly(String source) { return regions(source).code(); }

    public static String commentsOnly(String source) { return regions(source).comments(); }

    public static String literalsOnly(String source) { return regions(source).literals(); }

    public static boolean containsNamespace(String source, String namespace) { return AtfJavaSourceReferences.containsNamespace(source, namespace); }

    public static boolean containsCodeNamespace(String code, String namespace) { return AtfJavaSourceReferences.containsCodeNamespace(code, namespace); }

    /** Keeps the existing lexical declaration contract, including fragment inputs and raw literal spelling. */
    public static List<String> declaredStringValues(String source) {
        var view = regions(source);
        var declaration = Pattern.compile("static\\s+final\\s+String\\s+\\w+\\s*=\\s*\"([^\"]+)\"");
        var prefix = Pattern.compile("static\\s+final\\s+String\\s+\\w+\\s*=");
        var values = new ArrayList<String>();
        var field = declaration.matcher(view.translated());
        while (field.find()) if (prefix.matcher(view.code().substring(field.start(), field.end())).find()) values.add(field.group(1));
        return List.copyOf(values);
    }

    /** A quoted marker requires executable prefix tokens at that exact occurrence. */
    public static boolean containsExecutableMarker(String source, String marker) {
        var view = regions(source);
        Objects.requireNonNull(marker, "marker");
        int quote = marker.indexOf('"');
        String prefix = quote < 0 ? marker : marker.substring(0, quote);
        if (prefix.isBlank()) throw new IllegalArgumentException("Marker must start with executable tokens");
        for (int offset = view.translated().indexOf(marker); offset >= 0; offset = view.translated().indexOf(marker, offset + 1)) {
            if (view.code().startsWith(prefix, offset)) return true;
        }
        return false;
    }
}
