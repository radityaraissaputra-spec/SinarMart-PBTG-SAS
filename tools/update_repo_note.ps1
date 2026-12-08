$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx'
$pdf = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.pdf'
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
    $doc = $word.Documents.Open($docx, $false, $false)
    $t = $doc.Tables.Item(8)
    $t.Cell(1, 1).Range.Text = 'Repositori Git lokal memuat commit cb3e248 (aplikasi), 5ec404a (LKPD), 74d0ae5 (penyelarasan PBO/basis data), dan 871b4cc (kelola pemasok, jejak perubahan, klarifikasi shift). Tempel tangkapan layar halaman GitHub setelah repositori diunggah melalui akun peserta.'
    $doc.Save()
    $pages = $doc.ComputeStatistics(2)
    $doc.ExportAsFixedFormat($pdf, 17)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "Catatan repositori diperbarui. Halaman: $pages" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
