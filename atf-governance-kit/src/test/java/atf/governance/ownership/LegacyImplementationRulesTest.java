package atf.governance.ownership;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceFacts;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class LegacyImplementationRulesTest {
    private static final String ORIGINAL = """
            package previous.local;
            final class PreviousEngine {
                static int inspect(int[] values) {
                    int count = 0;
                    for (int i = 0; i < values.length; i++) {
                        if (values[i] > 4) count += values[i];
                        else if (values[i] == 0) count--;
                    }
                    return count;
                }
                static String describe(String[] values) {
                    StringBuilder result = new StringBuilder();
                    for (int i = 0; i < values.length; i++) {
                        if (values[i] != null && !values[i].isBlank()) result.append(values[i]).append(';');
                        else result.append("missing").append(i);
                    }
                    return result.toString();
                }
            }
            """;

    @Test
    void immutableSdkOwnerRequiresExactPathTypeAndCanonicalSourceWhileOtherClassesStayGoverned() {
        Path file = Path.of("sdk/src/PreviousEngine.java");
        var owner = new LegacyImplementationRules.ImmutableOwner(file, "previous.local.PreviousEngine",
                LegacyImplementationRules.canonicalSourceSha256(ORIGINAL));
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(), catalog()).withImmutableOwners(List.of(owner));
        assertTrue(inspectAt(file, ORIGINAL, profile).isEmpty());
        assertTrue(inspectAt(file, ORIGINAL.replace("\n", "\r\n"), profile).isEmpty());
        assertFalse(inspectAt(Path.of("different/PreviousEngine.java"), ORIGINAL, profile).isEmpty());
        var wrongType = new LegacyImplementationRules.ImmutableOwner(file, "different.PreviousEngine", owner.sourceSha256());
        assertTrue(inspectAt(file, ORIGINAL, profile.withImmutableOwners(List.of(wrongType))).stream()
                .anyMatch(finding -> finding.code().equals("GOV-IMMUTABLE-OWNER")));
        var mutated = inspectAt(file, ORIGINAL + "\n// Changed SDK source must be reviewed.\n", profile);
        assertTrue(mutated.stream().anyMatch(finding -> finding.code().equals("GOV-IMMUTABLE-OWNER")));
        assertTrue(mutated.stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-TYPE")));
        assertTrue(mutated.stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-BODY")));
        assertTrue(inspectAt(file, ORIGINAL, profile).isEmpty());
        String two = ORIGINAL + ORIGINAL.replace("package previous.local;", "").replace("PreviousEngine", "AnotherEngine");
        var twoOwners = profile.withImmutableOwners(List.of(new LegacyImplementationRules.ImmutableOwner(file,
                "previous.local.PreviousEngine", LegacyImplementationRules.canonicalSourceSha256(two))));
        assertTrue(inspectAt(file, two, twoOwners).stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-BODY")));
        assertEquals(List.of(owner), profile.withProducerRoots(List.of(Path.of("producer"))).immutableOwners());
        assertThrows(IllegalArgumentException.class, () -> profile.withImmutableOwners(List.of(owner, owner)));
    }

    @Test
    void relocatedPackageAndTypeNamesCannotHideAWholeStructuralCopy() {
        var catalog = catalog();
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(), catalog);
        String clone = ORIGINAL.replace("package previous.local;", "package unrelated.relocated;")
                .replace("class PreviousEngine", "class InnocentName");
        var findings = inspect(clone, profile);
        assertTrue(findings.stream().anyMatch(f -> f.code().equals("GOV-LEGACY-BODY")));
        assertTrue(findings.stream().allMatch(f -> !f.hint().isBlank() && f.line() > 0));
        assertTrue(inspect("package unrelated.relocated; final class ProjectPolicy { int limit() { return 4; } }", profile).isEmpty());
    }

    @Test
    void twoSubstantialCopiedBodiesRemainVisibleAfterTheContainerChanges() {
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(), catalog());
        String clone = ORIGINAL.replace("PreviousEngine", "DifferentContainer").replace("static int inspect", "int localValue = 7;\n static int inspect");
        var findings = inspect(clone, profile);
        assertTrue(findings.stream().anyMatch(f -> f.code().equals("GOV-LEGACY-BODY") && f.observed().contains("methods=2")));
    }

    @Test
    void commentsLiteralsAndLegitimateNativeWrapperNamesAreNotImplementations() {
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(), catalog());
        String source = """
                package project;
                // package atf.governance; class PreviousEngine {}
                class PreviousEngineGovernanceTest {
                    String example = "class PreviousEngine { }";
                }
                """;
        assertTrue(inspect(source, profile).isEmpty());
    }

    @Test
    void actualFacadeDelegationPassesWhileAnUnusedImportOrBackendDoesNot() {
        Path file = Path.of("src/PreviousEngine.java");
        var facade = new LegacyImplementationRules.Facade(file, "project.PreviousEngine", Set.of("atf.governance.jvm.JavaLexicalFacts"));
        var profile = new LegacyImplementationRules.Profile(List.of(facade), List.of(), catalog());
        String prefix = "package project; import atf.governance.jvm.JavaLexicalFacts; class PreviousEngine { ";
        assertTrue(inspectAt(file, prefix + "String code(String value) { return JavaLexicalFacts.codeOnly(value); } }", profile).isEmpty());
        assertTrue(inspectAt(file, prefix + "String code(String value) { return value; } }", profile).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE")));
        assertTrue(inspectAt(file, prefix + "String code(String value) { javax.tools.ToolProvider.getSystemJavaCompiler(); return JavaLexicalFacts.codeOnly(value); } }", profile).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE")));
        Path uncatalogued = Path.of("src/ProjectAdapter.java");
        var declared = new LegacyImplementationRules.Facade(uncatalogued, "project.ProjectAdapter", facade.targets());
        var everyFacade = new LegacyImplementationRules.Profile(List.of(declared), List.of(), catalog());
        String adapter = prefix.replace("PreviousEngine", "ProjectAdapter");
        String falseFacade = adapter + "String code(String value) { return value; } }";
        String delegated = adapter + "String code(String value) { return JavaLexicalFacts.codeOnly(value); } }";
        assertTrue(inspectAt(uncatalogued, falseFacade, everyFacade).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE")));
        assertTrue(inspectAt(uncatalogued, delegated, everyFacade).isEmpty());
        assertTrue(inspectAt(uncatalogued, delegated.replace("class ProjectAdapter", "class DifferentIdentity"), everyFacade).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE") && f.observed().contains("identity is absent")));
        assertTrue(inspectAt(uncatalogued, delegated, everyFacade).isEmpty());
        assertTrue(inspectAt(uncatalogued, falseFacade, everyFacade.withProducerRoots(List.of(Path.of("src")))).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE")));
        var immutable = new LegacyImplementationRules.ImmutableOwner(uncatalogued, declared.qualifiedName(),
                LegacyImplementationRules.canonicalSourceSha256(falseFacade));
        assertTrue(inspectAt(uncatalogued, falseFacade, everyFacade.withImmutableOwners(List.of(immutable))).stream()
                .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE")));
    }

    @Test
    void producerExceptionsAreExactRelativeScopesAndDoNotExcuseOtherPackages() {
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(Path.of("producer")), catalog());
        String source = "package atf.governance.hidden; class Impl {}";
        assertTrue(inspectAt(Path.of("producer/src/Impl.java"), source, profile).isEmpty());
        assertTrue(inspectAt(Path.of("consumer/src/Impl.java"), source, profile).stream().anyMatch(f -> f.code().equals("GOV-SHADOW")));
        assertThrows(IllegalArgumentException.class,
                () -> new LegacyImplementationRules.Profile(List.of(), List.of(Path.of("../escape")), catalog()));
    }

    @Test
    void realBatchGateRejectsTheSecondFileAndPassesAfterDelegatingItsReplacement(@TempDir Path root) throws Exception {
        Path first = root.resolve("first/Example.java"), second = root.resolve("second/Example.java");
        Files.createDirectories(first.getParent()); Files.createDirectories(second.getParent());
        Files.writeString(first, "package safe; class Example {}\n");
        Files.writeString(second, ORIGINAL.replace("package previous.local;", "package copied.local;"));
        var profile = new LegacyImplementationRules.Profile(List.of(), List.of(), catalog());
        try (var context = JavaSourceContext.analyze(root, List.of(first, second))) {
            assertEquals(1, context.taskCount());
            assertTrue(LegacyImplementationRules.inspect(context, profile).stream().anyMatch(f -> f.file().equals(Path.of("second/Example.java"))));
        }
        Files.writeString(second, "package copied.local; class ProjectPolicy {}\n");
        try (var repaired = JavaSourceContext.analyze(root, List.of(first, second))) {
            assertTrue(LegacyImplementationRules.inspect(repaired, profile).isEmpty());
        }
        Path relative = Path.of("missing/ProjectAdapter.java");
        var declared = new LegacyImplementationRules.Facade(relative, "project.ProjectAdapter", Set.of("atf.governance.jvm.JavaLexicalFacts"));
        var facadePolicy = new LegacyImplementationRules.Profile(List.of(declared), List.of(), catalog());
        try (var subset = JavaSourceContext.analyze(root, List.of(first, second))) {
            assertTrue(LegacyImplementationRules.inspect(subset, facadePolicy).isEmpty(),
                    "A facade allowlist must not require unrelated files in a legitimate source subset");
        }
        Path third = root.resolve(relative);
        Files.createDirectories(third.getParent());
        Files.writeString(third, "package project; class DifferentIdentity {}\n");
        try (var wrongOwner = JavaSourceContext.analyze(root, List.of(first, second, third))) {
            assertTrue(LegacyImplementationRules.inspect(wrongOwner, facadePolicy).stream()
                    .anyMatch(f -> f.code().equals("GOV-LEGACY-FACADE") && f.file().equals(relative)
                            && f.observed().contains("identity is absent")));
        }
        Files.writeString(third, "package project; class ProjectAdapter { String code(String value) {"
                + " return atf.governance.jvm.JavaLexicalFacts.codeOnly(value); } }\n");
        try (var complete = JavaSourceContext.analyze(root, List.of(first, second, third))) {
            assertTrue(LegacyImplementationRules.inspect(complete, facadePolicy).isEmpty());
            assertEquals(1, complete.taskCount());
        }
    }

    @Test
    void packagedCatalogKeepsKnownLegacyNamesAndARealFingerprintCorpus() {
        var catalog = LegacyImplementationRules.standardCatalog();
        assertTrue(catalog.typeNames().containsAll(Set.of("DocumentationStyleRules", "DocumentationReadmeStructureRules", "JavaSourceScanner")));
        assertFalse(catalog.engines().isEmpty());
        assertTrue(catalog.engines().stream().allMatch(e -> !e.classDigests().isEmpty()));
    }

    @Test
    void packagedCorpusRejectsAnActualArchivedEngineAfterPackageAndTypeRelocation() throws Exception {
        String archived;
        try (var stream = getClass().getResourceAsStream("/atf/governance/legacy-method-spacing.java.fixture")) {
            assertNotNull(stream, "The pinned historical implementation fixture must remain packaged as test data");
            archived = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        var digest = java.security.MessageDigest.getInstance("SHA-256").digest(archived.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var provenance = new java.util.Properties();
        try (var stream = getClass().getResourceAsStream("/atf/governance/legacy-implementation-sources.properties")) {
            assertNotNull(stream);
            provenance.load(new java.io.InputStreamReader(stream, java.nio.charset.StandardCharsets.UTF_8));
        }
        assertTrue(provenance.values().contains(java.util.HexFormat.of().formatHex(digest)),
                "The fixture bytes must identify an admitted, pinned historical reference");
        String relocated = archived.replace("package atf.api.tests.governance.source;", "package project.relocated;")
                .replace("JavaMethodSpacing", "RenamedLocalEngine");
        var profile = LegacyImplementationRules.Profile.consumer(List.of());
        assertTrue(inspect(relocated, profile).stream().anyMatch(f -> f.code().equals("GOV-LEGACY-BODY")),
                "Renaming the real historical package and class must not hide a copied engine");
        assertTrue(inspect("package project.relocated; class RenamedLocalEngine { String code(String source) {"
                + " return atf.governance.jvm.JavaLexicalFacts.codeOnly(source); } }", profile).isEmpty());
        String oldMaven;
        try (var stream = getClass().getResourceAsStream("/atf/governance/legacy-maven-rules.java.fixture")) {
            assertNotNull(stream, "The actual pinned J8 MavenRules must remain an original historical fixture");
            oldMaven = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        String mavenDigest = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                .digest(oldMaven.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        String provenanceKey = "source.j8-expanded-8137e4a0b060.";
        assertEquals("eb20d16972ba466879e1db32c2483862a1889bfc4238242b973312ba02cc8543", mavenDigest);
        assertEquals(mavenDigest, provenance.getProperty(provenanceKey + "sha256"));
        assertEquals("3011fbc7c048d9065d754c6d9b3e74e846a83f1d", provenance.getProperty(provenanceKey + "commit"));
        assertEquals("atf-governance/src/main/java/com/atf/governance/MavenRules.java", provenance.getProperty(provenanceKey + "path"));
        String renamedMaven = oldMaven.replace("package com.atf.governance;", "package project.relocated;")
                .replace("MavenRules", "RenamedMavenEngine");
        assertTrue(inspect(renamedMaven, profile).stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-BODY")),
                "A relocated and renamed real Maven dependency engine must remain detectable");
        assertTrue(inspect("""
                package project.relocated;
                class RenamedMavenEngine {
                    static java.util.List<atf.governance.maven.MavenPolicyRules.Finding> inspect(
                            atf.governance.maven.MavenProject model, String module,
                            java.util.List<atf.governance.maven.MavenPolicyRules.Rule> rules) {
                        return atf.governance.maven.MavenPolicyRules.dependencies(model, module, rules);
                    }
                }
                """, profile).isEmpty());
    }

    private static LegacyImplementationRules.Catalog catalog() {
        var engine = LegacyImplementationRules.catalogEntry("controlled-previous-engine", JavaSourceFacts.parse(ORIGINAL));
        return new LegacyImplementationRules.Catalog(Set.of("PreviousEngine"), List.of(engine));
    }

    private static List<LegacyImplementationRules.Finding> inspect(String source, LegacyImplementationRules.Profile profile) {
        return inspectAt(Path.of("src/Example.java"), source, profile);
    }

    private static List<LegacyImplementationRules.Finding> inspectAt(Path path, String source, LegacyImplementationRules.Profile profile) {
        return LegacyImplementationRules.inspect(path, source, JavaSourceFacts.parse(source), profile);
    }
}
