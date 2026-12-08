$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

Write-Host "== Menjalankan unit test ==" -ForegroundColor Cyan
New-Item -ItemType Directory -Force -Path build\test-classes | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src\main\java,src\test\java | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d build\test-classes $files
if ($LASTEXITCODE -ne 0) { throw "Kompilasi test gagal." }
java -cp build\test-classes com.sinarmart.TestRunner
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
