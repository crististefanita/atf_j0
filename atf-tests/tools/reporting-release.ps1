param(
    [string]$Repository = (Join-Path $PSScriptRoot '../..'),
    [string]$Catalog
)
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')
if (-not $Catalog) { $Catalog = Join-Path $Repository 'release/reporting' }
$versionPattern = '^1\.0\.0-j([1-9][0-9]*)$'
$digestPattern = '^[a-f0-9]{64}$'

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
    $escaped = [regex]::Escape($destination)
    $count = [regex]::Matches($markdown, '\]\(' + $escaped + '\)').Count
    foreach ($definition in [regex]::Matches($markdown, '(?m)^\[([a-z0-9-]+)\]:[ \t]+' + $escaped + '[ \t]*\r?$')) {
        $id = [regex]::Escape($definition.Groups[1].Value)
        $count += [regex]::Matches($markdown, '\]\[' + $id + '\]').Count
    }
    Assert-Release ($count -eq 1) "RELEASE-LINK: $destination"
}

function Get-ReleaseEntryHash($entry) {
    $stream = $entry.Open()
    try { [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($stream)).ToLowerInvariant() }
    finally { $stream.Dispose() }
}

function Assert-NativeRuns($receipt, $native) {
    $required = @('producer', 'physical', 'j1')
    if ($receipt.schema -eq 2) { $required += 'physical-microsoft' }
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

function Assert-ReleaseJava($java, [string]$vendor) {
    Assert-Release ($java.feature -ceq '21' -and $java.vendor -ceq $vendor -and
        $java.runtime -cmatch '^21[.0-9+\-A-Za-z]+$' -and $java.os -clike 'Windows *' -and
        $java.architecture -ceq 'amd64' -and $java.javaSha256 -cmatch $digestPattern -and
        $java.javacSha256 -cmatch $digestPattern -and $java.modulesSha256 -cmatch $digestPattern) 'RELEASE-TOOLCHAIN'
}

function Assert-QualifiedBuild($receipt, $native, $qualification, $baseline) {
    Assert-Release ($qualification.source -ceq $receipt.source.revision -and
        $qualification.moduleTree -ceq $receipt.source.moduleTree -and
        $qualification.version -ceq $receipt.version -and $qualification.git -clike 'git version *' -and
        $qualification.maven -clike 'Apache Maven *' -and $qualification.builds.Count -eq 2) 'RELEASE-BUILD-RECORD'
    Assert-ReleaseJava $qualification.java 'Eclipse Adoptium'
    $build = $qualification.builds
    Assert-Release ($build[0].route -ceq 'producer' -and $build[1].route -ceq 'repeat' -and
        $build[0].runId -cmatch '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$' -and
        $build[0].runId -cne $build[1].runId -and $build[1].runId -ceq $native.runs[0].runId -and
        $build[1].logSha256 -ceq $native.runs[0].launchSha256) 'RELEASE-BUILD-RUN'
    foreach ($attempt in $build) {
        Assert-Release ($attempt.archiveSha256 -ceq $receipt.build.sourceArchiveSha256 -and
            $attempt.jarSha256 -ceq $receipt.package.jarSha256 -and $attempt.pomSha256 -ceq $receipt.package.pomSha256 -and
            $attempt.logSha256 -cmatch $digestPattern) 'RELEASE-BUILD-BYTES'
    }

    $compat = $qualification.compatibility
    Assert-Release ($baseline -and $compat.baseline -ceq $baseline.version -and
        $compat.previousJarSha256 -ceq $baseline.package.jarSha256 -and $compat.candidateJarSha256 -ceq $receipt.package.jarSha256 -and
        $compat.previousSymbols -gt 0 -and $compat.retainedSymbols -eq $compat.previousSymbols -and
        $compat.candidateSymbols -ge $compat.retainedSymbols -and $compat.outputs.Count -eq 6 -and
        $compat.outputs['previous-client/PublicApiClient.class'] -cmatch $digestPattern -and
        $compat.outputs['candidate-client/PublicApiClient.class'] -cmatch $digestPattern) 'RELEASE-API-REPLAY'
    foreach ($key in $qualification.java.Keys) {
        Assert-Release ($compat.java[$key] -ceq $qualification.java[$key]) 'RELEASE-TOOLCHAIN-BINDING'
    }
    foreach ($sample in $receipt.samples) {
        Assert-Release ($compat.outputs["unchanged-client-html/$($sample.name)"] -ceq $sample.sha256 -and
            $compat.outputs["recompiled-client-html/$($sample.name)"] -cmatch $digestPattern) 'RELEASE-API-REPLAY'
    }

    $jarName = "atf-reporting-$($receipt.version).jar"
    foreach ($run in $native.runs) {
        $microsoft = $run.route -ceq 'physical-microsoft'
        $vendor = if ($microsoft) { 'Microsoft' } else { 'Eclipse Adoptium' }
        Assert-ReleaseJava $run.java $vendor
        if (!$microsoft) {
            foreach ($key in $qualification.java.Keys) {
                Assert-Release ($run.java[$key] -ceq $qualification.java[$key]) 'RELEASE-TOOLCHAIN-BINDING'
            }
        }
        Assert-Release ($run.launchSha256 -cmatch $digestPattern -and $run.classpaths.Count -gt 0) 'RELEASE-CLASSPATH'
        foreach ($suite in $run.suites) {
            Assert-Release ($run.classpaths.Contains($suite.classpathSha256)) 'RELEASE-CLASSPATH'
        }
        foreach ($classpath in $run.classpaths.GetEnumerator()) {
            $entries = $classpath.Value
            Assert-Release ($entries.Count -gt 0 -and
                @($run.suites | Where-Object classpathSha256 -CEQ $classpath.Key).Count -gt 0 -and
                (Get-QualificationClasspathHash $entries) -ceq $classpath.Key) 'RELEASE-CLASSPATH'
            foreach ($entry in $entries) {
                Assert-Release ($entry.name -cmatch '^[\w.\-]+\.jar$' -and $entry.sha256 -cmatch $digestPattern) 'RELEASE-CLASSPATH'
            }
            if ($run.route -cne 'producer') {
                $jar = @($entries | Where-Object name -CLike 'atf-reporting-*.jar')
                Assert-Release ($jar.Count -eq 1 -and $jar[0].name -ceq $jarName -and
                    $jar[0].sha256 -ceq $receipt.package.jarSha256) 'RELEASE-CLASSPATH-PACKAGE'
            }
        }
    }
    $physical = @($native.runs | Where-Object route -CLike 'physical*')
    $expected = 'atf.reporting.standalone.contract.ReportingAdapterCapabilitiesTest,atf.reporting.standalone.contract.ReportingPublicApiContractTest'
    foreach ($run in $physical) {
        Assert-Release ((($run.suites.class | Sort-Object) -join ',') -ceq $expected) 'RELEASE-RUNTIME-MATRIX'
    }
    foreach ($suite in $physical[0].suites) {
        $other = $physical[1].suites | Where-Object class -CEQ $suite.class
        Assert-Release ($suite.classpathSha256 -ceq $other.classpathSha256 -and
            (ConvertTo-Json -Compress -InputObject $suite.cases) -ceq (ConvertTo-Json -Compress -InputObject $other.cases)) 'RELEASE-RUNTIME-PARITY'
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

$baseline = $null
foreach ($row in ($index.releases | Sort-Object { [long](($_.version -split '-j')[1]) })) {
    $dir = Join-Path $Catalog $row.version
    Assert-ReleaseLink $readme "$($row.version)/README.md"
    $receiptFile = Join-Path $dir 'receipt.json'
    Assert-ReleaseFile $receiptFile $row.receiptSha256 'RELEASE-RECEIPT:'
    $receipt = Read-ReleaseJson $receiptFile
    Assert-Release (($receipt.schema -eq 2 -or ($receipt.schema -eq 1 -and $row.version -ceq '1.0.0-j32')) -and
        $receipt.version -ceq $row.version -and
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
    $nativeRun = Read-ReleaseJson $native
    Assert-NativeRuns $receipt $nativeRun
    if ($receipt.schema -eq 2) {
        Assert-ReleaseLink $page 'qualification.json'
        $qualified = Join-Path $dir 'qualification.json'
        Assert-ReleaseFile $qualified $receipt.qualificationSha256 'RELEASE-QUALIFICATION:'
        Assert-QualifiedBuild $receipt $nativeRun (Read-ReleaseJson $qualified) $baseline
    }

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
    $baseline = $receipt
}
