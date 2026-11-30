package atf.reporting.configuration;

import atf.console.AtfConsoleConfigurationContext;
import atf.console.AtfConsoleConfigurationLoader;
import atf.core.config.module.AtfModule;
import atf.core.config.module.AtfModuleConfigurationLoader;
import atf.core.config.source.ApiBootstrapConfigurationLoader;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportPorts;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.html.HtmlReportSession;
import atf.testkit.AtfIntegrationTest;
import atf.testkit.config.AtfTestKitConfigurationContext;
import atf.testkit.config.AtfTestKitConfigurationLoader;
import atf.ui.tests.extent.support.config.AtfUiConfigurationLoader;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@AtfIntegrationTest
class ConfigurationLayoutIntegrationTest {
    @TempDir Path root;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void directIdeDiscoveryPublishesInTheProjectForEachRenderer(boolean fallback) throws Exception {
        Path config = Files.createDirectories(root.resolve("config")).resolve("atf.yaml");
        Files.writeString(config, """
                modules: [api, reporting]
                testKit:
                  baseDirectory: project
                api:
                  baseUri: https://configuration.invalid
                  timeout: PT7S
                  transport: acceptance
                reporting:
                  assertionMaxDisplayCharacters: 240
                  console:
                    enabled: true
                    detailsEnabled: false
                  extent:
                    outputDirectoryBase: project
                    outputDirectory: artifacts/reports
                    timestampEnabled: false
                """);
        Path module = Files.createDirectories(root.resolve("module/src/test"));
        assertEquals(config, ApiBootstrapConfigurationLoader.discover(module));
        assertEquals(config, AtfModuleConfigurationLoader.discover(module));
        assertEquals(config, AtfConsoleConfigurationLoader.discover(module));
        assertEquals(config, AtfReportConfigurationLoader.discover(module));
        assertEquals(config, AtfUiConfigurationLoader.discover(module));
        var kit = AtfTestKitConfigurationLoader.load(new AtfTestKitConfigurationContext(module, null, null));
        assertEquals(config, kit.configFile());
        assertEquals(root.resolve("src/test/java"), kit.resolve(kit.sourceRoots().getFirst()));
        assertEquals(Set.of(AtfModule.API, AtfModule.REPORTING),
                AtfModuleConfigurationLoader.load(config).modules());
        assertEquals("https://configuration.invalid",
                ApiBootstrapConfigurationLoader.load(config).settings().baseUri().toString());
        var console = AtfConsoleConfigurationLoader.load(new AtfConsoleConfigurationContext(module, null, null));
        assertFalse(console.settings().detailsEnabled());
        var settings = AtfReportConfigurationLoader.load(new AtfReportConfigurationContext(module, null, null));
        assertEquals(root.resolve("artifacts/reports"), settings.outputDirectory());
        Path report = settings.outputDirectory().resolve(fallback ? "fallback.html" : "extent.html");
        try (AtfReportPorts.Session session = fallback
                ? new HtmlReportSession(report, settings.reportingSettings())
                : new ExtentReportSession(report, settings.reportingSettings());
             var scenario = session.startScenario("ConfigurationLayout", "Direct IDE discovery", List.of("integration"));
             var phase = scenario.startPhase("TEST BODY");
             var checks = phase.startAssertionStep("Configuration assertions")) {
            String actual = root.relativize(AtfReportConfigurationLoader.discover(module)).toString().replace('\\', '/');
            checks.assertions(List.of(new AtfAssertion("Configured source", "config/atf.yaml", actual,
                    "config/atf.yaml".equals(actual))));
            checks.complete(AtfReportStatus.PASS);
            phase.complete(AtfReportStatus.PASS);
            scenario.complete(AtfReportStatus.PASS);
        }
        assertTrue(Files.isRegularFile(report));
        assertFalse(Files.exists(root.resolve("config/artifacts")));
        assertTrue(Jsoup.parse(report.toFile()).text().contains("Configured source"));
    }
}
