package atf.api.tests.governance.library;

import atf.api.tests.governance.AtfGovernanceTestSupport;
import atf.api.tests.governance.distribution.GovernanceDeployment;
import atf.api.tests.governance.layers.AtfJavaSourceInventory;
import atf.governance.LibraryIdentity;
import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.jvm.JavaSourceParser;
import atf.testkit.AtfComponentTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** Proves execution, loaded publication identity and exclusive algorithm ownership. */
@AtfComponentTest
public class GovernanceLibraryAdoptionTest {
    @Test
    void nativeWrapperExecutesTheSharedRuleAndRetainsActionableDiagnostics(@TempDir Path root) {
        var invalid = DocumentationGovernance.validate(root, root.resolve("README.md"),
                List.of("# Owner", "", "* noncanonical marker"), DocumentationProfile.defaults("en"),
                DocumentationGovernance.Rule.STYLE);
        assertEquals(1, invalid.size(), "The imported engine must reject the controlled mutation");
        var finding = invalid.getFirst();
        assertAll(() -> assertEquals("DOC-STYLE-BULLET", finding.code()),
                () -> assertEquals(Path.of("README.md"), finding.file()),
                () -> assertEquals(3, finding.line()),
                () -> assertFalse(finding.rule().isBlank()), () -> assertFalse(finding.fix().isBlank()));
        assertTrue(DocumentationGovernance.validate(root, root.resolve("README.md"),
                List.of("# Owner", "", "- canonical marker"), DocumentationProfile.defaults("en"),
                DocumentationGovernance.Rule.STYLE).isEmpty(), "The repaired input must pass the same engine");
    }

    @Test
    void loadedGovernanceMatchesTheDeclaredSourceOrPublishedPair() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        var loaded = LibraryIdentity.loaded(DocumentationGovernance.class);
        Path producer = root.resolve("atf-governance-kit");
        if (GovernanceDeployment.read(root).sourceModules().contains("atf-governance-kit")) {
            assertFalse(loaded.archive(), "The source reactor must exercise its current producer classes");
            assertEquals(producer.resolve("target/classes").toRealPath(), loaded.location());
        } else {
            assertFalse(Files.exists(producer), "Binary consumers must not shadow the shared producer");
            var pom = GovernanceDeployment.xml(Files.readString(root.resolve("pom.xml")));
            String version = GovernanceDeployment.text(GovernanceDeployment.child(pom, "properties"), "atf.governancekit.version");
            assertNativeProvenance(root, version, loaded);
        }
    }

    @Test
    void localWrappersCannotDeclareParallelSharedImplementationPackages() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        Path producer = root.resolve("atf-governance-kit").toAbsolutePath().normalize();
        try (var parser = new JavaSourceParser()) {
            for (Path source : AtfJavaSourceInventory.requireAllSources(root)) {
                if (source.toAbsolutePath().normalize().startsWith(producer)) continue;
                var name = parser.parse(Files.readString(source)).getPackageName();
                assertFalse(name != null && (name.toString().equals("atf.governance")
                                || name.toString().startsWith("atf.governance.")),
                        () -> "GOV-SHADOW: shared implementation is declared by native source " + source);
            }
        }
    }

    @Test
    void commonRuleWrappersRemainInTheNativeWholeSuite() {
        assertNativeWholeSuiteCoverage();
    }

    public static void assertNativeWholeSuiteCoverage() {
        var required = java.util.Set.of(
                GovernanceLibraryAdoptionTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationStyleGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationProseGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationDiagramGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationAnchorGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.links.DocumentationLinkGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest.class.getName());
        var selection = atf.api.tests.governance.WholeAtfGovernanceSuiteTest.class
                .getAnnotation(org.junit.platform.suite.api.SelectClasses.class);
        assertNotNull(selection, "GOV-COVERAGE: the native whole suite must declare its checks");
        var selected = java.util.Arrays.stream(selection.value()).map(Class::getName)
                .collect(java.util.stream.Collectors.toSet());
        atf.governance.Admission.requireRules(required, selected);
        for (String gate : required) {
            var omitted = new java.util.HashSet<>(selected); omitted.remove(gate);
            assertTrue(assertThrows(IllegalStateException.class,
                    () -> atf.governance.Admission.requireRules(required, omitted))
                    .getMessage().contains(gate), "Removing a wrapper must name the missing native gate");
        }
    }

    private static void assertNativeProvenance(Path root, String version, LibraryIdentity loaded) throws Exception {
        var record = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        assertAll(() -> assertEquals(1, record.path("policySchema").asInt()),
                () -> assertEquals("atf.api:atf-governance-kit:" + version, record.path("coordinate").asText()),
                () -> assertEquals("lib/atf-governance-kit-" + version + ".jar", record.path("jar").asText()),
                () -> assertEquals("lib/atf-governance-kit-" + version + ".pom", record.path("pom").asText()));
        var inputs = new java.util.ArrayList<atf.governance.publication.PublishedLibrary.SourceInput>();
        for (var input : record.path("producerInputFiles")) {
            inputs.add(new atf.governance.publication.PublishedLibrary.SourceInput(
                    input.path("path").asText(), input.path("sha256").asText()));
        }
        var nativeProof = record.path("nativeQualification");
        var descriptor = new atf.governance.publication.PublishedLibrary.Descriptor(
                record.path("coordinate").asText(), record.path("jar").asText(), record.path("pom").asText(),
                record.path("jarSha256").asText(), record.path("pomSha256").asText(),
                record.path("sourceIncluded").asBoolean(true), record.path("producerSourceInputsSha256").asText(),
                inputs, new atf.governance.publication.PublishedLibrary.Qualification(
                        nativeProof.path("tests").asInt(-1), nativeProof.path("failures").asInt(-1),
                        nativeProof.path("errors").asInt(-1), nativeProof.path("skipped").asInt(-1)));
        var identity = atf.governance.publication.PublishedLibrary.verify(root, descriptor, loaded);
        assertEquals("atf.api:atf-governance-kit:" + version, identity.coordinate());
    }
}
