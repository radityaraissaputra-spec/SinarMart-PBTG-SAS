package com.sinarmart.model;

import com.sinarmart.service.Format;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Struk {
    public static final String NAMA_TOKO = "TOKO SINAR MART";
    public static final String ALAMAT = "Jl. Mawar No. 12, Kota Contoh";
    private static final String GARIS = "----------------------------------------";

    private final Transaksi transaksi;

    public Struk(Transaksi transaksi) {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException("Struk hanya dapat dibuat dari transaksi lunas.");
        }
        this.transaksi = transaksi;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append(center(NAMA_TOKO, 40)).append('\n');
        sb.append(center(ALAMAT, 40)).append('\n');
        sb.append(GARIS).append('\n');
        sb.append(String.format("No   : %s%n", transaksi.getNomor()));
        sb.append(String.format("Tgl  : %s%n", Format.tanggalJam(transaksi.getWaktu())));
        sb.append(String.format("Kasir: %s%n", transaksi.getKasir()));
        sb.append(GARIS).append('\n');
        for (DetailTransaksi d : transaksi.getDetail()) {
            String nama = potong(d.getNama(), 16);
            sb.append(String.format("%-16s %2d x %8s %9s%n",
                    nama, d.getJumlah(), Format.angka(d.getHargaSatuan()), Format.angka(d.subtotal())));
        }
        sb.append(GARIS).append('\n');
        baris(sb, "Subtotal", transaksi.hitungSubtotal());
        if (transaksi.hitungDiskon() > 0) {
            baris(sb, "Diskon 5%", -transaksi.hitungDiskon());
        }
        baris(sb, "TOTAL", transaksi.hitungTotal());
        baris(sb, transaksi.getMetodeBayar().getLabel(), transaksi.getNominalDibayar());
        if (transaksi.getMetodeBayar() == MetodeBayar.TUNAI) {
            baris(sb, "Kembali", transaksi.hitungKembalian());
        }
        sb.append(GARIS).append('\n');
        sb.append(center("Terima kasih, selamat belanja", 40)).append('\n');
        return sb.toString();
    }

    public Path simpan(Path folder, String ekstensi) throws IOException {
        Files.createDirectories(folder);
        String namaFile = transaksi.getNomor().replace('/', '-') + ekstensi;
        Path target = folder.resolve(namaFile);
        Files.writeString(target, render(), StandardCharsets.UTF_8);
        return target;
    }

    private static void baris(StringBuilder sb, String label, long nilai) {
        String angka = Format.angka(nilai);
        if (nilai < 0) angka = "-" + Format.angka(-nilai);
        int spasi = Math.max(1, 40 - label.length() - angka.length());
        sb.append(label).append(" ".repeat(spasi)).append(angka).append('\n');
    }

    private static String center(String text, int lebar) {
        if (text.length() >= lebar) return text;
        int kiri = (lebar - text.length()) / 2;
        return " ".repeat(kiri) + text;
    }

    private static String potong(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
