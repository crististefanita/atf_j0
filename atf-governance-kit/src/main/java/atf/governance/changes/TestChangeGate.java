package atf.governance.changes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Repository-neutral admission policy and source-bound receipt verification. */
public final class TestChangeGate {
    public static final String BASE_PROPERTY = "atf.governance.testChanges.baseRef";
    public static final String BASE_ENV = "ATF_TEST_CHANGE_BASE_REF";
    public static final String EVIDENCE_DIRECTORY_PROPERTY = "atf.governance.testChanges.evidenceDirectory";
    public static final String RUN_STAMP_PROPERTY = "atf.governance.testChanges.runStamp";

    /** Exact source identity, applied controls and repair-oriented rejection diagnostics. */
    public record Result(String base, String head, String tree, String diffSha256, String repositorySha256,
            List<TestChangeControl> controls, List<String> violations, List<String> changedPaths) {
        public Result {
            controls = List.copyOf(controls);
            violations = List.copyOf(violations);
            changedPaths = List.copyOf(changedPaths);
        }

        public boolean accepted() { return violations.isEmpty(); }
    }

    private TestChangeGate() { }

    public static String baseRef(String property, Map<String, String> environment) {
        String base = property == null || property.isBlank() ? environment.get(BASE_ENV) : property;
        boolean ci = environment.containsKey("CI") && !"false".equalsIgnoreCase(environment.get("CI"));
        if (base == null || base.isBlank()) {
            if (ci) throw new IllegalStateException("TEST-CHANGE-BASE: CI requires " + BASE_PROPERTY + " or " + BASE_ENV);
            return "HEAD";
        }
        if (ci && !base.strip().matches("[a-f0-9]{40}|[a-f0-9]{64}"))
            throw new IllegalStateException("TEST-CHANGE-BASE: CI requires the immutable review-base commit");
        return base.strip();
    }

    public static List<TestChangeControl> readControls(Path root, Path feedbackDirectory, Path baselineFile)
            throws IOException {
        Path checkout = root.toRealPath();
        return TestChangeRegister.read(checkout, owned(checkout, feedbackDirectory, true), owned(checkout, baselineFile, false));
    }

    public static Result evaluate(Path root, String baseRef, Path feedbackDirectory, Path baselineFile,
            List<String> protectedRoots, LocalDate today, Path evidenceDirectory) throws IOException {
        return evaluate(root, baseRef, feedbackDirectory, baselineFile, protectedRoots, today, evidenceDirectory, List.of());
    }

    /** Exact generated publication pointers can be excluded to permit metadata-only promotion. */
    public static Result evaluate(Path root, String baseRef, Path feedbackDirectory, Path baselineFile,
            List<String> protectedRoots, LocalDate today, Path evidenceDirectory, List<String> publicationPointers)
            throws IOException {
        return evaluate(root, baseRef, feedbackDirectory, baselineFile, protectedRoots, today, evidenceDirectory,
                publicationPointers, List.of());
    }

    /** Generated output roots exclude only ignored, untracked files from the protected-path inspection. */
    public static Result evaluate(Path root, String baseRef, Path feedbackDirectory, Path baselineFile,
            List<String> protectedRoots, LocalDate today, Path evidenceDirectory, List<String> publicationPointers,
            List<String> ignoredOutputRoots) throws IOException {
        Path checkout = root.toRealPath();
        Path feedback = owned(checkout, feedbackDirectory, true), baseline = owned(checkout, baselineFile, false);
        String feedbackPath = TestChangeRegister.relative(checkout, feedback);
        String baselinePath = TestChangeRegister.relative(checkout, baseline);
        validateProfile(protectedRoots, feedbackPath, baselinePath);
        var controls = TestChangeRegister.read(checkout, feedback, baseline);
        if (publicationPointers.stream().anyMatch(path -> !TestChangeRegister.exactPath(path)
                || protectedPath(path, protectedRoots) || path.equals(baselinePath))
                || publicationPointers.size() != Set.copyOf(publicationPointers).size())
            throw new IllegalArgumentException("TEST-CHANGE-PROFILE: publication pointers must be unique exact files outside the protected scope");
        if (ignoredOutputRoots.stream().anyMatch(path -> !path.endsWith("/")
                || !TestChangeRegister.exactPath(path.substring(0, path.length() - 1))
                || !protectedPath(path + "generated-output", protectedRoots))
                || ignoredOutputRoots.size() != Set.copyOf(ignoredOutputRoots).size())
            throw new IllegalArgumentException("TEST-CHANGE-PROFILE: generated outputs require exact owned directory roots");
        var state = GitChangeSnapshot.capture(checkout, baseRef, protectedRoots, feedbackPath, baselinePath,
                publicationPointers, ignoredOutputRoots);
        var issues = new LinkedHashSet<String>();
        if (!state.divergentPaths().isEmpty())
            issues.add("TEST-CHANGE-INDEX: reconcile staged and working bytes before testing " + state.divergentPaths());
        var applied = new LinkedHashSet<TestChangeControl>();
        for (var control : controls) {
            for (String path : control.paths().stream().sorted().toList()) {
                if (!protectedPath(path, protectedRoots))
                    issues.add("TEST-CHANGE-SCOPE " + control.id() + ": move " + path + " to its owning register");
            }
        }
        var changed = new LinkedHashSet<String>();
        for (var change : state.changes()) {
            if (!protectedPath(change.path(), protectedRoots)) continue;
            changed.add(change.path());
            admit(change, state.base(), today, controls, applied, issues);
        }
        var result = new Result(state.base(), state.head(), state.tree(), state.diffSha256(),
                state.repositorySha256(), List.copyOf(applied), List.of(), List.copyOf(changed));
        for (var control : applied) {
            if (control.status().equals("VERIFIED")) {
                try {
                    TestChangeReceipts.verify(checkout, evidenceDirectory, result, control);
                } catch (IOException rejected) {
                    issues.add(rejected.getMessage());
                }
            }
        }
        return new Result(result.base(), result.head(), result.tree(), result.diffSha256(), result.repositorySha256(),
                result.controls(), List.copyOf(issues), result.changedPaths());
    }

