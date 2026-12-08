# SinarMart POS

Aplikasi kasir desktop (Point of Sale) untuk **Toko Sinar Mart** menggunakan **Java 21 + Java Swing**.
Proyek ini dibuat untuk SAS Ganjil 2026–2027 mata pelajaran Pemrograman Berbasis Teks dan Grafis, kelas XI RPL.

![Dashboard](docs/02-dashboard.png)

## Ringkasan

- Transaksi tunai, QRIS, dan transfer bank.
- Diskon 5% otomatis hanya untuk subtotal **lebih dari** Rp100.000.
- Validasi stok, nominal pembayaran, shift tunggal, dan transaksi lunas yang terkunci.
- Nomor transaksi otomatis `TRX-yyyymmdd-nnnn`.
- Struk pratinjau, cetak, dan simpan `.txt`.
- Penyimpanan lokal JSON.
- Simulasi koneksi online/offline.
- Antrean kirim ulang dengan **idempotency key** sehingga server tidak mencatat transaksi ganda.
- Riwayat lokal dengan status `Menunggu kirim` / `Terkirim`.
- Tutup shift, uang fisik, selisih kas, dan rekap terkunci.
- Pengelolaan barang dan stok untuk admin gudang/pemilik.
- Kelola pemasok (tambah, ubah, hapus) untuk pemilik/admin gudang.
- Penerimaan barang dari pemasok (P2): stok baru bertambah setelah pemilik memverifikasi hasil pemeriksaan.
- Retur pelanggan (P5): kasir mengajukan, pemilik menyetujui/menolak, stok hanya kembali bila layak jual.
- Jejak perubahan (`jejak_perubahan`) mencatat setiap aksi penting beserta pengguna dan alasannya, dapat dicari dan difilter per tabel.
- Tutup shift menampilkan riwayat shift dan pemilik dapat mencatat klarifikasi selisih kas.
- Laporan omzet, laba kotor, diskon, retur, barang terlaris, stok menipis, dan ekspor CSV.
- Data akun, barang, pemasok, dan penerimaan contoh diselaraskan dengan basis data `sinar_mart`.

## Prasyarat

- JDK **21** (sudah diuji dengan Java 21.0.11).
- PowerShell (Windows) untuk skrip build.
- Tidak membutuhkan Maven/Gradle atau koneksi internet: aplikasi hanya memakai pustaka standar JDK.

Cek instalasi:

```powershell
java -version
javac -version
```

## Build dan Menjalankan

Dari folder proyek:

```powershell
.\build.ps1
.\run.ps1
```

File hasil build: `SinarMartPOS.jar`.

Menjalankan langsung:

```powershell
java -jar SinarMartPOS.jar
```

Folder data dibuat otomatis di `data/` saat aplikasi pertama kali dijalankan.

## Akun Demo

Akun demo disamakan dengan seed basis data `sinar_mart`:

| Username | Password | Nama | Hak akses |
|---|---|---|---|
| `rina` | `uji12345` | Rina | Kasir, shift, transaksi, riwayat, ajukan retur |
| `admin_gudang` | `uji12345` | Admin Gudang | Barang, stok, pemasok, catat penerimaan, riwayat |
| `pemilik` | `uji12345` | Pemilik | Semua menu, laporan, verifikasi penerimaan/retur, jejak perubahan, klarifikasi shift |

## Skenario Demo Cepat

1. Login sebagai `rina` dengan password `uji12345`.
2. Buka shift dengan modal awal, misalnya `200000`.
3. Tambahkan `B001` Beras 5 kg 1x, `B002` Minyak 1 L 2x, `B003` Teh Botol 3x.
4. Ringkasan harus menunjukkan:
   - Subtotal `Rp 119.000`
   - Diskon `Rp 5.950`
   - Total `Rp 113.050`
5. Klik **Bayar**, pilih **Tunai**, isi `120000`.
6. Kembalian harus `Rp 6.950`. Struk dapat dipratinjau dan disimpan `.txt`.
7. Untuk skenario offline: klik **Simulasikan Offline** sebelum membayar. Transaksi tetap tersimpan lokal dan berstatus **Menunggu kirim**.
8. Klik **Sambungkan Online** untuk mengirim antrean. Status berubah menjadi **Terkirim**.
9. Untuk membuktikan keamanan kirim ulang, centang **Simulasi respons hilang** sebelum sinkronisasi. Server sudah menerima transaksi, tetapi klien masih `Menunggu kirim`. Jalankan sinkronisasi lagi; server mengabaikan kunci yang sama, sehingga jumlah transaksi server tetap satu.
10. Tutup shift melalui menu **Shift & Kas** dan isi uang fisik untuk melihat selisih.
11. Login sebagai `admin_gudang`, buka menu **Penerimaan**, lalu catat faktur baru. Stok belum berubah dan status masih **Menunggu**.
12. Login sebagai `pemilik`, buka **Penerimaan**, lalu setujui faktur tersebut. Stok bertambah hanya sebanyak barang baik.
13. Sebagai `pemilik`, buka **Retur** untuk menyetujui retur yang diajukan kasir. Stok hanya kembali bila barang dinyatakan layak jual.

