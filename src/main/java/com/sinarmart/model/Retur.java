package com.sinarmart.model;

import java.time.LocalDateTime;

/**
 * Retur pelanggan (P5). Retur diajukan kasir/pemilik, lalu harus disetujui
 * pemilik. Stok hanya dikembalikan setelah disetujui dan barang layak jual.
 */
public class Retur {
    private final String nomor;
    private final String nomorTransaksi;
    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlah;
    private final long nilai;
    private final boolean layakJual;
    private final String alasan;
    private final TindakanRetur tindakan;
    private final String diajukanOleh;
    private final LocalDateTime waktu;
    private StatusVerifikasi status;
    private String disetujuiOleh;

    public Retur(String nomor, String nomorTransaksi, String kodeBarang, String namaBarang, int jumlah,
                 long nilai, boolean layakJual, String alasan, TindakanRetur tindakan, String diajukanOleh) {
        this(nomor, nomorTransaksi, kodeBarang, namaBarang, jumlah, nilai, layakJual, alasan,
                StatusVerifikasi.MENUNGGU, tindakan, diajukanOleh, null, LocalDateTime.now());
    }

    private Retur(String nomor, String nomorTransaksi, String kodeBarang, String namaBarang, int jumlah,
                  long nilai, boolean layakJual, String alasan, StatusVerifikasi status,
                  TindakanRetur tindakan, String diajukanOleh, String disetujuiOleh, LocalDateTime waktu) {
        if (nomor == null || nomor.isBlank()) throw new IllegalArgumentException("Nomor retur wajib diisi.");
        if (nomorTransaksi == null || nomorTransaksi.isBlank()) {
            throw new IllegalArgumentException("Nomor transaksi wajib diisi.");
        }
        if (kodeBarang == null || kodeBarang.isBlank()) throw new IllegalArgumentException("Kode barang wajib diisi.");
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah retur harus lebih dari 0.");
        if (nilai < 0) throw new IllegalArgumentException("Nilai retur tidak boleh negatif.");
        this.nomor = nomor.trim();
        this.nomorTransaksi = nomorTransaksi.trim();
        this.kodeBarang = kodeBarang.trim();
        this.namaBarang = namaBarang == null ? "" : namaBarang.trim();
        this.jumlah = jumlah;
        this.nilai = nilai;
        this.layakJual = layakJual;
        this.alasan = alasan == null || alasan.isBlank() ? "-" : alasan.trim();
        this.status = status == null ? StatusVerifikasi.MENUNGGU : status;
        this.tindakan = tindakan == null ? TindakanRetur.UANG_KEMBALI : tindakan;
        this.diajukanOleh = diajukanOleh == null ? "" : diajukanOleh;
        this.disetujuiOleh = disetujuiOleh;
        this.waktu = waktu == null ? LocalDateTime.now() : waktu;
    }

    public static Retur dariPenyimpanan(String nomor, String nomorTransaksi, String kodeBarang, String namaBarang,
                                        int jumlah, long nilai, boolean layakJual, String alasan,
                                        StatusVerifikasi status, TindakanRetur tindakan, String diajukanOleh,
                                        String disetujuiOleh, LocalDateTime waktu) {
        return new Retur(nomor, nomorTransaksi, kodeBarang, namaBarang, jumlah, nilai, layakJual, alasan,
                status, tindakan, diajukanOleh, disetujuiOleh, waktu);
    }

    /**
     * Hanya pemilik yang boleh memanggil method ini (dijaga oleh service).
     * Stok tidak diubah di sini; service menambah stok bila disetujui dan layak jual.
     */
    public void verifikasi(boolean setuju, String oleh) {
        if (status != StatusVerifikasi.MENUNGGU) {
            throw new IllegalStateException("Retur sudah diverifikasi sebelumnya.");
        }
        this.status = setuju ? StatusVerifikasi.DISETUJUI : StatusVerifikasi.DITOLAK;
        this.disetujuiOleh = oleh;
    }

    public String getNomor() {
        return nomor;
    }

    /** Alias lama agar komponen yang sudah ada tetap kompatibel. */
    public String getId() {
        return nomor;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public long getNilai() {
        return nilai;
    }

    public boolean isLayakJual() {
        return layakJual;
    }

    public String getAlasan() {
        return alasan;
    }

    public TindakanRetur getTindakan() {
        return tindakan;
    }

    public String getDiajukanOleh() {
        return diajukanOleh;
    }

    public StatusVerifikasi getStatus() {
        return status;
    }

    public String getDisetujuiOleh() {
        return disetujuiOleh;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }
}
