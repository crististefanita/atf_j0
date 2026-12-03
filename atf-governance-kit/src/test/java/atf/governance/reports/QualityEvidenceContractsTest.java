package atf.governance.reports;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.tests.ReviewedTestMethods;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class QualityEvidenceContractsTest {
    @TempDir Path root;

    @Test void isolatedLauncherPreservesOriginalArgumentsAndRejectsAmbiguousBoots() throws Exception {
        Path home = root.resolve("Maven ș"), boot = Files.createDirectories(home.resolve("boot"));
        Path jar = Files.createFile(boot.resolve("plexus-classworlds-2.8.jar"));
        Path phase = root.resolve("phase"), scratch = root.resolve("scratch");
        var args = List.of("-Dlabel=verificare ș", "-Dname=a b");
        assertEquals(jar, atf.governance.maven.MavenAuditBootstrap.prepare(home, root, scratch, phase, args));
        var input = atf.governance.maven.MavenAuditBootstrap.read(phase.resolve("maven.properties"));
        assertEquals(args, List.of(input.getProperty("argument.0"), input.getProperty("argument.1")));
        assertEquals(jar.toString(), input.getProperty("boot.jar"));
        String resource = "atf/governance/maven/MavenAuditBootstrap.class";
        try (var expected = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(expected);
            assertArrayEquals(expected.readAllBytes(), Files.readAllBytes(phase.resolve("bootstrap").resolve(resource)));
        }
        Path occupied = Files.createDirectory(root.resolve("occupied"));
        Files.writeString(occupied.resolve("maven.properties"), "original");
        assertThrows(java.io.IOException.class, () -> atf.governance.maven.MavenAuditBootstrap.prepare(home, root, scratch, occupied, args));
        assertEquals("original", Files.readString(occupied.resolve("maven.properties")));
        assertFalse(Files.exists(occupied.resolve("bootstrap").resolve(resource)));
        Files.createFile(boot.resolve("plexus-classworlds-2.9.jar"));
        assertThrows(java.io.IOException.class, () -> atf.governance.maven.MavenAuditBootstrap.prepare(home, root, scratch, root.resolve("ambiguous"), args));
    }

    @Test void sourceAndClassLocationsRemainDifferentFacts() throws Exception {
        String report = "<BugCollection version='4.9'><Project><Jar>compiled</Jar></Project><BugInstance type='RULE'>"
                + "<Class classname='app.Card'/><LongMessage>Class warning</LongMessage></BugInstance>"
                + "<Errors errors='0' missingClasses='0'/><FindBugsSummary total_bugs='1'/></BugCollection>";
        Path nativeXml = Files.writeString(root.resolve("bugs.xml"), report);
        var facts = NativeAnalyzerDocument.read("spotbugs", nativeXml);
        assertEquals(List.of("compiled"), facts.bytecodeFiles());
        String stats = "<PackageStats><ClassStats class=\"app.Card\"/><ClassStats class=\"app.Card\"/></PackageStats>";
        Files.writeString(nativeXml, report.replace("total_bugs=\u00271\u0027/>", "total_bugs=\u00271\u0027>" + stats + "</FindBugsSummary>"));
        assertEquals(List.of("app.Card", "app.Card"), NativeAnalyzerDocument.read("spotbugs", nativeXml).analyzedClasses());
        assertEquals(new NativeAnalyzerDocument.Observation("RULE", "", "app.Card", "", "Class warning", "CLASS_ONLY"),
                facts.observations().getFirst());
        Files.writeString(nativeXml, report.replace("missingClasses='0'", "missingClasses='2'"));
        assertEquals("REPORT-PROCESSING: incomplete class resolution",
                assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerDocument.read("spotbugs", nativeXml)).getMessage());
        Files.writeString(nativeXml, report.replace("<LongMessage>", "<SourceLine sourcepath='app/Card.java' start='7'/><LongMessage>"));
        assertEquals("DIRECT_SOURCE_LINE", NativeAnalyzerDocument.read("spotbugs", nativeXml).observations().getFirst().locationKind());
    }

    @Test void parserFailuresAndForeignCoverageCannotBecomeCleanScans() throws Exception {
        String text = "<checkstyle version='10.1'><file name='Card.java'><error line='7' source='Example' message='Review'/></file></checkstyle>";
        Path file = root.resolve("style.xml");
        for (String invalid : List.of(text.replace("Example", "package.TreeWalker"), text.replace("line='7'", "line='-1'"),
                text.replace("</file>", "<processingerror/></file>"), text.replace("</file>", "<unknown xmlns='urn:other'/></file>"))) {
            Files.writeString(file, invalid);
            assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerDocument.read("checkstyle", file));
        }
        String misplaced = text.replace("<error ", "<wrapper><error ").replace("</file>", "</wrapper></file>");
        Files.writeString(file, misplaced);
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerDocument.read("checkstyle", file));
        String orphan = "<pmd xmlns=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.0\" timestamp=\"now\"><violation/></pmd>";
        Files.writeString(file, orphan);
        assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeAnalyzerDocument.read("pmd", file));
        Files.writeString(file, text);
        assertEquals("Example", NativeAnalyzerDocument.read("checkstyle", file).observations().getFirst().rule());
        String pmd = "<p:pmd xmlns:p=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.0\" timestamp=\"now\"/>";
        Files.writeString(file, pmd);
        assertEquals("p:pmd", NativeAnalyzerDocument.read("pmd", file).rootQualifiedName());
        Files.writeString(file, pmd.replace("p:pmd", "pmd").replace("xmlns:p", "xmlns"));
        assertEquals("pmd", NativeAnalyzerDocument.read("pmd", file).rootQualifiedName());
    }

    @Test void originalXmlEncodingAndNativeOutcomesSurviveSelection() throws Exception {
        String suite = "<?xml version='1.0' encoding='UTF-16'?><testsuite name='équipe' tests='1' failures='1' errors='0' skipped='0'>"
                + "<properties><property name='engine' value='one'/><property name='engine' value='two'/></properties>"
                + "<testcase classname='Example' name='works'><failure message='original'/></testcase></testsuite>";
        var doc = NativeTestDocument.read(suite.getBytes(StandardCharsets.UTF_16));
        doc.requireIdentities(Set.of("Example#works"));
        String nested = suite.replace("</testcase>", "<properties><property name=\"engine\" value=\"three\"/></properties></testcase>");
        var scoped = NativeTestDocument.read(nested.getBytes(StandardCharsets.UTF_16));
        assertEquals(2, scoped.properties().size());
        assertEquals(List.of("one", "two", "three"), scoped.allProperties().stream().map(NativeTestDocument.Property::value).toList());
        assertEquals("équipe", doc.suite());
        assertEquals("testsuite", doc.rootQualifiedName());
        String prefixed = "<x:testsuite xmlns:x=\"urn:external\" tests=\"0\" failures=\"0\" errors=\"0\" skipped=\"0\"/>";
        assertEquals("x:testsuite", NativeTestDocument.read(prefixed.getBytes(StandardCharsets.UTF_8)).rootQualifiedName());
        assertEquals(List.of("one", "two"), doc.properties().stream().map(NativeTestDocument.Property::value).toList());
        assertEquals(new NativeTestDocument.Case("Example", "works", "failure", "original"), doc.cases().getFirst());
        assertFalse(doc.passed());
        assertThrows(NativeXmlReports.InvalidReport.class, () -> doc.requireIdentities(Set.of("Example#foreign")));
        for (String invalid : List.of(suite.replace("tests='1'", "tests='2'"), suite.replace("name='works'", "name=''"),
                suite.replace("<failure message='original'/>", "<error/><failure/>"), suite.replace("<testsuite ", "<!DOCTYPE testsuite><testsuite ")))
            assertThrows(NativeXmlReports.InvalidReport.class, () -> NativeTestDocument.read(invalid.getBytes(StandardCharsets.UTF_16)));
        var empty = NativeTestDocument.read("<testsuite tests='0' failures='0' errors='0' skipped='0'/>".getBytes(StandardCharsets.UTF_8));
        assertEquals(0, empty.tests());
        assertThrows(NativeXmlReports.InvalidReport.class, () -> empty.requireIdentities(Set.of()));
    }

    @Test void frozenSourceLookupRejectsForeignOrAmbiguousLocations() throws Exception {
        String first = "module/src/main/java/app/Card.java", second = "module/src/test/java/example/Card.java";
        var locations = new NativeSourceLocations(root, List.of(first, second));
        assertEquals(first, locations.resolve(root.resolve(first).toString(), ""));
        assertEquals(second, locations.resolve("Card.java", "example.Card$Nested"));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> locations.resolve("Card.java", ""));
        assertThrows(NativeXmlReports.InvalidReport.class, () -> locations.resolve("../other/Card.java", "app.Card"));
        assertEquals(first, locations.resolve("app/Card.java", ""));
    }

    @Test void reviewedMethodIdentitiesRespectTheRunnersAnnotationConvention() throws Exception {
        var selection = new ReviewedTestMethods.Selection("org.testng.annotations.Test", true);
        String source = "package demo; import org.testng.annotations.*; @Test class Cases { public void run(int n) {} "
                + "public void run(String s) {} private void helper() {} }";
        var observed = ReviewedTestMethods.declared(JavaSourceFacts.parse(source).tree(), selection);
        assertEquals(Set.of("demo.Cases#run(int)", "demo.Cases#run(String)"), observed);
        var diff = ReviewedTestMethods.compare(List.of("demo.Cases#old()"), observed);
        assertEquals(List.of("demo.Cases#old()"), diff.removed());
        assertEquals(List.of("demo.Cases#run(String)", "demo.Cases#run(int)"), diff.unregistered());
        String shadow = "import org.testng.annotations.*; class Cases { @interface Test {} @Test void local(){} "
                + "@org.testng.annotations.Test void valid(){} }";
        assertEquals(Set.of("Cases#valid()"), ReviewedTestMethods.declared(JavaSourceFacts.parse(shadow).tree(), selection));
        var jupiter = new ReviewedTestMethods.Selection("org.junit.jupiter.api.Test", false);
        assertEquals(Set.of("Other#selected()"), ReviewedTestMethods.declared(JavaSourceFacts.parse(
                "import org.junit.jupiter.api.Test; class Other { @Test void selected() {} public void helper() {} }").tree(), jupiter));
    }
}
