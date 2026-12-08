$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$jarExe = $null
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\jar.exe"))) {
    $jarExe = Join-Path $env:JAVA_HOME "bin\jar.exe"
} else {
    $kandidat = Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path (Join-Path $_.FullName "bin\jar.exe") } |
        Sort-Object Name -Descending
    if ($kandidat) { $jarExe = Join-Path $kandidat[0].FullName "bin\jar.exe" }
}
if (-not $jarExe) { throw "jar.exe tidak ditemukan. Set JAVA_HOME ke folder JDK." }

Write-Host "== Build SinarMart POS ==" -ForegroundColor Cyan
if (Test-Path build) { Remove-Item -Recurse -Force build }
New-Item -ItemType Directory -Force -Path build\classes | Out-Null

$files = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d build\classes $files
if ($LASTEXITCODE -ne 0) { throw "Kompilasi gagal." }

& $jarExe --create --file SinarMartPOS.jar --main-class com.sinarmart.App -C build\classes .
if ($LASTEXITCODE -ne 0) { throw "Pembuatan JAR gagal." }

Write-Host "Build selesai: SinarMartPOS.jar" -ForegroundColor Green
Write-Host "Jalankan dengan: .\run.ps1"
