# LAPORAN AKHIR — SAS PBTG (SinarMart POS)

Tanggal: 8 Desember 2026
Proyek sumber: `C:\Users\Pongo\SinarMartPOS` (tidak diubah)
Folder pengumpulan:
`...\Perkumpulan Para SAS\SAS Pemrograman Berbasis Teks dan Grafis`
ZIP:
`...\Perkumpulan Para SAS\SAS Pemrograman Berbasis Teks dan Grafis.zip`

## 1. Status audit

Audit selesai. Proyek adalah aplikasi kasir desktop **Java 21 + Java Swing**
tanpa Maven/Gradle, tanpa koneksi internet, dan memakai **penyimpanan JSON
lokal**. Tidak ada JDBC/MySQL, tidak ada HTTP ke server eksternal, sehingga
aplikasi berjalan offline.

## 2. Status source code

ADA. Seluruh source disalin dari paket `dist\SinarMartPOS_SAS_PTG_XIRPL`:
- `src\main\java\com\sinarmart\{model,service,ui}` — 50 file Java utama.
- `src\test\java\com\sinarmart\{TestRunner,DemoScreenshot}` — 2 file test/demo.
- `build.ps1`, `run.ps1`, `test.ps1`, `screenshots.ps1`.
- `SinarMartPOS.jar` (executable), `data\` (README data), `docs\` (bukti).

## 3. Status data JSON

Folder `data\` hanya berisi `README.md`. File JSON dibuat otomatis saat
aplikasi pertama dijalankan (`Penyimpanan.java` + `DataAwal.java`):
`barang.json`, `pemasok.json`, `penerimaan.json`, `transaksi.json`,
`shift.json`, `server.json`, `retur.json`, `jejak.json`, dan folder `struk\`.

Data awal barang disemai dari `DataAwal.java` (B001–B005) sehingga sesuai
dengan LKPD dan 25 screenshot. `data\barang.json` pada project asli berisi
dataset lama BRG001–BRG010; file itu **tidak disalin** karena tidak sesuai
dengan paket koleksi dan akan bertentangan dengan bukti LKPD/screenshot.

## 4. Status fitur

Fitur yang benar-benar ada (dari README dan source):
- Login per peran (`rina` kasir, `admin_gudang`, `pemilik`).
- Transaksi tunai/QRIS/transfer, diskon 5% hanya bila subtotal > Rp100.000.
- Validasi stok, pembayaran, shift tunggal, transaksi lunas terkunci.
- Nomor transaksi `TRX-yyyymmdd-nnnn`, struk pratinjau/cetak/simpan `.txt`.
- Simulasi online/offline + antrean kirim ulang dengan idempotency key.
- Tutup shift, uang fisik, selisih kas, klarifikasi selisih oleh pemilik.
- Kelola barang/stok, kelola pemasok.
- Penerimaan barang + verifikasi pemilik.
- Retur pelanggan + persetujuan pemilik (stok kembali hanya bila layak jual).
- Jejak perubahan yang dapat dicari/difilter.
- Laporan omzet, laba kotor, diskon, retur, terlaris, stok menipis, ekspor CSV.

## 5. Status LKPD

ADA. `docs\LKPD_SinarMart_POS.docx`, `docs\LKPD_SinarMart_POS.pdf`, dan
`docs\LKPD.html`. Berkas soal terisi dari guru juga tersedia di folder
pengumpulan (`.docx` dan `.pdf`).

## 6. Hasil pengujian

Dijalankan pada **salinan** di folder pengumpulan (`test.ps1`), bukan pada
proyek asli:

```
UNIT TEST - APLIKASI KASIR SINAR MART
LULUS: 22   GAGAL: 0
SEMUA UNIT TEST LULUS.
```

Cakupan: diskon, tepat Rp100.000, stok kurang, tunai kurang, kembalian,
idempotency, respons server hilang, nomor transaksi, shift ganda, transaksi
lunas, harga jual < harga beli, transaksi offline, baca ulang JSON, retur,
keselarasan akun/barang dengan basis data, penerimaan + verifikasi, jejak
perubahan, format nomor retur, kelola pemasok, klarifikasi selisih kas,
laporan diskon & retur.

Catatan: pengujian menulis artefak `build\test-classes` pada salinan. Data
JSON asli tidak diubah (test memakai data sementara).

## 7. Daftar berkas pengumpulan

- `src\` — source Java lengkap + test.
- `SinarMartPOS.jar` — executable.
- `data\README.md` — penjelasan data JSON (file JSON dibuat otomatis).
- `docs\` — 25 screenshot nyata, `contoh-struk.txt`, LKPD (docx/pdf/html).
- `README.md` — dokumentasi & petunjuk menjalankan.
- `build.ps1`, `run.ps1`, `test.ps1`, `screenshots.ps1` — skrip.
- `tools\` — skrip pendukung LKPD/screenshot.
- `SAS_PBTG_..._Soal_TERISI.docx` / `.pdf` — soal terisi.
- `DAFTAR_KELENGKAPAN.txt` — daftar kelengkapan.
- `LAPORAN_AKHIR.md` — laporan ini.

## 8. Arsip ZIP

ADA. ZIP dibuat dari folder koleksi apa adanya dan diverifikasi dengan
ekstraksi ulang:
- Lokasi: `...\Perkumpulan Para SAS\SAS Pemrograman Berbasis Teks dan Grafis.zip`
- Seluruh isi berada dalam satu folder utama di dalam ZIP.
- Jumlah file, struktur, dan hash SHA-256 hasil ekstraksi sama dengan folder
  asli.
- ZIP belum diunggah ke mana pun.

## 9. Kekurangan

- Aplikasi belum dijalankan ulang secara interaktif di sesi ini (GUI), namun
  unit test dan build berhasil. Perlu dicek di komputer penilai dengan JDK 21.
- Folder `build\` pada salinan adalah artefak uji, bukan bagian source.
- File JSON runtime tidak disertakan; aplikasi membuatnya otomatis saat
  pertama dijalankan.

## 10. Kesimpulan

- **Apakah PBTG siap dikumpulkan?** Secara **berkas: SIAP** — source,
  executable, data JSON otomatis, LKPD, dokumentasi, 25 screenshot nyata, dan
  petunjuk menjalankan semuanya tersedia; 22 unit test LULUS.
- **Apakah folder siap di-ZIP?** Ya. ZIP sudah dibuat dan diverifikasi; tinggal
  unggah setelah persetujuan pemilik proyek.
