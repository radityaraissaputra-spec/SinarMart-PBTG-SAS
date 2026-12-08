package com.sinarmart.model;

public enum StatusKirim {
    MENUNGGU("Menunggu kirim"),
    TERKIRIM("Terkirim");

    private final String label;

    StatusKirim(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
