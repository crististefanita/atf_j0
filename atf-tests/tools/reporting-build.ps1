param(
    [Parameter(Mandatory)][string]$Revision,
    [Parameter(Mandatory)][ValidatePattern('^1\.0\.0-j[1-9][0-9]*$')][string]$Version,
    [Parameter(Mandatory)][string]$Scratch,
    [string]$Repository = (Join-Path $PSScriptRoot '../..'),
    [string]$MavenCache = (Join-Path $HOME '.m2/repository')
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
. (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')
$scratchPath = [IO.Path]::GetFullPath($Scratch)
New-QualificationDirectory $scratchPath
$source = git -C $Repository rev-parse --verify "$Revision^{commit}"
$tree = git -C $Repository rev-parse "${source}:atf-reporting"
$java = Get-QualificationJava
if ($java.vendor -cne 'Eclipse Adoptium' -or $java.feature -cne '21') {
    throw 'The canonical Reporting build requires Temurin Java 21.'
}
$maven = (& mvn --version | Select-Object -First 1) -replace '\x1b\[[0-9;]*m', ''
$gitVersion = git --version
$name = "atf-reporting-$Version"
$first = $null
$builds = foreach ($route in 'producer', 'repeat') {
    $workspace = Join-Path $scratchPath $route
    $archive = "$workspace.zip"
    git -C $Repository -c core.autocrlf=true archive --format=zip "--output=$archive" $source atf-reporting
    [IO.Compression.ZipFile]::ExtractToDirectory($archive, $workspace)
    $module = Join-Path $workspace 'atf-reporting'
    $pom = Join-Path $module 'pom.xml'
    $pomText = [IO.File]::ReadAllText($pom)
    $snapshot = '<version>1.0.0-SNAPSHOT</version>'
    if ([regex]::Matches($pomText, [regex]::Escape($snapshot)).Count -ne 1) { throw 'Expected one source version.' }
    [IO.File]::WriteAllText($pom, $pomText.Replace($snapshot, "<version>$Version</version>"))
    $runId = [guid]::NewGuid().ToString()
    $flags = @('-o', '-B', '-ntp', "-Dmaven.repo.local=$workspace/maven", "-Dmaven.repo.local.tail=$MavenCache",
        "-Datf.evidence.source=$source", "-Datf.evidence.runId=$runId")
    $goals = @('verify')
    if ($first) {
        $flags += "-Datf.evidence.packageSha256=$($first.jarSha256)"
    } else {
        $goals = @('-DskipTests', 'package')
    }
    $log = Join-Path $workspace 'launch.log'
    & mvn @flags -f $pom @goals *> $log
    $jar = Join-Path $module "target/$name.jar"
    $result = [ordered]@{
        route = $route
        runId = $runId
        archiveSha256 = Get-QualificationHash $archive
        jarSha256 = Get-QualificationHash $jar
        pomSha256 = Get-QualificationHash $pom
        logSha256 = Get-QualificationHash $log
    }
    if ($first) {
        foreach ($field in 'archiveSha256', 'jarSha256', 'pomSha256') {
            if ($result[$field] -cne $first[$field]) { throw "Reporting build mismatch: $field" }
        }
    } else {
        $first = $result
        $package = Join-Path $scratchPath 'package'
        [IO.Directory]::CreateDirectory($package) | Out-Null
        Copy-Item -LiteralPath $jar -Destination $package
        Copy-Item -LiteralPath $pom -Destination (Join-Path $package "$name.pom")
    }
    $result
}
Write-QualificationJson (Join-Path $scratchPath 'build.json') ([ordered]@{
    source = $source; moduleTree = $tree; version = $Version; git = $gitVersion; maven = $maven
    java = $java; builds = @($builds)
})
"Reproduced $name JAR and POM from $source"
