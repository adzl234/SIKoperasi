package com.koperasi.model;

/** Superclass abstract objek transaksi (F2, F3, F4). */
public abstract class Produk {
    private String kode;
    private String nama;
    private double harga;
    private double stok;

    public Produk() { }

    public Produk(String kode, String nama, double harga, double stok) {
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.trim().isEmpty())
            throw new IllegalArgumentException("Kode produk tidak boleh kosong");
        if (kode.trim().length() > 10)
            throw new IllegalArgumentException("Kode produk maksimal 10 karakter");
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty())
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        this.nama = nama.trim();
    }

    public double getHarga() { return harga; }
    public void setHarga(double harga) {
        if (harga <= 0) throw new IllegalArgumentException("Harga harus lebih dari 0");
        this.harga = harga;
    }

    public double getStok() { return stok; }
    public void setStok(double stok) {
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif");
        this.stok = stok;
    }

    /** Aturan perhitungan subtotal - di-override subclass (F4). */
    public abstract double hitungSubtotal(double jumlah);
    public abstract String getJenis();
    public abstract String getSatuan();

    /** Aturan jumlah valid; default > 0, di-override oleh ProdukSatuan. */
    public boolean jumlahValid(double jumlah) { return jumlah > 0; }

    @Override
    public String toString() { return kode + " - " + nama; }
}
