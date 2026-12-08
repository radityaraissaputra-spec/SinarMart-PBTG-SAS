$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.docx'
$pdf = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.pdf'
$imgDir = 'C:\Users\Pongo\SinarMartPOS\docs'

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

function Isi($table, $row, $col, $text) {
    try { $table.Cell($row, $col).Range.Text = $text } catch { Write-Host "Gagal isi R$row C$col" -ForegroundColor Yellow }
}

try {
    $doc = $word.Documents.Open($docx, $false, $false)

    # Tabel 8 - skenario
    $t = $doc.Tables.Item(8)
    $skenario = @(
        @('15', 'Kelola pemasok', 'Tambah, ubah, dan hapus pemasok hanya untuk pemilik/admin gudang; ID ganda ditolak', 'Lulus', 'Gambar 28; unit test 20'),
        @('16', 'Klarifikasi selisih kas', 'Pemilik mencatat klarifikasi shift yang sudah ditutup; kasir tidak boleh', 'Lulus', 'Unit test 21')
    )
    while ($t.Rows.Count -lt ($skenario.Count + 15)) { $t.Rows.Add() | Out-Null }
    for ($i = 0; $i -lt $skenario.Count; $i++) {
        $r = $i + 16
        for ($c = 0; $c -lt 5; $c++) { Isi $t $r ($c + 1) $skenario[$i][$c] }
    }

    # Tabel 9 - unit test
    $t = $doc.Tables.Item(9)
    $unit = @(
        @('20', 'Kelola pemasok hanya untuk pemilik dan admin gudang', 'Hak akses CRUD dan ID unik', 'Lulus'),
        @('21', 'Klarifikasi selisih kas hanya boleh dicatat pemilik', 'Hak akses dan audit klarifikasi shift', 'Lulus')
    )
    while ($t.Rows.Count -lt ($unit.Count + 20)) { $t.Rows.Add() | Out-Null }
    for ($i = 0; $i -lt $unit.Count; $i++) {
        $r = $i + 21
        for ($c = 0; $c -lt 4; $c++) { Isi $t $r ($c + 1) $unit[$i][$c] }
    }

    # Perbarui kalimat jumlah unit test bila ada.
    $find = $word.Selection.Find
    $find.ClearFormatting()
    $find.Text = '19 unit test'
    $find.Forward = $true
    $find.Wrap = 1
    $find.MatchCase = $false
    $find.Replacement.Text = '21 unit test'
    $find.Execute([ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, [ref]$null, 2) | Out-Null

    # Lampiran bukti baru.
    $sel = $word.Selection
    $sel.EndKey(6) | Out-Null
    $sel.TypeParagraph()
    $sel.Style = $doc.Styles.Item(-2)
    $sel.TypeText('Lampiran - Bukti Kelola Pemasok dan Jejak Perubahan')
    $sel.TypeParagraph()
    $sel.Style = $doc.Styles.Item(-1)
    $sel.TypeText('Pemilik dan admin gudang mengelola pemasok. Setiap aksi penting tercatat pada jejak perubahan dan dapat dicari atau difilter per tabel.')
    $sel.TypeParagraph()

    foreach ($item in @(
        @('24-pemasok.png', 'Gambar 28. Halaman Kelola Pemasok: tambah, ubah, dan hapus data pemasok.'),
        @('25-jejak-perubahan.png', 'Gambar 29. Jejak Perubahan dengan pencarian dan filter tabel audit.')
    )) {
        $path = Join-Path $imgDir $item[0]
        $shape = $sel.InlineShapes.AddPicture($path, $false, $true)
        $shape.LockAspectRatio = -1
        $targetW = [Math]::Min(430.0, $shape.Width)
        if (($shape.Height / $shape.Width) * $targetW -gt 520.0) {
            $targetW = 520.0 * ($shape.Width / $shape.Height)
        }
        $shape.Width = $targetW
        $sel.TypeParagraph()
        $sel.Font.Size = 9
        $sel.Font.Italic = $true
        $sel.TypeText($item[1])
        $sel.Font.Italic = $false
        $sel.Font.Size = 11
        $sel.TypeParagraph()
    }

    $doc.Save()
    $pages = $doc.ComputeStatistics(2)
    $shapes = $doc.InlineShapes.Count
    $doc.ExportAsFixedFormat($pdf, 17)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "LKPD PROYEK DIPERBARUI. Halaman: $pages; gambar inline: $shapes" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
