package atf.governance.maven;

import atf.governance.maven.MavenPolicyRules;
import atf.governance.maven.MavenProject;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MavenPolicyRulesTest {
    @Test void ownerRulesInspectProfileAndManagedDeclarationsWithoutShrinkingToDirectEdges() throws Exception {
        var rules = List.of(new MavenPolicyRules.Rule("VENDOR", Set.of(), "vendor", "*", Set.of(),
                List.of(new MavenPolicyRules.Allowance("adapter", "vendor", "*", Set.of()))));
        String dependency = "<dependency><groupId>vendor</groupId><artifactId>sdk</artifactId><scope>test</scope></dependency>";
        for (String body : List.of("<dependencies>" + dependency + "</dependencies>",
                "<dependencyManagement><dependencies>" + dependency + "</dependencies></dependencyManagement>",
                "<profiles><profile><dependencies>" + dependency + "</dependencies></profile></profiles>")) {
            var model = MavenProject.parse("<project>" + body + "</project>");
            assertEquals(1, MavenPolicyRules.dependencies(model, "app", rules).size());
            assertTrue(MavenPolicyRules.dependencies(model, "adapter", rules).isEmpty());
        }
    }

    @Test void runnerMemoryRejectsMissingCompetingAndOutOfBudgetValuesAndAcceptsTheRepair() throws Exception {
        String template = "<project><properties><heap>512m</heap></properties><build><plugins><plugin><configuration>"
                + "<argLine>%s</argLine><forkCount>%s</forkCount></configuration></plugin></plugins></build></project>";
        var policy = new MavenPolicyRules.RunnerMemory("/project/build/plugins/plugin/configuration", "heap", 128, 512, "1");
        assertTrue(MavenPolicyRules.runnerMemory(MavenProject.parse(template.formatted("-Xmx${heap}", "1")), policy));
        for (String limit : List.of("", "-Xmx2048m", "-Xmx512m -Xmx4096m", "-Xmx0m"))
            assertFalse(MavenPolicyRules.runnerMemory(MavenProject.parse(template.formatted(limit, "1")), policy));
        assertFalse(MavenPolicyRules.runnerMemory(MavenProject.parse(template.formatted("-Xmx512m", "2")), policy));
        assertTrue(MavenPolicyRules.runnerMemory(MavenProject.parse(template.formatted("-Xmx512m", "1")), policy));
    }

    @Test void requiredSelectionsKeepOrderAndCannotBorrowADuplicateOrSuppressedDeclaration() throws Exception {
        var rules = List.of(new MavenPolicyRules.Requirement("SELECTION", List.of(
                new MavenPolicyRules.Expectation("/project/includes/include", List.of("unit", "existing-ui"), true),
                new MavenPolicyRules.Expectation("count(//skip[text()='true'])", List.of("0"), false))));
        String valid = "<project><includes><include>unit</include><include>existing-ui</include></includes></project>";
        assertTrue(MavenPolicyRules.requirements(MavenProject.parse(valid), rules).isEmpty());
        for (String changed : List.of(valid.replace("<include>unit</include>", ""),
                valid.replace("</project>", "<skip>true</skip></project>"), valid.replace("existing-ui", "unit")))
            assertEquals(List.of("SELECTION"), MavenPolicyRules.requirements(MavenProject.parse(changed), rules));
        assertTrue(MavenPolicyRules.requirements(MavenProject.parse(valid), rules).isEmpty());
    }

    @Test void defaultAndPrefixedMavenNamespacesKeepOwnerMemoryAndSelectionOracles() throws Exception {
        String source = "<project><parent><groupId>fixture.parent</groupId><version>1.0</version></parent><artifactId>framework</artifactId>"
                + "<properties><heap>512m</heap><sdk.version>2.0</sdk.version></properties>"
                + "<modules><module>application</module></modules><dependencies><dependency>"
                + "<groupId>vendor</groupId><artifactId>sdk</artifactId><version>${sdk.version}</version></dependency></dependencies>"
                + "<dependencyManagement><dependencies><dependency><groupId>vendor</groupId><artifactId>sdk</artifactId>"
                + "<version>3.0</version></dependency></dependencies></dependencyManagement>"
                + "<build><sourceDirectory>owned/main</sourceDirectory><testSourceDirectory>owned/test</testSourceDirectory>"
                + "<plugins><plugin><configuration><argLine>-Xmx${heap}</argLine><forkCount>1</forkCount>"
                + "</configuration></plugin></plugins></build><includes><include>unit</include><include>existing-ui</include></includes></project>";
        String namespace = "http://maven.apache.org/POM/4.0.0";
        String prefixed = source.replaceAll("<(/?)([A-Za-z][A-Za-z0-9]*)", "<$1m:$2")
                .replace("<m:project>", "<m:project xmlns:m='" + namespace + "'>");
        var memory = new MavenPolicyRules.RunnerMemory("/project/build/plugins/plugin/configuration", "heap", 128, 512, "1");
        var selection = List.of(new MavenPolicyRules.Requirement("SELECTION", List.of(
                new MavenPolicyRules.Expectation("/project/includes/include", List.of("unit", "existing-ui"), true),
                new MavenPolicyRules.Expectation("count(/project/modules/module[text()='application'])", List.of("1"), false))));
        var owners = List.of(new MavenPolicyRules.Rule("VENDOR", Set.of(), "vendor", "*", Set.of(),
                List.of(new MavenPolicyRules.Allowance("adapter", "vendor", "*", Set.of()))));
        for (String valid : List.of(source.replace("<project>", "<project xmlns='" + namespace + "'>"), prefixed)) {
            var model = MavenProject.parse(valid);
            assertEquals("fixture.parent", model.groupId()); assertEquals("framework", model.artifactId()); assertEquals("1.0", model.version());
            assertEquals(List.of("application"), model.modules()); assertEquals("512m", model.properties().get("heap"));
            assertEquals("owned/main", model.sourceDirectory()); assertEquals("owned/test", model.testSourceDirectory());
            assertTrue(model.declaresSourceDirectory(false)); assertTrue(model.declaresSourceDirectory(true));
            assertEquals("2.0", MavenDependencyRules.selectedVersion(model, MavenProject.DependencyRegion.DIRECT, "vendor", "sdk"));
            assertEquals("3.0", MavenDependencyRules.selectedVersion(model, MavenProject.DependencyRegion.MANAGED, "vendor", "sdk"));
            assertTrue(MavenPolicyRules.runnerMemory(model, memory));
            assertTrue(MavenPolicyRules.requirements(model, selection).isEmpty());
            assertEquals(2, MavenPolicyRules.dependencies(model, "application", owners).size());
            assertTrue(MavenPolicyRules.dependencies(model, "adapter", owners).isEmpty());
            assertFalse(MavenPolicyRules.runnerMemory(MavenProject.parse(valid.replace("512m", "2048m")), memory));
            assertFalse(MavenPolicyRules.requirements(MavenProject.parse(valid.replace("existing-ui", "unit")), selection).isEmpty());
            assertTrue(MavenPolicyRules.runnerMemory(model, memory));
            assertTrue(MavenPolicyRules.requirements(model, selection).isEmpty());
            assertEquals(namespace, model.document().getDocumentElement().getNamespaceURI());
        }
    }
}
