package atf.governance.documentation.html;

import atf.governance.markdown.MarkdownChecks.Check;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Paired HTML styles and routes are mechanism; self-containment requirements come from the owner. */
public final class HtmlEditionRules {
    public record Profile(boolean matchingStyles, boolean matchingRoutes, boolean oneBareInlineStyle,
                          boolean noLinkedStylesheets, boolean noScripts) {
        public Profile {
            if (!matchingStyles && !matchingRoutes && !oneBareInlineStyle && !noLinkedStylesheets && !noScripts)
                throw new IllegalArgumentException("GOV-HTML-PROFILE: select at least one HTML edition requirement");
        }
    }
    private static final Pattern STYLE = Pattern.compile("(?is)<style\\b[^>]*>(.*?)</style\\s*>");
    private static final Pattern ATTRIBUTE = Pattern.compile("(?is)\\b(?:href|src)\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'=<>`]+))");
    private HtmlEditionRules() { }

    public static List<Check> inspect(String first, String second, Profile profile) {
        var failures = new ArrayList<Check>();
        if (profile.matchingStyles() && !styles(first).equals(styles(second))
                || profile.matchingRoutes() && !routes(first).equals(routes(second))) {
            add(failures, "Styles or owner/link routes differ", "Preserve dedicated styles and owner/link routes across editions.");
        }
        for (String html : List.of(first, second)) {
            if (profile.oneBareInlineStyle()) {
                var styles = styles(html);
                var opening = Pattern.compile("(?is)<style\\b([^>]*)>").matcher(html);
                boolean attributes = false;
                while (opening.find()) if (!opening.group(1).isBlank()) attributes = true;
                if (styles.size() != 1 || styles.getFirst().isBlank() || attributes) {
                    add(failures, "Dedicated inline style is missing, empty, duplicated or conditional",
                            "Require one nonempty dedicated style with no attributes.");
                }
            }
            if (profile.noLinkedStylesheets()) {
                var link = Pattern.compile("(?is)<link\\b[^>]*>").matcher(html);
                while (link.find()) {
                    var relation = Pattern.compile("(?is)\\brel\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'=<>`]+))").matcher(link.group());
                    if (relation.find() && List.of(value(relation).toLowerCase(Locale.ROOT).split("\\s+")).contains("stylesheet")) {
                        add(failures, "A linked stylesheet changes self-contained rendering", "Keep dedicated CSS inline without linked stylesheets.");
                    }
                }
            }
        }
        if (profile.noScripts() && (Pattern.compile("(?is)<script\\b").matcher(first).find()
                || Pattern.compile("(?is)<script\\b").matcher(second).find())) {
            add(failures, "A script changes the projection's execution boundary", "Keep both projections self-contained and script-free.");
        }
        return List.copyOf(failures);
    }

    private static List<String> styles(String html) {
        var result = new ArrayList<String>();
        var matcher = STYLE.matcher(html);
        while (matcher.find()) result.add(matcher.group(1).replace("\r\n", "\n"));
        return List.copyOf(result);
    }

    private static List<String> routes(String source) {
        var routes = new ArrayList<String>();
        var attributes = ATTRIBUTE.matcher(source);
        while (attributes.find()) routes.add(value(attributes));
        return List.copyOf(routes);
    }

    private static String value(Matcher attribute) {
        for (int group = 1; group <= 3; group++) if (attribute.group(group) != null) return attribute.group(group);
        throw new IllegalStateException("GOV-HTML: an attribute match must expose its value");
    }

    private static void add(List<Check> findings, String observed, String hint) {
        findings.add(new Check("DOC-EDITION-PARITY", 1, observed, hint));
    }
}
