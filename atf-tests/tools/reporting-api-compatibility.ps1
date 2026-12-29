param(
    [Parameter(Mandatory)][string] $PreviousJar,
    [Parameter(Mandatory)][string] $PreviousPom,
    [Parameter(Mandatory)][string] $CandidateJar,
    [Parameter(Mandatory)][string] $CandidatePom,
    [Parameter(Mandatory)][string] $BuildDirectory,
    [Parameter(Mandatory)][string] $EvidenceDirectory,
    [switch] $RecordQualification
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$evidence = [IO.Path]::GetFullPath($EvidenceDirectory)
if (Test-Path -LiteralPath $evidence) {
    if (Get-ChildItem -LiteralPath $evidence -Force) { throw 'Use an empty evidence directory.' }
}
New-Item -ItemType Directory -Path $evidence -Force | Out-Null
$build = (Resolve-Path -LiteralPath $BuildDirectory).Path
$classes = Join-Path $build 'classes'
$testClasses = Join-Path $build 'test-classes'
$fixture = Join-Path $testClasses 'atf/reporting/standalone/contract/PublicApiClient.java.txt'
$contract = 'atf.reporting.standalone.contract.ReportingPublicApiContractTest'
$separator = [IO.Path]::PathSeparator
$guardClasspath = @($testClasses, $classes) -join $separator

function Read-Artifact([string] $Name, [string] $Jar, [string] $Pom) {
    $jarPath = (Resolve-Path -LiteralPath $Jar).Path
    $pomPath = (Resolve-Path -LiteralPath $Pom).Path
    $archive = [IO.Compression.ZipFile]::OpenRead($jarPath)
    try {
        $embedded = $archive.GetEntry('META-INF/maven/atf.api/atf-reporting/pom.xml')
        if (!$embedded) { throw "Missing embedded Reporting POM in $jarPath" }
        $stream = $embedded.Open()
        try { $embeddedHash = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($stream)) }
        finally { $stream.Dispose() }
        if ($embeddedHash -ne (Get-FileHash -LiteralPath $pomPath).Hash) {
            throw "$Name Reporting JAR and POM belong to different builds."
        }
    } finally { $archive.Dispose() }

    $workspace = Join-Path $evidence $Name
    New-Item -ItemType Directory -Path $workspace | Out-Null
    $stagedPom = Join-Path $workspace 'pom.xml'
    $resolved = Join-Path $workspace 'vendor-classpath.txt'
    Copy-Item -LiteralPath $pomPath -Destination $stagedPom
    & mvn -o -B -ntp -f $stagedPom 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' `
        '-DincludeScope=runtime' "-Dmdep.outputFile=$resolved" > (Join-Path $workspace 'resolve.log')
    $dependencies = [IO.File]::ReadAllText($resolved).Trim()
    foreach ($dependency in $dependencies.Split($separator)) {
        if (![IO.File]::Exists($dependency) -or [IO.Path]::GetExtension($dependency) -cne '.jar') {
            throw "Expected a physical runtime dependency in $Name."
        }
    }
    @{
        Jar = $jarPath
        Classpath = @($jarPath, $dependencies) -join $separator
    }
}

$previous = Read-Artifact previous $PreviousJar $PreviousPom
$candidate = Read-Artifact candidate $CandidateJar $CandidatePom
$surface = Join-Path $evidence 'surface.log'
& java -cp $guardClasspath $contract $previous.Jar $candidate.Jar $surface
Get-Content -LiteralPath $surface

$source = Join-Path $evidence 'PublicApiClient.java'
Copy-Item -LiteralPath $fixture -Destination $source
$oldClient = Join-Path $evidence 'previous-client'
$newClient = Join-Path $evidence 'candidate-client'
& javac --release 21 -proc:none -encoding UTF-8 -cp $previous.Classpath -d $oldClient $source

Push-Location $evidence
try {
    & java -cp (@($oldClient, $previous.Classpath) -join $separator) PublicApiClient $previous.Jar (Join-Path $evidence 'previous-html')
    & java -cp (@($oldClient, $candidate.Classpath) -join $separator) PublicApiClient $candidate.Jar (Join-Path $evidence 'unchanged-client-html')
    & javac --release 21 -proc:none -encoding UTF-8 -cp $candidate.Classpath -d $newClient $source
    & java -cp (@($newClient, $candidate.Classpath) -join $separator) PublicApiClient $candidate.Jar (Join-Path $evidence 'recompiled-client-html')
} finally { Pop-Location }

if ($RecordQualification) {
    . (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')
    $files = 'previous-client/PublicApiClient.class', 'candidate-client/PublicApiClient.class',
        'unchanged-client-html/extent.html', 'unchanged-client-html/fallback.html',
        'recompiled-client-html/extent.html', 'recompiled-client-html/fallback.html'
    $outputs = [ordered]@{}
    foreach ($file in $files) { $outputs[$file] = Get-QualificationHash (Join-Path $evidence $file) }
    Write-QualificationJson (Join-Path $evidence 'replay.json') ([ordered]@{
        previousJarSha256 = Get-QualificationHash $previous.Jar
        candidateJarSha256 = Get-QualificationHash $candidate.Jar
        java = Get-QualificationJava
        outputs = $outputs
    })
}
