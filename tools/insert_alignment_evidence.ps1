$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx'
$pdf = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.pdf'
$imgDir = 'C:\Users\Pongo\SinarMartPOS\docs'

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

try {
    $doc = $word.Documents.Open($docx, $false, $false)

    $sel = $word.Selection
    $sel.EndKey(6) | Out-Null
    $sel.TypeParagraph()
    $sel.Style = $doc.Styles.Item(-2) # Heading 1
    $sel.TypeText('Lampiran - Bukti Penerimaan dan Retur')
    $sel.TypeParagraph()
    $sel.Style = $doc.Styles.Item(-1) # Normal
    $sel.TypeText('Penerimaan dicatat admin gudang dan menunggu verifikasi pemilik. Retur diajukan kasir, lalu pemilik menyetujui atau menolak. Stok hanya kembali bila barang layak jual.')
    $sel.TypeParagraph()

    foreach ($item in @(
        @('22-penerimaan.png', 'Gambar 22. Penerimaan FKT-20261205-001 menunggu verifikasi pemilik.'),
        @('23-retur.png', 'Gambar 23. Retur pelanggan berstatus Menunggu dengan tindakan uang kembali.')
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
    Write-Host "LAMPIRAN DITAMBAHKAN. Halaman: $pages; gambar inline: $shapes" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
