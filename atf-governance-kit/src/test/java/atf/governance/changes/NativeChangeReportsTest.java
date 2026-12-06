package atf.governance.changes;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class NativeChangeReportsTest {
    private static final String BASE = "0".repeat(40);
    private static final String STAMP = "1".repeat(64);
    private static final String PATH = "suite/tests/NativeGateTests.cs";
    private static final String TYPE = "Sample.Governance.NativeGateTests";
    private static final String METHOD = "ChecksTestChangeAdmission";
    private static final String DIAGNOSTIC = "TEST-CHANGE-REQUIRED M " + PATH + ": register this path for base " + BASE;
    private static final String PY_FILE = "tests/governance/change_proof.py";
    private static final String PY_TEST = "test_accepts_reviewed_test_changes";
    private static final String PY_COMMAND = "python -m pytest -o junit_family=xunit1 " + PY_FILE + "::" + PY_TEST;

    @Test
    void acceptsOriginalTrxSelectionAndRefusesWrongMethodOrRunStamp() throws IOException {
        var selection = NativeChangeReports.selection("dotnet test Suite.csproj --filter FullyQualifiedName=" + TYPE + "." + METHOD);
        var passing = List.of(trx(METHOD, STAMP, ""));
        NativeChangeReports.validate(selection, passing, List.of(trx(METHOD, STAMP, DIAGNOSTIC)), STAMP, BASE, List.of(PATH));
        assertTrue(assertThrows(IOException.class, () -> NativeChangeReports.validate(selection, passing,
                List.of(trx("DifferentCase", STAMP, DIAGNOSTIC)), STAMP, BASE, List.of(PATH)))
                .getMessage().contains("TEST-PROOF-REJECTION"));
        assertTrue(assertThrows(IOException.class, () -> NativeChangeReports.validate(selection, passing,
                List.of(trx(METHOD, "2".repeat(64), DIAGNOSTIC)), STAMP, BASE, List.of(PATH)))
                .getMessage().contains("TEST-PROOF-STAMP"));
    }

    @Test
    void refusesAForgedAdmissionDiagnosticOutsideTheNativeFailureMessage() throws IOException {
        var selection = NativeChangeReports.selection("dotnet test Suite.csproj --filter FullyQualifiedName=" + TYPE + "." + METHOD);
        var passing = List.of(trx(METHOD, STAMP, ""));
        String unrelatedFailure = new String(trx(METHOD, STAMP, "Unrelated test failure"), StandardCharsets.UTF_8);
        byte[] misleading = unrelatedFailure.replace("</StdOut>", "\n" + DIAGNOSTIC + "</StdOut>")
                .getBytes(StandardCharsets.UTF_8);
        assertTrue(assertThrows(IOException.class, () -> NativeChangeReports.validate(selection, passing,
                List.of(misleading), STAMP, BASE, List.of(PATH))).getMessage().contains("TEST-PROOF-OUTCOME"));
    }

    @Test
    void acceptsOneOriginalPytestCaseAndRejectsOtherSelections() throws IOException {
        var selection = NativeChangeReports.selection(PY_COMMAND);
        var positive = List.of(pytestXml(PY_FILE, PY_TEST, STAMP, "", ""));
        var rejected = List.of(pytestXml(PY_FILE, PY_TEST, STAMP, DIAGNOSTIC, ""));
        NativeChangeReports.validate(selection, positive, rejected, STAMP, BASE, List.of(PATH));
        String windowsFile = PY_FILE.replace('/', '\\');
        NativeChangeReports.validate(selection, List.of(pytestXml(windowsFile, PY_TEST, STAMP, "", "")),
                List.of(pytestXml(windowsFile, PY_TEST, STAMP, "Failed: " + DIAGNOSTIC, "")),
                STAMP, BASE, List.of(PATH));
        assertPytestRejected(pytestXml("tests/other.py", PY_TEST, STAMP, "", ""), rejected, "TEST-PROOF-SELECTION");
        assertPytestRejected(pytestXml("C:\\" + windowsFile, PY_TEST, STAMP, "", ""), rejected, "TEST-PROOF-SELECTION");
        assertPytestRejected(pytestXml("other\\..\\" + windowsFile, PY_TEST, STAMP, "", ""), rejected, "TEST-PROOF-SELECTION");
        assertPytestRejected(pytestXml(PY_FILE, PY_TEST + "_other", STAMP, "", ""), rejected, "TEST-PROOF-SELECTION");
        assertPytestRejected(pytestXml(PY_FILE, PY_TEST, "2".repeat(64), "", ""), rejected, "TEST-PROOF-STAMP");
        assertPytestRejected(pytestXml("", PY_TEST, STAMP, "", ""), rejected, "TEST-PROOF-PYTEST");
        assertTrue(assertThrows(IOException.class, () -> NativeChangeReports.selection(PY_COMMAND + " -k proof"))
                .getMessage().contains("TEST-PROOF-SELECTION"));
        assertTrue(assertThrows(IOException.class, () -> NativeChangeReports.selection(PY_COMMAND.replace(PY_FILE, "../foreign.py")))
                .getMessage().contains("TEST-PROOF-SELECTION"));
    }

    @Test
    void refusesPytestWrongCountersSetupErrorsAndForgedFailureOutput() throws IOException {
        byte[] positive = pytestXml(PY_FILE, PY_TEST, STAMP, "", "");
        byte[] rejected = pytestXml(PY_FILE, PY_TEST, STAMP, DIAGNOSTIC, "");
        assertPytestRejected(positive, List.of(pytestXml(PY_FILE, PY_TEST, STAMP, "Unrelated error", DIAGNOSTIC)),
                "TEST-PROOF-OUTCOME");
        assertPytestRejected(positive, List.of(pytestXml(PY_FILE, PY_TEST, STAMP, DIAGNOSTIC.replace(PATH, "other.py"), "")),
                "TEST-PROOF-OUTCOME");
        var setupError = replace(replace(replace(rejected, "failures=\"1\"", "failures=\"0\""), "errors=\"0\"", "errors=\"1\""),
                "<failure ", "<error ");
        assertPytestRejected(positive, List.of(setupError), "TEST-PROOF-PYTEST");
        assertPytestRejected(replace(positive, "tests=\"1\"", "tests=\"2\""), List.of(rejected), "REPORT-NATIVE-COUNTS");
        assertPytestRejected(replace(positive, "</properties>", "<property name=\"" + TestChangeGate.RUN_STAMP_PROPERTY
                + "\" value=\"" + STAMP + "\"/></properties>"), List.of(rejected), "TEST-PROOF-STAMP");
    }

    private static void assertPytestRejected(byte[] positive, List<byte[]> rejected, String rule) throws IOException {
        var selection = NativeChangeReports.selection(PY_COMMAND);
        var error = assertThrows(IOException.class, () -> NativeChangeReports.validate(selection,
                List.of(positive), rejected, STAMP, BASE, List.of(PATH)));
        assertTrue(error.getMessage().contains(rule), error.getMessage());
    }

    private static byte[] replace(byte[] input, String previous, String next) {
        return new String(input, StandardCharsets.UTF_8).replace(previous, next).getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] pytestXml(String file, String name, String stamp, String failure, String output) {
        return """
                <testsuites><testsuite name="pytest" errors="0" failures="%d" skipped="0" tests="1">
                  <properties><property name="%s" value="%s"/></properties>
                  <testcase classname="tests.governance.change_proof" file="%s" name="%s">%s<system-out>%s</system-out></testcase>
                </testsuite></testsuites>
                """.formatted(failure.isEmpty() ? 0 : 1, TestChangeGate.RUN_STAMP_PROPERTY, stamp, file, name,
                failure.isEmpty() ? "" : "<failure message=\"" + failure + "\"/>", output).getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] trx(String method, String stamp, String failure) {
        boolean passed = failure.isEmpty();
        String test = "10d6df89-8502-473e-8943-743b62e3bc66";
        String execution = "8213be17-a599-4a2d-b7f6-a6efbe18c02d";
        return """
                <TestRun xmlns="http://microsoft.com/schemas/VisualStudio/TeamTest/2010">
                  <Results>
                    <UnitTestResult testId="%s" executionId="%s" outcome="%s">
                      <Output><StdOut>ATF_CHANGE_PROOF %s</StdOut>%s</Output>
                    </UnitTestResult>
                  </Results>
                  <TestDefinitions>
                    <UnitTest id="%s"><Execution id="%s"/><TestMethod className="%s" name="%s"/></UnitTest>
                  </TestDefinitions>
                  <ResultSummary outcome="%s">
                    <Counters total="1" executed="1" passed="%d" failed="%d" error="0" notExecuted="0"/>
                  </ResultSummary>
                </TestRun>
                """.formatted(test, execution, passed ? "Passed" : "Failed", stamp,
                passed ? "" : "<ErrorInfo><Message>" + failure + "</Message></ErrorInfo>",
                test, execution, TYPE, method, passed ? "Completed" : "Failed", passed ? 1 : 0, passed ? 0 : 1)
                .getBytes(StandardCharsets.UTF_8);
    }
}
