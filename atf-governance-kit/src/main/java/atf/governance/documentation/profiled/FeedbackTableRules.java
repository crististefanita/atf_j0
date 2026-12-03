package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Active feedback structure is executable policy; project IDs, labels and priorities are supplied as data. */
public final class FeedbackTableRules {
    public record Score(int column, int minimum, int maximum, boolean descending) {
        public Score { if (column < 0 || minimum > maximum) throw new IllegalArgumentException("GOV-FEEDBACK-SCORE: invalid range"); }
    }
    public record Options(Score score, String emptyMarker, boolean orderedPriorities, boolean requireHeader,
                          boolean activeAfterHeader, boolean resetOrderAtHeader, boolean resolveOwners) {
        public static Options defaults() { return new Options(null, "", true, false, false, false, false); }
    }
    public record Profile(int columns, int idColumn, int priorityColumn, int ownerColumn, int acceptanceColumn,
                          Pattern identity, Pattern header, List<String> priorities, Pattern forbiddenReferences,
                          Pattern forbiddenNarrative, Set<String> closedValues, Pattern closedAcceptance,
                          Pattern ownerLink, int minimumAcceptance, List<String> emptyStates,
                          boolean forbidComments, boolean forbidFences, Options options) {
        public Profile(int columns, int idColumn, int priorityColumn, int ownerColumn, int acceptanceColumn,
                       Pattern identity, Pattern header, List<String> priorities, Pattern forbiddenReferences,
                       Pattern forbiddenNarrative, Set<String> closedValues, Pattern closedAcceptance,
                       Pattern ownerLink, int minimumAcceptance, List<String> emptyStates,
                       boolean forbidComments, boolean forbidFences) {
            this(columns, idColumn, priorityColumn, ownerColumn, acceptanceColumn, identity, header, priorities,
                    forbiddenReferences, forbiddenNarrative, closedValues, closedAcceptance, ownerLink,
                    minimumAcceptance, emptyStates, forbidComments, forbidFences, Options.defaults());
        }
        public Profile {
            priorities = List.copyOf(priorities); closedValues = Set.copyOf(closedValues); emptyStates = List.copyOf(emptyStates);
            if (columns < 1
                    || java.util.stream.IntStream.of(idColumn, priorityColumn, ownerColumn, acceptanceColumn)
                    .anyMatch(value -> value < 0 || value >= columns) || priorities.isEmpty() || minimumAcceptance < 1
                    || options == null || options.score() != null && options.score().column() >= columns
                    || emptyStates.isEmpty() && options.emptyMarker().isEmpty())
                throw new IllegalArgumentException("GOV-FEEDBACK-PROFILE: explicit table schema and budgets required");
        }
    }

    private FeedbackTableRules() { }

    public static List<Check> inspect(String markdown, Profile profile) {
        return inspect(null, null, markdown, profile);
    }

    public static List<Check> inspect(Path root, Path file, String markdown, Profile profile) {
        return inspect(root, file, markdown, profile, 0);
    }

    public static List<Check> inspectSection(Path root, Path file, String markdown, Profile profile, List<String> headings) {
        var lines = policyLines(MarkdownSource.parse(markdown), markdown, profile.options().emptyMarker());
        int start = -1;
        for (int i = 0; i < lines.size(); i++) if (headings.contains(lines.get(i))) { start = i; break; }
        if (start < 0) return List.of(new Check("FEEDBACK-INDEX", 1, "Missing prioritized feedback heading",
                "Keep the declared visible heading before the governed active table."));
        int end = start + 1;
        while (end < lines.size() && !lines.get(end).startsWith("## ")) end++;
        return inspect(root, file, String.join("\n", lines.subList(start + 1, end)), profile, start + 1);
    }

