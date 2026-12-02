package atf.governance.documentation;

import java.nio.file.Path;
import java.util.Objects;

/** Neutral immutable diagnostics; native runners and rendering are consumer-owned. */
public final class DocumentationGovernanceSupport {
    public record Violation(String code, Path file, int line, String finding, String rule, String fix) {
        public Violation {
            Objects.requireNonNull(code); Objects.requireNonNull(file); Objects.requireNonNull(finding);
            Objects.requireNonNull(rule); Objects.requireNonNull(fix);
            if (code.isBlank() || line < 1 || finding.isBlank() || rule.isBlank() || fix.isBlank())
                throw new IllegalArgumentException("GOV-DIAGNOSTIC: complete rule, position and repair required");
        }
        @Override public String toString() { return "\n[" + code + "] " + file + ":" + line + "\n  found: " + finding + "\n  rule: " + rule + "\n  fix: " + fix; }
    }
    public static Violation violation(String code, Path root, Path file, int line, String finding, String rule, String fix) {
        Path base = root.toAbsolutePath().normalize(), source = file.toAbsolutePath().normalize();
        if (!source.startsWith(base)) throw new IllegalArgumentException("GOV-PATH: diagnostic file escapes root");
        return new Violation(code, base.relativize(source), line, finding, rule, fix);
    }
    private DocumentationGovernanceSupport() { }
}
