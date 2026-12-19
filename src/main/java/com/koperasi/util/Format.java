package com.koperasi.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Format {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private Format() { }

    public static String rupiah(double nilai) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(nilai);
    }

    /** 3.0 -> "3", 0.5 -> "0.5" */
    public static String angka(double nilai) {
        if (nilai == Math.floor(nilai)) return String.valueOf((long) nilai);
        return String.format(Locale.US, "%.2f", nilai);
    }
}
