package com.sinarmart.model;

public enum MetodeBayar {
    TUNAI("Tunai"),
    QRIS("QRIS"),
    TRANSFER("Transfer Bank");

    private final String label;

    MetodeBayar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
