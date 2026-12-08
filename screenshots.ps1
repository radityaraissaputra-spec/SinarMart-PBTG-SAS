$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root
& "$root\test.ps1"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp build\test-classes com.sinarmart.DemoScreenshot
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$root\tools\make_text_screenshots.ps1"
