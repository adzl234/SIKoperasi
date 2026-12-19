package com.koperasi.util;

public final class Validasi {
    private Validasi() { }

    public static String wajib(String nilai, String label) {
        if (nilai == null || nilai.trim().isEmpty())
            throw new IllegalArgumentException(label + " tidak boleh kosong");
        return nilai.trim();
    }

    public static double angka(String nilai, String label) {
        String v = wajib(nilai, label).replace(',', '.');
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka");
        }
    }
}