    private static List<Check> inspect(Path root, Path file, String markdown, Profile profile, int offset) {
        var source = MarkdownSource.parse(markdown);
        String text = String.join("\n", source.visibleLines());
        var findings = new ArrayList<Check>();
        if (profile.forbiddenReferences().matcher(markdown).find()) add(findings, "FEEDBACK-LOCAL", 1,
                "External project or remote reference", "Keep active feedback linked to its local owner; place comparative research outside the backlog.");
        if (profile.forbiddenNarrative().matcher(text).find() || profile.forbidComments() && markdown.contains("<!--")
                || profile.forbidFences() && !source.blocks().isEmpty())
            add(findings, "FEEDBACK-CONTENT", 1, "Assessment, history or executable detail in the backlog",
                    "Keep only pending work; move stable rules and execution recipes to their owner guides.");
        var seen = new HashSet<String>();
        int previous = 0, number = offset, rows = 0;
        Integer previousScore = null;
        boolean header = false, active = !profile.options().activeAfterHeader(), marker = false;
        for (String original : policyLines(source, markdown, profile.options().emptyMarker())) {
            number++;
            String row = original.strip();
            if (!profile.options().emptyMarker().isEmpty() && row.equals(profile.options().emptyMarker())) marker = true;
            if (!row.startsWith("|")) { if (profile.options().activeAfterHeader()) active = false; continue; }
            if (profile.header().matcher(row).matches()) {
                header = true; active = true;
                if (profile.options().resetOrderAtHeader()) { previous = 0; previousScore = null; }
                continue;
            }
            if (!active || row.matches("^\\|[\\s:|\\-]+$")) continue;
            var cells = MarkdownSource.tableCells(row);
            if (cells.size() != profile.columns() || !profile.identity().matcher(cells.get(profile.idColumn()).strip()).matches()) {
                add(findings, "FEEDBACK-SCHEMA", number, "Unexpected feedback table row", "Use the declared identity, priority, owner and observable closure columns.");
                continue;
            }
            rows++;
            String id = cells.get(profile.idColumn()).strip();
            if (!seen.add(id)) add(findings, "FEEDBACK-ID", number, id, "Keep each active identity once.");
            if (cells.stream().map(String::strip).map(value -> value.toUpperCase(java.util.Locale.ROOT)).anyMatch(profile.closedValues()::contains))
                add(findings, "FEEDBACK-ACTIVE", number, id, "Remove completed work from the active index; retain history in version control.");
            int priority = profile.priorities().indexOf(cells.get(profile.priorityColumn()).strip());
            if (priority < 0 || profile.options().orderedPriorities() && priority < previous) add(findings, "FEEDBACK-PRIORITY", number, id,
                    profile.options().orderedPriorities() ? "Use the declared categorical priorities in their declared order." : "Use only the declared categorical priorities; this profile does not order categories.");
            if (priority >= 0) previous = priority;
            if (!profile.ownerLink().matcher(cells.get(profile.ownerColumn())).matches())
                add(findings, "FEEDBACK-OWNER", number, id, "Link the local owner responsible for closing this item.");
            else if (profile.options().resolveOwners()) owner(root, file, cells.get(profile.ownerColumn()), number, id, findings);
            if (profile.options().score() != null) {
                var score = profile.options().score();
                try {
                    int current = Integer.parseInt(cells.get(score.column()).strip());
                    if (current < score.minimum() || current > score.maximum() || score.descending() && previousScore != null && current > previousScore)
                        add(findings, "FEEDBACK-SCORE", number, id, "Keep scores within the declared range and ordering for each active table.");
                    previousScore = current;
                } catch (NumberFormatException invalid) { add(findings, "FEEDBACK-SCORE", number, id, "Supply an integer score in the declared range."); }
            }
            String acceptance = cells.get(profile.acceptanceColumn()).strip();
            if (acceptance.length() < profile.minimumAcceptance() || profile.closedAcceptance().matcher(acceptance).matches())
                add(findings, "FEEDBACK-ACCEPTANCE", number, id, "State pending work and the observable condition that removes this row.");
        }
        boolean empty = marker || profile.emptyStates().stream().anyMatch(text::contains);
        if ((rows == 0) != empty || profile.options().requireHeader() && !header && !empty) add(findings, "FEEDBACK-INDEX", offset + 1, "Missing or contradictory active state",
                "Retain pending items, or one reviewed empty-state sentence when none remain.");
        return List.copyOf(findings);
    }

    /** Canonical physical lines with only admitted standalone policy markers restored. */
    public static List<String> policyLines(String markdown, String standaloneMarker) {
        java.util.Objects.requireNonNull(standaloneMarker, "standaloneMarker");
        return policyLines(MarkdownSource.parse(markdown), markdown, standaloneMarker);
    }

    private static List<String> policyLines(MarkdownSource source, String markdown, String standaloneMarker) {
        if (standaloneMarker.isEmpty()) return source.visibleLines();
        String sentinel = "GOVERNANCE_EXPLICIT_EMPTY_STATE";
        var physical = markdown.lines().toList();
        String substituted = physical.stream().map(line -> line.strip().equals(standaloneMarker) ? sentinel : line)
                .collect(java.util.stream.Collectors.joining("\n"));
        var admitted = MarkdownSource.parse(atf.governance.markdown.MarkdownCodeSpans.mask(substituted)).visibleLines();
        var lines = new ArrayList<>(source.visibleLines());
        for (int i = 0; i < Math.min(lines.size(), admitted.size()); i++)
            if (physical.get(i).strip().equals(standaloneMarker))
                lines.set(i, admitted.get(i).strip().equals(sentinel) ? standaloneMarker : "");
        return List.copyOf(lines);
    }

    private static void owner(Path root, Path file, String cell, int number, String id, List<Check> findings) {
        var links = Pattern.compile("\\[[^]]+]\\(([^)]+)\\)").matcher(MarkdownSource.maskInlineCode(cell));
        try {
            if (root == null || file == null || !links.find()) throw new IllegalArgumentException("Missing owner context");
            String target = links.group(1).strip();
            if (target.matches("(?i)^[a-z][a-z0-9+.-]*:.*") || target.startsWith("//")) throw new IllegalArgumentException("External owner");
            var local = DocumentationLinkTargets.resolve(root, file, target).orElseThrow();
            if (!Files.isRegularFile(local.file()) || !local.file().toRealPath().startsWith(root.toRealPath()))
                throw new IllegalArgumentException("Missing or external owner");
            if (!local.anchor().isEmpty() && !MarkdownAnchorIndex.anchors(Files.readAllLines(local.file())).contains(local.anchor()))
                throw new IllegalArgumentException("Missing owner anchor");
        } catch (java.io.IOException | RuntimeException invalid) {
            add(findings, "FEEDBACK-OWNER", number, id, "Link an existing local owner document and a real heading or explicit anchor.");
        }
    }

    private static void add(List<Check> checks, String code, int line, String observed, String hint) {
        checks.add(new Check(code, line, observed, hint));
    }
}