## Struktur Proyek

```text
SinarMartPOS/
├─ src/main/java/com/sinarmart/
│  ├─ App.java
│  ├─ model/
│  │  ├─ Barang.java
│  │  ├─ DetailTransaksi.java
│  │  ├─ Transaksi.java
│  │  ├─ Pembayaran.java
│  │  ├─ Tunai.java
│  │  ├─ NonTunai.java
│  │  ├─ Shift.java
│  │  ├─ Struk.java
│  │  ├─ AntreanKirim.java
│  │  ├─ LayananServer.java
│  │  ├─ Retur.java
│  │  ├─ TindakanRetur.java
│  │  ├─ StatusVerifikasi.java
│  │  ├─ StatusBayar.java
│  │  ├─ Pemasok.java
│  │  ├─ Penerimaan.java
│  │  ├─ DetailPenerimaan.java
│  │  ├─ JejakPerubahan.java
│  │  ├─ Laporan.java
│  │  └─ Pengguna.java
│  ├─ service/
│  │  ├─ AplikasiKasir.java
│  │  ├─ Penyimpanan.java
│  │  ├─ Json.java
│  │  ├─ Format.java
│  │  └─ DataAwal.java
│  └─ ui/
│     ├─ MainFrame.java
│     ├─ LoginPanel.java
│     ├─ DashboardPanel.java
│     ├─ KasirPanel.java
│     ├─ PaymentDialog.java
│     ├─ StrukDialog.java
│     ├─ RiwayatDialog.java
│     ├─ ShiftPanel.java
│     ├─ TutupShiftDialog.java
│     ├─ BarangPanel.java
│     ├─ BarangDialog.java
│     ├─ LaporanPanel.java
│     ├─ PenerimaanPanel.java
│     ├─ PenerimaanDialog.java
│     ├─ ReturPanel.java
│     ├─ ReturDialog.java
│     ├─ Theme.java
│     └─ Ui.java
├─ src/test/java/com/sinarmart/
│  ├─ TestRunner.java
│  └─ DemoScreenshot.java
├─ data/                  # dibuat saat runtime
├─ docs/                  # screenshot & dokumentasi
├─ build.ps1
├─ run.ps1
├─ test.ps1
└─ screenshots.ps1
```

## Kelas Inti dan Interaksi

| Kelas | Atribut utama | Method penting | Hubungan |
|---|---|---|---|
| `Barang` | kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMinimum, aktif | `cekStok`, `kurangiStok`, `tambahStok`, `ubahHargaJual` | Dipakai `DetailTransaksi` |
| `DetailTransaksi` | barang, jumlah, hargaSatuan snapshot, hargaBeli snapshot | `subtotal`, `labaKotor` | Komposisi ke `Barang` |
| `Transaksi` | nomor, idempotencyKey, waktu, kasir, shiftId, detail, lunas, pembayaran | `tambahBarang`, `lunasi`, `hitungDiskon`, `hitungTotal` | Memeriksa/mengurangi stok `Barang`; memakai `Pembayaran` |
| `Pembayaran` | nominal | `validasi`, `hitungKembalian` | Abstract class |
| `Tunai` | nominal | `validasi` tunai, kembalian | Turunan `Pembayaran` |
| `NonTunai` | metode, nominal | `validasi` QRIS/transfer | Turunan `Pembayaran` |
| `Shift` | id, kasir, modalAwal, waktu, uangFisik, selisih | `tutup` | Menampung transaksi satu shift |
| `Struk` | transaksi | `render`, `simpan` | Dibuat dari `Transaksi` |
| `AntreanKirim` | daftar transaksi menunggu | `kirimSemua` | Memanggil `LayananServer` |
| `LayananServer` | catatan, set idempotency key | `terima` | Menolak duplikat |
| `Retur` | nomor `RTR-yyyymmdd-nnnn`, nomorTransaksi, barang, jumlah, nilai, tindakan, status | `verifikasi` | Diajukan kasir; disetujui pemilik |
| `Pemasok` | id, nama, kontak | - | Dipakai `Penerimaan` |
| `Penerimaan` | noFaktur, pemasok, tanggal, statusBayar, detail, status | `verifikasi` | Berisi `DetailPenerimaan`; stok bertambah setelah disetujui |
| `DetailPenerimaan` | barang, jumlahFaktur, jumlahBaik, jumlahRusak | - | Komposisi ke `Barang` |
| `JejakPerubahan` | waktu, pengguna, tabel, aksi, nilaiLama, nilaiBaru, alasan | - | Dicatat `AplikasiKasir` |
| `AplikasiKasir` | data, pengguna, shift, draft, server | orkestrasi use case | Dipanggil GUI |

