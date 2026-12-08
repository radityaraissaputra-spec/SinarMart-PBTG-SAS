package com.sinarmart.model;

public class DetailTransaksi {
    private final Barang barang;
    private int jumlah;
    private final long hargaSatuan;
    private final long hargaBeliSatuan;

    public DetailTransaksi(Barang barang, int jumlah) {
        this(barang, jumlah, barang.getHargaJual(), barang.getHargaBeli());
    }

    public DetailTransaksi(Barang barang, int jumlah, long hargaSatuan, long hargaBeliSatuan) {
        if (barang == null) throw new IllegalArgumentException("Barang tidak boleh null.");
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah barang minimal 1.");
        if (hargaSatuan < 0 || hargaBeliSatuan < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.hargaBeliSatuan = hargaBeliSatuan;
    }

    public Barang getBarang() {
        return barang;
    }

    public String getKode() {
        return barang.getKode();
    }

    public String getNama() {
        return barang.getNama();
    }

    public int getJumlah() {
        return jumlah;
    }

    void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah barang minimal 1.");
        this.jumlah = jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }

    public long getHargaBeliSatuan() {
        return hargaBeliSatuan;
    }

    public long subtotal() {
        return hargaSatuan * jumlah;
    }

    public long labaKotor() {
        return (hargaSatuan - hargaBeliSatuan) * jumlah;
    }
}
