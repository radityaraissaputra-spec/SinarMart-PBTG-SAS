$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location (Split-Path -Parent $root)
Add-Type -AssemblyName System.Drawing

function Simpan-TeksGambar {
    param([string]$Teks, [string]$Path, [int]$Lebar, [int]$Tinggi,
          [single]$UkuranFont, [string]$Latar, [string]$Warna, [string]$Judul)
    $bmp = New-Object System.Drawing.Bitmap($Lebar, $Tinggi)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.ColorTranslator]::FromHtml($Latar))
    $bar = New-Object System.Drawing.SolidBrush([System.Drawing.ColorTranslator]::FromHtml('#1E293B'))
    $g.FillRectangle($bar, 0, 0, $Lebar, 34)
    $fontJudul = New-Object System.Drawing.Font('Segoe UI', 11, [System.Drawing.FontStyle]::Bold)
    $putih = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
    $g.DrawString($Judul, $fontJudul, $putih, 14, 8)
    $font = New-Object System.Drawing.Font('Consolas', $UkuranFont)
    $brush = New-Object System.Drawing.SolidBrush([System.Drawing.ColorTranslator]::FromHtml($Warna))
    $y = 46.0
    foreach ($baris in ($Teks -split "`r?`n")) {
        $g.DrawString($baris, $font, $brush, 16, $y)
        $y += [single]($font.GetHeight($g) + 1)
    }
    $penuh = [IO.Path]::GetFullPath((Join-Path (Get-Location) $Path))
    $bmp.Save($penuh, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose(); $font.Dispose(); $fontJudul.Dispose()
    $brush.Dispose(); $putih.Dispose(); $bar.Dispose()
    Write-Host "  $Path"
}

$hasilTest = (& "$root\..\test.ps1" 2>&1 | Out-String).Trim()
Simpan-TeksGambar -Teks $hasilTest -Path 'docs\17-unit-test.png' -Lebar 1000 -Tinggi 720 `
    -UkuranFont 13 -Latar '#0F172A' -Warna '#E2E8F0' -Judul 'PowerShell - .\test.ps1'

$struk = [IO.File]::ReadAllText((Join-Path (Get-Location) 'docs\contoh-struk.txt'))
Simpan-TeksGambar -Teks $struk -Path 'docs\18-struk-txt.png' -Lebar 760 -Tinggi 660 `
    -UkuranFont 15 -Latar '#FFFFFF' -Warna '#111827' -Judul 'contoh-struk.txt - Notepad'
