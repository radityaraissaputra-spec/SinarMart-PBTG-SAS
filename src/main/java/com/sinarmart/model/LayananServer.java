package com.sinarmart.model;

import com.sinarmart.service.Format;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Simulasi layanan server. Server menyimpan idempotency key dan menolak
 * transaksi dengan key yang sudah pernah diterima.
 */
public class LayananServer {
    public record Respons(boolean diterima, boolean duplikat, String pesan) {
    }

    public static class CatatanServer {
        private final String idempotencyKey;
        private final String nomor;
        private final LocalDateTime waktuTransaksi;
        private final LocalDateTime waktuDiterima;
        private final String kasir;
        private final long total;
        private final String metode;
        private final int jumlahItem;
        private final String rincian;

        public CatatanServer(String idempotencyKey, String nomor, LocalDateTime waktuTransaksi,
                             LocalDateTime waktuDiterima, String kasir, long total,
                             String metode, int jumlahItem, String rincian) {
            this.idempotencyKey = idempotencyKey;
            this.nomor = nomor;
            this.waktuTransaksi = waktuTransaksi;
            this.waktuDiterima = waktuDiterima;
            this.kasir = kasir;
            this.total = total;
            this.metode = metode;
            this.jumlahItem = jumlahItem;
            this.rincian = rincian;
        }

        public static CatatanServer dari(Transaksi t) {
            List<String> bagian = new ArrayList<>();
            for (DetailTransaksi d : t.getDetail()) {
                bagian.add(d.getNama() + " " + d.getJumlah() + "x" + Format.angka(d.getHargaSatuan()));
            }
            return new CatatanServer(t.getIdempotencyKey(), t.getNomor(), t.getWaktu(), LocalDateTime.now(),
                    t.getKasir(), t.hitungTotal(), t.getMetodeBayar().getLabel(), t.totalItem(),
                    String.join(", ", bagian));
        }

        public String getIdempotencyKey() {
            return idempotencyKey;
        }

        public String getNomor() {
            return nomor;
        }

        public LocalDateTime getWaktuTransaksi() {
            return waktuTransaksi;
        }

        public LocalDateTime getWaktuDiterima() {
            return waktuDiterima;
        }

        public String getKasir() {
            return kasir;
        }

        public long getTotal() {
            return total;
        }

        public String getMetode() {
            return metode;
        }

        public int getJumlahItem() {
            return jumlahItem;
        }

        public String getRincian() {
            return rincian;
        }
    }

    private final List<CatatanServer> catatan = new ArrayList<>();
    private final Set<String> kunciDiterima = new LinkedHashSet<>();

    public LayananServer(List<CatatanServer> awal) {
        for (CatatanServer c : awal) {
            if (kunciDiterima.add(c.getIdempotencyKey())) {
                catatan.add(c);
            }
        }
    }

    public Respons terima(Transaksi transaksi) {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException("Server hanya menerima transaksi lunas.");
        }
        if (kunciDiterima.contains(transaksi.getIdempotencyKey())) {
            return new Respons(false, true,
                    "Duplikat diabaikan. Kunci " + transaksi.getIdempotencyKey() + " sudah pernah diterima.");
        }
        kunciDiterima.add(transaksi.getIdempotencyKey());
        catatan.add(CatatanServer.dari(transaksi));
        return new Respons(true, false, "Transaksi " + transaksi.getNomor() + " diterima server.");
    }

    public boolean sudahDiterima(String kunci) {
        return kunciDiterima.contains(kunci);
    }

    public List<CatatanServer> getCatatan() {
        return Collections.unmodifiableList(catatan);
    }

    public int jumlahTransaksi() {
        return catatan.size();
    }
}
