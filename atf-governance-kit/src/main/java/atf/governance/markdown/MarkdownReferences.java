package atf.governance.markdown;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Reference syntax shared by link validation and visible label projection. */
public final class MarkdownReferences {
    public static final Pattern DEFINITION = Pattern.compile("^ {0,3}\\[([^]\\r\\n]+)]:\\s*(?:<([^>]+)>|(\\S+))(?:\\s+.*)?$");
    public static final Pattern REFERENCE = Pattern.compile("!?\\[([^]\\r\\n]+)](?:\\[([^]\\r\\n]*)])?");

    private MarkdownReferences() { }

    static Set<String> definedIn(List<MarkdownSource.Line> lines) {
        var ids = new HashSet<String>();
        for (var line : lines) {
            var definition = DEFINITION.matcher(line.text());
            if (definition.matches()) ids.add(referenceId(definition.group(1)));
        }
        return Set.copyOf(ids);
    }

    public static String referenceId(String id) { return id.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT); }
}
