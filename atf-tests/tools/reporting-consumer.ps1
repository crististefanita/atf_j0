param(
    [Parameter(Mandatory)][string]$Build,
    [Parameter(Mandatory)][string]$Scratch,
    [Parameter(Mandatory)][ValidateSet('physical','physical-microsoft','j1')][string]$Route,
    [string]$J1Repository,
    [string]$J1Revision,
    [string]$MavenCache = (Join-Path $HOME '.m2/repository')
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
. (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')
$buildPath = (Resolve-Path -LiteralPath $Build).Path
$scratchPath = [IO.Path]::GetFullPath($Scratch)
New-QualificationDirectory $scratchPath
$receipt = Get-Content -LiteralPath (Join-Path $buildPath 'build.json') -Raw | ConvertFrom-Json -AsHashtable
$module = Join-Path $buildPath 'repeat/atf-reporting'
$packageName = "atf-reporting-$($receipt.version)"
$jar = Join-Path $buildPath "package/$packageName.jar"
$pom = Join-Path $buildPath "package/$packageName.pom"
$jarHash = Get-QualificationHash $jar
$pomHash = Get-QualificationHash $pom
if ($jarHash -cne $receipt.builds[0].jarSha256 -or $pomHash -cne $receipt.builds[0].pomSha256) {
    throw 'The packaged pair differs from the clean builds.'
}
$java = Get-QualificationJava
$vendor = if ($Route -eq 'physical-microsoft') { 'Microsoft' } else { 'Eclipse Adoptium' }
if ($java.vendor -cne $vendor -or $java.feature -cne '21') { throw "Expected Java 21 from $vendor." }

$source = $receipt.source
$run = [guid]::NewGuid().ToString()
$maven = Join-Path $scratchPath 'maven'
$workspace = Join-Path $scratchPath 'consumer'
$log = Join-Path $scratchPath 'launch.log'
$local = @('-o', '-B', '-ntp', "-Dmaven.repo.local=$maven", "-Dmaven.repo.local.tail=$MavenCache")
$installed = Join-Path $maven "atf/api/atf-reporting/$($receipt.version)/$packageName.jar"

if ($Route -eq 'j1') {
    if (!$J1Repository -or !$J1Revision) { throw 'Set the J1 repository and revision.' }
    $source = git -C $J1Repository rev-parse --verify "$J1Revision^{commit}"
    git clone --quiet --shared --no-checkout $J1Repository $workspace
    git -C $workspace checkout --quiet --detach $source
    Copy-Item -LiteralPath $jar,$pom -Destination (Join-Path $workspace 'lib')
    $project = Join-Path $workspace 'pom.xml'
    $moduleFlags = @('-pl', 'atf-test-practice-shop,atf-test-auto-ex', '-am', '-Dsurefire.failIfNoSpecifiedTests=false',
        "-Datf.reporting.version=$($receipt.version)", '-Datf.ui.headless=true')
    $selectors = @('ShopComponentReportScopeComponentTest', 'AutoExComponentReportScopeComponentTest', 'ShopOrderEvidenceComponentTest')
} else {
    New-QualificationDirectory $workspace
    $project = Join-Path $workspace 'pom.xml'
    [IO.File]::WriteAllText($project, @"
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>qualification</groupId><artifactId>reporting-consumer</artifactId><version>1</version>
  <properties><maven.compiler.release>21</maven.compiler.release><project.build.sourceEncoding>UTF-8</project.build.sourceEncoding></properties>
  <dependencies>
    <dependency><groupId>atf.api</groupId><artifactId>atf-reporting</artifactId><version>$($receipt.version)</version></dependency>
    <dependency><groupId>org.junit.jupiter</groupId><artifactId>junit-jupiter</artifactId><version>5.11.0</version><scope>test</scope></dependency>
  </dependencies>
  <build><plugins>
    <plugin><artifactId>maven-compiler-plugin</artifactId><version>3.13.0</version><configuration><proc>none</proc></configuration></plugin>
    <plugin><artifactId>maven-surefire-plugin</artifactId><version>3.5.2</version></plugin>
  </plugins></build>
</project>
"@)
    $selectors = @('ReportingAdapterCapabilitiesTest', 'ReportingPublicApiContractTest')
    $tests = 'src/test/java/atf/reporting/standalone/contract'
    New-QualificationDirectory (Join-Path $workspace $tests)
    foreach ($test in $selectors) {
        Copy-Item -LiteralPath (Join-Path $module "$tests/$test.java") -Destination (Join-Path $workspace $tests)
    }
    & mvn @local -f $project 'org.apache.maven.plugins:maven-install-plugin:3.1.3:install-file' `
        "-Dfile=$jar" "-DpomFile=$pom" '-DgeneratePom=false' *> (Join-Path $scratchPath 'install.log')
    $moduleFlags = @()
}

Push-Location $workspace
try {
    & mvn @local -f $project @moduleFlags "-Dtest=$($selectors -join ',')" "-Datf.evidence.source=$source" `
        "-Datf.evidence.runId=$run" "-Datf.evidence.packageSha256=$jarHash" test *> $log
} finally { Pop-Location }
if ((Get-QualificationHash $installed) -cne $jarHash -or
    (Get-QualificationHash ([IO.Path]::ChangeExtension($installed, 'pom'))) -cne $pomHash) {
    throw 'The Maven consumer installed a different Reporting pair.'
}
$reports = @(foreach ($selector in $selectors) {
    $matching = @(Get-ChildItem -LiteralPath $workspace -Recurse -File -Filter "TEST-*.$selector.xml")
    if ($matching.Count -ne 1) { throw "Missing or duplicate native result: $selector" }
    $matching[0]
})
$record = Read-QualificationRun $Route $source $run $jarHash $java $log $reports $installed
Write-QualificationJson (Join-Path $scratchPath 'run.json') $record
"Qualified $Route on $($java.vendor) Java $($java.runtime) with $($record.tests) native cases."
