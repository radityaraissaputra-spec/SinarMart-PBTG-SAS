package com.sinarmart.model;

public abstract class Pembayaran {
    protected final long nominal;

    protected Pembayaran(long nominal) {
        if (nominal < 0) throw new IllegalArgumentException("Nominal pembayaran tidak boleh negatif.");
        this.nominal = nominal;
    }

    public long getNominal() {
        return nominal;
    }

    public abstract MetodeBayar getMetode();

    /**
     * Validasi polimorfik: setiap jenis pembayaran memiliki aturan sendiri.
     */
    public abstract void validasi(Transaksi transaksi);

    public abstract long hitungKembalian(Transaksi transaksi);

    public String labelNominal() {
        return getMetode().getLabel();
    }

    public static Pembayaran buat(MetodeBayar metode, long nominal) {
        return switch (metode) {
            case TUNAI -> new Tunai(nominal);
            case QRIS, TRANSFER -> new NonTunai(metode, nominal);
        };
    }
}
