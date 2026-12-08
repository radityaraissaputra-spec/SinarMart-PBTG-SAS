package com.sinarmart.model;

/**
 * Satu baris faktur penerimaan. Padanan tabel {@code detail_penerimaan}.
 */
public class DetailPenerimaan {
    private final Barang barang;
    private final int jumlahFaktur;
    private final int jumlahBaik;
    private final int jumlahRusak;
    private final String catatan;

    public DetailPenerimaan(Barang barang, int jumlahFaktur, int jumlahBaik, int jumlahRusak, String catatan) {
        if (barang == null) throw new IllegalArgumentException("Barang penerimaan wajib dipilih.");
        if (jumlahFaktur <= 0) throw new IllegalArgumentException("Jumlah faktur harus lebih dari 0.");
        if (jumlahBaik < 0) throw new IllegalArgumentException("Jumlah barang baik tidak boleh negatif.");
        if (jumlahRusak < 0) throw new IllegalArgumentException("Jumlah barang rusak tidak boleh negatif.");
        if (jumlahBaik + jumlahRusak != jumlahFaktur) {
            throw new IllegalArgumentException("Jumlah baik + rusak harus sama dengan jumlah faktur.");
        }
        this.barang = barang;
        this.jumlahFaktur = jumlahFaktur;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
        this.catatan = catatan == null ? "" : catatan.trim();
    }

    public Barang getBarang() {
        return barang;
    }

    public String getKodeBarang() {
        return barang.getKode();
    }

    public String getNamaBarang() {
        return barang.getNama();
    }

    public int getJumlahFaktur() {
        return jumlahFaktur;
    }

    public int getJumlahBaik() {
        return jumlahBaik;
    }

    public int getJumlahRusak() {
        return jumlahRusak;
    }

    public String getCatatan() {
        return catatan;
    }
}
