package com.sinarmart.service;

import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.JejakPerubahan;
import com.sinarmart.model.LayananServer;
import com.sinarmart.model.MetodeBayar;
import com.sinarmart.model.NonTunai;
import com.sinarmart.model.Pemasok;
import com.sinarmart.model.Pembayaran;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.Retur;
import com.sinarmart.model.Shift;
import com.sinarmart.model.StatusBayar;
import com.sinarmart.model.StatusKirim;
import com.sinarmart.model.StatusVerifikasi;
import com.sinarmart.model.TindakanRetur;
import com.sinarmart.model.Transaksi;
import com.sinarmart.model.Tunai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Penyimpanan {
    private final Path folder;

    public Penyimpanan(Path folder) {
        this.folder = folder.toAbsolutePath();
        try {
            Files.createDirectories(this.folder);
            Files.createDirectories(this.folder.resolve("struk"));
        } catch (IOException e) {
            throw new IllegalStateException("Tidak dapat membuat folder data: " + this.folder, e);
        }
    }

    public Path getFolder() {
        return folder;
    }

    public Path getFolderStruk() {
        return folder.resolve("struk");
    }

    public List<Barang> muatBarang() {
        Path file = folder.resolve("barang.json");
        if (!Files.exists(file)) {
            List<Barang> awal = DataAwal.barangDemo();
            simpanBarang(awal);
            return awal;
        }
        List<Barang> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            hasil.add(new Barang(
                    Json.str(m, "kode", ""),
                    Json.str(m, "nama", ""),
                    Json.str(m, "kategori", "Umum"),
                    Json.str(m, "satuan", "pcs"),
                    Json.lng(m, "hargaBeli", 0),
                    Json.lng(m, "hargaJual", 0),
                    Json.lng(m, "stok", 0),
                    Json.lng(m, "stokMinimum", 0),
                    Json.bool(m, "aktif", true)
            ));
        }
        return hasil;
    }

    public void simpanBarang(List<Barang> daftar) {
        List<Object> data = new ArrayList<>();
        for (Barang b : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("kode", b.getKode());
            m.put("nama", b.getNama());
            m.put("kategori", b.getKategori());
            m.put("satuan", b.getSatuan());
            m.put("hargaBeli", b.getHargaBeli());
            m.put("hargaJual", b.getHargaJual());
            m.put("stok", b.getStok());
            m.put("stokMinimum", b.getStokMinimum());
            m.put("aktif", b.isAktif());
            data.add(m);
        }
        tulisArray(folder.resolve("barang.json"), data);
    }

    public List<Pemasok> muatPemasok() {
        Path file = folder.resolve("pemasok.json");
        if (!Files.exists(file)) {
            List<Pemasok> awal = DataAwal.pemasokDemo();
            simpanPemasok(awal);
            return awal;
        }
        List<Pemasok> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            hasil.add(new Pemasok(
                    Json.str(m, "id", ""),
                    Json.str(m, "nama", ""),
                    Json.str(m, "kontak", "")
            ));
        }
        return hasil;
    }

    public void simpanPemasok(List<Pemasok> daftar) {
        List<Object> data = new ArrayList<>();
        for (Pemasok p : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.id());
            m.put("nama", p.nama());
            m.put("kontak", p.kontak());
            data.add(m);
        }
        tulisArray(folder.resolve("pemasok.json"), data);
    }

    public List<Penerimaan> muatPenerimaan(List<Barang> barang, List<Pemasok> pemasok) {
        Path file = folder.resolve("penerimaan.json");
        if (!Files.exists(file)) {
            List<Penerimaan> awal = DataAwal.penerimaanDemo(barang, pemasok);
            simpanPenerimaan(awal);
            return awal;
        }
        Map<String, Barang> petaBarang = new LinkedHashMap<>();
        for (Barang b : barang) petaBarang.put(b.getKode(), b);
        Map<String, Pemasok> petaPemasok = new LinkedHashMap<>();
        for (Pemasok p : pemasok) petaPemasok.put(p.id(), p);
        List<Penerimaan> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            Pemasok p = petaPemasok.get(Json.str(m, "pemasokId", ""));
            if (p == null) continue;
            List<DetailPenerimaan> detail = new ArrayList<>();
            for (Object d : Json.array(m.get("detail"))) {
                Map<String, Object> dm = Json.object(d);
                Barang b = petaBarang.get(Json.str(dm, "kode", ""));
                if (b == null) continue;
                detail.add(new DetailPenerimaan(b,
                        Json.integer(dm, "jumlahFaktur", 0),
                        Json.integer(dm, "jumlahBaik", 0),
                        Json.integer(dm, "jumlahRusak", 0),
                        Json.str(dm, "catatan", "")));
            }
            if (detail.isEmpty()) continue;
            String jatuhTempo = Json.str(m, "jatuhTempo", "");
            hasil.add(Penerimaan.dariPenyimpanan(
                    Json.str(m, "id", ""),
                    Json.str(m, "noFaktur", ""),
                    p,
                    LocalDate.parse(Json.str(m, "tanggal", LocalDate.now().toString())),
                    enumAtau(StatusVerifikasi.class, Json.str(m, "status", "MENUNGGU"), StatusVerifikasi.MENUNGGU),
                    enumAtau(StatusBayar.class, Json.str(m, "statusBayar", "TUNAI"), StatusBayar.TUNAI),
                    jatuhTempo == null || jatuhTempo.isBlank() ? null : LocalDate.parse(jatuhTempo),
                    Json.str(m, "dibuatOleh", ""),
                    Json.str(m, "diverifikasiOleh", null),
                    detail
            ));
        }
        return hasil;
    }

    public void simpanPenerimaan(List<Penerimaan> daftar) {
        List<Object> data = new ArrayList<>();
        for (Penerimaan p : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("noFaktur", p.getNoFaktur());
            m.put("pemasokId", p.getPemasok().id());
            m.put("tanggal", p.getTanggal().toString());
            m.put("status", p.getStatus().name());
            m.put("statusBayar", p.getStatusBayar().name());
            m.put("jatuhTempo", p.getJatuhTempo() == null ? null : p.getJatuhTempo().toString());
            m.put("dibuatOleh", p.getDibuatOleh());
            m.put("diverifikasiOleh", p.getDiverifikasiOleh());
            List<Object> detail = new ArrayList<>();
            for (DetailPenerimaan d : p.getDetail()) {
                Map<String, Object> dm = new LinkedHashMap<>();
                dm.put("kode", d.getKodeBarang());
                dm.put("jumlahFaktur", d.getJumlahFaktur());
                dm.put("jumlahBaik", d.getJumlahBaik());
                dm.put("jumlahRusak", d.getJumlahRusak());
                dm.put("catatan", d.getCatatan());
                detail.add(dm);
            }
            m.put("detail", detail);
            data.add(m);
        }
        tulisArray(folder.resolve("penerimaan.json"), data);
    }

    public List<JejakPerubahan> muatJejak() {
        Path file = folder.resolve("jejak.json");
        if (!Files.exists(file)) return new ArrayList<>();
        List<JejakPerubahan> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            hasil.add(new JejakPerubahan(
                    LocalDateTime.parse(Json.str(m, "waktu", LocalDateTime.now().format(Format.ISO)), Format.ISO),
                    Json.str(m, "pengguna", "sistem"),
                    Json.str(m, "tabel", ""),
                    Json.str(m, "aksi", ""),
                    Json.str(m, "nilaiLama", ""),
                    Json.str(m, "nilaiBaru", ""),
                    Json.str(m, "alasan", "")
            ));
        }
        return hasil;
    }

    public void simpanJejak(List<JejakPerubahan> daftar) {
        List<Object> data = new ArrayList<>();
        for (JejakPerubahan j : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("waktu", j.waktu().format(Format.ISO));
            m.put("pengguna", j.pengguna());
            m.put("tabel", j.tabel());
            m.put("aksi", j.aksi());
            m.put("nilaiLama", j.nilaiLama());
            m.put("nilaiBaru", j.nilaiBaru());
            m.put("alasan", j.alasan());
            data.add(m);
        }
        tulisArray(folder.resolve("jejak.json"), data);
    }

    public List<Transaksi> muatTransaksi(List<Barang> barang) {
        Path file = folder.resolve("transaksi.json");
        if (!Files.exists(file)) return new ArrayList<>();
        Map<String, Barang> peta = new LinkedHashMap<>();
        for (Barang b : barang) peta.put(b.getKode(), b);
        List<Transaksi> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            hasil.add(transaksiDariMap(Json.object(o), peta, false));
        }
        return hasil;
    }

    public void simpanTransaksi(List<Transaksi> daftar) {
        List<Object> data = new ArrayList<>();
        for (Transaksi t : daftar) data.add(transaksiKeMap(t));
        tulisArray(folder.resolve("transaksi.json"), data);
    }

    public List<Shift> muatShift() {
        Path file = folder.resolve("shift.json");
        if (!Files.exists(file)) return new ArrayList<>();
        List<Shift> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            hasil.add(Shift.dariPenyimpanan(
                    Json.str(m, "id", ""),
                    Json.str(m, "kasir", ""),
                    LocalDateTime.parse(Json.str(m, "waktuBuka", LocalDateTime.now().format(Format.ISO)), Format.ISO),
                    m.get("waktuTutup") == null ? null : LocalDateTime.parse(Json.str(m, "waktuTutup", ""), Format.ISO),
                    Json.lng(m, "modalAwal", 0),
                    Json.lng(m, "uangFisik", 0),
                    Json.lng(m, "penjualanTunai", 0),
                    Json.lng(m, "expectedCash", 0),
                    Json.lng(m, "selisih", 0),
                    Json.bool(m, "tertutup", false),
                    Json.str(m, "catatanKlarifikasi", null)
            ));
        }
        return hasil;
    }

    public void simpanShift(List<Shift> daftar) {
        List<Object> data = new ArrayList<>();
        for (Shift s : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("kasir", s.getKasir());
            m.put("waktuBuka", s.getWaktuBuka().format(Format.ISO));
            m.put("waktuTutup", s.getWaktuTutup() == null ? null : s.getWaktuTutup().format(Format.ISO));
            m.put("modalAwal", s.getModalAwal());
            m.put("uangFisik", s.getUangFisik());
            m.put("penjualanTunai", s.getPenjualanTunai());
            m.put("expectedCash", s.getExpectedCash());
            m.put("selisih", s.getSelisih());
            m.put("tertutup", s.isTertutup());
            m.put("catatanKlarifikasi", s.getCatatanKlarifikasi());
            data.add(m);
        }
        tulisArray(folder.resolve("shift.json"), data);
    }

    public List<LayananServer.CatatanServer> muatServer() {
        Path file = folder.resolve("server.json");
        if (!Files.exists(file)) return new ArrayList<>();
        List<LayananServer.CatatanServer> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            hasil.add(new LayananServer.CatatanServer(
                    Json.str(m, "idempotencyKey", ""),
                    Json.str(m, "nomor", ""),
                    LocalDateTime.parse(Json.str(m, "waktuTransaksi", LocalDateTime.now().format(Format.ISO)), Format.ISO),
                    LocalDateTime.parse(Json.str(m, "waktuDiterima", LocalDateTime.now().format(Format.ISO)), Format.ISO),
                    Json.str(m, "kasir", ""),
                    Json.lng(m, "total", 0),
                    Json.str(m, "metode", ""),
                    Json.integer(m, "jumlahItem", 0),
                    Json.str(m, "rincian", "")
            ));
        }
        return hasil;
    }

    public void simpanServer(LayananServer server) {
        List<Object> data = new ArrayList<>();
        for (LayananServer.CatatanServer c : server.getCatatan()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("idempotencyKey", c.getIdempotencyKey());
            m.put("nomor", c.getNomor());
            m.put("waktuTransaksi", c.getWaktuTransaksi().format(Format.ISO));
            m.put("waktuDiterima", c.getWaktuDiterima().format(Format.ISO));
            m.put("kasir", c.getKasir());
            m.put("total", c.getTotal());
            m.put("metode", c.getMetode());
            m.put("jumlahItem", c.getJumlahItem());
            m.put("rincian", c.getRincian());
            data.add(m);
        }
        tulisArray(folder.resolve("server.json"), data);
    }

    public List<Retur> muatRetur() {
        Path file = folder.resolve("retur.json");
        if (!Files.exists(file)) return new ArrayList<>();
        List<Retur> hasil = new ArrayList<>();
        for (Object o : bacaArray(file)) {
            Map<String, Object> m = Json.object(o);
            // Data lama (sebelum alur verifikasi) dianggap sudah disetujui.
            StatusVerifikasi status = enumAtau(StatusVerifikasi.class,
                    Json.str(m, "status", "DISETUJUI"), StatusVerifikasi.DISETUJUI);
            hasil.add(Retur.dariPenyimpanan(
                    Json.str(m, "nomor", Json.str(m, "id", "")),
                    Json.str(m, "nomorTransaksi", ""),
                    Json.str(m, "kodeBarang", ""),
                    Json.str(m, "namaBarang", ""),
                    Json.integer(m, "jumlah", 0),
                    Json.lng(m, "nilai", 0),
                    Json.bool(m, "layakJual", false),
                    Json.str(m, "alasan", ""),
                    status,
                    enumAtau(TindakanRetur.class, Json.str(m, "tindakan", "UANG_KEMBALI"), TindakanRetur.UANG_KEMBALI),
                    Json.str(m, "diajukanOleh", Json.str(m, "disetujuiOleh", "")),
                    Json.str(m, "disetujuiOleh", null),
                    LocalDateTime.parse(Json.str(m, "waktu", LocalDateTime.now().format(Format.ISO)), Format.ISO)
            ));
        }
        return hasil;
    }

    public void simpanRetur(List<Retur> daftar) {
        List<Object> data = new ArrayList<>();
        for (Retur r : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nomor", r.getNomor());
            m.put("nomorTransaksi", r.getNomorTransaksi());
            m.put("kodeBarang", r.getKodeBarang());
            m.put("namaBarang", r.getNamaBarang());
            m.put("jumlah", r.getJumlah());
            m.put("nilai", r.getNilai());
            m.put("layakJual", r.isLayakJual());
            m.put("alasan", r.getAlasan());
            m.put("status", r.getStatus().name());
            m.put("tindakan", r.getTindakan().name());
            m.put("diajukanOleh", r.getDiajukanOleh());
            m.put("disetujuiOleh", r.getDisetujuiOleh());
            m.put("waktu", r.getWaktu().format(Format.ISO));
            data.add(m);
        }
        tulisArray(folder.resolve("retur.json"), data);
    }

    public Path simpanStruk(Transaksi transaksi) throws IOException {
        return new com.sinarmart.model.Struk(transaksi).simpan(getFolderStruk(), ".txt");
    }

    private Transaksi transaksiDariMap(Map<String, Object> m, Map<String, Barang> peta, boolean abaikanStok) {
        List<DetailTransaksi> detail = new ArrayList<>();
        for (Object o : Json.array(m.get("detail"))) {
            Map<String, Object> d = Json.object(o);
            String kode = Json.str(d, "kode", "");
            Barang barang = peta.get(kode);
            if (barang == null) throw new IllegalStateException("Data transaksi merujuk barang yang tidak ada: " + kode);
            detail.add(new DetailTransaksi(barang, Json.integer(d, "jumlah", 0),
                    Json.lng(d, "hargaSatuan", barang.getHargaJual()),
                    Json.lng(d, "hargaBeliSatuan", barang.getHargaBeli())));
        }
        Map<String, Object> p = Json.object(m.get("pembayaran"));
        MetodeBayar metode = MetodeBayar.valueOf(Json.str(p, "metode", "TUNAI"));
        long nominal = Json.lng(p, "nominal", 0);
        Pembayaran pembayaran = metode == MetodeBayar.TUNAI ? new Tunai(nominal) : new NonTunai(metode, nominal);
        StatusKirim status = StatusKirim.valueOf(Json.str(m, "statusKirim", "MENUNGGU"));
        return Transaksi.dariPenyimpanan(
                Json.str(m, "nomor", null),
                Json.str(m, "idempotencyKey", ""),
                LocalDateTime.parse(Json.str(m, "waktu", LocalDateTime.now().format(Format.ISO)), Format.ISO),
                Json.str(m, "kasir", ""),
                Json.str(m, "shiftId", ""),
                detail,
                pembayaran,
                status,
                Json.bool(m, "strukDicetak", false)
        );
    }

    private Map<String, Object> transaksiKeMap(Transaksi t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nomor", t.getNomor());
        m.put("idempotencyKey", t.getIdempotencyKey());
        m.put("waktu", t.getWaktu().format(Format.ISO));
        m.put("kasir", t.getKasir());
        m.put("shiftId", t.getShiftId());
        m.put("statusKirim", t.getStatusKirim().name());
        m.put("strukDicetak", t.isStrukDicetak());
        List<Object> detail = new ArrayList<>();
        for (DetailTransaksi d : t.getDetail()) {
            Map<String, Object> dm = new LinkedHashMap<>();
            dm.put("kode", d.getKode());
            dm.put("jumlah", d.getJumlah());
            dm.put("hargaSatuan", d.getHargaSatuan());
            dm.put("hargaBeliSatuan", d.getHargaBeliSatuan());
            detail.add(dm);
        }
        m.put("detail", detail);
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("metode", t.getMetodeBayar().name());
        p.put("nominal", t.getNominalDibayar());
        m.put("pembayaran", p);
        return m;
    }

    private static <E extends Enum<E>> E enumAtau(Class<E> tipe, String nilai, E cadangan) {
        try {
            return Enum.valueOf(tipe, nilai);
        } catch (RuntimeException e) {
            return cadangan;
        }
    }

    private List<Object> bacaArray(Path file) {
        try {
            String teks = Files.readString(file, StandardCharsets.UTF_8);
            if (teks.isBlank()) return new ArrayList<>();
            Map<String, Object> root = Json.object(Json.parse(teks));
            return Json.array(root.get("data"));
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca " + file, e);
        }
    }

    private void tulisArray(Path file, List<Object> data) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("data", data);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, Json.write(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menyimpan " + file, e);
        }
    }
}
