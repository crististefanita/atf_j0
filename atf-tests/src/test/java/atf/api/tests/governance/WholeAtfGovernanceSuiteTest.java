package atf.api.tests.governance;
import atf.api.tests.governance.changes.TestChangeGovernanceTest;
import atf.api.tests.governance.changes.TestChangePolicyTest;
import atf.api.tests.governance.changes.GitTestChangesTest;
import atf.api.tests.governance.console.ConsoleDefaultsGovernanceTest;
import atf.api.tests.governance.maintenance.AtfMaintenanceProcessDocumentationGovernanceTest;
import atf.api.tests.governance.source.SourceLanguageGovernanceTest;
import atf.api.tests.governance.source.ProjectSourceScopeGovernanceTest;

import atf.testkit.AtfIntegrationTest;
import atf.api.tests.governance.distribution.GovernanceDeploymentTest;
import atf.api.tests.governance.distribution.ReportingGovernanceSurfaceTest;
import atf.api.tests.governance.distribution.ReportingHarnessOwnershipTest;
import atf.api.tests.governance.documentation.DocumentationDiagramGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationProseGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest;
import atf.api.tests.governance.documentation.structure.DocumentationOrganizationGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationStyleGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationTargetGovernanceTest;
import atf.api.tests.governance.documentation.links.DocumentationLinkGovernanceTest;
import atf.api.tests.governance.documentation.DocumentationAnchorGovernanceTest;
import atf.api.tests.governance.documentation.factual.DocumentedBuildContractTest;
import atf.api.tests.governance.documentation.factual.DocumentedUiGeometryContractTest;
import atf.api.tests.governance.documentation.DynamicPathDocumentationArchitectureTest;
import atf.api.tests.governance.consumers.ConsumerModuleArchitectureGovernanceTest;
import atf.api.tests.governance.layers.AtfTestLayerArchitectureTest;
import atf.api.tests.governance.layers.ConsumerSuiteCoverageGovernanceTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Explicit entry point for the governance checks that inspect the complete reactor. */
@AtfIntegrationTest
@Suite
@SelectClasses({
        atf.api.tests.governance.library.GovernanceLibraryAdoptionTest.class,
        atf.api.tests.governance.distribution.core.CoreGovernanceSurfaceTest.class,
        GovernanceDeploymentTest.class,
        ReportingGovernanceSurfaceTest.class,
        ReportingHarnessOwnershipTest.class,
        TestChangeGovernanceTest.class,
        TestChangePolicyTest.class,
        GitTestChangesTest.class,
        ConsoleDefaultsGovernanceTest.class,
        ArchitectureModuleBoundaryTest.class,
        ArchitectureOwnershipBoundaryTest.class,
        AtfPackageCohesionGovernanceTest.class,
        AtfSourceReadabilityGovernanceTest.class,
        SourceLanguageGovernanceTest.class,
        ProjectSourceScopeGovernanceTest.class,
        ConstantsOwnershipGovernanceTest.class,
        DynamicPathDocumentationArchitectureTest.class,
        DocumentationDiagramGovernanceTest.class,
        DocumentationProseGovernanceTest.class,
        DocumentationReadmeStructureGovernanceTest.class,
        DocumentationOrganizationGovernanceTest.class,
        DocumentationStyleGovernanceTest.class,
        atf.api.tests.governance.documentation.hygiene.DocumentationLifecycleGovernanceTest.class,
        DocumentationTargetGovernanceTest.class,
        DocumentationLinkGovernanceTest.class,
        DocumentationAnchorGovernanceTest.class,
        atf.api.tests.governance.documentation.language.DocumentationLanguageGovernanceTest.class,
        AtfMaintenanceProcessDocumentationGovernanceTest.class,
        DocumentedBuildContractTest.class,
        DocumentedUiGeometryContractTest.class,
        ConsumerModuleArchitectureGovernanceTest.class,
        AtfTestLayerArchitectureTest.class,
        ConsumerSuiteCoverageGovernanceTest.class
})
public class WholeAtfGovernanceSuiteTest {
}
