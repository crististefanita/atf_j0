package atf.governance.changes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestChangeGateTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 4);
    private static final String REPOSITORY = "https://example.test/producer.git";
    private static final String ORIGINAL = "suite/src/test/Original.java";
    private static final String ADDED = "suite/src/test/Additional.java";
    private static final String FEEDBACK = "docs/feedback/Owner.md";
    private static final String BASELINE = "docs/governance/Baseline.md";
    private static final String POINTER = "config/documentation-editions.json";
    private static final String OWNER = "sample.NativeGateTest";
    private static final String CONTROL_ID = "FIXTURE-CONTROL";
    private static final String PROOF = "mvn -B -Dtest=" + OWNER + " test";
    private static final String FENCE = "\u0060\u0060\u0060";

    @TempDir Path temp;
    private Path root;
    private String base;

    @BeforeEach
    void reserveLocalGitFixture() throws IOException {
        root = Files.createDirectory(temp.resolve("checkout"));
        git("init", "--initial-branch=main");
        git("remote", "add", "origin", REPOSITORY);
        git("config", "user.email", "fixture@example.test");
        git("config", "user.name", "Governance Fixture");
        write(ORIGINAL, "original\n");
        write(FEEDBACK, "# Active feedback\n");
        write(BASELINE, "# Verified baseline\n");
        write(POINTER, "{}\n");
        write(".gitignore", "Additional.java\n*.build\n");
        git("add", "--all");
        git("commit", "-m", "Original reviewed source");
        base = git("rev-parse", "HEAD");
    }

    @Test
    void rejectsWrongBaseDuplicateExpiredAndIgnoredUncontrolledPaths() throws IOException {
        write(ADDED, "ignored, but protected\n");
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED", ADDED);
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", "a".repeat(40), "2026-12-08", PROOF, false, null, ADDED));
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED", ADDED);
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2026-12-03", PROOF, false, null, ADDED));
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED", ADDED);
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2026-12-08", PROOF, false, null, ADDED)
                + row("FIXTURE-OVERLAP", "ACTIVE", base, "2026-12-08", PROOF, false, null, ADDED));
        assertIssue(evaluate(null), "TEST-CHANGE-AMBIGUOUS", ADDED);
        write(FEEDBACK, active(false, ADDED));
        assertTrue(evaluate(null).accepted());
        assertThrows(IllegalStateException.class, () -> TestChangeGate.baseRef(null, Map.of("CI", "true")));
        assertThrows(IllegalStateException.class, () -> TestChangeGate.baseRef("main", Map.of("CI", "true")));
        assertEquals(base, TestChangeGate.baseRef(base, Map.of("CI", "true")));
        assertThrows(IOException.class, () -> TestChangeGate.evaluate(root, "bad-base", Path.of("docs/feedback"),
                Path.of(BASELINE), List.of("suite/src/test/"), TODAY, null));
    }

    @Test
    void requiresSeparateDeletionConsentAndReplacementInRename() throws IOException {
        git("mv", ORIGINAL, "suite/src/test/Renamed.java");
        write(FEEDBACK, active(false, ORIGINAL, "suite/src/test/Renamed.java"));
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED D", ORIGINAL);
        write(FEEDBACK, active(true, ORIGINAL));
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED A", "suite/src/test/Renamed.java");
        write(FEEDBACK, active(true, ORIGINAL, "suite/src/test/Renamed.java"));
        assertTrue(evaluate(null).accepted());
    }

    @Test
    void catchesDivergentStagedBytesAndCommittedChangesHiddenByReversion() throws IOException {
        write(FEEDBACK, active(false, ORIGINAL));
        write(ORIGINAL, "staged value\n");
        git("add", ORIGINAL);
        write(ORIGINAL, "different working value\n");
        assertIssue(evaluate(null), "TEST-CHANGE-INDEX", ORIGINAL);
        write(ORIGINAL, "staged value\n");
        assertTrue(evaluate(null).accepted());
        git("commit", "-m", "Committed test change");
        write(ORIGINAL, "original\n");
        git("add", ORIGINAL);
        write(FEEDBACK, "# No open control\n");
        assertIssue(evaluate(null), "TEST-CHANGE-REQUIRED M", ORIGINAL);
    }

    @Test
    void ignoresOnlyUntrackedGeneratedOutputInTheDeclaredOwnedRoot() throws IOException {
        String generated = "suite/src/test/obj/runner.build", authored = "suite/src/test/obj/Reviewed.java";
        write(generated, "output from the native test process\n");
        var protectedRoots = List.of("suite/src/test/");
        var ignoredRoots = List.of("suite/src/test/obj/");
        assertTrue(TestChangeGate.evaluate(root, base, Path.of("docs/feedback"), Path.of(BASELINE),
                protectedRoots, TODAY, null, List.of(), ignoredRoots).accepted());
        write(authored, "authored source that must be reviewed\n");
        assertIssue(TestChangeGate.evaluate(root, base, Path.of("docs/feedback"), Path.of(BASELINE),
                protectedRoots, TODAY, null, List.of(), ignoredRoots), "TEST-CHANGE-REQUIRED", authored);
        git("add", "-f", generated);
        assertIssue(TestChangeGate.evaluate(root, base, Path.of("docs/feedback"), Path.of(BASELINE),
                protectedRoots, TODAY, null, List.of(), ignoredRoots), "TEST-CHANGE-REQUIRED", generated);
    }

    @Test
    void rejectsMisplacedAndDuplicateMarkdownControls() throws IOException {
        write(FEEDBACK, row(CONTROL_ID, "VERIFIED", base, "2026-12-08", PROOF, false, "b".repeat(64), ORIGINAL));
        assertTrue(assertThrows(IOException.class, () -> evaluate(null)).getMessage().contains("TEST-CHANGE-SCHEMA"));
        write(FEEDBACK, active(false, ORIGINAL) + active(false, ORIGINAL));
        assertTrue(assertThrows(IOException.class, () -> evaluate(null)).getMessage().contains("TEST-CHANGE-ID"));
        write(FEEDBACK, active(false, ORIGINAL).replace("    status: ACTIVE", "    status: ACTIVE\n    status: ACTIVE"));
        assertTrue(assertThrows(IOException.class, () -> evaluate(null)).getMessage().contains("TEST-CHANGE-SCHEMA"));
    }

    @Test
    void receiptBindsNativeFailureAndPassingIdentityAndSurvivesOnlyMetadataPromotion() throws IOException {
        write(ORIGINAL, "candidate\n");
        git("add", ORIGINAL);
        write(FEEDBACK, active(false, ORIGINAL));
        Path archive = temp.resolve("archive"), scope = temp.resolve("scope.properties");
        var admitted = evaluate(null);
        var control = admitted.controls().getFirst();
        String stamp = TestChangeReceipts.prepare(root, admitted, control, scope);
        Path positive = Files.writeString(temp.resolve("pass.xml"), surefire(stamp, OWNER, "gate", ""));
        Path rejected = Files.writeString(temp.resolve("reject.xml"), surefire(stamp, OWNER, "other",
                "TEST-CHANGE-REQUIRED M " + ORIGINAL + ": register this path for base " + base));
        assertTrue(assertThrows(IOException.class,
                () -> TestChangeReceipts.record(root, admitted, control, scope, archive, positive, rejected))
                .getMessage().contains("TEST-PROOF-REJECTION"));
        Files.writeString(rejected, surefire(stamp, OWNER, "gate",
                "TEST-CHANGE-REQUIRED M suite/src/test/Foreign.java: register this path for base " + base));
        assertTrue(assertThrows(IOException.class,
                () -> TestChangeReceipts.record(root, admitted, control, scope, archive, positive, rejected))
                .getMessage().contains("TEST-PROOF-OUTCOME"));
        Files.writeString(rejected, surefire(stamp, OWNER, "gate",
                "TEST-CHANGE-REQUIRED M " + ORIGINAL + ": register this path for base " + base));
        String digest = TestChangeReceipts.record(root, admitted, control, scope, archive, positive, rejected);
        write(FEEDBACK, "# Closed feedback\n");
        write(BASELINE, row(CONTROL_ID, "VERIFIED", base, "2026-12-08", PROOF, false, digest, ORIGINAL));
        write(POINTER, "{\"publication\":\"updated\"}\n");
        git("add", "--all");
        git("commit", "-m", "Promote verified native receipt");
        assertIssue(evaluate(null), "TEST-PROOF-REQUIRED", CONTROL_ID);
        assertTrue(evaluate(archive).accepted(), () -> "The exact native proof must survive metadata-only promotion");
        write(ORIGINAL, "stale candidate\n");
        assertIssue(evaluate(archive), "TEST-PROOF-SOURCE", CONTROL_ID);
        write(ORIGINAL, "candidate\n");
        Files.writeString(archive.resolve(digest).resolve("passing-0001.xml"), "changed native report");
        assertIssue(evaluate(archive), "TEST-PROOF-REPORT", "passing-0001.xml");
    }

    @Test
    void verifiedReceiptRequiresTheReviewedHistoryAndRepository() throws IOException {
        write(ORIGINAL, "candidate\n");
        git("add", ORIGINAL);
        git("commit", "-m", "Review the fixture candidate");
        write(FEEDBACK, active(false, ORIGINAL));
        Path archive = temp.resolve("archive"), scope = temp.resolve("scope.properties");
        var admitted = evaluate(null);
        var control = admitted.controls().getFirst();
        String stamp = TestChangeReceipts.prepare(root, admitted, control, scope);
        Path positive = Files.writeString(temp.resolve("pass.xml"), surefire(stamp, OWNER, "gate", ""));
        Path rejected = Files.writeString(temp.resolve("reject.xml"), surefire(stamp, OWNER, "gate",
                "TEST-CHANGE-REQUIRED M " + ORIGINAL + ": register this path for base " + base));
        String digest = TestChangeReceipts.record(root, admitted, control, scope, archive, positive, rejected);
        write(FEEDBACK, "# Closed feedback\n");
        write(BASELINE, row(CONTROL_ID, "VERIFIED", base, "2026-12-08", PROOF, false, digest, ORIGINAL));
        git("add", "--all");
        git("commit", "-m", "Promote the reviewed receipt");
        String promoted = git("rev-parse", "HEAD");
        String promotedTree = git("rev-parse", "HEAD^{tree}");
        assertTrue(evaluate(archive).accepted());

        String sibling = git("commit-tree", promotedTree, "-p", base, "-m", "Replay the same tree outside the review");
        git("checkout", "--detach", sibling);
        assertEquals(promotedTree, git("rev-parse", "HEAD^{tree}"));
        assertIssue(evaluate(archive), "TEST-PROOF-SOURCE", "archived head is not in this checkout's reviewed history");
        git("checkout", "--detach", promoted);
        assertTrue(evaluate(archive).accepted());

        git("remote", "set-url", "origin", "https://example.test/another-producer.git");
        assertIssue(evaluate(archive), "TEST-PROOF-SOURCE", CONTROL_ID);
        git("remote", "set-url", "origin", REPOSITORY);
        assertTrue(evaluate(archive).accepted());
    }

    private TestChangeGate.Result evaluate(Path archive) throws IOException {
        return TestChangeGate.evaluate(root, base, Path.of("docs/feedback"), Path.of(BASELINE),
                List.of("suite/src/test/"), TODAY, archive, List.of(POINTER));
    }


    @Test
    void preflightRejectsUnreviewedPathsAndStaleOrAmbiguousNativeSelectors() throws IOException {
        write("pom.xml", "<project><artifactId>fixture</artifactId></project>");
        write("src/test/java/sample/NativeGateTest.java", """
                package sample;
                import org.junit.jupiter.api.Test;
                class NativeGateTest {
                    @Test void gate() {}
                }
                """);
        write("roots.txt", "suite/src/test/\n");
        write(ORIGINAL, "reviewed change\n");
        var args = new String[]{"preflight", root.toString(), base, "docs/feedback", BASELINE, "roots.txt", "-"};
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("TEST-CHANGE-REQUIRED"));
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", PROOF, false, null, ORIGINAL, ADDED));
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("paths outside"));
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", PROOF, false, null, ORIGINAL));
        assertEquals("TEST-CHANGE-PREFLIGHT-ACCEPTED", TestChangeCli.execute(args));
        assertFalse(Files.exists(root.resolve("target")), "Preflight must complete before Maven creates output");

        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", PROOF.replace(OWNER, "sample.Missing"),
                false, null, ORIGINAL));
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("sample.Missing"));
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", PROOF.replace(OWNER, "NativeGateTest"),
                false, null, ORIGINAL));
        write("src/test/java/other/NativeGateTest.java", "package other; class NativeGateTest {}");
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("one Maven test class"));
    }

    @Test
    void preflightRequiresTheExactDotNetFilterAndAnOwnedExistingProject() throws IOException {
        write("roots.txt", "suite/src/test/\n");
        write(ORIGINAL, "reviewed change\n");
        var args = new String[]{"preflight", root.toString(), base, "docs/feedback", BASELINE, "roots.txt", "-"};
        String proof = "dotnet test suite/Suite.Checks.csproj --filter FullyQualifiedName=Sample.Gate.RefusesChanges";
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", proof, false, null, ORIGINAL));
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("restore the declared project"));
        write("suite/Suite.Checks.csproj", "<Project />");
        assertEquals("TEST-CHANGE-PREFLIGHT-ACCEPTED", TestChangeCli.execute(args));
        write(FEEDBACK, row(CONTROL_ID, "ACTIVE", base, "2099-12-08", proof.replace("Name=", "Name~"), false, null, ORIGINAL));
        assertTrue(assertThrows(IOException.class, () -> TestChangeCli.execute(args)).getMessage().contains("exact native class or method"));
    }

    private static void assertIssue(TestChangeGate.Result result, String hint, String path) {
        assertFalse(result.accepted());
        assertTrue(result.violations().stream().anyMatch(issue -> issue.contains(hint) && issue.contains(path)),
                () -> String.join("\n", result.violations()));
    }

    private String active(boolean delete, String... paths) {
        return row(CONTROL_ID, "ACTIVE", base, "2026-12-08", PROOF, delete, null, paths);
    }

    private static String row(String id, String status, String base, String expires, String proof,
            boolean delete, String digest, String... paths) {
        var lines = new ArrayList<>(List.of(FENCE + "yaml", "testChanges:", "  - id: " + id, "    status: " + status,
                "    base: " + base, "    expires: " + expires, "    reason: Change the native producer test coverage.",
                "    proof: " + proof, "    allowDelete: " + delete));
        if (digest != null) lines.add("    evidenceSha256: " + digest);
        lines.add("    paths:");
        for (String path : paths) lines.add("      - " + path);
        lines.add(FENCE);
        return String.join("\n", lines) + "\n\n";
    }

    private static String surefire(String stamp, String owner, String method, String rejection) {
        String failure = rejection.isEmpty() ? "" : "<failure>" + rejection + "</failure>";
        return """
                <testsuite name="%s" tests="1" failures="%d" errors="0" skipped="0">
                  <properties>
                    <property name="test" value="%s"/>
                    <property name="%s" value="%s"/>
                  </properties>
                  <testcase classname="%s" name="%s">%s</testcase>
                </testsuite>
                """.formatted(owner, rejection.isEmpty() ? 0 : 1, OWNER,
                TestChangeGate.RUN_STAMP_PROPERTY, stamp, owner, method, failure);
    }

    private void write(String relative, String value) throws IOException {
        Path path = root.resolve(relative);
        Files.createDirectories(path.getParent());
        Files.writeString(path, value);
    }

    private String git(String... arguments) throws IOException {
        var command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(arguments));
        var process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
        try {
            if (!process.waitFor(15, TimeUnit.SECONDS)) throw new IOException("Fixture Git exceeded its limit");
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) throw new IOException("Fixture Git failed: " + output);
            return output.strip();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IOException("Fixture Git interrupted", stopped);
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
