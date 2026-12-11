# 一次性构建 legacy 平台（1.8.9 / 1.7.10）。
# 这两个版本的工具链和主工程不同：
#   1.8.9  -> ForgeGradle 2.1 + Gradle 4.10.3 + JDK 8
#   1.7.10 -> ForgeGradle 1.2 + Gradle 2.14   + JDK 8
# 主工程（1.20.1 / 1.21.11 / fabric / 26.3）继续用根目录 gradlew（Gradle 8.12 + JDK 21）。

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$java8 = 'F:\ideaproject\java\zul8'
$gradle214 = 'F:\ideaproject\gradle-2.14\bin\gradle.bat'

if (-not (Test-Path $java8)) { throw "JDK 8 not found: $java8" }
if (-not (Test-Path $gradle214)) { throw "Gradle 2.14 not found: $gradle214" }

function Build-Legacy([string]$module, [string]$gradleCmd) {
    Write-Host "=== building $module ===" -ForegroundColor Cyan
    Push-Location (Join-Path $root "platforms/$module")
    try {
        $env:JAVA_HOME = $java8
        & $gradleCmd build --console=plain
        if ($LASTEXITCODE -ne 0) { throw "$module build failed (exit $LASTEXITCODE)" }
    } finally {
        Pop-Location
    }
}

Build-Legacy 'forge-1.8.9' (Join-Path $root 'platforms/forge-1.8.9/gradlew.bat')
Build-Legacy 'forge-1.7.10' $gradle214

Write-Host ''
Write-Host 'jars:' -ForegroundColor Green
Get-ChildItem (Join-Path $root 'platforms/forge-1.8.9/build/libs/*.jar'), `
              (Join-Path $root 'platforms/forge-1.7.10/build/libs/*.jar') |
    Where-Object { $_.Name -notlike '*sources*' } |
    ForEach-Object { '  ' + $_.FullName }
