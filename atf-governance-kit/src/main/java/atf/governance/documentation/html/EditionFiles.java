package atf.governance.documentation.html;

import atf.governance.documentation.links.MarkdownAnchorIndex;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.markdown.MarkdownChecks.Check;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/** Complete paired inventory comparison; translation and line-ending exceptions are exact local policy. */
public final class EditionFiles {
    public record Profile(Set<String> ignoredContent, Set<String> translatedMarkdown,
                          Map<String, HtmlEditionRules.Profile> translatedHtml, Predicate<String> textFile) {
        public Profile {
            ignoredContent = Set.copyOf(ignoredContent); translatedMarkdown = Set.copyOf(translatedMarkdown);
            translatedHtml = Map.copyOf(translatedHtml);
            if (textFile == null) throw new IllegalArgumentException("GOV-EDITION-PROFILE: explicit text-file policy required");
        }
    }
    public record Finding(String path, Check check) { }
    private EditionFiles() { }

    public static List<Finding> inspect(Map<String, Path> first, Map<String, Path> second, Profile profile) throws IOException {
        var findings = new ArrayList<Finding>();
        if (first.isEmpty() || second.isEmpty()) add(findings, "documents", "DOC-EDITION-INVENTORY",
                "A required edition inventory is empty", "Declare and admit nonempty project inventories before comparing editions.");
        var inventory = new TreeSet<>(first.keySet());
        inventory.addAll(second.keySet());
        for (String relative : inventory) {
            if (!CanonicalFiles.validRelative(relative)) throw new IllegalArgumentException("GOV-EDITION-PATH: use canonical project-relative inventory keys");
            if (!first.containsKey(relative) || !second.containsKey(relative)) {
                add(findings, relative, "DOC-EDITION-INVENTORY", "A path exists in one edition only", "Both editions need the same project paths.");
                continue;
            }
            if (profile.ignoredContent().contains(relative)) continue;
            Path left = first.get(relative), right = second.get(relative);
            if (profile.translatedMarkdown().contains(relative)) compareMarkdown(relative, Files.readAllLines(left), Files.readAllLines(right), findings);
            else if (profile.translatedHtml().containsKey(relative)) {
                for (var check : HtmlEditionRules.inspect(Files.readString(left), Files.readString(right), profile.translatedHtml().get(relative)))
                    findings.add(new Finding(relative, check));
            } else if (!Arrays.equals(Files.readAllBytes(left), Files.readAllBytes(right))
                    && (!profile.textFile().test(relative) || !Files.readString(left).replace("\r\n", "\n").equals(Files.readString(right).replace("\r\n", "\n")))) {
                add(findings, relative, "DOC-EDITION-CONTENT", "Nontranslated project content differs",
                        "Only maintained documentation translations and the declared edition setting may differ.");
            }
        }
        return List.copyOf(findings);
    }

    private static void compareMarkdown(String relative, List<String> left, List<String> right, List<Finding> findings) {
        var first = EditionProjection.contract(left);
        var second = EditionProjection.contract(right);
        if (!first.equals(second)) {
            int mismatch = mismatch(first, second);
            add(findings, relative, "DOC-EDITION-PARITY", "Different contract item=" + (mismatch + 1)
                    + "; EN=" + item(first, mismatch) + "; RO=" + item(second, mismatch),
                    "Preserve structure, commands, links and diagram topology.");
        }
        var firstFacts = EditionProjection.protectedFacts(left);
        var secondFacts = EditionProjection.protectedFacts(right);
        if (!firstFacts.equals(secondFacts)) add(findings, relative, "DOC-EDITION-FACTS",
                "first differing protected item=" + (mismatch(firstFacts, secondFacts) + 1)
                        + "; English items=" + firstFacts.size() + "; Romanian items=" + secondFacts.size(),
                "Preserve inline code and numeric table facts in corresponding rows.");
        var missing = new TreeSet<>(MarkdownAnchorIndex.anchors(left));
        missing.removeAll(MarkdownAnchorIndex.anchors(right));
        if (!missing.isEmpty()) add(findings, relative, "DOC-EDITION-ANCHOR", "Retain compatibility aliases; missing=" + missing,
                "Retain source heading anchors as compatibility aliases.");
    }

    private static int mismatch(List<String> first, List<String> second) {
        int index = 0;
        while (index < Math.min(first.size(), second.size()) && first.get(index).equals(second.get(index))) index++;
        return index;
    }

    private static String item(List<String> values, int index) {
        if (index >= values.size()) return "<end>";
        String item = values.get(index);
        return '"' + item.substring(0, Math.min(item.length(), 160)) + '"';
    }

    private static void add(List<Finding> findings, String path, String code, String observed, String hint) {
        findings.add(new Finding(path, new Check(code, 1, observed, hint)));
    }
}
