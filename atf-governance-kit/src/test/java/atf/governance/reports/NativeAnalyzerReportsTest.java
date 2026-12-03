package atf.governance.reports;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class NativeAnalyzerReportsTest {
    @TempDir Path root;

    private NativeAnalyzerReports.Profile profile() {
        return new NativeAnalyzerReports.Profile(Set.of("main.java", "test.java"), Set.of("main-classes", "test-classes"),
                Map.of("main.java", "a".repeat(64), "test.java", "b".repeat(64)), 100, (file, type) -> file);
    }

    private Path report(String xml) throws Exception {
        return Files.writeString(root.resolve("native.xml"), xml);
    }

    @Test void pmdObservationsKeepSourceBindingAndRejectForeignNamespaces() throws Exception {
        String xml = "<pmd xmlns='http://pmd.sourceforge.net/report/2.0.0' version='7.17.0' timestamp='now'><file name='main.java'><violation rule='Example' beginline='1'>Review context</violation></file></pmd>";
        var result = NativeAnalyzerReports.read("pmd", report(xml), profile());
        var finding = (Map<?, ?>) ((List<?>) result.get("findings")).get(0);
        assertEquals("a".repeat(64), finding.get("sourceSha256"));
        assertThrows(UnsupportedOperationException.class, () -> result.put("observations", 0));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("pmd",
                report(xml.replace("<violation ", "<violation xmlns='urn:foreign' ")), profile()));
        assertEquals(1, NativeAnalyzerReports.read("pmd", report(xml), profile()).get("observations"));
    }

    @Test void completeInputInventoriesAndDistinctDuplicationPairsAreRequired() throws Exception {
        String start = "<pmd-cpd xmlns='https://pmd-code.org/schema/cpd-report' pmdVersion='7.17.0'>";
        String inventory = "<file path='main.java'/><file path='test.java'/>";
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("cpd", report(start + "</pmd-cpd>"), profile()));
        String group = "<duplication tokens='100'><file path='main.java' line='1'/><file path='main.java' line='1'/></duplication>";
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("cpd", report(start + inventory + group + "</pmd-cpd>"), profile()));
        assertEquals(1, NativeAnalyzerReports.read("cpd", report(start + inventory + group.replace("line='1'/></duplication>", "line='7'/></duplication>") + "</pmd-cpd>"), profile()).get("observations"));
    }

    @Test void spotbugsCannotHideProcessingOrSummaryMismatch() throws Exception {
        String start = "<BugCollection version='4.9.8'><Project><Jar>main-classes</Jar><Jar>test-classes</Jar></Project>";
        // Supply platform-normalized native bytecode paths, as produced by the actual report reader.
        var policy = new NativeAnalyzerReports.Profile(profile().javaSources(),
                Set.of(Path.of("main-classes").toAbsolutePath().normalize().toString(), Path.of("test-classes").toAbsolutePath().normalize().toString()),
                profile().sourceHashes(), 100, (file, type) -> file);
        String end = "<Errors errors='0' missingClasses='0'/><FindBugsSummary total_bugs='0'/></BugCollection>";
        assertEquals(0, NativeAnalyzerReports.read("spotbugs", report(start + end), policy).get("observations"));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("spotbugs", report(start + end.replace("missingClasses='0'", "missingClasses='1'")), policy));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("spotbugs", report(start + end.replace("total_bugs='0'", "total_bugs='1'")), policy));
    }

    @Test void arbitraryLayoutsRequireExplicitSourceSetOwnership() throws Exception {
        var previous = profile();
        assertThrows(IllegalArgumentException.class, () -> new NativeAnalyzerReports.Profile(previous.javaSources(),
                previous.bytecodePaths(), previous.sourceHashes(), 100, previous.resolver(), Map.of("main.java", "production")));
        var explicit = new NativeAnalyzerReports.Profile(previous.javaSources(), previous.bytecodePaths(), previous.sourceHashes(),
                100, previous.resolver(), Map.of("main.java", "production", "test.java", "component"));
        String xml = "<pmd xmlns='http://pmd.sourceforge.net/report/2.0.0' version='7.17.0' timestamp='now'><file name='test.java'><violation rule='Example' beginline='1'>Review context</violation></file></pmd>";
        var result = NativeAnalyzerReports.read("pmd", report(xml), explicit);
        var finding = (Map<?, ?>) ((List<?>) result.get("findings")).get(0);
        assertEquals("component", finding.get("sourceSet"));
    }

    @Test void malformedOrEntityBearingReportsNeverQualifyAndRepairIsAdmitted() throws Exception {
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerReports.read("checkstyle", report("<!DOCTYPE checkstyle [<!ENTITY x 'hidden'>]><checkstyle version='10.1'>&x;</checkstyle>"), profile()));
        assertThrows(IllegalArgumentException.class, () -> new NativeAnalyzerReports.Profile(Set.of(), Set.of("classes"), Map.of(), 100, (file, type) -> file));
        assertEquals(0, NativeAnalyzerReports.read("checkstyle", report("<checkstyle version='10.1'><file name='main.java'/><file name='test.java'/></checkstyle>"), profile()).get("observations"));
    }
}
