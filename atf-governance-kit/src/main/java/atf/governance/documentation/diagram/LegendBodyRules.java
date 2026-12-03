package atf.governance.documentation.diagram;

import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** One schematic bullet projection; accepted continuation and inline markup are explicit policy. */
public final class LegendBodyRules {
    public record Profile(boolean html, boolean orderedContinuations, boolean literalContinuations, boolean acrossBlankLines) { }
    public record Projection(List<String> items, boolean prose) { public Projection { items = List.copyOf(items); } }
    private LegendBodyRules() { }

    public static Projection parse(String body, Profile profile) {
        var items = new ArrayList<StringBuilder>(); boolean prose = false, continuation = false;
        for (String line : body.lines().toList()) {
            if (line.isBlank()) { if (!profile.acrossBlankLines()) continuation = false; continue; }
            var bullet = Pattern.compile("^[-*+]\\s+(.+)$").matcher(line);
            if (bullet.matches()) { items.add(new StringBuilder(bullet.group(1).strip())); continuation = true; }
            else if (continuation && line.matches("^ {2,}\\S.*") && !line.strip().matches("[-*+]\\s+.*")
                    && (profile.orderedContinuations() || !line.strip().matches("[0-9]+[.)]\\s+.*"))
                    && (profile.literalContinuations() || !line.strip().matches("[<|#>`~].*")))
                items.getLast().append(' ').append(line.strip());
            else { prose = true; continuation = false; }
            if (!profile.html() && Pattern.compile("<[/!A-Za-z][^>]*>").matcher(MarkdownSource.maskInlineCode(line)).find()) prose = true;
        }
        return new Projection(items.stream().map(StringBuilder::toString).toList(), prose);
    }
}
