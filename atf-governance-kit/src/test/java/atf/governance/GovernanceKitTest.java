package atf.governance;

import atf.governance.documentation.DocumentationGovernance;
import atf.governance.documentation.DocumentationProfile;
import atf.governance.documentation.links.MarkdownAnchorIndex;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import atf.governance.maven.MavenProject;
import atf.governance.publication.PublishedLibrary;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/** Native positive, negative and repaired controls for the published engine contract. */
class GovernanceKitTest {
    @Test void scopeRejectsMissingEmptyDuplicateAndEscapingInputs(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("README.md"), "# Contract\n");
        assertThrows(Exception.class, () -> ProjectScope.required(root.resolve("missing"), List.of("README.md")));
        assertThrows(Exception.class, () -> ProjectScope.required(root, List.of()));
        for (var selection : List.of(List.of("missing.md"), List.of("README.md", "README.md"),
                List.of("../README.md"), List.of("folder/../README.md"), List.of(root.resolve("README.md").toString())))
            assertThrows(Exception.class, () -> ProjectScope.required(root, selection), selection.toString());
        var scope = ProjectScope.required(root, List.of("README.md"));
        assertEquals(List.of(root.resolve("README.md")), scope.files());
        assertThrows(UnsupportedOperationException.class, () -> scope.files().clear());
        Path symlink = root.resolve("alias.md");
        try { Files.createSymbolicLink(symlink, root.resolve("README.md")); }
        catch (UnsupportedOperationException | java.nio.file.FileSystemException denied) { return; }
        assertThrows(Exception.class, () -> ProjectScope.required(root, List.of("alias.md")));
    }
    @Test void ruleAdmissionRefusesEmptyMissingAndInvalidExecutions(@TempDir Path root) {
        assertThrows(IllegalArgumentException.class, () -> Admission.requireRules(Set.of(), Set.of()));
        assertThrows(IllegalArgumentException.class, () -> Admission.requireRules(Set.of(""), Set.of("")));
        assertThrows(IllegalStateException.class, () -> Admission.requireRules(Set.of("style", "links"), Set.of("style")));
        Admission.requireRules(Set.of("style", "links"), Set.of("links", "style", "local-owner"));
        for (var rules : List.of(new DocumentationGovernance.Rule[0],
            new DocumentationGovernance.Rule[] {DocumentationGovernance.Rule.STYLE, DocumentationGovernance.Rule.STYLE},
            new DocumentationGovernance.Rule[] {null}))
            assertThrows(IllegalArgumentException.class, () -> DocumentationGovernance.validate(root, root.resolve("README.md"),
                List.of("# Contract"), DocumentationProfile.defaults("en"), rules));
        assertThrows(IllegalArgumentException.class, () -> DocumentationGovernance.validate(root, root.resolve("../outside.md"),
            List.of("# Contract"), DocumentationProfile.defaults("en"), DocumentationGovernance.Rule.STYLE));
        assertTrue(DocumentationGovernance.validate(root, root.resolve("README.md"), List.of("# Contract"),
            DocumentationProfile.defaults("en"), DocumentationGovernance.Rule.STYLE).isEmpty());
    }
    @Test void lexicalFactsRetainPositionsAndRespectFenceLengthsEscapesAndInlineCode() {
        var source = MarkdownSource.parse("# Real\n<!-- hidden\n# Hidden -->\n````java\n```\n# Literal\n````\n| Name | Value |\n| --- | --- |\n| a\\|b | `c|d` |\n");
        assertEquals("# Real", source.visibleLines().getFirst());
        assertEquals("", source.visibleLines().get(2));
        assertEquals(4, source.blocks().getFirst().start());
        assertEquals(7, source.blocks().getFirst().end());
        assertEquals(2, source.tables().getFirst().rows().get(2).size());
        assertTrue(MarkdownChecks.tables(source).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> source.lines().clear());
        assertThrows(UnsupportedOperationException.class, () -> source.tables().getFirst().rows().getFirst().clear());
        assertTrue(MarkdownChecks.tables(MarkdownSource.parse("| A | B |\n| --- | --- |\n| only |\n")).stream().anyMatch(x -> x.code().equals("DOC-TABLE-SHAPE")));
    }
    @Test void structureChecksExplainNegativeAndRepairedMarkdown() {
        var broken = MarkdownSource.parse("</details>\n<details open><summary>Run</summary>\n<summary>Again</summary>\nmvn verify\n</details>\n<!-- open");
        var checks = MarkdownChecks.disclosures(broken);
        assertTrue(checks.stream().anyMatch(x -> x.code().equals("DOC-COMMENT")));
        assertTrue(checks.stream().anyMatch(x -> x.code().equals("DOC-SUMMARY")));
        assertTrue(checks.stream().anyMatch(x -> x.code().equals("DOC-DISCLOSURE")));
        assertFalse(MarkdownChecks.collapsedCommands(broken, Pattern.compile("^mvn\\s"), Set.of("text")).isEmpty());
        var repaired = MarkdownSource.parse("<details><summary>Run locally</summary>\n```sh\nmvn verify\n```\n</details>");
        assertTrue(MarkdownChecks.disclosures(repaired).isEmpty());
        assertTrue(MarkdownChecks.collapsedCommands(repaired, Pattern.compile("^mvn\\s"), Set.of("text")).isEmpty());
        assertFalse(MarkdownChecks.typedFences(MarkdownSource.parse("~~~\nexample\n```")).isEmpty());
        assertTrue(MarkdownChecks.typedFences(MarkdownSource.parse("~~~text\nexample\n~~~")).isEmpty());
    }
    @Test void styleNegativeAndRepairUseTheSamePublicFacade(@TempDir Path root) {
        var broken = DocumentationGovernance.validate(root, root.resolve("README.md"), List.of("# Contract", "", "Draft ZXQ005ZQ."),
            DocumentationProfile.defaults("en"), DocumentationGovernance.Rule.STYLE);
        assertEquals("DOC-STYLE-EDITORIAL", broken.getFirst().code()); assertEquals(3, broken.getFirst().line());
        assertFalse(broken.getFirst().fix().isBlank());
        assertTrue(DocumentationGovernance.validate(root, root.resolve("README.md"), List.of("# Contract", "", "Reviewed contract."),
            DocumentationProfile.defaults("en"), DocumentationGovernance.Rule.STYLE).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> broken.clear());
    }
    @Test void anchorLexerIgnoresQuotedAttributesCommentsAndLiteralExamples() {
        var anchors = MarkdownAnchorIndex.anchors(List.of("<div data-note=\"id='quoted-only'\" data-id=\"fake\" id=real></div>",
            "<!-- <a id=hidden></a> -->", "~~~html", "<a id=literal></a>", "~~~", "## Heading", "## Heading",
            "Use ``<a id='ghost'>`literal`</a>`` as a literal example."));
        assertEquals(Set.of("real", "heading", "heading-1"), anchors);
    }
    @Test void parserAndCoreLexerSeparateActualReferencesFromUnicodeCommentsAndLiterals() {
        String source = "package example;\n// atf.privateapi.Hidden\ninterface Contract { void run(); }\n"
            + "class Demo { String s=\"atf.privateapi.Hidden\"; void call(){ real.api.Client.run(); } }";
        var facts = JavaSourceFacts.parse(source);
        assertEquals("example", facts.packageName());
        assertFalse(facts.containsNamespace("atf.privateapi"));
        assertTrue(facts.containsNamespace("real.api"));
        assertTrue(facts.literalMasked().contains("// atf.privateapi.Hidden"));
        assertFalse(facts.literalMasked().contains("\"atf.privateapi.Hidden\""));
        assertTrue(facts.declarations().stream().allMatch(item -> item.start() >= 0 && item.end() > item.start()));
        assertTrue(facts.declarations().stream().anyMatch(item -> item.name().equals("run") && !item.hasBody()));
        assertTrue(facts.references().stream().anyMatch(item -> item.name().equals("real.api.Client.run") && item.line() == 4));
        assertFalse(JavaSourceFacts.parse("class Demo { // \\u0061tf.privateapi.Hidden\n String s = \"safe\"; }").containsNamespace("atf.privateapi"));
        assertThrows(IllegalArgumentException.class, () -> JavaSourceFacts.parse("class Broken { void call( }"));
    }
    @Test void secureXmlFactsRejectDoctypeAndKeepConsumerSpecificCoordinates() throws Exception {
        assertThrows(Exception.class, () -> MavenProject.parse("<!DOCTYPE project [<!ENTITY x SYSTEM 'file:///missing'>]><project><artifactId>&x;</artifactId></project>"));
        var project = MavenProject.parse("<project><parent><groupId>consumer</groupId><version>2</version></parent><artifactId>checks</artifactId>"
            + "<modules><module>one</module></modules><properties><release>21</release></properties></project>");
        assertEquals("consumer", project.groupId()); assertEquals("2", project.version()); assertEquals(List.of("one"), project.modules());
        assertEquals("testsuite", MavenProject.parseDocument("<testsuite tests='1'/>").getDocumentElement().getTagName());
    }
    @Test void graphFactsDoNotCountArrowsInsideLabelsOrComments() {
        var graph = MermaidGraph.parse("flowchart LR\nA[\"label X --> Y\"] -->|checks| B[Result]\nB -->|records| C[Evidence]\n%% Fake --> More");
        assertEquals(Set.of("A", "B", "C"), graph.nodes()); assertEquals(2, graph.edges().size());
        assertEquals("checks", graph.edges().getFirst().label());
        assertEquals(graph.projection(), MermaidGraph.parse("flowchart LR\nA[\"translated\"] -->|verifica| B[Rezultat]\nB -->|salveaza| C[Dovada]").projection());
        assertNotEquals(graph.projection(), MermaidGraph.parse("flowchart LR\nA(\"translated\") -->|verifica| B[Rezultat]\nB -->|salveaza| C[Dovada]").projection());
        assertEquals(List.of("TD"), MermaidGraph.parse("flowchart LR\nsubgraph Group\ndirection TD\nA --> B\nend").directions());
        assertEquals(MermaidGraph.parse("flowchart LR\nA -. checks .-> B").projection(),
            MermaidGraph.parse("flowchart LR\nA -. verifica .-> B").projection());
        var quoted = MermaidGraph.parse("flowchart LR\nA[\"Fake X --> Y\"] -->|\"checks effect\"| B[Result]\nB -. \"records evidence\" .-> C[Receipt]");
        assertEquals(Set.of("A", "B", "C"), quoted.nodes());
        assertEquals(List.of("checks effect", "records evidence"), quoted.edges().stream().map(MermaidGraph.Edge::label).toList());
    }
    @Test void disclosureFactsPreserveBodyFormattingAndExactBooleanAttributes() {
        var closed = MarkdownSource.parse("<details data-open='false' title='open support'>\n<summary>Legend</summary>\n\n- One `boundary`.\n\n  Detached text.\n</details>");
        var disclosure = closed.disclosures().getFirst();
        assertFalse(disclosure.open()); assertEquals("", disclosure.body().getFirst());
        assertTrue(disclosure.body().contains("- One `boundary`."));
        assertTrue(disclosure.body().contains("  Detached text."));
        assertTrue(MarkdownSource.parse("<details open='false'><summary>Legend</summary></details>").disclosures().getFirst().open());
        assertTrue(MarkdownSource.parse("<details>body<summary>Late</summary></details>").disclosures().getFirst().nested());
        assertTrue(atf.governance.documentation.diagram.DocumentationCompositeLegendRules.isLegendSummary(
            List.of("<details>", "<summary><strong>Diagram legend — inspection</strong></summary>"), 0, 1));
        assertFalse(atf.governance.documentation.diagram.DocumentationCompositeLegendRules.isLegendSummary(
            List.of("<details>", "<summary>References — legend rules</summary>"), 0, 1));
    }
    @Test void publicationAdmissionBindsPairInputsAndNativeQualification(@TempDir Path root) throws Exception {
        String pom = "<project><groupId>example</groupId><artifactId>checks</artifactId><version>1</version></project>";
        Files.writeString(root.resolve("checks.pom"), pom);
        Path jar = root.resolve("checks.jar");
        try (var archive = new java.util.jar.JarOutputStream(Files.newOutputStream(jar))) {
            archive.putNextEntry(new java.util.jar.JarEntry("META-INF/maven/example/checks/pom.xml"));
            archive.write(pom.getBytes(java.nio.charset.StandardCharsets.UTF_8)); archive.closeEntry();
            archive.putNextEntry(new java.util.jar.JarEntry("example/Checks.class")); archive.write(new byte[] {1}); archive.closeEntry();
        }
        var inputs = List.of(new PublishedLibrary.SourceInput("src/main/java/example/Checks.java", "0".repeat(64)),
            new PublishedLibrary.SourceInput("src/test/java/example/ChecksTest.java", "1".repeat(64)));
        String digest = PublishedLibrary.inputDigest(inputs);
        String jarHash = hash(jar), pomHash = hash(root.resolve("checks.pom"));
        var loaded = new LibraryIdentity(jar, jarHash, true);
        var descriptor = new PublishedLibrary.Descriptor("example:checks:1", "checks.jar", "checks.pom", jarHash, pomHash, false,
            digest, inputs, new PublishedLibrary.Qualification(1, 0, 0, 0));
        assertEquals(1, PublishedLibrary.verify(root, descriptor, loaded).nativeTests());
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.verify(root, descriptor, new LibraryIdentity(jar, jarHash, false)));
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.verify(root,
            new PublishedLibrary.Descriptor("example:checks:1", "checks.jar", "checks.pom", jarHash, pomHash, false,
                digest, inputs, new PublishedLibrary.Qualification(0, 0, 0, 0)), loaded));
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.verify(root,
            new PublishedLibrary.Descriptor("example:checks:1", "checks.jar", "checks.pom", jarHash, pomHash, true,
                digest, inputs, new PublishedLibrary.Qualification(1, 0, 0, 0)), loaded));
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.inputDigest(List.of()));
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.inputDigest(List.of(inputs.get(1), inputs.getFirst())));
        assertThrows(UnsupportedOperationException.class, () -> descriptor.producerInputFiles().clear());
        Files.writeString(root.resolve("checks.pom"), pom + " ");
        assertThrows(IllegalArgumentException.class, () -> PublishedLibrary.verify(root, descriptor, loaded));
        Files.writeString(root.resolve("checks.pom"), pom);
        assertEquals(jar, PublishedLibrary.verifyPair(root, new PublishedLibrary.Pair("example:checks:1", "checks.jar", "checks.pom", jarHash, pomHash), loaded).jar());
    }
    private static String hash(Path path) throws Exception {
        return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path)));
    }
    @Test void edgeLabelPolicyRetainsBothApprovedNativeContracts(@TempDir Path root) {
        var lines = List.of("```mermaid", "flowchart LR", "A --> B", "```", "<details>",
            "<summary>Legend: boundary</summary>", "- One owner supplies the result.", "</details>");
        var legacy = DocumentationProfile.defaults("en");
        var strict = legacy.withEdgeLabelPolicy(DocumentationProfile.EdgeLabelPolicy.ALL);
        assertTrue(DocumentationGovernance.validate(root, root.resolve("Guide.md"), lines, legacy,
            DocumentationGovernance.Rule.DIAGRAM).isEmpty());
        assertTrue(DocumentationGovernance.validate(root, root.resolve("Guide.md"), lines, strict,
            DocumentationGovernance.Rule.DIAGRAM).stream().anyMatch(finding -> finding.code().equals("DOC-DIAG-EDGE")));
        var repaired = new ArrayList<>(lines); repaired.set(2, "A -->|supplies| B");
        assertTrue(DocumentationGovernance.validate(root, root.resolve("Guide.md"), repaired, strict,
            DocumentationGovernance.Rule.DIAGRAM).isEmpty());
        assertEquals(DocumentationProfile.EdgeLabelPolicy.ALL,
            strict.withLegendStyle(DocumentationProfile.LegendStyle.COMPOSITE).edgeLabelPolicy());
        assertEquals(DocumentationProfile.LegendStyle.COMPOSITE, legacy.withLegendStyle(DocumentationProfile.LegendStyle.COMPOSITE)
            .withEdgeLabelPolicy(DocumentationProfile.EdgeLabelPolicy.ALL).legendStyle());
    }
}
