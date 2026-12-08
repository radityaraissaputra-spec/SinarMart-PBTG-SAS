package com.sinarmart.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Shift {
    private final String id;
    private final String kasir;
    private final LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private final long modalAwal;
    private long uangFisik;
    private long penjualanTunai;
    private long expectedCash;
    private long selisih;
    private boolean tertutup;
    private String catatanKlarifikasi;

    public Shift(String kasir, long modalAwal) {
        this("SHIFT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                kasir, LocalDateTime.now(), null, modalAwal, 0, 0, 0, 0, false, null);
        if (modalAwal < 0) throw new IllegalArgumentException("Modal awal tidak boleh negatif.");
    }

    private Shift(String id, String kasir, LocalDateTime waktuBuka, LocalDateTime waktuTutup,
                  long modalAwal, long uangFisik, long penjualanTunai, long expectedCash,
                  long selisih, boolean tertutup, String catatanKlarifikasi) {
        this.id = id;
        this.kasir = kasir;
        this.waktuBuka = waktuBuka;
        this.waktuTutup = waktuTutup;
        this.modalAwal = modalAwal;
        this.uangFisik = uangFisik;
        this.penjualanTunai = penjualanTunai;
        this.expectedCash = expectedCash;
        this.selisih = selisih;
        this.tertutup = tertutup;
        this.catatanKlarifikasi = catatanKlarifikasi;
    }

    public static Shift dariPenyimpanan(String id, String kasir, LocalDateTime buka, LocalDateTime tutup,
                                        long modalAwal, long uangFisik, long penjualanTunai,
                                        long expectedCash, long selisih, boolean tertutup,
                                        String catatanKlarifikasi) {
        return new Shift(id, kasir, buka, tutup, modalAwal, uangFisik, penjualanTunai, expectedCash,
                selisih, tertutup, catatanKlarifikasi);
    }

    public void tutup(long uangFisik, long penjualanTunai) {
        if (tertutup) throw new IllegalStateException("Shift sudah ditutup dan terkunci.");
        if (uangFisik < 0) throw new IllegalArgumentException("Uang fisik tidak boleh negatif.");
        if (penjualanTunai < 0) throw new IllegalArgumentException("Penjualan tunai tidak boleh negatif.");
        this.uangFisik = uangFisik;
        this.penjualanTunai = penjualanTunai;
        this.expectedCash = modalAwal + penjualanTunai;
        this.selisih = uangFisik - expectedCash;
        this.waktuTutup = LocalDateTime.now();
        this.tertutup = true;
    }

    public String getId() {
        return id;
    }

    public String getKasir() {
        return kasir;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public long getModalAwal() {
        return modalAwal;
    }

    public long getUangFisik() {
        return uangFisik;
    }

    public long getPenjualanTunai() {
        return penjualanTunai;
    }

    public long getExpectedCash() {
        return expectedCash;
    }

    public long getSelisih() {
        return selisih;
    }

    public boolean isTertutup() {
        return tertutup;
    }

    public String getCatatanKlarifikasi() {
        return catatanKlarifikasi;
    }

    /**
     * Catatan klarifikasi selisih kas dari pemilik. Shift harus sudah ditutup.
     */
    public void catatKlarifikasi(String catatan) {
        if (!tertutup) throw new IllegalStateException("Shift belum ditutup.");
        if (catatan == null || catatan.isBlank()) {
            throw new IllegalArgumentException("Catatan klarifikasi wajib diisi.");
        }
        this.catatanKlarifikasi = catatan.trim();
    }
}
