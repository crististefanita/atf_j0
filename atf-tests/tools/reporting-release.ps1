param(
    [string]$Repository = (Join-Path $PSScriptRoot '../..'),
    [string]$Catalog
)
$ErrorActionPreference = 'Stop'
if (-not $Catalog) { $Catalog = Join-Path $Repository 'release/reporting' }
$utf8 = [System.Text.UTF8Encoding]::new($false)
$versionPattern = '^1\.0\.0-j([1-9][0-9]*)$'

function Assert-Release($condition, [string]$diagnostic) {
    if (-not $condition) { throw $diagnostic }
}

function Read-ReleaseJson([string]$file) {
    ConvertFrom-Json -AsHashtable -InputObject ([IO.File]::ReadAllText($file))
}

function Get-ReleaseHash([string]$file) {
    Assert-Release (Test-Path -LiteralPath $file -PathType Leaf) "RELEASE-PATH: $file"
    (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
}

function Assert-ReleaseFile([string]$file, [string]$digest, [string]$diagnostic) {
    Assert-Release ((Get-ReleaseHash $file) -ceq $digest) "$diagnostic $file"
}

function Assert-ReleaseLink([string]$markdown, [string]$destination) {
    $pattern = '\]\(' + [regex]::Escape($destination) + '\)'
    Assert-Release ([regex]::Matches($markdown, $pattern).Count -eq 1) "RELEASE-LINK: $destination"
}

function Get-ReleaseEntryHash($entry) {
    $stream = $entry.Open()
    try { [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($stream)).ToLowerInvariant() }
    finally { $stream.Dispose() }
}

function Assert-NativeRuns($receipt, $native) {
    $required = @('producer', 'physical', 'j1')
    Assert-Release ($receipt.runs.Count -eq $required.Count -and $native.runs.Count -eq $required.Count) 'RELEASE-RUNS'
    $ids = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    for ($i = 0; $i -lt $required.Count; $i++) {
        $expected = $receipt.runs[$i]
        $actual = $native.runs[$i]
        Assert-Release ($expected.route -ceq $required[$i] -and $actual.route -ceq $expected.route) 'RELEASE-RUN-ROUTE'
        Assert-Release ($expected.runId -cmatch '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$' -and
            $ids.Add($expected.runId) -and $actual.runId -ceq $expected.runId -and
            $actual.source -ceq $expected.source -and $expected.source -cmatch '^[0-9a-f]{40}$' -and
            $actual.packageSha256 -ceq $receipt.package.jarSha256 -and $actual.exitCode -eq 0) 'RELEASE-RUN-IDENTITY'
        if ($actual.route -ne 'j1') {
            Assert-Release ($actual.source -ceq $receipt.source.revision) 'RELEASE-RUN-SOURCE'
        }
        $cases = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
        $suites = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
        foreach ($suite in $actual.suites) {
            Assert-Release ($suite.class -cmatch '^[A-Za-z_$][\w.$]+$' -and $suites.Add($suite.class) -and
                $suite.originalSha256 -cmatch '^[a-f0-9]{64}$') 'RELEASE-NATIVE-SUITE'
            Assert-Release ($suite.cases.Count -gt 0 -and $suite.cases.Count -eq $suite.tests) 'RELEASE-CASE-COUNT'
            foreach ($case in $suite.cases) {
                Assert-Release ($case.class -cmatch '^[A-Za-z_$][\w.$]+$' -and -not [string]::IsNullOrWhiteSpace($case.name) -and
                    $cases.Add($case.class + '#' + $case.name)) 'RELEASE-DUPLICATE-CASE'
            }
        }
        Assert-Release ($cases.Count -gt 0 -and $cases.Count -eq $actual.tests -and
            $cases.Count -eq $expected.tests) 'RELEASE-RUN-COUNT'
    }
}

$index = Read-ReleaseJson (Join-Path $Catalog 'index.json')
Assert-Release ($index.schema -eq 1 -and $index.releases.Count -gt 0) 'RELEASE-INDEX'
$names = @($index.releases | ForEach-Object { $_.version })
Assert-Release (@($names | Sort-Object -Unique).Count -eq $names.Count -and
    @($names | Where-Object { $_ -cnotmatch $versionPattern }).Count -eq 0) 'RELEASE-VERSION'
$latest = $names | Sort-Object { [long](($_ -split '-j')[1]) } | Select-Object -Last 1
Assert-Release ($index.current -ceq $latest) 'RELEASE-STALE-CURRENT'
$directories = @(Get-ChildItem -LiteralPath $Catalog -Directory | Select-Object -ExpandProperty Name | Sort-Object)
Assert-Release (($directories -join ',') -ceq (($names | Sort-Object) -join ',')) 'RELEASE-INVENTORY'
$readme = [IO.File]::ReadAllText((Join-Path $Catalog 'README.md'))

foreach ($row in $index.releases) {
    $dir = Join-Path $Catalog $row.version
    Assert-ReleaseLink $readme "$($row.version)/README.md"
    $receiptFile = Join-Path $dir 'receipt.json'
    Assert-ReleaseFile $receiptFile $row.receiptSha256 'RELEASE-RECEIPT:'
    $receipt = Read-ReleaseJson $receiptFile
    Assert-Release ($receipt.schema -eq 1 -and $receipt.version -ceq $row.version -and
        $receipt.source.revision -cmatch '^[0-9a-f]{40}$' -and $receipt.source.moduleTree -cmatch '^[0-9a-f]{40}$') 'RELEASE-SOURCE'
    $identity = $receipt.source.revision + ':atf-reporting'
    $actualTree = (& git -C $Repository rev-parse --verify $identity | Out-String).Trim()
    Assert-Release ($LASTEXITCODE -eq 0 -and $actualTree -ceq $receipt.source.moduleTree) 'RELEASE-SOURCE-TREE'

    $jarName = 'atf-reporting-' + $row.version + '.jar'
    $pomName = 'atf-reporting-' + $row.version + '.pom'
    $page = [IO.File]::ReadAllText((Join-Path $dir 'README.md'))
    foreach ($name in $jarName,$pomName,'receipt.json','native.json','samples.zip') { Assert-ReleaseLink $page $name }
    Assert-ReleaseLink $page ('https://github.com/crististefanita/atf_j0/tree/' + $receipt.source.revision + '/atf-reporting')
    Assert-ReleaseLink $page ('https://github.com/crististefanita/atf_j1/commit/' + $receipt.runs[2].source)
    $jar = Join-Path $dir $jarName
    $pom = Join-Path $dir $pomName
    Assert-ReleaseFile $jar $receipt.package.jarSha256 'RELEASE-JAR:'
    Assert-ReleaseFile $pom $receipt.package.pomSha256 'RELEASE-POM:'
    Assert-Release ($receipt.build.freshBuilds -eq 2 -and $receipt.build.javaRelease -eq 21 -and
        $receipt.build.gitAutoCrlf -eq $true -and $receipt.build.repeatedJarSha256 -ceq $receipt.package.jarSha256 -and
        $receipt.build.sourceArchiveSha256 -cmatch '^[a-f0-9]{64}$') 'RELEASE-REPRODUCIBILITY'
    $originalPom = ((& git -C $Repository show ($identity + '/pom.xml')) -join "`n")
    Assert-Release ($LASTEXITCODE -eq 0) 'RELEASE-SOURCE-POM'
    $fromSource = $originalPom.Replace('<version>1.0.0-SNAPSHOT</version>', "<version>$($row.version)</version>")
    $publishedPom = [IO.File]::ReadAllText($pom).Replace("`r`n", "`n").TrimEnd("`n")
    Assert-Release ($fromSource -cne $originalPom -and $fromSource.TrimEnd("`n") -ceq $publishedPom) 'RELEASE-POM-TRANSFORMATION'

    $archive = [IO.Compression.ZipFile]::OpenRead($jar)
    try {
        $embedded = @($archive.Entries | Where-Object FullName -CEQ 'META-INF/maven/atf.api/atf-reporting/pom.xml')
        Assert-Release ($embedded.Count -eq 1 -and (Get-ReleaseEntryHash $embedded[0]) -ceq $receipt.package.pomSha256) 'RELEASE-EMBEDDED-POM'
    } finally { $archive.Dispose() }

    $native = Join-Path $dir 'native.json'
    Assert-ReleaseFile $native $receipt.nativeSha256 'RELEASE-NATIVE:'
    Assert-NativeRuns $receipt (Read-ReleaseJson $native)

    $samples = Join-Path $dir 'samples.zip'
    Assert-ReleaseFile $samples $receipt.samplesSha256 'RELEASE-SAMPLES:'
    $archive = [IO.Compression.ZipFile]::OpenRead($samples)
    try {
        $sampleNames = @($receipt.samples | ForEach-Object name | Sort-Object)
        Assert-Release (($sampleNames -join ',') -ceq 'extent.html,fallback.html' -and $archive.Entries.Count -eq $sampleNames.Count) 'RELEASE-SAMPLE-INVENTORY'
        foreach ($item in $receipt.samples) {
            $entries = @($archive.Entries | Where-Object FullName -CEQ $item.name)
            Assert-Release ($entries.Count -eq 1 -and $entries[0].Length -eq $item.bytes -and
                (Get-ReleaseEntryHash $entries[0]) -ceq $item.sha256) 'RELEASE-SAMPLE-CONTENT'
        }
    } finally { $archive.Dispose() }
    "Verified Reporting $($row.version) from $($receipt.source.revision)"
}
