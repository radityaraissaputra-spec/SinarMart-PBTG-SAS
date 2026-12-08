$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx'
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

function Isi($table, $row, $col, $text) {
    try { $table.Cell($row, $col).Range.Text = $text } catch { Write-Host "Gagal isi R$row C$col ($text)" -ForegroundColor Yellow }
}

try {
    $doc = $word.Documents.Open($docx, $false, $false)

    # Tabel 44 - perbaikan pergeseran kolom skenario
    $t = $doc.Tables.Item(44)
    $skenario = @(
        @('Belanja tepat Rp100.000', 'Diskon Rp0; total Rp100.000', 'Lulus', 'Gambar 10'),
        @('Stok tidak cukup', 'Transaksi ditolak dengan pesan stok tersedia', 'Lulus', 'Gambar 19'),
        @('Nominal tunai kurang', 'Pembayaran ditolak; selisih ditampilkan', 'Lulus', 'Gambar 14'),
        @('Buka shift kedua oleh kasir yang sama', 'Ditolak sampai shift pertama ditutup', 'Lulus', 'Gambar 20'),
        @('Ubah/hapus transaksi lunas', 'Ditolak; transaksi terkunci', 'Lulus', 'Gambar 21'),
        @('Nomor transaksi berurutan', 'TRX-20261203-0001 lalu -0002', 'Lulus', 'Gambar 13'),
        @('Transaksi saat offline disimpan dan antre', 'Status Menunggu kirim; antrean bertambah', 'Lulus', 'Gambar 06'),
        @('Kirim ulang saat online tidak menggandakan transaksi', 'Status Terkirim; server tetap satu catatan', 'Lulus', 'Gambar 12'),
        @('Respons server hilang lalu kirim ulang', 'Klien Menunggu; kirim ulang diabaikan sebagai duplikat', 'Lulus', 'Gambar 11'),
        @('Tutup shift dan selisih kas', 'Expected 313.050; fisik 308.050; selisih -5.000; rekap terkunci', 'Lulus', 'Gambar 15-16'),
        @('Retur maksimal 2 hari dan persetujuan pemilik', 'Retur hanya disetujui pemilik; transaksi lama ditolak', 'Lulus', 'Unit test 14')
    )
    for ($i = 0; $i -lt $skenario.Count; $i++) {
        $r = $i + 3
        for ($c = 0; $c -lt 4; $c++) { Isi $t $r ($c + 2) $skenario[$i][$c] }
    }

    $doc.Save()
    $pages = $doc.ComputeStatistics(2)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "PERBAIKAN TABEL 44 SELESAI. Halaman: $pages" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
