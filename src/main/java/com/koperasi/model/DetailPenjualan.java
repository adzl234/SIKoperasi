package com.koperasi.model;

/** Composition: detail hanya hidup di dalam Penjualan. */
public class DetailPenjualan {
    private Produk produk;
    private double jumlah;
    private double hargaSatuan;
    private double subtotal;

    /** Dipakai saat membuat keranjang: subtotal dihitung polimorfis oleh Produk. */
    public DetailPenjualan(Produk produk, double jumlah) {
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = produk.getHarga();
        this.subtotal = produk.hitungSubtotal(jumlah);
    }

    /** Overloading: dipakai saat memuat dari database (nilai tersimpan). */
    public DetailPenjualan(Produk produk, double jumlah, double hargaSatuan, double subtotal) {
        this.produk = produk;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public void tambahJumlah(double tambahan) {
        this.jumlah += tambahan;
        this.subtotal = produk.hitungSubtotal(this.jumlah);
    }

    public Produk getProduk() { return produk; }
    public double getJumlah() { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
    public double getSubtotal() { return subtotal; }
}
