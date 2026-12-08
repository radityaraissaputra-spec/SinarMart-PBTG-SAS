package com.sinarmart.model;

import java.util.Objects;

public class Barang {
    private final String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private long hargaBeli;
    private long hargaJual;
    private long stok;
    private long stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  long hargaBeli, long hargaJual, long stok, long stokMinimum, boolean aktif) {
        if (kode == null || kode.isBlank()) throw new IllegalArgumentException("Kode barang wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama barang wajib diisi.");
        if (hargaBeli < 0) throw new IllegalArgumentException("Harga beli tidak boleh negatif.");
        if (hargaJual < 0) throw new IllegalArgumentException("Harga jual tidak boleh negatif.");
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli tanpa persetujuan pemilik.");
        }
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        if (stokMinimum < 0) throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        this.kode = kode.trim().toUpperCase();
        this.nama = nama.trim();
        this.kategori = kategori == null || kategori.isBlank() ? "Umum" : kategori.trim();
        this.satuan = satuan == null || satuan.isBlank() ? "pcs" : satuan.trim();
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = aktif;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public long getHargaBeli() {
        return hargaBeli;
    }

    public long getHargaJual() {
        return hargaJual;
    }

    public long getStok() {
        return stok;
    }

    public long getStokMinimum() {
        return stokMinimum;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void ubahIdentitas(String nama, String kategori, String satuan) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama barang wajib diisi.");
        this.nama = nama.trim();
        this.kategori = kategori == null || kategori.isBlank() ? "Umum" : kategori.trim();
        this.satuan = satuan == null || satuan.isBlank() ? "pcs" : satuan.trim();
    }

    public void ubahHargaBeli(long hargaBeli) {
        if (hargaBeli < 0) throw new IllegalArgumentException("Harga beli tidak boleh negatif.");
        if (hargaBeli > hargaJual) {
            throw new IllegalArgumentException("Harga beli baru melebihi harga jual. Perbarui harga jual terlebih dahulu.");
        }
        this.hargaBeli = hargaBeli;
    }

    /**
     * Harga jual hanya boleh di bawah harga beli bila pemilik menyetujui.
     */
    public void ubahHargaJual(long hargaJual, boolean disetujuiPemilik) {
        if (hargaJual < 0) throw new IllegalArgumentException("Harga jual tidak boleh negatif.");
        if (hargaJual < hargaBeli && !disetujuiPemilik) {
            throw new IllegalArgumentException("Harga jual lebih rendah dari harga beli. Perlu persetujuan pemilik.");
        }
        this.hargaJual = hargaJual;
    }

    public void ubahStokMinimum(long stokMinimum) {
        if (stokMinimum < 0) throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        this.stokMinimum = stokMinimum;
    }

    public boolean cekStok(long jumlah) {
        return jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(long jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        if (!cekStok(jumlah)) {
            throw new IllegalStateException("Stok " + nama + " tidak mencukupi. Tersedia " + stok + " " + satuan + ".");
        }
        stok -= jumlah;
    }

    public void tambahStok(long jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        stok += jumlah;
    }

    public boolean stokMenipis() {
        return stok <= stokMinimum;
    }

    public void nonaktifkan() {
        aktif = false;
    }

    public void aktifkan() {
        aktif = true;
    }

    public Barang salin() {
        return new Barang(kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMinimum, aktif);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Barang barang)) return false;
        return kode.equals(barang.kode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kode);
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
