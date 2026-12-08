package com.sinarmart.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Penerimaan barang dari pemasok (P2). Stok hanya bertambah setelah pemilik
 * menyetujui hasil pemeriksaan admin gudang.
 */
public class Penerimaan {
    private final String id;
    private final String noFaktur;
    private Pemasok pemasok;
    private final LocalDate tanggal;
    private final StatusBayar statusBayar;
    private final LocalDate jatuhTempo;
    private final String dibuatOleh;
    private final List<DetailPenerimaan> detail;
    private StatusVerifikasi status;
    private String diverifikasiOleh;

    public Penerimaan(String noFaktur, Pemasok pemasok, LocalDate tanggal, StatusBayar statusBayar,
                      LocalDate jatuhTempo, String dibuatOleh, List<DetailPenerimaan> detail) {
        this("PNE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                noFaktur, pemasok, tanggal, StatusVerifikasi.MENUNGGU, statusBayar, jatuhTempo,
                dibuatOleh, null, detail);
    }

    private Penerimaan(String id, String noFaktur, Pemasok pemasok, LocalDate tanggal,
                       StatusVerifikasi status, StatusBayar statusBayar, LocalDate jatuhTempo,
                       String dibuatOleh, String diverifikasiOleh, List<DetailPenerimaan> detail) {
        if (noFaktur == null || noFaktur.isBlank()) throw new IllegalArgumentException("Nomor faktur wajib diisi.");
        if (pemasok == null) throw new IllegalArgumentException("Pemasok wajib dipilih.");
        if (tanggal == null) throw new IllegalArgumentException("Tanggal penerimaan wajib diisi.");
        if (statusBayar == null) throw new IllegalArgumentException("Status bayar wajib dipilih.");
        if (statusBayar == StatusBayar.UTANG) {
            if (jatuhTempo == null) throw new IllegalArgumentException("Tanggal jatuh tempo wajib diisi untuk pembayaran utang.");
            if (jatuhTempo.isBefore(tanggal)) throw new IllegalArgumentException("Jatuh tempo tidak boleh sebelum tanggal penerimaan.");
        }
        if (detail == null || detail.isEmpty()) throw new IllegalArgumentException("Detail penerimaan masih kosong.");
        this.id = id;
        this.noFaktur = noFaktur.trim();
        this.pemasok = pemasok;
        this.tanggal = tanggal;
        this.status = status == null ? StatusVerifikasi.MENUNGGU : status;
        this.statusBayar = statusBayar;
        this.jatuhTempo = statusBayar == StatusBayar.UTANG ? jatuhTempo : null;
        this.dibuatOleh = dibuatOleh == null ? "" : dibuatOleh;
        this.diverifikasiOleh = diverifikasiOleh;
        this.detail = new ArrayList<>(detail);
    }

    public static Penerimaan dariPenyimpanan(String id, String noFaktur, Pemasok pemasok, LocalDate tanggal,
                                             StatusVerifikasi status, StatusBayar statusBayar, LocalDate jatuhTempo,
                                             String dibuatOleh, String diverifikasiOleh,
                                             List<DetailPenerimaan> detail) {
        return new Penerimaan(id, noFaktur, pemasok, tanggal, status, statusBayar, jatuhTempo,
                dibuatOleh, diverifikasiOleh, detail);
    }

    /**
     * Hanya pemilik yang boleh memanggil method ini (dijaga oleh service).
     * Stok tidak diubah di sini; service menambah stok barang baik saat disetujui.
     */
    public void verifikasi(boolean setuju, String oleh) {
        if (status != StatusVerifikasi.MENUNGGU) {
            throw new IllegalStateException("Penerimaan sudah diverifikasi sebelumnya.");
        }
        this.status = setuju ? StatusVerifikasi.DISETUJUI : StatusVerifikasi.DITOLAK;
        this.diverifikasiOleh = oleh;
    }

    public String getId() {
        return id;
    }

    public String getNoFaktur() {
        return noFaktur;
    }

    public Pemasok getPemasok() {
        return pemasok;
    }

    public void gantiPemasok(Pemasok pemasok) {
        if (pemasok == null) throw new IllegalArgumentException("Pemasok wajib diisi.");
        this.pemasok = pemasok;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public StatusVerifikasi getStatus() {
        return status;
    }

    public StatusBayar getStatusBayar() {
        return statusBayar;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public String getDibuatOleh() {
        return dibuatOleh;
    }

    public String getDiverifikasiOleh() {
        return diverifikasiOleh;
    }

    public List<DetailPenerimaan> getDetail() {
        return List.copyOf(detail);
    }

    public int totalFaktur() {
        return detail.stream().mapToInt(DetailPenerimaan::getJumlahFaktur).sum();
    }

    public int totalBaik() {
        return detail.stream().mapToInt(DetailPenerimaan::getJumlahBaik).sum();
    }

    public int totalRusak() {
        return detail.stream().mapToInt(DetailPenerimaan::getJumlahRusak).sum();
    }
}
