package com.sinarmart.service;

import com.sinarmart.model.Barang;
import com.sinarmart.model.DetailPenerimaan;
import com.sinarmart.model.Pemasok;
import com.sinarmart.model.Penerimaan;
import com.sinarmart.model.StatusBayar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DataAwal {
    private DataAwal() {
    }

    /**
     * Data barang disamakan dengan seed basis data sinar_mart (B001-B005),
     * termasuk harga beli, harga jual, stok, dan stok minimum.
     */
    public static List<Barang> barangDemo() {
        List<Barang> daftar = new ArrayList<>();
        daftar.add(new Barang("B001", "Beras 5 kg", "Sembako", "kantong", 62_000, 68_000, 40, 10, true));
        daftar.add(new Barang("B002", "Minyak 1 L", "Sembako", "botol", 16_000, 18_000, 60, 15, true));
        daftar.add(new Barang("B003", "Teh Botol", "Minuman", "botol", 3_800, 5_000, 120, 24, true));
        daftar.add(new Barang("B004", "Air Mineral 600 ml", "Minuman", "botol", 2_000, 3_000, 10, 24, true));
        daftar.add(new Barang("B005", "Gula 1 kg", "Sembako", "kantong", 14_000, 16_000, 8, 12, true));
        return daftar;
    }

    public static List<Pemasok> pemasokDemo() {
        return new ArrayList<>(List.of(
                new Pemasok("P001", "CV Tirta Makmur", "0812-0000-0001")
        ));
    }

    /**
     * Penerimaan contoh dari bukti kejadian 3: faktur 24 botol air mineral,
     * 22 baik dan 2 penyok, masih menunggu keputusan pemilik.
     */
    public static List<Penerimaan> penerimaanDemo(List<Barang> barangs, List<Pemasok> pemasoks) {
        Barang air = barangs.stream().filter(b -> b.getKode().equals("B004")).findFirst().orElse(null);
        Pemasok pemasok = pemasoks.stream().findFirst().orElse(null);
        if (air == null || pemasok == null) return new ArrayList<>();
        DetailPenerimaan detail = new DetailPenerimaan(air, 24, 22, 2, "2 botol penyok");
        Penerimaan penerimaan = new Penerimaan(
                "FKT-20261205-001",
                pemasok,
                LocalDate.of(2026, 12, 5),
                StatusBayar.UTANG,
                LocalDate.of(2026, 12, 19),
                "admin_gudang",
                List.of(detail)
        );
        return new ArrayList<>(List.of(penerimaan));
    }
}
