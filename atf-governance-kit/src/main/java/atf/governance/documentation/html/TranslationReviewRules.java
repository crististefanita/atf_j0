package atf.governance.documentation.html;

import atf.governance.markdown.MarkdownChecks.Check;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.w3c.dom.Element;

/** Complete source-bound review declarations; schema vocabulary and selected edition are owner-supplied data. */
public final class TranslationReviewRules {
    public record Profile(String rootName, Map<String, String> rootAttributes, Set<String> nonblankRootAttributes,
                          Set<String> rootHashAttributes, String entryName, String pathAttribute,
                          Map<String, String> entryAttributes, Map<String, String> languageHashAttributes,
                          String selectedLanguage) {
        public Profile {
            rootAttributes = Map.copyOf(rootAttributes); nonblankRootAttributes = Set.copyOf(nonblankRootAttributes);
            rootHashAttributes = Set.copyOf(rootHashAttributes); entryAttributes = Map.copyOf(entryAttributes);
            languageHashAttributes = Map.copyOf(languageHashAttributes);
            if (rootName.isBlank() || entryName.isBlank() || pathAttribute.isBlank()
                    || languageHashAttributes.isEmpty() || !languageHashAttributes.containsKey(selectedLanguage))
                throw new IllegalArgumentException("GOV-TRANSLATION-PROFILE: declare a review schema and selected edition hash");
        }
    }
    private TranslationReviewRules() { }

    public static List<EditionFiles.Finding> inspect(Element contract, Map<String, String> documentDigests, Profile profile) {
        var failures = new ArrayList<EditionFiles.Finding>();
        if (documentDigests.isEmpty()) add(failures, "", "DOC-TRANSLATION-REVIEW", "Required document inventory is empty",
                "Declare the complete nonempty reviewed document inventory.");
        boolean valid = contract.getTagName().equals(profile.rootName())
                && profile.rootAttributes().entrySet().stream().allMatch(item -> contract.getAttribute(item.getKey()).equals(item.getValue()))
                && profile.nonblankRootAttributes().stream().allMatch(name -> !contract.getAttribute(name).isBlank())
                && profile.rootHashAttributes().stream().allMatch(name -> hash(contract.getAttribute(name)));
        if (!valid) add(failures, "", "DOC-TRANSLATION-REVIEW", "Unsupported or incomplete review declaration",
                "Declare the full-text method, schema and accountable reviewer.");
        var seen = new HashSet<String>();
        var entries = contract.getElementsByTagName(profile.entryName());
        for (int index = 0; index < entries.getLength(); index++) {
            var entry = (Element) entries.item(index);
            String path = entry.getAttribute(profile.pathAttribute());
            if (!seen.add(path) || !documentDigests.containsKey(path)) {
                add(failures, "", "DOC-TRANSLATION-REVIEW", "Duplicate or unowned review path=" + path,
                        "Review each admitted document exactly once and remove unowned entries.");
                continue;
            }
            if (!profile.entryAttributes().entrySet().stream().allMatch(item -> entry.getAttribute(item.getKey()).equals(item.getValue())))
                add(failures, "", "DOC-TRANSLATION-REVIEW", "Incomplete review dimensions for " + path,
                        "Record every required review dimension and the accepted review status.");
            for (var language : profile.languageHashAttributes().entrySet()) if (!hash(entry.getAttribute(language.getValue())))
                add(failures, "", "DOC-TRANSLATION-REVIEW", "Missing exact " + language.getKey() + " source binding for " + path,
                        "Bind every declared language to its exact reviewed content digest.");
            if (!documentDigests.get(path).equals(entry.getAttribute(profile.languageHashAttributes().get(profile.selectedLanguage()))))
                add(failures, path, "DOC-TRANSLATION-STALE", "Content changed after the declared full-text " + profile.selectedLanguage() + " review",
                        "Review the entire changed document and record its current source digest.");
        }
        for (String path : documentDigests.keySet()) if (!seen.contains(path)) add(failures, path,
                "DOC-TRANSLATION-REVIEW", "Missing whole-document review entry", "Review every admitted document and retain its exact digest.");
        return List.copyOf(failures);
    }

    private static boolean hash(String value) { return value.matches("[a-f0-9]{64}"); }

    private static void add(List<EditionFiles.Finding> findings, String path, String code, String observed, String hint) {
        findings.add(new EditionFiles.Finding(path, new Check(code, 1, observed, hint)));
    }
}
