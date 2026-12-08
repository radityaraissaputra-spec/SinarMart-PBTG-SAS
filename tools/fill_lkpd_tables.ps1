$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx'
$backup = Join-Path $env:TEMP 'LKPD_TERISI_BACKUP.docx'
Copy-Item $docx $backup -Force

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

function Isi($table, $row, $col, $text) {
    try { $table.Cell($row, $col).Range.Text = $text } catch { Write-Host "Gagal isi R$row C$col" -ForegroundColor Yellow }
}

try {
    $doc = $word.Documents.Open($docx, $false, $false)

    # Tabel 9 - rancangan kelas
    $t = $doc.Tables.Item(9)
    $kelas = @(
        @('DetailTransaksi','barang, jumlah, hargaSatuan, hargaBeli','subtotal(), labaKotor(), getNama(), getKode()','Komposisi ke Barang; snapshot harga saat transaksi'),
        @('Transaksi','nomor, idempotencyKey, waktu, kasir, shiftId, detail, lunas, pembayaran, statusKirim, strukDicetak','tambahBarang(), ubahJumlah(), hapusBarang(), lunasi(), hitungSubtotal(), hitungDiskon(), hitungTotal(), hitungKembalian()','Komposisi DetailTransaksi; memakai Pembayaran; memeriksa/mengurangi stok Barang'),
        @('Pembayaran','nominal','validasi(), hitungKembalian(), getMetode(), buat()','Abstract class; superclass Tunai dan NonTunai'),
        @('Tunai','nominal','validasi(), hitungKembalian()','Turunan Pembayaran'),
        @('NonTunai','metode, nominal','validasi(), hitungKembalian() = 0','Turunan Pembayaran (QRIS/transfer)'),
        @('Shift','id, kasir, modalAwal, waktuBuka, waktuTutup, uangFisik, penjualanTunai, expectedCash, selisih, tertutup','buka(), tutup(), getExpectedCash(), getSelisih()','Menampung transaksi satu shift'),
        @('Struk','transaksi','render(), simpan()','Dibuat dari Transaksi'),
        @('AntreanKirim','daftar transaksi','daftarMenunggu(), kirimSemua()','Berkomunikasi dengan LayananServer'),
        @('LayananServer','catatan, kunciDiterima','terima(), sudahDiterima(), jumlahTransaksi()','Menerima Transaksi dan menyimpan idempotency key'),
        @('Pemasok','id, nama, kontak','-','Dipakai Penerimaan'),
        @('Penerimaan','id, noFaktur, pemasok, tanggal, statusBayar, jatuhTempo, detail, status, dibuatOleh, diverifikasiOleh','verifikasi(), totalFaktur(), totalBaik(), totalRusak()','Komposisi DetailPenerimaan; stok bertambah setelah disetujui pemilik'),
        @('DetailPenerimaan','barang, jumlahFaktur, jumlahBaik, jumlahRusak, catatan','getJumlahBaik(), getJumlahRusak()','Komposisi ke Barang'),
        @('Retur','nomor RTR-yyyymmdd-nnnn, nomorTransaksi, barang, jumlah, nilai, layakJual, tindakan, status, diajukanOleh, disetujuiOleh','verifikasi()','Diajukan kasir; disetujui pemilik'),
        @('JejakPerubahan','waktu, pengguna, tabel, aksi, nilaiLama, nilaiBaru, alasan','-','Audit trail yang dicatat AplikasiKasir')
    )
    while ($t.Rows.Count -lt ($kelas.Count + 2)) { $t.Rows.Add() | Out-Null }
    for ($i = 0; $i -lt $kelas.Count; $i++) {
        $r = $i + 3
        Isi $t $r 1 $kelas[$i][0]
        Isi $t $r 2 $kelas[$i][1]
        Isi $t $r 3 $kelas[$i][2]
        Isi $t $r 4 $kelas[$i][3]
    }

    # Tabel 10 - interaksi
    $t = $doc.Tables.Item(10)
    Isi $t 3 2 'Transaksi.lunasi()'
    Isi $t 3 3 'Pembayaran.validasi(Transaksi) -> Tunai/NonTunai.validasi()'
    Isi $t 4 2 'new Struk(transaksi).render()'
    Isi $t 4 3 'Transaksi.getDetail(), hitungSubtotal/Diskon/Total, getPembayaran()'
    Isi $t 5 2 'AntreanKirim.kirimSemua()'
    Isi $t 5 3 'LayananServer.terima(), Transaksi.tandaiTerkirim()'

    # Tabel 15 - kasus perhitungan
    $t = $doc.Tables.Item(15)
    $kasus = @(
        @('100.000','0','100.000','100.000','0'),
        @('99.000','0','99.000','100.000','1.000'),
        @('150.000','7.500','142.500','150.000','7.500')
    )
    for ($i = 0; $i -lt $kasus.Count; $i++) {
        $r = $i + 3
        for ($c = 0; $c -lt 5; $c++) { Isi $t $r ($c + 2) $kasus[$i][$c] }
    }

    # Tabel 41 - pembuktian Bukti 1-2
    $t = $doc.Tables.Item(41)
    Isi $t 2 3 'Transaksi tersimpan lokal, status Menunggu kirim, server sudah menerima satu catatan.'
    Isi $t 2 4 'Sesuai. Riwayat lokal 1 transaksi Menunggu kirim; data server 1.'
    Isi $t 3 3 'Status lokal berubah Terkirim; server tidak menambah transaksi.'
    Isi $t 3 4 'Sesuai. Server mengembalikan DUPLIKAT; jumlah data server tetap 1.'
    Isi $t 4 3 'Satu transaksi di riwayat lokal dan satu catatan di server.'
    Isi $t 4 4 'Sesuai. Hanya TRX-20261203-0001 dengan satu idempotency key.'

    # Tabel 44 - hasil uji skenario
    $t = $doc.Tables.Item(44)
    $skenario = @(
        @('2','Belanja tepat Rp100.000','Diskon Rp0; total Rp100.000','Lulus','Gambar 10'),
        @('3','Stok tidak cukup','Transaksi ditolak dengan pesan stok tersedia','Lulus','Gambar 19'),
        @('4','Nominal tunai kurang','Pembayaran ditolak; selisih ditampilkan','Lulus','Gambar 14'),
        @('5','Buka shift kedua oleh kasir yang sama','Ditolak sampai shift pertama ditutup','Lulus','Gambar 20'),
        @('6','Ubah/hapus transaksi lunas','Ditolak; transaksi terkunci','Lulus','Gambar 21'),
        @('7','Nomor transaksi berurutan','TRX-20261203-0001 lalu -0002','Lulus','Gambar 13'),
        @('8','Transaksi saat offline disimpan dan antre','Status Menunggu kirim; antrean bertambah','Lulus','Gambar 06'),
        @('9','Kirim ulang saat online tidak menggandakan transaksi','Status Terkirim; server tetap satu catatan','Lulus','Gambar 12'),
        @('10','Respons server hilang lalu kirim ulang','Klien Menunggu; kirim ulang diabaikan sebagai duplikat','Lulus','Gambar 11'),
        @('11','Tutup shift dan selisih kas','Expected 313.050; fisik 308.050; selisih -5.000; rekap terkunci','Lulus','Gambar 15-16'),
        @('12','Retur maksimal 2 hari dan persetujuan pemilik','Retur hanya disetujui pemilik; transaksi lama ditolak','Lulus','Gambar 23; unit test 14, 17'),
        @('13','Penerimaan barang dari pemasok','Stok belum berubah saat menunggu; bertambah hanya setelah pemilik menyetujui barang baik','Lulus','Gambar 22; unit test 16'),
        @('14','Jejak perubahan dan keselarasan data','Setiap aksi penting tercatat; akun dan kode barang sama dengan basis data','Lulus','Unit test 15, 18'),
        @('15','Kelola pemasok','Tambah, ubah, dan hapus pemasok hanya untuk pemilik/admin gudang; ID ganda ditolak','Lulus','Gambar 24; unit test 20'),
        @('16','Klarifikasi selisih kas','Pemilik mencatat klarifikasi shift yang sudah ditutup; kasir tidak boleh','Lulus','Unit test 21')
    )
    while ($t.Rows.Count -lt ($skenario.Count + 2)) { $t.Rows.Add() | Out-Null }
    for ($i = 0; $i -lt $skenario.Count; $i++) {
        $r = $i + 3
        Isi $t $r 1 $skenario[$i][0]
        for ($c = 1; $c -lt $skenario[$i].Count; $c++) { Isi $t $r ($c + 1) $skenario[$i][$c] }
    }
    Isi $t 2 4 'Lulus'
    Isi $t 2 5 'Gambar 03-05'

    # Tabel 45 - unit test (6 baris awal + 8 baris tambahan)
    $t = $doc.Tables.Item(45)
    $unit = @(
        @('1','Diskon 5% di atas Rp100.000','Subtotal 119.000, diskon 5.950, total 113.050','Lulus'),
        @('2','Tepat Rp100.000 tidak mendapat diskon','Batas diskon','Lulus'),
        @('3','Stok tidak cukup ditolak','Validasi stok','Lulus'),
        @('4','Pembayaran tunai kurang ditolak','Validasi nominal','Lulus'),
        @('5','Kembalian dihitung benar','Kembalian tunai','Lulus'),
        @('6','Idempotency key mencegah transaksi ganda','Pengiriman dua kali','Lulus'),
        @('7','Respons server hilang lalu kirim ulang','Kasus respons hilang','Lulus'),
        @('8','Nomor transaksi berurutan TRX-yyyymmdd-nnnn','Format dan urutan nomor','Lulus'),
        @('9','Shift kedua kasir yang sama ditolak','Shift tunggal','Lulus'),
        @('10','Transaksi lunas tidak dapat diubah','Immutability','Lulus'),
        @('11','Harga jual di bawah harga beli ditolak','Aturan harga','Lulus'),
        @('12','Transaksi offline tersimpan lokal lalu terkirim','Offline-to-online','Lulus'),
        @('13','Penyimpanan JSON dapat dibaca ulang','Persistensi','Lulus'),
        @('14','Retur hanya boleh disetujui pemilik','Hak akses retur','Lulus'),
        @('15','Akun dan kode barang selaras basis data','Akun pemilik/rina/admin_gudang, password uji12345, barang B001-B005','Lulus'),
        @('16','Penerimaan menunggu verifikasi dan stok baru bertambah setelah disetujui','Alur P2 dan hak verifikasi pemilik','Lulus'),
        @('17','Retur berstatus menunggu lalu disetujui pemilik','Alur P5 dan pengembalian stok','Lulus'),
        @('18','Jejak perubahan tercatat untuk setiap aksi penting','Audit trail dan persistensi','Lulus'),
        @('19','Nomor retur memakai format RTR-yyyymmdd-nnnn','Format nomor retur','Lulus'),
        @('20','Kelola pemasok hanya untuk pemilik dan admin gudang','Hak akses CRUD dan ID unik','Lulus'),
        @('21','Klarifikasi selisih kas hanya boleh dicatat pemilik','Hak akses dan audit klarifikasi shift','Lulus'),
        @('22','Laporan memuat total diskon dan retur','Statistik laporan sesuai transaksi','Lulus')
    )
    while ($t.Rows.Count -lt ($unit.Count + 1)) { $t.Rows.Add() | Out-Null }
    for ($i = 0; $i -lt $unit.Count; $i++) {
        $r = $i + 2
        for ($c = 0; $c -lt 4; $c++) { Isi $t $r ($c + 1) $unit[$i][$c] }
    }

    # Tabel 47 - kesiapan presentasi
    $t = $doc.Tables.Item(47)
    for ($r = 2; $r -le 5; $r++) { Isi $t $r 2 'Ya' }

    # Tabel 49 - ceklis pengumpulan
    $t = $doc.Tables.Item(49)
    Isi $t 2 2 'Belum'
    Isi $t 3 2 'Sebagian'
    Isi $t 4 2 'Ya'
    Isi $t 5 2 'Belum'

    # Tabel 48 - kesimpulan
    $t = $doc.Tables.Item(48)
    $kesimpulan = "Aplikasi kasir SinarMart POS sudah berfungsi untuk alur utama: login, buka shift, pencarian barang, keranjang, perubahan jumlah, pembayaran tunai/QRIS/transfer, kembalian, struk, riwayat, sinkronisasi offline-to-online, tutup shift, pengelolaan barang, kelola pemasok, penerimaan dari pemasok, retur pelanggan, jejak perubahan, dan laporan. Aturan bisnis utama diuji melalui 22 unit test dan skenario GUI." + "`r" +
        "Kendala yang dihadapi antara lain penyesuaian ukuran komponen Swing agar tetap rapi pada layar 1366x768 serta memastikan dialog kesalahan menampilkan pesan panjang tanpa terpotong. Keduanya diselesaikan dengan layout responsif, pembungkusan teks pada dialog, dan pengujian tangkapan layar." + "`r" +
        "Perubahan kasus yang disiapkan: jika aturan diskon diubah, cukup mengubah BATAS_DISKON dan PERSEN_DISKON di kelas Transaksi tanpa menyentuh GUI. Jika metode pembayaran ditambah, cukup membuat turunan Pembayaran baru dan menambahkan pilihan pada dialog. Dampaknya terbatas pada model dan satu titik pemetaan metode."
    Isi $t 1 1 $kesimpulan

    # Tabel 8 - catatan repositori (placeholder GitHub)
    $t = $doc.Tables.Item(8)
    Isi $t 1 1 'Repositori Git lokal memuat commit cb3e248 (aplikasi), 5ec404a (LKPD), dan 74d0ae5 (penyelarasan PBO/basis data). Tempel tangkapan layar halaman GitHub setelah repositori diunggah melalui akun peserta.'

    $doc.Save()
    $pages = $doc.ComputeStatistics(2)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "TABEL LKPD SELESAI. Halaman: $pages" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