Alur penting:

- `Transaksi.tambahBarang()` memeriksa stok dan menambahkan `DetailTransaksi`.
- `Transaksi.lunasi()` memeriksa ulang seluruh stok, memanggil `Pembayaran.validasi()`, lalu `Barang.kurangiStok()`.
- `Pembayaran` memakai polimorfisme: `Tunai` menghitung kembalian, `NonTunai` tidak memberi kembalian.
- `Struk` membaca snapshot transaksi, sehingga harga lama tidak berubah saat harga barang diperbarui.
- `AntreanKirim.kirimSemua()` mengirim ke `LayananServer`; server menyimpan idempotency key satu kali.
- GUI hanya memanggil method `AplikasiKasir`/model, tidak menyimpan logika bisnis utama.

## Aturan Bisnis yang Diterapkan

| Aturan | Implementasi |
|---|---|
| Kode barang unik | Dicek pada `AplikasiKasir.tambahBarangBaru()` |
| Harga jual ≥ harga beli | Validasi `Barang`; harga di bawah harga beli memerlukan persetujuan pemilik |
| Stok tidak cukup ditolak | `Transaksi.tambahBarang()` dan `Transaksi.lunasi()` |
| Diskon 5% hanya jika subtotal > Rp100.000 | `Transaksi.hitungDiskon()`; tepat Rp100.000 tidak diskon |
| Tunai kurang ditolak | `Tunai.validasi()` |
| Kembalian otomatis | `Tunai.hitungKembalian()` |
| Nomor `TRX-yyyymmdd-nnnn` | `AplikasiKasir.nomorTransaksiBerikutnya()` |
| Transaksi lunas tidak dapat diubah/dihapus | Semua mutator memanggil `pastikanBelumLunas()` |
| Retur maksimal 2 hari | `AplikasiKasir.ajukanRetur()` + `verifikasiRetur()` oleh pemilik |
| Penerimaan menunggu verifikasi | `AplikasiKasir.catatPenerimaan()` + `verifikasiPenerimaan()` oleh pemilik |
| Stok penerimaan hanya barang baik | `verifikasiPenerimaan()` menambah `DetailPenerimaan.getJumlahBaik()` |
| Jejak perubahan | `AplikasiKasir.catatJejak()` dipanggil pada aksi penting |
| Satu shift terbuka per kasir | `AplikasiKasir.bukaShift()` |
| Hak akses | `Pengguna`/`Peran`; menu dan method service diperiksa |
| Struk sekali saat pembayaran | `Struk` dibuat dari transaksi lunas; sinkronisasi ulang tidak mencetak struk |

## Offline-to-Online dan Idempotency

1. Setiap objek `Transaksi` membuat `UUID` sekali di constructor.
2. Saat offline, transaksi lunas disimpan ke `data/transaksi.json`, stok dikurangi, dan status tetap `MENUNGGU`.
3. Struk tetap dapat dibuka/dicetak satu kali.
4. Saat online, `AntreanKirim` memanggil `LayananServer.terima(transaksi)`.
5. Server menyimpan `idempotencyKey`. Jika key sudah ada, server mengembalikan status duplikat dan tidak menambah catatan.
6. Jika respons server hilang, transaksi lokal tetap `MENUNGGU`. Kirim ulang akan menerima respons duplikat, lalu menandai transaksi lokal `TERKIRIM` tanpa menambah transaksi di server.

Skenario ini dapat dibuktikan melalui:
- Riwayat lokal: satu transaksi, status berubah dari `Menunggu kirim` menjadi `Terkirim`.
- Tab **Data Server**: satu catatan untuk satu transaksi.
- `data/server.json`: hanya satu entri dengan idempotency key yang sama.
- Unit test `Respons server hilang lalu kirim ulang tetap satu transaksi`.

## Pengujian

Jalankan:

```powershell
.\test.ps1
```

Hasil saat ini: **22 unit test lulus**.

