param(
    [Parameter(Mandatory)][string]$Build,
    [Parameter(Mandatory)][string]$Physical,
    [Parameter(Mandatory)][string]$Microsoft,
    [Parameter(Mandatory)][string]$J1,
    [Parameter(Mandatory)][string]$Compatibility,
    [string]$Catalog = (Join-Path $PSScriptRoot '../../release/reporting')
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')
function Read-QualificationJson([string]$file) {
    Get-Content -LiteralPath $file -Raw | ConvertFrom-Json -AsHashtable
}

$indexPath = Join-Path $Catalog 'index.json'
$index = Read-QualificationJson $indexPath
$buildRecord = Read-QualificationJson (Join-Path $Build 'build.json')
$version = $buildRecord.version
$latest = $index.current
if ($version -cnotmatch '^1\.0\.0-j[1-9][0-9]*$' -or
    [long]($version.Split('j')[-1]) -ne (1 + [long]($latest.Split('j')[-1]))) { throw 'Expected the next catalog version.' }
$baseline = Read-QualificationJson (Join-Path $Catalog "$latest/receipt.json")
$surface = (Get-Content -LiteralPath (Join-Path $Compatibility 'surface.log') -Raw).Trim()
if ($surface -cnotmatch '^REPORTING_API_OK previous=(\d+) retained=(\d+) candidate=(\d+)$') {
    throw 'Missing compatible API surface measurement.'
}
$previousSymbols = [int]$Matches[1]
$retainedSymbols = [int]$Matches[2]
$candidateSymbols = [int]$Matches[3]
$resolvedPom = Join-Path $Compatibility 'candidate/pom.xml'
$previousPom = Join-Path $Compatibility 'previous/pom.xml'
$jarHash = $buildRecord.builds[0].jarSha256
$pomHash = $buildRecord.builds[0].pomSha256
$replay = Read-QualificationJson (Join-Path $Compatibility 'replay.json')
if ((Get-QualificationHash $resolvedPom) -cne $pomHash -or
    (Get-QualificationHash $previousPom) -cne $baseline.package.pomSha256 -or
    $replay.previousJarSha256 -cne $baseline.package.jarSha256 -or $replay.candidateJarSha256 -cne $jarHash) {
    throw 'The compatibility route used a different Maven pair.'
}
foreach ($file in $replay.outputs.Keys) {
    if ((Get-QualificationHash (Join-Path $Compatibility $file)) -cne $replay.outputs[$file]) {
        throw "The compatibility output changed: $file"
    }
}
$replay.baseline = $latest
$replay.previousSymbols = $previousSymbols
$replay.retainedSymbols = $retainedSymbols
$replay.candidateSymbols = $candidateSymbols
$buildRecord.compatibility = $replay
$repeat = Join-Path $Build 'repeat'
$reports = @(Get-ChildItem -LiteralPath (Join-Path $repeat 'atf-reporting/target/surefire-reports') -Filter 'TEST-*.xml')
$producer = Read-QualificationRun 'producer' $buildRecord.source $buildRecord.builds[1].runId $jarHash $buildRecord.java `
    (Join-Path $repeat 'launch.log') $reports
$runs = @($producer) + @(foreach ($workspace in $Physical,$J1,$Microsoft) {
    $consumer = Read-QualificationJson (Join-Path $workspace 'run.json')
    $consumer.tests = [int]$consumer.tests
    $consumer
})
$directory = Join-Path $Catalog $version
New-QualificationDirectory $directory
Copy-Item -LiteralPath (Join-Path $Build "package/atf-reporting-$version.jar"),(Join-Path $Build "package/atf-reporting-$version.pom") `
    -Destination $directory
$native = Join-Path $directory 'native.json'
$qualification = Join-Path $directory 'qualification.json'
Write-QualificationJson $native ([ordered]@{ runs = $runs })
Write-QualificationJson $qualification $buildRecord
$zip = Join-Path $directory 'samples.zip'
$archive = [IO.Compression.ZipFile]::Open($zip, [IO.Compression.ZipArchiveMode]::Create)
try {
    $samples = @(foreach ($renderer in 'extent','fallback') {
        $name = "$renderer.html"
        $original = Get-Item -LiteralPath (Join-Path $Compatibility "unchanged-client-html/$name")
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $original.FullName, $name) | Out-Null
        [ordered]@{ name = $name; bytes = $original.Length; sha256 = Get-QualificationHash $original.FullName }
    })
} finally { $archive.Dispose() }
$receipt = [ordered]@{
    schema = 2; version = $version
    source = [ordered]@{ revision = $buildRecord.source; moduleTree = $buildRecord.moduleTree }
    package = [ordered]@{ jarSha256 = $jarHash; pomSha256 = $pomHash }
    build = [ordered]@{
        javaRelease = 21; gitAutoCrlf = $true; freshBuilds = 2; repeatedJarSha256 = $buildRecord.builds[1].jarSha256
        sourceArchiveSha256 = $buildRecord.builds[0].archiveSha256
    }
    runs = @($runs | ForEach-Object { [ordered]@{ route = $_.route; source = $_.source; runId = $_.runId; tests = $_.tests } })
    nativeSha256 = Get-QualificationHash $native
    qualificationSha256 = Get-QualificationHash $qualification
    samples = $samples
    samplesSha256 = Get-QualificationHash $zip
}
$receiptPath = Join-Path $directory 'receipt.json'
Write-QualificationJson $receiptPath $receipt
$index.current = $version
$index.releases += [ordered]@{ version = $version; receiptSha256 = Get-QualificationHash $receiptPath }
Write-QualificationJson $indexPath $index
"Sealed $version. Add its localized catalog pages and validate the dossier."
