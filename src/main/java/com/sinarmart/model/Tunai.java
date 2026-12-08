package com.sinarmart.model;

public class Tunai extends Pembayaran {
    public Tunai(long nominal) {
        super(nominal);
    }

    @Override
    public MetodeBayar getMetode() {
        return MetodeBayar.TUNAI;
    }

    @Override
    public void validasi(Transaksi transaksi) {
        long total = transaksi.hitungTotal();
        if (nominal < total) {
            throw new IllegalArgumentException("Pembayaran tunai kurang " + selisih(total) + " dari total belanja.");
        }
    }

    @Override
    public long hitungKembalian(Transaksi transaksi) {
        validasi(transaksi);
        return nominal - transaksi.hitungTotal();
    }

    private String selisih(long total) {
        return com.sinarmart.service.Format.rupiah(total - nominal);
    }
}
