param(
    [string]$Repository = (Join-Path $PSScriptRoot '../..'),
    [string]$Catalog = (Join-Path $Repository 'release/reporting'),
    [Parameter(Mandatory)][string]$Scratch
)
$ErrorActionPreference = 'Stop'
$validator = Join-Path $PSScriptRoot 'reporting-release.ps1'
. (Join-Path $PSScriptRoot 'reporting-qualification-common.ps1')

function Read-Json([string]$path) {
    ConvertFrom-Json -InputObject ([IO.File]::ReadAllText($path)) -AsHashtable
}

function Write-Json([string]$path, $value) {
    [IO.File]::WriteAllText($path, (($value | ConvertTo-Json -Depth 15) + "`n"))
}

function Confirm-Rejection([string]$diagnostic, [scriptblock]$change) {
    $fixture = Join-Path $Scratch ($diagnostic + '-' + [guid]::NewGuid().ToString('N'))
    Copy-Item -LiteralPath $Catalog -Destination $fixture -Recurse
    $index = Join-Path $fixture 'index.json'
    $data = Read-Json $index
    $folder = Join-Path $fixture $data.current
    $receiptFile = Join-Path $folder 'receipt.json'
    $receipt = Read-Json $receiptFile
    $nativeFile = Join-Path $folder 'native.json'
    $native = Read-Json $nativeFile
    $qualificationFile = Join-Path $folder 'qualification.json'
    $qualification = if ($receipt.schema -eq 2) { Read-Json $qualificationFile }
    & $change
    Write-Json $nativeFile $native
    $receipt.nativeSha256 = (Get-FileHash -LiteralPath $nativeFile).Hash.ToLowerInvariant()
    if ($qualification) {
        Write-Json $qualificationFile $qualification
        $receipt.qualificationSha256 = Get-QualificationHash $qualificationFile
    }
    Write-Json $receiptFile $receipt
    $data.releases | Where-Object version -CEQ $receipt.version | ForEach-Object {
        $_.receiptSha256 = (Get-FileHash -LiteralPath $receiptFile).Hash.ToLowerInvariant()
    }
    Write-Json $index $data
    try {
        & $validator -Repository $Repository -Catalog $fixture
    } catch {
        if (-not $_.Exception.Message.Contains($diagnostic, [StringComparison]::Ordinal)) { throw }
        "Rejected $diagnostic"
        return
    }
    throw "Accepted an invalid dossier: $diagnostic"
}

[IO.Directory]::CreateDirectory($Scratch) | Out-Null
$relocated = Join-Path $Scratch ('relocated-' + [guid]::NewGuid().ToString('N'))
Copy-Item -LiteralPath $Catalog -Destination $relocated -Recurse
& $validator -Repository $Repository -Catalog $relocated
Confirm-Rejection 'RELEASE-SOURCE-TREE' { $receipt.source.moduleTree = '0' * 40 }
Confirm-Rejection 'RELEASE-JAR' {
    $jar = Join-Path $folder ('atf-reporting-' + $receipt.version + '.jar')
    $bytes = [IO.File]::ReadAllBytes($jar)
    $bytes[-1] = $bytes[-1] -bxor 1
    [IO.File]::WriteAllBytes($jar, $bytes)
}
Confirm-Rejection 'RELEASE-REPRODUCIBILITY' { $receipt.build.repeatedJarSha256 = '0' * 64 }
Confirm-Rejection 'RELEASE-RUN-IDENTITY' { $native.runs[1].runId = [guid]::NewGuid().ToString() }
Confirm-Rejection 'RELEASE-CASE-COUNT' { $native.runs[0].suites[0].tests++ }
Confirm-Rejection 'RELEASE-DUPLICATE-CASE' {
    $suite = $native.runs[0].suites[0]
    $suite.cases += $suite.cases[0]
    $suite.tests++
}
Confirm-Rejection 'RELEASE-LINK' {
    $readme = Join-Path $folder 'README.md'
    $body = [IO.File]::ReadAllText($readme).Replace('](native.json)', '](native-missing.json)')
    [IO.File]::WriteAllText($readme, $body)
}
Confirm-Rejection 'RELEASE-STALE-CURRENT' { $data.current = '1.0.0-j1' }

$current = (Read-Json (Join-Path $Catalog 'index.json')).current
if ((Read-Json (Join-Path $Catalog "$current/receipt.json")).schema -eq 2) {
    Confirm-Rejection 'RELEASE-LINK' {
        $readme = Join-Path $folder 'README.md'
        $body = [IO.File]::ReadAllText($readme).Replace('][reporting-source]', '][missing-source]')
        [IO.File]::WriteAllText($readme, $body)
    }
    Confirm-Rejection 'RELEASE-RUNS' {
        $receipt.runs = @($receipt.runs | Where-Object route -CNE 'physical-microsoft')
        $native.runs = @($native.runs | Where-Object route -CNE 'physical-microsoft')
    }
    Confirm-Rejection 'RELEASE-TOOLCHAIN' { $native.runs[3].java.vendor = 'Eclipse Adoptium' }
    Confirm-Rejection 'RELEASE-TOOLCHAIN-BINDING' { $native.runs[1].java.modulesSha256 = '0' * 64 }
    Confirm-Rejection 'RELEASE-BUILD-BYTES' { $qualification.builds[1].pomSha256 = '0' * 64 }
    Confirm-Rejection 'RELEASE-API-REPLAY' { $qualification.compatibility.retainedSymbols-- }
    Confirm-Rejection 'RELEASE-CLASSPATH-PACKAGE' {
        $run = $native.runs[3]
        $original = $run.suites[0].classpathSha256
        $entries = $run.classpaths[$original]
        ($entries | Where-Object name -CLike 'atf-reporting-*.jar').sha256 = '0' * 64
        $replacement = Get-QualificationClasspathHash $entries
        $run.classpaths.Remove($original)
        $run.classpaths[$replacement] = $entries
        $run.suites | ForEach-Object { $_.classpathSha256 = $replacement }
    }
}
