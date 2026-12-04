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
