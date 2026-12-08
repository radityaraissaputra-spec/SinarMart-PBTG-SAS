package com.sinarmart.model;

import java.time.LocalDateTime;

/**
 * Jejak perubahan data. Padanan tabel {@code jejak_perubahan} di basis data.
 */
public record JejakPerubahan(LocalDateTime waktu, String pengguna, String tabel, String aksi,
                             String nilaiLama, String nilaiBaru, String alasan) {
    public JejakPerubahan {
        if (waktu == null) waktu = LocalDateTime.now();
        pengguna = pengguna == null ? "sistem" : pengguna;
        tabel = tabel == null ? "" : tabel;
        aksi = aksi == null ? "" : aksi;
        nilaiLama = nilaiLama == null ? "" : nilaiLama;
        nilaiBaru = nilaiBaru == null ? "" : nilaiBaru;
        alasan = alasan == null ? "" : alasan;
    }
}
