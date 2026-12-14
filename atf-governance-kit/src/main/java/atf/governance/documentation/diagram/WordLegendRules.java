package atf.governance.documentation.diagram;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Adjacency, static HTML shape and visible-word budgets share one profiled legend policy. */
public final class WordLegendRules {
    public record Profile(Pattern summary, int summaryCharacters, int minimumBullets, int minimumWords, int maximumWords,
                          LegendBodyRules.Profile bullets) {
        public Profile {
            if (summary == null || summaryCharacters < 1 || minimumBullets < 1 || minimumWords < 1 || maximumWords < minimumWords || bullets == null)
                throw new IllegalArgumentException("GOV-LEGEND-PROFILE: explicit summary, bullet and word budgets required");
        }
    }
    private static final Pattern DETAILS = Pattern.compile("(?i)^<details(?:\\s[^>]*)?>\\s*$");
    private static final Pattern SUMMARY = Pattern.compile("(?is)<summary\\b[^>]*>(.*?)</summary\\s*>");
    private static final Pattern FIGURE = Pattern.compile("(?is)<figure\\b[^>]*>.*?</figure\\s*>");
    private static final Pattern HTML_LEGEND = Pattern.compile("(?is)^\\s*<details([^>]*)>\\s*<summary\\b[^>]*>("
            + DocumentationLegendRules.PLAIN_OR_STRONG_LABEL + ")</summary>\\s*<ul>\\s*(.*?)</ul>\\s*</details>");
    private static final Pattern ITEM = Pattern.compile("(?is)<li>(.*?)</li>");
    private WordLegendRules() { }

    public static List<Check> markdown(List<String> physical, int start, Profile profile) {
        return markdown(MarkdownSource.parse(String.join("\n", physical)), physical, start, profile);
    }

    public static List<Check> markdown(MarkdownSource source, List<String> physical, int start, Profile profile) {
        int next = start;
        while (next < physical.size() && physical.get(next).isBlank()) next++;
        final int first = next + 1;
        var disclosure = source.disclosures().stream().filter(item -> item.start() == first).findFirst().orElse(null);
        boolean valid = next < physical.size() && DETAILS.matcher(physical.get(next).strip()).matches()
                && disclosure != null && disclosure.closed() && !disclosure.open();
        var body = new StringBuilder();
        if (valid) {
            var reader = new MarkdownSource.Reader();
            for (int line = next; line < disclosure.end() - 1; line++) body.append(reader.visible(physical.get(line))).append('\n');
        }
        var summary = SUMMARY.matcher(body);
        if (!valid || !summary.find() || !descriptive(summary.group(1), profile)
                || body.substring(summary.end()).replaceAll("<[^>]*>", "").isBlank())
            return List.of(new Check("DOC-DIAGRAM-DISCLOSURE", start + 1,
                    "the next block must be one closed legend with a descriptive summary and explanation",
                    "Put the legend immediately below its diagram, before another paragraph or table; explain relationships, owners and limits."));
        if (!schematic(body.substring(summary.end()), profile))
            return List.of(new Check("DOC-DIAGRAM-LEGEND-BULLETS", start + 1,
                    "explain the diagram with at least " + profile.minimumBullets() + " concise unordered bullets inside its closed legend",
                    "Use the declared " + profile.minimumWords() + ".." + profile.maximumWords() + " visible words per item; avoid prose, nested lists and literal substitutes."));
        return List.of();
    }

    public static List<Check> staticHtml(String markdown, String html, Profile profile) {
        long expected = MarkdownSource.parse(markdown).blocks().stream().filter(block -> block.language().equals("mermaid")).count();
        String visible = html.replaceAll("(?s)<!--.*?-->", "").replaceAll("(?is)<pre\\b[^>]*>.*?</pre\\s*>", "");
        var figure = FIGURE.matcher(visible); int observed = 0; boolean valid = true;
        while (figure.find()) {
            observed++; var next = HTML_LEGEND.matcher(visible.substring(figure.end()));
            if (!figure.group().contains("<svg") || !next.find() || !descriptive(next.group(2), profile)
                    || MarkdownSource.hasAttribute("<details" + next.group(1) + ">", "open")) { valid = false; continue; }
            String body = next.group(3); var item = ITEM.matcher(body); var bullets = new StringBuilder();
            while (item.find()) bullets.append("- ").append(item.group(1).replaceAll("\\s+", " ")).append('\n');
            if (!ITEM.matcher(body).replaceAll("").isBlank() || !schematic(bullets.toString(), profile)) valid = false;
        }
        return valid && observed == expected ? List.of() : List.of(new Check("DOC-LIVING-LEGENDS", 1,
                "retain one static figure per Markdown diagram and its immediately adjacent closed, descriptive legend with concise unordered bullets; expected=" + expected + ", observed=" + observed,
                "Repair the maintained Markdown and static HTML together; figure markup does not prove SVG meaning or geometry."));
    }

    private static boolean descriptive(String source, Profile profile) {
        String label = source.replaceAll("<[^>]*>", "").strip();
        return profile.summary().matcher(label).find() && label.length() >= profile.summaryCharacters();
    }

    private static boolean schematic(String body, Profile profile) {
        var reader = new MarkdownSource.Reader();
        String visible = body.lines().map(reader::visible).collect(java.util.stream.Collectors.joining("\n"));
        var projection = LegendBodyRules.parse(visible, profile.bullets());
        return !projection.prose() && projection.items().size() >= profile.minimumBullets() && projection.items().stream().allMatch(item -> {
            String text = item.replaceAll("\\[([^]]+)]\\([^)]*\\)", "$1").replaceAll("<[^>]*>", "").replaceAll("[*_`]+", "").strip();
            int words = text.isEmpty() ? 0 : text.split("\\s+").length;
            return words >= profile.minimumWords() && words <= profile.maximumWords();
        });
    }
}
