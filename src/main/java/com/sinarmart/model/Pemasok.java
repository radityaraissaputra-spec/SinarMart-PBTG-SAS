package com.sinarmart.model;

import java.util.Objects;

/**
 * Pemasok pada proses pengadaan. Padanan tabel {@code pemasok} di basis data.
 */
public record Pemasok(String id, String nama, String kontak) {
    public Pemasok {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID pemasok wajib diisi.");
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama pemasok wajib diisi.");
        id = id.trim();
        nama = nama.trim();
        kontak = kontak == null ? "" : kontak.trim();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Pemasok p && id.equals(p.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
