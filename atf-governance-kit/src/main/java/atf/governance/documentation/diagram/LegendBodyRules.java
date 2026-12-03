package atf.governance.documentation.diagram;

import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** One schematic bullet projection; accepted continuation and inline markup are explicit policy. */
public final class LegendBodyRules {
    public record Profile(boolean html, boolean orderedContinuations, boolean literalContinuations, boolean acrossBlankLines) { }
    public record Projection(List<String> items, boolean prose) { public Projection { items = List.copyOf(items); } }
    public record BodyFinding(int line, String code) {
        public BodyFinding {
            if (line < 1 || code == null || code.isBlank()) throw new IllegalArgumentException("A body finding needs its physical line and code.");
        }
    }
    public record Analysis(Projection projection, List<BodyFinding> findings) {
        public Analysis { Objects.requireNonNull(projection); findings = List.copyOf(findings); }
    }
    private LegendBodyRules() { }

    public static Projection parse(String body, Profile profile) {
        return analyze(body, profile).projection();
    }

    public static Analysis analyze(String body, Profile profile) {
        return analyze(body, profile, Set.of("-", "*", "+"));
    }

    public static Analysis analyze(String body, Profile profile, Set<String> markers) {
        Objects.requireNonNull(body); Objects.requireNonNull(profile); Objects.requireNonNull(markers);
        markers = Set.copyOf(markers);
        if (markers.isEmpty() || !Set.of("-", "*", "+").containsAll(markers))
            throw new IllegalArgumentException("Legend bullet markers must be a nonempty subset of -, * and +.");
        var items = new ArrayList<StringBuilder>(); boolean prose = false, continuation = false;
        var findings = new ArrayList<BodyFinding>(); int number = 0;
        for (String line : body.lines().toList()) {
            number++;
            if (line.isBlank()) { if (!profile.acrossBlankLines()) continuation = false; continue; }
            var bullet = Pattern.compile("^([-*+])\\s+(.+)$").matcher(line);
            if (bullet.matches() && markers.contains(bullet.group(1))) { items.add(new StringBuilder(bullet.group(2).strip())); continuation = true; }
            else if (continuation && line.matches("^ {2,}\\S.*") && !line.strip().matches("[-*+]\\s+.*")
                    && (profile.orderedContinuations() || !line.strip().matches("[0-9]+[.)]\\s+.*"))
                    && (profile.literalContinuations() || !line.strip().matches("[<|#>`~].*")))
                items.getLast().append(' ').append(line.strip());
            else { prose = true; continuation = false; findings.add(new BodyFinding(number, "LEGEND-PROSE")); }
            if (!profile.html() && Pattern.compile("<[/!A-Za-z][^>]*>").matcher(MarkdownSource.maskInlineCode(line)).find()) {
                prose = true; findings.add(new BodyFinding(number, "LEGEND-HTML"));
            }
        }
        return new Analysis(new Projection(items.stream().map(StringBuilder::toString).toList(), prose), findings);
    }
}