    private static void admit(GitChangeSnapshot.Change change, String base, LocalDate today,
            List<TestChangeControl> controls, Set<TestChangeControl> applied, Set<String> issues) {
        if (!TestChangeRegister.exactPath(change.path())) {
            issues.add("TEST-CHANGE-PATH: use a canonical exact Git path for " + change.path());
            return;
        }
        if (!Set.of("A", "M", "D", "T").contains(change.kind())) {
            issues.add("TEST-CHANGE-CONFLICT: resolve Git state " + change.kind() + " for " + change.path());
            return;
        }
        var eligible = controls.stream().filter(control -> control.base().equals(base))
                .filter(control -> Set.of("ACTIVE", "VERIFIED").contains(control.status()))
                .filter(control -> control.paths().contains(change.path()))
                .filter(control -> !control.expires().isBefore(today))
                .filter(control -> !change.kind().equals("D") || control.allowDelete()).toList();
        if (eligible.size() == 1) {
            applied.add(eligible.getFirst());
        } else if (eligible.isEmpty()) {
            issues.add("TEST-CHANGE-REQUIRED " + change.kind() + " " + change.path()
                    + ": add a unique unexpired ACTIVE owner control for base " + base + " and this exact path"
                    + (change.kind().equals("D") ? " with allowDelete: true" : ""));
        } else {
            issues.add("TEST-CHANGE-AMBIGUOUS " + change.path() + ": select one control from "
                    + eligible.stream().map(TestChangeControl::id).toList());
        }
    }

    private static Path owned(Path root, Path userPath, boolean directory) throws IOException {
        Path resolved = root.resolve(userPath).normalize();
        if (!resolved.startsWith(root) || resolved.equals(root)
                || (directory ? !Files.isDirectory(resolved) : !Files.isRegularFile(resolved))
                || !resolved.toRealPath().equals(resolved)) {
            throw new IOException("TEST-CHANGE-DOC: restore the owned " + (directory ? "feedback directory " : "baseline ")
                    + userPath);
        }
        return resolved;
    }

    private static void validateProfile(List<String> roots, String feedback, String baseline) {
        var seen = new TreeMap<String, String>();
        for (String entry : roots) {
            String path = entry != null && entry.endsWith("/") ? entry.substring(0, entry.length() - 1) : entry;
            if (!TestChangeRegister.exactPath(path) || seen.putIfAbsent(entry.toLowerCase(Locale.ROOT), entry) != null)
                throw new IllegalArgumentException("TEST-CHANGE-PROFILE: declare unique exact file and directory roots");
        }
        if (seen.isEmpty() || protectedPath(baseline, roots)
                || protectedPath(feedback + "/example.md", roots)
                || roots.stream().anyMatch(path -> path.toLowerCase(Locale.ROOT)
                        .startsWith(feedback.toLowerCase(Locale.ROOT) + "/")))
            throw new IllegalArgumentException("TEST-CHANGE-PROFILE: protect a nonempty scope outside the control Markdown");
    }

    static boolean protectedPath(String path, List<String> roots) {
        String folded = path.toLowerCase(Locale.ROOT);
        return roots.stream().map(root -> root.toLowerCase(Locale.ROOT))
                .anyMatch(root -> root.endsWith("/") ? folded.startsWith(root) : folded.equals(root));
    }
}
