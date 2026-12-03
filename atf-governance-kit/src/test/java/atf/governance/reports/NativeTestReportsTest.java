package atf.governance.reports;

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

    @Test void failuresAndSkipsRemainActualOutcomes() throws Exception {
        for (String outcome : new String[] {"failure", "error", "skipped"}) {
            String xml = "<testsuite tests='1' failures='" + (outcome.equals("failure") ? 1 : 0)
                    + "' errors='" + (outcome.equals("error") ? 1 : 0) + "' skipped='" + (outcome.equals("skipped") ? 1 : 0)
                    + "'><testcase classname='Example' name='works'><" + outcome + "/></testcase></testsuite>";
            assertEquals("FAILED", NativeTestReports.read(report(xml), Set.of("Example#works")).get("status"));
        }
    }
}