| No | Unit test | Yang diuji |
|---|---|---|
| 1 | Diskon 5% untuk total di atas Rp100.000 | Subtotal 119.000, diskon 5.950, total 113.050 |
| 2 | Tepat Rp100.000 tidak mendapat diskon | Batas diskon |
| 3 | Stok tidak cukup ditolak | Aturan stok |
| 4 | Pembayaran tunai kurang ditolak | Validasi tunai |
| 5 | Kembalian dihitung benar | Kembalian |
| 6 | Idempotency key mencegah transaksi ganda | Kirim dua kali |
| 7 | Respons server hilang lalu kirim ulang tetap satu transaksi | Kasus respons hilang |
| 8 | Nomor transaksi berurutan | Format dan urutan nomor |
| 9 | Shift kedua kasir yang sama ditolak | Shift tunggal |
| 10 | Transaksi lunas tidak dapat diubah | Immutability |
| 11 | Harga jual di bawah harga beli ditolak | Aturan harga |
| 12 | Transaksi offline tersimpan lokal lalu terkirim | Offline-to-online |
| 13 | Penyimpanan JSON dapat dibaca ulang | Persistensi |
| 14 | Retur hanya boleh disetujui pemilik | Hak akses retur |
| 15 | Akun dan kode barang selaras basis data | `pemilik`/`rina`/`admin_gudang`, password `uji12345`, `B001`–`B005` |
| 16 | Penerimaan menunggu verifikasi dan stok baru bertambah setelah disetujui | Alur P2 |
| 17 | Retur berstatus menunggu lalu disetujui pemilik | Alur P5 |
| 18 | Jejak perubahan tercatat untuk setiap aksi penting | Audit trail |
| 19 | Nomor retur memakai format RTR-yyyymmdd-nnnn | Format nomor retur |
| 20 | Kelola pemasok hanya untuk pemilik dan admin gudang | Hak akses CRUD pemasok dan ID unik |
| 21 | Klarifikasi selisih kas hanya boleh dicatat pemilik | Hak akses dan audit klarifikasi shift |
| 22 | Laporan memuat total diskon dan retur | Statistik laporan sesuai transaksi |

Screenshot UI dapat dibuat ulang dengan:

```powershell
.\screenshots.ps1
```

## Screenshot

| Layar | Gambar |
|---|---|
| Login | `docs/01-login.png` |
| Dashboard | `docs/02-dashboard.png` |
| Kasir | `docs/03-kasir.png` |
| Pembayaran | `docs/04-pembayaran.png` |
| Struk | `docs/05-struk.png` |
| Riwayat offline | `docs/06-riwayat-offline.png` |
| Laporan | `docs/07-laporan.png` |
| Data barang | `docs/08-barang.png` |
| Buka shift | `docs/09-buka-shift.png` |
| Tepat Rp100.000 tanpa diskon | `docs/10-tepat-100000.png` |
| Respons server hilang | `docs/11-respons-hilang.png` |
| Data server satu transaksi | `docs/12-server-satu-transaksi.png` |
| Riwayat dua transaksi | `docs/13-riwayat-dua-transaksi.png` |
| Pembayaran kurang | `docs/14-pembayaran-kurang.png` |
| Tutup shift dan selisih | `docs/15-tutup-shift.png` |
| Shift terkunci | `docs/16-shift-terkunci.png` |
| Hasil unit test | `docs/17-unit-test.png` |
| Isi struk `.txt` | `docs/18-struk-txt.png` |
| Penolakan stok | `docs/19-error-stok.png` |
| Penolakan shift ganda | `docs/20-error-shift-ganda.png` |
| Penolakan transaksi lunas | `docs/21-error-transaksi-lunas.png` |
| Penerimaan barang (P2) | `docs/22-penerimaan.png` |
| Retur pelanggan (P5) | `docs/23-retur.png` |
| Kelola pemasok | `docs/24-pemasok.png` |
| Jejak perubahan | `docs/25-jejak-perubahan.png` |

## LKPD dan Dokumentasi

- `docs/LKPD_SinarMart_POS.docx` — LKPD siap diedit, sudah memuat tabel, potongan kode, dan tangkapan layar.
- `docs/LKPD_SinarMart_POS.pdf` — versi PDF untuk diperiksa/dikumpulkan.
- `docs/LKPD.html` — sumber LKPD yang dapat dibuka di browser.
- `docs/contoh-struk.txt` — contoh struk sesuai format soal.

Nama peserta, kelas, link GitHub, dan link rekaman transaksi pada LKPD masih berupa garis isian agar diisi sesuai data masing-masing.

## Batasan dan Catatan

- `LayananServer` adalah simulasi lokal (bukan backend jaringan sungguhan). Tujuannya memperagakan idempotensi dan antrean offline.
- Cetak struk memakai dialog printer bawaan sistem. Jika tidak ada printer, gunakan **Simpan .txt**.
- Database memakai JSON agar mudah diperiksa dan tidak membutuhkan instalasi database.
- Data demo disimpan di `data/` dan dibuat otomatis jika belum ada. Hapus folder `data/` untuk memulai ulang data demo.
- Data awal disamakan dengan basis data `sinar_mart`: akun `pemilik`/`rina`/`admin_gudang`, barang `B001`–`B005`, pemasok `P001`, dan penerimaan contoh `FKT-20261205-001` (24 faktur, 22 baik, 2 rusak, menunggu verifikasi).
- Aplikasi tidak menggunakan dependensi eksternal, sehingga build hanya membutuhkan JDK 21.
