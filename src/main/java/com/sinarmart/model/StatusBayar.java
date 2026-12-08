package com.sinarmart.model;

public enum StatusBayar {
    TUNAI("Tunai"),
    UTANG("Utang");

    private final String label;

    StatusBayar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
