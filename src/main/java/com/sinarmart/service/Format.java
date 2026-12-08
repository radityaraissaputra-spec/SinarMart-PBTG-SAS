package com.sinarmart.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Format {
    public static final Locale LOKAL = Locale.forLanguageTag("id-ID");
    public static final DateTimeFormatter TANGGAL_JAM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", LOKAL);
    public static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy", LOKAL);
    public static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm", LOKAL);
    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    public static final DateTimeFormatter KODE_TANGGAL = DateTimeFormatter.ofPattern("yyyyMMdd");

    private Format() {
    }

    public static String angka(long nilai) {
        return String.format(LOKAL, "%,d", nilai).replace(',', '.');
    }

    public static String rupiah(long nilai) {
        return "Rp " + angka(nilai);
    }

    public static long parseAngka(String teks) {
        if (teks == null) return 0;
        String bersih = teks.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) return 0;
        return Long.parseLong(bersih);
    }

    public static String tanggalJam(LocalDateTime waktu) {
        return TANGGAL_JAM.format(waktu);
    }

    public static String tanggal(LocalDate tanggal) {
        return TANGGAL.format(tanggal);
    }
}
