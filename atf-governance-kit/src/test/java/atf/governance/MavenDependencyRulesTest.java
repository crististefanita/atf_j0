package atf.governance;

import atf.governance.maven.MavenDependencyRules;
import atf.governance.maven.MavenProject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Decoys cannot become real edges, and effective Maven scopes remain explicit typed facts. */
class MavenDependencyRulesTest {
    @Test void dependencySubstitutionIsExplicitDirectedAndBoundToTheExactOwner() {
        String owner = "example:console:3", oldCore = "example:core:5", newCore = "example:core:6";
        var policy = java.util.Set.of(new MavenDependencyRules.VersionSubstitution(owner, oldCore, newCore));
        assertTrue(MavenDependencyRules.acceptsVersion(owner, oldCore, oldCore, java.util.Set.of()));
        assertFalse(MavenDependencyRules.acceptsVersion(owner, oldCore, newCore, java.util.Set.of()));
        assertTrue(MavenDependencyRules.acceptsVersion(owner, oldCore, newCore, policy));
        assertFalse(MavenDependencyRules.acceptsVersion("example:console:4", oldCore, newCore, policy));
        assertFalse(MavenDependencyRules.acceptsVersion(owner, newCore, oldCore, policy));
        assertFalse(MavenDependencyRules.acceptsVersion(owner, oldCore, "example:core:7", policy));
        assertThrows(IllegalArgumentException.class, () -> new MavenDependencyRules.VersionSubstitution(owner, oldCore, "example:another:6"));
        assertThrows(IllegalArgumentException.class, () -> MavenDependencyRules.acceptsVersion(owner, "example:core:${selected}", newCore, policy));
        assertTrue(MavenDependencyRules.acceptsVersion(owner, oldCore, newCore, policy));
    }

    @Test void commentsManagedDependenciesAndPluginArtifactsDoNotSatisfyARequiredDirectEdge() throws Exception {
        String decoy = "<dependency><groupId>atf.api</groupId><artifactId>atf-core</artifactId><scope>test</scope></dependency>";
        var project = MavenProject.parse("<project><artifactId>atf-core</artifactId><!--" + decoy + "-->"
                + "<dependencyManagement><dependencies>" + decoy + "</dependencies></dependencyManagement>"
                + "<build><plugins><plugin><artifactId>atf-core</artifactId></plugin></plugins></build></project>");
        assertFalse(MavenDependencyRules.present(project, "atf.api", "atf-core"));
        assertFalse(MavenDependencyRules.allHaveScope(project, "atf.api", "atf-core", "test"));
        var repaired = MavenProject.parse("<project><dependencies>" + decoy + "</dependencies></project>");
        assertTrue(MavenDependencyRules.present(repaired, "atf.api", "atf-core"));
        assertTrue(MavenDependencyRules.allHaveScope(repaired, "atf.api", "atf-core", "test"));
    }

    @Test void commentedScopesAndMixedDuplicateScopesCannotPretendToBeTestOnly() throws Exception {
        String dependency = "<dependency><groupId> atf.api </groupId><artifactId> atf-core </artifactId>%s</dependency>";
        var invalid = MavenProject.parse("<project><dependencies>" + dependency.formatted("<!--<scope>test</scope>-->")
                + dependency.formatted("<scope> test </scope>") + "</dependencies></project>");
        assertEquals(2, MavenDependencyRules.matching(invalid, "atf.api", "atf-core").size());
        assertEquals("compile", MavenDependencyRules.effectiveScope(invalid.dependencies().getFirst()));
        assertEquals(1, MavenDependencyRules.outsideScope(invalid, "atf.api", "atf-core", "test").size());
        assertFalse(MavenDependencyRules.allHaveScope(invalid, "atf.api", "atf-core", "test"));
        var repaired = MavenProject.parse("<project><dependencies>" + dependency.formatted("<scope>test</scope>") + "</dependencies></project>");
        assertTrue(MavenDependencyRules.allHaveScope(repaired, "atf.api", "atf-core", "test"));
    }

    @Test void selectorsAndScopesRefuseEmptyAuthorityAndDependencyRecordsNormalizeWhitespace() throws Exception {
        var project = MavenProject.parse("<project/>");
        assertThrows(IllegalArgumentException.class, () -> MavenDependencyRules.present(project, "", "atf-core"));
        assertThrows(IllegalArgumentException.class, () -> MavenDependencyRules.outsideScope(project, "*", "*", "*"));
        var dependency = new MavenProject.Dependency(" atf.api ", " atf-core ", " 1.0 ", " runtime ");
        assertEquals("atf.api", dependency.groupId());
        assertEquals("runtime", MavenDependencyRules.effectiveScope(dependency));
        assertFalse(MavenDependencyRules.allHaveScope(project, "*", "*", "test"));
    }

    @Test void malformedAndExternalEntityXmlCannotSupplyDependencyFacts() {
        assertThrows(Exception.class, () -> MavenProject.parse("<project><dependencies>"));
        assertThrows(Exception.class, () -> MavenProject.parse("<!DOCTYPE project [<!ENTITY x SYSTEM 'file:///unavailable-source'>]><project>&x;</project>"));
    }

    @Test void selectedVersionsKeepDirectAndManagedRegionsDistinctAndResolveOnlyLocalProperties() throws Exception {
        String edge = "<dependency><groupId>owner</groupId><artifactId>example</artifactId><version>%s</version></dependency>";
        var project = MavenProject.parse("<project><properties><selected>2.0</selected></properties><dependencies>"
                + edge.formatted("${selected}") + "</dependencies><dependencyManagement><dependencies>"
                + edge.formatted("3.0") + "</dependencies></dependencyManagement></project>");
        assertEquals("2.0", MavenDependencyRules.selectedVersion(project, MavenProject.DependencyRegion.DIRECT, "owner", "example"));
        assertEquals("3.0", MavenDependencyRules.selectedVersion(project, MavenProject.DependencyRegion.MANAGED, "owner", "example"));
        assertEquals("", MavenDependencyRules.selectedVersion(project, MavenProject.DependencyRegion.DIRECT, "owner", "missing"));
        var missing = MavenProject.parse("<project><dependencies>" + edge.formatted("${missing}") + "</dependencies></project>");
        assertEquals("", MavenDependencyRules.selectedVersion(missing, MavenProject.DependencyRegion.DIRECT, "owner", "example"));
    }
}
