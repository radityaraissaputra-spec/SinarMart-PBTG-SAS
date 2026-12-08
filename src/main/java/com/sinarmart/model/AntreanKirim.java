package com.sinarmart.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Antrean kirim lokal. Antrean berkomunikasi dengan LayananServer dan
 * mempertahankan status transaksi sampai server mengonfirmasi.
 */
public class AntreanKirim {
    public record HasilSinkronisasi(int terkirim, int duplikat, int masihMenunggu, List<String> log) {
    }

    private final List<Transaksi> transaksi;

    public AntreanKirim(List<Transaksi> transaksi) {
        this.transaksi = transaksi;
    }

    public List<Transaksi> daftarMenunggu() {
        return transaksi.stream().filter(t -> t.isLunas() && t.getStatusKirim() == StatusKirim.MENUNGGU).toList();
    }

    public HasilSinkronisasi kirimSemua(LayananServer server, boolean simulasiResponsHilang) {
        List<String> log = new ArrayList<>();
        int terkirim = 0;
        int duplikat = 0;
        List<Transaksi> menunggu = new ArrayList<>(daftarMenunggu());
        if (menunggu.isEmpty()) {
            log.add("Antrean kosong. Tidak ada transaksi yang perlu dikirim.");
            return new HasilSinkronisasi(0, 0, 0, log);
        }
        for (Transaksi t : menunggu) {
            LayananServer.Respons respons = server.terima(t);
            if (respons.duplikat()) {
                duplikat++;
                log.add("DUPLIKAT: " + respons.pesan() + " Status lokal ditandai Terkirim.");
                t.tandaiTerkirim();
                continue;
            }
            log.add("OK: " + respons.pesan());
            if (simulasiResponsHilang) {
                log.add("SIMULASI: respons server untuk " + t.getNomor()
                        + " sengaja hilang. Server sudah menyimpan, klien masih Menunggu kirim.");
                continue;
            }
            t.tandaiTerkirim();
            terkirim++;
        }
        int sisa = daftarMenunggu().size();
        log.add("Selesai. Terkirim=" + terkirim + ", duplikat diabaikan=" + duplikat
                + ", masih menunggu=" + sisa + ".");
        return new HasilSinkronisasi(terkirim, duplikat, sisa, log);
    }
}
