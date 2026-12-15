package atf.api.tests.governance.library;

import atf.api.tests.governance.AtfGovernanceTestSupport;
import atf.api.tests.governance.distribution.GovernanceDeployment;
import atf.api.tests.governance.layers.AtfJavaSourceInventory;
import atf.governance.LibraryIdentity;
import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.ownership.LegacyImplementationRules;
import atf.governance.publication.PublishedLibrary;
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
    private static final LegacyImplementationRules.Profile SOURCE_OWNERSHIP = LegacyImplementationRules.Profile.consumer(List.of(
            facade("consumers/ConsumerAuditSourceGraph.java", "consumers.ConsumerAuditSourceGraph", "atf.governance.jvm.layers.JavaSourceReachability"),
            facade("layers/AtfJavaSourceInventory.java", "layers.AtfJavaSourceInventory", "atf.governance.sources.SourceInventory"),
            facade("documentation/links/MarkdownAnchorIndex.java", "documentation.links.MarkdownAnchorIndex",
                    "atf.governance.documentation.links.MarkdownAnchorIndex"),
            facade("documentation/links/DocumentationLocalLinks.java", "documentation.links.DocumentationLocalLinks",
                    "atf.governance.documentation.links.DocumentationLocalLinks")))
            .withProducerRoots(List.of(Path.of("atf-governance-kit")))
            .withImmutableOwners(List.of(new LegacyImplementationRules.ImmutableOwner(
                    Path.of("atf-core/src/main/java/atf/core/files/AtfJavaSourceInventory.java"), "atf.core.files.AtfJavaSourceInventory",
                    "a2318c5b6ae08d8570bd56c35c873a427d137f940232384f45479630dd275cf8")));

    @Test
    void nativeWrapperExecutesTheSharedRuleAndRetainsActionableDiagnostics(@TempDir Path root) throws Exception {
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
        Path first = Files.createDirectories(root.resolve("first")).resolve("Same.java");
        Path second = Files.createDirectories(root.resolve("second")).resolve("Same.java");
        Files.writeString(first, "package local.first; class Same {}");
        Files.writeString(second, "package atf.governance.shadow; class Same {}");
        var rejection = assertThrows(AssertionError.class, () -> assertNoParallelSharedSources(root, List.of(first, second)));
        assertTrue(rejection.getMessage().replace('\\', '/').contains("second/Same.java"), rejection.getMessage());
        Files.writeString(second, "package local.copied; class DocumentationStyleRules {}");
        var copied = assertThrows(AssertionError.class, () -> assertNoParallelSharedSources(root, List.of(first, second)));
        assertTrue(copied.getMessage().contains("GOV-LEGACY-TYPE"), copied.getMessage());
        Files.writeString(second, "package local.second; class Same {}");
        assertNoParallelSharedSources(root, List.of(first, second));
        Path core = Files.createDirectories(root.resolve("atf-core/src/main/java/hidden")).resolve("Copied.java");
        Files.writeString(core, "package atf.core.hidden; class DocumentationStyleRules {}");
        var coreCopy = assertThrows(AssertionError.class, () -> assertNoParallelSharedSources(root, List.of(first, core)));
        assertTrue(coreCopy.getMessage().contains("GOV-LEGACY-TYPE"), coreCopy.getMessage());
        Files.writeString(core, "package atf.core.hidden; class OwnedSource {}");
        assertNoParallelSharedSources(root, List.of(first, core));
        Path sdk = root.resolve("atf-core/src/main/java/atf/core/files/AtfJavaSourceInventory.java");
        Files.createDirectories(sdk.getParent());
        String qualifiedSdk = Files.readString(AtfGovernanceTestSupport.locateProjectRoot()
                .resolve("atf-core/src/main/java/atf/core/files/AtfJavaSourceInventory.java"));
        Files.writeString(sdk, qualifiedSdk + "\n// Unreviewed immutable SDK change.\n");
        assertTrue(assertThrows(AssertionError.class, () -> assertNoParallelSharedSources(root, List.of(first, sdk)))
                .getMessage().contains("GOV-IMMUTABLE-OWNER"));
        Files.writeString(sdk, qualifiedSdk);
        assertNoParallelSharedSources(root, List.of(first, sdk));
    }

    @Test
    void loadedGovernanceMatchesTheDeclaredSourceOrPublishedPair() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        var pom = GovernanceDeployment.xml(Files.readString(root.resolve("pom.xml")));
        String version = GovernanceDeployment.text(GovernanceDeployment.child(pom, "properties"), "atf.governancekit.version");
        var published = nativeProvenance(root, version);
        var loaded = LibraryIdentity.loaded(DocumentationGovernance.class);
        Path producer = root.resolve("atf-governance-kit");
        if (GovernanceDeployment.read(root).sourceModules().contains("atf-governance-kit")) {
            assertFalse(loaded.archive(), "The source reactor must exercise its current producer classes");
            assertEquals(producer.resolve("target/classes").toRealPath(), loaded.location());
            PublishedLibrary.verify(root, published);
        } else {
            assertFalse(Files.exists(producer), "Binary consumers must not shadow the shared producer");
            PublishedLibrary.verify(root, published, loaded);
        }
    }

    @Test
    void localWrappersCannotDeclareParallelSharedImplementationPackages() throws Exception {
        Path root = AtfGovernanceTestSupport.locateProjectRoot();
        assertNoParallelSharedSources(root, AtfJavaSourceInventory.requireAllSources(root));
    }

    @Test
    void commonRuleWrappersRemainInTheNativeWholeSuite() {
        assertNativeWholeSuiteCoverage();
    }

    private static void assertNoParallelSharedSources(Path root, List<Path> sources) throws Exception {
        try (var analysis = JavaSourceContext.analyze(root, sources)) {
            var findings = LegacyImplementationRules.inspect(analysis, SOURCE_OWNERSHIP);
            assertTrue(findings.isEmpty(), () -> "Shared source ownership: " + findings);
            assertEquals(1, analysis.taskCount(), "GOV-SHADOW: the admitted population must use one shared batch");
        }
    }

    private static LegacyImplementationRules.Facade facade(String file, String type, String target) {
        return new LegacyImplementationRules.Facade(Path.of("atf-tests/src/test/java/atf/api/tests/governance/" + file),
                "atf.api.tests.governance." + type, java.util.Set.of(target));
    }

    public static void assertNativeWholeSuiteCoverage() {
        var selectedMethods = java.util.Arrays.stream(GovernanceLibraryAdoptionTest.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Test.class))
                .filter(method -> !java.lang.reflect.Modifier.isStatic(method.getModifiers()))
                .map(java.lang.reflect.Method::getName).collect(java.util.stream.Collectors.toSet());
        atf.governance.Admission.requireRules(java.util.Set.of(
                "nativeWrapperExecutesTheSharedRuleAndRetainsActionableDiagnostics",
                "loadedGovernanceMatchesTheDeclaredSourceOrPublishedPair",
                "localWrappersCannotDeclareParallelSharedImplementationPackages",
                "commonRuleWrappersRemainInTheNativeWholeSuite"), selectedMethods);
        var required = java.util.Set.of(
                GovernanceLibraryAdoptionTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationStyleGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationProseGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationDiagramGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationAnchorGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.links.DocumentationLinkGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest.class.getName(),
                atf.api.tests.governance.documentation.DocumentationTargetGovernanceTest.class.getName(),
                atf.api.tests.governance.ArchitectureModuleBoundaryTest.class.getName(),
                atf.api.tests.governance.ArchitectureOwnershipBoundaryTest.class.getName(),
                atf.api.tests.governance.AtfPackageCohesionGovernanceTest.class.getName(),
                atf.api.tests.governance.source.ProjectSourceScopeGovernanceTest.class.getName(),
                atf.api.tests.governance.layers.AtfTestLayerArchitectureTest.class.getName(),
                atf.api.tests.governance.changes.TestChangeGovernanceTest.class.getName());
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
                    .getMessage().startsWith("GOV-COVERAGE-MISSING: [" + gate + "]"),
                    "Removing a wrapper must report the exact missing native gate");
        }
    }

    private static PublishedLibrary.Descriptor nativeProvenance(Path root, String version) throws Exception {
        var record = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        var jar = Path.of(record.path("jar").asText());
        var pom = Path.of(record.path("pom").asText());
        String stem = "atf-governance-kit-" + version;
        assertAll(() -> assertEquals(1, record.path("policySchema").asInt()),
                () -> assertEquals("atf.api:atf-governance-kit:" + version, record.path("coordinate").asText()),
                () -> assertEquals(stem + ".jar", jar.getFileName().toString()),
                () -> assertEquals(stem + ".pom", pom.getFileName().toString()),
                () -> assertEquals(jar.getParent(), pom.getParent(), "The declared JAR and POM must be adjacent"));
        var inputs = new java.util.ArrayList<PublishedLibrary.SourceInput>();
        for (var input : record.path("producerInputFiles")) {
            inputs.add(new PublishedLibrary.SourceInput(
                    input.path("path").asText(), input.path("sha256").asText()));
        }
        var nativeProof = record.path("nativeQualification");
        return new PublishedLibrary.Descriptor(
                record.path("coordinate").asText(), record.path("jar").asText(), record.path("pom").asText(),
                record.path("jarSha256").asText(), record.path("pomSha256").asText(),
                record.path("sourceIncluded").asBoolean(true), record.path("producerSourceInputsSha256").asText(),
                inputs, new PublishedLibrary.Qualification(
                        nativeProof.path("tests").asInt(-1), nativeProof.path("failures").asInt(-1),
                        nativeProof.path("errors").asInt(-1), nativeProof.path("skipped").asInt(-1)));
    }
}
