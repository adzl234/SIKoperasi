package com.koperasi.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Penjualan {
    public static final String SELESAI = "SELESAI";
    public static final String BATAL = "BATAL";

    private String no;
    private LocalDate tanggal = LocalDate.now();
    private Pelanggan pelanggan;   // aggregation
    private Petugas petugas;       // association
    private String status = SELESAI;
    private final List<DetailPenjualan> details = new ArrayList<>(); // composition

    public Penjualan() { }

    public Penjualan(String no, LocalDate tanggal, Pelanggan pelanggan, Petugas petugas) {
        this.no = no;
        this.tanggal = tanggal;
        this.pelanggan = pelanggan;
        this.petugas = petugas;
    }

    public void tambahDetail(Produk produk, double jumlah) {
        if (!produk.jumlahValid(jumlah))
            throw new IllegalArgumentException("Jumlah tidak valid untuk produk " + produk.getNama()
                    + (produk.getSatuan().equals("pcs") ? " (harus bilangan bulat > 0)" : " (harus > 0)"));
        for (DetailPenjualan d : details) {
            if (d.getProduk().getKode().equals(produk.getKode())) {
                d.tambahJumlah(jumlah);
                return;
            }
        }
        details.add(new DetailPenjualan(produk, jumlah));
    }

    public void tambahDetail(DetailPenjualan d) { details.add(d); }  // overloading (load dari DB)
    public void hapusDetail(int index) { details.remove(index); }
    public void kosongkan() { details.clear(); }

    /** Polimorfis: loop daftar detail, tiap Produk menghitung subtotalnya sendiri. */
    public double getTotalKotor() {
        double total = 0;
        for (DetailPenjualan d : details) total += d.getSubtotal();
        return total;
    }

    public double getDiskon() {
        if (pelanggan == null) return 0;
        return getTotalKotor() * pelanggan.getPersenDiskon() / 100.0;
    }

    public double getTotalBayar() { return getTotalKotor() - getDiskon(); }

    public String getNo() { return no; }
    public void setNo(String no) { this.no = no; }
    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public void setPelanggan(Pelanggan pelanggan) { this.pelanggan = pelanggan; }
    public Petugas getPetugas() { return petugas; }
    public void setPetugas(Petugas petugas) { this.petugas = petugas; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<DetailPenjualan> getDetails() { return details; }
}
