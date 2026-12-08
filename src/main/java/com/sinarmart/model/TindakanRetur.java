package com.sinarmart.model;

public enum TindakanRetur {
    UANG_KEMBALI("Uang kembali"),
    TUKAR_BARANG("Tukar barang");

    private final String label;

    TindakanRetur(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
