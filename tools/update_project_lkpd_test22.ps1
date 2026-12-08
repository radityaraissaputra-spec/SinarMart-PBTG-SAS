$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.docx'
$pdf = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.pdf'

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

function Isi($table, $row, $col, $text) {
    try { $table.Cell($row, $col).Range.Text = $text } catch { Write-Host "Gagal isi R$row C$col" -ForegroundColor Yellow }
}

try {
    $doc = $word.Documents.Open($docx, $false, $false)

    $t = $doc.Tables.Item(9)
    while ($t.Rows.Count -lt 23) { $t.Rows.Add() | Out-Null }
    $row = @('22', 'Laporan memuat total diskon dan retur', 'Statistik laporan sesuai transaksi', 'Lulus')
    for ($c = 0; $c -lt 4; $c++) { Isi $t 23 ($c + 1) $row[$c] }

    $find = $word.Selection.Find
    $find.ClearFormatting()
    $find.Text = '21 unit test'
    $find.Forward = $true
    $find.Wrap = 1
    $find.MatchCase = $false
    $find.Replacement.Text = '22 unit test'
    $find.Execute([ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, 2) | Out-Null

    $doc.Save()
    $pages = $doc.ComputeStatistics(2)
    $doc.ExportAsFixedFormat($pdf, 17)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "LKPD PROYEK: unit test 22 ditambahkan. Halaman: $pages" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
