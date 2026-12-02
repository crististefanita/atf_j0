package atf.governance.documentation.diagram;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** A legend explains one visual unit; operational prose remains at its document owner. */
public final class DocumentationCompositeLegendRules {
    private static final int MAX_BULLETS = 8;
    private static final int MAX_SENTENCES = 2;
    private static final int MAX_WORDS = 50;
    private static final Pattern FENCE = Pattern.compile("^\\s*(`{3,}|~{3,})(.*)$");
    private static final Pattern OPEN = Pattern.compile("(?i)<details\\b[^>]*>");
    private static final Pattern CLOSE = Pattern.compile("(?i)</details\\s*>");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}_]+(?:[-'][\\p{L}\\p{N}_]+)*");
    private static final Pattern SENTENCE = Pattern.compile("(?<=[.!?])(?=\\s|$)");

    private DocumentationCompositeLegendRules() {
    }

    public static List<Violation> validate(List<String> lines, Path root, Path file) {
        var violations = new ArrayList<Violation>();
        for (int index = 0; index < lines.size(); index++) {
            var fence = FENCE.matcher(lines.get(index));
            if (fence.matches()) {
                index = closingFence(lines, index + 1, fence.group(1));
                continue;
            }
            var opening = OPEN.matcher(lines.get(index));
            if (!opening.find()) continue;
            int summaryEnd = summaryEnd(lines, index);
            if (summaryEnd < 0 || !isLegendSummary(lines, index, summaryEnd)) continue;
            if (!opening.group().equals("<details>")) add(violations, root, file, index,
                    "DOC-LEGEND-COLLAPSED", "legend is not closed by default", "use <details> without open or presentation attributes");
            int closing = closingDetails(lines, index);
            if (closing < 0) {
                add(violations, root, file, index, "DOC-LEGEND-STRUCTURE", "legend has no closing details", "close the legend before the next section");
                break;
            }
            inspectBody(lines, summaryEnd + 1, closing, root, file, violations);
            index = closing;
        }
        return List.copyOf(violations);
    }

    public static boolean isLegendSummary(List<String> lines, int start, int end) {
        var summary = Pattern.compile("(?is)<summary\\b[^>]*>(.*?)</summary>")
                .matcher(String.join(" ", lines.subList(start, end + 1)));
        if (!summary.find()) return false;
        String label = summary.group(1).replaceAll("<[^>]*>", "").trim();
        return label.matches("(?iu)(?:diagram\\s+)?legend(?:ă|a)?(?:\\s|[—:–-]|$).*");
    }

    private static int summaryEnd(List<String> lines, int start) {
        for (int index = start; index < Math.min(lines.size(), start + 5); index++) {
            if (lines.get(index).contains("</summary>")) return index;
        }
        return -1;
    }

    private static int closingFence(List<String> lines, int start, String marker) {
        for (int index = start; index < lines.size(); index++) {
            var candidate = FENCE.matcher(lines.get(index));
            if (candidate.matches() && candidate.group(1).charAt(0) == marker.charAt(0)
                    && candidate.group(1).length() >= marker.length() && candidate.group(2).isBlank()) return index;
        }
        return lines.size();
    }

    private static int closingDetails(List<String> lines, int opening) {
        int depth = 0;
        for (int index = opening; index < lines.size(); index++) {
            var fence = FENCE.matcher(lines.get(index));
            if (fence.matches()) {
                index = closingFence(lines, index + 1, fence.group(1));
                continue;
            }
            depth += (int) OPEN.matcher(lines.get(index)).results().count();
            depth -= (int) CLOSE.matcher(lines.get(index)).results().count();
            if (depth == 0) return index;
        }
        return -1;
    }

    private static void inspectBody(List<String> lines, int start, int end, Path root, Path file, List<Violation> violations) {
        var bullet = new StringBuilder();
        int bulletStart = start, count = 0;
        boolean proseReported = false;
        for (int index = start; index < end; index++) {
            String line = lines.get(index), text = line.trim();
            if (text.isEmpty()) continue;
            if (line.startsWith("- ")) {
                inspectBullet(bullet, bulletStart, root, file, violations);
                bullet = new StringBuilder(line.substring(2).trim());
                bulletStart = index;
                count++;
                if (bullet.isEmpty()) add(violations, root, file, index, "DOC-LEGEND-SCHEMATIC",
                        "legend contains an empty bullet", "state one relationship or boundary in each bullet");
            } else if (text.startsWith("|")) {
                inspectBullet(bullet, bulletStart, root, file, violations);
                bullet.setLength(0);
            } else if (!bullet.isEmpty() && line.startsWith("  ") && !text.startsWith("- ")
                    && !text.matches("(?:[-+*]|[0-9]+[.)])\\s+.*") && !text.startsWith("<") && !text.startsWith("#") && !FENCE.matcher(line).matches()) {
                bullet.append(' ').append(text);
            } else {
                inspectBullet(bullet, bulletStart, root, file, violations);
                bullet.setLength(0);
                if (!proseReported) {
                    add(violations, root, file, index, "DOC-LEGEND-SCHEMATIC", "legend contains prose, nested content or an example outside flat bullets",
                            "write concise - bullets; move headings, procedures, examples and nested details to their owning section");
                    proseReported = true;
                }
                var fence = FENCE.matcher(line);
                if (fence.matches()) index = closingFence(lines, index + 1, fence.group(1));
            }
        }
        inspectBullet(bullet, bulletStart, root, file, violations);
        if (count < 1 || count > MAX_BULLETS) add(violations, root, file, start, "DOC-LEGEND-BULLETS",
                "legend has " + count + " bullets", "keep 1–8 flat bullets for relationships, boundaries and verification; tables supplement them");
    }

    private static void inspectBullet(StringBuilder bullet, int line, Path root, Path file, List<Violation> violations) {
        if (bullet.isEmpty()) return;
        String visible = bullet.toString().replaceAll("!?\\[([^]]*)]\\([^)]*\\)", "$1")
                .replaceAll("`+[^`]+`+", "code").replaceAll("<[^>]*>", "");
        long sentences = SENTENCE.matcher(visible).results().count(), words = WORD.matcher(visible).results().count();
        if (sentences > MAX_SENTENCES || words > MAX_WORDS) add(violations, root, file, line,
                "DOC-LEGEND-DENSE", "legend bullet has " + sentences + " sentence endings and " + words + " visible words",
                "keep at most two sentences and 50 visible words per bullet; move detailed rationale to the owner section");
    }

    private static void add(List<Violation> violations, Path root, Path file, int line, String code, String finding, String fix) {
        violations.add(DocumentationGovernanceSupport.violation(code, root, file, line + 1, finding,
                "every real legend is collapsed and schematic, including root, module and normative documentation", fix));
    }
}
