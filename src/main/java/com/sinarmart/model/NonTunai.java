package com.sinarmart.model;

public class NonTunai extends Pembayaran {
    private final MetodeBayar metode;

    public NonTunai(MetodeBayar metode, long nominal) {
        super(nominal);
        if (metode == null || metode == MetodeBayar.TUNAI) {
            throw new IllegalArgumentException("Pembayaran non-tunai harus QRIS atau transfer.");
        }
        this.metode = metode;
    }

    @Override
    public MetodeBayar getMetode() {
        return metode;
    }

    @Override
    public void validasi(Transaksi transaksi) {
        long total = transaksi.hitungTotal();
        if (nominal < total) {
            throw new IllegalArgumentException("Nominal " + metode.getLabel() + " kurang " 
                    + com.sinarmart.service.Format.rupiah(total - nominal) + " dari total belanja.");
        }
    }

    @Override
    public long hitungKembalian(Transaksi transaksi) {
        validasi(transaksi);
        return 0;
    }
}
