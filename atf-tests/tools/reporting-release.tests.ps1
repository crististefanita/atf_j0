param(
    [string]$Repository = (Join-Path $PSScriptRoot '../..'),
    [string]$Catalog = (Join-Path $Repository 'release/reporting'),
    [Parameter(Mandatory)][string]$Scratch
)
$ErrorActionPreference = 'Stop'
$validator = Join-Path $PSScriptRoot 'reporting-release.ps1'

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
    & $change
    Write-Json $nativeFile $native
    $receipt.nativeSha256 = (Get-FileHash -LiteralPath $nativeFile).Hash.ToLowerInvariant()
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
& $validator -Repository $Repository -Catalog $Catalog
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
