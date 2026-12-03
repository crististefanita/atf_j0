package atf.governance.documentation.html;

import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import atf.governance.publication.PublishedLibrary;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Literal code is data; wrapped prose retains one identity for bounded translation checks. */
public final class TranslationProjection {
    private static final Pattern WORD = Pattern.compile("\\p{L}{2,}");
    private TranslationProjection() { }

    public static List<String> proseBlocks(String source) {
        List<String> outsideFences = MarkdownSource.parse(source).visibleLines();
        List<String> visibleLines = MarkdownCodeSpans.withoutInlineCode(outsideFences);
        var blocks = new ArrayList<String>();
        var paragraph = new StringBuilder();
        for (int index = 0; index < outsideFences.size(); index++) {
            String line = outsideFences.get(index);
            String visible = visibleLines.get(index).replaceAll("\\]\\([^)]+\\)", "]")
                    .replaceAll("https?://\\S+", " ").replaceAll("<[^>]+>", " ").strip();
            if (line.isBlank() || line.stripLeading().matches("(?:#{1,6}\\s|\\|).*")
                    || line.stripLeading().startsWith("<")) {
                flush(paragraph, blocks);
                if (!visible.isEmpty()) blocks.add(visible.replaceAll("\\s+", " "));
            } else {
                if (line.stripLeading().matches("(?:[-+*]\\s|\\d+[.)]\\s).*")) flush(paragraph, blocks);
                if (!visible.isEmpty()) paragraph.append(' ').append(visible);
            }
        }
        flush(paragraph, blocks);
        return List.copyOf(blocks);
    }

    private static void flush(StringBuilder paragraph, List<String> blocks) {
        if (!paragraph.isEmpty()) blocks.add(paragraph.toString().strip().replaceAll("\\s+", " "));
        paragraph.setLength(0);
    }

    public static int wordCount(String text) {
        var words = WORD.matcher(text);
        int count = 0;
        while (words.find()) count++;
        return count;
    }

    public static boolean missingLanguageSignal(String source, Pattern marker, int minimumWords) {
        requireMinimum(minimumWords);
        String prose = String.join(" ", proseBlocks(source));
        return wordCount(prose) >= minimumWords && !marker.matcher(prose).find();
    }

    public static List<Integer> repeatedBlocks(String first, String second, int minimumWords) {
        requireMinimum(minimumWords);
        var original = new HashSet<String>();
        for (String block : proseBlocks(first)) if (wordCount(block) >= minimumWords) original.add(block);
        var repeated = new ArrayList<Integer>();
        int ordinal = 0;
        for (String block : proseBlocks(second)) {
            ordinal++;
            if (original.contains(block)) repeated.add(ordinal);
        }
        return List.copyOf(repeated);
    }

    public static List<EditionFiles.Finding> inspectLanguage(Map<String, String> documents, Pattern marker, int minimumWords) {
        requireMinimum(minimumWords);
        var findings = new ArrayList<EditionFiles.Finding>();
        for (var document : documents.entrySet()) if (missingLanguageSignal(document.getValue(), marker, minimumWords))
            findings.add(new EditionFiles.Finding(document.getKey(), new atf.governance.markdown.MarkdownChecks.Check(
                    "DOC-EDITION-LANGUAGE", 1, "No target-language prose signal in a declared translation",
                    "Review the complete file; a bounded language signal is not a semantic translation oracle.")));
        return List.copyOf(findings);
    }

    public static List<EditionFiles.Finding> inspectPair(Map<String, String> first, Map<String, String> second, int minimumWords) {
        requireMinimum(minimumWords);
        var findings = new ArrayList<EditionFiles.Finding>();
        for (var original : first.entrySet()) {
            String translated = second.get(original.getKey());
            if (translated == null) continue;
            for (int ordinal : repeatedBlocks(original.getValue(), translated, minimumWords)) findings.add(new EditionFiles.Finding(
                    original.getKey(), new atf.governance.markdown.MarkdownChecks.Check("DOC-EDITION-UNTRANSLATED", 1,
                    "Unchanged meaningful source prose block=" + ordinal, "Inspect the entire translation, not only its title.")));
        }
        return List.copyOf(findings);
    }

    private static void requireMinimum(int minimumWords) {
        if (minimumWords < 1) throw new IllegalArgumentException("GOV-TRANSLATION-PROFILE: positive meaningful-prose threshold required");
    }

    public static String digest(String source) throws Exception {
        return PublishedLibrary.sha256(source.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8));
    }
}
