package com.sinarmart;

import com.sinarmart.model.AntreanKirim;
import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.JejakPerubahan;
import com.sinarmart.model.Laporan;
import com.sinarmart.model.LayananServer;
import com.sinarmart.model.MetodeBayar;
import com.sinarmart.model.Pemasok;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.Retur;
import com.sinarmart.model.Shift;
import com.sinarmart.model.StatusBayar;
import com.sinarmart.model.StatusKirim;
import com.sinarmart.model.StatusVerifikasi;
import com.sinarmart.model.TindakanRetur;
import com.sinarmart.model.Transaksi;
import com.sinarmart.model.Tunai;
import com.sinarmart.service.AplikasiKasir;
import com.sinarmart.service.Penyimpanan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Unit test mandiri tanpa dependensi eksternal.
 * Jalankan: .\test.ps1
 */
public final class TestRunner {
    private static int lulus;
    private static int gagal;
    private static final List<String> kegagalan = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        System.out.println("==================================================");
        System.out.println(" UNIT TEST - APLIKASI KASIR SINAR MART");
        System.out.println("==================================================");

        test("Diskon 5% untuk total di atas Rp100.000", TestRunner::testDiskon);
        test("Tepat Rp100.000 tidak mendapat diskon", TestRunner::testTepatSeratusRibu);
        test("Stok tidak cukup ditolak", TestRunner::testStokKurang);
        test("Pembayaran tunai kurang ditolak", TestRunner::testTunaiKurang);
        test("Kembalian dihitung benar", TestRunner::testKembalian);
        test("Idempotency key mencegah transaksi ganda", TestRunner::testIdempotency);
        test("Respons server hilang lalu kirim ulang tetap satu transaksi", TestRunner::testResponsHilang);
        test("Nomor transaksi berurutan TRX-yyyymmdd-nnnn", TestRunner::testNomorBerurutan);
        test("Shift kedua kasir yang sama ditolak", TestRunner::testShiftTunggal);
        test("Transaksi lunas tidak dapat diubah", TestRunner::testTransaksiLunasTerkunci);
        test("Harga jual di bawah harga beli ditolak", TestRunner::testHargaJualDiBawahBeli);
        test("Transaksi offline tersimpan lokal lalu terkirim", TestRunner::testOfflineKeOnline);
        test("Penyimpanan JSON dapat dibaca ulang", TestRunner::testPersistensi);
        test("Retur hanya boleh disetujui pemilik", TestRunner::testReturPerluPemilik);
        test("Akun dan kode barang selaras basis data", TestRunner::testSelarasBasisData);
        test("Penerimaan menunggu verifikasi dan stok baru bertambah setelah disetujui",
                TestRunner::testVerifikasiPenerimaan);
        test("Retur berstatus menunggu lalu disetujui pemilik", TestRunner::testAlurRetur);
        test("Jejak perubahan tercatat untuk setiap aksi penting", TestRunner::testJejakPerubahan);
        test("Nomor retur memakai format RTR-yyyymmdd-nnnn", TestRunner::testNomorRetur);
        test("Kelola pemasok hanya untuk pemilik dan admin gudang", TestRunner::testKelolaPemasok);
        test("Klarifikasi selisih kas hanya boleh dicatat pemilik", TestRunner::testKlarifikasiShift);
        test("Laporan memuat total diskon dan retur", TestRunner::testLaporanDiskonRetur);

