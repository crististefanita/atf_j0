package atf.governance.reports;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class NativeTestReportsTest {
    @TempDir Path root;

    private Path report(String xml) throws Exception { return Files.writeString(root.resolve("native.xml"), xml); }

    @Test void exactIdentityAndCounterReconciliationRejectsFalseGreenThenAllowsRepair() throws Exception {
        String xml = "<testsuite tests='1' failures='0' errors='0' skipped='0'><testcase classname='Example' name='works'/></testsuite>";
        assertEquals("PASSED", NativeTestReports.read(report(xml), Set.of("Example#works")).get("status"));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestReports.read(report(xml.replace("tests='1'", "tests='0'")), Set.of("Example#works")));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestReports.read(report(xml), Set.of("Example#other")));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestReports.read(report(xml), Set.of()));
        assertEquals(1, NativeTestReports.read(report(xml), Set.of("Example#works")).get("tests"));
    }

    @Test void reportSelectionRejectsNestedCasesAndContradictoryOutcomes() throws Exception {
        var expected = Set.of("Example#works");
        String opening = "<testsuite tests='1' failures='0' errors='0' skipped='0'>";
        String testCase = "<testcase classname='Example' name='works'/>";
        String closing = "</testsuite>";
        var nested = assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestReports.selected(
                report(opening + "<system-out>" + testCase + "</system-out>" + closing), expected));
        assertEquals("REPORT-NATIVE-TESTS", nested.code());
        assertTrue(nested.getMessage().contains("REPORT-NATIVE-CASE"));
        for (String outcome : new String[] {"failure", "error", "skipped"}) {
            String contradictory = testCase.replace("/>", "><" + outcome + "/></testcase>");
            var mismatch = assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestReports.selected(
                    report(opening + contradictory + closing), expected));
            assertEquals("REPORT-NATIVE-TESTS", mismatch.code());
            assertTrue(mismatch.getMessage().contains("REPORT-NATIVE-COUNTS"));
        }
        var repaired = NativeTestReports.selected(report(opening + testCase + closing), expected);
        assertTrue(repaired.passed());
        assertEquals(1, repaired.cases().size());
    }

    @Test void failuresAndSkipsRemainActualOutcomes() throws Exception {
        for (String outcome : new String[] {"failure", "error", "skipped"}) {
            String xml = "<testsuite tests='1' failures='" + (outcome.equals("failure") ? 1 : 0)
                    + "' errors='" + (outcome.equals("error") ? 1 : 0) + "' skipped='" + (outcome.equals("skipped") ? 1 : 0)
                    + "'><testcase classname='Example' name='works'><" + outcome + "/></testcase></testsuite>";
            assertEquals("FAILED", NativeTestReports.read(report(xml), Set.of("Example#works")).get("status"));
        }
    }

    @Test void receiptBindsTheNativeSelectionAndPublishedBytes() throws Exception {
        String run = "75bb9239-a11c-467f-aed0-9b5b13e2b2e8", source = "a".repeat(40);
        var selection = new SelectionEvidence.Selection(run, source, "consumer", "example.Example", 0);
        String xml = """
                <testsuite tests="1" failures="0" errors="0" skipped="0"><properties>
                <property name="atf.evidence.runId" value="%s"/>
                <property name="atf.evidence.source" value="%s"/>
                <property name="test" value="example.Example"/>
                </properties><testcase classname="example.Example" name="works[1]"/></testsuite>
                """.formatted(run, source);
        String html = "<style data-atf-inline=\"spark-style.css\"></style>";
        Path published = Files.writeString(root.resolve("report.html"), html);
        String launch = "ATF evidence launch " + run + "\nExtent report: /owned/report.html\n";
        Files.writeString(root.resolve("launch.log"), launch);
        report(xml);
        var junit = java.util.List.of("native.xml");
        var extent = java.util.List.of("report.html");

        var receipt = SelectionEvidence.bind(root, selection, "launch.log", junit, extent);
        assertTrue(receipt.passed());
        assertEquals("example.Example#works[1]", receipt.invocations().getFirst().identity());
        SelectionEvidence.verify(root, receipt);
        Files.writeString(published, html + "<p>changed</p>");
        assertThrows(java.io.IOException.class, () -> SelectionEvidence.verify(root, receipt));
        Files.writeString(published, "<html>Fallback</html>");
        assertThrows(java.io.IOException.class, () -> SelectionEvidence.bind(root, selection, "launch.log", junit, extent));
        Files.writeString(published, html);
        Files.writeString(root.resolve("launch.log"), launch.replace("report.html", "other.html"));
        assertThrows(java.io.IOException.class, () -> SelectionEvidence.bind(root, selection, "launch.log", junit, extent));
        Files.writeString(root.resolve("launch.log"), launch);
        report(xml.replace(run, "b01c9a13-be8c-4959-b7ec-9daec3202b45"));
        assertThrows(java.io.IOException.class, () -> SelectionEvidence.bind(root, selection, "launch.log", junit, extent));
        report(xml);
        assertThrows(java.io.IOException.class, () -> SelectionEvidence.bind(root, selection, "launch.log", junit, java.util.List.of()));
        SelectionEvidence.verify(root, receipt);
    }

    @Test void evidenceCommandPreservesTheSummaryAndStatusForOriginalReceipts() throws Exception {
        String run = "75bb9239-a11c-467f-aed0-9b5b13e2b2e8";
        String source = "a".repeat(40);
        for (int exit : new int[] {0, 1}) {
            Path dossier = Files.createDirectory(root.resolve("run-" + exit));
            Path junit = Files.createDirectory(dossier.resolve("junit"));
            Path extent = Files.createDirectory(dossier.resolve("extent"));
            Files.writeString(dossier.resolve("selection.properties"),
                    "runId=%s%nsource=%s%nmodule=consumer%nselector=example.Example%n".formatted(run, source));
            Files.writeString(dossier.resolve("exit-code.txt"), Integer.toString(exit));
            Files.writeString(dossier.resolve("launch.log"),
                    "ATF evidence launch " + run + "\nExtent report: /owned/report.html\n");
            Files.writeString(extent.resolve("report.html"), "<style data-atf-inline=\"spark-style.css\"></style>");
            Files.writeString(junit.resolve("TEST-example.Example.xml"), """
                    <testsuite tests="1" failures="%d" errors="0" skipped="0"><properties>
                    <property name="atf.evidence.runId" value="%s"/>
                    <property name="atf.evidence.source" value="%s"/>
                    <property name="test" value="example.Example"/>
                    </properties><testcase classname="example.Example" name="works">%s</testcase></testsuite>
                    """.formatted(exit, run, source, exit == 0 ? "" : "<failure message=\"rejected\"/>"));
            var bytes = new ByteArrayOutputStream();
            try (var summary = new PrintStream(bytes, false, StandardCharsets.UTF_8)) {
                int expected = exit == 0 ? 0 : 2;
                assertEquals(expected, SelectionEvidenceCli.run(new String[] {"record", dossier.toString()}, summary));
                assertEquals(expected, SelectionEvidenceCli.run(new String[] {"verify", dossier.toString()}, summary));
            }
            String verdict = exit == 0 ? "PASSED" : "NOT_QUALIFIED";
            String summary = "%s %s (1 JUnit invocations, 1 Extent files)%n".formatted(verdict, run);
            assertEquals(summary.repeat(2), bytes.toString(StandardCharsets.UTF_8));
        }
    }
}
