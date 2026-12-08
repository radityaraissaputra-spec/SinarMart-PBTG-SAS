package com.sinarmart.model;

public enum StatusVerifikasi {
    MENUNGGU("Menunggu"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak");

    private final String label;

    StatusVerifikasi(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
