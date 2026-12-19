package com.koperasi.model;

public class ProdukSatuan extends Produk {
    public ProdukSatuan() { super(); }

    public ProdukSatuan(String kode, String nama, double harga, double stok) {
        super(kode, nama, harga, stok);
    }

    @Override public double hitungSubtotal(double jumlah) { return getHarga() * jumlah; }
    @Override public String getJenis() { return "SATUAN"; }
    @Override public String getSatuan() { return "pcs"; }

    /** Barang satuan hanya boleh bilangan bulat. */
    @Override public boolean jumlahValid(double jumlah) {
        return jumlah > 0 && jumlah == Math.floor(jumlah);
    }
}
