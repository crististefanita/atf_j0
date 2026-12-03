package atf.governance.documentation.profiled;

import atf.governance.markdown.MarkdownChecks.Check;
import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Bounded translation signals complement exact edition projections; human semantic review remains separate. */
public final class EditionLanguageRules {
    public record Profile(DocumentationParityRules.Profile projection, Pattern narrativeCharacters,
                          Pattern ignoredParagraphPrefix, int minimumCopiedParagraph, List<Pattern> verbatimExpressions) {
        public Profile {
            verbatimExpressions = List.copyOf(verbatimExpressions);
            if (minimumCopiedParagraph < 1) throw new IllegalArgumentException("GOV-EDITION-PROFILE: positive copied-prose budget required");
        }
    }
    public record Finding(String path, Check check) { }

    private EditionLanguageRules() { }

    public static List<Finding> inspect(Map<String, String> first, Map<String, String> second, Profile profile) {
        var findings = new ArrayList<Finding>();
        if (first.isEmpty() || second.isEmpty()) add(findings, "documents", "DOC-PAIR", "Empty required edition inventory",
                "Declare nonempty maintained document inventories before comparing editions.");
        if (!first.keySet().equals(second.keySet())) add(findings, "documents", "DOC-PAIR", "Different path inventories",
                "Translate every maintained document at the same relative path; keep captured evidence scope explicit.");
        for (var entry : new java.util.TreeMap<>(first).entrySet()) {
            String path = entry.getKey(), left = entry.getValue(), right = second.get(path);
            if (right == null) continue;
            var source = MarkdownSource.parse(left); var translated = MarkdownSource.parse(right);
            DocumentationParityRules.inspect(source, translated, profile.projection()).forEach(check -> findings.add(new Finding(path, check)));
            String narrative = String.join("\n", translated.visibleLines());
            if (left.equals(right) || !profile.narrativeCharacters().matcher(narrative).find())
                add(findings, path, "DOC-TRANSLATION", "Missing target-language narrative",
                        "Translate prose while preserving commands and public identifiers; character detection is only a bounded signal.");
            String normalized = narrative.replaceAll("\\s+", " ");
            for (String paragraph : String.join("\n", source.visibleLines()).split("\\R\\s*\\R")) {
                String plain = paragraph.strip();
                if (plain.length() >= profile.minimumCopiedParagraph() && !profile.ignoredParagraphPrefix().matcher(plain).find()
                        && normalized.contains(plain.replaceAll("\\s+", " ")))
                    add(findings, path, "DOC-TRANSLATION", "Source-language prose remains unchanged",
                            "Translate the full explanation, including operational disclosures; preserve executable material verbatim.");
            }
            for (Pattern expression : profile.verbatimExpressions()) if (!matches(left, expression).equals(matches(right, expression)))
                add(findings, path, "DOC-PAIR", "Executable material or relative targets differ", "Preserve commands, fence languages and relative targets while translating prose.");
        }
        return List.copyOf(findings);
    }

    private static List<String> matches(String text, Pattern expression) {
        var matches = new ArrayList<String>(); var matcher = expression.matcher(text);
        while (matcher.find()) matches.add(matcher.groupCount() == 0 ? matcher.group() : matcher.group(1));
        return List.copyOf(matches);
    }

    private static void add(List<Finding> findings, String path, String code, String observed, String hint) {
        findings.add(new Finding(path, new Check(code, 1, observed, hint)));
    }
}
