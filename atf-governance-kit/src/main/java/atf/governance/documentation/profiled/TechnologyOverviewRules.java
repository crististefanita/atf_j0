package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Public overview claims are checked against caller-supplied selected values and declaration owners. */
public final class TechnologyOverviewRules {
    public record Profile(String anchor, List<String> headings, List<String> summaries, Set<String> tableHeaders,
                          Set<String> forbiddenTerms, int columns, int nameColumn, int versionColumn,
                          int roleColumn, int ownerColumn) {
        public Profile {
            headings = List.copyOf(headings); summaries = List.copyOf(summaries);
            tableHeaders = Set.copyOf(tableHeaders); forbiddenTerms = Set.copyOf(forbiddenTerms);
            if (anchor.isBlank() || headings.isEmpty() || summaries.isEmpty() || columns < 1
                    || java.util.stream.IntStream.of(nameColumn, versionColumn, roleColumn, ownerColumn)
                    .anyMatch(value -> value < 0 || value >= columns))
                throw new IllegalArgumentException("GOV-TECHNOLOGY-PROFILE: explicit labels and column schema required");
        }
    }
    public record Orientation(List<String> firstHeadings, List<String> requiredTerms) {
        public Orientation { firstHeadings = List.copyOf(firstHeadings); requiredTerms = List.copyOf(requiredTerms); }
    }
    public record Route(String target, String labelPattern, String code, String observed, String hint) { }
    public record ModuleOrientation(String heading, String alias, String legacyAlias, String technologyAnchor,
                                    String tableHeader, List<String> keys, int verificationRow, String suiteTarget) {
        public ModuleOrientation {
            keys = List.copyOf(keys);
            if (keys.isEmpty() || keys.stream().distinct().count() != keys.size() || verificationRow < 0 || verificationRow >= keys.size())
                throw new IllegalArgumentException("GOV-ORIENTATION-PROFILE: unique row keys and a declared verification owner required");
        }
    }

    private TechnologyOverviewRules() { }

