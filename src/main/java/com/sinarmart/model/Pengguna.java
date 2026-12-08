package com.sinarmart.model;

public record Pengguna(String username, String nama, String password, Peran peran) {
    public boolean bolehKelolaBarang() {
        return peran == Peran.PEMILIK || peran == Peran.ADMIN_GUDANG;
    }

    public boolean bolehLaporan() {
        return peran == Peran.PEMILIK;
    }

    public boolean bolehKasir() {
        return peran == Peran.KASIR || peran == Peran.PEMILIK;
    }

    public boolean bolehRetur() {
        return peran == Peran.PEMILIK;
    }

    public boolean bolehAjukanRetur() {
        return peran == Peran.KASIR || peran == Peran.PEMILIK;
    }

    public boolean bolehVerifikasiPenerimaan() {
        return peran == Peran.PEMILIK;
    }

    public boolean bolehKelolaPemasok() {
        return peran == Peran.PEMILIK || peran == Peran.ADMIN_GUDANG;
    }

    public boolean bolehLihatJejak() {
        return peran == Peran.PEMILIK;
    }

    public boolean bolehKlarifikasiShift() {
        return peran == Peran.PEMILIK;
    }

    public String labelPeran() {
        return switch (peran) {
            case KASIR -> "Kasir";
            case ADMIN_GUDANG -> "Admin Gudang";
            case PEMILIK -> "Pemilik";
        };
    }
}
