function New-QualificationDirectory([string]$path) {
    if (Test-Path -LiteralPath $path) { throw "Use a fresh qualification directory: $path" }
    [IO.Directory]::CreateDirectory($path) | Out-Null
}

function Get-QualificationHash([string]$path) {
    (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant()
}

function Get-QualificationTextHash([string]$value) {
    [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes($value))).ToLowerInvariant()
}

function Write-QualificationJson([string]$path, $value) {
    $json = ($value | ConvertTo-Json -Depth 20).Replace("`r`n", "`n")
    [IO.File]::WriteAllText($path, $json + "`n")
}

function Get-QualificationJava {
    foreach ($tool in 'java', 'javac') {
        $exe = Join-Path $env:JAVA_HOME "bin/$tool.exe"
        $command = (Get-Command $tool -CommandType Application | Select-Object -First 1).Source
        if ([IO.Path]::GetFullPath($command) -ne [IO.Path]::GetFullPath($exe)) {
            throw "$tool on PATH differs from JAVA_HOME."
        }
    }
    $properties = (& java '-XshowSettings:properties' '-version' 2>&1 | Out-String)
    $values = @{}
    foreach ($line in ($properties -split '\r?\n')) {
        if ($line -match '^\s+(?<key>[a-zA-Z.]+)\s+=\s+(?<value>.+)$') { $values[$Matches.key] = $Matches.value.Trim() }
    }
    [ordered]@{
        feature = $values['java.specification.version']; vendor = $values['java.vendor']
        runtime = $values['java.runtime.version']; vendorVersion = $values['java.vendor.version']
        os = $values['os.name']; architecture = $values['os.arch']
        javaSha256 = Get-QualificationHash (Join-Path $env:JAVA_HOME 'bin/java.exe')
        javacSha256 = Get-QualificationHash (Join-Path $env:JAVA_HOME 'bin/javac.exe')
        modulesSha256 = Get-QualificationHash (Join-Path $env:JAVA_HOME 'lib/modules')
    }
}

function Read-QualificationRun(
    [string]$route, [string]$source, [string]$runId, [string]$packageHash, $java,
    [string]$log, [IO.FileInfo[]]$reports, [string]$installedJar
) {
    if (!$reports -or !(Select-String -Quiet -LiteralPath $log -Pattern 'BUILD SUCCESS')) {
        throw "The native run $route did not complete."
    }
    $classpaths = [ordered]@{}
    $suites = foreach ($file in ($reports | Sort-Object Name)) {
        $reader = [Xml.XmlReader]::Create($file.FullName, [Xml.XmlReaderSettings]::new())
        $document = [xml]::new()
        try { $document.Load($reader) } finally { $reader.Dispose() }
        $suite = $document.testsuite
        $stamps = @{}
        foreach ($property in $suite.properties.property) { $stamps[$property.name] = $property.value }
        $expected = @{
            'atf.evidence.source' = $source; 'atf.evidence.runId' = $runId
            'atf.evidence.packageSha256' = $packageHash; 'java.vendor' = $java.vendor
            'java.specification.version' = $java.feature; 'java.runtime.version' = $java.runtime
            'os.name' = $java.os; 'os.arch' = $java.architecture
        }
        foreach ($field in $expected.Keys) {
            if ($stamps[$field] -cne $expected[$field]) { throw "Unbound $field in $route/$($suite.name)" }
        }
        $classpath = $stamps['surefire.test.class.path'].TrimEnd([IO.Path]::PathSeparator).Split([IO.Path]::PathSeparator)
        $jars = @($classpath | Where-Object { [IO.Path]::GetExtension($_) -ieq '.jar' })
        if ($installedJar) {
            $reporting = @($jars | Where-Object { (Split-Path $_ -Leaf) -like 'atf-reporting-*.jar' })
            if ($reporting.Count -ne 1 -or [IO.Path]::GetFullPath($reporting[0]) -ne [IO.Path]::GetFullPath($installedJar) -or
                (Get-QualificationHash $reporting[0]) -cne $packageHash -or
                @($classpath | Where-Object { $_ -match '[/\\]atf-reporting[/\\]target[/\\]' }).Count) {
                throw "Expected the physical Reporting JAR on the classpath in $route/$($suite.name)."
            }
        }
        $entries = @(foreach ($jar in $jars) {
            [ordered]@{ name = Split-Path $jar -Leaf; sha256 = Get-QualificationHash $jar }
        })
        $classpathHash = Get-QualificationClasspathHash $entries
        $classpaths[$classpathHash] = $entries
        $cases = @($suite.SelectNodes('testcase') | ForEach-Object {
            if ($_.SelectSingleNode('failure|error|skipped')) { throw "Unqualified case in $route/$($suite.name)" }
            [ordered]@{ class = $_.classname; name = $_.name }
        })
        if ([int]$suite.failures -or [int]$suite.errors -or [int]$suite.skipped -or
            !$cases.Count -or $cases.Count -ne [int]$suite.tests) { throw "Unqualified suite in $route/$($suite.name)" }
        [ordered]@{
            class = $suite.name; tests = $cases.Count; originalSha256 = Get-QualificationHash $file.FullName
            classpathSha256 = $classpathHash; cases = $cases
        }
    }
    [ordered]@{
        route = $route; source = $source; runId = $runId; packageSha256 = $packageHash; exitCode = 0
        tests = [int]($suites | ForEach-Object { $_.tests } | Measure-Object -Sum).Sum
        launchSha256 = Get-QualificationHash $log; java = $java; classpaths = $classpaths; suites = @($suites)
    }
}

function Get-QualificationClasspathHash($entries) {
    Get-QualificationTextHash (($entries | ForEach-Object { "$($_.sha256) $($_.name)" }) -join "`n")
}
