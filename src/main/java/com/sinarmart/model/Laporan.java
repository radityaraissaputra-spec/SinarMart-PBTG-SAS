package com.sinarmart.model;

import java.time.LocalDate;
import java.util.List;

public class Laporan {
    public record BarisTerlaris(String kode, String nama, int jumlah, long omzet) {
    }

    private final String periode;
    private final LocalDate dari;
    private final LocalDate sampai;
    private final long totalOmzet;
    private final long totalLaba;
    private final long totalDiskon;
    private final long totalRetur;
    private final int jumlahTransaksi;
    private final int jumlahItem;
    private final int jumlahRetur;
    private final List<BarisTerlaris> terlaris;
    private final List<Barang> stokMenipis;
    private final List<Transaksi> transaksi;

    public Laporan(String periode, LocalDate dari, LocalDate sampai, long totalOmzet, long totalLaba,
                   long totalDiskon, long totalRetur, int jumlahTransaksi, int jumlahItem, int jumlahRetur,
                   List<BarisTerlaris> terlaris, List<Barang> stokMenipis, List<Transaksi> transaksi) {
        this.periode = periode;
        this.dari = dari;
        this.sampai = sampai;
        this.totalOmzet = totalOmzet;
        this.totalLaba = totalLaba;
        this.totalDiskon = totalDiskon;
        this.totalRetur = totalRetur;
        this.jumlahTransaksi = jumlahTransaksi;
        this.jumlahItem = jumlahItem;
        this.jumlahRetur = jumlahRetur;
        this.terlaris = terlaris;
        this.stokMenipis = stokMenipis;
        this.transaksi = transaksi;
    }

    public String getPeriode() {
        return periode;
    }

    public LocalDate getDari() {
        return dari;
    }

    public LocalDate getSampai() {
        return sampai;
    }

    public long getTotalOmzet() {
        return totalOmzet;
    }

    public long getTotalLaba() {
        return totalLaba;
    }

    public long getTotalDiskon() {
        return totalDiskon;
    }

    public long getTotalRetur() {
        return totalRetur;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public int getJumlahItem() {
        return jumlahItem;
    }

    public int getJumlahRetur() {
        return jumlahRetur;
    }

    public List<BarisTerlaris> getTerlaris() {
        return terlaris;
    }

    public List<Barang> getStokMenipis() {
        return stokMenipis;
    }

    public List<Transaksi> getTransaksi() {
        return transaksi;
    }
}
