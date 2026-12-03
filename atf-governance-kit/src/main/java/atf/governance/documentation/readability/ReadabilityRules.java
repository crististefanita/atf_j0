package atf.governance.documentation.readability;

import atf.governance.markdown.MarkdownChecks.Check;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Profiled visible prose and command-disclosure decisions; document roles and thresholds are explicit input. */
public final class ReadabilityRules {
    public record Profile(int maximumOrientationSentences, int maximumParagraphWords, int maximumSentenceWords,
                          Set<String> shellLanguages, Pattern command, int minimumSummaryWords,
                          Pattern weakSummary, String orientationDescription) {
        public Profile {
            shellLanguages = Set.copyOf(shellLanguages);
            if (maximumOrientationSentences < 1 || maximumParagraphWords < 1 || maximumSentenceWords < 1
                    || shellLanguages.isEmpty() || command == null || minimumSummaryWords < 1 || weakSummary == null
                    || orientationDescription == null || orientationDescription.isBlank())
                throw new IllegalArgumentException("GOV-READABILITY-PROFILE: explicit positive prose and command budgets required");
        }
    }

    private static final Pattern LIST = Pattern.compile("^\\s*(?:[-+*]|\\d+[.)])\\s+.*$");
    private static final Pattern STRUCTURE = Pattern.compile(
            "^\\s*(?:#{1,6}\\s|\\||>|\\[[^]]+]:|(?:[-*_]\\s*){3,}$).*");
    private static final Pattern TAG = Pattern.compile("(?i)<(/?)(details|summary)\\b([^>]*)>");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+(?:[-'][\\p{L}\\p{N}]+)*");
    private static final Pattern ABBREVIATION = Pattern.compile(
            "(?i)\\b(?:e\\.g|i\\.e|vs|Mr|Mrs|Ms|Dr|Prof|No)\\.");
    private static final Pattern INITIALISM = Pattern.compile("\\b(?:[A-Z]\\.){2,}");

    private ReadabilityRules() { }

    public static List<Check> inspect(List<String> originalLines, Profile profile, boolean inspectProse, boolean orientation) {
        List<Check> findings = new ArrayList<>();
        Deque<Disclosure> disclosures = new ArrayDeque<>();
        Paragraph paragraph = new Paragraph();
        var blocks = new java.util.HashMap<Integer, atf.governance.markdown.MarkdownSource.Block>();
        for (var block : atf.governance.markdown.MarkdownSource.parse(String.join("\n", originalLines)).blocks()) blocks.put(block.start(), block);
        boolean commentOpen = false;
        boolean listContinuation = false;
        for (int index = 0; index < originalLines.size(); index++) {
            String original = originalLines.get(index);
            var block = blocks.get(index + 1);
            if (block != null) {
                inspectParagraph(paragraph, orientation, profile, findings);
                String language = block.language().strip().split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
                if (profile.shellLanguages().contains(language)) {
                    var body = List.of(block.body().split("\\n", -1));
                    for (int line = 0; line < body.size(); line++) if (profile.command().matcher(body.get(line)).find()) {
                        inspectCommand(block.start() + line + 1, disclosures.peek(), profile, findings);
                        break;
                    }
                }
                index = Math.max(index, block.end() - 1);
                listContinuation = false;
                continue;
            }
            CommentLine visible = withoutComments(withoutCodeSpans(original), commentOpen);
            commentOpen = visible.open();
            String line = visible.text();
            String markup = withoutCodeSpans(line);
            if (inspectDisclosures(markup, disclosures)) {
                inspectParagraph(paragraph, orientation, profile, findings);
                listContinuation = false;
                continue;
            }
            if (!disclosures.isEmpty()) {
                Disclosure current = disclosures.peek();
                if (current.summaryOpen) {
                    current.summary.append(' ').append(markup);
                    continue;
                }
                if (disclosures.stream().anyMatch(disclosure -> !disclosure.open)) continue;
            }
            if (!inspectProse) continue;
            if (line.isBlank()) {
                inspectParagraph(paragraph, orientation, profile, findings);
                listContinuation = false;
            } else if (LIST.matcher(line).matches()) {
                inspectParagraph(paragraph, orientation, profile, findings);
                listContinuation = true;
            } else if (STRUCTURE.matcher(line).matches() || line.stripLeading().startsWith("<")) {
                inspectParagraph(paragraph, orientation, profile, findings);
                listContinuation = false;
            } else if (!listContinuation) {
                if (paragraph.start == 0) paragraph.start = index + 1;
                paragraph.text.append(' ').append(line.strip());
            }
        }
        inspectParagraph(paragraph, orientation, profile, findings);
        return List.copyOf(findings);
    }

    private static void inspectParagraph(Paragraph paragraph, boolean orientation, Profile profile, List<Check> findings) {
        if (paragraph.start == 0) return;
        String prose = visibleText(paragraph.text.toString());
        String sentenceText = ABBREVIATION.matcher(prose).replaceAll(match -> match.group().replace(".", ""));
        sentenceText = INITIALISM.matcher(sentenceText).replaceAll(match -> match.group().replace(".", ""));
        List<String> sentences = Pattern.compile("(?<=[.!?])[\"'”’)]*\\s+").splitAsStream(sentenceText.strip())
                .filter(sentence -> words(sentence) > 0).collect(Collectors.toList());
        int count = words(prose);
        if (orientation && sentences.size() > profile.maximumOrientationSentences() || count > profile.maximumParagraphWords()) {
            findings.add(new Check("DOC-PROSE-DENSE", paragraph.start, "observed " + sentences.size()
                    + " sentences and " + count + " visible words",
                    (orientation ? profile.orientationDescription() + " allow at most " + profile.maximumOrientationSentences() + " sentences and " : "guide paragraphs allow at most ")
                    + profile.maximumParagraphWords() + " words; separate decisions into bullets, comparisons into a table, or relationships into a diagram with a legend; keep secondary rationale in closed details"));
        }
        int longest = sentences.stream().mapToInt(ReadabilityRules::words).max().orElse(0);
        if (longest > profile.maximumSentenceWords()) {
            findings.add(new Check("DOC-PROSE-SENTENCE", paragraph.start, "observed " + longest + " visible words in one sentence; limit " + profile.maximumSentenceWords(),
                    "separate the decision, precondition and consequence; wrapping the same sentence does not repair it"));
        }
        paragraph.text.setLength(0);
        paragraph.start = 0;
    }

    private static void inspectCommand(int line, Disclosure disclosure, Profile profile, List<Check> findings) {
        if (disclosure != null && !disclosure.open && disclosure.summaryClosed && meaningfulSummary(disclosure.summary.toString(), profile)) return;
        findings.add(new Check("DOC-COMMAND-DISCLOSURE", line, "runnable command is not in closed details with a descriptive summary",
                "wrap the complete shell fence in <details> without any open attribute and name its selection or purpose in <summary>; keep the visible proof boundary outside"));
    }

    private static boolean meaningfulSummary(String summary, Profile profile) {
        String text = visibleText(summary).strip();
        return words(text) >= profile.minimumSummaryWords() && !profile.weakSummary().matcher(text).matches();
    }

    private static boolean inspectDisclosures(String line, Deque<Disclosure> disclosures) {
        Matcher tag = TAG.matcher(line);
        int previous = 0;
        boolean matched = false;
        while (tag.find()) {
            if (!disclosures.isEmpty() && disclosures.peek().summaryOpen) {
                disclosures.peek().summary.append(' ').append(line, previous, tag.start());
            }
            boolean closing = !tag.group(1).isEmpty();
            if (tag.group(2).equalsIgnoreCase("details")) {
                if (closing) {
                    if (!disclosures.isEmpty()) disclosures.pop();
                } else {
                    disclosures.push(new Disclosure(hasOpenAttribute(tag.group(3))));
                }
            } else if (!disclosures.isEmpty()) {
                Disclosure current = disclosures.peek();
                current.summaryOpen = !closing;
                if (closing) current.summaryClosed = true;
            }
            previous = tag.end();
            matched = true;
        }
        if (matched && !disclosures.isEmpty() && disclosures.peek().summaryOpen) {
            disclosures.peek().summary.append(' ').append(line.substring(previous));
        }
        return matched;
    }

    /** Reads the actual attribute name; quoted values containing open are data. */
    public static boolean hasOpenAttribute(String attributes) {
        return atf.governance.markdown.MarkdownSource.hasAttribute("<details " + attributes + ">", "open");
    }

    private static String visibleText(String text) {
        String links = withoutCodeSpans(text).replaceAll("!?\\[([^]\\r\\n]+)]\\((?:[^()]|\\([^()]*\\))*\\)", "$1");
        String urls = Pattern.compile("https?://[^\\s<>]+").matcher(links).replaceAll(match -> {
            String value = match.group();
            int end = value.length();
            while (end > 0 && ".,!?;:".indexOf(value.charAt(end - 1)) >= 0) end--;
            return " " + value.substring(end);
        });
        return urls.replaceAll("<[^>]*>", " ")
                .replaceAll("\\s+", " ").strip();
    }

    private static String withoutCodeSpans(String text) {
        var result = new StringBuilder();
        int previous = 0;
        for (var span : atf.governance.markdown.MarkdownCodeSpans.ranges(text)) {
            result.append(text, previous, span.opening()).append(" technical ");
            previous = span.end();
        }
        return result.append(text.substring(previous)).toString();
    }

    private static int words(String text) { return (int) WORD.matcher(text).results().count(); }

    private static CommentLine withoutComments(String line, boolean open) {
        var reader = new atf.governance.markdown.MarkdownSource.Reader();
        if (open) reader.visible("<!--");
        return new CommentLine(reader.visible(line), !reader.closed());
    }

    private static final class CommentLine {
        private final String text;
        private final boolean open;

        private CommentLine(String text, boolean open) { this.text = text; this.open = open; }
        private String text() { return text; }
        private boolean open() { return open; }
    }
    private static final class Paragraph {
        private final StringBuilder text = new StringBuilder();
        private int start;
    }
    private static final class Disclosure {
        private final boolean open;
        private final StringBuilder summary = new StringBuilder();
        private boolean summaryOpen;
        private boolean summaryClosed;

        private Disclosure(boolean open) { this.open = open; }
    }
}
