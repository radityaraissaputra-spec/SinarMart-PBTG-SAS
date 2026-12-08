package com.sinarmart.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Transaksi {
    public static final long BATAS_DISKON = 100_000L;
    public static final double PERSEN_DISKON = 0.05;

    private String nomor;
    private final String idempotencyKey;
    private final LocalDateTime waktu;
    private final String kasir;
    private final String shiftId;
    private final List<DetailTransaksi> detail = new ArrayList<>();
    private boolean lunas;
    private Pembayaran pembayaran;
    private StatusKirim statusKirim = StatusKirim.MENUNGGU;
    private boolean strukDicetak;

    public Transaksi(String kasir, String shiftId) {
        this(null, UUID.randomUUID().toString(), LocalDateTime.now(), kasir, shiftId,
                new ArrayList<>(), null, StatusKirim.MENUNGGU, false);
    }

    private Transaksi(String nomor, String idempotencyKey, LocalDateTime waktu, String kasir, String shiftId,
                      List<DetailTransaksi> detail, Pembayaran pembayaran, StatusKirim statusKirim,
                      boolean strukDicetak) {
        this.nomor = nomor;
        this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "Kunci unik transaksi wajib ada.");
        this.waktu = Objects.requireNonNull(waktu, "Waktu transaksi wajib ada.");
        this.kasir = kasir;
        this.shiftId = shiftId;
        this.detail.addAll(detail);
        this.pembayaran = pembayaran;
        this.lunas = pembayaran != null;
        this.statusKirim = statusKirim == null ? StatusKirim.MENUNGGU : statusKirim;
        this.strukDicetak = strukDicetak;
    }

    public static Transaksi dariPenyimpanan(String nomor, String idempotencyKey, LocalDateTime waktu,
                                             String kasir, String shiftId, List<DetailTransaksi> detail,
                                             Pembayaran pembayaran, StatusKirim status, boolean strukDicetak) {
        if (pembayaran == null) throw new IllegalArgumentException("Transaksi tersimpan harus sudah lunas.");
        return new Transaksi(nomor, idempotencyKey, waktu, kasir, shiftId, detail, pembayaran, status, strukDicetak);
    }

    public void tambahBarang(Barang barang, int jumlah) {
        pastikanBelumLunas();
        if (barang == null) throw new IllegalArgumentException("Barang tidak boleh null.");
        if (!barang.isAktif()) throw new IllegalArgumentException("Barang " + barang.getNama() + " tidak aktif.");
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah barang minimal 1.");

        int jumlahDiKeranjang = 0;
        DetailTransaksi existing = null;
        for (DetailTransaksi d : detail) {
            if (d.getKode().equals(barang.getKode())) {
                existing = d;
                jumlahDiKeranjang = d.getJumlah();
                break;
            }
        }
        int jumlahBaru = jumlahDiKeranjang + jumlah;
        if (!barang.cekStok(jumlahBaru)) {
            throw new IllegalArgumentException("Stok " + barang.getNama() + " tidak cukup. "
                    + "Tersedia " + barang.getStok() + " " + barang.getSatuan()
                    + ", diminta " + jumlahBaru + ".");
        }
        if (existing != null) {
            existing.setJumlah(jumlahBaru);
        } else {
            detail.add(new DetailTransaksi(barang, jumlah));
        }
    }

    public void ubahJumlah(String kode, int jumlah) {
        pastikanBelumLunas();
        DetailTransaksi d = cariDetail(kode);
        if (d == null) throw new IllegalArgumentException("Barang tidak ada di keranjang.");
        if (jumlah <= 0) {
            detail.remove(d);
            return;
        }
        if (!d.getBarang().cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok " + d.getNama() + " tidak cukup. Tersedia "
                    + d.getBarang().getStok() + ".");
        }
        d.setJumlah(jumlah);
    }

    public void hapusBarang(String kode) {
        pastikanBelumLunas();
        DetailTransaksi d = cariDetail(kode);
        if (d == null) throw new IllegalArgumentException("Barang tidak ada di keranjang.");
        detail.remove(d);
    }

    public void lunasi(Pembayaran pembayaran, String nomorTransaksi) {
        pastikanBelumLunas();
        if (detail.isEmpty()) throw new IllegalStateException("Keranjang masih kosong.");
        if (nomorTransaksi == null || nomorTransaksi.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi wajib diisi.");
        }
        if (pembayaran == null) throw new IllegalArgumentException("Pembayaran wajib dipilih.");

        // Validasi seluruh stok terlebih dahulu agar tidak ada pengurangan sebagian.
        for (DetailTransaksi d : detail) {
            if (!d.getBarang().cekStok(d.getJumlah())) {
                throw new IllegalArgumentException("Stok " + d.getNama() + " tidak mencukupi. "
                        + "Tersedia " + d.getBarang().getStok() + ".");
            }
        }
        pembayaran.validasi(this);

        // Interaksi objek: Transaksi mengurangi stok Barang.
        for (DetailTransaksi d : detail) {
            d.getBarang().kurangiStok(d.getJumlah());
        }
        this.nomor = nomorTransaksi;
        this.pembayaran = pembayaran;
        this.lunas = true;
    }

    public void tandaiTerkirim() {
        if (!lunas) throw new IllegalStateException("Transaksi belum lunas.");
        statusKirim = StatusKirim.TERKIRIM;
    }

    public void tandaiMenunggu() {
        statusKirim = StatusKirim.MENUNGGU;
    }

    public void tandaiStrukDicetak() {
        strukDicetak = true;
    }

    public long hitungSubtotal() {
        return detail.stream().mapToLong(DetailTransaksi::subtotal).sum();
    }

    public long hitungDiskon() {
        long subtotal = hitungSubtotal();
        if (subtotal <= BATAS_DISKON) return 0;
        return Math.round(subtotal * PERSEN_DISKON);
    }

    public long hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    public long hitungLabaKotor() {
        return detail.stream().mapToLong(DetailTransaksi::labaKotor).sum() - hitungDiskon();
    }

    public long hitungKembalian() {
        if (pembayaran == null) return 0;
        return pembayaran.hitungKembalian(this);
    }

    public int totalItem() {
        return detail.stream().mapToInt(DetailTransaksi::getJumlah).sum();
    }

    public DetailTransaksi cariDetail(String kode) {
        for (DetailTransaksi d : detail) {
            if (d.getKode().equalsIgnoreCase(kode)) return d;
        }
        return null;
    }

    private void pastikanBelumLunas() {
        if (lunas) {
            throw new IllegalStateException("Transaksi " + nomor + " sudah lunas dan tidak dapat diubah atau dihapus.");
        }
    }

    public String getNomor() {
        return nomor;
    }

    public String getNomorTampil() {
        return nomor == null ? "(draft)" : nomor;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getKasir() {
        return kasir;
    }

    public String getShiftId() {
        return shiftId;
    }

    public List<DetailTransaksi> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    public boolean isLunas() {
        return lunas;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public MetodeBayar getMetodeBayar() {
        return pembayaran == null ? null : pembayaran.getMetode();
    }

    public long getNominalDibayar() {
        return pembayaran == null ? 0 : pembayaran.getNominal();
    }

    public StatusKirim getStatusKirim() {
        return statusKirim;
    }

    public boolean isStrukDicetak() {
        return strukDicetak;
    }
}
