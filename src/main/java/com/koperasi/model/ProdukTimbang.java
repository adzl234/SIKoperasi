package com.koperasi.model;

public class ProdukTimbang extends Produk {
    public ProdukTimbang() { super(); }

    public ProdukTimbang(String kode, String nama, double hargaPerKg, double stokKg) {
        super(kode, nama, hargaPerKg, stokKg);
    }

    /** Harga per kg x berat, dibulatkan ke atas ke kelipatan Rp100. */
    @Override public double hitungSubtotal(double jumlah) {
        return Math.ceil(getHarga() * jumlah / 100.0) * 100.0;
    }
    @Override public String getJenis() { return "TIMBANG"; }
    @Override public String getSatuan() { return "kg"; }
}
