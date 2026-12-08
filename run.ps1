$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root
if (-not (Test-Path "SinarMartPOS.jar")) {
    & "$root\build.ps1"
}
java -jar SinarMartPOS.jar