        System.out.println("--------------------------------------------------");
        System.out.println("LULUS: " + lulus + "   GAGAL: " + gagal);
        if (gagal > 0) {
            System.out.println("Detail kegagalan:");
            kegagalan.forEach(k -> System.out.println(" - " + k));
            System.exit(1);
        } else {
            System.out.println("SEMUA UNIT TEST LULUS.");
        }
    }

    private static void test(String nama, TestCase testCase) {
        try {
            testCase.run();
            lulus++;
            System.out.println("[LULUS] " + nama);
        } catch (Throwable e) {
            gagal++;
            String pesan = nama + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage();
            kegagalan.add(pesan);
            System.out.println("[GAGAL] " + pesan);
        }
    }

    private static void testDiskon() {
        Barang beras = barang("BRG001", "Beras 5 kg", 60_000, 68_000, 10);
        Barang minyak = barang("BRG002", "Minyak 1 L", 15_000, 18_000, 10);
        Barang teh = barang("BRG003", "Teh Botol", 3_500, 5_000, 10);
        Transaksi t = draft();
        t.tambahBarang(beras, 1);
        t.tambahBarang(minyak, 2);
        t.tambahBarang(teh, 3);
        sama(119_000, t.hitungSubtotal(), "subtotal");
        sama(5_950, t.hitungDiskon(), "diskon");
        sama(113_050, t.hitungTotal(), "total");
        t.lunasi(new Tunai(120_000), "TRX-20261205-0001");
        sama(6_950, t.hitungKembalian(), "kembalian");
    }

    private static void testTepatSeratusRibu() {
        Barang b = barang("TE100", "Paket 100 ribu", 80_000, 100_000, 5);
        Transaksi t = draft();
        t.tambahBarang(b, 1);
        sama(100_000, t.hitungSubtotal(), "subtotal");
        sama(0, t.hitungDiskon(), "diskon tepat 100.000 harus 0");
        sama(100_000, t.hitungTotal(), "total");
    }

    private static void testStokKurang() {
        Barang b = barang("STK1", "Stok tipis", 1_000, 2_000, 2);
        Transaksi t = draft();
        harusGagal(() -> t.tambahBarang(b, 3), "Stok tidak cukup seharusnya ditolak");
    }

    private static void testTunaiKurang() {
        Barang b = barang("CSH1", "Barang tunai", 5_000, 10_000, 5);
        Transaksi t = draft();
        t.tambahBarang(b, 1);
        harusGagal(() -> t.lunasi(new Tunai(5_000), "TRX-20261205-0002"),
                "Tunai kurang seharusnya ditolak");
    }

    private static void testKembalian() {
        Barang b = barang("CSH2", "Barang", 5_000, 50_000, 5);
        Transaksi t = draft();
        t.tambahBarang(b, 2);
        Tunai tunai = new Tunai(120_000);
        tunai.validasi(t);
        sama(20_000, tunai.hitungKembalian(t), "kembalian");
    }

    private static void testIdempotency() {
        Barang b = barang("IDM1", "Barang", 1_000, 10_000, 10);
        Transaksi t = draft();
        t.tambahBarang(b, 1);
        t.lunasi(new Tunai(10_000), "TRX-20261205-0003");
        LayananServer server = new LayananServer(List.of());
        AntreanKirim antrean = new AntreanKirim(List.of(t));
        AntreanKirim.HasilSinkronisasi pertama = antrean.kirimSemua(server, false);
        sama(1, pertama.terkirim(), "kiriman pertama");
        sama(1, server.jumlahTransaksi(), "server setelah kiriman pertama");
        t.tandaiMenunggu(); // mensimulasikan status lokal yang belum tahu server sudah menerima
        AntreanKirim.HasilSinkronisasi kedua = antrean.kirimSemua(server, false);
        sama(1, kedua.duplikat(), "kiriman kedua harus terdeteksi duplikat");
        sama(1, server.jumlahTransaksi(), "server tidak boleh menambah transaksi ganda");
        sama(StatusKirim.TERKIRIM, t.getStatusKirim(), "status lokal");
    }

    private static void testResponsHilang() {
        Barang b = barang("LOST1", "Barang", 1_000, 10_000, 10);
        Transaksi t = draft();
        t.tambahBarang(b, 1);
        t.lunasi(new Tunai(10_000), "TRX-20261205-0004");
        LayananServer server = new LayananServer(List.of());
        AntreanKirim antrean = new AntreanKirim(List.of(t));
        antrean.kirimSemua(server, true);
        sama(1, server.jumlahTransaksi(), "server sudah menerima walau respons hilang");
        sama(StatusKirim.MENUNGGU, t.getStatusKirim(), "klien masih menunggu");
        AntreanKirim.HasilSinkronisasi ulang = antrean.kirimSemua(server, false);
        sama(1, ulang.duplikat(), "kirim ulang terdeteksi duplikat");
        sama(1, server.jumlahTransaksi(), "tetap satu transaksi di server");
        sama(StatusKirim.TERKIRIM, t.getStatusKirim(), "status akhir terkirim");
    }

    private static void testNomorBerurutan() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(200_000);
            String satu = app.nomorTransaksiBerikutnya();
            app.tambahKeKeranjang("B003", 1);
            app.bayar(MetodeBayar.TUNAI, 5_000);
            String dua = app.nomorTransaksiBerikutnya();
            cek(satu.matches("TRX-\\d{8}-0001"), "format nomor pertama: " + satu);
            cek(dua.matches("TRX-\\d{8}-0002"), "format nomor kedua: " + dua);
            cek(!satu.equals(dua), "nomor harus berbeda");
        });
    }

    private static void testShiftTunggal() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(100_000);
            harusGagal(() -> app.bukaShift(100_000), "Shift kedua harus ditolak");
        });
    }

    private static void testTransaksiLunasTerkunci() {
        Barang b = barang("LOCK1", "Barang", 1_000, 10_000, 10);
        Transaksi t = draft();
        t.tambahBarang(b, 1);
        t.lunasi(new Tunai(10_000), "TRX-20261205-0005");
        harusGagal(() -> t.tambahBarang(b, 1), "Transaksi lunas tidak boleh diubah");
        harusGagal(() -> t.hapusBarang("LOCK1"), "Transaksi lunas tidak boleh dihapus");
    }

    private static void testHargaJualDiBawahBeli() {
        harusGagal(() -> new Barang("X1", "Rugi", "Umum", "pcs", 10_000, 9_000, 1, 0, true),
                "Harga jual di bawah harga beli harus ditolak");
    }

    private static void testOfflineKeOnline() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(200_000);
            app.setOnline(false);
            app.tambahKeKeranjang("B003", 2);
            Transaksi t = app.bayar(MetodeBayar.TUNAI, 10_000);
            sama(StatusKirim.MENUNGGU, t.getStatusKirim(), "status offline");
            cek(Files.exists(app.getPenyimpanan().getFolder().resolve("transaksi.json")), "transaksi.json harus ada");
            app.setOnline(true);
            AntreanKirim.HasilSinkronisasi hasil = app.kirimUlang(false);
            sama(1, hasil.terkirim(), "satu transaksi terkirim");
            sama(StatusKirim.TERKIRIM, t.getStatusKirim(), "status online");
            sama(0, app.jumlahMenungguKirim(), "tidak ada antrean tersisa");
        });
    }

    private static void testPersistensi() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(50_000);
            app.tambahKeKeranjang("B004", 1);
            app.bayar(MetodeBayar.TUNAI, 4_000);
            Path folder = app.getPenyimpanan().getFolder();
            AplikasiKasir baru = new AplikasiKasir(new Penyimpanan(folder));
            baru.login("rina", "uji12345");
            cek(baru.getShiftAktif() != null, "shift terbuka harus dimuat ulang");
            cek(baru.riwayat().size() >= 1, "transaksi harus dimuat ulang");
            cek(baru.daftarPenerimaan().size() >= 1, "penerimaan harus dimuat ulang");
        });
    }

    private static void testReturPerluPemilik() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(100_000);
            app.tambahKeKeranjang("B003", 1);
            Transaksi t = app.bayar(MetodeBayar.TUNAI, 5_000);
            Retur retur = app.ajukanRetur(t.getNomor(), "B003", 1, true, "bocor",
                    TindakanRetur.UANG_KEMBALI);
            harusGagal(() -> app.verifikasiRetur(retur.getNomor(), true),
                    "Kasir tidak boleh menyetujui retur");
        });
    }

    private static void testSelarasBasisData() {
        withApp(app -> {
            List<String> akun = app.daftarPengguna().stream().map(p -> p.username()).toList();
            cek(akun.containsAll(List.of("pemilik", "rina", "admin_gudang")),
                    "akun harus selaras basis data: " + akun);
            for (var p : app.daftarPengguna()) {
                cek(p.password().equals("uji12345"), "password " + p.username() + " harus uji12345");
            }
            List<String> kode = app.semuaBarang().stream().map(Barang::getKode).toList();
            cek(kode.equals(List.of("B004", "B001", "B005", "B002", "B003"))
                            || kode.containsAll(List.of("B001", "B002", "B003", "B004", "B005")),
                    "kode barang harus B001-B005: " + kode);
            sama(62_000L, app.cariBarang("B001").orElseThrow().getHargaBeli(), "harga beli B001");
            sama(68_000L, app.cariBarang("B001").orElseThrow().getHargaJual(), "harga jual B001");
        });
    }

    private static void testVerifikasiPenerimaan() {
        withApp(app -> {
            app.login("admin_gudang", "uji12345");
            Pemasok pemasok = app.daftarPemasok().get(0);
            Barang beras = app.cariBarang("B001").orElseThrow();
            long stokAwal = beras.getStok();
            Penerimaan penerimaan = app.catatPenerimaan("FKT-UJI-001", pemasok.id(),
                    LocalDate.now(), StatusBayar.TUNAI, null,
                    List.of(new DetailPenerimaan(beras, 10, 8, 2, "2 rusak")));
            sama(StatusVerifikasi.MENUNGGU, penerimaan.getStatus(), "status awal penerimaan");
            sama(stokAwal, beras.getStok(), "stok belum bertambah sebelum disetujui");
            harusGagal(() -> app.verifikasiPenerimaan(penerimaan.getId(), true),
                    "Admin gudang tidak boleh memverifikasi penerimaan");
            app.login("pemilik", "uji12345");
            app.verifikasiPenerimaan(penerimaan.getId(), true);
            sama(stokAwal + 8, beras.getStok(), "stok bertambah sebanyak barang baik");
            harusGagal(() -> app.verifikasiPenerimaan(penerimaan.getId(), true),
                    "Penerimaan tidak boleh diverifikasi dua kali");
        });
    }

    private static void testAlurRetur() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(100_000);
            app.tambahKeKeranjang("B003", 1);
            Transaksi t = app.bayar(MetodeBayar.TUNAI, 5_000);
            long stokSetelahJual = app.cariBarang("B003").orElseThrow().getStok();
            Retur retur = app.ajukanRetur(t.getNomor(), "B003", 1, true, "kemasan rusak",
                    TindakanRetur.TUKAR_BARANG);
            sama(StatusVerifikasi.MENUNGGU, retur.getStatus(), "status awal retur");
            sama(stokSetelahJual, app.cariBarang("B003").orElseThrow().getStok(),
                    "stok belum kembali sebelum disetujui");
            app.login("pemilik", "uji12345");
            app.verifikasiRetur(retur.getNomor(), true);
            sama(StatusVerifikasi.DISETUJUI, retur.getStatus(), "status setelah disetujui");
            sama(stokSetelahJual + 1, app.cariBarang("B003").orElseThrow().getStok(),
                    "stok kembali karena layak jual");
            sama("pemilik", retur.getDisetujuiOleh(), "disetujui oleh pemilik");
        });
    }

    private static void testJejakPerubahan() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(75_000);
            app.tambahKeKeranjang("B002", 1);
            app.bayar(MetodeBayar.TUNAI, 20_000);
            List<JejakPerubahan> jejak = app.semuaJejak();
            cek(!jejak.isEmpty(), "jejak perubahan tidak boleh kosong");
            cek(jejak.stream().anyMatch(j -> j.tabel().equals("shift")), "jejak shift harus ada");
            cek(jejak.stream().anyMatch(j -> j.tabel().equals("transaksi")), "jejak transaksi harus ada");
            cek(jejak.stream().allMatch(j -> !j.pengguna().isBlank()), "setiap jejak harus punya pengguna");
            Path file = app.getPenyimpanan().getFolder().resolve("jejak.json");
            cek(Files.exists(file), "jejak.json harus tersimpan");
        });
    }

    private static void testNomorRetur() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(100_000);
            app.tambahKeKeranjang("B003", 1);
            Transaksi t = app.bayar(MetodeBayar.TUNAI, 5_000);
            Retur retur = app.ajukanRetur(t.getNomor(), "B003", 1, false, "pecah",
                    TindakanRetur.UANG_KEMBALI);
            cek(retur.getNomor().matches("RTR-\\d{8}-0001"), "format nomor retur: " + retur.getNomor());
        });
    }

    private static void testLaporanDiskonRetur() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(200_000);
            app.tambahKeKeranjang("B001", 1);
            app.tambahKeKeranjang("B002", 2);
            app.tambahKeKeranjang("B003", 3);
            Transaksi t = app.bayar(MetodeBayar.TUNAI, 120_000);
            Retur r = app.ajukanRetur(t.getNomor(), "B003", 1, true, "kemasan penyok",
                    TindakanRetur.TUKAR_BARANG);
            app.login("pemilik", "uji12345");
            app.verifikasiRetur(r.getNomor(), true);
            Laporan laporan = app.laporan("Hari Ini");
            sama(5_950, laporan.getTotalDiskon(), "total diskon laporan");
            sama(5_000, laporan.getTotalRetur(), "total retur laporan");
            sama(1, laporan.getJumlahRetur(), "jumlah retur laporan");
            sama(113_050, laporan.getTotalOmzet(), "omzet setelah diskon");
        });
    }

    private static void testKelolaPemasok() {
        withApp(app -> {
            app.login("rina", "uji12345");
            harusGagal(() -> app.tambahPemasok("P-TEST", "CV Uji", "0812"),
                    "Kasir tidak boleh mengelola pemasok");

            app.login("admin_gudang", "uji12345");
            Pemasok dibuat = app.tambahPemasok("P-TEST", "CV Uji", "0812");
            sama("CV Uji", dibuat.nama(), "nama pemasok baru");
            harusGagal(() -> app.tambahPemasok("P-TEST", "CV Uji Lagi", "0813"),
                    "ID pemasok ganda harus ditolak");

            app.login("pemilik", "uji12345");
            Pemasok diubah = app.ubahPemasok("P-TEST", "CV Uji Jaya", "0813");
            sama("CV Uji Jaya", diubah.nama(), "nama setelah diubah");
            app.hapusPemasok("P-TEST");
            cek(app.daftarPemasok().stream().noneMatch(p -> p.id().equals("P-TEST")),
                    "pemasok harus terhapus");
        });
    }

    private static void testKlarifikasiShift() {
        withApp(app -> {
            app.login("rina", "uji12345");
            app.bukaShift(100_000);
            Shift shift = app.tutupShift(90_000);
            sama(-10_000, shift.getSelisih(), "selisih kas");

            harusGagal(() -> app.catatKlarifikasiShift(shift.getId(), "Uang kurang"),
                    "Kasir tidak boleh mencatat klarifikasi");
            cek(shift.getCatatanKlarifikasi() == null, "klarifikasi belum diisi");

            app.login("pemilik", "uji12345");
            Shift diklarifikasi = app.catatKlarifikasiShift(shift.getId(), "Uang kurang saat serah terima");
            sama("Uang kurang saat serah terima", diklarifikasi.getCatatanKlarifikasi(),
                    "catatan klarifikasi tersimpan");
            cek(app.semuaJejak().stream().anyMatch(j -> j.aksi().equals("UPDATE_KLARIFIKASI")),
                    "klarifikasi harus tercatat pada jejak perubahan");
        });
    }

    private static Barang barang(String kode, String nama, long beli, long jual, long stok) {
        return new Barang(kode, nama, "Umum", "pcs", beli, jual, stok, 1, true);
    }

    private static Transaksi draft() {
        return new Transaksi("Rina", "SHIFT-TEST");
    }

    private static void withApp(Consumer<AplikasiKasir> aksi) {
        try {
            Path folder = Files.createTempDirectory("sinarmart-test-");
            AplikasiKasir app = new AplikasiKasir(new Penyimpanan(folder));
            aksi.accept(app);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void sama(long harapan, long aktual, String label) {
        if (harapan != aktual) throw new AssertionError(label + " diharapkan " + harapan + " tetapi " + aktual);
    }

    private static void sama(Object harapan, Object aktual, String label) {
        if (!harapan.equals(aktual)) throw new AssertionError(label + " diharapkan " + harapan + " tetapi " + aktual);
    }

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) throw new AssertionError(pesan);
    }

    private static void harusGagal(Runnable aksi, String pesan) {
        try {
            aksi.run();
        } catch (RuntimeException e) {
            return;
        }
        throw new AssertionError(pesan);
    }

    @FunctionalInterface
    private interface TestCase {
        void run() throws Exception;
    }
}