    public static List<Check> inspect(MarkdownSource source, Map<String, String> selected, Map<String, String> owners, Profile profile) {
        if (selected.isEmpty() || !owners.keySet().equals(selected.keySet()) || selected.values().stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("GOV-TECHNOLOGY-SCOPE: nonempty selected values and exact declaration owners required");
        var checks = new ArrayList<Check>();
        var lines = lines(source);
        var anchors = lines.stream().filter(line -> line.depth() == 0 && line.text().equals(profile.anchor())).toList();
        if (anchors.size() != 1) return List.of(check("Missing or repeated visible technology section",
                "Keep one technology anchor outside examples, comments and disclosures."));
        int start = lines.indexOf(anchors.getFirst()) + 1;
        while (start < lines.size() && lines.get(start).text().isBlank()) start++;
        if (start >= lines.size() || lines.get(start).depth() != 0 || !profile.headings().contains(lines.get(start).text()))
            return List.of(check("Technology anchor has no owning heading", "Follow the visible anchor with its declared localized heading."));
        int end = start + 1;
        while (end < lines.size() && !(lines.get(end).depth() == 0 && lines.get(end).text().startsWith("## "))) end++;
        var section = lines.subList(start + 1, end);
        var openings = section.stream().filter(line -> line.depth() == 0 && line.text().equals("<details>")).toList();
        var closings = section.stream().filter(line -> line.depth() == 1 && line.text().equals("</details>")).toList();
        if (openings.size() != 1 || closings.size() != 1 || section.stream().anyMatch(line -> line.depth() > 1))
            return List.of(check("Technology table is not one closed disclosure", "Keep one unnested default-closed technology disclosure in its own section."));
        var body = section.stream().filter(line -> line.number() > openings.getFirst().number() && line.number() < closings.getFirst().number()).toList();
        if (body.stream().filter(line -> profile.summaries().contains(line.text())).count() != 1)
            checks.add(check("Missing technology disclosure label", "Use one declared summary label that explains the optional detail."));
        var rows = rows(section, body, selected, owners, profile, checks);
        selected.forEach((name, version) -> {
            if (!version.equals(rows.get(name))) checks.add(check(name + ": expected " + version + ", found " + rows.get(name),
                    "Read the selected declaration and update both language editions together."));
        });
        if (section.stream().map(line -> line.text().toLowerCase(java.util.Locale.ROOT))
                .anyMatch(text -> profile.forbiddenTerms().stream().anyMatch(text::contains)))
            checks.add(check("An unselected technology is advertised", "Describe only selected technologies and their actual owners."));
        return List.copyOf(checks);
    }

    private static Map<String, String> rows(List<MarkdownSource.Line> section, List<MarkdownSource.Line> body,
                                           Map<String, String> selected, Map<String, String> owners, Profile profile, List<Check> checks) {
        var rows = new LinkedHashMap<String, String>();
        for (var line : section) {
            if (!line.text().startsWith("|")) continue;
            if (!body.contains(line)) checks.add(check("Table outside the technology disclosure at line " + line.number(), "Move secondary detail inside the owning disclosure."));
            var cells = MarkdownSource.tableCells(line.text());
            if (cells.size() != profile.columns()) { checks.add(check("Malformed technology row at line " + line.number(), "Keep the declared concise column schema.")); continue; }
            String name = cells.get(profile.nameColumn()).replace("`", "").strip();
            if (!selected.containsKey(name)) {
                if (!name.isEmpty() && !name.matches("[-: ]+") && !profile.tableHeaders().contains(name))
                    checks.add(check("No selected source for " + name, "Bind a selected declaration before advertising a technology."));
                continue;
            }
            if (rows.put(name, cells.get(profile.versionColumn()).replace("`", "").strip()) != null)
                checks.add(check(name + " occurs more than once", "Keep one source-backed row per technology."));
            String owner = cells.get(profile.ownerColumn());
            if (cells.get(profile.roleColumn()).isBlank() || !owner.matches(".*\\[[^\\]]+\\]\\([^)]+\\).*"))
                checks.add(check(name + " has no role or owner", "Explain why it is used and link its declaration."));
            else if (!owner.contains("](" + owners.get(name) + ")"))
                checks.add(check(name + " points to another owner", "Link this selection to " + owners.get(name) + "; an unrelated valid link does not establish ownership."));
        }
        return Map.copyOf(rows);
    }

    public static List<Check> orientation(MarkdownSource source, Orientation profile) {
        var lines = lines(source);
        var headings = lines.stream().filter(line -> line.depth() == 0 && line.text().startsWith("## ")).toList();
        long titles = lines.stream().filter(line -> line.depth() == 0 && line.text().startsWith("# ")).count();
        if (titles != 1 || headings.isEmpty() || !profile.firstHeadings().contains(headings.getFirst().text()))
            return List.of(new Check("DOC-ORIENTATION", 1, "Missing first visible overview or unique title",
                    "Keep one title and the declared overview before detailed sections; examples and collapsed material cannot supply orientation."));
        int begin = headings.getFirst().number(), end = headings.size() < 2 ? Integer.MAX_VALUE : headings.get(1).number();
        String text = lines.stream().filter(line -> line.depth() == 0 && line.number() > begin && line.number() < end)
                .map(MarkdownSource.Line::text).collect(java.util.stream.Collectors.joining(" "));
        if (profile.requiredTerms().stream().anyMatch(term -> !text.contains(term)))
            return List.of(new Check("DOC-ORIENTATION", 1, "Overview omits a required owner or concept", "Explain the declared execution and evidence owners in the visible overview."));
        return List.of();
    }

    public static List<Check> routes(MarkdownSource source, List<Route> routes) {
        String visible = lines(source).stream().filter(line -> line.depth() == 0).map(MarkdownSource.Line::text)
                .map(MarkdownSource::maskInlineCode).collect(java.util.stream.Collectors.joining("\n"));
        var checks = new ArrayList<Check>();
        for (var route : routes) {
            boolean present = route.labelPattern() == null ? visible.contains("](" + route.target() + ")")
                    : Pattern.compile("\\[(?:" + route.labelPattern() + ")\\]\\(" + Pattern.quote(route.target()) + "\\)", Pattern.CASE_INSENSITIVE).matcher(visible).find();
            if (!present) checks.add(new Check(route.code(), 1, route.observed(), route.hint()));
        }
        return List.copyOf(checks);
    }

    public static List<Check> moduleOrientation(MarkdownSource source, ModuleOrientation profile) {
        var lines = source.lines().stream().filter(line -> line.depth() == 0).map(line -> line.text().strip()).toList();
        int section = -1;
        for (int i = 0; i < lines.size(); i++) if (lines.get(i).startsWith("## ")) { section = i; break; }
        int technology = lines.indexOf(profile.technologyAnchor());
        boolean introduced = section > 0 && lines.subList(0, section).stream()
                .anyMatch(line -> !line.isBlank() && !line.startsWith("#") && !line.startsWith("<") && !line.startsWith("|"));
        if (section < 0 || !lines.get(section).equals(profile.heading()) || !introduced || technology <= section
                || lines.stream().filter(profile.heading()::equals).count() != 1
                || lines.stream().filter(profile.alias()::equals).count() != 1 || lines.indexOf(profile.alias()) >= section
                || lines.stream().filter(profile.legacyAlias()::equals).count() != 1 || lines.indexOf(profile.legacyAlias()) >= section)
            return List.of(new Check("DOC-MODULE-ORIENTATION", 1, "missing visible purpose, overview targets or first overview section",
                    "Keep the visible introduction and stable aliases before the declared first heading and technology detail."));
        var rows = new LinkedHashMap<String, String>(); boolean malformed = false;
        for (String line : lines.subList(section + 1, technology)) {
            if (!line.startsWith("|") || line.equals(profile.tableHeader()) || line.matches("\\|[ :|\\-]+\\|")) continue;
            var cells = MarkdownSource.tableCells(line);
            if (cells.size() != 2 || !profile.keys().contains(cells.getFirst().strip()) || cells.get(1).isBlank()
                    || rows.putIfAbsent(cells.getFirst().strip(), cells.get(1).strip()) != null) malformed = true;
        }
        int table = lines.indexOf(profile.tableHeader());
        boolean contiguous = table > section && table + profile.keys().size() + 1 < technology && lines.get(table + 1).matches("\\|[ :|\\-]+\\|");
        for (int i = 0; contiguous && i < profile.keys().size(); i++) {
            var cells = MarkdownSource.tableCells(lines.get(table + i + 2));
            contiguous = cells.size() == 2 && cells.getFirst().strip().equals(profile.keys().get(i));
        }
        if (malformed || !contiguous || !new ArrayList<>(rows.keySet()).equals(profile.keys())
                || lines.subList(section + 1, technology).stream().filter(profile.tableHeader()::equals).count() != 1
                || !MarkdownSource.maskInlineCode(rows.getOrDefault(profile.keys().get(profile.verificationRow()), "")).contains("](" + profile.suiteTarget() + ")"))
            return List.of(new Check("DOC-MODULE-ORIENTATION", 1, "missing, repeated or detached result/boundary/verification table",
                    "Show one ordered two-column table linked to its owned verification selection before technology details."));
        return List.of();
    }

    private static List<MarkdownSource.Line> lines(MarkdownSource source) {
        return source.lines().stream().map(line -> new MarkdownSource.Line(line.number(), line.text().strip(), line.depth())).toList();
    }

    private static Check check(String observed, String hint) { return new Check("DOC-TECHNOLOGY", 1, observed, hint); }
}
