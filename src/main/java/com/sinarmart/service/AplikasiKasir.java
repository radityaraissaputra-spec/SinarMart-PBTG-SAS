package com.sinarmart.service;

import com.sinarmart.model.AntreanKirim;
import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.JejakPerubahan;
import com.sinarmart.model.Laporan;
import com.sinarmart.model.LayananServer;
import com.sinarmart.model.MetodeBayar;
import com.sinarmart.model.NonTunai;
import com.sinarmart.model.Pemasok;
import com.sinarmart.model.Pembayaran;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.Pengguna;
import com.sinarmart.model.Peran;
import com.sinarmart.model.Retur;
import com.sinarmart.model.Shift;
import com.sinarmart.model.StatusBayar;
import com.sinarmart.model.StatusKirim;
import com.sinarmart.model.StatusVerifikasi;
import com.sinarmart.model.Struk;
import com.sinarmart.model.TindakanRetur;
import com.sinarmart.model.Transaksi;
import com.sinarmart.model.Tunai;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AplikasiKasir {
    private final Penyimpanan penyimpanan;
    private final List<Barang> barangs;
    private final List<Transaksi> transaksis;
    private final List<Shift> shifts;
    private final List<Retur> returs;
    private final List<Pemasok> pemasoks;
    private final List<Penerimaan> penerimaans;
    private final List<JejakPerubahan> jejaks;
    private final LayananServer server;
    private final AntreanKirim antrean;
    private final List<Pengguna> penggunas = List.of(
            new Pengguna("rina", "Rina", "uji12345", Peran.KASIR),
            new Pengguna("admin_gudang", "Admin Gudang", "uji12345", Peran.ADMIN_GUDANG),
            new Pengguna("pemilik", "Pemilik", "uji12345", Peran.PEMILIK)
    );

    private Pengguna pengguna;
    private Shift shiftAktif;
    private Transaksi draft;
    private boolean online = true;
    private boolean simulasiResponsHilang;
    private final List<String> logSinkron = new ArrayList<>();

    public AplikasiKasir(Penyimpanan penyimpanan) {
        this.penyimpanan = penyimpanan;
        this.barangs = new ArrayList<>(penyimpanan.muatBarang());
        this.transaksis = new ArrayList<>(penyimpanan.muatTransaksi(barangs));
        this.shifts = new ArrayList<>(penyimpanan.muatShift());
        this.returs = new ArrayList<>(penyimpanan.muatRetur());
        this.pemasoks = new ArrayList<>(penyimpanan.muatPemasok());
        this.penerimaans = new ArrayList<>(penyimpanan.muatPenerimaan(barangs, pemasoks));
        this.jejaks = new ArrayList<>(penyimpanan.muatJejak());
        this.server = new LayananServer(penyimpanan.muatServer());
        this.antrean = new AntreanKirim(transaksis);
        logSinkron.add("Aplikasi siap. Data lokal: " + penyimpanan.getFolder());
        logSinkron.add("Layanan server simulasi memuat " + server.jumlahTransaksi() + " transaksi.");
    }

    // ================= AUTH & SHIFT =================

    public Pengguna login(String username, String password) {
        Pengguna ditemukan = penggunas.stream()
                .filter(p -> p.username().equalsIgnoreCase(username == null ? "" : username.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Username tidak ditemukan."));
        if (!ditemukan.password().equals(password)) {
            throw new IllegalArgumentException("Password salah.");
        }
        if (!ditemukan.bolehKasir()) {
            this.pengguna = ditemukan;
            this.shiftAktif = null;
            return ditemukan;
        }
        this.pengguna = ditemukan;
        this.shiftAktif = shifts.stream()
                .filter(s -> !s.isTertutup() && s.getKasir().equalsIgnoreCase(ditemukan.username()))
                .findFirst().orElse(null);
        return ditemukan;
    }

    public void logout() {
        this.pengguna = null;
        this.shiftAktif = null;
        this.draft = null;
    }

    public Pengguna getPengguna() {
        return pengguna;
    }

    public Shift bukaShift(long modalAwal) {
        pastikanLogin();
        if (!pengguna.bolehKasir()) throw new IllegalStateException("Hanya kasir atau pemilik yang dapat membuka shift.");
        if (modalAwal < 0) throw new IllegalArgumentException("Modal awal tidak boleh negatif.");
        Optional<Shift> shiftTerbuka = shifts.stream()
                .filter(s -> !s.isTertutup() && s.getKasir().equalsIgnoreCase(pengguna.username()))
                .findFirst();
        if (shiftTerbuka.isPresent()) {
            throw new IllegalStateException("Kasir " + pengguna.nama()
                    + " masih memiliki shift terbuka. Tutup shift tersebut terlebih dahulu.");
        }
        Shift shift = new Shift(pengguna.username(), modalAwal);
        shifts.add(shift);
        this.shiftAktif = shift;
        this.draft = null;
        penyimpanan.simpanShift(shifts);
        catatJejak("shift", "INSERT", "", "id=" + shift.getId() + ", modal=" + modalAwal,
                "Buka shift " + pengguna.username());
        return shift;
    }

    public Shift getShiftAktif() {
        if (shiftAktif != null && shiftAktif.isTertutup()) shiftAktif = null;
        return shiftAktif;
    }

    public boolean shiftTerbuka() {
        return getShiftAktif() != null;
    }

    public List<Shift> daftarShift() {
        return shifts.stream()
                .sorted(Comparator.comparing(Shift::getWaktuBuka).reversed())
                .toList();
    }

    /**
     * Pemilik mencatat klarifikasi selisih kas pada shift yang sudah ditutup.
     */
    public Shift catatKlarifikasiShift(String shiftId, String catatan) {
        pastikanLogin();
        if (!pengguna.bolehKlarifikasiShift()) {
            throw new IllegalStateException("Hanya pemilik yang dapat mencatat klarifikasi shift.");
        }
        Shift shift = shifts.stream()
                .filter(s -> s.getId().equalsIgnoreCase(shiftId == null ? "" : shiftId.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Shift tidak ditemukan."));
        if (!shift.isTertutup()) throw new IllegalStateException("Shift belum ditutup.");
        String lama = shift.getCatatanKlarifikasi() == null ? "" : shift.getCatatanKlarifikasi();
        shift.catatKlarifikasi(catatan);
        penyimpanan.simpanShift(shifts);
        catatJejak("shift", "UPDATE_KLARIFIKASI", "catatan=" + lama,
                "catatan=" + shift.getCatatanKlarifikasi(),
                "Klarifikasi selisih kas shift " + shift.getId());
        return shift;
    }

    public long totalPenjualanTunai(Shift shift) {
        return transaksis.stream()
                .filter(t -> t.getShiftId().equals(shift.getId()))
                .filter(t -> t.isLunas() && t.getMetodeBayar() == MetodeBayar.TUNAI)
                .mapToLong(Transaksi::hitungTotal).sum();
    }

    public long totalPenjualanNonTunai(Shift shift) {
        return transaksis.stream()
                .filter(t -> t.getShiftId().equals(shift.getId()))
                .filter(t -> t.isLunas() && t.getMetodeBayar() != MetodeBayar.TUNAI)
                .mapToLong(Transaksi::hitungTotal).sum();
    }

    public int jumlahTransaksi(Shift shift) {
        return (int) transaksis.stream().filter(t -> t.getShiftId().equals(shift.getId())).count();
    }

    public long expectedCash(Shift shift) {
        return shift.getModalAwal() + totalPenjualanTunai(shift);
    }

    public Shift tutupShift(long uangFisik) {
        pastikanLogin();
        Shift shift = getShiftAktif();
        if (shift == null) throw new IllegalStateException("Tidak ada shift terbuka.");
        if (uangFisik < 0) throw new IllegalArgumentException("Uang fisik tidak boleh negatif.");
        shift.tutup(uangFisik, totalPenjualanTunai(shift));
        penyimpanan.simpanShift(shifts);
        catatJejak("shift", "UPDATE_TUTUP", "id=" + shift.getId() + ", terkunci=0",
                "id=" + shift.getId() + ", uangFisik=" + uangFisik + ", selisih=" + shift.getSelisih(),
                "Tutup shift " + shift.getKasir());
        this.shiftAktif = null;
        this.draft = null;
        return shift;
    }

    // ================= TRANSAKSI =================

    public Transaksi mulaiDraft() {
        pastikanLogin();
        if (!pengguna.bolehKasir()) throw new IllegalStateException("Pengguna ini tidak memiliki akses kasir.");
        if (getShiftAktif() == null) throw new IllegalStateException("Buka shift terlebih dahulu sebelum bertransaksi.");
        if (draft == null) {
            draft = new Transaksi(pengguna.nama(), shiftAktif.getId());
        }
        return draft;
    }

    public Transaksi getDraft() {
        return draft;
    }

    public void batalkanDraft() {
        this.draft = null;
    }

    public void tambahKeKeranjang(String kode, int jumlah) {
        Transaksi t = mulaiDraft();
        Barang b = cariBarang(kode).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan: " + kode));
        t.tambahBarang(b, jumlah);
    }

    public void ubahJumlah(String kode, int jumlah) {
        Transaksi t = draft;
        if (t == null) throw new IllegalStateException("Keranjang masih kosong.");
        t.ubahJumlah(kode, jumlah);
    }

    public void hapusItem(String kode) {
        Transaksi t = draft;
        if (t == null) throw new IllegalStateException("Keranjang masih kosong.");
        t.hapusBarang(kode);
        if (t.getDetail().isEmpty()) draft = null;
    }

    public Pembayaran buatPembayaran(MetodeBayar metode, long nominal) {
        return Pembayaran.buat(metode, nominal);
    }

    public long previewKembalian(MetodeBayar metode, long nominal) {
        if (draft == null || draft.getDetail().isEmpty()) return 0;
        try {
            return buatPembayaran(metode, nominal).hitungKembalian(draft);
        } catch (RuntimeException e) {
            return 0;
        }
    }

    public Transaksi bayar(MetodeBayar metode, long nominal) {
        pastikanLogin();
        if (draft == null || draft.getDetail().isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong.");
        }
        if (getShiftAktif() == null) throw new IllegalStateException("Shift sudah tidak aktif.");
        String nomor = nomorTransaksiBerikutnya();
        Pembayaran pembayaran = buatPembayaran(metode, nominal);
        draft.lunasi(pembayaran, nomor);
        transaksis.add(draft);
        penyimpanan.simpanBarang(barangs);
        penyimpanan.simpanTransaksi(transaksis);
        catatJejak("transaksi", "INSERT", "", "no=" + nomor + ", total=" + draft.hitungTotal(),
                "Pembayaran " + metode + " oleh " + pengguna.username());
        Transaksi hasil = draft;
        draft = null;
        if (online) {
            kirimUlang(simulasiResponsHilang);
        } else {
            logSinkron.add(Format.tanggalJam(LocalDateTime.now()) + " OFFLINE: " + nomor
                    + " disimpan lokal dan masuk antrean.");
        }
        return hasil;
    }

    public String nomorTransaksiBerikutnya() {
        String prefix = "TRX-" + LocalDate.now().format(Format.KODE_TANGGAL) + "-";
        int maks = 0;
        for (Transaksi t : transaksis) {
            if (t.getNomor() != null && t.getNomor().startsWith(prefix)) {
                String suffix = t.getNomor().substring(prefix.length());
                try {
                    maks = Math.max(maks, Integer.parseInt(suffix));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%04d", maks + 1);
    }

    public List<Transaksi> riwayat() {
        return transaksis.stream()
                .sorted(Comparator.comparing(Transaksi::getWaktu).reversed())
                .toList();
    }

    public Optional<Transaksi> transaksiByNomor(String nomor) {
        return transaksis.stream().filter(t -> t.getNomor().equalsIgnoreCase(nomor.trim())).findFirst();
    }

    public Struk struk(Transaksi t) {
        return new Struk(t);
    }

    public Path simpanStruk(Transaksi t) throws IOException {
        return penyimpanan.simpanStruk(t);
    }

    // ================= SINKRONISASI =================

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
        logSinkron.add(Format.tanggalJam(LocalDateTime.now())
                + (online ? " ONLINE: koneksi tersambung." : " OFFLINE: koneksi diputus."));
    }

    public void setSimulasiResponsHilang(boolean aktif) {
        this.simulasiResponsHilang = aktif;
    }

    public boolean isSimulasiResponsHilang() {
        return simulasiResponsHilang;
    }

    public AntreanKirim.HasilSinkronisasi kirimUlang(boolean simulasiHilang) {
        if (!online) {
            logSinkron.add("Kirim ulang dilewati karena koneksi OFFLINE.");
            return new AntreanKirim.HasilSinkronisasi(0, 0, antrean.daftarMenunggu().size(),
                    List.of("Koneksi offline. Sambungkan kembali sebelum mengirim."));
        }
        AntreanKirim.HasilSinkronisasi hasil = antrean.kirimSemua(server, simulasiHilang);
        logSinkron.add(Format.tanggalJam(LocalDateTime.now()) + " SINKRONISASI: "
                + String.join(" | ", hasil.log()));
        penyimpanan.simpanTransaksi(transaksis);
        penyimpanan.simpanServer(server);
        return hasil;
    }

    public List<String> getLogSinkron() {
        return new ArrayList<>(logSinkron);
    }

    public LayananServer getServer() {
        return server;
    }

    public int jumlahMenungguKirim() {
        return (int) transaksis.stream().filter(t -> t.getStatusKirim() == StatusKirim.MENUNGGU).count();
    }

    // ================= BARANG =================

    public List<Barang> semuaBarang() {
        return barangs.stream().sorted(Comparator.comparing(Barang::getNama)).toList();
    }

    public List<Barang> barangAktif() {
        return barangs.stream().filter(Barang::isAktif)
                .sorted(Comparator.comparing(Barang::getNama)).toList();
    }

    public Optional<Barang> cariBarang(String kode) {
        return barangs.stream().filter(b -> b.getKode().equalsIgnoreCase(kode.trim())).findFirst();
    }

    public List<Barang> cariBarang(String kataKunci, boolean hanyaAktif) {
        String q = kataKunci == null ? "" : kataKunci.toLowerCase().trim();
        return barangs.stream()
                .filter(b -> !hanyaAktif || b.isAktif())
                .filter(b -> q.isEmpty() || b.getKode().toLowerCase().contains(q)
                        || b.getNama().toLowerCase().contains(q)
                        || b.getKategori().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Barang::getNama)).toList();
    }

    public Barang tambahBarangBaru(String kode, String nama, String kategori, String satuan,
                                   long hargaBeli, long hargaJual, long stok, long stokMinimum) {
        pastikanLogin();
        if (!pengguna.bolehKelolaBarang()) throw new IllegalStateException("Anda tidak berhak mengelola barang.");
        if (cariBarang(kode).isPresent()) throw new IllegalArgumentException("Kode barang sudah dipakai: " + kode);
        Barang b = new Barang(kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMinimum, true);
        barangs.add(b);
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "INSERT", "", "kode=" + b.getKode() + ", stok=" + b.getStok(),
                "Tambah barang baru");
        return b;
    }

    public void ubahIdentitasBarang(String kode, String nama, String kategori, String satuan, long stokMinimum) {
        pastikanBolehBarang();
        Barang b = wajibBarang(kode);
        String lama = "nama=" + b.getNama() + ", kategori=" + b.getKategori()
                + ", satuan=" + b.getSatuan() + ", stokMinimum=" + b.getStokMinimum();
        b.ubahIdentitas(nama, kategori, satuan);
        b.ubahStokMinimum(stokMinimum);
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_IDENTITAS", lama,
                "nama=" + b.getNama() + ", kategori=" + b.getKategori()
                        + ", satuan=" + b.getSatuan() + ", stokMinimum=" + b.getStokMinimum(),
                "Ubah identitas barang " + b.getKode());
    }

    public void ubahHargaBeli(String kode, long hargaBeli) {
        pastikanBolehBarang();
        Barang b = wajibBarang(kode);
        long lama = b.getHargaBeli();
        b.ubahHargaBeli(hargaBeli);
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_HARGA_BELI", "hargaBeli=" + lama,
                "hargaBeli=" + b.getHargaBeli(), "Ubah harga beli " + b.getKode());
    }

    public void ubahHargaJual(String kode, long hargaJual, boolean disetujuiPemilik) {
        pastikanLogin();
        if (pengguna.peran() != Peran.PEMILIK) {
            throw new IllegalStateException("Hanya pemilik yang dapat menetapkan harga jual.");
        }
        Barang b = wajibBarang(kode);
        long lama = b.getHargaJual();
        b.ubahHargaJual(hargaJual, disetujuiPemilik);
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_HARGA_JUAL", "hargaJual=" + lama,
                "hargaJual=" + b.getHargaJual(), "Ubah harga jual " + b.getKode());
    }

    public void tambahStok(String kode, long jumlah) {
        pastikanBolehBarang();
        Barang b = wajibBarang(kode);
        long lama = b.getStok();
        b.tambahStok(jumlah);
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_STOK", "kode=" + b.getKode() + ", stok=" + lama,
                "kode=" + b.getKode() + ", stok=" + b.getStok(), "Tambah stok manual");
    }

    public void nonaktifkanBarang(String kode) {
        pastikanBolehBarang();
        Barang b = wajibBarang(kode);
        b.nonaktifkan();
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_NONAKTIF", "aktif=1", "aktif=0", "Nonaktifkan " + b.getKode());
    }

    public void aktifkanBarang(String kode) {
        pastikanBolehBarang();
        Barang b = wajibBarang(kode);
        b.aktifkan();
        penyimpanan.simpanBarang(barangs);
        catatJejak("barang", "UPDATE_AKTIF", "aktif=0", "aktif=1", "Aktifkan " + b.getKode());
    }

    private Barang wajibBarang(String kode) {
        return cariBarang(kode).orElseThrow(() -> new IllegalArgumentException("Barang tidak ditemukan: " + kode));
    }

    private void pastikanBolehBarang() {
        pastikanLogin();
        if (!pengguna.bolehKelolaBarang()) throw new IllegalStateException("Anda tidak berhak mengelola barang.");
    }

    public List<Barang> stokMenipis() {
        return barangs.stream().filter(Barang::isAktif).filter(Barang::stokMenipis)
                .sorted(Comparator.comparingLong(Barang::getStok)).toList();
    }

    // ================= LAPORAN =================

    public Laporan laporan(String periode) {
        pastikanLogin();
        if (!pengguna.bolehLaporan()) throw new IllegalStateException("Laporan hanya dapat diakses pemilik.");
        LocalDate hariIni = LocalDate.now();
        LocalDate dari;
        LocalDate sampai = hariIni;
        switch (periode) {
            case "Hari Ini" -> dari = hariIni;
            case "7 Hari" -> dari = hariIni.minusDays(6);
            case "30 Hari" -> dari = hariIni.minusDays(29);
            case "Semua" -> dari = LocalDate.MIN;
            default -> dari = hariIni;
        }
        List<Transaksi> filter = transaksis.stream()
                .filter(t -> !t.getWaktu().toLocalDate().isBefore(dari)
                        && !t.getWaktu().toLocalDate().isAfter(sampai))
                .sorted(Comparator.comparing(Transaksi::getWaktu).reversed())
                .toList();
        long omzet = filter.stream().mapToLong(Transaksi::hitungTotal).sum();
        long laba = filter.stream().mapToLong(Transaksi::hitungLabaKotor).sum();
        long diskon = filter.stream().mapToLong(Transaksi::hitungDiskon).sum();
        int item = filter.stream().mapToInt(Transaksi::totalItem).sum();
        List<Retur> returPeriode = returs.stream()
                .filter(r -> r.getStatus() == StatusVerifikasi.DISETUJUI)
                .filter(r -> !r.getWaktu().toLocalDate().isBefore(dari)
                        && !r.getWaktu().toLocalDate().isAfter(sampai))
                .toList();
        long totalRetur = returPeriode.stream().mapToLong(Retur::getNilai).sum();
        Map<String, int[]> qty = new LinkedHashMap<>();
        Map<String, Long> nilai = new LinkedHashMap<>();
        Map<String, String> nama = new LinkedHashMap<>();
        for (Transaksi t : filter) {
            for (DetailTransaksi d : t.getDetail()) {
                qty.computeIfAbsent(d.getKode(), k -> new int[1])[0] += d.getJumlah();
                nilai.merge(d.getKode(), d.subtotal(), Long::sum);
                nama.put(d.getKode(), d.getNama());
            }
        }
        List<Laporan.BarisTerlaris> terlaris = qty.entrySet().stream()
                .map(e -> new Laporan.BarisTerlaris(e.getKey(), nama.get(e.getKey()),
                        e.getValue()[0], nilai.get(e.getKey())))
                .sorted(Comparator.comparingInt(Laporan.BarisTerlaris::jumlah).reversed()
                        .thenComparing(Comparator.comparingLong(Laporan.BarisTerlaris::omzet).reversed()))
                .limit(10).toList();
        return new Laporan(periode, dari, sampai, omzet, laba, diskon, totalRetur,
                filter.size(), item, returPeriode.size(), terlaris, stokMenipis(), filter);
    }

    public long totalOmzetHariIni() {
        LocalDate hariIni = LocalDate.now();
        return transaksis.stream().filter(t -> t.getWaktu().toLocalDate().equals(hariIni))
                .mapToLong(Transaksi::hitungTotal).sum();
    }

    public int jumlahTransaksiHariIni() {
        LocalDate hariIni = LocalDate.now();
        return (int) transaksis.stream().filter(t -> t.getWaktu().toLocalDate().equals(hariIni)).count();
    }

    public List<Transaksi> transaksiTerbaru(int batas) {
        return riwayat().stream().limit(batas).toList();
    }

    // ================= PENERIMAAN (P2) =================

    public List<Pemasok> daftarPemasok() {
        return List.copyOf(pemasoks);
    }

    public Pemasok tambahPemasok(String id, String nama, String kontak) {
        pastikanLogin();
        if (!pengguna.bolehKelolaPemasok()) {
            throw new IllegalStateException("Hanya pemilik atau admin gudang yang dapat mengelola pemasok.");
        }
        String kode = id == null ? "" : id.trim().toUpperCase();
        if (pemasoks.stream().anyMatch(p -> p.id().equalsIgnoreCase(kode))) {
            throw new IllegalArgumentException("ID pemasok sudah dipakai: " + kode);
        }
        Pemasok pemasok = new Pemasok(kode, nama, kontak);
        pemasoks.add(pemasok);
        penyimpanan.simpanPemasok(pemasoks);
        catatJejak("pemasok", "INSERT", "", "id=" + pemasok.id() + ", nama=" + pemasok.nama(),
                "Tambah pemasok baru");
        return pemasok;
    }

    public Pemasok ubahPemasok(String id, String nama, String kontak) {
        pastikanLogin();
        if (!pengguna.bolehKelolaPemasok()) {
            throw new IllegalStateException("Hanya pemilik atau admin gudang yang dapat mengelola pemasok.");
        }
        Pemasok lama = pemasoks.stream()
                .filter(p -> p.id().equalsIgnoreCase(id == null ? "" : id.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pemasok tidak ditemukan: " + id));
        String nilaiLama = "nama=" + lama.nama() + ", kontak=" + lama.kontak();
        Pemasok baru = new Pemasok(lama.id(), nama, kontak);
        pemasoks.replaceAll(p -> p.id().equalsIgnoreCase(lama.id()) ? baru : p);
        for (Penerimaan penerimaan : penerimaans) {
            // Penerimaan menyimpan referensi objek; muat ulang dari daftar agar nama baru terpakai.
            if (penerimaan.getPemasok().id().equalsIgnoreCase(baru.id())) {
                penerimaan.gantiPemasok(baru);
            }
        }
        penyimpanan.simpanPemasok(pemasoks);
        penyimpanan.simpanPenerimaan(penerimaans);
        catatJejak("pemasok", "UPDATE", nilaiLama,
                "nama=" + baru.nama() + ", kontak=" + baru.kontak(), "Ubah pemasok " + baru.id());
        return baru;
    }

    public void hapusPemasok(String id) {
        pastikanLogin();
        if (!pengguna.bolehKelolaPemasok()) {
            throw new IllegalStateException("Hanya pemilik atau admin gudang yang dapat mengelola pemasok.");
        }
        Pemasok pemasok = pemasoks.stream()
                .filter(p -> p.id().equalsIgnoreCase(id == null ? "" : id.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pemasok tidak ditemukan: " + id));
        if (penerimaans.stream().anyMatch(p -> p.getPemasok().id().equalsIgnoreCase(pemasok.id()))) {
            throw new IllegalStateException("Pemasok masih dipakai pada penerimaan dan tidak dapat dihapus.");
        }
        pemasoks.remove(pemasok);
        penyimpanan.simpanPemasok(pemasoks);
        catatJejak("pemasok", "DELETE", "id=" + pemasok.id() + ", nama=" + pemasok.nama(), "",
                "Hapus pemasok");
    }

    public List<Penerimaan> daftarPenerimaan() {
        return penerimaans.stream()
                .sorted(Comparator.comparing(Penerimaan::getTanggal).reversed())
                .toList();
    }

    public List<Penerimaan> penerimaanMenunggu() {
        return daftarPenerimaan().stream()
                .filter(p -> p.getStatus() == StatusVerifikasi.MENUNGGU)
                .toList();
    }

    public int jumlahPenerimaanMenunggu() {
        return penerimaanMenunggu().size();
    }

    public Penerimaan catatPenerimaan(String noFaktur, String pemasokId, LocalDate tanggal,
                                      StatusBayar statusBayar, LocalDate jatuhTempo,
                                      List<DetailPenerimaan> detail) {
        pastikanLogin();
        if (!pengguna.bolehKelolaBarang()) {
            throw new IllegalStateException("Hanya admin gudang atau pemilik yang dapat mencatat penerimaan.");
        }
        if (noFaktur == null || noFaktur.isBlank()) throw new IllegalArgumentException("Nomor faktur wajib diisi.");
        String nomor = noFaktur.trim();
        if (penerimaans.stream().anyMatch(p -> p.getNoFaktur().equalsIgnoreCase(nomor))) {
            throw new IllegalArgumentException("Nomor faktur sudah pernah dicatat: " + nomor);
        }
        Pemasok pemasok = pemasoks.stream()
                .filter(p -> p.id().equalsIgnoreCase(pemasokId == null ? "" : pemasokId.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pemasok tidak ditemukan: " + pemasokId));
        Penerimaan penerimaan = new Penerimaan(nomor, pemasok, tanggal, statusBayar, jatuhTempo,
                pengguna.username(), detail);
        penerimaans.add(penerimaan);
        penyimpanan.simpanPenerimaan(penerimaans);
        catatJejak("penerimaan", "INSERT", "", "noFaktur=" + nomor + ", status=MENUNGGU",
                "Penerimaan dicatat; stok menunggu verifikasi pemilik");
        return penerimaan;
    }

    /**
     * Verifikasi hanya oleh pemilik. Stok barang baik baru bertambah saat disetujui.
     */
    public Penerimaan verifikasiPenerimaan(String id, boolean setuju) {
        pastikanLogin();
        if (pengguna.peran() != Peran.PEMILIK) {
            throw new IllegalStateException("Hanya pemilik yang dapat memverifikasi penerimaan.");
        }
        Penerimaan penerimaan = penerimaans.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id == null ? "" : id.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Penerimaan tidak ditemukan."));
        if (penerimaan.getStatus() != StatusVerifikasi.MENUNGGU) {
            throw new IllegalStateException("Penerimaan sudah diverifikasi sebelumnya.");
        }
        StatusVerifikasi lama = penerimaan.getStatus();
        penerimaan.verifikasi(setuju, pengguna.username());
        if (setuju) {
            for (DetailPenerimaan d : penerimaan.getDetail()) {
                if (d.getJumlahBaik() <= 0) continue;
                Barang b = d.getBarang();
                long stokLama = b.getStok();
                b.tambahStok(d.getJumlahBaik());
                catatJejak("barang", "UPDATE_STOK_PENERIMAAN",
                        "kode=" + b.getKode() + ", stok=" + stokLama,
                        "kode=" + b.getKode() + ", stok=" + b.getStok(),
                        "Verifikasi penerimaan " + penerimaan.getNoFaktur());
            }
            penyimpanan.simpanBarang(barangs);
        }
        penyimpanan.simpanPenerimaan(penerimaans);
        catatJejak("penerimaan", "UPDATE_VERIFIKASI", lama.name(), penerimaan.getStatus().name(),
                "Verifikasi penerimaan " + penerimaan.getNoFaktur());
        return penerimaan;
    }

    // ================= RETUR (P5) =================

    public Retur ajukanRetur(String nomorTransaksi, String kodeBarang, int jumlah, boolean layakJual,
                             String alasan, TindakanRetur tindakan) {
        pastikanLogin();
        if (!pengguna.bolehAjukanRetur()) {
            throw new IllegalStateException("Hanya kasir atau pemilik yang dapat mengajukan retur.");
        }
        Transaksi t = transaksiByNomor(nomorTransaksi)
                .orElseThrow(() -> new IllegalArgumentException("Nomor transaksi tidak ditemukan."));
        if (!t.isLunas()) throw new IllegalStateException("Transaksi belum lunas.");
        long hari = ChronoUnit.DAYS.between(t.getWaktu().toLocalDate(), LocalDate.now());
        if (hari > 2) throw new IllegalStateException("Retur melewati batas 2 hari setelah pembelian.");
        DetailTransaksi d = t.cariDetail(kodeBarang);
        if (d == null) throw new IllegalArgumentException("Barang tidak ada pada transaksi tersebut.");
        int sudahRetur = returs.stream()
                .filter(r -> r.getNomorTransaksi().equalsIgnoreCase(nomorTransaksi))
                .filter(r -> r.getKodeBarang().equalsIgnoreCase(kodeBarang))
                .filter(r -> r.getStatus() != StatusVerifikasi.DITOLAK)
                .mapToInt(Retur::getJumlah).sum();
        int sisa = d.getJumlah() - sudahRetur;
        if (jumlah <= 0 || jumlah > sisa) {
            throw new IllegalArgumentException("Jumlah retur tidak valid. Sisa yang dapat diretur: " + sisa + ".");
        }
        Barang b = wajibBarang(kodeBarang);
        long nilai = d.getHargaSatuan() * jumlah;
        Retur retur = new Retur(nomorReturBerikutnya(), t.getNomor(), b.getKode(), b.getNama(), jumlah, nilai,
                layakJual, alasan, tindakan, pengguna.username());
        returs.add(retur);
        penyimpanan.simpanRetur(returs);
        catatJejak("retur", "INSERT", "", "no=" + retur.getNomor() + ", status=MENUNGGU",
                "Retur diajukan; menunggu persetujuan pemilik");
        return retur;
    }

    /**
     * Verifikasi retur hanya oleh pemilik. Stok hanya kembali bila disetujui
     * dan barang dinyatakan layak jual.
     */
    public Retur verifikasiRetur(String nomorRetur, boolean setuju) {
        pastikanLogin();
        if (pengguna.peran() != Peran.PEMILIK) {
            throw new IllegalStateException("Retur harus disetujui pemilik.");
        }
        Retur retur = returs.stream()
                .filter(r -> r.getNomor().equalsIgnoreCase(nomorRetur == null ? "" : nomorRetur.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Retur tidak ditemukan."));
        if (retur.getStatus() != StatusVerifikasi.MENUNGGU) {
            throw new IllegalStateException("Retur sudah diverifikasi sebelumnya.");
        }
        StatusVerifikasi lama = retur.getStatus();
        retur.verifikasi(setuju, pengguna.username());
        if (setuju && retur.isLayakJual()) {
            Barang b = wajibBarang(retur.getKodeBarang());
            long stokLama = b.getStok();
            b.tambahStok(retur.getJumlah());
            penyimpanan.simpanBarang(barangs);
            catatJejak("barang", "UPDATE_STOK_RETUR",
                    "kode=" + b.getKode() + ", stok=" + stokLama,
                    "kode=" + b.getKode() + ", stok=" + b.getStok(),
                    "Retur layak jual " + retur.getNomor());
        }
        penyimpanan.simpanRetur(returs);
        catatJejak("retur", "UPDATE_VERIFIKASI", lama.name(), retur.getStatus().name(),
                "Verifikasi retur " + retur.getNomor());
        return retur;
    }

    public List<Retur> riwayatRetur() {
        return returs.stream()
                .sorted(Comparator.comparing(Retur::getWaktu).reversed())
                .toList();
    }

    public List<Retur> returMenunggu() {
        return riwayatRetur().stream()
                .filter(r -> r.getStatus() == StatusVerifikasi.MENUNGGU)
                .toList();
    }

    public int jumlahReturMenunggu() {
        return returMenunggu().size();
    }

    public String nomorReturBerikutnya() {
        String prefix = "RTR-" + LocalDate.now().format(Format.KODE_TANGGAL) + "-";
        int maks = 0;
        for (Retur r : returs) {
            if (r.getNomor().startsWith(prefix)) {
                String suffix = r.getNomor().substring(prefix.length());
                try {
                    maks = Math.max(maks, Integer.parseInt(suffix));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return prefix + String.format("%04d", maks + 1);
    }

    // ================= JEJAK PERUBAHAN =================

    public List<JejakPerubahan> semuaJejak() {
        return List.copyOf(jejaks);
    }

    public List<JejakPerubahan> jejakTerbaru(int batas) {
        return jejaks.stream()
                .sorted(Comparator.comparing(JejakPerubahan::waktu).reversed())
                .limit(batas)
                .toList();
    }

    private void catatJejak(String tabel, String aksi, String nilaiLama, String nilaiBaru, String alasan) {
        String oleh = pengguna == null ? "sistem" : pengguna.username();
        jejaks.add(new JejakPerubahan(LocalDateTime.now(), oleh, tabel, aksi, nilaiLama, nilaiBaru, alasan));
        penyimpanan.simpanJejak(jejaks);
    }

    // ================= HELPER =================

    public Penyimpanan getPenyimpanan() {
        return penyimpanan;
    }

    public List<Pengguna> daftarPengguna() {
        return penggunas;
    }

    private void pastikanLogin() {
        if (pengguna == null) throw new IllegalStateException("Silakan login terlebih dahulu.");
    }
}
