package com.koperasi.model;

public class PelangganUmum extends Pelanggan {
    public PelangganUmum() { super(); }

    public PelangganUmum(int id, String nama, String noHp) {
        super(id, nama, noHp);
    }

    @Override public double getPersenDiskon() { return 0; }
    @Override public String getJenis() { return "UMUM"; }
}
